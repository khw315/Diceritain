package khw315.diceritain.ui.auth.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.switchMap
import khw315.diceritain.data.Repository
import khw315.diceritain.data.remote.response.auth.LoginResult
import khw315.diceritain.utils.ResultState

class LoginViewModel(private val repository: Repository) : ViewModel() {

    private val loginRequest = MutableLiveData<Pair<String, String>>()

    val loginResult: LiveData<ResultState<LoginResult>> =
        loginRequest.switchMap { (email, password) ->
            // repository.login already returns LiveData<ResultState<LoginResult>>
            repository.login(email, password)
        }

    fun performLogin(email: String, password: String) {
        loginRequest.value = email to password
    }
}