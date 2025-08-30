package khw315.diceritain.ui.auth.register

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
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityRegisterBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.auth.login.LoginActivity
import khw315.diceritain.ui.settings.SettingsViewModel
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.MyEditText
import khw315.diceritain.utils.ResultState
import khw315.diceritain.utils.Validators
import khw315.diceritain.utils.firstMessage
import khw315.diceritain.utils.applySystemBarsPadding

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val viewModel: RegisterViewModel by viewModels<RegisterViewModel> {
        ViewModelFactory.getInstance(this)
    }
    private val settingsViewModel by viewModels<SettingsViewModel> { ViewModelFactory.getInstance(this) }
    private lateinit var nameValueForDialog: String
    private val emailPattern = MyEditText.EMAIL_PATTERN
    private var originalSignupText: CharSequence? = null
    private var signupSpinner: CircularProgressDrawable? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        setupAction()
        observeViewModel()
        observeTheme()
        playAnimation()
    }

    private fun setupAction() {
        binding.signupButton.setOnClickListener {
            val nameValue = binding.edRegisterName.text?.toString()?.trim().orEmpty()
            val emailValue = binding.edRegisterEmail.text?.toString()?.trim().orEmpty()
            val passwordValue = binding.edRegisterPassword.text?.toString()?.trim().orEmpty()

            val imm = this.getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(it.windowToken, 0)

            if (isInputValid(nameValue, emailValue, passwordValue)) {
                nameValueForDialog = nameValue
                viewModel.register(nameValue, emailValue, passwordValue)
            }
        }

        binding.tvLogin.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.languageButton.setOnClickListener { showLanguageDialog() }

        binding.themeButton.setOnClickListener {
            val enable = !(settingsViewModel.darkMode.value ?: false)
            settingsViewModel.setDarkMode(enable)
        }
    }

    private fun isInputValid(
        nameValue: String,
        emailValue: String,
        passwordValue: String
    ): Boolean {
        var isValid = true
        // Validate name input
        if (nameValue.isBlank()) {
            binding.nameEditTextLayout.error = getString(R.string.name_blank)
            isValid = false
        } else {
            binding.nameEditTextLayout.error = null
        }

        // Validate email input
        if (emailValue.isBlank()) {
            binding.emailEditTextLayout.error = getString(R.string.email_blank)
            isValid = false
        } else if (!emailValue.matches(emailPattern)) {
            binding.emailEditTextLayout.error = getString(R.string.email_valid)
            isValid = false
        } else {
            binding.emailEditTextLayout.error = null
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
        viewModel.register.observe(this) { register ->
            if (register != null) {
                when (register) {
                    is ResultState.Loading -> {
                        setLoading(true)
                    }

                    is ResultState.Success -> {
                        setLoading(false)
                        AlertDialog.Builder(this).apply {
                            setTitle(R.string.success_title)
                            setMessage(getString(R.string.register_success_message, nameValueForDialog))
                            setPositiveButton(R.string.next) { _, _ ->
                                val intent = Intent(context, LoginActivity::class.java)
                                startActivity(intent)
                                finish()
                            }
                            create()
                            show()
                        }
                    }

                    is ResultState.Error -> {
                        setLoading(false)
                        when (val errorType = register.error) {
                            is ErrorType.ApiError -> {
                                // Display the API-provided message directly
                                Toast.makeText(
                                    this, errorType.message, Toast.LENGTH_LONG
                                ).show()
                            }

                            is ErrorType.ResourceError -> {
                                // Translate resource-based errors using getString
                                Toast.makeText(
                                    this, getString(errorType.resId), Toast.LENGTH_LONG
                                ).show()
                            }
                        }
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
        progressBar.isVisible = false

        if (isLoading) {
            if (originalSignupText == null) originalSignupText = signupButton.text
            if (signupSpinner == null) {
                signupSpinner = CircularProgressDrawable(this@RegisterActivity).apply {
                    strokeWidth = 4f
                    centerRadius = 14f
                    setColorSchemeColors(signupButton.currentTextColor)
                    start()
                }
            } else {
                signupSpinner?.start()
            }
            signupButton.setCompoundDrawablesRelativeWithIntrinsicBounds(signupSpinner, null, null, null)
            signupButton.compoundDrawablePadding = (8 * resources.displayMetrics.density).toInt()
            signupButton.text = getString(R.string.creating_account)
        } else {
            signupSpinner?.stop()
            signupButton.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
            signupButton.text = originalSignupText ?: getString(R.string.signup)
        }

        signupButton.isEnabled = !isLoading
        edRegisterName.isEnabled = !isLoading
        edRegisterEmail.isEnabled = !isLoading
        edRegisterPassword.isEnabled = !isLoading
    }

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
        val register =
            ObjectAnimator.ofFloat(binding.signupButton, View.ALPHA, 1f).setDuration(100)
        val title =
            ObjectAnimator.ofFloat(binding.titleTextView, View.ALPHA, 1f).setDuration(100)
        val name =
            ObjectAnimator.ofFloat(binding.nameTextView, View.ALPHA, 1f).setDuration(100)
        val email =
            ObjectAnimator.ofFloat(binding.emailTextView, View.ALPHA, 1f).setDuration(100)
        val password =
            ObjectAnimator.ofFloat(binding.passwordTextView, View.ALPHA, 1f).setDuration(100)
        val nameEdit =
            ObjectAnimator.ofFloat(binding.nameEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val emailEdit =
            ObjectAnimator.ofFloat(binding.emailEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val passwordEdit =
            ObjectAnimator.ofFloat(binding.passwordEditTextLayout, View.ALPHA, 1f).setDuration(100)
        val tvAskLogin =
            ObjectAnimator.ofFloat(binding.tvAskLogin, View.ALPHA, 1f).setDuration(100)
        val tvLogin =
            ObjectAnimator.ofFloat(binding.tvLogin, View.ALPHA, 1f).setDuration(100)

        AnimatorSet().apply {
            playSequentially(
                title,
                name,
                nameEdit,
                email,
                emailEdit,
                password,
                passwordEdit,
                register,
                tvAskLogin,
                tvLogin
            )
            start()

        }
    }

    companion object {
        private val PASSWORD_POLICY = Validators.PasswordPolicy()
    }
}
