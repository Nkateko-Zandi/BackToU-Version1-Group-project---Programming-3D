package com.emerispretoria.backtou.data.repository

import com.emerispretoria.backtou.data.local.dao.SettingsDao
import com.emerispretoria.backtou.data.local.entity.SettingsEntity
import com.emerispretoria.backtou.data.remote.ApiService
import com.emerispretoria.backtou.data.remote.dto.SettingsDto
import com.emerispretoria.backtou.data.session.SessionManager
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import java.io.IOException

/**
 * Backs the Settings screen. Reads/writes go through `GET/PUT
 * /api/users/settings` and are always mirrored into Room so preferences
 * are available offline. If a save happens without connectivity, it is
 * kept locally with `isSynced = false` and [pushPendingChanges] retries it
 * next time the repository gets a chance to talk to the server (called
 * opportunistically from [getSettings]) - a small-scale version of the
 * "offline mode with sync" requirement, scoped to this member's feature.
 */
class SettingsRepository(
    private val apiService: ApiService,
    private val settingsDao: SettingsDao,
    private val sessionManager: SessionManager
) {

    suspend fun getSettings(): Resource<SettingsEntity> {
        pushPendingChanges()

        val userId = sessionManager.getUserId() ?: return Resource.Error("Not signed in.")

        return try {
            val response = apiService.getSettings()
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val entity = body.toEntity(userId, isSynced = true)
                settingsDao.upsert(entity)
                Resource.Success(entity)
            } else {
                AppLogger.w(TAG, "getSettings rejected: HTTP ${response.code()}")
                fallbackToCache(userId, "Couldn't load settings (HTTP ${response.code()}).")
            }
        } catch (io: IOException) {
            AppLogger.w(TAG, "getSettings failed - no network, using cache", io)
            fallbackToCache(userId, "No internet connection.")
        } catch (t: Throwable) {
            AppLogger.e(TAG, "getSettings failed unexpectedly", t)
            fallbackToCache(userId, "Something went wrong loading settings.")
        }
    }

    suspend fun saveSettings(settings: SettingsEntity): Resource<SettingsEntity> {
        return try {
            val response = apiService.updateSettings(settings.toDto())
            val body = response.body()

            if (response.isSuccessful && body != null) {
                val entity = body.toEntity(settings.userId, isSynced = true)
                settingsDao.upsert(entity)
                AppLogger.i(TAG, "Settings saved for user id=${settings.userId}")
                Resource.Success(entity)
            } else {
                AppLogger.w(TAG, "saveSettings rejected: HTTP ${response.code()}")
                Resource.Error("Couldn't save settings (HTTP ${response.code()}).")
            }
        } catch (io: IOException) {
            // No network: keep the change locally and mark it for a retry later,
            // rather than losing what the user just picked.
            val pending = settings.copy(isSynced = false)
            settingsDao.upsert(pending)
            AppLogger.w(TAG, "saveSettings failed - no network, queued for later sync", io)
            Resource.Success(pending, fromCache = true)
        } catch (t: Throwable) {
            AppLogger.e(TAG, "saveSettings failed unexpectedly", t)
            Resource.Error("Something went wrong saving settings.", t)
        }
    }

    private suspend fun pushPendingChanges() {
        val pending = settingsDao.getUnsyncedSettings() ?: return
        try {
            val response = apiService.updateSettings(pending.toDto())
            if (response.isSuccessful) {
                settingsDao.upsert(pending.copy(isSynced = true))
                AppLogger.i(TAG, "Synced previously offline settings change")
            }
        } catch (io: IOException) {
            AppLogger.d(TAG, "Still offline - pending settings change not synced yet")
        }
    }

    private suspend fun fallbackToCache(userId: Int, errorMessage: String): Resource<SettingsEntity> {
        val cached = settingsDao.getSettingsOnce(userId)
        return if (cached != null) {
            Resource.Success(cached, fromCache = true)
        } else {
            Resource.Error(errorMessage)
        }
    }

    companion object {
        private const val TAG = "SettingsRepository"
    }
}

fun SettingsDto.toEntity(userId: Int, isSynced: Boolean) = SettingsEntity(
    userId = userId,
    biometricEnabled = biometricEnabled,
    notificationsEnabled = notificationsEnabled,
    lostItemAlerts = lostItemAlerts,
    matchAlerts = matchAlerts,
    preferredLanguage = preferredLanguage,
    theme = theme,
    isSynced = isSynced
)

fun SettingsEntity.toDto() = SettingsDto(
    biometricEnabled = biometricEnabled,
    notificationsEnabled = notificationsEnabled,
    lostItemAlerts = lostItemAlerts,
    matchAlerts = matchAlerts,
    preferredLanguage = preferredLanguage,
    theme = theme
)