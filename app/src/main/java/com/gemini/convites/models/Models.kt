package com.gemini.convites.models

import kotlinx.serialization.Serializable
import java.time.LocalDate

@Serializable
data class User(
    val id: Int,
    val name: String?,
    val email: String?,
    val role: String = "user"
)

@Serializable
data class LoginRequest(
    val email: String,
    val password: String
)

@Serializable
data class LoginResponse(
    val success: Boolean,
    val user: User?,
    val token: String?
)

@Serializable
data class Invite(
    val id: Int,
    val clientName: String,
    val clientEmail: String,
    val sellerEmail: String,
    val sentDate: String,
    val expirationDate: String,
    val status: String
)

@Serializable
data class CreateInviteRequest(
    val sellerEmailId: Int,
    val sellerEmail: String,
    val clientName: String,
    val clientEmail: String,
    val sentDate: String,
    val expirationDays: Int = 30
)

@Serializable
data class UpdateInviteRequest(
    val id: Int,
    val clientName: String? = null,
    val clientEmail: String? = null,
    val status: String? = null
)

@Serializable
data class InviteStats(
    val active: Int,
    val expired: Int,
    val archived: Int,
    val freeEmails: Int,
    val availableSlots: Int
)

@Serializable
data class SellerEmail(
    val id: Int,
    val email: String,
    val inviteCount: Int = 0
)

@Serializable
data class RenewalHistory(
    val id: Int,
    val inviteId: Int,
    val previousExpiration: String,
    val newExpiration: String,
    val renewedAt: String
)
