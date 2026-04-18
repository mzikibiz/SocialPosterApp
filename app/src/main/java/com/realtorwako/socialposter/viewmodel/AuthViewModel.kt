package com.realtorwako.socialposter.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.realtorwako.socialposter.data.User
import com.realtorwako.socialposter.repository.SocialRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class AuthViewModel(private val repository: SocialRepository) : ViewModel() {
    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    fun checkAuthState() {
        viewModelScope.launch {
            val user = repository.getCurrentUser()
            if (user != null) { _currentUser.value = user; _authState.value = AuthState.Authenticated }
            else { _authState.value = AuthState.Unauthenticated }
        }
    }
    
    fun signIn(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repository.signIn(email, password).onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Authenticated
                onResult(true, null)
            }.onFailure { error ->
                _authState.value = AuthState.Unauthenticated(error.message)
                onResult(false, error.message)
            }
        }
    }
    
    fun signUp(email: String, password: String, username: String, onResult: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            repository.signUp(email, password, username).onSuccess { user ->
                _currentUser.value = user
                _authState.value = AuthState.Authenticated
                onResult(true, null)
            }.onFailure { error ->
                _authState.value = AuthState.Unauthenticated(error.message)
                onResult(false, error.message)
            }
        }
    }
    
    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            _currentUser.value = null
            _authState.value = AuthState.Unauthenticated
        }
    }
    
    sealed class AuthState {
        object Loading : AuthState()
        object Authenticated : AuthState()
        data class Unauthenticated(val error: String? = null) : AuthState()
    }
}

class AuthViewModelFactory(private val repository: SocialRepository) : androidx.lifecycle.ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AuthViewModel::class.java)) @Suppress("UNCHECKED_CAST") return AuthViewModel(repository) as T
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
