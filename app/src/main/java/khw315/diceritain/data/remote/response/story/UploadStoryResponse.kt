@file:Suppress("unused")

package khw315.diceritain.data.remote.response.story

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class UploadStoryResponse(
	@field:SerializedName("error")
	val error: Boolean = false,
	@field:SerializedName("message")
	val message: String = ""
) {
        /** Indicates whether the upload succeeded without server-side errors. */
        val isSuccess: Boolean get() = !error
}
