package khw315.diceritain.ui.detail

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.story.Story
import khw315.diceritain.utils.ResultState

class DetailViewModel(private val repository: Repository) : ViewModel() {

    private val storyId = MutableLiveData<String>()

    // Fetch story details whenever the requested ID changes
    val detailStory: LiveData<ResultState<Story?>> =
        storyId.switchMap { id -> repository.getStoryDetail(id) }

    fun getStoryDetail(id: String) {
        if (storyId.value != id) storyId.value = id
    }
}