
package com.example.abhyas

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

data class TutorRequest(
    val question: String,
    val subject: String
)

data class TutorResponse(
    val success: Boolean,
    val answer: String?,
    val error: String?
)

interface ApiService {

    @POST("ask")
    suspend fun askTutor(
        @Body request: TutorRequest
    ): TutorResponse

    companion object {
        private const val BASE_URL =
            "http://10.233.97.210:5000/"

        val api: ApiService by lazy {
            Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(
                    GsonConverterFactory.create()
                )
                .build()
                .create(ApiService::class.java)
        }
    }
}
