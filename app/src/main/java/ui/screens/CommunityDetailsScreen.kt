
package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.LocationOn
import coil.compose.AsyncImage
import com.example.project_mobile_app.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import data.CommunityRepository
import data.CommunityData
import data.CommunityTripData
import data.CommunityMemberData
import data.CommunityPostData

@Composable
fun CommunityDetailsScreen(
    communityId: String,
    onBackClick: () -> Unit = {},
    onTripClick: (String) -> Unit = {},
    onHomeClick: () -> Unit = {},
    onExploreClick: () -> Unit = {},
    onMapClick: () -> Unit = {},
    onProfileClick: () -> Unit = {}
) {
    val repository = remember { CommunityRepository() }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    var community by remember(communityId) {
        mutableStateOf<CommunityData?>(null)
    }

    var communityTrips by remember(communityId) {
        mutableStateOf<List<CommunityTripData>>(emptyList())
    }

    var communityMembers by remember(communityId) {
        mutableStateOf<List<CommunityMemberData>>(emptyList())
    }

    var communityPosts by remember(communityId) {
        mutableStateOf<List<CommunityPostData>>(emptyList())
    }

    var isLoading by remember(communityId) {
        mutableStateOf(true)
    }

    var errorMessage by remember(communityId) {
        mutableStateOf<String?>(null)
    }

    var isJoined by remember(communityId) {
        mutableStateOf(false)
    }

    var isMembershipLoading by remember(communityId) {
        mutableStateOf(true)
    }

    var membershipError by remember(communityId) {
        mutableStateOf<String?>(null)
    }

    // Create post states
    var postText by remember(communityId) {
        mutableStateOf("")
    }

    var isPublishing by remember(communityId) {
        mutableStateOf(false)
    }

    var postError by remember(communityId) {
        mutableStateOf<String?>(null)
    }

    // Delete post states
    var postToDelete by remember(communityId) {
        mutableStateOf<CommunityPostData?>(null)
    }

    var isDeletingPost by remember(communityId) {
        mutableStateOf(false)
    }

    var deleteError by remember(communityId) {
        mutableStateOf<String?>(null)
    }

    // Load community, trips, members and posts
    LaunchedEffect(communityId) {
        isLoading = true
        errorMessage = null

        repository.getCommunities()
            .addOnSuccessListener { communitiesList ->

                community = communitiesList.find {
                    it.communityId == communityId
                }

                repository.getCommunityTrips(communityId)
                    .addOnSuccessListener { trips ->
                        communityTrips = trips

                        repository.getCommunityMembers(communityId)
                            .addOnSuccessListener { members ->
                                communityMembers = members

                                repository.getCommunityPosts(communityId)
                                    .addOnSuccessListener { posts ->
                                        communityPosts = posts
                                        isLoading = false
                                    }
                                    .addOnFailureListener { error ->
                                        errorMessage = error.message
                                        isLoading = false
                                    }
                            }
                            .addOnFailureListener { error ->
                                errorMessage = error.message
                                isLoading = false
                            }
                    }
                    .addOnFailureListener { error ->
                        errorMessage = error.message
                        isLoading = false
                    }
            }
            .addOnFailureListener { error ->
                errorMessage = error.message
                isLoading = false
            }
    }

    // Check membership
    LaunchedEffect(communityId) {
        isMembershipLoading = true
        membershipError = null

        repository.hasJoinedCommunity(communityId)
            .addOnSuccessListener { joined ->
                isJoined = joined
                isMembershipLoading = false
            }
            .addOnFailureListener { error ->
                membershipError = error.message
                isMembershipLoading = false
            }
    }

    // Delete confirmation dialog
    postToDelete?.let { post ->

        AlertDialog(
            onDismissRequest = {
                if (!isDeletingPost) {
                    postToDelete = null
                }
            },
            title = {
                Text("Delete Post")
            },
            text = {
                Text("Are you sure you want to delete this post?")
            },
            confirmButton = {
                TextButton(
                    enabled = !isDeletingPost,
                    onClick = {
                        isDeletingPost = true
                        deleteError = null

                        repository.deleteCommunityPost(post.postId)
                            .addOnSuccessListener {
                                communityPosts = communityPosts.filter {
                                    it.postId != post.postId
                                }

                                isDeletingPost = false
                                postToDelete = null
                            }
                            .addOnFailureListener { error ->
                                isDeletingPost = false
                                deleteError = error.message
                                postToDelete = null
                            }
                    }
                ) {
                    if (isDeletingPost) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = LocalLensGreen
                        )
                    } else {
                        Text(
                            "Delete",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !isDeletingPost,
                    onClick = {
                        postToDelete = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(
        containerColor = LocalLensBeige,
        bottomBar = {
            CommunityBottomBar(
                onHomeClick = onHomeClick,
                onExploreClick = onExploreClick,
                onMapClick = onMapClick,
                onCommunitiesClick = {},
                onProfileClick = onProfileClick
            )
        }
    ) { innerPadding ->

        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = LocalLensGreen)
                }
            }

            errorMessage != null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = errorMessage ?: "Something went wrong",
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            community == null -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Community not found")

                        Button(onClick = onBackClick) {
                            Text("Go Back")
                        }
                    }
                }
            }

            else -> {
                val currentCommunity = community!!

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {

                    // Cover
                    item {
                        Box {
                            AsyncImage(
                                model = currentCommunity.imageUrl,
                                contentDescription = currentCommunity.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(240.dp),
                                contentScale = ContentScale.Crop
                            )

                            IconButton(
                                onClick = onBackClick,
                                modifier = Modifier
                                    .padding(16.dp)
                                    .background(LocalLensWhite, CircleShape)
                                    .align(Alignment.TopStart)
                            ) {
                                Text(
                                    text = "←",
                                    color = LocalLensGreen,
                                    style = MaterialTheme.typography.titleLarge
                                )
                            }
                        }
                    }

                    // Community information and Join button
                    item {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = currentCommunity.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = LocalLensGreen
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = currentCommunity.description,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LocalLensGray
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            CommunityInfo(
                                number = communityTrips.size.toString(),
                                label = "Upcoming Trips"
                            )

                            Spacer(modifier = Modifier.height(20.dp))

                            Button(
                                onClick = {
                                    if (!isMembershipLoading) {
                                        isMembershipLoading = true
                                        membershipError = null

                                        if (isJoined) {
                                            repository.leaveCommunity(communityId)
                                                .addOnSuccessListener {
                                                    isJoined = false
                                                    isMembershipLoading = false
                                                    postText = ""
                                                }
                                                .addOnFailureListener { error ->
                                                    membershipError = error.message
                                                    isMembershipLoading = false
                                                }
                                        } else {
                                            repository.joinCommunity(communityId)
                                                .addOnSuccessListener {
                                                    isJoined = true
                                                    isMembershipLoading = false
                                                }
                                                .addOnFailureListener { error ->
                                                    membershipError = error.message
                                                    isMembershipLoading = false
                                                }
                                        }
                                    }
                                },
                                enabled = !isMembershipLoading,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isJoined)
                                        LocalLensGray else LocalLensGreen
                                )
                            ) {
                                if (isMembershipLoading) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = LocalLensWhite
                                    )
                                } else {
                                    Text(
                                        text = if (isJoined)
                                            "Joined ✓" else "Join Community",
                                        color = LocalLensWhite
                                    )
                                }
                            }

                            membershipError?.let {
                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = it,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }

                    item {
                        HorizontalDivider(color = LocalLensLightGreen)
                    }

                    // Community Members
                    item {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Community Members (${communityMembers.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = LocalLensBlack
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (communityMembers.isEmpty()) {
                                Text(
                                    text = "No members available yet.",
                                    color = LocalLensGray
                                )
                            } else {
                                communityMembers.forEach { member ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(LocalLensLightGreen),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = "Member",
                                                tint = LocalLensGreen
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Text(
                                            text = member.displayName,
                                            color = LocalLensBlack
                                        )
                                    }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider(color = LocalLensLightGreen)
                    }

                    // Community Posts and Create Post
                    item {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Community Posts (${communityPosts.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = LocalLensBlack
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            if (isJoined) {
                                OutlinedTextField(
                                    value = postText,
                                    onValueChange = {
                                        postText = it
                                        postError = null
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    placeholder = {
                                        Text("Share something with the community...")
                                    },
                                    enabled = !isPublishing,
                                    minLines = 2,
                                    shape = RoundedCornerShape(14.dp)
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                Button(
                                    onClick = {
                                        if (postText.isNotBlank() && !isPublishing) {
                                            isPublishing = true
                                            postError = null

                                            repository.addCommunityPost(
                                                communityId,
                                                postText
                                            )
                                                .addOnSuccessListener {
                                                    postText = ""
                                                    isPublishing = false

                                                    repository.getCommunityPosts(communityId)
                                                        .addOnSuccessListener { posts ->
                                                            communityPosts = posts
                                                        }
                                                        .addOnFailureListener { error ->
                                                            postError = error.message
                                                        }
                                                }
                                                .addOnFailureListener { error ->
                                                    isPublishing = false
                                                    postError = error.message
                                                }
                                        }
                                    },
                                    enabled = postText.isNotBlank() && !isPublishing,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = LocalLensGreen
                                    )
                                ) {
                                    if (isPublishing) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = LocalLensWhite
                                        )
                                    } else {
                                        Text(
                                            "Publish",
                                            color = LocalLensWhite
                                        )
                                    }
                                }

                                postError?.let {
                                    Spacer(modifier = Modifier.height(8.dp))

                                    Text(
                                        text = it,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            } else if (!isMembershipLoading) {
                                Text(
                                    text = "Join this community to share a post.",
                                    color = LocalLensGray
                                )
                            }
                        }
                    }

                    // Delete error message
                    if (deleteError != null) {
                        item {
                            Text(
                                text = deleteError ?: "",
                                modifier = Modifier.padding(horizontal = 20.dp),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }

                    if (communityPosts.isEmpty()) {
                        item {
                            Text(
                                text = "No posts available yet.",
                                modifier = Modifier.padding(horizontal = 20.dp),
                                color = LocalLensGray
                            )
                        }
                    }

                    // Community Posts List
                    items(
                        items = communityPosts,
                        key = { it.postId }
                    ) { post ->

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LocalLensWhite
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = post.authorName,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = LocalLensGreen
                                    )

                                    // Delete button appears only for the post owner
                                    if (currentUserId != null &&
                                        post.userId == currentUserId
                                    ) {
                                        TextButton(
                                            enabled = !isDeletingPost,
                                            onClick = {
                                                deleteError = null
                                                postToDelete = post
                                            }
                                        ) {
                                            Text(
                                                text = "Delete",
                                                color = MaterialTheme.colorScheme.error
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Text(
                                    text = post.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = LocalLensBlack
                                )
                            }
                        }
                    }

                    item {
                        HorizontalDivider(color = LocalLensLightGreen)
                    }

                    // Guidelines
                    item {
                        Column(
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Text(
                                text = "Community Guidelines",
                                style = MaterialTheme.typography.titleLarge,
                                color = LocalLensBlack
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = LocalLensWhite
                                ),
                                elevation = CardDefaults.cardElevation(2.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp)
                                ) {
                                    listOf(
                                        "Be respectful and kind to all members.",
                                        "Keep discussions friendly and relevant.",
                                        "Respect local culture and traditions.",
                                        "Follow trip instructions and meeting times."
                                    ).forEach { guideline ->
                                        Row(
                                            modifier = Modifier.padding(vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                "•",
                                                color = LocalLensGreen
                                            )

                                            Spacer(modifier = Modifier.width(8.dp))

                                            Text(
                                                text = guideline,
                                                color = LocalLensBlack,
                                                style = MaterialTheme.typography.bodyMedium
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        HorizontalDivider(color = LocalLensLightGreen)
                    }

                    // Community Trips
                    item {
                        Text(
                            text = "Upcoming Community Trips",
                            modifier = Modifier.padding(20.dp),
                            style = MaterialTheme.typography.titleLarge,
                            color = LocalLensBlack
                        )
                    }

                    if (communityTrips.isEmpty()) {
                        item {
                            Text(
                                text = "No trips available yet.",
                                modifier = Modifier.padding(horizontal = 20.dp),
                                color = LocalLensGray
                            )
                        }
                    }

                    items(communityTrips) { trip ->
                        Card(
                            onClick = {
                                onTripClick(trip.tripId)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = LocalLensWhite
                            ),
                            elevation = CardDefaults.cardElevation(2.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp)
                            ) {
                                Text(
                                    text = trip.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = LocalLensGreen
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                if (!trip.hostName.isNullOrBlank()) {
                                    Text(
                                        text = "Host: ${trip.hostName}",
                                        color = LocalLensGray
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.DateRange,
                                        contentDescription = null,
                                        tint = LocalLensGreen
                                    )

                                    Spacer(modifier = Modifier.width(8.dp))

                                    Text(
                                        trip.dateLabel,
                                        color = LocalLensGray
                                    )
                                }

                                if (!trip.meetupTime.isNullOrBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.AccessTime,
                                            contentDescription = null,
                                            tint = LocalLensGreen
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            trip.meetupTime,
                                            color = LocalLensGray
                                        )
                                    }
                                }

                                if (!trip.meetupPlace.isNullOrBlank()) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = LocalLensGreen
                                        )

                                        Spacer(modifier = Modifier.width(8.dp))

                                        Text(
                                            trip.meetupPlace,
                                            color = LocalLensGray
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
fun CommunityInfo(
    number: String,
    label: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = number,
            style = MaterialTheme.typography.titleLarge,
            color = LocalLensGreen
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = LocalLensGray
        )
    }
}

@Preview(showBackground = true)
@Composable
fun CommunityDetailsScreenPreview() {
    ProjectmobileappTheme {
        CommunityDetailsScreen(communityId = "community_001")
    }
}
