package khw315.diceritain

import khw315.diceritain.data.remote.response.story.ListStoryItem

/**
 * Utility object that generates dummy [ListStoryItem] instances for tests.
 *
 * The generated list mimics a typical response from the stories endpoint but
 * contains predictable values so that assertions can be made easily.
 */
object DataDummy {
    /**
     * Creates a list of [ListStoryItem] used as fake data in tests.
     *
     * @param count number of items to generate, defaults to 101 to match existing tests.
     */
    fun generateDummyStoryResponse(count: Int = 101): List<ListStoryItem> =
        List(count) { index ->
            ListStoryItem(
                photoUrl = index.toString(),
                createdAt = "$index",
                name = "$index",
                description = "$index",
                lon = index.toDouble(),
                id = "$index",
                lat = index.toDouble()
            )
        }
}
