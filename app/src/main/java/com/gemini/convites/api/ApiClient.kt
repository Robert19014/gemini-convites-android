package com.gemini.convites.api

import com.gemini.convites.models.*
import kotlinx.serialization.json.Json
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.http.*

private const val BASE_URL = "https://geminconvite-hyqspctr.manus.space"

interface GeminiApi {
    
    // Auth
    @POST("/api/auth/login")
    suspend fun login(@Body request: LoginRequest): LoginResponse
    
    @POST("/api/auth/logout")
    suspend fun logout(@Header("Authorization") token: String)
    
    // Invites
    @GET("/api/invites/list")
    suspend fun getInvites(
        @Header("Authorization") token: String,
        @Query("page") page: Int = 1,
        @Query("limit") limit: Int = 50,
        @Query("status") status: String? = null,
        @Query("search") search: String? = null
    ): InvitesResponse
    
    @GET("/api/invites/stats")
    suspend fun getStats(@Header("Authorization") token: String): InviteStats
    
    @POST("/api/invites/create")
    suspend fun createInvite(
        @Header("Authorization") token: String,
        @Body request: CreateInviteRequest
    ): CreateInviteResponse
    
    @PUT("/api/invites/{id}")
    suspend fun updateInvite(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: UpdateInviteRequest
    ): UpdateInviteResponse
    
    @DELETE("/api/invites/{id}")
    suspend fun deleteInvite(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): DeleteResponse
    
    @POST("/api/invites/{id}/renew")
    suspend fun renewInvite(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): RenewResponse
    
    @GET("/api/invites/{id}/history")
    suspend fun getRenewalHistory(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): List<RenewalHistory>
    
    // Seller Emails
    @GET("/api/seller-emails/list")
    suspend fun getSellerEmails(@Header("Authorization") token: String): List<SellerEmail>
    
    @POST("/api/seller-emails/create")
    suspend fun createSellerEmail(
        @Header("Authorization") token: String,
        @Body request: CreateSellerEmailRequest
    ): CreateSellerEmailResponse
}

// Factory para criar instância do Retrofit
object ApiClientFactory {
    fun create(): GeminiApi {
        val json = Json { ignoreUnknownKeys = true }
        val contentType = "application/json".toMediaType()
        
        val httpClient = OkHttpClient.Builder()
            .build()
        
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
            .create(GeminiApi::class.java)
    }
}

@kotlinx.serialization.Serializable
data class InvitesResponse(
    val invites: List<Invite>,
    val total: Int,
    val page: Int,
    val totalPages: Int
)

@kotlinx.serialization.Serializable
data class CreateInviteResponse(
    val success: Boolean,
    val id: Int? = null,
    val error: String? = null
)

@kotlinx.serialization.Serializable
data class UpdateInviteResponse(
    val success: Boolean,
    val error: String? = null
)

@kotlinx.serialization.Serializable
data class DeleteResponse(
    val success: Boolean,
    val error: String? = null
)

@kotlinx.serialization.Serializable
data class RenewResponse(
    val success: Boolean,
    val newExpirationDate: String? = null,
    val error: String? = null
)

@kotlinx.serialization.Serializable
data class CreateSellerEmailRequest(
    val email: String
)

@kotlinx.serialization.Serializable
data class CreateSellerEmailResponse(
    val success: Boolean,
    val id: Int? = null,
    val error: String? = null
)
