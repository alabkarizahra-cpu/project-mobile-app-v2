
package ui.screens

import android.content.Intent
import android.content.ActivityNotFoundException
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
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
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExperienceDetailScreen(
    placeId: String,
    onBackClick: () -> Unit,
    onReviewSubmit: (UserExperienceReview) -> Unit = {}
) {

    val context = LocalContext.current

    val place = remember(placeId) {
        val normalizedId = when (placeId) {
            "qaisariyah_exp" -> "qaisariyah"
            "diriyah_turaif_exp" -> "diriyah_turaif"
            else -> placeId
        }

        (RiyadhDemoData.places + AdditionalExperienceData.places)
            .find { it.id == normalizedId }
    }

    if (place == null) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ScreenBg)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {

            Text(
                text = "Experience not found",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = onBackClick,
                colors = ButtonDefaults.buttonColors(
                    containerColor = PrimaryGreen
                )
            ) {
                Text("Go back")
            }
        }

        return
    }

    var isSaved by rememberSaveable(placeId) {
        mutableStateOf(false)
    }

    var checkedIn by rememberSaveable(placeId) {
        mutableStateOf(false)
    }

    var showReviewDialog by rememberSaveable(placeId) {
        mutableStateOf(false)
    }

    var reviewRating by rememberSaveable(placeId) {
        mutableStateOf(0)
    }

    var reviewComment by rememberSaveable(placeId) {
        mutableStateOf("")
    }

    var reviewPhotoUri by rememberSaveable(placeId) {
        mutableStateOf<String?>(null)
    }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            reviewPhotoUri = uri.toString()
        }
    }

    if (showReviewDialog) {

        AlertDialog(
            onDismissRequest = {
                showReviewDialog = false
            },

            title = {
                Text("Review ${place.title}")
            },

            text = {

                Column(
                    modifier = Modifier
                        .heightIn(max = 400.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    Text("Your rating")

                    Row {

                        (1..5).forEach { value ->

                            IconToggleButton(
                                checked = reviewRating >= value,
                                onCheckedChange = {
                                    reviewRating = value
                                },
                                modifier = Modifier.size(42.dp)
                            ) {

                                Icon(
                                    imageVector =
                                        if (reviewRating >= value)
                                            Icons.Filled.Star
                                        else
                                            Icons.Outlined.StarOutline,

                                    contentDescription = "$value stars",
                                    tint = PrimaryGreen
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = reviewComment,
                        onValueChange = {
                            reviewComment = it
                        },
                        label = {
                            Text("Share your experience")
                        },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedButton(
                        onClick = {

                            photoPicker.launch(
                                PickVisualMediaRequest(
                                    ActivityResultContracts
                                        .PickVisualMedia.ImageOnly
                                )
                            )
                        }
                    ) {

                        Text(
                            if (reviewPhotoUri == null)
                                "Add a photo (optional)"
                            else
                                "Change photo"
                        )
                    }

                    if (reviewPhotoUri != null) {

                        Text("Photo selected")

                        TextButton(
                            onClick = {
                                reviewPhotoUri = null
                            }
                        ) {
                            Text("Remove photo")
                        }
                    }
                }
            },

            confirmButton = {

                TextButton(
                    enabled =
                        reviewRating > 0 &&
                                reviewComment.isNotBlank(),

                    onClick = {

                        onReviewSubmit(
                            UserExperienceReview(
                                id = UUID.randomUUID().toString(),
                                placeId = placeId,
                                placeTitle = place.title,
                                rating = reviewRating,
                                comment = reviewComment.trim(),
                                photoUri = reviewPhotoUri
                            )
                        )

                        showReviewDialog = false
                        reviewRating = 0
                        reviewComment = ""
                        reviewPhotoUri = null
                    }
                ) {

                    Text(
                        text = "Save review",
                        color = PrimaryGreen
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showReviewDialog = false
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }

    Scaffold(

        containerColor = ScreenBg,

        topBar = {

            TopAppBar(

                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ScreenBg
                ),

                navigationIcon = {

                    IconButton(onClick = onBackClick) {

                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
                            tint = PrimaryGreen
                        )
                    }
                },

                title = {

                    Text(
                        text = "Experience",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )
                },

                actions = {

                    IconButton(
                        onClick = {
                            isSaved = !isSaved
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (isSaved)
                                    Icons.Default.BookmarkAdded
                                else
                                    Icons.Outlined.BookmarkBorder,

                            contentDescription =
                                if (isSaved)
                                    "Remove from favorites"
                                else
                                    "Save to favorites",

                            tint = PrimaryGreen
                        )
                    }
                }
            )
        }

    ) { paddingValues ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),

            contentPadding = PaddingValues(
                horizontal = 16.dp,
                vertical = 12.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)

        ) {

            item {

                Image(
                    painter = painterResource(
                        id = place.imageRes
                    ),
                    contentDescription = place.title,
                    contentScale = ContentScale.Crop,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(20.dp))
                )
            }

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(LightPillBg)
                            .padding(
                                horizontal = 12.dp,
                                vertical = 6.dp
                            )
                    ) {

                        Text(
                            text = place.categoryBadge,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = PrimaryGreen
                        )
                    }

                    Text(
                        text = place.title,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = null,
                            tint = Color(0xFFC89B3C),
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text(
                            text =
                                "${place.rating} · ${place.reviewCount} reviews",
                            fontSize = 13.sp,
                            color = MutedText
                        )
                    }

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Icon(
                            imageVector =
                                Icons.Outlined.LocationOn,
                            contentDescription = null,
                            tint = PrimaryGreen,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(
                            modifier = Modifier.width(6.dp)
                        )

                        Text(
                            text = place.locationText,
                            fontSize = 13.sp,
                            color = MutedText
                        )
                    }
                }
            }

            item {

                Button(

                    onClick = {

                        val query = Uri.encode(
                            "${place.title}, ${place.locationText}"
                        )

                        val uri = Uri.parse(
                            "https://www.google.com/maps/search/?api=1&query=$query"
                        )

                        try {

                            context.startActivity(
                                Intent(
                                    Intent.ACTION_VIEW,
                                    uri
                                )
                            )

                        } catch (
                            e: ActivityNotFoundException
                        ) {

                            Toast.makeText(
                                context,
                                "Unable to open map",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(14.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = PrimaryGreen
                    )

                ) {

                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = Color.White
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text = "Open map",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.Default.OpenInNew,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            item {

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = Color.White,
                    shadowElevation = 1.dp
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)
                    ) {

                        Text(
                            text = "Visit information",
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
                                    Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = PrimaryGreen
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column {

                                Text(
                                    text = "Opening hours",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )

                                Text(
                                    text = place.hoursText.ifBlank {
                                        "Opening hours not available"
                                    },
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkText
                                )
                            }
                        }

                        HorizontalDivider(
                            color = LightPillBg
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Outlined.Schedule,
                                contentDescription = null,
                                tint = PrimaryGreen
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column {

                                Text(
                                    text = "Recommended duration",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )

                                Text(
                                    text = place.durationText,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkText
                                )
                            }
                        }

                        HorizontalDivider(
                            color = LightPillBg
                        )

                        Row(
                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Outlined.ConfirmationNumber,
                                contentDescription = null,
                                tint = PrimaryGreen
                            )

                            Spacer(
                                modifier = Modifier.width(12.dp)
                            )

                            Column {

                                Text(
                                    text = "Entry",
                                    fontSize = 12.sp,
                                    color = MutedText
                                )

                                Text(
                                    text = place.entryType,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = DarkText
                                )
                            }
                        }

                        Text(
                            text = "Please confirm opening hours and entry details before visiting.",
                            fontSize = 11.sp,
                            color = MutedText
                        )
                    }
                }
            }

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = place.storyTitle,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = place.storyDescription,
                        fontSize = 14.sp,
                        color = MutedText,
                        lineHeight = 21.sp
                    )
                }
            }

            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "What to expect",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    Text(
                        text = place.expectDescription,
                        fontSize = 14.sp,
                        lineHeight = 21.sp,
                        color = MutedText
                    )
                }
            }

            item {

                Surface(
                    color = SelectedChipBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Row(
                        modifier = Modifier.padding(14.dp),

                        verticalAlignment =
                            Alignment.Top
                    ) {

                        Icon(
                            imageVector =
                                Icons.Outlined.WbSunny,
                            contentDescription = null,
                            tint = PrimaryGreen
                        )

                        Spacer(
                            modifier = Modifier.width(10.dp)
                        )

                        Column(
                            verticalArrangement =
                                Arrangement.spacedBy(4.dp)
                        ) {

                            Text(
                                text = "Local tip",
                                fontWeight = FontWeight.Bold,
                                color = PrimaryGreen
                            )

                            Text(
                                text = place.tipText,
                                color = DarkText,
                                fontSize = 13.sp,
                                lineHeight = 19.sp
                            )
                        }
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
                        text = "Traveler notes",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkText
                    )

                    TextButton(
                        onClick = {
                            showReviewDialog = true
                        }
                    ) {

                        Text(
                            text = "Write review",
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryGreen
                        )
                    }
                }
            }

            item {

                val review = place.review

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White,
                    shadowElevation = 1.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        if (review.authorName.isNotBlank()) {

                            Row(
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Box(
                                    contentAlignment =
                                        Alignment.Center,

                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape)
                                        .background(LightPillBg)
                                ) {

                                    Text(
                                        text = review.initials,
                                        fontWeight = FontWeight.Bold,
                                        color = PrimaryGreen
                                    )
                                }

                                Spacer(
                                    modifier = Modifier.width(10.dp)
                                )

                                Column {

                                    Text(
                                        text = review.authorName,
                                        fontWeight = FontWeight.Bold,
                                        color = DarkText
                                    )

                                    Text(
                                        text =
                                            "${review.rating} ★ · ${review.date}",
                                        fontSize = 12.sp,
                                        color = MutedText
                                    )
                                }
                            }

                            Spacer(
                                modifier = Modifier.height(10.dp)
                            )

                            Text(
                                text = review.comment,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = DarkText
                            )

                        } else {

                            Text(
                                text = "No traveler reviews yet.",
                                fontSize = 13.sp,
                                color = MutedText
                            )
                        }
                    }
                }
            }

            item {

                OutlinedButton(

                    onClick = {
                        isSaved = !isSaved
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(14.dp),

                    border = BorderStroke(
                        1.dp,
                        PrimaryGreen
                    )

                ) {

                    Icon(
                        imageVector =
                            if (isSaved)
                                Icons.Default.BookmarkAdded
                            else
                                Icons.Outlined.BookmarkBorder,

                        contentDescription = null,
                        tint = PrimaryGreen
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text =
                            if (isSaved)
                                "Saved to favorites"
                            else
                                "Save to favorites",

                        color = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {

                OutlinedButton(

                    onClick = {
                        checkedIn = !checkedIn
                    },

                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp),

                    shape = RoundedCornerShape(14.dp),

                    border = BorderStroke(
                        1.dp,
                        PrimaryGreen
                    )

                ) {

                    Icon(
                        imageVector =
                            if (checkedIn)
                                Icons.Default.CheckCircle
                            else
                                Icons.Outlined.LocationOn,

                        contentDescription = null,
                        tint = PrimaryGreen
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text(
                        text =
                            if (checkedIn)
                                "Checked in"
                            else
                                "Check in",

                        color = PrimaryGreen,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            item {
                Spacer(
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}
