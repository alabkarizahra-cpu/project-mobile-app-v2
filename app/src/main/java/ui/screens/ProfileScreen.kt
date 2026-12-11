package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import data.ProfileRepository
import data.SavedPlacesRepository
import data.TripRepository

@Composable
fun ProfileRoute(
    onSavedPlacesClick: () -> Unit = {},
    onMyTripsClick: () -> Unit = {},
    onJournalClick: () -> Unit = {},
    onReviewsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onEditInterestsClick: () -> Unit = {},
    onManageExperiencesClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    profileViewModel: ProfileViewModel = viewModel()
) {
    ProfileScreen(
        onSavedPlacesClick = onSavedPlacesClick,
        onMyTripsClick = onMyTripsClick,
        onJournalClick = onJournalClick,
        onReviewsClick = onReviewsClick,
        onAccountClick = onAccountClick,
        onSettingsClick = onSettingsClick,
        onEditInterestsClick = onEditInterestsClick,
        onManageExperiencesClick = onManageExperiencesClick,
        onNavigateToHome = onNavigateToHome,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToMap = onNavigateToMap,
        onNavigateToCommunity = onNavigateToCommunity,
        profileName = profileViewModel.profileName
    )
}

@Composable
fun ProfileScreen(
    onSavedPlacesClick: () -> Unit = {},
    onMyTripsClick: () -> Unit = {},
    onJournalClick: () -> Unit = {},
    onReviewsClick: () -> Unit = {},
    onAccountClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
    onEditInterestsClick: () -> Unit = {},
    onManageExperiencesClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    profileName: String = "Guest"
) {
    val savedPlacesRepository = remember { SavedPlacesRepository() }
    val savedPlacesCount = remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(savedPlacesRepository) {
        savedPlacesRepository.getSavedPlaceIds()
            .addOnSuccessListener { ids ->
                savedPlacesCount.value = ids.size
            }
            .addOnFailureListener { error ->
                android.util.Log.e("ProfileSavedPlaces", "Could not load saved places", error)
            }
    }

    val tripRepository = remember { TripRepository() }
    val myTripsSubtitle = remember { mutableStateOf("Loading trips…") }

    LaunchedEffect(tripRepository) {
        android.util.Log.d("ProfileTrips", "Loading joined trips")

        tripRepository.getLatestJoinedTripTitle()
            .addOnSuccessListener { title ->
                android.util.Log.d("ProfileTrips", "Joined trip title = $title")
                myTripsSubtitle.value = title ?: "No joined trips to show"
            }
            .addOnFailureListener { error ->
                android.util.Log.e("ProfileTrips", "Could not load joined trips", error)
                myTripsSubtitle.value = "Couldn't load joined trips"
            }
    }

    val colors = MaterialTheme.colorScheme
    val profileInitials = profileName.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "G" }

    val interestsRepository = remember { ProfileRepository() }
    var savedPlansCount by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(interestsRepository) {
        interestsRepository.getSavedPlansCount()
            .addOnSuccessListener { count ->
                savedPlansCount = count
            }
            .addOnFailureListener { error ->
                android.util.Log.e("ProfileSavedPlans", "Could not load saved plans", error)
            }
    }
    var joinedCommunitiesCount by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(interestsRepository) {
        interestsRepository.getJoinedCommunitiesCount()
            .addOnSuccessListener { count ->
                joinedCommunitiesCount = count
            }
            .addOnFailureListener { error ->
                android.util.Log.e(
                    "ProfileCommunities",
                    "Could not load joined communities",
                    error
                )
            }
    }
    var showEditInterests by remember { mutableStateOf(false) }
    var selectedInterests by remember { mutableStateOf<List<String>>(emptyList()) }
    var draftInterests by remember { mutableStateOf<List<String>>(emptyList()) }
    var interestsLoaded by remember { mutableStateOf(false) }
    var isSavingInterests by remember { mutableStateOf(false) }
    var interestsLoadError by remember { mutableStateOf<String?>(null) }
    var interestsSaveError by remember { mutableStateOf<String?>(null) }

    val availableInterests = listOf(
        "Heritage",
        "Food",
        "Crafts",
        "Nature"
    )

    LaunchedEffect(interestsRepository) {
        interestsRepository.getInterests()
            .addOnSuccessListener { interests ->
                selectedInterests = interests
                interestsLoaded = true
            }
            .addOnFailureListener {
                interestsLoadError = "Couldn't load interests"
            }
    }

    if (showEditInterests) {
        AlertDialog(
            onDismissRequest = {
                if (!isSavingInterests) showEditInterests = false
            },
            title = {
                Text("Edit your interests")
            },
            text = {
                Column {
                    Text(
                        text = "Choose what you enjoy exploring.",
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    availableInterests.forEach { interest ->
                        val isSelected = interest in draftInterests

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = !isSavingInterests) {
                                    draftInterests = if (isSelected) {
                                        draftInterests - interest
                                    } else {
                                        draftInterests + interest
                                    }
                                }
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isSelected,
                                onCheckedChange = null
                            )

                            Spacer(modifier = Modifier.width(12.dp))

                            Text(
                                text = interest,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                    }

                    interestsSaveError?.let { message ->
                        Text(text = message, color = colors.error)
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !isSavingInterests,
                    onClick = {
                        val interestsToSave = draftInterests.toList()
                        isSavingInterests = true
                        interestsSaveError = null

                        interestsRepository.saveInterests(interestsToSave)
                            .addOnSuccessListener {
                                selectedInterests = interestsToSave
                                isSavingInterests = false
                                showEditInterests = false
                            }
                            .addOnFailureListener {
                                isSavingInterests = false
                                interestsSaveError = "Couldn't save interests. Try again."
                            }
                    }
                ) {
                    Text(if (isSavingInterests) "Saving…" else "Save")
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isSavingInterests,
                    onClick = { showEditInterests = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Your LocalLens",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground,
                    modifier = Modifier.weight(1f)
                )

                IconButton(onClick = onSettingsClick) {
                    Icon(
                        imageVector = Icons.Outlined.Settings,
                        contentDescription = "Settings",
                        tint = colors.primary
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .background(
                            color = colors.secondaryContainer,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = profileInitials,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = colors.onSecondaryContainer
                    )
                }

                Text(
                    text = profileName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )

                Text(
                    text = "Local explorer · Al Ahsa",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant
                )
            }

            ProfileCard {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    ProfileStatistic(
                        value = savedPlansCount?.toString() ?: "—",
                        label = "Saved plans"
                    )
                    ProfileStatistic(
                        value = savedPlacesCount.value?.toString() ?: "—",
                        label = "Saved places"
                    )
                    ProfileStatistic(
                        value = joinedCommunitiesCount?.toString() ?: "—",
                        label = "Communities"
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ProfileSectionTitle("Your interests", Modifier.weight(1f))

                    TextButton(
                        enabled = interestsLoaded,
                        onClick = {
                            draftInterests = selectedInterests.toList()
                            interestsSaveError = null
                            showEditInterests = true
                        }
                    ) {
                        Text("Edit")
                    }
                }

                when {
                    interestsLoadError != null -> Text(interestsLoadError.orEmpty())
                    !interestsLoaded -> Text("Loading interests…")
                    selectedInterests.isEmpty() -> Text("No interests selected")
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    selectedInterests.forEach { interest ->
                        Surface(
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = interest,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(
                                    horizontal = 14.dp,
                                    vertical = 9.dp
                                )
                            )
                        }
                    }
                }
            }

            ProfileCard {
                ProfileMenuItem(
                    icon = Icons.Outlined.BookmarkBorder,
                    title = "Saved places",
                    subtitle = when (val count = savedPlacesCount.value) {
                        null -> "View saved places"
                        1 -> "1 place"
                        else -> "$count places"
                    },
                    onClick = onSavedPlacesClick
                )

                ProfileMenuItem(
                    icon = Icons.Outlined.Groups,
                    title = "My trips",
                    subtitle = myTripsSubtitle.value,
                    onClick = onMyTripsClick
                )

                ProfileMenuItem(
                    icon = Icons.Outlined.MenuBook,
                    title = "Travel journal",
                    subtitle = "Personal notes and memories",
                    onClick = onJournalClick
                )
                ProfileMenuItem(
                    icon = Icons.Outlined.CameraAlt,
                    title = "My reviews & photos",
                    onClick = onReviewsClick
                )
            }

            ProfileSectionTitle("Account & preferences")

            ProfileCard {
                ProfileMenuItem(
                    icon = Icons.Outlined.Person,
                    title = "Account details",
                    onClick = onAccountClick
                )

                ProfileMenuItem(
                    icon = Icons.Outlined.Settings,
                    title = "Language & notifications",
                    subtitle = "English · Notifications on",
                    onClick = onSettingsClick
                )
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = colors.primaryContainer
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.secondaryContainer
                    ) {
                        Text(
                            text = "Authorized local contributor",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.onSecondaryContainer,
                            modifier = Modifier.padding(
                                horizontal = 12.dp,
                                vertical = 7.dp
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    ProfileMenuItem(
                        icon = Icons.Outlined.VerifiedUser,
                        title = "Manage experiences",
                        subtitle = "Available only with contributor access",
                        onClick = onManageExperiencesClick
                    )
                }
            }

            Text(
                text = "LocalLens · Discover Saudi Arabia",
                style = MaterialTheme.typography.labelSmall,
                color = colors.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))
        }

        ProfileBottomNavBar(
            onHomeClick = onNavigateToHome,
            onExploreClick = onNavigateToExplore,
            onMapClick = onNavigateToMap,
            onCommunityClick = onNavigateToCommunity
        )
    }
}

@Composable
private fun ProfileCard(
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            content = content
        )
    }
}

