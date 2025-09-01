package khw315.diceritain.utils

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import khw315.diceritain.R
import khw315.diceritain.utils.UploadStory.getImageUri

class ImagePicker(
    private val activity: AppCompatActivity,
    private val onImagePicked: (Uri) -> Unit,
    private val onPermissionDenied: () -> Unit,
    private val onNoMedia: () -> Unit
) {
    private var currentImageUri: Uri? = null

    private val requestMediaPermissions =
        activity.registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted) {
                startCamera()
            } else {
                val showRationale = permissions.keys.any {
                    activity.shouldShowRequestPermissionRationale(it)
                }
                if (showRationale) {
                    onPermissionDenied()
                } else {
                    showOpenSettingsDialog()
                }
            }
        }

    private val launcherGallery = activity.registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            currentImageUri = uri
            onImagePicked(uri)
        } else {
            onNoMedia()
        }
    }

    private val launcherCamera = activity.registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { isSuccess ->
        if (isSuccess) {
            currentImageUri?.let { onImagePicked(it) }
        } else {
            currentImageUri = null
        }
    }

    fun startGallery() {
        launcherGallery.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    fun checkPermissionsAndOpenCamera() {
        val required = requiredPermissions()
        val notGranted = required.filter {
            ContextCompat.checkSelfPermission(activity, it) != PackageManager.PERMISSION_GRANTED
        }
        if (notGranted.isEmpty()) {
            startCamera()
        } else {
            requestMediaPermissions.launch(notGranted.toTypedArray())
        }
    }

    fun getImageUri(): Uri? = currentImageUri

    private fun startCamera() {
        currentImageUri = getImageUri(activity)
        currentImageUri?.let { launcherCamera.launch(it) }
    }

    private fun requiredPermissions(): Array<String> {
        val storagePerm = when {
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM -> Manifest.permission.READ_MEDIA_IMAGES
            Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> Manifest.permission.READ_MEDIA_IMAGES
            else -> Manifest.permission.READ_EXTERNAL_STORAGE
        }
        return arrayOf(Manifest.permission.CAMERA, storagePerm)
    }

    private fun showOpenSettingsDialog() {
        AlertDialog.Builder(activity)
            .setTitle(R.string.title_permission_camera)
            .setMessage(R.string.message_permission_camera_settings)
            .setPositiveButton(R.string.open_settings) { _, _ ->
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", activity.packageName, null)
                }
                activity.startActivity(intent)
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }
}
