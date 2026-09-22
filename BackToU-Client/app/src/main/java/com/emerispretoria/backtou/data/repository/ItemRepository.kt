package com.emerispretoria.backtou.data.repository

import android.content.Context
import android.net.Uri
import com.emerispretoria.backtou.data.local.dao.ItemDao
import com.emerispretoria.backtou.data.local.entity.ItemEntity
import com.emerispretoria.backtou.data.local.entity.ItemImageEntity
import com.emerispretoria.backtou.data.remote.ApiService
import com.emerispretoria.backtou.data.remote.dto.CategoryDto
import com.emerispretoria.backtou.data.remote.dto.CreateItemRequest
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import com.emerispretoria.backtou.data.remote.dto.CampusDto
import okhttp3.MultipartBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.RequestBody.Companion.toRequestBody

/**
 * Member 2 — wires [ApiService] + [ItemDao] for lost/found reporting.
 * Offline: saves as PENDING and queues; online: posts to API and caches.
 */
class ItemRepository(
    private val apiService: ApiService,
    private val itemDao: ItemDao,
    private val sessionManager: SessionManager,
    private val context: Context
) {

    suspend fun createItem(
        type: String,
        name: String,
        description: String,
        categoryId: Int?,
        locationId: Int?,
        dateReported: String,
        timeReported: String? = null,
        safeCollectionLocation: String? = null,
        imageUrls: List<String> = emptyList()
    ): Resource<ItemDto> {
        val userId = sessionManager.getUserId() ?: 1
        val nowIso = isoNow()

        // Always write local first for offline support
        val entity = ItemEntity(
            localId = 0,
            id = null,
            type = type,
            name = name.trim(),
            description = description.trim(),
            categoryId = categoryId,
            locationId = locationId,
            dateReported = dateReported,
            timeReported = timeReported,
            status = "ACTIVE",
            createdBy = userId,
            safeCollectionLocation = safeCollectionLocation,
            createdAt = nowIso,
            updatedAt = nowIso,
            syncStatus = "PENDING"
        )

        return try {
            val request = CreateItemRequest(
                type = type,
                name = name.trim(),
                description = description.trim(),
                categoryId = categoryId,
                locationId = locationId,
                dateReported = dateReported,
                timeReported = timeReported,
                safeCollectionLocation = safeCollectionLocation
            )
            val response = apiService.createItem(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                val synced = entity.copy(id = body.id, syncStatus = "SYNCED")
                val localId = safeInsert(synced)
                if (imageUrls.isNotEmpty()) {
                    val imgs = imageUrls.take(3).map {
                        ItemImageEntity(itemLocalId = localId, remoteId = null, imageUrl = it, uploadedAt = nowIso)
                    }
                    itemDao.insertImages(imgs)
                    // Actually upload the photo bytes to the API - the local content:// URI
                    // only means something on this device, so we read it and send the file itself.
                    imageUrls.take(3).forEach { url ->
                        uploadImageFile(body.id, url)
                    }
                }
                AppLogger.i(TAG, "Item created server id=${body.id} type=$type")
                Resource.Success(body)
            } else {
                AppLogger.w(TAG, "createItem rejected HTTP ${response.code()}")
                // Keep PENDING so sync can retry
                val localId = safeInsert(entity)
                if (imageUrls.isNotEmpty()) {
                    itemDao.insertImages(imageUrls.take(3).map {
                        ItemImageEntity(itemLocalId = localId, remoteId = null, imageUrl = it, uploadedAt = nowIso)
                    })
                }
                Resource.Error("Server rejected item (HTTP ${response.code()}). Saved offline and will retry.")
            }
        } catch (io: IOException) {
            AppLogger.w(TAG, "createItem offline, queuing PENDING", io)
            val localId = safeInsert(entity)
            if (imageUrls.isNotEmpty()) {
                itemDao.insertImages(imageUrls.take(3).map {
                    ItemImageEntity(itemLocalId = localId, remoteId = null, imageUrl = it, uploadedAt = nowIso)
                })
            }
            Resource.Success(
                ItemDto(
                    id = localId.toInt(),
                    type = type,
                    name = name.trim(),
                    description = description.trim(),
                    categoryId = categoryId,
                    locationId = locationId,
                    dateReported = dateReported,
                    timeReported = timeReported,
                    status = "ACTIVE",
                    createdBy = userId,
                    safeCollectionLocation = safeCollectionLocation,
                    images = imageUrls.take(3)
                ),
                fromCache = true
            )
        } catch (t: Throwable) {
            AppLogger.e(TAG, "createItem failed", t)
            Resource.Error("Couldn't create item: ${t.message}")
        }
    }

    suspend fun getPendingCount(): Int = itemDao.getPendingSyncItems().size

    //Member 3 - Get reports created by the logged-in user, adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun getMyReports(): Resource<List<ItemDto>>{
        val userId = sessionManager.getUserId()?: return Resource.Error("User is not logged in")
        return try{
            val response = apiService.getItems()
            val items = response.body()

            if(response.isSuccessful && items != null){
                val myReports = items.filter { item ->
                    item.createdBy == userId
                }
                Resource.Success(myReports)
            }else {
                Resource.Error("Couldn't load reports (HTTP ${response.code()})" )
            }
        }catch (io: IOException){
            AppLogger.w(TAG, "Unable to load My Reports", io)
            Resource.Error("No internet connection")
        }catch (t: Throwable) {
            AppLogger.e(TAG, "getMyReports failed", t)
            Resource.Error("Couldn't load your reports: ${t.message}")
        }
    }
    // Member 3 - Gets the full details of a selected item using its ID - adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun getItem(itemId: Int): Resource<ItemDto> {
        return try {

            val response = apiService.getItem(itemId)
            val item = response.body()

            if (response.isSuccessful && item != null) {
                Resource.Success(item)
            } else {
                Resource.Error(
                    "Couldn't load item details (HTTP ${response.code()})."
                )
            }

        } catch (io: IOException) {
            Resource.Error("No internet connection.")
        } catch (t: Throwable) {
            Resource.Error("Couldn't load item details: ${t.message}")
        }
    }
    //Member 3 - Gets the most recent items for the dashboard - adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun getRecentItems(): Resource<List<ItemDto>> {
        return try {
            val response = apiService.getItems()
            val items = response.body()

            if(response.isSuccessful && items != null){
                //Display the latest two items on the dashboard
                val recentItems = items.sortedByDescending { it.id }.take(3)

                Resource.Success(recentItems)
            }else {
                Resource.Error("Couldn't load recent items (HTTP ${response.code()})")
            }
        }catch (io: IOException){
            Resource.Error("No internet connection")
        }catch (t: Throwable){
            Resource.Error("Couldn't load recent items: ${t.message}")
        }
    }
    //Member 3 - Searches for items using the selected search filters - adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun searchItems (
        keyword: String? = null,
        categoryId: Int? = null,
        campusId: Int? = null,
        type: String? = null,
        date: String? = null
    ): Resource<List<ItemDto>>{
        return try{
            val response = apiService.searchItems(
                keyword = keyword,
                categoryId = categoryId,
                campusId= campusId,
                type = type,
                date = date
            )
            val items = response.body()

            if (response.isSuccessful && items != null){
                Resource.Success(items)
            }else {
                Resource.Error("Couldn't search for items (HTTP ${response.code()}")
            }
        }catch (io: IOException){
            Resource.Error("No internet connection")
        }catch (t: Throwable){
            Resource.Error("Couldn't search for items: ${t.message}")
        }
    }
    // Member 3 - Gets categories used by the Search filters - adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun getCategories(): Resource<List<CategoryDto>> {

        return try {
            val response = apiService.getCategories()
            val categories = response.body()

            if (response.isSuccessful && categories != null) {
                Resource.Success(categories)
            } else {
                Resource.Error(
                    "Couldn't load categories (HTTP ${response.code()})."
                )
            }

        } catch (io: IOException) {
            Resource.Error("No internet connection.")
        } catch (t: Throwable) {
            Resource.Error(
                "Couldn't load categories: ${t.message}"
            )
        }
    }
    //Member 3 - Gets campuses used by the Search filters - adapted from android.developer, 2026; Geeksforgeeks, 2025; GitHub, 2025:
    suspend fun getCampuses(): Resource<List<CampusDto>>{
        return try {
            val response = apiService.getCampuses()
            val campuses = response.body()

            if (response.isSuccessful && campuses != null){
                Resource.Success(campuses)
            }else {
                Resource.Error("Couldn't load campuses (HTTP${response.code()}")
            }
        }catch (io: IOException) {
            Resource.Error("No internet connection.")
        } catch (t: Throwable) {
            Resource.Error(
                "Couldn't load categories: ${t.message}"
            )
        }
    }
    private suspend fun safeInsert(entity: ItemEntity): Long {
        return try {
            itemDao.insertItem(entity)
        } catch (e: Exception) {
            if (e.message?.contains("FOREIGN KEY", ignoreCase = true) == true) {
                AppLogger.w(TAG, "FK failed for categoryId=${entity.categoryId} createdBy=${entity.createdBy}, retrying with null FKs", e)
                // Retry without FKs so offline queue never blocks — server is source of truth
                itemDao.insertItem(entity.copy(categoryId = null, locationId = null))
            } else throw e
        }
    }

    private suspend fun uploadImageFile(itemId: Int, uriString: String) {
        try {
            val uri = Uri.parse(uriString)
            val resolver = context.contentResolver
            val bytes = resolver.openInputStream(uri)?.use { it.readBytes() } ?: return
            val mimeType = resolver.getType(uri) ?: "image/jpeg"
            val extension = when {
                mimeType.contains("png") -> "png"
                mimeType.contains("webp") -> "webp"
                else -> "jpg"
            }
            val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
            val part = MultipartBody.Part.createFormData("file", "photo_$itemId.$extension", requestBody)
            val up = apiService.uploadItemImage(itemId, part)
            if (up.isSuccessful) AppLogger.d(TAG, "Photo uploaded for $itemId")
            else AppLogger.w(TAG, "Photo upload rejected ${up.code()} for $itemId")
        } catch (e: Exception) {
            AppLogger.w(TAG, "Photo upload failed for $itemId", e)
        }
    }
    private fun isoNow(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US)
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    companion object { private const val TAG = "ItemRepository" }
}
/*Reference List
Android.developer, 2026. Kotlin coroutines on Android. [online] Available at: https://developer.android.com/kotlin/coroutines [Accessed 19 September 2026]
Android.developer, 2026. Data layer. [online] Available at: https://developer.android.com/topic/architecture/data-layer [Accessed 17 September 2026]
Geeksforgeeks, 2025. Retrofit with Kotlin Coroutine in Android. [online] Available at: https://www.geeksforgeeks.org/kotlin/retrofit-with-kotlin-coroutine-in-android/ [Accessed 20 September 2026]
GitHub, 2025. RetroFit adapter. [online] Available at: https://github.com/lysine-dev/retrofit/tree/trunk/retrofit-adapters [Accessed 18 September 2026]


* */