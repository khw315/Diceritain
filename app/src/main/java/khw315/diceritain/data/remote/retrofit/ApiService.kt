package khw315.diceritain.data.remote.retrofit

import khw315.diceritain.data.remote.response.auth.LoginResponse
import khw315.diceritain.data.remote.response.auth.RegisterResponse
import khw315.diceritain.data.remote.response.story.DetailStoryResponse
import khw315.diceritain.data.remote.response.story.StoryResponse
import khw315.diceritain.data.remote.response.story.UploadStoryResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.*

/**
 * Retrofit service defining endpoints for authentication and story operations.
 * Paging parameters (`page`, `size`) in `getStories` support endless scrolling.
 */
interface ApiService {

    @FormUrlEncoded
    @POST("register")
    suspend fun register(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String
    ): RegisterResponse

    @FormUrlEncoded
    @POST("login")
    suspend fun login(
        @Field("email") email: String,
        @Field("password") password: String
    ): LoginResponse

    /**
     * Retrieve a page of stories from the backend.
     *
     * @param page 1-based page index (1 for the first page).
     * @param size Number of items to load for this request.
     */
    @GET("stories")
    suspend fun getStories(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): StoryResponse

    @GET("stories/{id}")
    suspend fun getStoryDetail(@Path("id") id: String): DetailStoryResponse

    @Multipart
    @POST("stories")
    suspend fun uploadImage(
        @Part file: MultipartBody.Part,
        @Part("description") description: RequestBody,
        @Part("lat") lat: RequestBody?,
        @Part("lon") lon: RequestBody?
    ): UploadStoryResponse

    @GET("stories")
    suspend fun getStoriesWithLocation(
        @Query("location") location: Int = 1,
    ): StoryResponse
}