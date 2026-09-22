package com.emerispretoria.backtou.ui.settings

import android.content.pm.PackageManager
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.BuildConfig
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.local.entity.SettingsEntity
import com.emerispretoria.backtou.data.repository.SettingsRepository
import com.emerispretoria.backtou.databinding.FragmentSettingsBinding
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.material.snackbar.Snackbar

/**
 * "Create the Settings screen" + "allow users to change and save user
 * preferences"
 * Class adopted from Android Developers (s.a.) & Android Developers (2026)
 */
class SettingsFragment : Fragment() {

    private var _binding: FragmentSettingsBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: SettingsViewModel

    private val languageCodes = listOf("en", "af", "zu")
    private val themeCodes = listOf("SYSTEM", "LIGHT", "DARK")

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingsBinding.inflate(inflater, container, false)
        return binding.root
    }
    //Adopted from Android Developers (s.a.)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "SettingsFragment onViewCreated")

        val app = requireActivity().application as BackToUApplication
        val userId = app.sessionManager.getUserId()
        if (userId == null) {
            AppLogger.e(TAG, "SettingsFragment reached with no signed-in user")
            return
        }

        val settingsRepository = SettingsRepository(app.apiService, app.database.settingsDao(), app.sessionManager)
        viewModel = ViewModelProvider(
            this,
            ViewModelFactory { SettingsViewModel(settingsRepository, userId) }
        )[SettingsViewModel::class.java]

        binding.textAppVersion.text = BuildConfig.VERSION_NAME
        checkBiometricHardware()

        binding.rowViewProfile.setOnClickListener {
            findNavController().navigate(R.id.action_settings_to_profile)
        }
        binding.buttonSaveSettings.setOnClickListener { saveCurrentSelections() }

        observeViewModel()
        viewModel.loadSettings()
    }
    //Adopted from Android Developers (s.a.)
    private fun observeViewModel() {
        viewModel.settingsState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.progressSettings.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressSettings.visibility = View.GONE
                    applyToUi(resource.data)
                    if (resource.fromCache) {
                        showMessage(getString(R.string.profile_offline_badge))
                    }
                }
                is Resource.Error -> {
                    binding.progressSettings.visibility = View.GONE
                    showMessage(resource.message)
                }
            }
        }

        viewModel.saveState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.buttonSaveSettings.isEnabled = false
                is Resource.Success -> {
                    binding.buttonSaveSettings.isEnabled = true
                    applyThemeChoice(resource.data.theme)
                    showMessage(getString(R.string.settings_saved))
                    viewModel.consumeSaveState()
                }
                is Resource.Error -> {
                    binding.buttonSaveSettings.isEnabled = true
                    showMessage(getString(R.string.settings_save_error))
                    viewModel.consumeSaveState()
                }
                null -> Unit
            }
        }
    }
    //Adopted from Android Developers (2026)
    private fun applyToUi(settings: SettingsEntity) {
        binding.switchBiometric.isChecked = settings.biometricEnabled
        binding.switchNotifications.isChecked = settings.notificationsEnabled
        binding.switchLostAlerts.isChecked = settings.lostItemAlerts
        binding.switchMatchAlerts.isChecked = settings.matchAlerts
        binding.spinnerLanguage.setSelection(
            languageCodes.indexOf(settings.preferredLanguage).coerceAtLeast(0)
        )
        binding.spinnerTheme.setSelection(
            themeCodes.indexOf(settings.theme).coerceAtLeast(0)
        )
    }
    //Adopted from Android Developers (s.a.)
    private fun saveCurrentSelections() {
        AppLogger.d(TAG, "Save settings tapped")
        viewModel.saveSettings(
            biometricEnabled = binding.switchBiometric.isChecked,
            notificationsEnabled = binding.switchNotifications.isChecked,
            lostItemAlerts = binding.switchLostAlerts.isChecked,
            matchAlerts = binding.switchMatchAlerts.isChecked,
            preferredLanguage = languageCodes[binding.spinnerLanguage.selectedItemPosition],
            theme = themeCodes[binding.spinnerTheme.selectedItemPosition]
        )
    }
    //Adopted from Android Developers (2026)
    private fun applyThemeChoice(theme: String) {
        val mode = when (theme) {
            "LIGHT" -> AppCompatDelegate.MODE_NIGHT_NO
            "DARK" -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }
    //Adopted from Android Developers (s.a.)
    private fun checkBiometricHardware() {
        val hasBiometricHardware = requireContext().packageManager
            .hasSystemFeature(PackageManager.FEATURE_FINGERPRINT)
        if (!hasBiometricHardware) {
            binding.switchBiometric.isEnabled = false
            binding.textBiometricUnavailable.visibility = View.VISIBLE
            AppLogger.i(TAG, "Device has no biometric hardware - biometric toggle disabled")
        }
    }
    //Adopted from Android Developers (s.a.)
    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "SettingsFragment"
    }
}
/**
 * Android Developers (s.a.) ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 19 September 2026).
 * Android Developers (2026) LiveData overview. Available at: https://developer.android.com/topic/libraries/architecture/livedata (Accessed: 19 September 2026).
 */