@Composable
private fun ProfileStatistic(
    value: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ProfileSectionTitle(
    text: String,
    modifier: Modifier = Modifier
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onBackground
    )
}

@Composable
private fun ProfileMenuItem(
    icon: ImageVector,
    title: String,
    subtitle: String = "",
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(22.dp)
        )

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = Icons.Outlined.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun ProfileBottomNavBar(
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onCommunityClick: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    val items = listOf(
        Triple("Home", Icons.Filled.Home, onHomeClick),
        Triple("Explore", Icons.Filled.Explore, onExploreClick),
        Triple("Map", Icons.Filled.Map, onMapClick),
        Triple("Community", Icons.Filled.Groups, onCommunityClick),
        Triple("Profile", Icons.Filled.Person, {})
    )

    NavigationBar(
        containerColor = colors.surface,
        tonalElevation = 0.dp,
        windowInsets = WindowInsets(0, 0, 0, 0)
    ) {
        items.forEach { (title, icon, onClick) ->
            NavigationBarItem(
                selected = title == "Profile",
                onClick = onClick,
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        modifier = Modifier.size(22.dp)
                    )
                },
                label = {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = colors.primary,
                    selectedTextColor = colors.primary,
                    indicatorColor = colors.primaryContainer,
                    unselectedIconColor = colors.onSurfaceVariant,
                    unselectedTextColor = colors.onSurfaceVariant
                )
            )
        }
    }
}