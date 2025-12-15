package com.ujanglukmanbdg.tarucingstory.data.remote.retrofit

import com.ujanglukmanbdg.tarucingstory.data.remote.response.AddNewStoryResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.response.AllStoriesResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.response.LoginResultResponse
import com.ujanglukmanbdg.tarucingstory.data.remote.response.RegisterResultResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.Call
import retrofit2.http.Query

interface ApiService {

    @FormUrlEncoded
    @POST("register")
    fun postRegister(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("password") password: String
    ): Call<RegisterResultResponse>

    @GET("stories")
    fun getAllStories(
        @Header("Authorization") token: String
    ): Call<AllStoriesResultResponse>

    @FormUrlEncoded
    @POST("login")
    fun postLogin(
        @Field("email") email : String,
        @Field("password") password: String
    ): Call<LoginResultResponse>

    @Multipart
    @POST("stories")
    fun postStory(
        @Header("Authorization") token: String,
        @Part("description") description: RequestBody,
        @Part photo: MultipartBody.Part,
        @Part("lat") lat: Float?,
        @Part("lon") lon: Float?,
    ): Call<AddNewStoryResultResponse>

    @GET("stories?location=0")
    suspend fun getAllTarucingStories(
        @Header("Authorization") token: String,
        @Query("page") page: Int,
        @Query("size") size: Int
    ) : AllStoriesResultResponse
}