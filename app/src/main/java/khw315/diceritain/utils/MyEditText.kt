package khw315.diceritain.utils

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.view.ViewParent
import androidx.appcompat.widget.AppCompatEditText
import androidx.core.content.withStyledAttributes
import androidx.core.widget.addTextChangedListener
import com.google.android.material.textfield.TextInputLayout
import khw315.diceritain.R

/**
 * EditText capable of validating either email or password based on a custom
 * attribute. Validation errors are shown on the nearest [TextInputLayout] if
 * available, or on the view itself.
 */
class MyEditText @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : AppCompatEditText(context, attrs) {

    companion object {
        val EMAIL_PATTERN: Regex = android.util.Patterns.EMAIL_ADDRESS.toRegex()
    }

    /** Enumeration of validation modes supported by this view. */
    private enum class ValidationType { NONE, EMAIL, PASSWORD }

    init {
        // Read custom attributes to determine which validation to apply
        var type = ValidationType.NONE
        context.withStyledAttributes(attrs, R.styleable.MyEditText) {
            val value = getInt(R.styleable.MyEditText_validationType, ValidationType.NONE.ordinal)
            type = ValidationType.entries.toTypedArray().getOrElse(value) { ValidationType.NONE }
        }

        // Attach a watcher based on the chosen validation type
        when (type) {
            ValidationType.EMAIL -> setupEmailValidation()
            ValidationType.PASSWORD -> setupPasswordValidation()
            ValidationType.NONE -> Unit
        }
    }

    private fun setupEmailValidation() {
        addTextChangedListener { text ->
            val email = text?.toString().orEmpty()
            val til = findTextInputLayout()
            if (email.isNotEmpty() && !email.matches(EMAIL_PATTERN)) {
                showError(til, context.getString(R.string.email_valid))
            } else {
                clearError(til)
            }
        }
    }

    private fun setupPasswordValidation() {
        addTextChangedListener { text ->
            val password = text?.toString().orEmpty()
            val til = findTextInputLayout()

            val result = Validators.validatePassword(
                password,
                Validators.PasswordPolicy(minLen = 8) // match your rule
            )

            if (!result.isValid) {
                showError(til, result.firstMessage(context) ?: context.getString(R.string.password_error_too_short, 8))
            } else {
                clearError(til)
            }
        }
    }

    /**
     * Locate the nearest [TextInputLayout] ancestor (layout hierarchy may vary).
     */
    private fun findTextInputLayout(): TextInputLayout? {
        var p: ViewParent? = parent
        repeat(6) { // traverse up to six levels at most
            when (p) {
                is TextInputLayout -> return p
                is View -> p = p.parent
                else -> return null
            }
        }
        return null
    }

    private fun showError(textInputLayout: TextInputLayout?, message: String) {
        if (textInputLayout != null) {
            textInputLayout.isErrorEnabled = true
            textInputLayout.error = message
        } else {
            error = message
        }
    }

    private fun clearError(textInputLayout: TextInputLayout?) {
        if (textInputLayout != null) {
            textInputLayout.error = null
            textInputLayout.isErrorEnabled = false
        }
        error = null
    }
}