package com.emerispretoria.backtou.data.repository

import com.emerispretoria.backtou.data.local.dao.UserDao
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.remote.ApiService
import com.emerispretoria.backtou.data.remote.dto.UpdateProfileRequest
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import java.io.IOException

/**
 * Backs the Profile screen:
 * Class adopted from Android Developers (2026)
 */
class UserRepository(
    private val apiService: ApiService,
    private val userDao: UserDao,
    private val sessionManager: SessionManager
) {

    suspend fun getProfile(): Resource<UserEntity> {
        val userId = sessionManager.getUserId()
        return try {
            val response = apiService.getCurrentUser()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val entity = body.toEntity()
                userDao.upsert(entity)
                Resource.Success(entity)
            } else {
                AppLogger.w(TAG, "getCurrentUser rejected: HTTP ${response.code()}")
                fallbackToCache(userId, "Couldn't load your profile (HTTP ${response.code()}).")
            }
        } catch (io: IOException) {
            AppLogger.w(TAG, "getCurrentUser failed - no network, using cache", io)
            fallbackToCache(userId, "No internet connection.")
        } catch (t: Throwable) {
            AppLogger.e(TAG, "getCurrentUser failed unexpectedly", t)
            fallbackToCache(userId, "Something went wrong loading your profile.")
        }
    }

//Android Developers (2026)
    suspend fun updateProfile(
        fullName: String,
        phoneNumber: String?,
        campusId: Int?
    ): Resource<UserEntity> {
        return try {
            val response = apiService.updateCurrentUser(
                UpdateProfileRequest(fullName, phoneNumber, campusId)
            )
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val entity = body.toEntity()
                userDao.upsert(entity)
                AppLogger.i(TAG, "Profile updated for user id=${body.id}")
                Resource.Success(entity)
            } else {
                AppLogger.w(TAG, "updateProfile rejected: HTTP ${response.code()}")
                Resource.Error("Couldn't save your profile (HTTP ${response.code()}).")
            }
        } catch (io: IOException) {
            AppLogger.e(TAG, "updateProfile failed - no network", io)
            Resource.Error("No internet connection. Your changes were not saved.", io)
        } catch (t: Throwable) {
            AppLogger.e(TAG, "updateProfile failed unexpectedly", t)
            Resource.Error("Something went wrong saving your profile.", t)
        }
    }

    //Android Developers (2026)
    private suspend fun fallbackToCache(userId: Int?, errorMessage: String): Resource<UserEntity> {
        val cached = userId?.let { userDao.getUserOnce(it) }
        return if (cached != null) {
            AppLogger.i(TAG, "Serving cached profile for user id=$userId")
            Resource.Success(cached, fromCache = true)
        } else {
            Resource.Error(errorMessage)
        }
    }

    //Android Developers (2026)
    companion object {
        private const val TAG = "UserRepository"
    }
}
/** Reference
 * Android Developers., 2026. Guide to app architecture. Available at: https://developer.android.com/topic/architecture (Accessed: 19 September 2026).
 */