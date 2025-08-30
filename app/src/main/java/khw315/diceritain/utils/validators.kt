@file:JvmName("Validators")

package khw315.diceritain.utils

/**
 * Email and password validators that can run in plain JVM tests without any
 * Android framework dependencies.
 */
object Validators {

    // ─────────────────────────────────────────────────────────────────────────────
    // Password validation rules
    // ─────────────────────────────────────────────────────────────────────────────

    data class PasswordPolicy(
        val minLen: Int = 8,
        val maxLen: Int = 24,
        val requireUpper: Boolean = false,
        val requireLower: Boolean = false,
        val requireDigit: Boolean = false,
        val requireSymbol: Boolean = false,         // when true, at least one symbol is required
        val disallowWhitespace: Boolean = true
    )

    sealed class PasswordViolation(val message: String) {
        class TooShort(val min: Int) :
            PasswordViolation("Must be at least $min characters.")
        class TooLong(val max: Int) :
            PasswordViolation("Must be at most $max characters.")
        object MissingUpper :
            PasswordViolation("Must contain at least one uppercase letter.")
        object MissingLower :
            PasswordViolation("Must contain at least one lowercase letter.")
        object MissingDigit :
            PasswordViolation("Must contain at least one digit.")
        object MissingSymbol :
            PasswordViolation("Must contain at least one symbol.")
        object HasWhitespace :
            PasswordViolation("Cannot contain spaces.")
    }

    data class PasswordValidationResult(
        val isValid: Boolean,
        val violations: List<PasswordViolation>
    )

    fun validatePassword(
        password: String,
        policy: PasswordPolicy = PasswordPolicy()
    ): PasswordValidationResult {
        val pw = password
        val issues = buildList {
            if (pw.length < policy.minLen) add(PasswordViolation.TooShort(policy.minLen))
            if (pw.length > policy.maxLen) add(PasswordViolation.TooLong(policy.maxLen))
            if (policy.disallowWhitespace && pw.any { it.isWhitespace() }) add(PasswordViolation.HasWhitespace)
            if (policy.requireUpper && pw.none { it.isUpperCase() }) add(PasswordViolation.MissingUpper)
            if (policy.requireLower && pw.none { it.isLowerCase() }) add(PasswordViolation.MissingLower)
            if (policy.requireDigit && pw.none { it.isDigit() }) add(PasswordViolation.MissingDigit)
            if (policy.requireSymbol && pw.all { it.isLetterOrDigit() }) add(PasswordViolation.MissingSymbol)
        }
        return PasswordValidationResult(issues.isEmpty(), issues)
    }

}
