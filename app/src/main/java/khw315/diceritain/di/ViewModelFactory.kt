package khw315.diceritain.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import khw315.diceritain.data.Repository
import khw315.diceritain.ui.add.AddStoryViewModel
import khw315.diceritain.ui.auth.login.LoginViewModel
import khw315.diceritain.ui.auth.register.RegisterViewModel
import khw315.diceritain.ui.detail.DetailViewModel
import khw315.diceritain.ui.main.StoryViewModel
import khw315.diceritain.ui.maps.MapsViewModel
import khw315.diceritain.ui.settings.SettingsViewModel

class ViewModelFactory private constructor(
    private val repository: Repository
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(LoginViewModel::class.java)     -> LoginViewModel(repository) as T
        modelClass.isAssignableFrom(RegisterViewModel::class.java)  -> RegisterViewModel(repository) as T
        modelClass.isAssignableFrom(StoryViewModel::class.java)     -> StoryViewModel(repository) as T
        modelClass.isAssignableFrom(SettingsViewModel::class.java)  -> SettingsViewModel(repository) as T
        modelClass.isAssignableFrom(DetailViewModel::class.java)    -> DetailViewModel(repository) as T
        modelClass.isAssignableFrom(AddStoryViewModel::class.java)  -> AddStoryViewModel(repository) as T
        modelClass.isAssignableFrom(MapsViewModel::class.java)      -> MapsViewModel(repository) as T
        else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }

    companion object {
        @Volatile
        private var INSTANCE: ViewModelFactory? = null

        @JvmStatic
        fun getInstance(context: Context): ViewModelFactory {
            val appContext = context.applicationContext
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: ViewModelFactory(
                    repository = Injection.provideRepository(appContext)
                ).also { INSTANCE = it }
            }
        }

    }
}