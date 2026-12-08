package ui.screens


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MyReviewsPhotosScreen(
    reviews: List<UserExperienceReview> = emptyList(),
    onBackClick: () -> Unit = {},
    onExploreClick: () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme

    var selectedTab by rememberSaveable {
        mutableStateOf(0)
    }
    val visibleReviews = if (selectedTab == 0) {
        reviews
    } else {
        reviews.filter { it.photoUri != null }
    }
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector =
                            Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = "Back",
                        tint = colors.primary
                    )
                }

                Text(
                    text = "My reviews & photos",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
            }

            Text(
                text = "Your experiences, shared with others.",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Spacer(Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Reviews", "Photos").forEachIndexed { index, title ->
                    FilterChip(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        label = { Text(title) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(Modifier.height(24.dp))
            if (visibleReviews.isNotEmpty()) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 20.dp)
                ) {
                    items(visibleReviews, key = { it.id }) { review ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = colors.surface
                            )
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = review.placeTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )

                                if (selectedTab == 0) {
                                    Text(
                                        text = "${review.rating} / 5 ★",
                                        color = colors.primary
                                    )
                                    Text(
                                        text = review.comment,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                review.photoUri?.let { uri ->
                                    ReviewPhoto(
                                        uri = uri,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(180.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            if (visibleReviews.isEmpty()) Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = colors.surface
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (selectedTab == 0) {
                            Icons.Outlined.RateReview
                        } else {
                            Icons.Outlined.PhotoLibrary
                        },
                        contentDescription = null,
                        tint = colors.primary,
                        modifier = Modifier.size(40.dp)
                    )

                    Text(
                        text = if (selectedTab == 0) {
                            "No reviews yet"
                        } else {
                            "No photos yet"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Text(
                        text = if (selectedTab == 0) {
                            "Visit an experience and share your thoughts."
                        } else {
                            "Photos you share with your reviews will appear here."
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.onSurfaceVariant,
                        textAlign =
                            androidx.compose.ui.text.style.TextAlign.Center
                    )

                    Button(
                        onClick = onExploreClick,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Explore experiences")
                    }
                }
            }
        }
    }
}
data class UserExperienceReview(
    val id: String,
    val placeId: String,
    val placeTitle: String,
    val rating: Int,
    val comment: String,
    val photoUri: String? = null
)
@Composable
fun ReviewPhoto(
    uri: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val bitmap by produceState<android.graphics.Bitmap?>(
        initialValue = null,
        key1 = uri
    ) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val options = BitmapFactory.Options().apply {
                    inSampleSize = 4
                }

                context.contentResolver
                    .openInputStream(Uri.parse(uri))
                    ?.use { stream ->
                        BitmapFactory.decodeStream(
                            stream, null, options
                        )
                    }
            }.getOrNull()
        }
    }

    val loadedBitmap = bitmap

    if (loadedBitmap != null) {
        Image(
            bitmap = loadedBitmap.asImageBitmap(),
            contentDescription = "Experience photo",
            contentScale = ContentScale.Crop,
            modifier = modifier.clip(RoundedCornerShape(12.dp))
        )
    } else {
        Box(
            modifier = modifier,
            contentAlignment = Alignment.Center
        ) {
            Text("Photo preview unavailable")
        }
    }
}