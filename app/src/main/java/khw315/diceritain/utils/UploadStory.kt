package khw315.diceritain.utils

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import khw315.diceritain.BuildConfig
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/**
 * Helper object for working with story images: creating capture URIs, converting
 * URIs to files, handling rotation, and compressing files below a size limit.
 */
object UploadStory {

    private const val FILENAME_FORMAT = "yyyyMMdd_HHmmss"
    private const val MAX_SIZE_BYTES = 1_000_000 // 1 MB

    private fun nowStamp(): String =
        SimpleDateFormat(FILENAME_FORMAT, Locale.US).format(Date())

    /**
     * Create a destination [Uri] for camera output.
     * - Android Q and above: insert a pending item into MediaStore
     * - Pre-Q: return a FileProvider URI under the app's external files dir
     */
    fun getImageUri(context: Context): Uri {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, "${nowStamp()}.jpg")
                put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
                put(MediaStore.MediaColumns.RELATIVE_PATH, "Pictures/Diceritain/")
            }
            context.contentResolver.insert(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                contentValues
            )?.let { return it }
        }
        return getImageUriForPreQ(context)
    }

    private fun getImageUriForPreQ(context: Context): Uri {
        val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES)
        val imageFile = File(baseDir, "Diceritain/${nowStamp()}.jpg").apply {
            parentFile?.mkdirs()
        }
        return FileProvider.getUriForFile(
            context,
            "${BuildConfig.APPLICATION_ID}.fileprovider",
            imageFile
        )
    }

    /**
     * Copy a content [Uri] to a private temporary file, useful before upload.
     */
    fun uriToFile(imageUri: Uri, context: Context): File {
        val dest = createTempFile(context)
        context.contentResolver.openInputStream(imageUri)?.use { input ->
            FileOutputStream(dest).use { output -> input.copyTo(output) }
        } ?: throw java.io.IOException("Failed to open input stream from URI: $imageUri")
        return dest
    }

    /**
     * Compress the image so its size stays below [MAX_SIZE_BYTES]. The process
     * samples the bitmap, applies EXIF rotation, and progressively lowers JPEG
     * quality.
     */
    fun File.reduceFileImage(): File {
        val file = this

        // Decode with sampling (avoid OOM for large photos)
        val bitmap = decodeSampledBitmap(file.path, maxWidth = 1920, maxHeight = 1920)
            .getRotatedBitmap(file)

        var quality = 100
        val stream = ByteArrayOutputStream()

        do {
            stream.reset()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            if (stream.size() <= MAX_SIZE_BYTES) break
            quality = max(quality - 5, 10) // don't go below 10 to avoid trashing quality
        } while (quality > 10)

        FileOutputStream(file).use { out -> stream.writeTo(out) }
        return file
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // Internal helpers
    // ─────────────────────────────────────────────────────────────────────────────

    private fun createTempFile(context: Context): File {
        val dir = context.externalCacheDir ?: context.cacheDir
        return File.createTempFile(nowStamp(), ".jpg", dir)
    }

    private fun Bitmap.getRotatedBitmap(file: File): Bitmap {
        val exif = ExifInterface(file)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_UNDEFINED
        )
        return when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90  -> rotateImage(this, 90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> rotateImage(this, 180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> rotateImage(this, 270f)
            else -> this
        }
    }

    private fun rotateImage(source: Bitmap, angle: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(angle) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /** Decode a bitmap with a basic inSampleSize calculation to fit within bounds. */
    private fun decodeSampledBitmap(path: String, maxWidth: Int, maxHeight: Int): Bitmap {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, opts)

        // Compute power-of-two sample size
        var inSample = 1
        while ((opts.outWidth / inSample) > maxWidth || (opts.outHeight / inSample) > maxHeight) {
            inSample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
        return BitmapFactory.decodeFile(path, decodeOpts)
    }
}