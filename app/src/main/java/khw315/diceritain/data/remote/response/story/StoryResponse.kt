@file:Suppress("unused")

package khw315.diceritain.data.remote.response.story

import android.os.Build
import androidx.annotation.Keep
import androidx.annotation.RequiresApi
import com.google.gson.annotations.SerializedName
import java.time.Instant

@Keep
data class StoryResponse(
	@field:SerializedName("listStory")
	val listStory: List<ListStoryItem> = emptyList(),
	@field:SerializedName("error")
	val error: Boolean = false,
	@field:SerializedName("message")
	val message: String = ""
)

@Keep
data class ListStoryItem(
	@field:SerializedName("photoUrl")
	val photoUrl: String? = null,

	@field:SerializedName("createdAt")
	val createdAt: String? = null,

	@field:SerializedName("name")
	val name: String? = null,

	@field:SerializedName("description")
	val description: String? = null,

        // Handles longitude provided as a numeric or string value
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
         * Parses the ISO-8601 creation time if available. Requires Java 8
         * time APIs which may need desugaring on older Android versions.
         */
        val createdAtInstant: Instant? @RequiresApi(Build.VERSION_CODES.O)
            get() =
                createdAt?.let { runCatching { Instant.parse(it) }.getOrNull() }
}
