package khw315.diceritain.ui.maps

import android.content.Intent
import android.content.res.Configuration
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updateLayoutParams
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.android.gms.maps.model.MarkerOptions
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityMapsBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.detail.DetailActivity
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.ResultState

/**
 * Activity that displays all stories on a Google Map. Each story is rendered as
 * a marker which can be tapped to open its detail screen. Custom map controls
 * provide zooming, compass, and map type selection while respecting
 * edge-to-edge insets.
 *
 * The compass ImageButton rotates opposite to the map bearing so its North tip
 * always points to the top of the screen (true north), even when the map is rotated.
 */
class MapsActivity : AppCompatActivity(), OnMapReadyCallback, MapTypeBottomSheet.MapTypeListener {

    private lateinit var mMap: GoogleMap
    private lateinit var binding: ActivityMapsBinding
    private val viewModel by viewModels<MapsViewModel> {
        ViewModelFactory.getInstance(this)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)

        binding = ActivityMapsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setupEdgeToEdge()

        // Keep the compass drawable colors (no tint)
        binding.btnCompass.setImageResource(R.drawable.baseline_compass_24)
        binding.btnCompass.imageTintList = null

        // Back button
        binding.btnBack.setOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        binding.btnMapType.setOnClickListener {
            if (::mMap.isInitialized) {
                MapTypeBottomSheet(mMap.mapType, this)
                    .show(supportFragmentManager, TAG)
            }
        }

        // Reset camera bearing when the compass button is pressed
        // Reset camera to due north (bearing=0, tilt=0) when compass is tapped
        binding.btnCompass.setOnClickListener {
            if (::mMap.isInitialized) {
                val current = mMap.cameraPosition
                val position = CameraPosition.Builder(current)
                    .bearing(0f)
                    .tilt(0f)
                    .build()
                mMap.animateCamera(CameraUpdateFactory.newCameraPosition(position))
            }
        }

        // Custom zoom controls; the default ones are disabled
        binding.btnZoomIn.setOnClickListener {
            if (::mMap.isInitialized) {
                mMap.animateCamera(CameraUpdateFactory.zoomIn())
            }
        }

        binding.btnZoomOut.setOnClickListener {
            if (::mMap.isInitialized) {
                mMap.animateCamera(CameraUpdateFactory.zoomOut())
            }
        }
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        setMapStyle()
        observeViewModel()

        mMap.uiSettings.apply {
            isZoomControlsEnabled = false
            isIndoorLevelPickerEnabled = true
            isCompassEnabled = false
            isMapToolbarEnabled = false
        }

        // Keep North at the top of the screen no matter how the map is rotated
        updateCompass()
        mMap.setOnCameraMoveListener { updateCompass() }
        mMap.setOnCameraIdleListener  { updateCompass() }

        // Show an info window when a marker is tapped. The actual detail
        // screen will open only if the info window itself is selected.
        mMap.setOnMarkerClickListener { marker ->
            marker.showInfoWindow()
            true
        }

        // Launch the detail screen when the user taps on the marker's info window
        mMap.setOnInfoWindowClickListener { marker ->
            val storyId = marker.tag as? String ?: return@setOnInfoWindowClickListener
            val intent = Intent(this, DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_ID, storyId)
            }
            startActivity(intent)
        }

        ViewCompat.requestApplyInsets(binding.root)
    }

    override fun onMapTypeSelected(mapType: Int) {
        mMap.mapType = mapType
    }

    private fun observeViewModel() {
        viewModel.stories.observe(this) { result ->
            when (result) {
                is ResultState.Loading -> {
                    showLoading(true)
                }
                is ResultState.Success -> {
                    showLoading(false)
                    val storyList = result.data
                    storyList?.forEach { story ->
                        val lat = story?.lat
                        val lon = story?.lon
                        if (lat != null && lon != null) {
                            val storyLatLng = LatLng(lat, lon)
                            val marker = mMap.addMarker(
                                MarkerOptions()
                                    .position(storyLatLng)
                                    .title(story.name)
                                    .snippet(story.description)
                            )
                            marker?.tag = story.id

                            // Center and zoom the camera on the last marker that
                            // was added to the map.
                            mMap.animateCamera(
                                CameraUpdateFactory.newLatLngZoom(
                                    storyLatLng,
                                    5f
                                )
                            )
                        }
                    }
                }
                is ResultState.Error -> {
                    showLoading(false)
                    when (val errorType = result.error) {
                        is ErrorType.ApiError -> {
                            Toast.makeText(this, errorType.message, Toast.LENGTH_LONG).show()
                        }
                        is ErrorType.ResourceError -> {
                            Toast.makeText(this, getString(errorType.resId), Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
        }
    }

    private fun showLoading(isLoading: Boolean) {
        binding.progressBarMaps.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    private fun setupEdgeToEdge() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        if (!isNightMode()) {
            controller.isAppearanceLightStatusBars = true
            controller.isAppearanceLightNavigationBars = true
        }

        val fabMargin = resources.getDimensionPixelSize(R.dimen.fab_margin)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            // Back button gets the status bar inset + margin
            binding.btnBack.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = fabMargin + systemBars.top
                marginStart = fabMargin + systemBars.left
            }

            // Compass sits UNDER the back button, so only normal gap (no extra top inset)
            binding.btnCompass.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = fabMargin
                marginStart = fabMargin + systemBars.left
            }

            binding.btnMapType.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                topMargin = fabMargin + systemBars.top
                marginEnd = fabMargin + systemBars.right
            }
            binding.btnZoomIn.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                marginEnd = fabMargin + systemBars.right
            }
            binding.btnZoomOut.updateLayoutParams<ViewGroup.MarginLayoutParams> {
                bottomMargin = fabMargin + systemBars.bottom
                marginEnd = fabMargin + systemBars.right
            }
            if (::mMap.isInitialized) {
                mMap.setPadding(
                    systemBars.left,
                    systemBars.top,
                    systemBars.right,
                    systemBars.bottom
                )
            }
            insets
        }
    }

    // Set the map style based on the current theme (light or dark).
    private fun setMapStyle() {
        try {
            val styleRes = if (isNightMode()) R.raw.map_style_dark else R.raw.map_style_light
            val success = mMap.setMapStyle(MapStyleOptions.loadRawResourceStyle(this, styleRes))
            if (!success) {
                android.util.Log.e(TAG, "Style parsing failed.")
            }
        } catch (e: android.content.res.Resources.NotFoundException) {
            android.util.Log.e(TAG, "Can't find style. Error: ", e)
        }
    }

    private fun isNightMode(): Boolean {
        val nightModeFlags = resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return nightModeFlags == Configuration.UI_MODE_NIGHT_YES
    }

    /** Hide when essentially at due north to avoid flicker, and rotate opposite the map bearing. */
    private fun updateCompass() {
        if (!::mMap.isInitialized) return
        val bearing = mMap.cameraPosition.bearing
        binding.btnCompass.apply {
            // Rotate the view so its North tip stays pointing to the top of the screen.
            rotation = -bearing
            visibility = if (isCloseToNorth(bearing)) View.GONE else View.VISIBLE
        }
    }

    private fun isCloseToNorth(bearing: Float): Boolean {
        // Normalize to [0, 360)
        val b = ((bearing % 360f) + 360f) % 360f
        // Small tolerance around 0/360 to prevent rapid toggling
        return b < 0.5f || b > 359.5f
    }

    companion object {
        const val TAG = "MapTypeBottomSheet"
    }
}