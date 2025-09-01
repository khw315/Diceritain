package khw315.diceritain.ui.add

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import khw315.diceritain.R
import khw315.diceritain.databinding.ActivityAddStoryBinding
import khw315.diceritain.di.ViewModelFactory
import khw315.diceritain.ui.main.StoryActivity
import khw315.diceritain.ui.widget.StoryWidgetRepository
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.ImagePicker
import khw315.diceritain.utils.LocationHelper
import khw315.diceritain.utils.ResultState
import khw315.diceritain.utils.UploadStory.reduceFileImage
import khw315.diceritain.utils.UploadStory.uriToFile
import khw315.diceritain.utils.applySystemBarsPadding
import khw315.diceritain.utils.setLoading

class AddStoryActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddStoryBinding
    private val viewModel by viewModels<AddStoryViewModel> { ViewModelFactory.getInstance(this) }
    private lateinit var imagePicker: ImagePicker
    private lateinit var locationHelper: LocationHelper
    private var currentLatitude: Double? = null
    private var currentLongitude: Double? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddStoryBinding.inflate(layoutInflater)
        setContentView(binding.root)
        binding.root.applySystemBarsPadding()

        imagePicker = ImagePicker(
            this,
            onImagePicked = { uri -> binding.previewImageView.setImageURI(uri) },
            onPermissionDenied = { showToast(getString(R.string.message_permission_camera)) },
            onNoMedia = { showToast(getString(R.string.no_media)) }
        )
        locationHelper = LocationHelper(this) {
            binding.switchLocation.isChecked = false
            showToast(getString(R.string.location_permission_denied))
        }

        observeViewModel()
        with(binding) {
            toolbarHome.setNavigationOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
            buttonCamera.setOnClickListener { imagePicker.checkPermissionsAndOpenCamera() }
            buttonGallery.setOnClickListener { imagePicker.startGallery() }
            buttonUpload.setOnClickListener { uploadImage() }
            switchLocation.setOnCheckedChangeListener { _, isChecked ->
                if (isChecked) {
                    locationHelper.requestLastLocation(
                        onSuccess = { location ->
                            currentLatitude = location.latitude
                            currentLongitude = location.longitude
                            showToast(getString(R.string.location_found))
                        },
                        onFailure = {
                            switchLocation.isChecked = false
                            showToast(getString(R.string.location_not_found))
                        }
                    )
                } else {
                    currentLatitude = null
                    currentLongitude = null
                }
            }
        }
    }

    private fun uploadImage() {
        val uri = imagePicker.getImageUri()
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

    /**
     * Show spinner inside the Upload button and change its text to "Uploading…".
     * Removes any page-level loading indicator.
     */
    private fun setLoading(loading: Boolean) = with(binding) {
        buttonUpload.setLoading(loading, getString(R.string.uploading_ellipsis))
        buttonCamera.isEnabled = !loading
        buttonGallery.isEnabled = !loading
        edAddDescription.isEnabled = !loading
    }

    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
}