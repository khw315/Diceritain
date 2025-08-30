@file:Suppress("unused")

package khw315.diceritain.data.remote.response.auth

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoginResponse(
	@field:SerializedName("loginResult")
        val loginResult: LoginResult? = null,  // nullable so parsing succeeds on error bodies
	@field:SerializedName("error")
	val error: Boolean = false,
	@field:SerializedName("message")
	val message: String = ""
) {
        /**
         * Helper property that returns true only when the server reports success
         * and the login result payload is available.
         */
        val isSuccess: Boolean get() = !error && loginResult != null

        /**
         * Retrieve the non-null [LoginResult] or throw if it was missing from the
         * server response.
         */
        fun requireLoginResult(): LoginResult =
                loginResult ?: throw IllegalStateException("loginResult is null (message: $message)")
}

@Keep
data class LoginResult(
	@field:SerializedName(value = "name",    alternate = ["user_name", "username"])
	val name: String = "",
	@field:SerializedName(value = "userId",  alternate = ["user_id", "id"])
	val userId: String = "",
	@field:SerializedName(value = "token",   alternate = ["auth_token", "access_token"])
	val token: String = ""
) {
        /** Utility checks to help callers validate session data. */
        val hasToken: Boolean get() = token.isNotBlank()
        val isValid: Boolean get() = userId.isNotBlank() && hasToken
}
