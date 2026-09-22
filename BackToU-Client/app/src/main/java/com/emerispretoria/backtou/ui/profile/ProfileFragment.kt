package com.emerispretoria.backtou.ui.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.local.entity.UserEntity
import com.emerispretoria.backtou.data.repository.AuthRepository
import com.emerispretoria.backtou.data.repository.UserRepository
import com.emerispretoria.backtou.databinding.FragmentProfileBinding
import com.emerispretoria.backtou.ui.auth.LoginActivity
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth

/**
 * "Create and connect the User Profile screen"
 * Class adopted from Android Developers (2026) & Android Developers (s.a.)
 */
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!

    private lateinit var viewModel: ProfileViewModel
    private var isEditing = false

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }
    //adopted from Android Developers (s.a.)
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        AppLogger.d(TAG, "ProfileFragment onViewCreated")

        val app = requireActivity().application as BackToUApplication
        val userRepository = UserRepository(app.apiService, app.database.userDao(), app.sessionManager)
        val authRepository = AuthRepository(app.apiService, app.database.userDao(), app.sessionManager)
        viewModel = ViewModelProvider(
            this,
            ViewModelFactory { ProfileViewModel(userRepository, authRepository) }
        )[ProfileViewModel::class.java]

        binding.toolbarProfile.setNavigationOnClickListener {
            findNavController().navigateUp()
        }

        binding.swipeRefreshProfile.setOnRefreshListener {
            AppLogger.d(TAG, "Pull-to-refresh triggered on Profile")
            viewModel.loadProfile()
        }

        binding.buttonEditSave.setOnClickListener {
            if (isEditing) submitEdit() else enterEditMode()
        }
        binding.buttonCancelEdit.setOnClickListener { exitEditMode() }
        binding.buttonLogout.setOnClickListener { confirmLogout() }

        observeViewModel()
        viewModel.loadProfile()
    }

    //Adopted from Android Developers (2026)
    private fun observeViewModel() {
        viewModel.profileState.observe(viewLifecycleOwner) { resource ->
            binding.swipeRefreshProfile.isRefreshing = false
            when (resource) {
                is Resource.Loading -> binding.progressProfile.visibility = View.VISIBLE
                is Resource.Success -> {
                    binding.progressProfile.visibility = View.GONE
                    bindUser(resource)
                }
                is Resource.Error -> {
                    binding.progressProfile.visibility = View.GONE
                    showMessage(resource.message)
                }
            }
        }

        viewModel.saveState.observe(viewLifecycleOwner) { resource ->
            when (resource) {
                is Resource.Loading -> binding.buttonEditSave.isEnabled = false
                is Resource.Success -> {
                    binding.buttonEditSave.isEnabled = true
                    exitEditMode()
                    showMessage(getString(R.string.profile_saved))
                    viewModel.consumeSaveState()
                }
                is Resource.Error -> {
                    binding.buttonEditSave.isEnabled = true
                    showMessage(resolveValidationMessage(resource.message))
                    viewModel.consumeSaveState()
                }
                null -> Unit
            }
        }

        viewModel.logoutComplete.observe(viewLifecycleOwner) { done ->
            if (done == true) {
                AppLogger.i(TAG, "Logout complete, signing out of Google/Firebase and returning to LoginActivity")
                signOutOfGoogleAndFirebase()
                returnToLogin()
            }
        }
    }

    private fun bindUser(resource: Resource.Success<UserEntity>) {
        val user = resource.data
        binding.editFullName.setText(user.fullName)
        binding.editEmail.setText(user.email)
        binding.editPhone.setText(user.phoneNumber.orEmpty())
        binding.editCampus.setText(user.campusName.orEmpty())
        binding.textOfflineBadge.visibility = if (resource.fromCache) View.VISIBLE else View.GONE
        if (resource.fromCache) {
            showMessage(getString(R.string.profile_load_error))
        }
    }

    private fun enterEditMode() {
        isEditing = true
        binding.editFullName.isEnabled = true
        binding.editPhone.isEnabled = true
        binding.buttonEditSave.text = getString(R.string.profile_save)
        binding.buttonCancelEdit.visibility = View.VISIBLE
    }

    private fun exitEditMode() {
        isEditing = false
        binding.editFullName.isEnabled = false
        binding.editPhone.isEnabled = false
        binding.buttonEditSave.text = getString(R.string.profile_edit)
        binding.buttonCancelEdit.visibility = View.GONE
        // Discard any unsaved edits by re-rendering the last known-good state.
        (viewModel.profileState.value as? Resource.Success)?.let { bindUser(it) }
    }

    private fun submitEdit() {
        val fullName = binding.editFullName.text?.toString().orEmpty()
        val phone = binding.editPhone.text?.toString().orEmpty()
        val campusId = (viewModel.profileState.value as? Resource.Success)?.data?.campusId
        AppLogger.d(TAG, "Submitting profile edit")
        viewModel.saveProfile(fullName, phone, campusId)
    }
    //Adopted from Android Developers (2026)
    private fun confirmLogout() {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.profile_logout_confirm_title)
            .setMessage(R.string.profile_logout_confirm_message)
            .setPositiveButton(R.string.profile_logout) { _, _ ->
                AppLogger.i(TAG, "User confirmed logout")
                viewModel.logout()
            }
            .setNegativeButton(R.string.common_cancel, null)
            .show()
    }

    private fun signOutOfGoogleAndFirebase() {
        FirebaseAuth.getInstance().signOut()
        GoogleSignIn.getClient(
            requireContext(),
            GoogleSignInOptions.DEFAULT_SIGN_IN
        ).signOut()
    }
    //Adopted from Android Developers (s.a)
    private fun returnToLogin() {
        val intent = Intent(requireActivity(), LoginActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        startActivity(intent)
        requireActivity().finish()
    }
    //Adopted from Android Developers (s.a)
    private fun resolveValidationMessage(key: String): String = when (key) {
        ProfileViewModel.VALIDATION_NAME_ERROR -> getString(R.string.error_invalid_name)
        ProfileViewModel.VALIDATION_PHONE_ERROR -> getString(R.string.error_invalid_phone)
        else -> key
    }

    //Adopted from Android Developers (2026)
    private fun showMessage(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "ProfileFragment"
    }
}
/**
 * Android Developers (s.a.) ViewModel overview. Available at: https://developer.android.com/topic/libraries/architecture/viewmodel (Accessed: 19 September 2026).
 * Android Developers (2026) LiveData overview. Available at: https://developer.android.com/topic/libraries/architecture/livedata (Accessed: 19 September 2026).
 */