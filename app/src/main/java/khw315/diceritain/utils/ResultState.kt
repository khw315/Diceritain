package khw315.diceritain.utils

/**
 * Wrapper representing loading, success, or error states for the UI.
 */
sealed class ResultState<out R> {
    data class Success<out T>(val data: T) : ResultState<T>()
    data class Error(val error: ErrorType) : ResultState<Nothing>()
    data object Loading : ResultState<Nothing>()
}