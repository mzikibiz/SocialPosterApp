package com.realtorwako.socialposter.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.realtorwako.socialposter.repository.SocialRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(navController: NavController, repository: SocialRepository) {
    var isEditing by remember { mutableStateOf(false) }
    var username by remember { mutableStateOf("") }
    var avatarUrl by remember { mutableStateOf<String?>(null) }
    var currentUser by remember { mutableStateOf<com.realtorwako.socialposter.data.User?>(null) }
    val coroutineScope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        currentUser = repository.getCurrentUser()
        username = currentUser?.username ?: ""
        avatarUrl = currentUser?.avatarUrl
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = { IconButton(onClick = { isEditing = !isEditing }) { Icon(if (isEditing) Icons.Default.Check else Icons.Default.Edit, contentDescription = if (isEditing) "Save" else "Edit") } }
            )
        }
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(modifier = Modifier.size(100.dp)) {
                if (avatarUrl != null) {
                    AsyncImage(model = avatarUrl, contentDescription = "Profile picture", modifier = Modifier.fillMaxSize().clip(CircleShape), contentScale = ContentScale.Crop)
                } else {
                    Icon(Icons.Default.AccountCircle, contentDescription = "Default avatar", modifier = Modifier.fillMaxSize())
                }
                if (isEditing) {
                    IconButton(onClick = { /* Pick image */ }, modifier = Modifier.align(Alignment.BottomEnd)) {
                        Icon(Icons.Default.Camera, contentDescription = "Change photo")
                    }
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            if (isEditing) {
                OutlinedTextField(value = username, onValueChange = { username = it }, label = { Text("Username") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            } else {
                Text(text = username, style = MaterialTheme.typography.headlineSmall)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = currentUser?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(32.dp))
            Card(modifier = Modifier.fillMaxWidth(), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    StatItem(count = "0", label = "Posts")
                    StatItem(count = "0", label = "Followers")
                    StatItem(count = "0", label = "Following")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Text(text = "Connected Accounts", style = MaterialTheme.typography.titleMedium, modifier = Modifier.align(Alignment.Start))
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {}) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Facebook, contentDescription = "Facebook")
                        Text("Facebook Pages & Groups")
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Add")
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Card(modifier = Modifier.fillMaxWidth(), onClick = {}) {
                Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Icon(Icons.Default.Chat, contentDescription = "WhatsApp")
                        Text("WhatsApp Business")
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = "Add")
                }
            }
            Spacer(modifier = Modifier.height(32.dp))
            Button(onClick = {
                coroutineScope.launch {
                    repository.signOut()
                    navController.navigate("login") { popUpTo("home") { inclusive = true } }
                }
            }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)) {
                Text("Logout")
            }
        }
    }
}

@Composable
fun StatItem(count: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = count, style = MaterialTheme.typography.titleLarge)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}
