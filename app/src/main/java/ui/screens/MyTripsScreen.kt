package ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.project_mobile_app.R
import data.TripRepository

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyTripsScreen(
    onBackClick: () -> Unit,
    onTripClick: (String) -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val repository = remember { TripRepository() }

    var trips by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(repository) {
        repository.getJoinedTrips()
            .addOnSuccessListener { joinedTrips ->
                trips = joinedTrips
                isLoading = false
            }
            .addOnFailureListener { error ->
                android.util.Log.e("MyTrips", "Could not load joined trips", error)
                errorMessage = "Couldn't load your trips."
                isLoading = false
            }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Text("My trips", fontWeight = FontWeight.SemiBold)
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.primary
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background
                )
            )
        }
    ) { padding ->
        val contentModifier = Modifier
            .padding(padding)
            .fillMaxSize()

        when {
            isLoading -> {
                Box(
                    modifier = contentModifier,
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            errorMessage != null || trips.isEmpty() -> {
                Box(
                    modifier = contentModifier.padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "You haven't joined any trips yet.",
                        color = if (errorMessage != null) {
                            colors.error
                        } else {
                            colors.onSurfaceVariant
                        }
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = contentModifier,
                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Column(
                            modifier = Modifier.padding(bottom = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Your trips",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = colors.onBackground
                            )

                            Text(
                                text = if (trips.size == 1) {
                                    "1 joined trip"
                                } else {
                                    "${trips.size} joined trips"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.onSurfaceVariant
                            )
                        }
                    }

                    items(trips, key = { it.first }) { (tripId, title) ->
                        JoinedTripCard(
                            tripId = tripId,
                            title = title,
                            onClick = { onTripClick(tripId) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun JoinedTripCard(
    tripId: String,
    title: String,
    onClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme
    val cover = when (tripId) {
        "trip_002" -> R.drawable.souq_al_zal
        "trip_002" -> R.drawable.trip_jeddah_food
        "trip_003" -> R.drawable.trip_diriyah_heritage
        else -> null
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colors.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val imageModifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(12.dp))

                if (cover != null) {
                    Image(
                        painter = painterResource(cover),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = imageModifier
                    )
                } else {
                    Surface(
                        modifier = imageModifier,
                        color = colors.secondaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Groups,
                                contentDescription = null,
                                tint = colors.onSecondaryContainer
                            )
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedButton(
                onClick = onClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("View details")
                Spacer(Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}