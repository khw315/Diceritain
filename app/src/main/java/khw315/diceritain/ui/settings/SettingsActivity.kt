package khw315.diceritain.ui.settings

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.browser.customtabs.CustomTabsIntent
import androidx.core.net.toUri
import androidx.core.os.LocaleListCompat
import com.mikepenz.aboutlibraries.LibsBuilder
import khw315.diceritain.BuildConfig
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivitySettingsBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.auth.login.LoginActivity
import khw315.diceritain.utils.applySystemBarsPadding

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel by viewModels<SettingsViewModel> { ViewModelFactory.getInstance(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.tvAppVersion.text = getString(R.string.app_version, BuildConfig.VERSION_NAME)
        binding.root.applySystemBarsPadding()

        observeViewModel()
        setupAction()
    }

    private fun observeViewModel() {
        // Observe dark mode preference
        viewModel.darkMode.observe(this) { isDark ->
            binding.switchTheme.isChecked = isDark
            AppCompatDelegate.setDefaultNightMode(
                if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
            )
        }

        // Observe and display the current language code
        viewModel.language.observe(this) { code ->
            val normalized = normalizeLang(code)
            binding.tvCurrentLanguage.text = when (normalized) {
                "en" -> "English"
                "id" -> "Bahasa Indonesia"
                "ko" -> "한국어"
                "ja" -> "日本語"
                "zh" -> "中文(简体)"
                else -> normalized
            }
        }
    }

    private fun setupAction() = with(binding) {
        toolbarHome.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        switchTheme.setOnCheckedChangeListener { _, isChecked ->
            viewModel.setDarkMode(isChecked)
        }

        settingLanguage.setOnClickListener {
            showLanguageDialog()
        }

        settingDeveloper.setOnClickListener {
            CustomTabsIntent.Builder().build()
                .launchUrl(this@SettingsActivity, "https://github.com/khw315".toUri())
        }

        settingOss.setOnClickListener {
            LibsBuilder()
                .withActivityTitle(getString(R.string.open_source_licenses))
                .withLicenseShown(true)
                .withEdgeToEdge(true)
                .start(this@SettingsActivity) // <-- fixed
        }

        buttonLogout.setOnClickListener {
            viewModel.logout()
            val intent = Intent(this@SettingsActivity, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
    }

    private fun showLanguageDialog() {
        // Human-readable names paired with their BCP-47 codes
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
                // Save selection and apply it as the app's locale
                viewModel.setLanguage(selectedCode)
                AppCompatDelegate.setApplicationLocales(
                    LocaleListCompat.forLanguageTags(selectedCode)
                )
                dialog.dismiss()
            }
            .create()
            .show()
    }

    /** Map legacy/odd tags to normalized BCP-47 (e.g., "in" → "id"). */
    private fun normalizeLang(code: String?): String = when (code?.lowercase()) {
        "in" -> "id"
        else -> code ?: "en"
    }
}