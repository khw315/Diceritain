package khw315.diceritain.ui.auth.register

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.auth.RegisterResponse
import khw315.diceritain.utils.ResultState

class RegisterViewModel(private val storyRepository: Repository) : ViewModel() {

    private val registerRequest = MutableLiveData<Triple<String, String, String>>()

    // Trigger repository.register whenever the request parameters change
    val register: LiveData<ResultState<RegisterResponse>> =
        registerRequest.switchMap { (name, email, password) ->
            storyRepository.register(name, email, password)
        }

    fun register(name: String, email: String, password: String) {
        registerRequest.value = Triple(name, email, password)
    }
}