package khw315.diceritain.ui.main

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.isVisible
import androidx.recyclerview.widget.LinearLayoutManager
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityStoryBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.adapter.StoryAdapter
import khw315.diceritain.ui.add.AddStoryActivity
import khw315.diceritain.ui.auth.login.LoginActivity
import khw315.diceritain.ui.settings.SettingsActivity
import kotlinx.coroutines.launch
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.paging.LoadState
import kotlinx.coroutines.flow.collectLatest
import khw315.diceritain.ui.maps.MapsActivity
import khw315.diceritain.utils.applySystemBarsPadding

/**
 * Home screen displaying a paginated feed of user stories.
 */
class StoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStoryBinding
    private val viewModel by viewModels<StoryViewModel> { ViewModelFactory.getInstance(this) }
    private lateinit var adapter: StoryAdapter
    private var isUserLoggedIn = false

    override fun onCreate(savedInstanceState: Bundle?) {
        // Install the splash screen before calling super.onCreate
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)

        // Keep the splash visible until the login state is known
        splash.setKeepOnScreenCondition { !isUserLoggedIn }

        enableEdgeToEdge()
        binding = ActivityStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        applySettingsFromDataStore()
        observeLoginAndInit()
    }

    private fun observeLoginAndInit() {
        viewModel.isLogin.observe(this) { loggedIn ->
            isUserLoggedIn = loggedIn
            if (loggedIn) {
                setupMenu()
                setupRecyclerView()
                observeViewModel()
                setupAction()
            } else {
                startActivity(Intent(this, LoginActivity::class.java))
                finish()
            }
        }
    }

    private fun setupAction() {
        binding.fabAddStory.setOnClickListener {
            startActivity(Intent(this, AddStoryActivity::class.java))
        }
    }

    private fun setupRecyclerView() {
        adapter = StoryAdapter()
        binding.rvStory.apply {
            adapter = this@StoryActivity.adapter
            // Use a linear layout to show items top-to-bottom
            layoutManager = LinearLayoutManager(this@StoryActivity)
            setHasFixedSize(true)
        }
    }

    private fun observeViewModel() {
        lifecycleScope.launch {
            // Submit new paging data from the database-backed Paging flow
            viewModel.stories.collectLatest { pagingData ->
                adapter.submitData(lifecycle, pagingData)
            }
        }
        lifecycleScope.launch {
            // Update UI based on the adapter's load state and show errors
            adapter.loadStateFlow.collectLatest { loadStates ->
                showLoading(loadStates.refresh is LoadState.Loading)
                binding.rvStory.isVisible = adapter.itemCount > 0
                binding.tvNoData.isVisible = loadStates.refresh is LoadState.NotLoading && adapter.itemCount == 0
                val errorState = loadStates.refresh as? LoadState.Error
                    ?: loadStates.append as? LoadState.Error
                    ?: loadStates.prepend as? LoadState.Error
                errorState?.let { toastLong(it.error.message.orEmpty()) }
            }
        }
    }

    private fun setupMenu() {
        val routes = mapOf(
            R.id.navigation_settings to SettingsActivity::class.java,
            R.id.navigation_maps     to MapsActivity::class.java
        )
        binding.toolbarHome.setOnMenuItemClickListener { item ->
            routes[item.itemId]?.let { startActivity(Intent(this, it)); true } ?: false
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.isVisible = isLoading
    }

    private fun toastLong(msg: String) =
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show()

    /**
     * Observe theme and language changes from DataStore in a lifecycle-aware
     * manner.
     */
    private fun applySettingsFromDataStore() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                // Collect theme preference
                launch {
                    viewModel.darkModeFlow.collect { isDark ->
                        AppCompatDelegate.setDefaultNightMode(
                            if (isDark) AppCompatDelegate.MODE_NIGHT_YES
                            else AppCompatDelegate.MODE_NIGHT_NO
                        )
                    }
                }
                // Collect language preference (BCP-47 tag, e.g. "en", "id")
                launch {
                    viewModel.languageFlow.collect { langTag ->
                        val locales = LocaleListCompat.forLanguageTags(langTag)
                        AppCompatDelegate.setApplicationLocales(locales)
                    }
                }
            }
        }
    }
}