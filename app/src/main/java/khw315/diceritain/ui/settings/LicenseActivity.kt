package khw315.diceritain.ui.settings

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.mikepenz.aboutlibraries.LibsBuilder
import khw315.diceritain.R

/**
 * Activity that displays the list of open source libraries used in the app.
 *
 * The screen is rendered using the deprecated `LibsBuilder` API from the
 * AboutLibraries library. Once a Compose-based solution is available this
 * activity can be updated accordingly.
 */
@Deprecated("LibsBuilder is deprecated", ReplaceWith("Compose-based UI"))
@Suppress("DEPRECATION")
class LicenseActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        showOpenSourceLicenses()

        // This activity hosts no additional UI of its own, so close it once the
        // AboutLibraries screen has been launched.
        finish()
    }

    /**
     * Launches AboutLibraries with the desired configuration.
     */
    private fun showOpenSourceLicenses() {
        LibsBuilder()
            .withActivityTitle(getString(R.string.open_source_licenses))
            .withAboutIconShown(true)
            .withAboutVersionShownName(true)
            .withAboutVersionShownCode(true)
            .withAboutAppName(getString(R.string.app_name))
            .withSearchEnabled(true)
            .withLicenseDialog(true)
            .withShowLoadingProgress(true)
            .withSortEnabled(true)
            .withEdgeToEdge(true)
            .withVersionShown(true)
            .start(this)
    }
}
