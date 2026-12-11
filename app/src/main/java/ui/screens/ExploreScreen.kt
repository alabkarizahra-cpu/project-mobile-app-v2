package ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.project_mobile_app.ui.theme.ProjectmobileappTheme

@Composable
fun ExploreRoute(
    viewModel: ExploreViewModel = viewModel(),
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToExperienceDetails: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.refreshSavedIds()
    }

    ExploreScreenContent(
        uiState = uiState,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onCategorySelected = viewModel::onCategorySelected,
        onToggleTopRated = viewModel::onToggleTopRated,
        onResetFilters = viewModel::onResetFilters,
        onToggleBookmark = viewModel::onToggleBookmark,
        onNavigateToHome = onNavigateToHome,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToMap = onNavigateToMap,
        onNavigateToCommunity = onNavigateToCommunity,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToExperienceDetails = onNavigateToExperienceDetails,
        onBackClick = onBackClick
    )
}

@Composable
fun ExploreScreen(
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToExperienceDetails: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    ExploreRoute(
        onNavigateToHome = onNavigateToHome,
        onNavigateToExplore = onNavigateToExplore,
        onNavigateToMap = onNavigateToMap,
        onNavigateToCommunity = onNavigateToCommunity,
        onNavigateToProfile = onNavigateToProfile,
        onNavigateToExperienceDetails = onNavigateToExperienceDetails,
        onBackClick = onBackClick
    )
}

