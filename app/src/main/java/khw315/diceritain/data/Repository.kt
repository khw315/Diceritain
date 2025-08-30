package khw315.diceritain.data

import android.annotation.SuppressLint
import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.liveData
import androidx.paging.ExperimentalPagingApi
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.google.gson.Gson
import khw315.diceritain.R
import khw315.diceritain.data.local.pref.UserPreference
import khw315.diceritain.data.local.room.StoryDatabase
import khw315.diceritain.data.local.room.toListStoryItem
import khw315.diceritain.data.local.room.toStory
import khw315.diceritain.data.local.room.toEntity as storyToEntity
import khw315.diceritain.data.remote.response.auth.LoginResponse
import khw315.diceritain.data.remote.response.auth.LoginResult
import khw315.diceritain.data.remote.response.auth.RegisterResponse
import khw315.diceritain.data.remote.response.story.ListStoryItem
import khw315.diceritain.data.remote.response.story.Story
import khw315.diceritain.data.remote.response.story.UploadStoryResponse
import khw315.diceritain.data.remote.retrofit.ApiService
import khw315.diceritain.utils.ErrorType
import khw315.diceritain.utils.EspressoIdlingResource.wrapEspressoIdlingResource
import khw315.diceritain.utils.ResultState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import retrofit2.HttpException
import java.io.File

