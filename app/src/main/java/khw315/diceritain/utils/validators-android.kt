@file:JvmName("ValidatorsAndroid")

package khw315.diceritain.utils

import android.content.Context
import khw315.diceritain.R

/** Convert a password violation to its corresponding string resource ID. */
fun Validators.PasswordViolation.toResId(): Int = when (this) {
    is Validators.PasswordViolation.TooShort      -> R.string.password_error_too_short
    is Validators.PasswordViolation.TooLong       -> R.string.password_error_too_long
    Validators.PasswordViolation.MissingUpper     -> R.string.password_error_missing_upper
    Validators.PasswordViolation.MissingLower     -> R.string.password_error_missing_lower
    Validators.PasswordViolation.MissingDigit     -> R.string.password_error_missing_digit
    Validators.PasswordViolation.MissingSymbol    -> R.string.password_error_missing_symbol
    Validators.PasswordViolation.HasWhitespace    -> R.string.password_error_has_whitespace
}

/** Return a localized message for a single violation, substituting arguments. */
fun Validators.PasswordViolation.getMessage(context: Context): String = when (this) {
    is Validators.PasswordViolation.TooShort -> context.getString(toResId(), min)
    is Validators.PasswordViolation.TooLong  -> context.getString(toResId(), max)
    else                                     -> context.getString(toResId())
}

/** Convenience helper returning the first violation message, or null if valid. */
fun Validators.PasswordValidationResult.firstMessage(context: Context): String? =
    violations.firstOrNull()?.getMessage(context)
