package com.realtorwako.socialposter.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import java.util.Date
import java.util.UUID

@Parcelize
data class User(
    val id: String,
    val email: String,
    val username: String,
    val avatarUrl: String? = null,
    val createdAt: Date = Date()
) : Parcelable

@Parcelize
data class Post(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val content: String,
    val mediaUrls: List<String> = emptyList(),
    val likes: Int = 0,
    val comments: Int = 0,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date(),
    val isLiked: Boolean = false,
    val user: User? = null
) : Parcelable

enum class PlatformType {
    FACEBOOK_PAGE, FACEBOOK_GROUP, WHATSAPP
}

@Parcelize
data class PlatformAccount(
    val id: String = UUID.randomUUID().toString(),
    val userId: String,
    val platformType: PlatformType,
    val accountName: String,
    val platformUserId: String? = null,
    val accessTokenEncrypted: String,
    val isActive: Boolean = true,
    val createdAt: Date = Date()
) : Parcelable