private fun PlaceExperience.matchesCategory(selectedCategory: String): Boolean {
    if (selectedCategory.equals("All", ignoreCase = true)) return true
    val target = selectedCategory.trim().lowercase()
    return filterCategory.trim().lowercase() == target ||
            categoryBadge.lowercase().contains(target) ||
            id.lowercase().contains(target)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExploreScreenContent(
    uiState: ExploreUiState,
    onSearchQueryChange: (String) -> Unit = {},
    onCategorySelected: (String) -> Unit = {},
    onToggleTopRated: () -> Unit = {},
    onResetFilters: () -> Unit = {},
    onToggleBookmark: (PlaceExperience) -> Unit = {},
    onNavigateToHome: () -> Unit = {},
    onNavigateToExplore: () -> Unit = {},
    onNavigateToMap: () -> Unit = {},
    onNavigateToCommunity: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {},
    onNavigateToExperienceDetails: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val categories = listOf(
        "All",
        "Heritage",
        "Food",
        "Entertainment",
        "Crafts",
        "Nature"
    )

    val allExperiences = remember(uiState.places) {
        if (uiState.places.isNotEmpty()) {
            uiState.places.distinctBy { it.id }
        } else {
            (RiyadhDemoData.places + AdditionalExperienceData.places).distinctBy { it.id }
        }
    }

    val filteredExperiences = remember(
        uiState.searchQuery,
        uiState.selectedCategory,
        uiState.topRated,
        allExperiences
    ) {
        val query = uiState.searchQuery.trim()

        val results = allExperiences.filter { place ->
            val matchesCategory = place.matchesCategory(uiState.selectedCategory)

            val matchesSearch =
                query.isBlank() ||
                        place.title.contains(query, ignoreCase = true) ||
                        place.locationText.contains(query, ignoreCase = true) ||
                        place.categoryBadge.contains(query, ignoreCase = true) ||
                        place.filterCategory.contains(query, ignoreCase = true)

            val matchesRating =
                !uiState.topRated || place.rating >= 4.8

            matchesCategory && matchesSearch && matchesRating
        }

        if (uiState.topRated) {
            results.sortedByDescending { it.rating }
        } else {
            results
        }
    }

    Scaffold(
        containerColor = ScreenBg,
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Explore",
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
            ExploreBottomNavBar(
                selectedTab = "explore",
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
            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 16.dp
            ),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "DISCOVER SAUDI ARABIA",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = PrimaryGreen
                    )
                    Text(
                        text = "Explore experiences",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "Discover culture, heritage, food and unforgettable local experiences.",
                        fontSize = 13.sp,
                        color = MutedText,
                        lineHeight = 20.sp
                    )
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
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
                            contentDescription = "Search experiences",
                            tint = PrimaryGreen
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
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
                        focusedTextColor = DarkText,
                        unfocusedTextColor = DarkText,
                        focusedBorderColor = PrimaryGreen,
                        unfocusedBorderColor = LightPillBg
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { category ->
                        FilterChip(
                            selected = uiState.selectedCategory == category,
                            onClick = { onCategorySelected(category) },
                            label = {
                                Text(
                                    text = category,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = DarkText,
                                selectedContainerColor = PrimaryGreen,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    FilterChip(
                        selected = uiState.topRated,
                        onClick = onToggleTopRated,
                        label = { Text("Top rated") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = SelectedChipBg,
                            labelColor = PrimaryGreen,
                            selectedContainerColor = PrimaryGreen,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        )
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    if (
                        uiState.searchQuery.isNotBlank() ||
                        uiState.selectedCategory != "All" ||
                        uiState.topRated
                    ) {
                        TextButton(onClick = onResetFilters) {
                            Text(
                                text = "Reset filters",
                                color = PrimaryGreen
                            )
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = if (uiState.topRated) "Top rated experiences" else "Discover experiences",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Text(
                        text = "${filteredExperiences.size} places found",
                        fontSize = 12.sp,
                        color = MutedText
                    )
                }
            }

            if (uiState.isLoading && uiState.places.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = PrimaryGreen)
                    }
                }
            } else if (filteredExperiences.isEmpty()) {
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = Color.White
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = null,
                                tint = MutedText,
                                modifier = Modifier.size(40.dp)
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "No experiences found",
                                fontWeight = FontWeight.Bold,
                                color = DarkText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Try another keyword or category.",
                                fontSize = 13.sp,
                                color = MutedText
                            )
                            TextButton(onClick = onResetFilters) {
                                Text(
                                    text = "Clear filters",
                                    color = PrimaryGreen
                                )
                            }
                        }
                    }
                }
            }

            items(
                items = filteredExperiences,
                key = { it.id }
            ) { place ->
                ExplorePlaceCard(
                    place = place,
                    isSaved = place.id in uiState.bookmarkedIds,
                    onSaveClick = { onToggleBookmark(place) },
                    onDetailsClick = { onNavigateToExperienceDetails(place.id) }
                )
            }

            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ExplorePlaceCard(
    place: PlaceExperience,
    isSaved: Boolean,
    onSaveClick: () -> Unit,
    onDetailsClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDetailsClick() },
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
            ) {
                Image(
                    painter = painterResource(id = place.imageRes),
                    contentDescription = place.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp),
                    shape = RoundedCornerShape(10.dp),
                    color = SelectedChipBg
                ) {
                    Text(
                        text = place.categoryBadge,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryGreen,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(50),
                    color = Color.White
                ) {
                    IconButton(
                        onClick = onSaveClick,
                        modifier = Modifier.size(44.dp)
                    ) {
                        Icon(
                            imageVector = if (isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isSaved) "Remove from favorites" else "Save to favorites",
                            tint = PrimaryGreen
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = place.title,
                        modifier = Modifier.weight(1f),
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = null,
                        tint = Color(0xFFC89B3C),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = " ${place.rating}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryGreen
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = place.locationText,
                        fontSize = 13.sp,
                        color = MutedText
                    )
                }

                Text(
                    text = place.storyDescription,
                    fontSize = 13.sp,
                    color = MutedText,
                    lineHeight = 19.sp,
                    maxLines = 3
                )

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = PrimaryGreen,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = place.durationText,
                        fontSize = 12.sp,
                        color = DarkText
                    )
                }

                HorizontalDivider(color = LightPillBg)

                Button(
                    onClick = onDetailsClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 46.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryGreen)
                ) {
                    Text(
                        text = "View details",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Default.ChevronRight,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExploreBottomNavBar(
    selectedTab: String,
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onCommunityClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = PrimaryGreen,
        selectedTextColor = PrimaryGreen,
        indicatorColor = SelectedChipBg,
        unselectedIconColor = MutedText,
        unselectedTextColor = MutedText
    )

    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selectedTab == "home",
            onClick = onHomeClick,
            icon = { Icon(Icons.Filled.Home, contentDescription = "Home") },
            label = { Text("Home", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "explore",
            onClick = onExploreClick,
            icon = { Icon(Icons.Filled.Explore, contentDescription = "Explore") },
            label = { Text("Explore", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "map",
            onClick = onMapClick,
            icon = { Icon(Icons.Filled.Map, contentDescription = "Map") },
            label = { Text("Map", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "community",
            onClick = onCommunityClick,
            icon = { Icon(Icons.Filled.Groups, contentDescription = "Community") },
            label = { Text("Community", fontSize = 11.sp) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == "profile",
            onClick = onProfileClick,
            icon = { Icon(Icons.Filled.Person, contentDescription = "Profile") },
            label = { Text("Profile", fontSize = 11.sp) },
            colors = itemColors
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExploreScreenPreview() {
    ProjectmobileappTheme {
        ExploreScreenContent(
            uiState = ExploreUiState(
                places = (RiyadhDemoData.places + AdditionalExperienceData.places).distinctBy { it.id }
            )
        )
    }
}