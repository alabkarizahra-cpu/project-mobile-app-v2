package ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project_mobile_app.R
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
@Composable
fun TripDetailsRoute(
    tripId: String?,
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onMeetupLocationClick: () -> Unit = {},
    onItineraryClick: () -> Unit = {},
    onJoinTripClick: () -> Unit = {},
    tripViewModel: TripDetailsViewModel = viewModel(),

) {
    val state by tripViewModel.uiState.collectAsState()

    LaunchedEffect(tripId) {
        tripViewModel.loadTrip(tripId)
    }

    val title = state.title
    val dateLabel = state.dateLabel
    val context = LocalContext.current
    if (title != null && dateLabel != null) {
        TripDetailsScreen(
            onBackClick = onBackClick,
            onShareClick = onShareClick,
            onMeetupLocationClick = {
                val place = state.meetupPlace.orEmpty().trim()

                if (place.isBlank()) {
                    Toast.makeText(
                        context,
                        "Meetup location is unavailable.",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val query = Uri.encode(place)
                    val intent = Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse("geo:0,0?q=$query")
                    )

                    try {
                        context.startActivity(intent)
                    } catch (_: ActivityNotFoundException) {
                        Toast.makeText(
                            context,
                            "No maps app is available.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            },
            onItineraryClick = onItineraryClick,
            tripTitle = title,
            tripDateLabel = dateLabel,
            tripItinerary = state.itinerary,
            hasJoined = state.hasJoined,
            isJoining = state.isJoining,
            joinError = state.joinError,
            meetupPlace = state.meetupPlace,
            meetupTime = state.meetupTime,
            hostName = state.hostName,
            durationLabel = state.durationLabel,
            categories = state.categories,
            tripId = tripId,
            onJoinTripClick = {
                if (state.hasJoined == true) {
                    tripViewModel.leaveTrip(tripId) {}
                } else {
                    tripViewModel.joinTrip(tripId) {}
                }
            },
        )
    } else {
        Column(modifier = Modifier.padding(20.dp)) {
            TextButton(onClick = onBackClick) {
                Text("Back")
            }
            Text(state.errorMessage ?: "Loading trip…")
        }
    }
}

@Composable
fun TripDetailsScreen(
    onBackClick: () -> Unit = {},
    onShareClick: () -> Unit = {},
    onMeetupLocationClick: () -> Unit = {},
    onItineraryClick: () -> Unit = {},
    onJoinTripClick: () -> Unit = {},
    tripTitle: String = "Al Ahsa Heritage Morning",
    tripDateLabel: String = "Saturday, 17 October 2026",
    tripItinerary: List<String> = emptyList(),
    hasJoined: Boolean? = null,
    isJoining: Boolean = false,
    joinError: String? = null,
    meetupPlace: String? = null,
    meetupTime: String? = null,
    hostName: String? = null,
    durationLabel: String? = null,
    categories: List<String> = emptyList(),
    tripId: String? = null
) {
    val colors = MaterialTheme.colorScheme
    var showItinerary by rememberSaveable { mutableStateOf(false) }

    if (showItinerary) {
        AlertDialog(
            onDismissRequest = { showItinerary = false },
            title = { Text("Shared itinerary") },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (tripItinerary.isEmpty()) {
                        Text("No itinerary available yet.")
                    } else {
                        tripItinerary.forEach { stop ->
                            Text(stop)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showItinerary = false }) {
                    Text("Close")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBackClick) {
                Icon(
                    imageVector = Icons.Outlined.ArrowBack,
                    contentDescription = "Back",
                    tint = colors.primary
                )
            }

            Text(
                text = "Trip details",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = colors.onBackground,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onShareClick) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share trip",
                    tint = colors.primary
                )
            }
        }

        Image(
            painter = painterResource(
                id = when (tripId) {
                    "trip_002" -> R.drawable.trip_jeddah_food
                    "trip_003" -> R.drawable.trip_diriyah_heritage
                    else -> R.drawable.souq_al_zal
                }
            ),
            contentDescription = "Qaisariyah Souq",
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp)
                .clip(RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )

        Text(
            text = tripTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = colors.onBackground
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            categories.forEach { category ->
                Surface(
                    color = colors.secondaryContainer,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = category,
                        style = MaterialTheme.typography.labelMedium,
                        color = colors.onSecondaryContainer,
                        modifier = Modifier.padding(
                            horizontal = 12.dp,
                            vertical = 8.dp
                        )
                    )
                }
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.surface
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 1.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                TripInformationRow(
                    icon = Icons.Outlined.CalendarMonth,
                    text = tripDateLabel
                )

                durationLabel?.takeIf { it.isNotBlank() }?.let { duration ->
                    TripInformationRow(
                        icon = Icons.Outlined.Schedule,
                        text = duration
                    )
                }

                TripInformationRow(
                    icon = Icons.Outlined.Groups,
                    text = "8 / 12 travelers · Heritage Explorers"
                )
            }
        }
        hostName?.trim()?.takeIf { it.isNotEmpty() }?.let { name ->
            val initials = name.split(Regex("\\s+"))
                .take(2)
                .joinToString("") { it.first().uppercase() }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .background(
                            color = colors.secondaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSecondaryContainer
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Hosted by $name",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.onBackground
                    )

                    Text(
                        text = "Local community host",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.onSurfaceVariant
                    )
                }
            }
        }

        TripSectionTitle("Meet us here")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = colors.primaryContainer
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = meetupPlace?.takeIf { it.isNotBlank() }
                        ?: "Meeting point not available",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = colors.onPrimaryContainer
                )

                Text(
                    text = meetupTime?.takeIf { it.isNotBlank() }
                        ?.let { "Arrive at $it" }
                        ?: "Meeting time not available",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onPrimaryContainer
                )

                OutlinedButton(
                    onClick = onMeetupLocationClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = colors.surface,
                        contentColor = colors.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    Text("View meetup location")
                }
            }
        }

        TripSectionTitle("Trip overview")

        Text(
            text = if (tripItinerary.isEmpty()) {
                "No itinerary available yet."
            } else {
                tripItinerary.take(3).joinToString("\n")
            },
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        Text(
            text = "09:00 Souq · 10:15 Ibrahim Palace · " +
                    "11:30 Palm-weaving workshop · 12:30 Flexible break.",
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurfaceVariant
        )

        OutlinedButton(
            onClick = { showItinerary = true },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.FormatListBulleted,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text("View shared itinerary")
        }

        Surface(
            modifier = Modifier.fillMaxWidth(),
            color = colors.secondaryContainer,
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.onSecondaryContainer,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = "Bring water and comfortable shoes. " +
                            "Pay your own entry or workshop costs. " +
                            "Demo plan; confirm arrangements with the host.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSecondaryContainer,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = onJoinTripClick,
            enabled = hasJoined != null && !isJoining,
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp),
            shape = RoundedCornerShape(10.dp)
        ) {
            Icon(
                imageVector = if (hasJoined == true) {
                    Icons.Outlined.Check
                } else {
                    Icons.Outlined.Groups
                },
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = when {
                    isJoining && hasJoined == true -> "Leaving…"
                    isJoining -> "Joining…"
                    hasJoined == true -> "Leave trip"
                    hasJoined == null && joinError != null -> "Join status unavailable"
                    hasJoined == null -> "Checking join status…"
                    else -> "Join trip"
                },
                fontWeight = FontWeight.SemiBold
            )
        }

        joinError?.let { message ->
            Text(text = message, color = colors.error)
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
private fun TripInformationRow(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun TripSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}