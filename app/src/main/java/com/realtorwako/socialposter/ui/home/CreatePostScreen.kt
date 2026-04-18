package com.realtorwako.socialposter.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.realtorwako.socialposter.data.PlatformAccount
import com.realtorwako.socialposter.repository.SocialRepository
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePostScreen(navController: NavController, repository: SocialRepository) {
    var content by remember { mutableStateOf("") }
    var selectedAccounts by remember { mutableStateOf(setOf<String>()) }
    var accounts by remember { mutableStateOf<List<PlatformAccount>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    val scaffoldState = rememberScaffoldState()
    val coroutineScope = rememberCoroutineScope()
    
    LaunchedEffect(Unit) {
        repository.getPlatformAccounts().onSuccess { platformAccounts -> accounts = platformAccounts }
    }
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Create Post") },
                navigationIcon = { IconButton(onClick = { navController.navigateUp() }) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") } },
                actions = {
                    Button(onClick = {
                        coroutineScope.launch {
                            isLoading = true
                            val result = repository.createPost(content = content, mediaUrls = emptyList(), platformAccountIds = selectedAccounts.toList())
                            isLoading = false
                            if (result.isSuccess) {
                                scaffoldState.snackbarHost.showSnackbar("Post created!")
                                navController.navigateUp()
                            } else {
                                scaffoldState.snackbarHost.showSnackbar("Error: ${result.exceptionOrNull()?.message}")
                            }
                        }
                    }, enabled = content.isNotBlank() && selectedAccounts.isNotEmpty()) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp)) else Text("Post")
                    }
                }
            )
        },
        scaffoldState = scaffoldState
    ) { paddingValues ->
        Column(modifier = Modifier.fillMaxSize().padding(paddingValues).padding(16.dp)) {
            OutlinedTextField(value = content, onValueChange = { content = it }, label = { Text("What's on your mind?") }, modifier = Modifier.fillMaxWidth(), minLines = 5, maxLines = 10)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Post to:", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            LazyColumn {
                items(accounts) { account ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = selectedAccounts.contains(account.id), onCheckedChange = { isChecked ->
                            selectedAccounts = if (isChecked) selectedAccounts + account.id else selectedAccounts - account.id
                        })
                        Column(modifier = Modifier.padding(start = 8.dp)) {
                            Text(text = account.accountName, fontWeight = FontWeight.Medium)
                            Text(text = account.platformType.toString(), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Divider()
                }
            }
        }
    }
}
