@file:Suppress("unused")

package khw315.diceritain.data.remote.response.auth

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RegisterResponse(
    @field:SerializedName("error")
    val error: Boolean = false,
    @field:SerializedName("message")
    val message: String = ""
) {
    /** Returns true when the server responded without errors. */
    val isSuccess: Boolean get() = !error
}