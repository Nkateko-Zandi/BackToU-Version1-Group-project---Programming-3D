package com.emerispretoria.backtou.ui.auth

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.emerispretoria.backtou.BackToUApplication
import com.emerispretoria.backtou.R
import com.emerispretoria.backtou.data.repository.AuthRepository
import com.emerispretoria.backtou.databinding.ActivityLoginBinding
import com.emerispretoria.backtou.ui.main.MainActivity
import com.emerispretoria.backtou.util.AppLogger
import com.emerispretoria.backtou.util.NetworkUtils
import com.emerispretoria.backtou.util.Resource
import com.emerispretoria.backtou.util.Validators
import com.emerispretoria.backtou.util.ViewModelFactory
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignInStatusCodes
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider

/**
 * App entry point. Implements the "user must be able to register and log
 * in to the app using single sign-on (SSO)" requirement via Google
 * Sign-In + Firebase Authentication:
 *
 */
class LoginActivity : AppCompatActivity() {

    //Google Developers (s.a.)
    private lateinit var binding: ActivityLoginBinding
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var authViewModel: AuthViewModel
    private val firebaseAuth: FirebaseAuth by lazy { FirebaseAuth.getInstance() }

    //Method Adopted from Google Developers (s.a.)
    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        handleGoogleSignInResult(task)
    }

    //Method Adopted from Google Developers (s.a.)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        AppLogger.i(TAG, "LoginActivity onCreate")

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

        if (authViewModel.isAlreadyLoggedIn()) {
            AppLogger.i(TAG, "Existing session found, skipping straight to MainActivity")
            goToMain()
            return
        }

        setupGoogleSignIn()
        observeLoginState()

        binding.buttonGoogleSignIn.setOnClickListener {
            AppLogger.d(TAG, "Sign-in with Google tapped")
            if (!NetworkUtils.isOnline(this)) {
                Toast.makeText(this, R.string.login_error_no_network, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            if (!checkPlayServices()) return@setOnClickListener
            signInLauncher.launch(googleSignInClient.signInIntent)
        }

        //Method Adopted from Google Developers (s.a.)
        binding.buttonPasswordSignIn.setOnClickListener {
            val email = binding.editLoginEmail.text?.toString().orEmpty().trim()
            val password = binding.editLoginPassword.text?.toString().orEmpty()

            if (!Validators.isValidEmail(email)) {
                binding.layoutLoginEmail.error = getString(R.string.login_error_invalid_email)
                return@setOnClickListener
            }
            binding.layoutLoginEmail.error = null

            if (password.isBlank()) {
                binding.layoutLoginPassword.error = getString(R.string.create_account_error_password)
                return@setOnClickListener
            }
            binding.layoutLoginPassword.error = null

            if (!NetworkUtils.isOnline(this)) {
                Toast.makeText(this, R.string.login_error_no_network, Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            AppLogger.d(TAG, "Password sign-in tapped")
            authViewModel.loginWithPassword(email, password)
        }

        binding.textCreateAccountLink.setOnClickListener {
            startActivity(Intent(this, com.emerispretoria.backtou.ui.auth.CreateAccountActivity::class.java))
        }
    }

    //Method Adopted from Google Developers (s.a.)
    private fun checkPlayServices(): Boolean {
        val availability = GoogleApiAvailability.getInstance()
            .isGooglePlayServicesAvailable(this)
        if (availability != ConnectionResult.SUCCESS) {
            AppLogger.w(TAG, "Google Play Services unavailable (code=$availability)")
            Toast.makeText(this, R.string.login_error_play_services, Toast.LENGTH_LONG).show()
            return false
        }
        return true
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    //Method Adopted from Google Developers (s.a.)
    private fun handleGoogleSignInResult(task: com.google.android.gms.tasks.Task<com.google.android.gms.auth.api.signin.GoogleSignInAccount>) {
        try {
            val account = task.getResult(ApiException::class.java)
            val idToken = account.idToken
            if (idToken == null) {
                AppLogger.e(TAG, "Google sign-in returned no ID token")
                showError(getString(R.string.login_error_generic))
                return
            }
            AppLogger.i(TAG, "Google sign-in succeeded, exchanging credential with Firebase")
            firebaseSignIn(idToken, account.displayName, account.email)
        } catch (e: ApiException) {
            // SIGN_IN_CANCELLED (12501) is a genuine user dismiss. Anything
            // else - most commonly DEVELOPER_ERROR (10) when this machine's
            // debug SHA-1 isn't registered in Firebase - used to be
            // misreported as "cancelled", hiding the real cause.
            AppLogger.w(TAG, "Google sign-in failed (status=${e.statusCode})", e)
            val message = when (e.statusCode) {
                GoogleSignInStatusCodes.SIGN_IN_CANCELLED ->
                    getString(R.string.login_error_cancelled)
                else -> getString(R.string.login_error_misconfigured)
            }
            showError(message)
        }
    }

    //Method adopted from Google Firebase (s.a.)
    private fun firebaseSignIn(googleIdToken: String, fallbackName: String?, fallbackEmail: String?) {
        setLoading(true)
        val credential = GoogleAuthProvider.getCredential(googleIdToken, null)
        firebaseAuth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val firebaseUser = result.user
                if (firebaseUser == null) {
                    AppLogger.e(TAG, "Firebase sign-in succeeded but returned no user")
                    setLoading(false)
                    showError(getString(R.string.login_error_generic))
                    return@addOnSuccessListener
                }
                AppLogger.i(TAG, "Firebase sign-in succeeded (uid=${firebaseUser.uid}), fetching Firebase ID token")
                firebaseUser.getIdToken(false)
                    .addOnSuccessListener { tokenResult ->
                        val firebaseIdToken = tokenResult.token
                        if (firebaseIdToken == null) {
                            AppLogger.e(TAG, "Firebase getIdToken returned a null token")
                            setLoading(false)
                            showError(getString(R.string.login_error_generic))
                            return@addOnSuccessListener
                        }
                        authViewModel.completeLogin(
                            idToken = firebaseIdToken,
                            fullName = firebaseUser.displayName ?: fallbackName,
                            email = firebaseUser.email ?: fallbackEmail
                        )
                    }
                    .addOnFailureListener { exception ->
                        AppLogger.e(TAG, "Failed to fetch Firebase ID token", exception)
                        setLoading(false)
                        showError(getString(R.string.login_error_generic))
                    }
            }
            .addOnFailureListener { exception ->
                AppLogger.e(TAG, "Firebase sign-in failed", exception)
                setLoading(false)
                showError(getString(R.string.login_error_generic))
            }
    }

    //Google Developers (s.a.)
    private fun observeLoginState() {
        authViewModel.loginState.observe(this) { resource ->
            when (resource) {
                is Resource.Loading -> setLoading(true)
                is Resource.Success -> {
                    setLoading(false)
                    AppLogger.i(TAG, "Backend session established, navigating to MainActivity")
                    goToMain()
                }
                is Resource.Error -> {
                    setLoading(false)
                    showError(resource.message)
                }
            }
        }
    }

    //Google Developers (s.a.)
    private fun setLoading(isLoading: Boolean) {
        binding.progressSignIn.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.textSignInStatus.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        binding.textSignInStatus.text = getString(R.string.login_signing_in)
        binding.buttonGoogleSignIn.isEnabled = !isLoading
    }

    //Google Developers (s.a.)
    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
    }

    //Google Developers (s.a.)
    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }

    //Google Developers (s.a.)
    companion object {
        private const val TAG = "LoginActivity"
    }
}

/**
 * Google Developers (s.a.) Integrating Google Sign-In into your Android app. Available at: https://developers.google.com/identity/sign-in/android (Accessed: 18 September 2026).
 * Google Firebase (s.a.) Authenticate Using Google Sign-In with Android. Available at: https://firebase.google.com/docs/auth/android/google-signin (Accessed: 18 September 2026).
 */