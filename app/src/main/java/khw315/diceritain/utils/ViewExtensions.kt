package khw315.diceritain.utils

import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

/**
 * Apply system bars (status + navigation) insets as padding to the view.
 *
 * This helps activities support edge-to-edge layouts without
 * duplicating boilerplate listener code.
 */
fun View.applySystemBarsPadding() {
    val initialPaddingLeft = paddingLeft
    val initialPaddingTop = paddingTop
    val initialPaddingRight = paddingRight
    val initialPaddingBottom = paddingBottom
    ViewCompat.setOnApplyWindowInsetsListener(this) { v, insets ->
        val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
        v.setPadding(
            initialPaddingLeft + systemBars.left,
            initialPaddingTop + systemBars.top,
            initialPaddingRight + systemBars.right,
            initialPaddingBottom + systemBars.bottom
        )
        insets
    }
}
