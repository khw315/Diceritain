package khw315.diceritain.ui.add

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityAddStoryBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.main.StoryActivity
import khw315.diceritain.ui.widget.StoryWidgetRepository
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.ResultState
import khw315.diceritain.utils.applySystemBarsPadding
import khw315.diceritain.utils.UploadStory.getImageUri
import khw315.diceritain.utils.UploadStory.reduceFileImage
import khw315.diceritain.utils.UploadStory.uriToFile

class AddStoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddStoryBinding
    private var currentImageUri: Uri? = null
    private val viewModel by viewModels<AddStoryViewModel> { ViewModelFactory.getInstance(this) }
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null
    private val requestPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            when {
                permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false -> {
                    getMyLastLocation()
                }
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false -> {
                    getMyLastLocation()
                }
                else -> {
                    // if the user denies the permission, turn off the switch and show a toast
                    binding.switchLocation.isChecked = false
                    showToast(getString(R.string.location_permission_denied))
                }
            }
        }

    // UI elements used to show a loading state on the upload button
    private var originalUploadText: CharSequence? = null
    private var uploadSpinner: CircularProgressDrawable? = null

    // Requests required media permissions and handles the "Don't ask again" case
    private val requestMediaPermissions = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val allGranted = permissions.values.all { it }
        if (allGranted) {
            startCamera()
        } else {
            val showRationale = permissions.keys.any { shouldShowRequestPermissionRationale(it) }
            if (showRationale) {
                showToast(getString(R.string.message_permission_camera))
            } else {
                showOpenSettingsDialog()
            }
        }
    }

    // Launcher for selecting an image from the gallery
    private val launcherGallery = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            showImage()
        } else {
            showToast(getString(R.string.no_media))
        }
    }

    // Launcher for capturing a new photo with the camera
    private val launcherIntentCamera = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { isSuccess ->
        if (isSuccess) {
            showImage()
        } else {
            binding.previewImageView.setImageResource(R.drawable.baseline_image_24)
            currentImageUri = null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        observeViewModel()
        with(binding) {
            toolbarHome.setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            buttonCamera.setOnClickListener { checkPermissionsAndOpenCamera() }
            buttonGallery.setOnClickListener { startGallery() }
            buttonUpload.setOnClickListener { uploadImage() }
            switchLocation.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    getMyLastLocation()
                } else {
                    // When the switch is turned off, clear the saved location
                    currentLatitude = null
                    currentLongitude = null
                }
            }
        }
    }

    private fun showImage() {
        currentImageUri?.let { binding.previewImageView.setImageURI(it) }
    }

    private fun startGallery() {
        launcherGallery.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    private fun startCamera() {
        currentImageUri = getImageUri(this)
        currentImageUri?.let { launcherIntentCamera.launch(it) }
    }

    private fun requiredPermissions(): Array<String> {
        val storagePerm = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM ->
                Manifest.permission.READ_MEDIA_IMAGES
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU ->
                Manifest.permission.READ_MEDIA_IMAGES
            else -> Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return arrayOf(Manifest.permission.CAMERA, storagePerm)
    }

    private fun checkPermissionsAndOpenCamera() {
        val required = requiredPermissions()
        val notGranted = required.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isEmpty()) {
            startCamera()
        } else {
            requestMediaPermissions.launch(notGranted.toTypedArray())
        }
    }

    private fun showOpenSettingsDialog() {
        AlertDialog.Builder(this)
            .setTitle(R.string.title_permission_camera)
            .setMessage(R.string.message_permission_camera_settings)
            .setPositiveButton(R.string.open_settings) { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", packageName, null)
                }
                startActivity(intent)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun uploadImage() {
        val uri = currentImageUri
        if (uri == null) {
            showToast(getString(R.string.empty_image_warning))
            return
        }
        val description = binding.edAddDescription.text?.toString().orEmpty()
        if (description.isBlank()) {
            showToast(getString(R.string.description_required))
            return
        }

        val imageFile = uriToFile(uri, this).reduceFileImage()
        setLoading(true)
        viewModel.uploadImage(imageFile, description, currentLatitude, currentLongitude)
    }

    private fun observeViewModel() {
        viewModel.uploadStory.observe(this) { result ->
            when (result) {
                is ResultState.Loading -> setLoading(true)
                is ResultState.Success -> {
                    setLoading(false)
                    showToast(getString(R.string.success_add_story))
                    // Refresh the home screen widget so it shows the newly added story.
                    StoryWidgetRepository.refresh(this@AddStoryActivity)
                    val intent = Intent(this, StoryActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    startActivity(intent)
                }
                is ResultState.Error -> {
                    setLoading(false)
                    when (val e = result.error) {
                        is ErrorType.ApiError      -> showToast(e.message)
                        is ErrorType.ResourceError -> showToast(getString(e.resId))
                    }
                }
            }
        }
    }

    private fun checkPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getMyLastLocation() {
        if (checkPermission(Manifest.permission.ACCESS_FINE_LOCATION) ||
            checkPermission(Manifest.permission.ACCESS_COARSE_LOCATION)
        ) {
            fusedLocationClient.lastLocation.addOnSuccessListener { location: Location? ->
                if (location != null) {
                    this.currentLatitude = location.latitude
                    this.currentLongitude = location.longitude
                    showToast(getString(R.string.location_found))
                } else {
                    showToast(getString(R.string.location_not_found))
                    // Turn off the switch if location is not found
                    binding.switchLocation.isChecked = false
                }
            }
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    /**
     * Show spinner inside the Upload button and change its text to "Uploading…".
     * Removes any page-level loading indicator.
     */
    private fun setLoading(loading: Boolean) = with(binding) {
        if (loading) {
            if (originalUploadText == null) originalUploadText = buttonUpload.text
            if (uploadSpinner == null) {
                uploadSpinner = CircularProgressDrawable(this@AddStoryActivity).apply {
                    strokeWidth = 4f
                    centerRadius = 14f
                    setColorSchemeColors(buttonUpload.currentTextColor)
                    start()
                }
            } else {
                uploadSpinner?.start()
            }

            // Place the spinner at the start of the button (accounts for RTL layouts)
            buttonUpload.setCompoundDrawablesRelativeWithIntrinsicBounds(uploadSpinner, null, null, null)
            buttonUpload.compoundDrawablePadding = (8 * resources.displayMetrics.density).toInt()
            buttonUpload.text = getString(R.string.uploading_ellipsis)
        } else {
            uploadSpinner?.stop()
            buttonUpload.setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
            buttonUpload.text = originalUploadText ?: getString(R.string.upload)
        }

        buttonUpload.isEnabled = !loading
        buttonCamera.isEnabled = !loading
        buttonGallery.isEnabled = !loading
        edAddDescription.isEnabled = !loading
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}