
package ui.screens

import androidx.compose.material.icons.automirrored.filled.ArrowBack

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_mobile_app.ui.theme.ProjectmobileappTheme

// Temporary shared favorites state.
// Replace with Firebase Repository later.

object ExperienceFavorites {

    var ids by mutableStateOf(emptySet<String>())
        private set

    fun toggle(id: String) {
        ids = if (id in ids) {
            ids - id
        } else {
            ids + id
        }
    }

    fun remove(id: String) {
        ids = ids - id
    }
}

private data class SavedItineraryItem(
    val id: String,
    val title: String,
    val stopsSummary: String,
    val durationLabel: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedPlacesScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToBuildMyDay: () -> Unit = {},
    onNavigateToExperienceDetails: (String) -> Unit = {},
    onNavigateToItineraryResult: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {

    var selectedTopTab by rememberSaveable {
        mutableStateOf("Places")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All",
        "Heritage",
        "Food",
        "Entertainment",
        "Crafts",
        "Nature"
    )

    val allPlaces =
        (RiyadhDemoData.places +
                AdditionalExperienceData.places)
            .distinctBy { it.id }

    val savedPlaces = allPlaces.filter {
        it.id in ExperienceFavorites.ids
    }

    val filteredPlaces = savedPlaces.filter { place ->
        selectedCategory == "All" ||
                place.filterCategory.equals(
                    selectedCategory,
                    ignoreCase = true
                ) ||
                place.categoryBadge.contains(
                    selectedCategory,
                    ignoreCase = true
                )
    }

    // Existing itinerary demo data preserved.

    val savedItineraries = listOf(
        SavedItineraryItem(
            id = "ahsa_heritage_day",
            title = "Al-Ahsa Heritage & Crafts Morning",
            stopsSummary = "3 stops • Qaisariyah Souq, Ibrahim Palace, Palm Weaving",
            durationLabel = "4 hrs"
        ),
        SavedItineraryItem(
            id = "nature_oasis_route",
            title = "Cliffs & Historic Trails Route",
            stopsSummary = "2 stops • Diriyah Turaif, Souq Al Zal",
            durationLabel = "3 hrs"
        )
    )

    Scaffold(
        containerColor = ScreenBg,

        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Saved places",
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryGreen
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBg
                )
            )
        },

        bottomBar = {
            SavedBottomNavBar(
                onHomeClick = onNavigateToHome,
                onExploreClick = onNavigateToExplore,
                onMapClick = onNavigateToMap,
                onCommunityClick = onNavigateToCommunity,
                onProfileClick = onNavigateToProfile
            )
        }

    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),

            contentPadding = PaddingValues(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(6.dp)
                ) {

                    Text(
                        text = "YOUR COLLECTION",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen,
                        letterSpacing = 1.sp
                    )

                    Text(
                        text = "Your saved places",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = "Keep your favorite experiences in one place.",
                        fontSize = 13.sp,
                        color = MutedText
                    )
                }
            }

            item {

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier.padding(5.dp),
                        horizontalArrangement =
                            Arrangement.spacedBy(6.dp)
                    ) {

                        listOf("Places", "Itineraries")
                            .forEach { tab ->

                                val selected =
                                    selectedTopTab == tab

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(
                                            RoundedCornerShape(10.dp)
                                        )
                                        .background(
                                            if (selected)
                                                PrimaryGreen
                                            else
                                                Color.White
                                        )
                                        .clickable {
                                            selectedTopTab = tab
                                        }
                                        .padding(vertical = 12.dp),

                                    contentAlignment =
                                        Alignment.Center
                                ) {

                                    Text(
                                        text = tab,
                                        color = if (selected)
                                            Color.White
                                        else
                                            DarkText,
                                        fontWeight =
                                            FontWeight.SemiBold,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                    }
                }
            }

            if (selectedTopTab == "Places") {

                item {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(
                                rememberScrollState()
                            ),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        categories.forEach { category ->

                            FilterChip(

                                selected =
                                    selectedCategory == category,

                                onClick = {
                                    selectedCategory = category
                                },

                                label = {
                                    Text(
                                        text = category,
                                        fontSize = 12.sp
                                    )
                                },

                                colors =
                                    FilterChipDefaults.filterChipColors(
                                        containerColor = Color.White,
                                        labelColor = DarkText,
                                        selectedContainerColor =
                                            PrimaryGreen,
                                        selectedLabelColor =
                                            Color.White
                                    )
                            )
                        }
                    }
                }

                item {

                    Text(
                        text = "${filteredPlaces.size} saved places",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }

                if (filteredPlaces.isEmpty()) {

                    item {

                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = Color.White
                        ) {

                            Column(
                                modifier = Modifier.padding(28.dp),
                                horizontalAlignment =
                                    Alignment.CenterHorizontally,

                                verticalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Outlined.BookmarkBorder,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(44.dp)
                                )

                                Text(
                                    text = if (savedPlaces.isEmpty())
                                        "No saved places yet"
                                    else
                                        "No places in this category",

                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )

                                Text(
                                    text = "Discover experiences and save the places you love.",
                                    fontSize = 13.sp,
                                    color = MutedText
                                )

                                Button(
                                    onClick = onNavigateToExplore,
                                    colors =
                                        ButtonDefaults.buttonColors(
                                            containerColor =
                                                PrimaryGreen
                                        ),
                                    shape =
                                        RoundedCornerShape(12.dp)
                                ) {
                                    Text("Explore places")
                                }
                            }
                        }
                    }
                }

                items(
                    items = filteredPlaces,
                    key = { it.id }
                ) { place ->

                    SavedExperienceCard(
                        place = place,

                        onRemoveClick = {
                            ExperienceFavorites.remove(place.id)
                        },

                        onDetailsClick = {
                            onNavigateToExperienceDetails(
                                place.id
                            )
                        }
                    )
                }

            } else {

                item {

                    Text(
                        text = "Your itineraries",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                }

                items(
                    items = savedItineraries,
                    key = { it.id }
                ) { itinerary ->

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onNavigateToItineraryResult(
                                    itinerary.id
                                )
                            },

                        shape = RoundedCornerShape(16.dp),
                        color = Color.White,
                        shadowElevation = 1.dp
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Icon(
                                    imageVector =
                                        Icons.Outlined.Map,
                                    contentDescription = null,
                                    tint = PrimaryGreen,
                                    modifier = Modifier.size(24.dp)
                                )

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Text(
                                    text = itinerary.title,
                                    modifier = Modifier.weight(1f),
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkText
                                )
                                Icon(
                                    Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = PrimaryGreen
                                )
                            }

                            Text(
                                text = itinerary.stopsSummary,
                                fontSize = 13.sp,
                                color = MutedText
                            )

                            Text(
                                text = itinerary.durationLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            item {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = SelectedChipBg,
                    shape = RoundedCornerShape(18.dp)
                ) {

                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            text = "Turn inspiration into a day",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen
                        )

                        Text(
                            text = "Combine your saved spots into a personalized itinerary.",
                            fontSize = 13.sp,
                            color = DarkText
                        )

                        Button(
                            onClick = onNavigateToBuildMyDay,

                            modifier = Modifier.fillMaxWidth(),

                            colors =
                                ButtonDefaults.buttonColors(
                                    containerColor =
                                        PrimaryGreen
                                ),

                            shape = RoundedCornerShape(12.dp)
                        ) {

                            Text("Build My Day")
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                Icons.Default.ChevronRight,
                                contentDescription = null
                            )
                        }
                    }
                }
            }

            item {
                Spacer(
                    modifier = Modifier.height(16.dp)
                )
            }
        }
    }
}

