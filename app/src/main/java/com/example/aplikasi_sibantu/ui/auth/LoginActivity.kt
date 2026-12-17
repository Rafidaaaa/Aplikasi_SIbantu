package com.example.aplikasi_sibantu.ui.auth

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.widget.doAfterTextChanged
import androidx.lifecycle.lifecycleScope
import com.example.aplikasi_sibantu.R
import com.example.aplikasi_sibantu.data.auth.AuthRepository
import com.example.aplikasi_sibantu.data.auth.AuthRepositoryProvider
import com.example.aplikasi_sibantu.data.auth.AuthResult
import com.example.aplikasi_sibantu.databinding.ActivityLoginBinding
import com.example.aplikasi_sibantu.ui.main.MainActivity
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authRepository: AuthRepository
    private var isPasswordVisible = false
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authRepository = AuthRepositoryProvider.get(this)

        applySystemBarInsets()
        setupViews()
        applyInitialState(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyInitialState(intent)
    }

    private fun applySystemBarInsets() {
        ViewCompat.setOnApplyWindowInsetsListener(binding.contentContainer) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                maxOf(systemBars.bottom, ime.bottom),
            )
            insets
        }
    }

    private fun setupViews() {
        binding.tvGoRegister.paintFlags =
            binding.tvGoRegister.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        binding.btnBack.setOnClickListener { finish() }

        binding.btnTogglePassword.setOnClickListener {
            togglePasswordVisibility()
        }

        binding.tvForgotPassword.setOnClickListener {
            Toast.makeText(
                this,
                "Fitur lupa password belum tersedia di server saat ini",
                Toast.LENGTH_SHORT,
            ).show()
        }

        binding.tvGoRegister.setOnClickListener {
            if (!isSubmitting) {
                startActivity(Intent(this, RegisterActivity::class.java))
            }
        }

        binding.btnLogin.setOnClickListener {
            submitLogin()
        }

        binding.etEmail.doAfterTextChanged {
            clearEmailError()
            hideAuthError()
        }
        binding.etPassword.doAfterTextChanged {
            clearPasswordError()
            hideAuthError()
        }
    }

    private fun applyInitialState(currentIntent: Intent?) {
        val forceReturning = currentIntent?.getBooleanExtra(EXTRA_FORCE_RETURNING, false) ?: false
        val isReturning = forceReturning || authRepository.isReturningUser()

        binding.tvLoginTitle.text = getString(
            if (isReturning) R.string.login_title_returning else R.string.login_title_new,
        )

        val prefillEmail = currentIntent?.getStringExtra(EXTRA_PREFILL_EMAIL)
        if (!prefillEmail.isNullOrBlank()) {
            binding.etEmail.setText(prefillEmail)
            binding.etPassword.setText("")
            binding.etPassword.requestFocus()
        } else if (isReturning) {
            val remembered = authRepository.getRememberedEmail()
            if (!remembered.isNullOrBlank()) {
                binding.etEmail.setText(remembered)
                binding.cbRememberMe.isChecked = true
            }
        }
        clearEmailError()
        clearPasswordError()
        hideAuthError()
    }

    private fun togglePasswordVisibility() {
        isPasswordVisible = !isPasswordVisible
        val selection = binding.etPassword.selectionEnd
        binding.etPassword.inputType = if (isPasswordVisible) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        binding.etPassword.typeface = binding.etEmail.typeface
        if (selection >= 0) {
            binding.etPassword.setSelection(selection)
        }
        binding.btnTogglePassword.setImageResource(
            if (isPasswordVisible) R.drawable.ic_eye_off else R.drawable.ic_eye_open,
        )
    }

    private fun submitLogin() {
        if (isSubmitting) return

        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        var isValid = true

        if (email.isEmpty()) {
            showEmailError(getString(R.string.error_email_required))
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showEmailError(getString(R.string.error_email_invalid))
            isValid = false
        } else {
            clearEmailError()
        }

        if (password.isEmpty()) {
            showPasswordError(getString(R.string.error_password_required))
            isValid = false
        } else if (password.length < MIN_PASSWORD_LENGTH) {
            showPasswordError(getString(R.string.error_password_min))
            isValid = false
        } else {
            clearPasswordError()
        }

        if (!isValid) return

        hideAuthError()
        setLoading(true)

        val rememberMe = binding.cbRememberMe.isChecked
        lifecycleScope.launch {
            val result = authRepository.login(email, password, rememberMe)
            setLoading(false)

            when (result) {
                is AuthResult.Success -> {
                    val homeIntent = Intent(this@LoginActivity, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    }
                    startActivity(homeIntent)
                    finish()
                }
                is AuthResult.Error -> {
                    var showedFieldError = false
                    result.fieldErrors["email"]?.let {
                        showEmailError(it)
                        showedFieldError = true
                    }
                    result.fieldErrors["password"]?.let {
                        showPasswordError(it)
                        showedFieldError = true
                    }
                    if (!showedFieldError) {
                        showAuthError(result.message)
                    }
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        isSubmitting = loading
        binding.btnLogin.isEnabled = !loading
        binding.btnLogin.text = getString(
            if (loading) R.string.login_button_loading else R.string.login_button,
        )
        binding.etEmail.isEnabled = !loading
        binding.etPassword.isEnabled = !loading
        binding.cbRememberMe.isEnabled = !loading
        binding.tvGoRegister.isEnabled = !loading
    }

    private fun showEmailError(message: String) {
        binding.boxEmail.setBackgroundResource(R.drawable.bg_input_soft_error)
        binding.tvEmailError.text = message
        binding.tvEmailError.visibility = View.VISIBLE
    }

    private fun clearEmailError() {
        binding.boxEmail.setBackgroundResource(R.drawable.bg_field_outlined)
        binding.tvEmailError.visibility = View.GONE
    }

    private fun showPasswordError(message: String) {
        binding.boxPassword.setBackgroundResource(R.drawable.bg_input_soft_error)
        binding.tvPasswordError.text = message
        binding.tvPasswordError.visibility = View.VISIBLE
    }

    private fun clearPasswordError() {
        binding.boxPassword.setBackgroundResource(R.drawable.bg_field_outlined)
        binding.tvPasswordError.visibility = View.GONE
    }

    private fun showAuthError(message: String) {
        binding.tvAuthError.text = message
        binding.tvAuthError.visibility = View.VISIBLE
    }

    private fun hideAuthError() {
        binding.tvAuthError.visibility = View.GONE
    }

    companion object {
        const val EXTRA_PREFILL_EMAIL = "extra_prefill_email"
        const val EXTRA_FORCE_RETURNING = "extra_force_returning"
        private const val MIN_PASSWORD_LENGTH = 8
    }
}
