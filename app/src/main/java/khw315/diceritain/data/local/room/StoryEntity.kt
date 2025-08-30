package khw315.diceritain.data.local.room

import androidx.room.Entity
import androidx.room.PrimaryKey
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.data.remote.response.story.Story

@Entity(tableName = "story")
data class StoryEntity(
    @PrimaryKey val id: String,
    val name: String?,
    val description: String?,
    val photoUrl: String?,
    val createdAt: String?,
    val lat: Double?,
    val lon: Double?
)

fun StoryEntity.toListStoryItem(): ListStoryItem = ListStoryItem(
    photoUrl = photoUrl,
    createdAt = createdAt,
    name = name,
    description = description,
    lon = lon,
    id = id,
    lat = lat
)

fun ListStoryItem.toEntity(): StoryEntity = StoryEntity(
    id = requireNotNull(id),
    name = name,
    description = description,
    photoUrl = photoUrl,
    createdAt = createdAt,
    lat = lat,
    lon = lon
)

fun StoryEntity.toStory(): Story = Story(
    photoUrl = photoUrl,
    createdAt = createdAt,
    name = name,
    description = description,
    lon = lon,
    id = id,
    lat = lat
)

fun Story.toEntity(): StoryEntity = StoryEntity(
    id = requireNotNull(id),
    name = name,
    description = description,
    photoUrl = photoUrl,
    createdAt = createdAt,
    lat = lat,
    lon = lon
)
