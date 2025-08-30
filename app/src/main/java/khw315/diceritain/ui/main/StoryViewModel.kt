package khw315.diceritain.ui.main

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.story.ListStoryItem
import kotlinx.coroutines.flow.Flow
import androidx.paging.PagingData
import androidx.paging.cachedIn

/**
 * ViewModel for [StoryActivity] exposing user settings and paginated stories.
 */
class StoryViewModel(private val repository: Repository) : ViewModel() {

    // Expose the current login state
    val isLogin: LiveData<Boolean> = repository.isUserLoggedIn().asLiveData()

    // Flows for the activity to observe theme and language settings
    val darkModeFlow: Flow<Boolean> = repository.getDarkMode()
    val languageFlow: Flow<String> = repository.getLanguage()

    /** Stream of paginated stories backed by the local database. */
    val stories: Flow<PagingData<ListStoryItem>> =
        repository.getStories().cachedIn(viewModelScope)
}