@Composable
private fun SavedExperienceCard(
    place: PlaceExperience,
    onRemoveClick: () -> Unit,
    onDetailsClick: () -> Unit
) {

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {

        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(
                        id = place.imageRes
                    ),

                    contentDescription = place.title,
                    contentScale = ContentScale.Crop,

                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            onDetailsClick()
                        }
                )

                Spacer(
                    modifier = Modifier.width(12.dp)
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement =
                        Arrangement.spacedBy(5.dp)
                ) {

                    Text(
                        text = place.categoryBadge,
                        fontSize = 11.sp,
                        color = PrimaryGreen
                    )

                    Text(
                        text = place.title,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(15.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(4.dp)
                        )

                        Text(
                            text = place.locationText,
                            fontSize = 12.sp,
                            color = MutedText
                        )
                    }

                    Text(
                        text = "★ ${place.rating}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryGreen
                    )
                }

                IconButton(
                    onClick = onRemoveClick
                ) {

                    Icon(
                        imageVector =
                            Icons.Filled.Bookmark,

                        contentDescription =
                            "Remove from favorites",

                        tint = PrimaryGreen
                    )
                }
            }

            OutlinedButton(
                onClick = onDetailsClick,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {

                Text(
                    text = "View details",
                    color = PrimaryGreen,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = null,
                    tint = PrimaryGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

@Composable
private fun SavedBottomNavBar(
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    val items = listOf(
        Triple("Home", Icons.Filled.Home, onHomeClick),
        Triple("Explore", Icons.Filled.Explore, onExploreClick),
        Triple("Map", Icons.Filled.Map, onMapClick),
        Triple("Community", Icons.Filled.Groups, onCommunityClick),
        Triple("Profile", Icons.Filled.Person, onProfileClick)
    )

    NavigationBar(
        containerColor = Color.White
    ) {

        items.forEach { (label, icon, action) ->

            NavigationBarItem(
                selected = false,
                onClick = action,

                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label
                    )
                },

                label = {
                    Text(
                        text = label,
                        fontSize = 11.sp
                    )
                },

                colors =
                    NavigationBarItemDefaults.colors(
                        unselectedIconColor = MutedText,
                        unselectedTextColor = MutedText,
                        selectedIconColor = PrimaryGreen,
                        selectedTextColor = PrimaryGreen,
                        indicatorColor = SelectedChipBg
                    )
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SavedPlacesScreenPreview() {

    ProjectmobileappTheme {
        SavedPlacesScreen()
    }
}
