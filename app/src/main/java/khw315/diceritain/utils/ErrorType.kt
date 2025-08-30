package khw315.diceritain.utils

/**
 * Describes the types of errors that can be presented to the user:
 * - [ApiError] carries a dynamic message from the backend or an exception
 * - [ResourceError] references a localized string resource ID
 */
sealed class ErrorType {
    data class ApiError(val message: String) : ErrorType()
    data class ResourceError(val resId: Int) : ErrorType()
}

