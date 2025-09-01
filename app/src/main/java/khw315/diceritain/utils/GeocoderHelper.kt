package khw315.diceritain.utils

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.appcompat.app.AppCompatDelegate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

/**
 * Helper for reverse-geocoding coordinates with basic in-memory caching.
 *
 * The cache is process-wide and only survives for the lifetime of the app.
 * It keeps both successful and failed lookups so subsequent calls with the
 * same coordinates can return quickly without hitting the `Geocoder` again.
 */
object GeocoderHelper {

    // Map of coordinate pairs to the last resolved [Address].
    // A `null` value means a previous lookup failed.
    private val cache = mutableMapOf<Pair<Double, Double>, Address?>()

    /**
     * Reverse-geocode the given [lat]/[lon] into an [Address].
     *
     * Results are cached in-memory to avoid repeated work, and the call is
     * suspended while the geocoding is performed on a background thread.
     */
    suspend fun getAddress(context: Context, lat: Double, lon: Double): Address? {
        val key = lat to lon
        // First check the cache under synchronization to remain thread-safe.
        synchronized(cache) {
            cache[key]?.let { return it }
        }

        // Some devices might not ship with a Geocoder backend.
        if (!Geocoder.isPresent()) return null

        val locale = AppCompatDelegate.getApplicationLocales().get(0)
            ?: context.resources.configuration.locales[0]
        val result = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Newer Android versions expose a non-blocking API with callbacks.
            suspendCancellableCoroutine { cont ->
                val geocoder = Geocoder(context, locale)
                geocoder.getFromLocation(
                    lat, lon, 1,
                    object : Geocoder.GeocodeListener {
                        override fun onGeocode(addresses: MutableList<Address>) {
                            if (cont.isActive) cont.resume(addresses.firstOrNull())
                        }

                        override fun onError(errorMessage: String?) {
                            if (cont.isActive) cont.resume(null)
                        }
                    }
                )
                // Nothing to clean up when the coroutine is cancelled.
                cont.invokeOnCancellation { /* no-op */ }
            }
        } else {
            // Older APIs block, so run the query on the IO dispatcher.
            withContext(Dispatchers.IO) {
                try {
                    @Suppress("DEPRECATION")
                    Geocoder(context, locale)
                        .getFromLocation(lat, lon, 1)
                        ?.firstOrNull()
                } catch (_: Exception) {
                    null
                }
            }
        }

        // Store the result so future callers can reuse it.
        synchronized(cache) { cache[key] = result }
        return result
    }
}

