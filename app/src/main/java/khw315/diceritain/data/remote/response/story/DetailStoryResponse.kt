@file:Suppress("unused")

package khw315.diceritain.data.remote.response.story

import android.os.Build
import androidx.annotation.Keep
import androidx.annotation.RequiresApi
import com.google.gson.annotations.SerializedName
import java.time.Instant

@Keep
data class DetailStoryResponse(
	@field:SerializedName("error")
	val error: Boolean = false,
	@field:SerializedName("message")
	val message: String = "",
	@field:SerializedName("story")
	val story: Story? = null
) {
	val isSuccess: Boolean get() = !error && story != null
}

@Keep
data class Story(
	@field:SerializedName("photoUrl")
	val photoUrl: String? = null,

	@field:SerializedName("createdAt")
	val createdAt: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("description")
	val description: String? = null,

        // Handles longitude provided as either a number or string
        @field:SerializedName(value = "lon", alternate = ["lng", "longitude"])
        @com.google.gson.annotations.JsonAdapter(FlexibleDoubleAdapter::class)
        val lon: Double? = null,

	@field:SerializedName("id")
	val id: String? = null,

	@field:SerializedName(value = "lat", alternate = ["latitude"])
	@com.google.gson.annotations.JsonAdapter(FlexibleDoubleAdapter::class)
	val lat: Double? = null
) {
        /**
         * Parses the ISO-8601 timestamp when available. Older Android versions
         * require Java 8 desugaring for this to work.
         */
        val createdAtInstant: Instant? @RequiresApi(Build.VERSION_CODES.O)
            get() =
                createdAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
}
