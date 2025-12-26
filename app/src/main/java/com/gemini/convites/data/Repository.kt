package com.gemini.convites.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.gemini.convites.api.GeminiApi
import com.gemini.convites.models.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "gemini_prefs")

class Repository(private val context: Context, private val api: GeminiApi) {
    
    companion object {
        private val TOKEN_KEY = stringPreferencesKey("auth_token")
        private val USER_KEY = stringPreferencesKey("user_data")
    }
    
    // Auth
    suspend fun login(email: String, password: String): Result<LoginResponse> = try {
        val response = api.login(LoginRequest(email, password))
        if (response.success && response.token != null) {
            context.dataStore.edit { preferences ->
                preferences[TOKEN_KEY] = response.token
                preferences[USER_KEY] = response.user?.email ?: ""
            }
            Result.success(response)
        } else {
            Result.failure(Exception("Login failed"))
        }
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun logout(): Result<Unit> = try {
        val token = getToken()
        if (token != null) {
            api.logout("Bearer $token")
            context.dataStore.edit { preferences ->
                preferences.remove(TOKEN_KEY)
                preferences.remove(USER_KEY)
            }
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    fun getTokenFlow(): Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[TOKEN_KEY]
    }
    
    suspend fun getToken(): String? {
        var token: String? = null
        context.dataStore.data.collect { preferences ->
            token = preferences[TOKEN_KEY]
        }
        return token
    }
    
    // Invites
    suspend fun getInvites(page: Int = 1, status: String? = null, search: String? = null): Result<InvitesResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.getInvites("Bearer $token", page, 50, status, search)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getStats(): Result<InviteStats> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val stats = api.getStats("Bearer $token")
        Result.success(stats)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun createInvite(
        sellerEmailId: Int,
        sellerEmail: String,
        clientName: String,
        clientEmail: String,
        sentDate: String
    ): Result<CreateInviteResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.createInvite(
            "Bearer $token",
            CreateInviteRequest(sellerEmailId, sellerEmail, clientName, clientEmail, sentDate)
        )
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun updateInvite(
        id: Int,
        clientName: String? = null,
        clientEmail: String? = null,
        status: String? = null
    ): Result<UpdateInviteResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.updateInvite(
            "Bearer $token",
            id,
            UpdateInviteRequest(id, clientName, clientEmail, status)
        )
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun deleteInvite(id: Int): Result<DeleteResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.deleteInvite("Bearer $token", id)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun renewInvite(id: Int): Result<RenewResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.renewInvite("Bearer $token", id)
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun getRenewalHistory(inviteId: Int): Result<List<RenewalHistory>> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val history = api.getRenewalHistory("Bearer $token", inviteId)
        Result.success(history)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    // Seller Emails
    suspend fun getSellerEmails(): Result<List<SellerEmail>> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val emails = api.getSellerEmails("Bearer $token")
        Result.success(emails)
    } catch (e: Exception) {
        Result.failure(e)
    }
    
    suspend fun createSellerEmail(email: String): Result<CreateSellerEmailResponse> = try {
        val token = getToken() ?: return Result.failure(Exception("Not authenticated"))
        val response = api.createSellerEmail("Bearer $token", CreateSellerEmailRequest(email))
        Result.success(response)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
