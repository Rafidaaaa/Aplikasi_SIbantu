package com.example.aplikasi_sibantu.ui.auth

import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.os.Build
import android.os.Bundle
import android.text.InputType
import android.util.Patterns
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.TextView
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
import com.example.aplikasi_sibantu.databinding.ActivityRegisterBinding
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var authRepository: AuthRepository

    private var isPasswordVisible = false
    private var isConfirmPasswordVisible = false
    private var isSubmitting = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            window.isNavigationBarContrastEnforced = false
        }

        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authRepository = AuthRepositoryProvider.get(this)

        applySystemBarInsets()
        setupViews()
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
        binding.tvGoLogin.paintFlags =
            binding.tvGoLogin.paintFlags or Paint.UNDERLINE_TEXT_FLAG

        binding.btnBack.setOnClickListener { finish() }

        binding.btnTogglePassword.setOnClickListener {
            isPasswordVisible = !isPasswordVisible
            applyPasswordVisibility(
                editText = binding.etPassword,
                toggleButton = binding.btnTogglePassword,
                visible = isPasswordVisible,
            )
        }

        binding.btnToggleConfirmPassword.setOnClickListener {
            isConfirmPasswordVisible = !isConfirmPasswordVisible
            applyPasswordVisibility(
                editText = binding.etConfirmPassword,
                toggleButton = binding.btnToggleConfirmPassword,
                visible = isConfirmPasswordVisible,
            )
        }

        binding.btnRegister.setOnClickListener {
            submitRegistration()
        }

        binding.tvGoLogin.setOnClickListener {
            if (!isSubmitting) {
                val intent = Intent(this, LoginActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                }
                startActivity(intent)
                finish()
            }
        }

        binding.etFullName.doAfterTextChanged {
            clearFieldError(binding.boxFullName, binding.tvFullNameError)
            hideGeneralError()
        }
        binding.etEmail.doAfterTextChanged {
            clearFieldError(binding.boxEmail, binding.tvEmailError)
            hideGeneralError()
        }
        binding.etPhone.doAfterTextChanged {
            clearFieldError(binding.boxPhone, binding.tvPhoneError)
            hideGeneralError()
        }
        binding.etPassword.doAfterTextChanged {
            clearFieldError(binding.boxPassword, binding.tvPasswordError)
            hideGeneralError()
        }
        binding.etConfirmPassword.doAfterTextChanged {
            clearFieldError(binding.boxConfirmPassword, binding.tvConfirmPasswordError)
            hideGeneralError()
        }
    }

    private fun applyPasswordVisibility(
        editText: EditText,
        toggleButton: ImageButton,
        visible: Boolean,
    ) {
        val selection = editText.selectionEnd
        editText.inputType = if (visible) {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD
        } else {
            InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
        }
        editText.typeface = binding.etEmail.typeface
        if (selection >= 0) {
            editText.setSelection(selection)
        }
        toggleButton.setImageResource(
            if (visible) R.drawable.ic_eye_off else R.drawable.ic_eye_open,
        )
    }

    private fun submitRegistration() {
        if (isSubmitting) return

        val fullName = binding.etFullName.text?.toString()?.trim().orEmpty()
        val email = binding.etEmail.text?.toString()?.trim().orEmpty()
        val phone = binding.etPhone.text?.toString()?.trim().orEmpty()
        val password = binding.etPassword.text?.toString().orEmpty()
        val confirmPassword = binding.etConfirmPassword.text?.toString().orEmpty()

        var isValid = true

        if (fullName.isEmpty()) {
            showFieldError(
                binding.boxFullName,
                binding.tvFullNameError,
                getString(R.string.error_name_required),
            )
            isValid = false
        }

        if (email.isEmpty()) {
            showFieldError(
                binding.boxEmail,
                binding.tvEmailError,
                getString(R.string.error_email_required),
            )
            isValid = false
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showFieldError(
                binding.boxEmail,
                binding.tvEmailError,
                getString(R.string.error_email_invalid),
            )
            isValid = false
        }

        val digitsOnly = phone.filter { it.isDigit() }
        if (phone.isEmpty()) {
            showFieldError(
                binding.boxPhone,
                binding.tvPhoneError,
                getString(R.string.error_phone_required),
            )
            isValid = false
        } else if (digitsOnly.length < MIN_PHONE_DIGITS) {
            showFieldError(
                binding.boxPhone,
                binding.tvPhoneError,
                getString(R.string.error_phone_invalid),
            )
            isValid = false
        }

        if (password.isEmpty()) {
            showFieldError(
                binding.boxPassword,
                binding.tvPasswordError,
                getString(R.string.error_password_required),
            )
            isValid = false
        } else if (password.length < MIN_PASSWORD_LENGTH) {
            showFieldError(
                binding.boxPassword,
                binding.tvPasswordError,
                getString(R.string.error_password_min),
            )
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            showFieldError(
                binding.boxConfirmPassword,
                binding.tvConfirmPasswordError,
                getString(R.string.error_confirm_password_required),
            )
            isValid = false
        } else if (confirmPassword != password) {
            showFieldError(
                binding.boxConfirmPassword,
                binding.tvConfirmPasswordError,
                getString(R.string.error_confirm_password_mismatch),
            )
            isValid = false
        }

        if (!isValid) return

        hideGeneralError()
        setLoading(true)

        lifecycleScope.launch {
            val result = authRepository.register(fullName, email, phone, password)
            setLoading(false)

            when (result) {
                is AuthResult.Success -> {
                    Toast.makeText(
                        this@RegisterActivity,
                        "Pendaftaran berhasil! Silakan masuk dengan akunmu.",
                        Toast.LENGTH_SHORT,
                    ).show()

                    val loginIntent = Intent(this@RegisterActivity, LoginActivity::class.java).apply {
                        putExtra(LoginActivity.EXTRA_PREFILL_EMAIL, result.user.email)
                        putExtra(LoginActivity.EXTRA_FORCE_RETURNING, true)
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                    }
                    startActivity(loginIntent)
                    finish()
                }
                is AuthResult.Error -> {
                    var showedFieldError = false
                    result.fieldErrors["name"]?.let {
                        showFieldError(binding.boxFullName, binding.tvFullNameError, it)
                        showedFieldError = true
                    }
                    result.fieldErrors["email"]?.let {
                        showFieldError(binding.boxEmail, binding.tvEmailError, it)
                        showedFieldError = true
                    }
                    result.fieldErrors["phone"]?.let {
                        showFieldError(binding.boxPhone, binding.tvPhoneError, it)
                        showedFieldError = true
                    }
                    result.fieldErrors["password"]?.let {
                        showFieldError(binding.boxPassword, binding.tvPasswordError, it)
                        showedFieldError = true
                    }
                    if (!showedFieldError) {
                        showGeneralError(result.message)
                    }
                }
            }
        }
    }

    private fun setLoading(loading: Boolean) {
        isSubmitting = loading
        binding.btnRegister.isEnabled = !loading
        binding.btnRegister.text = getString(
            if (loading) R.string.register_button_loading else R.string.register_button,
        )
        binding.etFullName.isEnabled = !loading
        binding.etEmail.isEnabled = !loading
        binding.etPhone.isEnabled = !loading
        binding.etPassword.isEnabled = !loading
        binding.etConfirmPassword.isEnabled = !loading
        binding.tvGoLogin.isEnabled = !loading
    }

    private fun showFieldError(container: View, errorView: TextView, message: String) {
        container.setBackgroundResource(R.drawable.bg_input_soft_error)
        errorView.text = message
        errorView.visibility = View.VISIBLE
    }

    private fun clearFieldError(container: View, errorView: TextView) {
        container.setBackgroundResource(R.drawable.bg_input_soft_mint)
        errorView.visibility = View.GONE
    }

    private fun showGeneralError(message: String) {
        binding.tvRegisterError.text = message
        binding.tvRegisterError.visibility = View.VISIBLE
    }

    private fun hideGeneralError() {
        binding.tvRegisterError.visibility = View.GONE
    }

    companion object {
        private const val MIN_PASSWORD_LENGTH = 8
        private const val MIN_PHONE_DIGITS = 9
    }
}
