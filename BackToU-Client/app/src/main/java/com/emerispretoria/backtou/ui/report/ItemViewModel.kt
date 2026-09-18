package com.emerispretoria.backtou.ui.report

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.repository.ItemRepository
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import kotlinx.coroutines.launch

/**
 * Member 2 — drives Report Lost/Found screens.
 * Validates locally, then delegates to [ItemRepository].
 */
class ItemViewModel(
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _createState = MutableLiveData<Resource<ItemDto>?>()
    val createState: LiveData<Resource<ItemDto>?> = _createState

    fun createLostItem(
        name: String,
        description: String,
        categoryId: Int?,
        locationId: Int?,
        dateReported: String,
        photos: List<String> = emptyList()
    ) = createItem("LOST", name, description, categoryId, locationId, dateReported, null, photos)

    fun createFoundItem(
        name: String,
        description: String,
        categoryId: Int?,
        locationId: Int?,
        dateReported: String,
        safeCollectionLocation: String?,
        photos: List<String> = emptyList()
    ) = createItem("FOUND", name, description, categoryId, locationId, dateReported, safeCollectionLocation, photos)

    private fun createItem(
        type: String,
        name: String,
        description: String,
        categoryId: Int?,
        locationId: Int?,
        dateReported: String,
        safeCollectionLocation: String?,
        photos: List<String>
    ) {
        val validation = validate(type, name, description, dateReported, safeCollectionLocation)
        if (validation != null) {
            _createState.value = Resource.Error(validation)
            return
        }
        if (photos.size > 3) {
            _createState.value = Resource.Error("You can attach up to 3 photos.")
            return
        }

        _createState.value = Resource.Loading
        viewModelScope.launch {
            AppLogger.d(TAG, "Creating $type item name=$name")
            val result = itemRepository.createItem(
                type = type,
                name = name,
                description = description,
                categoryId = categoryId,
                locationId = locationId,
                dateReported = dateReported,
                safeCollectionLocation = safeCollectionLocation,
                imageUrls = photos
            )
            _createState.value = result
            if (result is Resource.Success) AppLogger.i(TAG, "Create $type success id=${result.data.id} fromCache=${result.fromCache}")
            else AppLogger.w(TAG, "Create $type failed: ${(result as? Resource.Error)?.message}")
        }
    }

    private fun validate(type: String, name: String, desc: String, date: String, safeLoc: String?): String? {
        if (name.trim().length !in 2..200) return "Enter a valid item name (2-200 chars)."
        if (desc.trim().isEmpty() || desc.trim().length > 2000) return "Description required (max 2000 chars)."
        if (date.isBlank()) return "Date is required."
        // Simple yyyy-MM-dd check
        if (!Regex("""\d{4}-\d{2}-\d{2}""").matches(date)) return "Date must be yyyy-MM-dd."
        if (type !in listOf("LOST", "FOUND")) return "Type must be LOST or FOUND."
        if (type == "FOUND" && safeLoc.isNullOrBlank().not() && safeLoc!!.length > 500) return "Collection location too long."
        return null
    }

    fun consumeCreateState() { _createState.value = null }

    companion object { private const val TAG = "ItemViewModel" }
}
