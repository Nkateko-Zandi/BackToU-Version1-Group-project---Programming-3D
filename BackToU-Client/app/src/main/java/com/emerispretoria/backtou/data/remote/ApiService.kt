package com.emerispretoria.backtou.data.remote

import com.emerispretoria.backtou.data.remote.dto.CreateItemRequest
import com.emerispretoria.backtou.data.remote.dto.ItemDto
import com.emerispretoria.backtou.data.remote.dto.LoginRequest
import com.emerispretoria.backtou.data.remote.dto.LoginResponse
import com.emerispretoria.backtou.data.remote.dto.MessageDto
import com.emerispretoria.backtou.data.remote.dto.NotificationDto
import com.emerispretoria.backtou.data.remote.dto.PasswordLoginRequest
import com.emerispretoria.backtou.data.remote.dto.RegisterRequest
import com.emerispretoria.backtou.data.remote.dto.SendMessageRequest
import com.emerispretoria.backtou.data.remote.dto.SettingsDto
import com.emerispretoria.backtou.data.remote.dto.SyncItemsRequest
import com.emerispretoria.backtou.data.remote.dto.UpdateProfileRequest
import com.emerispretoria.backtou.data.remote.dto.UserDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Single Retrofit contract for the whole app, matching the "Endpoint
 * Specification" table in the Part 1 design document.
 * interface Adopted from Square Inc (2026).
 */
interface ApiService {

    // Auth / Profile / Settings

    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>
    @POST("api/auth/register")

    suspend fun register(@Body request: RegisterRequest): Response<LoginResponse>

    @POST("api/auth/login-password")
    suspend fun loginWithPassword(@Body request: PasswordLoginRequest): Response<LoginResponse>
    @GET("api/users/me")
    suspend fun getCurrentUser(): Response<UserDto>

    @PUT("api/users/me")
    suspend fun updateCurrentUser(@Body request: UpdateProfileRequest): Response<UserDto>

    @GET("api/users/settings")
    suspend fun getSettings(): Response<SettingsDto>

    @PUT("api/users/settings")
    suspend fun updateSettings(@Body request: SettingsDto): Response<SettingsDto>

    // Lost/Found reporting

    @GET("api/items/categories")
    suspend fun getCategories(): Response<List<com.emerispretoria.backtou.data.remote.dto.CategoryDto>>

    @GET("api/items/locations")
    suspend fun getLocations(): Response<List<com.emerispretoria.backtou.data.remote.dto.LocationDto>>

    @GET("api/items/campuses")
    suspend fun getCampuses(): Response<List<com.emerispretoria.backtou.data.remote.dto.CampusDto>>

    @GET("api/items")
    suspend fun getItems(): Response<List<ItemDto>>

    @POST("api/items")
    suspend fun createItem(@Body request: CreateItemRequest): Response<ItemDto>

    @GET("api/items/{id}")
    suspend fun getItem(@Path("id") id: Int): Response<ItemDto>

    @PUT("api/items/{id}")
    suspend fun updateItem(@Path("id") id: Int, @Body request: CreateItemRequest): Response<ItemDto>

    @DELETE("api/items/{id}")
    suspend fun deleteItem(@Path("id") id: Int): Response<Unit>

    @Multipart
    @POST("api/items/{id}/images")
    suspend fun uploadItemImage(@Path("id") itemId: Int,@Part file: MultipartBody.Part): Response<Unit>

    // Browse / search / recovery

    @GET("api/items/search")
    suspend fun searchItems(
        @Query("keyword") keyword: String? = null,
        @Query("category") categoryId: Int? = null,
        @Query("campus") campusId: Int? = null,
        @Query("type") type: String? = null,
        @Query("date") date: String? = null
    ): Response<List<ItemDto>>

    // Messaging (shared)

    @GET("api/messages")
    suspend fun getMessages(@Query("chatId") chatId: Int): Response<List<MessageDto>>

    @POST("api/messages")
    suspend fun sendMessage(@Body request: SendMessageRequest): Response<MessageDto>

    // Notifications (shared)

    @GET("api/notifications")
    suspend fun getNotifications(): Response<List<NotificationDto>>

    @PUT("api/notifications/{id}/read")
    suspend fun markNotificationRead(@Path("id") id: Int): Response<Unit>

    // Offline sync

    @POST("api/sync/items")
    suspend fun syncOfflineItems(@Body request: SyncItemsRequest): Response<List<ItemDto>>
}
/** References
 * Square Inc., 2026. Retrofit. Available at: https://square.github.io/retrofit/ (Accessed: 19 September 2026).
 */