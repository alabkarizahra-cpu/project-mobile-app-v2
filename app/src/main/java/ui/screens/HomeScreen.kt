package ui.screens

import android.content.Context
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.project_mobile_app.R
import com.example.project_mobile_app.ui.theme.LocalLensBeige
import com.example.project_mobile_app.ui.theme.LocalLensGray
import com.example.project_mobile_app.ui.theme.LocalLensGreen
import com.example.project_mobile_app.ui.theme.LocalLensLightGreen
import com.example.project_mobile_app.ui.theme.LocalLensWhite
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

private data class HomePlaceItem(
    val id: String,
    val title: String,
    val filterCategory: String,
    val categoryBadge: String,
    val locationLabel: String,
    val rating: String,
    val durationLabel: String = "",
    val imageUrl: String = "",
    @DrawableRes val imageRes: Int = R.drawable.home_qaisariyah_souq
)

@DrawableRes
private fun resolveDrawableByDocId(context: Context, docId: String): Int {
    val cleanId = docId.trim().lowercase()
    val aliasName = when (cleanId) {
        "qaisariyah" -> "qaisariyah_souq"
        "sulaimaniyah_cafe" -> "riyadh_cafe"
        else -> cleanId
    }
    val resId = context.resources.getIdentifier(aliasName, "drawable", context.packageName)
    return if (resId != 0) resId else R.drawable.home_qaisariyah_souq
}

private fun formatDocumentTitle(docId: String, rawTitle: String?): String {
    if (!rawTitle.isNullOrBlank()) return rawTitle.trim()
    return docId.replace("_", " ").split(" ").joinToString(" ") { word ->
        word.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    }
}

