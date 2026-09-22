package com.emerispretoria.backtou.ui.auth

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.repository.AuthRepository
import com.emerispretoria.backtou.databinding.ActivityCreateAccountBinding
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.NetworkUtils
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.ViewModelFactory
import com.emerispretoria.backtou.util.Validators

/** Standalone email + password sign-up path, alongside Google Sign-In on [LoginActivity]. */
class CreateAccountActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCreateAccountBinding
    private lateinit var authViewModel: AuthViewModel

    //Method adopted from Google Developers (s.a.)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityCreateAccountBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppLogger.i(TAG, "CreateAccountActivity onCreate")

        val app = application as BackToUApplication
        val authRepository = AuthRepository(
            apiService = app.apiService,
            userDao = app.database.userDao(),
            sessionManager = app.sessionManager
        )
        authViewModel = ViewModelProvider(
            this,
            ViewModelFactory { AuthViewModel(authRepository) }
        )[AuthViewModel::class.java]

        observeState()

        binding.buttonCreateAccount.setOnClickListener { attemptCreateAccount() }
        binding.textAlreadyHaveAccount.setOnClickListener { finish() }
    }

    //Method adopted from Google Developers (s.a.)
    private fun attemptCreateAccount() {
        val fullName = binding.editFullName.text?.toString().orEmpty().trim()
        val email = binding.editEmail.text?.toString().orEmpty().trim()
        val password = binding.editPassword.text?.toString().orEmpty()
        val confirmPassword = binding.editConfirmPassword.text?.toString().orEmpty()

        if (!Validators.isValidFullName(fullName)) {
            binding.layoutFullName.error = getString(R.string.create_account_error_name)
            return
        }
        binding.layoutFullName.error = null

        if (!Validators.isValidEmail(email)) {
            binding.layoutEmail.error = getString(R.string.create_account_error_email)
            return
        }
        binding.layoutEmail.error = null

        if (!Validators.isValidPassword(password)) {
            binding.layoutPassword.error = getString(R.string.create_account_error_password)
            return
        }
        binding.layoutPassword.error = null

        if (password != confirmPassword) {
            binding.layoutConfirmPassword.error = getString(R.string.create_account_error_password_mismatch)
            return
        }
        binding.layoutConfirmPassword.error = null

        if (!NetworkUtils.isOnline(this)) {
            Toast.makeText(this, R.string.login_error_no_network, Toast.LENGTH_LONG).show()
            return
        }

        AppLogger.d(TAG, "Create account tapped")
        authViewModel.register(fullName, email, password)
    }

    //Method adopted from Google Developers (s.a.)
    private fun observeState() {
        authViewModel.registerState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> {
                    setLoading(false)
                    AppLogger.i(TAG, "Account created, returning to LoginActivity to sign in")
                    Toast.makeText(this, R.string.create_account_success, Toast.LENGTH_LONG).show()
                    finish()
                }
                is Resource.Error -> {
                    setLoading(false)
                    Toast.makeText(this, resource.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    //Google Developers (s.a.)
    private fun setLoading(isLoading: Boolean) {
        binding.progressCreateAccount.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.buttonCreateAccount.isEnabled = !isLoading
    }

    //Google Developers (s.a.)
    companion object {
        private const val TAG = "CreateAccountActivity"
    }
}

/**reference
 * Google Developers (s.a.) Integrating Google Sign-In into your Android app. Available at: https://developers.google.com/identity/sign-in/android (Accessed: 22 September 2026).
 */