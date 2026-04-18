package com.realtorwako.socialposter.repository

import android.content.Context
import com.realtorwako.socialposter.data.PlatformAccount
import com.realtorwako.socialposter.data.Post
import com.realtorwako.socialposter.data.User
import com.realtorwako.socialposter.data.remote.SupabaseClient

class SocialRepository(
    private val supabaseClient: SupabaseClient,
    private val context: Context
) {
    suspend fun getCurrentUser(): User? = null
    suspend fun signIn(email: String, password: String): Result<User> = Result.failure(Exception("Not implemented"))
    suspend fun signUp(email: String, password: String, username: String): Result<User> = Result.failure(Exception("Not implemented"))
    suspend fun signOut() {}
    suspend fun getPosts(page: Int, pageSize: Int): Result<List<Post>> = Result.success(emptyList())
    suspend fun createPost(content: String, mediaUrls: List<String>, platformAccountIds: List<String>): Result<Post> = Result.failure(Exception("Not implemented"))
    suspend fun likePost(postId: String): Result<Unit> = Result.success(Unit)
    suspend fun getPlatformAccounts(): Result<List<PlatformAccount>> = Result.success(emptyList())
}