class Repository private constructor(
    private val userPreference: UserPreference,
    private val apiService: ApiService,
    private val database: StoryDatabase
) {

    private val gson = Gson()
    fun isUserLoggedIn(): Flow<Boolean> = userPreference.isUserLoggedIn()
    suspend fun logout() = userPreference.logout()

    fun getDarkMode(): Flow<Boolean> = userPreference.getDarkMode()
    suspend fun setDarkMode(enabled: Boolean) = userPreference.setDarkMode(enabled)

    fun getLanguage(): Flow<String> = userPreference.getLanguage()
    suspend fun setLanguage(code: String) = userPreference.setLanguage(code)

    fun register(
        name: String,
        email: String,
        password: String
    ): LiveData<ResultState<RegisterResponse>> = liveData(Dispatchers.IO) {
        emit(ResultState.Loading)
        try {
            val response = apiService.register(name, email, password)
            if (!response.error) {
                emit(ResultState.Success(response))
            } else {
                emit(ResultState.Error(ErrorType.ApiError(response.message)))
            }
        } catch (e: HttpException) {
            // HTTP 400 means the email address is already registered
            if (e.code() == 400) {
                emit(ResultState.Error(ErrorType.ResourceError(R.string.already_taken)))
            } else {
                emit(httpError(e, RegisterResponse::class.java) { it.message })
            }
        } catch (e: Exception) {
            Log.e(TAG, "register: ${e.message}")
            emit(ResultState.Error(ErrorType.ApiError(e.message.orEmpty())))
        }
    }

    @SuppressLint("SuspiciousIndentation")
    fun login(
        email: String,
        password: String
    ): LiveData<ResultState<LoginResult>> = liveData(Dispatchers.IO) {
        wrapEspressoIdlingResource {
            emit(ResultState.Loading)
            try {
                val response = apiService.login(email, password)
                if (!response.error) {
                    // requireLoginResult() guarantees a non-null LoginResult and throws if missing
                    val loginResult = response.requireLoginResult()
                    userPreference.saveSession(loginResult)
                    emit(ResultState.Success(loginResult))
                } else {
                    emit(ResultState.Error(ErrorType.ApiError(response.message)))
                }
            } catch (e: HttpException) {
                // HTTP 401 indicates the provided credentials are invalid
                if (e.code() == 401) {
                    emit(ResultState.Error(ErrorType.ResourceError(R.string.error_wrong_credentials)))
                } else {
                    emit(httpError(e, LoginResponse::class.java) { it.message })
                }
            } catch (e: Exception) {
                Log.e(TAG, "login: ${e.message}")
                emit(ResultState.Error(ErrorType.ResourceError(R.string.login_failed)))
            }
        }
    }

    /**
     * Stream paginated stories backed by the local database and synchronized
     * with the network via [StoryRemoteMediator].
     */
    @OptIn(ExperimentalPagingApi::class)
    fun getStories(): Flow<PagingData<ListStoryItem>> {
        val pagingSourceFactory = { database.storyDao().getStories() }
        return Pager(
            config = PagingConfig(pageSize = 20),
            remoteMediator = StoryRemoteMediator(database, apiService),
            pagingSourceFactory = pagingSourceFactory
        ).flow.map { data ->
            data.map { it.toListStoryItem() }
        }
    }

    fun getStoryDetail(id: String): LiveData<ResultState<Story?>> = liveData(Dispatchers.IO) {
        emit(ResultState.Loading)
        try {
            val response = apiService.getStoryDetail(id)
            if (!response.error && response.story != null) {
                val story = response.story
                database.storyDao().insertStories(listOf(story.storyToEntity()))
                emit(ResultState.Success(story))
            } else {
                emit(ResultState.Error(ErrorType.ApiError(response.message)))
            }
        } catch (e: Exception) {
            Log.e(TAG, "getStoryDetail: ${e.message}")
            val cached = database.storyDao().getStoryById(id)?.toStory()
            if (cached != null) {
                emit(ResultState.Success(cached))
            } else {
                emit(ResultState.Error(ErrorType.ApiError(e.message.orEmpty())))
            }
        }
    }

fun uploadImage(imageFile: File, description: String, lat: Double?, lon: Double?) = liveData {
        emit(ResultState.Loading)
        val descriptionRequestBody = description.toRequestBody("text/plain".toMediaType())
        val requestImageFile = imageFile.asRequestBody("image/jpeg".toMediaType())
        val multipartBody = MultipartBody.Part.createFormData(
            "photo",
            imageFile.name,
            requestImageFile
        )
        val latRequestBody = lat?.toString()?.toRequestBody("text/plain".toMediaType())
        val lonRequestBody = lon?.toString()?.toRequestBody("text/plain".toMediaType())

        try {
            val successResponse = apiService.uploadImage(
                multipartBody,
                descriptionRequestBody,
                latRequestBody,
                lonRequestBody
            )

            if (successResponse.error) {
                emit(ResultState.Error(ErrorType.ApiError(successResponse.message)))
            } else {
                emit(ResultState.Success(successResponse))
            }
        } catch (e: HttpException) {
            val errorBody = e.response()?.errorBody()?.string()
            val errorResponse = Gson().fromJson(errorBody, UploadStoryResponse::class.java)
            emit(ResultState.Error(ErrorType.ApiError(errorResponse.message)))
        } catch (e: Exception) {
            emit(ResultState.Error(ErrorType.ApiError(e.message!!)))
            emit(ResultState.Error(ErrorType.ResourceError(R.string.upload_failed)))
        }
    }

    private fun <E> httpError(
        e: HttpException,
        errorBodyClass: Class<E>,
        messageOf: (E) -> String
    ): ResultState.Error {
        val parsedMessage = parseErrorMessage(e, errorBodyClass, messageOf)
        return ResultState.Error(ErrorType.ApiError(parsedMessage))
    }

    private fun <E> parseErrorMessage(
        e: HttpException,
        errorBodyClass: Class<E>,
        messageOf: (E) -> String
    ): String {
        return try {
            val raw = e.response()?.errorBody()?.string()
            if (raw.isNullOrBlank()) {
                "HTTP ${e.code()} - ${e.message()}"
            } else {
                val dto = gson.fromJson(raw, errorBodyClass)
                messageOf(dto).ifBlank { "HTTP ${e.code()} - ${e.message()}" }
            }
        } catch (_: Exception) {
            "HTTP ${e.code()} - ${e.message()}"
        }
    }

    fun getStoriesWithLocation(): LiveData<ResultState<List<ListStoryItem>>> = liveData {
        emit(ResultState.Loading)
        try {
            val response = apiService.getStoriesWithLocation()
            if (!response.error) {
                emit(ResultState.Success(response.listStory))
            } else {
                emit(ResultState.Error(ErrorType.ApiError(response.message)))
            }
        } catch (e: Exception) {
            Log.e("MapsViewModel", "getLocation: ${e.message.toString()}")
        }
    }

    companion object {
        private const val TAG = "Repository"

        @Volatile
        private var instance: Repository? = null

        fun getInstance(
            userPreference: UserPreference,
            apiService: ApiService,
            database: StoryDatabase
        ): Repository {
            return instance ?: synchronized(this) {
                instance ?: Repository(userPreference, apiService, database).also { instance = it }
            }
        }
    }
}