@Composable
fun HomeScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToSaved: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToBuildMyDay: () -> Unit = {},
    onNavigateToCommunityTrips: () -> Unit = {},
    onNavigateToExperienceDetails: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val categories = listOf("All", "Heritage", "Crafts", "Nature", "Food")
    var selectedCategory by remember { mutableStateOf("All") }
    var bookmarkedIds by remember { mutableStateOf(setOf<String>()) }

    val auth = remember { FirebaseAuth.getInstance() }
    val firestore = remember { FirebaseFirestore.getInstance() }
    var userName by remember { mutableStateOf("there") }

    var placesList by remember { mutableStateOf<List<HomePlaceItem>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(auth.currentUser?.uid) {
        val currentUser = auth.currentUser
        if (currentUser != null) {
            try {
                val doc = firestore.collection("users")
                    .document(currentUser.uid)
                    .get()
                    .await()

                val fullName = doc.getString("fullName")?.trim()
                userName = when {
                    !fullName.isNullOrEmpty() -> fullName
                    !currentUser.displayName.isNullOrBlank() -> currentUser.displayName!!.trim()
                    else -> "there"
                }
            } catch (_: Exception) {
                if (!currentUser.displayName.isNullOrBlank()) {
                    userName = currentUser.displayName!!.trim()
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val snapshot = firestore.collection("experiences").get().await()
            val fetched = snapshot.documents.mapNotNull { doc ->
                val title = formatDocumentTitle(
                    docId = doc.id,
                    rawTitle = doc.getString("title") ?: doc.getString("name")
                )
                val filterCategory = doc.getString("filterCategory")?.trim().orEmpty()
                val categoryBadge = doc.getString("categoryBadge")?.trim().orEmpty()
                val displayBadge = categoryBadge.ifEmpty { filterCategory.ifEmpty { "Heritage" } }

                val locationText = doc.getString("locationText")?.trim().orEmpty()
                val city = doc.getString("city")?.trim().orEmpty()
                val locationLabel = when {
                    locationText.isNotEmpty() -> locationText
                    city.isNotEmpty() -> "$city • $displayBadge"
                    else -> displayBadge
                }

                val ratingText = when (val ratingAny = doc.get("rating")) {
                    is Number -> String.format("%.1f", ratingAny.toDouble())
                    is String -> ratingAny.trim().ifEmpty { "4.8" }
                    else -> "4.8"
                }

                val durationText = doc.getString("durationText")?.trim()
                    ?: doc.getString("duration")?.trim()
                    ?: "1 hour"

                val imageUrl = doc.getString("imageUrl")?.trim()
                    ?: doc.getString("image")?.trim()
                    ?: ""

                HomePlaceItem(
                    id = doc.id,
                    title = title,
                    filterCategory = filterCategory,
                    categoryBadge = displayBadge,
                    locationLabel = locationLabel,
                    rating = ratingText,
                    durationLabel = durationText,
                    imageUrl = imageUrl,
                    imageRes = resolveDrawableByDocId(context, doc.id)
                )
            }

            placesList = fetched
            if (fetched.isNotEmpty()) {
                bookmarkedIds = setOf(fetched.first().id)
            }
        } catch (_: Exception) {
            placesList = emptyList()
        } finally {
            isLoading = false
        }
    }

    val filteredPlaces = remember(placesList, selectedCategory) {
        if (selectedCategory == "All") {
            placesList
        } else {
            val target = selectedCategory.lowercase()
            placesList.filter { place ->
                place.filterCategory.lowercase() == target ||
                        place.categoryBadge.lowercase().contains(target) ||
                        place.id.lowercase().contains(target)
            }
        }
    }

    val filteredFeatured = filteredPlaces.firstOrNull()
    val filteredNearby = if (filteredPlaces.size > 1) filteredPlaces.drop(1) else emptyList()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            HomeBottomNavBar(
                selectedTab = "home",
                onHomeClick = onNavigateToHome,
                onExploreClick = onNavigateToExplore,
                onMapClick = onNavigateToMap,
                onCommunityClick = onNavigateToCommunityTrips,
                onProfileClick = onNavigateToProfile
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Good morning, $userName",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "A new story, nearby.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = LocalLensGray
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = category },
                            label = { Text(text = category, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surface,
                                labelColor = MaterialTheme.colorScheme.onSurface,
                                selectedContainerColor = LocalLensGreen,
                                selectedLabelColor = LocalLensWhite
                            )
                        )
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = LocalLensLightGreen)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "A day made for you",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "Plan a curated route tailored to your pace, interests, and nearby spots.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Button(
                            onClick = onNavigateToBuildMyDay,
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary
                            )
                        ) {
                            Text(text = "Build My Day", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }

            if (isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = LocalLensGreen)
                    }
                }
            } else if (filteredFeatured == null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "No places in $selectedCategory yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Try another category or tap All to view everything.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = LocalLensGray
                            )
                        }
                    }
                }
            } else {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Picked for your curiosity",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "See all",
                                style = MaterialTheme.typography.labelLarge,
                                color = LocalLensGreen,
                                modifier = Modifier.clickable { onNavigateToExplore() }
                            )
                        }

                        val isSaved = filteredFeatured.id in bookmarkedIds
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToExperienceDetails(filteredFeatured.id) },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                        .background(LocalLensBeige)
                                ) {
                                    PlaceImage(place = filteredFeatured, modifier = Modifier.fillMaxSize())

                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = LocalLensLightGreen,
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .padding(12.dp)
                                    ) {
                                        Text(
                                            text = filteredFeatured.categoryBadge,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LocalLensGreen,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }

                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = LocalLensWhite.copy(alpha = 0.9f),
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(12.dp)
                                            .size(36.dp)
                                    ) {
                                        IconButton(
                                            onClick = {
                                                bookmarkedIds = if (isSaved) {
                                                    bookmarkedIds - filteredFeatured.id
                                                } else {
                                                    bookmarkedIds + filteredFeatured.id
                                                }
                                            }
                                        ) {
                                            Icon(
                                                imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                                contentDescription = "Save place",
                                                tint = LocalLensGreen,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = filteredFeatured.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = filteredFeatured.locationLabel,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LocalLensGray
                                    )
                                    Text(
                                        text = "★ ${filteredFeatured.rating} • ${filteredFeatured.durationLabel}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = LocalLensGreen
                                    )
                                }
                            }
                        }
                    }
                }

                if (filteredNearby.isNotEmpty()) {
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "A little closer",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "View map",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LocalLensGreen,
                                    modifier = Modifier.clickable { onNavigateToMap() }
                                )
                            }

                            filteredNearby.forEach { place ->
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onNavigateToExperienceDetails(place.id) },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        PlaceImage(
                                            place = place,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = place.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = place.locationLabel,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = LocalLensGray
                                            )
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Text(
                                                    text = "${place.rating} ★",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = LocalLensGreen
                                                )
                                                if (place.durationLabel.isNotEmpty()) {
                                                    Text(
                                                        text = "  •  ${place.durationLabel}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = LocalLensGray
                                                    )
                                                }
                                            }
                                        }

                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = "Open details",
                                            tint = LocalLensGreen,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlaceImage(
    place: HomePlaceItem,
    modifier: Modifier = Modifier
) {
    if (place.imageUrl.isNotBlank()) {
        AsyncImage(
            model = place.imageUrl,
            contentDescription = place.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = place.imageRes),
            contentDescription = place.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
private fun HomeBottomNavBar(
    selectedTab: String,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = LocalLensGreen,
        selectedTextColor = LocalLensGreen,
        indicatorColor = LocalLensLightGreen,
        unselectedIconColor = LocalLensGray,
        unselectedTextColor = LocalLensGray
    )

    NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
        NavigationBarItem(
            selected = selectedTab == "home",
            onClick = onHomeClick,
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home", style = MaterialTheme.typography.labelSmall) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "explore",
            onClick = onExploreClick,
            icon = { Icon(Icons.Filled.Explore, contentDescription = "Explore") },
            label = { Text("Explore", style = MaterialTheme.typography.labelSmall) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "map",
            onClick = onMapClick,
            icon = { Icon(Icons.Filled.Map, contentDescription = "Map") },
            label = { Text("Map", style = MaterialTheme.typography.labelSmall) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "community",
            onClick = onCommunityClick,
            icon = { Icon(Icons.Filled.Groups, contentDescription = "Community") },
            label = { Text("Community", style = MaterialTheme.typography.labelSmall) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile", style = MaterialTheme.typography.labelSmall) },
            colors = itemColors
        )
    }
}