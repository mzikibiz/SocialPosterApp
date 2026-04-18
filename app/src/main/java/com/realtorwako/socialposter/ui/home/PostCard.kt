package com.realtorwako.socialposter.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.realtorwako.socialposter.data.Post
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun PostCard(post: Post, onLikeClick: () -> Unit, onCommentClick: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AsyncImage(model = post.user?.avatarUrl, contentDescription = "User avatar", modifier = Modifier.size(40.dp).clip(CircleShape), contentScale = ContentScale.Crop)
                    Column {
                        Text(text = post.user?.username ?: "Unknown User", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(text = formatDate(post.createdAt), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                IconButton(onClick = {}) { Icon(Icons.Default.MoreVert, contentDescription = "More") }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = post.content, fontSize = 14.sp, modifier = Modifier.padding(bottom = 8.dp))
            post.mediaUrls.forEach { imageUrl ->
                AsyncImage(model = imageUrl, contentDescription = "Post image", modifier = Modifier.fillMaxWidth().height(200.dp).padding(vertical = 4.dp), contentScale = ContentScale.Crop)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.clickable { onLikeClick() }) {
                    Icon(if (post.isLiked) Icons.Filled.Favorite else Icons.Default.FavoriteBorder, contentDescription = "Like", tint = if (post.isLiked) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface)
                    Text(text = "${post.likes}", fontSize = 12.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), modifier = Modifier.clickable { onCommentClick() }) {
                    Icon(Icons.Default.ChatBubbleOutline, contentDescription = "Comment")
                    Text(text = "${post.comments}", fontSize = 12.sp)
                }
                IconButton(onClick = {}) { Icon(Icons.Default.Share, contentDescription = "Share") }
            }
        }
    }
}

private fun formatDate(date: Date): String {
    val diff = Date().time - date.time
    return when {
        diff < 60 * 60 * 1000 -> "${diff / (60 * 1000)} minutes ago"
        diff < 24 * 60 * 60 * 1000 -> "${diff / (60 * 60 * 1000)} hours ago"
        else -> SimpleDateFormat("MMM dd", Locale.getDefault()).format(date)
    }
}
