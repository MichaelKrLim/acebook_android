package com.example.acebook_android

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonIgnoreUnknownKeys
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

object ApiUtil {
    const val API_URL = "https://acebook-staging.orbitix.dev/api/";

    @Serializable
    data class AuthenticationCredentials(
        val email: String, val password: String
    )

    @Serializable
    data class AuthenticationResponse(
        val token: String?,
        val username: String?,
        val userId: String?,
        val avatar: String?,
        val message: String?
    )

    @Serializable
    data class Author(
        @SerialName("_id") val id: String?,
        val username: String?,
        val avatar: String?
    )

    @Serializable
    data class Option(
        val text: String?,
        val voteCount: Int?,
        @SerialName("_id") val id: String?
    )

    @Serializable
    data class Poll(
        val options: List<Option>?,
        val expires: String?,
        @SerialName("_id") val id: String?,
        val userVote: Int?
    )

    @Serializable
    data class Comment(
        @SerialName("_id") val id: String?,
        val content: String?,
        val author: Author?,
        val post: String?,
        val createdAt: String?,
        val updatedAt: String?
    )

    @JsonIgnoreUnknownKeys
    @Serializable
    data class Post(
        @SerialName("_id") val id: String?,
        val content: String?,
        val author: Author?,
        val poll: Poll? = null,
        val upvotes: List<String>?,
        val downvotes: List<String>?,
        val score: Int?,
        val tags: List<String>?,
        val resharedPostId: String? = null,
        val imageUrl: String?,
        val deletedAt: String?,
        val createdAt: String?,
        val updatedAt: String?,
        val comments: List<Comment>?,
    )

    @Serializable
    data class Posts(private val posts: List<Post> = emptyList()) : List<Post> by posts

    @Serializable
    data class TokenValidity(val valid: Boolean? = null)
}

interface Api {
    @POST("tokens/")
    suspend fun login(@Body credentials: ApiUtil.AuthenticationCredentials): ApiUtil.AuthenticationResponse;

    @GET("tokens/")
    suspend fun checkTokenIsValid(@Header("Authorization") token: String): ApiUtil.TokenValidity;

    @GET("posts/")
    suspend fun getPosts(@Header("Authorization") token: String): ApiUtil.Posts;
}


val json = Json {
    ignoreUnknownKeys = true
}
val retrofit = Retrofit.Builder()
    .baseUrl(ApiUtil.API_URL)
    .addConverterFactory(
        json.asConverterFactory(
            "application/json; charset=utf-8".toMediaType(),
        )
    )
    .build();

val api = retrofit.create(Api::class.java)