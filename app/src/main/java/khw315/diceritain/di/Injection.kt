package khw315.diceritain.di

import android.content.Context
import khw315.diceritain.data.Repository
import khw315.diceritain.data.local.pref.UserPreference
import khw315.diceritain.data.local.pref.dataStore
import khw315.diceritain.data.remote.retrofit.ApiConfig
import khw315.diceritain.data.local.room.StoryDatabase

object Injection {

    @Volatile
    private var repository: Repository? = null

    fun provideRepository(context: Context): Repository {
        val appContext = context.applicationContext
        return repository ?: synchronized(this) {
            repository ?: run {
                val pref = UserPreference.getInstance(appContext.dataStore)
                val apiService = ApiConfig.getApiService(pref)
                val database = StoryDatabase.getDatabase(appContext)
                Repository.getInstance(pref, apiService, database)
            }.also { repository = it }
        }
    }
}