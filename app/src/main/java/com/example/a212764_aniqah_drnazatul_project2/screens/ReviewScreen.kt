package com.example.a212764_aniqah_drnazatul_project2.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.compose.foundation.shape.RoundedCornerShape
import com.example.a212764_aniqah_drnazatul_project2.data.ReviewEntity
import com.example.a212764_aniqah_drnazatul_project2.data.TrailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    navController: NavController,
    trailId: Int,
    viewModel: TrailViewModel,
    isReadOnly: Boolean = false
) {
    val context = LocalContext.current // 🌟 Ditambah untuk kegunaan Toast notification Firebase
    val trail = viewModel.allTrails.find { it.id == trailId }
    var name by remember { mutableStateOf("") }
    var comment by remember { mutableStateOf("") }
    var rating by remember { mutableStateOf(5) }

    var editingReview by remember { mutableStateOf<ReviewEntity?>(null) }

    val roomReviews by viewModel.getReviewsFromRoom(trailId).collectAsState(initial = emptyList()) //step 1 fetch data

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (isReadOnly) "Community Feed" else if (editingReview != null) "Edit Your Review" else "Write a Review", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier.padding(padding).fillMaxSize().padding(16.dp)
        ) {
            if (trail != null) {
                Text(text = "Trail: ${trail.title}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))

                if (!isReadOnly) {
                    Card(modifier = Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Your Name") },
                                modifier = Modifier.fillMaxWidth(),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = comment,
                                onValueChange = { comment = it },
                                label = { Text("Write a comment...") },
                                modifier = Modifier.fillMaxWidth(),
                                minLines = 3
                            )

                            // 🌟 KOMPONEN BINTANG INTERAKTIF (BOLEH KLIK)
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("Tap to Rate:", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                for (i in 1..5) {
                                    IconButton(
                                        onClick = { rating = i },
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (i <= rating) Icons.Default.Star else Icons.Default.StarBorder,
                                            contentDescription = "$i Stars",
                                            tint = if (i <= rating) Color(0xFFFFD700) else MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = {
                                        if (name.isNotBlank() && comment.isNotBlank()) {
                                            val currentEdit = editingReview
                                            if (currentEdit != null) {
                                                // PROSES EDIT
                                                val updatedReview = currentEdit.copy(userName = name, comment = comment, rating = rating.toFloat())
                                                viewModel.updateReview(updatedReview)
                                                editingReview = null
                                            } else {
                                                // 1. 🏠 PROSES POST BARU LOKAL (Room Database)
                                                viewModel.addReviewToTrail(trailId, name, comment, rating.toFloat())

                                                // 2. 🌟 INTEGRASI CLOUD FIREBASE DATABASE
                                                try {
                                                    val firestore = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                                                    val cloudReview = hashMapOf(
                                                        "trailId" to trailId,
                                                        "trailTitle" to (trail?.title ?: "Unknown Trail"),
                                                        "userName" to name,
                                                        "comment" to comment,
                                                        "rating" to rating.toFloat(),
                                                        "timestamp" to com.google.firebase.firestore.FieldValue.serverTimestamp()
                                                    )

                                                    firestore.collection("public_community_feed")
                                                        .add(cloudReview)
                                                        .addOnSuccessListener {
                                                            android.widget.Toast.makeText(
                                                                context,
                                                                "☁️ Review Synced to Firebase Cloud!",
                                                                android.widget.Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                } catch (e: Exception) {
                                                }
                                            }
                                            name = ""
                                            comment = ""
                                            rating = 5 // Reset balik jadi 5 bintang
                                        }
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(if (editingReview != null) "Save Changes" else "Post Review")
                                }

                                if (editingReview != null) {
                                    OutlinedButton(
                                        onClick = {
                                            editingReview = null
                                            name = ""
                                            comment = ""
                                            rating = 5
                                        },
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("Cancel")
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }

                Text(text = "Recent Reviews (${roomReviews.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                if (roomReviews.isEmpty()) {
                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                        Text("No reviews yet. Be the first to share!", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(roomReviews) { review ->
                            ReviewItem(
                                author = review.userName,
                                text = review.comment,
                                ratingValue = review.rating, // 🌟 Pasang nilai rating dari Room Database
                                isReadOnly = isReadOnly,
                                onEditClick = {
                                    editingReview = review
                                    name = review.userName
                                    comment = review.comment
                                    rating = review.rating.toInt() // Set bintang atas ikut review yang nak di-edit
                                },
                                onDeleteClick = {
                                    viewModel.deleteReview(review)
                                }
                            )
                        }
                    }
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Select a trail to see reviews")
                }
            }
        }
    }
}

@Composable
fun ReviewItem(
    author: String,
    text: String,
    ratingValue: Float, // 🌟 Terima parameter rating dinamik
    isReadOnly: Boolean,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
    ) {
        Row(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.Top) {
                Surface(modifier = Modifier.size(40.dp), shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.padding(8.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(text = author, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium)

                    // 🌟 PAPARAN BINTANG MENGIKUT RATING YANG DISIMPAN
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (i in 1..5) {
                            Icon(
                                imageVector = if (i <= ratingValue) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (i <= ratingValue) Color(0xFFFFD700) else MaterialTheme.colorScheme.outline
                            )
                        }
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "(${ratingValue.toInt()}.0)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = text, style = MaterialTheme.typography.bodyMedium)
                }
            }

            if (!isReadOnly) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                    }
                }
            }
        }
    }
}