
package ui.screens

import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val ScreenBg = Color(0xFFF7F5EE)
val PrimaryGreen = Color(0xFF1E6648)
val LightPillBg = Color(0xFFEFE6D8)
val SelectedChipBg = Color(0xFFE1ECE6)
val DarkText = Color(0xFF1F292E)
val MutedText = Color(0xFF6B7278)

@Composable
fun MapScreen(
    onViewPlaceClick: (String) -> Unit,
    onBackClick: () -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All",
        "Heritage",
        "Food",
        "Entertainment",
        "Crafts"
    )

    val filteredPlaces = remember(
        selectedCategory,
        searchQuery
    ) {
        RiyadhDemoData.places.filter { place ->

            val matchesCategory =
                selectedCategory == "All" ||
                        place.filterCategory.equals(
                            selectedCategory,
                            ignoreCase = true
                        ) ||
                        place.categoryBadge.contains(
                            selectedCategory,
                            ignoreCase = true
                        )

            val query = searchQuery.trim()

            val matchesSearch =
                query.isBlank() ||
                        place.title.contains(
                            query,
                            ignoreCase = true
                        ) ||
                        place.locationText.contains(
                            query,
                            ignoreCase = true
                        ) ||
                        place.categoryBadge.contains(
                            query,
                            ignoreCase = true
                        )

            matchesCategory && matchesSearch
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        bottomBar = {
            LocalLensBottomBar(
                selectedTab = "Map",
                onNavigateToHome = onNavigateToHome,
                onNavigateToExplore = onNavigateToExplore,
                onNavigateToCommunity = onNavigateToCommunity,
                onNavigateToProfile = onNavigateToProfile
            )
        }
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 16.dp
            ),
            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    IconButton(
                        onClick = onBackClick
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryGreen
                        )
                    }

                    Column(
                        modifier = Modifier.weight(1f)
                    ) {

                        Text(
                            text = "RIYADH",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryGreen,
                            letterSpacing = 1.sp
                        )

                        Text(
                            text = "Explore Riyadh",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkText
                        )
                    }

                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Riyadh locations",
                        tint = PrimaryGreen,
                        modifier = Modifier.size(30.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Discover places and their locations across Riyadh.",
                    fontSize = 13.sp,
                    color = MutedText
                )
            }

            item {

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = {
                        searchQuery = it
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),

                    placeholder = {
                        Text(
                            text = "Search places or districts...",
                            fontSize = 13.sp,
                            color = MutedText
                        )
                    },

                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = PrimaryGreen
                        )
                    },

                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = {
                                    searchQuery = ""
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Clear search",
                                    tint = MutedText
                                )
                            }
                        }
                    },

                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = LightPillBg
                    )
                )
            }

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

                        val isSelected =
                            selectedCategory == category

                        FilterChip(
                            selected = isSelected,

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
                                    selectedContainerColor =
                                        PrimaryGreen,
                                    selectedLabelColor =
                                        Color.White,
                                    containerColor =
                                        LightPillBg,
                                    labelColor =
                                        DarkText
                                )
                        )
                    }
                }
            }

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement =
                        Arrangement.SpaceBetween,
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text = "${filteredPlaces.size} places in Riyadh",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    if (
                        searchQuery.isNotBlank() ||
                        selectedCategory != "All"
                    ) {
                        TextButton(
                            onClick = {
                                searchQuery = ""
                                selectedCategory = "All"
                            }
                        ) {
                            Text(
                                text = "Reset",
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            if (filteredPlaces.isEmpty()) {

                item {

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = Color.White,
                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment =
                                Alignment.CenterHorizontally
                        ) {

                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MutedText,
                                modifier = Modifier.size(38.dp)
                            )

                            Spacer(
                                modifier = Modifier.height(12.dp)
                            )

                            Text(
                                text = "No places found",
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )

                            Spacer(
                                modifier = Modifier.height(6.dp)
                            )

                            Text(
                                text = "Try another place or category.",
                                fontSize = 13.sp,
                                color = MutedText
                            )
                        }
                    }
                }
            }

            items(
                items = filteredPlaces,
                key = { it.id }
            ) { place ->

                RiyadhLocationCard(
                    place = place,
                    onViewDetails = {
                        onViewPlaceClick(place.id)
                    }
                )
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
private fun RiyadhLocationCard(
    place: PlaceExperience,
    onViewDetails: () -> Unit
) {

    val context = LocalContext.current

    Surface(
        modifier = Modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(18.dp),
        shadowElevation = 2.dp
    ) {

        Column(
            modifier = Modifier.padding(14.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onViewDetails()
                    },
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Image(
                    painter = painterResource(
                        id = place.imageRes
                    ),
                    contentDescription = place.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(12.dp))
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
                        fontWeight = FontWeight.Medium,
                        color = PrimaryGreen
                    )

                    Text(
                        text = place.title,
                        fontSize = 16.sp,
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
                        text = "★ ${place.rating} · ${place.durationText}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryGreen
                    )
                }
            }

            Spacer(
                modifier = Modifier.height(14.dp)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                OutlinedButton(
                    onClick = onViewDetails,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),
                    border = BorderStroke(
                        1.dp,
                        PrimaryGreen
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding =
                        PaddingValues(horizontal = 8.dp)
                ) {

                    Text(
                        text = "View details",
                        fontSize = 12.sp,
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

                Button(
                    onClick = {

                        val query = Uri.encode(
                            "${place.title}, ${place.locationText}, Saudi Arabia"
                        )

                        val mapUri = Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query=$query"
                        )

                        val mapIntent = Intent(
                            Intent.ACTION_VIEW,
                            mapUri
                        )

                        try {
                            context.startActivity(mapIntent)
                        } catch (
                            exception: ActivityNotFoundException
                        ) {
                            Toast.makeText(
                                context,
                                "Unable to open Google Maps",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },

                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 44.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen
                    ),

                    shape = RoundedCornerShape(12.dp),

                    contentPadding =
                        PaddingValues(horizontal = 8.dp)
                ) {

                    Icon(
                        imageVector =
                            Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )

                    Spacer(
                        modifier = Modifier.width(4.dp)
                    )

                    Text(
                        text = "Open map",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@Composable
fun PlaceListItemCard(
    place: PlaceExperience,
    onClick: () -> Unit
) {
    RiyadhLocationCard(
        place = place,
        onViewDetails = onClick
    )
}

@Composable
fun LocalLensBottomBar(
    selectedTab: String,
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {

    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 4.dp
    ) {

        val items = listOf(
            Pair("Home", Icons.Outlined.Home),
            Pair("Explore", Icons.Outlined.Explore),
            Pair("Map", Icons.Outlined.Map),
            Pair("Community", Icons.Outlined.Groups),
            Pair("Profile", Icons.Outlined.PersonOutline)
        )

        items.forEach { (label, icon) ->

            val isSelected =
                selectedTab == label

            NavigationBarItem(
                selected = isSelected,

                onClick = {
                    when (label) {
                        "Home" -> onNavigateToHome()
                        "Explore" -> onNavigateToExplore()
                        "Community" -> onNavigateToCommunity()
                        "Profile" -> onNavigateToProfile()
                    }
                },

                icon = {

                    Box(
                        modifier = Modifier
                            .clip(
                                RoundedCornerShape(16.dp)
                            )
                            .background(
                                if (isSelected)
                                    SelectedChipBg
                                else
                                    Color.Transparent
                            )
                            .padding(
                                horizontal = 14.dp,
                                vertical = 4.dp
                            )
                    ) {

                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (isSelected)
                                PrimaryGreen
                            else
                                MutedText
                        )
                    }
                },

                label = {

                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected)
                            FontWeight.Bold
                        else
                            FontWeight.Normal,
                        color = if (isSelected)
                            PrimaryGreen
                        else
                            MutedText
                    )
                },

                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color.Transparent
                )
            )
        }
    }
}
