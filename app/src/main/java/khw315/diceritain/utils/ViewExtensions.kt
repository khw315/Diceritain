package khw315.diceritain.utils

import android.widget.TextView
import android.view.View
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.swiperefreshlayout.widget.CircularProgressDrawable
import khw315.diceritain.R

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

/**
 * Toggle a loading spinner inside a [TextView] (typically a Button) while
 * preserving its original text. The spinner and original text are cached
 * using view tags so callers don't need to manage state.
 */
fun TextView.setLoading(isLoading: Boolean, loadingText: CharSequence) {
    val spinnerTag = R.id.tag_spinner
    val textTag = R.id.tag_original_text

    if (isLoading) {
        if (isEnabled) setTag(textTag, text)
        var spinner = getTag(spinnerTag) as? CircularProgressDrawable
        if (spinner == null) {
            spinner = CircularProgressDrawable(context).apply {
                strokeWidth = 4f
                centerRadius = 14f
                setColorSchemeColors(currentTextColor)
                start()
            }
            setTag(spinnerTag, spinner)
        } else {
            spinner.start()
        }

        setCompoundDrawablesRelativeWithIntrinsicBounds(spinner, null, null, null)
        compoundDrawablePadding = (8 * resources.displayMetrics.density).toInt()
        text = loadingText
        isEnabled = false
    } else {
        (getTag(spinnerTag) as? CircularProgressDrawable)?.stop()
        setCompoundDrawablesRelativeWithIntrinsicBounds(null, null, null, null)
        (getTag(textTag) as? CharSequence)?.let { text = it }
        isEnabled = true
    }
}
