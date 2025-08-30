package khw315.diceritain.ui.detail

import android.graphics.drawable.Drawable
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.bumptech.glide.load.DataSource
import com.bumptech.glide.load.engine.GlideException
import com.bumptech.glide.request.RequestListener
import com.bumptech.glide.request.target.Target
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityDetailBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.GeocoderHelper
import khw315.diceritain.utils.ResultState
import khw315.diceritain.utils.applySystemBarsPadding
import kotlinx.coroutines.launch

/**
 * Displays a single story and its metadata.
 *
 * The latitude/longitude of the story are resolved to a human readable
 * address via [GeocoderHelper], which caches results to minimize expensive
 * geocoding calls.
 */
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private val viewModel: DetailViewModel by viewModels { ViewModelFactory.getInstance(this) }

    companion object { const val EXTRA_ID = "extra_id" }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        // Allow shared-element transitions to wait until the image is loaded
        supportPostponeEnterTransition()

        super.onCreate(savedInstanceState)
        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        binding.toolbarHome.setNavigationOnClickListener { onBackPressedDispatcher.onBackPressed() }

        observeViewModel()

        val storyId = intent.getStringExtra(EXTRA_ID)
        if (storyId.isNullOrBlank()) {
            toastLong(getString(R.string.invalid_id))
            finish()
            return
        }
        viewModel.getStoryDetail(storyId)
    }

    private fun observeViewModel() {
        viewModel.detailStory.observe(this) { result ->
            when (result) {
                is ResultState.Loading -> showLoading(true)

                is ResultState.Success -> {
                    showLoading(false)
                    val story = result.data ?: return@observe
                    binding.tvDetailName.text = story.name.orEmpty()
                    binding.tvDetailDescription.text = story.description.orEmpty()

                    val lat = story.lat
                    val lon = story.lon
                    if (lat != null && lon != null) {
                        binding.tvDetailLocation.isVisible = true
                        // Resolve coordinates to an address on a background thread.
                        // Any result is cached by [GeocoderHelper], so rotating the
                        // device or revisiting the detail page is cheap.
                        lifecycleScope.launch {
                            val address = GeocoderHelper.getAddress(this@DetailActivity, lat, lon)
                            binding.tvDetailLocation.text =
                                address?.getAddressLine(0)
                                    ?: getString(R.string.location_format, lat, lon)
                        }
                    } else {
                        binding.tvDetailLocation.isVisible = false
                    }

                    // Load the image and then resume any postponed transition
                    Glide.with(binding.ivDetailPhoto)
                        .load(story.photoUrl)
                        .error(R.drawable.ic_logo)
                        .listener(glideTransitionListener())
                        .into(binding.ivDetailPhoto)
                }

                is ResultState.Error -> {
                    showLoading(false)
                    when (val e = result.error) {
                        is ErrorType.ApiError      -> toastLong(e.message)
                        is ErrorType.ResourceError -> toastLong(getString(e.resId))
                    }
                    // Ensure the transition continues even if loading fails
                    supportStartPostponedEnterTransition()
                }
            }
        }
    }

    private fun glideTransitionListener(): RequestListener<Drawable> =
        object : RequestListener<Drawable> {

            override fun onLoadFailed(
                e: GlideException?,
                model: Any?,
                target: Target<Drawable>,
                isFirstResource: Boolean
            ): Boolean {
                supportStartPostponedEnterTransition()
                return false // let Glide display its error placeholder
            }

            override fun onResourceReady(
                resource: Drawable,
                model: Any,
                target: Target<Drawable>?,
                dataSource: DataSource,
                isFirstResource: Boolean
            ): Boolean {
                supportStartPostponedEnterTransition()
                return false // let Glide render the loaded image
            }
        }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBar.isVisible = isLoading
    }

    private fun toastLong(msg: String) =
        android.widget.Toast.makeText(this, msg, android.widget.Toast.LENGTH_LONG).show()

}