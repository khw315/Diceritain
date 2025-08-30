package khw315.diceritain.ui.maps

/**
 * ViewModel for [MapsActivity] responsible for loading stories that contain
 * location information so they can be displayed as markers on the map.
 */

import androidx.lifecycle.LiveData
import androidx.lifecycle.MediatorLiveData
import androidx.lifecycle.ViewModel
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.utils.ResultState

class MapsViewModel(private val repository: Repository) : ViewModel() {
    /** Backing property for the stories exposed to the UI. */
    private val _stories = MediatorLiveData<ResultState<List<ListStoryItem?>?>>()
    /**
     * Public immutable LiveData so Activities/Fragments can observe story
     * loading state without being able to modify it.
     */
    val stories: LiveData<ResultState<List<ListStoryItem?>?>> = _stories

    init {
        getStoriesWithLocation()
    }

    /**
     * Requests stories that include latitude and longitude from the repository.
     * The result is a single-shot LiveData emission; once a terminal state
     * ([ResultState.Success] or [ResultState.Error]) is received the source is
     * removed to avoid further updates.
     */
    private fun getStoriesWithLocation() {
        val resultLiveData = repository.getStoriesWithLocation()
        _stories.addSource(resultLiveData) { result ->
            _stories.value = result
            if (result is ResultState.Success || result is ResultState.Error) {
                _stories.removeSource(resultLiveData)
            }
        }
    }
}