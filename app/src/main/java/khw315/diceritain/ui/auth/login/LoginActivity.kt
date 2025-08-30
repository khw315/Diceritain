package khw315.diceritain.ui.auth.login

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityLoginBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.auth.register.RegisterActivity
import khw315.diceritain.ui.main.StoryActivity
import khw315.diceritain.ui.settings.SettingsViewModel
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.MyEditText
import khw315.diceritain.utils.ResultState
import khw315.diceritain.utils.Validators
import khw315.diceritain.utils.firstMessage
import khw315.diceritain.utils.applySystemBarsPadding

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel by viewModels<LoginViewModel> { ViewModelFactory.getInstance(this) }
    private val settingsViewModel by viewModels<SettingsViewModel> { ViewModelFactory.getInstance(this) }
    private val emailPattern = MyEditText.EMAIL_PATTERN

    // State needed to display a loading spinner on the login button
    private var originalLoginText: CharSequence? = null
    private var loginSpinner: CircularProgressDrawable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        observeViewModel()
        observeTheme()
        setupAction()
        setupLiveValidation()
        playAnimation()
    }

    private fun setupAction() = with(binding) {
        loginButton.setOnClickListener {
            val emailValue = edLoginEmail.text?.toString()?.trim().orEmpty()
            val passwordValue = edLoginPassword.text?.toString()?.trim().orEmpty()

            // Hide the keyboard before validating the form
            (getSystemService(INPUT_METHOD_SERVICE) as? InputMethodManager)
                ?.hideSoftInputFromWindow(it.windowToken, 0)

            if (isInputValid(emailValue, passwordValue)) {
                viewModel.performLogin(emailValue, passwordValue)
            }
        }

        tvRegister.setOnClickListener {
            startActivity(Intent(this@LoginActivity, RegisterActivity::class.java))
            finish()
        }

        languageButton.setOnClickListener { showLanguageDialog() }

        themeButton.setOnClickListener {
            val enable = !(settingsViewModel.darkMode.value ?: false)
            settingsViewModel.setDarkMode(enable)
        }
    }

    private fun setupLiveValidation() = with(binding) {
        edLoginEmail.doAfterTextChanged { text ->
            val emailValue = text?.toString()?.trim().orEmpty()
            emailEditTextLayout.error = when {
                emailValue.isBlank() -> getString(R.string.email_blank)
                !emailValue.matches(emailPattern) -> getString(R.string.email_valid)
                else -> null
            }
        }

        edLoginPassword.doAfterTextChanged { text ->
            val passwordValue = text?.toString()?.trim().orEmpty()
            passwordEditTextLayout.error = if (passwordValue.isBlank()) {
                getString(R.string.password_blank)
            } else {
                val result = Validators.validatePassword(passwordValue, PASSWORD_POLICY)
                if (!result.isValid) {
                    result.firstMessage(this@LoginActivity)
                        ?: getString(R.string.password_error_generic)
                } else {
                    null
                }
            }
        }
    }

    private fun isInputValid(emailValue: String, passwordValue: String): Boolean {
        var isValid = true

        // Validate email input
        when {
            emailValue.isBlank() -> {
                binding.emailEditTextLayout.error = getString(R.string.email_blank)
                isValid = false
            }
            !emailValue.matches(emailPattern) -> {
                binding.emailEditTextLayout.error = getString(R.string.email_valid)
                isValid = false
            }
            else -> binding.emailEditTextLayout.error = null
        }

        // Validate password input
        if (passwordValue.isBlank()) {
            binding.passwordEditTextLayout.error = getString(R.string.password_blank)
            isValid = false
        } else {
            val result = Validators.validatePassword(
                passwordValue,
                PASSWORD_POLICY
            )
            if (!result.isValid) {
                binding.passwordEditTextLayout.error =
                    result.firstMessage(this)
                        ?: getString(R.string.password_error_generic)
                isValid = false
            } else {
                binding.passwordEditTextLayout.error = null
            }
        }

        if (!isValid) {
            Toast.makeText(this, R.string.check_input_again, Toast.LENGTH_LONG).show()
        }
        return isValid
    }

    private fun observeViewModel() {
        viewModel.loginResult.observe(this) { result ->
            when (result) {
                is ResultState.Loading -> setLoading(true)

                is ResultState.Success -> {
                    setLoading(false)
                    AlertDialog.Builder(this).apply {
                        setTitle(R.string.success_title)
                        setMessage(getString(R.string.login_success_message, result.data.name))
                        setCancelable(false)
                        setPositiveButton(R.string.next) { _, _ ->
                            val intent = Intent(this@LoginActivity, StoryActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            startActivity(intent)
                            finish()
                        }
                        show()
                    }
                }

                is ResultState.Error -> {
                    setLoading(false)
                    when (val e = result.error) {
                        is ErrorType.ApiError      -> toast(e.message)
                        is ErrorType.ResourceError -> toast(getString(e.resId))
                    }
                }
            }
        }
    }

    private fun observeTheme() {
        settingsViewModel.darkMode.observe(this) { isDark ->
            AppCompatDelegate.setDefaultNightMode(
                if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
            binding.themeButton.setImageResource(
                if (isDark) R.drawable.baseline_light_mode_24 else R.drawable.baseline_dark_mode_24
            )
        }
    }

    private fun setLoading(isLoading: Boolean) = with(binding) {
        // Use the button's spinner instead of the full-page progress bar
        progressBar.isVisible = false

        if (isLoading) {
            if (originalLoginText == null) originalLoginText = loginButton.text
            if (loginSpinner == null) {
                loginSpinner = CircularProgressDrawable(this@LoginActivity).apply {
                    strokeWidth = 4f
                    centerRadius = 14f
                    setColorSchemeColors(loginButton.currentTextColor)
                    start()
                }
            } else {
                loginSpinner?.start()
            }

            // Position the spinner at the start to support RTL layouts
            loginButton.setCompoundDrawablesRelativeWithIntrinsicBounds(loginSpinner, null, null, null)
            loginButton.compoundDrawablePadding = (8 * resources.displayMetrics.density).toInt()
            loginButton.text = getString(R.string.logging_you_in)
        } else {
            loginSpinner?.stop()
            loginButton.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
            loginButton.text = originalLoginText ?: getString(R.string.login)
        }

        loginButton.isEnabled = !isLoading
        edLoginEmail.isEnabled = !isLoading
        edLoginPassword.isEnabled = !isLoading
    }

    private fun toast(msg: String) =
        Toast.makeText(this, msg, Toast.LENGTH_LONG).show()

    private fun showLanguageDialog() {
        val items = listOf(
            "English" to "en",
            "Bahasa Indonesia" to "id",
            "한국어" to "ko",
            "日本語" to "ja",
            "中文(简体)" to "zh",
        )
        val names = items.map { it.first }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.choose_language)
            .setSingleChoiceItems(names, -1) { dialog, which ->
                val selectedCode = items[which].second
                settingsViewModel.setLanguage(selectedCode)
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(selectedCode)
                )
                dialog.dismiss()
            }
            .create()
            .show()
    }

    private fun playAnimation() {
        val title = ObjectAnimator.ofFloat(binding.titleTextView, View.ALPHA, 1f).setDuration(100)
        val message = ObjectAnimator.ofFloat(binding.messageTextView, View.ALPHA, 1f).setDuration(100)
        val email = ObjectAnimator.ofFloat(binding.emailTextView, View.ALPHA, 1f).setDuration(100)
        val password = ObjectAnimator.ofFloat(binding.passwordTextView, View.ALPHA, 1f).setDuration(100)
        val emailEdit = ObjectAnimator.ofFloat(binding.emailEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val passwordEdit = ObjectAnimator.ofFloat(binding.passwordEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val login = ObjectAnimator.ofFloat(binding.loginButton, View.ALPHA, 1f).setDuration(100)
        val tvAskRegister = ObjectAnimator.ofFloat(binding.tvAskRegister, View.ALPHA, 1f).setDuration(100)
        val tvRegister = ObjectAnimator.ofFloat(binding.tvRegister, View.ALPHA, 1f).setDuration(100)

        AnimatorSet().apply {
            playSequentially(
                title, message, email, emailEdit,
                password, passwordEdit, login, tvAskRegister, tvRegister
            )
            start()
        }
    }

    companion object {
        private val PASSWORD_POLICY = Validators.PasswordPolicy()
    }
}
