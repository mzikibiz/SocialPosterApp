package com.realtorwako.socialposter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.realtorwako.socialposter.data.Post
import com.realtorwako.socialposter.repository.SocialRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class HomeViewModel(private val repository: SocialRepository) : ViewModel() {
    private val _posts = MutableStateFlow<List<Post>>(emptyList())
    val posts: StateFlow<List<Post>> = _posts.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    private var currentPage = 0
    private var hasMore = true
    
    init { loadPosts() }
    
    fun loadPosts() {
        if (_isLoading.value || !hasMore) return
        viewModelScope.launch {
            _isLoading.value = true
            repository.getPosts(page = currentPage, pageSize = 20).onSuccess { newPosts ->
                if (newPosts.isEmpty()) hasMore = false
                else { _posts.value = _posts.value + newPosts; currentPage++ }
            }
            _isLoading.value = false
        }
    }
    
    fun loadMorePosts() = loadPosts()
    
    fun likePost(postId: String) {
        viewModelScope.launch {
            repository.likePost(postId)
            _posts.value = _posts.value.map { post ->
                if (post.id == postId) post.copy(likes = post.likes + 1, isLiked = true) else post
            }
        }
    }
}

class HomeViewModelFactory(private val repository: SocialRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HomeViewModel::class.java)) @Suppress("UNCHECKED_CAST") return HomeViewModel(repository) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
