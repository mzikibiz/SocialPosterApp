package com.realtorwako.socialposter

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.realtorwako.socialposter.data.remote.SupabaseClient
import com.realtorwako.socialposter.repository.SocialRepository
import com.realtorwako.socialposter.ui.auth.LoginScreen
import com.realtorwako.socialposter.ui.home.HomeScreen
import com.realtorwako.socialposter.ui.profile.ProfileScreen
import com.realtorwako.socialposter.ui.theme.SocialPosterTheme
import com.realtorwako.socialposter.viewmodel.AuthViewModel
import com.realtorwako.socialposter.viewmodel.AuthViewModelFactory
import com.realtorwako.socialposter.viewmodel.HomeViewModel
import com.realtorwako.socialposter.viewmodel.HomeViewModelFactory
import com.realtorwako.socialposter.ui.home.CreatePostScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val supabaseClient = SupabaseClient.getInstance(this)
        val repository = SocialRepository(supabaseClient, this)
        
        setContent {
            SocialPosterTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    AppNavigation(repository = repository)
                }
            }
        }
    }
}

@Composable
fun AppNavigation(repository: SocialRepository) {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    val authState by authViewModel.authState.collectAsState()
    
    LaunchedEffect(Unit) { authViewModel.checkAuthState() }
    
    NavHost(navController = navController, startDestination = if (authState is AuthViewModel.AuthState.Authenticated) "home" else "login") {
        composable("login") { LoginScreen(navController = navController, authViewModel = authViewModel) }
        composable("home") { HomeScreen(navController = navController, homeViewModel = viewModel(factory = HomeViewModelFactory(repository)), authViewModel = authViewModel) }
        composable("profile") { ProfileScreen(navController = navController, repository = repository) }
        composable("create_post") { CreatePostScreen(navController = navController, repository = repository) }
    }
}
