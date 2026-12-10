package ui.screens

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_mobile_app.R
import com.example.project_mobile_app.ui.theme.ProjectmobileappTheme
import kotlinx.coroutines.launch
import java.util.Locale

private val ResultGreen = Color(0xFF196F56)
private val ResultBackground = Color(0xFFFAF8F4)
private val ResultLightGreen = Color(0xFFE7F1EB)
private val ResultBeige = Color(0xFFF3E8D6)
private val ResultText = Color(0xFF1F2933)
private val ResultMuted = Color(0xFF6D7890)

private data class ResultPlace(
    val nameId: Int,
    val category: String,
    val descriptionId: Int,
    val imageName: String,
    val mapLabelId: Int = nameId,
    val mapsQuery: String? = null
)

private val resultCatalog = listOf(
    ResultPlace(
        nameId = R.string.itinerary_souq,
        category = "Food",
        descriptionId = R.string.itinerary_souq_detail,
        imageName = "qaisariyah_souq",
        mapsQuery = "Qaisariyah Souq, Al Hofuf, Saudi Arabia"
    ),
    ResultPlace(
        nameId = R.string.itinerary_palace,
        category = "Heritage",
        descriptionId = R.string.itinerary_palace_detail,
        imageName = "ibrahim_palace",
        mapsQuery = "Ibrahim Palace, Al Hofuf, Saudi Arabia"
    ),
    ResultPlace(
        nameId = R.string.itinerary_workshop,
        category = "Crafts",
        descriptionId = R.string.itinerary_workshop_detail,
        imageName = "palm_workshop",
        mapLabelId = R.string.itinerary_workshop_short
    ),
    ResultPlace(
        nameId = R.string.itinerary_nature_stop,
        category = "Nature",
        descriptionId = R.string.itinerary_nature_detail,
        imageName = "nature_stop"
    ),
    ResultPlace(
        nameId = R.string.itinerary_art_stop,
        category = "Arts",
        descriptionId = R.string.itinerary_art_detail,
        imageName = "art_exhibition"
    )
)

@Composable
fun ItineraryResultScreen(
    interests: List<String> = listOf("Heritage", "Food", "Crafts"),
    durationHours: Int = 4,
    startMinutes: Int = 9 * 60,
    startingPoint: String = "Al Hofuf, Al Ahsa",
    onBack: (() -> Unit)? = null,
    onEditPlan: (() -> Unit)? = null,
    onSaveDay: (() -> Unit)? = null,
    selectedTab: Int = 0,
    generation: Int = 0,
    onTabChanged: (Int) -> Unit = {},
    onRegenerate: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbar = remember { SnackbarHostState() }

    fun showMessage(messageId: Int) {
        val message = context.getString(messageId)
        scope.launch { snackbar.showSnackbar(message) }
    }

    val candidates = resultCatalog.filter { it.category in interests }
    val safeHours = durationHours.coerceIn(2, 6)
    val maximumStops = when (safeHours) {
        2 -> 1
        3, 4 -> 3
        else -> 5
    }

    val stops = if (candidates.isEmpty()) {
        emptyList()
    } else {
        val shift = Math.floorMod(generation, candidates.size)
        (candidates.drop(shift) + candidates.take(shift)).take(maximumStops)
    }

    val totalMinutes = safeHours * 60
    val travelMinutes = (stops.size - 1).coerceAtLeast(0) * 15
    val visitMinutes = if (stops.isEmpty()) {
        0
    } else {
        minOf(60, (totalMinutes - travelMinutes - 30).coerceAtLeast(0) / stops.size)
    }
    val visitsTotal = stops.size * visitMinutes
    val flexibleMinutes = totalMinutes - visitsTotal - travelMinutes
    val endMinutes = startMinutes + totalMinutes
    val breakStart = startMinutes + visitsTotal + travelMinutes
    val endTime = itineraryTime(endMinutes)
    val editAction = onEditPlan ?: onBack

    fun editPlan() {
        if (editAction != null) editAction()
        else showMessage(R.string.itinerary_edit_hint)
    }

    val titleId = when ((startMinutes / 60) % 24) {
        in 5..11 -> R.string.itinerary_title_morning
        in 12..16 -> R.string.itinerary_title_afternoon
        else -> R.string.itinerary_title_evening
    }

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Scaffold(
            containerColor = ResultBackground,
            snackbarHost = { SnackbarHost(snackbar) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp)
                    .padding(top = 12.dp, bottom = 28.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val backLabel = stringResource(R.string.action_back)
                    IconButton(
                        onClick = {
                            if (onBack != null) onBack()
                            else showMessage(R.string.itinerary_back_hint)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = backLabel }
                    ) {
                        ResultIcon("back", Modifier.size(24.dp))
                    }

                    Spacer(Modifier.width(8.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            stringResource(R.string.itinerary_header),
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium,
                            color = ResultGreen
                        )
                        Text(
                            stringResource(titleId),
                            fontSize = 22.sp,
                            lineHeight = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResultText
                        )
                    }

                    val editLabel = stringResource(R.string.itinerary_edit)
                    IconButton(
                        onClick = { editPlan() },
                        modifier = Modifier
                            .size(48.dp)
                            .semantics { contentDescription = editLabel }
                    ) {
                        ResultIcon("edit", Modifier.size(23.dp), ResultMuted)
                    }
                }

                Spacer(Modifier.height(28.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = ResultLightGreen
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            stringResource(R.string.itinerary_hours, safeHours),
                            fontSize = 22.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = ResultText
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ResultIcon("pin", Modifier.size(22.dp))
                            Text(
                                stringResource(
                                    R.string.itinerary_location_time,
                                    startingPoint, itineraryTime(startMinutes), endTime
                                ),
                                modifier = Modifier.weight(1f),
                                fontSize = 14.sp,
                                lineHeight = 21.sp,
                                color = ResultText
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            interests.chunked(3).forEach { group ->
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    group.forEach { interest ->
                                        Surface(
                                            shape = RoundedCornerShape(30.dp),
                                            color = ResultBeige
                                        ) {
                                            Text(
                                                interestLabel(interest),
                                                modifier = Modifier.padding(
                                                    horizontal = 13.dp, vertical = 10.dp
                                                ),
                                                fontSize = 14.sp,
                                                color = ResultText
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = ResultBeige
                ) {
                    Row(
                        modifier = Modifier.selectableGroup().padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        listOf(R.string.itinerary_tab_plan, R.string.itinerary_tab_map)
                            .forEachIndexed { index, labelId ->
                                val selected = selectedTab == index
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (selected) Color.White else Color.Transparent
                                        )
                                        .selectable(
                                            selected = selected,
                                            role = Role.Tab,
                                            onClick = { onTabChanged(index) }
                                        )
                                        .heightIn(min = 48.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        stringResource(labelId),
                                        fontSize = 14.sp,
                                        fontWeight = if (selected) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        },
                                        color = if (selected) ResultGreen else ResultMuted
                                    )
                                }
                            }
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (selectedTab == 0) {
                    if (stops.isEmpty()) {
                        Text(
                            stringResource(R.string.itinerary_empty),
                            color = ResultMuted,
                            fontSize = 14.sp
                        )
                        Spacer(Modifier.height(20.dp))
                    }

                    stops.forEachIndexed { index, place ->
                        val stopStart = startMinutes + index * (visitMinutes + 15)
                        val stopEnd = stopStart + visitMinutes

                        ItineraryPlaceCard(
                            place = place,
                            number = index + 1,
                            time = stringResource(
                                R.string.itinerary_time_range,
                                itineraryTime(stopStart), itineraryTime(stopEnd)
                            ),
                            minutes = visitMinutes
                        )

                        if (index < stops.lastIndex) {
                            Row(
                                modifier = Modifier.padding(vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ResultIcon("walk", Modifier.size(22.dp))
                                Text(
                                    stringResource(
                                        R.string.itinerary_transfer,
                                        itineraryTime(stopEnd), itineraryTime(stopEnd + 15)
                                    ),
                                    modifier = Modifier.weight(1f),
                                    fontSize = 12.sp,
                                    lineHeight = 18.sp,
                                    color = ResultMuted
                                )
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = ResultBeige
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            ResultIcon("coffee", Modifier.size(22.dp))
                            Text(
                                stringResource(
                                    R.string.itinerary_break,
                                    itineraryTime(breakStart), endTime
                                ),
                                modifier = Modifier.weight(1f),
                                fontSize = 12.sp,
                                lineHeight = 18.sp,
                                color = ResultMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = ResultBeige
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                stringResource(R.string.itinerary_balance_title, totalMinutes),
                                fontSize = 16.sp,
                                lineHeight = 23.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ResultText
                            )
                            Text(
                                stringResource(
                                    R.string.itinerary_balance_detail,
                                    visitsTotal, travelMinutes, flexibleMinutes, endTime
                                ),
                                fontSize = 14.sp,
                                lineHeight = 22.sp,
                                color = ResultMuted
                            )
                        }
                    }

                    Spacer(Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            stringResource(R.string.itinerary_route_glance),
                            modifier = Modifier.weight(1f),
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ResultText
                        )
                        TextButton(
                            onClick = { onTabChanged(1) },
                            contentPadding = PaddingValues(
                                start = 8.dp, top = 8.dp, bottom = 8.dp
                            )
                        ) {
                            Text(
                                stringResource(R.string.itinerary_view_map),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ResultGreen
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))
                }

                ItineraryRouteMap(stops)

                Spacer(Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ResultAction(
                        title = stringResource(R.string.itinerary_edit),
                        icon = "edit",
                        modifier = Modifier.weight(1f),
                        onClick = { editPlan() }
                    )
                    ResultAction(
                        title = stringResource(R.string.itinerary_regenerate),
                        icon = "refresh",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (candidates.size > 1) {
                                onRegenerate()
                                showMessage(R.string.itinerary_updated)
                            } else {
                                showMessage(R.string.itinerary_more_interests)
                            }
                        }
                    )
                }

                Spacer(Modifier.height(20.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = ResultLightGreen
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ResultIcon("info", Modifier.size(20.dp))
                        Text(
                            stringResource(R.string.itinerary_demo_note),
                            modifier = Modifier.weight(1f),
                            fontSize = 12.sp,
                            lineHeight = 18.sp,
                            color = ResultMuted
                        )
                    }
                }

                Spacer(Modifier.height(30.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ResultAction(
                        title = stringResource(R.string.itinerary_save),
                        icon = "save",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            if (onSaveDay != null) onSaveDay()
                            else showMessage(R.string.itinerary_save_unavailable)
                        }
                    )
                    ResultAction(
                        title = stringResource(R.string.itinerary_start),
                        icon = "send",
                        filled = true,
                        modifier = Modifier.weight(1f),
                        onClick = {
                            val queries = stops.mapNotNull { it.mapsQuery }
                            val uri = resultMapsUri(queries)
                            if (uri == null) {
                                showMessage(R.string.itinerary_no_landmarks)
                            } else {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                    if (queries.size < stops.size) {
                                        showMessage(R.string.itinerary_named_only)
                                    }
                                } catch (_: ActivityNotFoundException) {
                                    showMessage(R.string.itinerary_maps_unavailable)
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

private fun resultMapsUri(queries: List<String>): Uri? {
    if (queries.isEmpty()) return null

    if (queries.size == 1) {
        return Uri.parse("https://www.google.com/maps/search/").buildUpon()
            .appendQueryParameter("api", "1")
            .appendQueryParameter("query", queries.first())
            .build()
    }

    return Uri.parse("https://www.google.com/maps/dir/").buildUpon()
        .appendQueryParameter("api", "1")
        .appendQueryParameter("origin", queries.first())
        .appendQueryParameter("destination", queries.last())
        .build()
}

@Composable
private fun interestLabel(interest: String): String = when (interest) {
    "Heritage" -> stringResource(R.string.itinerary_interest_heritage)
    "Food" -> stringResource(R.string.itinerary_interest_food)
    "Crafts" -> stringResource(R.string.itinerary_interest_crafts)
    "Nature" -> stringResource(R.string.itinerary_interest_nature)
    "Arts" -> stringResource(R.string.itinerary_interest_arts)
    else -> interest
}

@Composable
private fun ItineraryPlaceCard(
    place: ResultPlace,
    number: Int,
    time: String,
    minutes: Int
) {
    Surface(
        modifier = Modifier.fillMaxWidth().semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(22.dp),
        color = Color.White,
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier.size(28.dp).background(ResultGreen, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        number.toString(),
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Text(
                    time,
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ResultGreen
                )
                Text(
                    stringResource(R.string.itinerary_minutes, minutes),
                    fontSize = 12.sp,
                    color = ResultMuted
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ItineraryPlaceImage(place.imageName)
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        stringResource(place.nameId),
                        fontSize = 16.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ResultText
                    )
                    Text(
                        stringResource(place.descriptionId),
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = ResultMuted
                    )
                }
            }
        }
    }
}

@Composable
private fun ItineraryPlaceImage(imageName: String) {
    val context = LocalContext.current
    val imageId = remember(context, imageName) {
        val resources = context.resources
        val id = resources.getIdentifier(imageName, "drawable", context.packageName)
        if (id == 0) {
            0
        } else {
            try {
                resources.getDrawable(id, null)
                id
            } catch (_: Exception) {
                0
            }
        }
    }

    val imageModifier = Modifier
        .size(width = 72.dp, height = 78.dp)
        .clip(RoundedCornerShape(15.dp))

    if (imageId != 0) {
        Image(
            painter = painterResource(imageId),
            contentDescription = null,
            modifier = imageModifier,
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier = imageModifier.background(ResultBeige),
            contentAlignment = Alignment.Center
        ) {
            ResultIcon("pin", Modifier.size(28.dp))
        }
    }
}

@Composable
private fun ResultAction(
    title: String,
    icon: String,
    modifier: Modifier = Modifier,
    filled: Boolean = false,
    onClick: () -> Unit
) {
    val foreground = if (filled) Color.White else ResultGreen

    Surface(
        onClick = onClick,
        modifier = modifier.heightIn(min = 52.dp),
        shape = RoundedCornerShape(12.dp),
        color = if (filled) ResultGreen else Color.White,
        border = if (filled) null else BorderStroke(1.dp, ResultGreen)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            ResultIcon(icon, Modifier.size(21.dp), foreground)
            Spacer(Modifier.width(8.dp))
            Text(
                title,
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = foreground
            )
        }
    }
}

@Composable
private fun ItineraryRouteMap(stops: List<ResultPlace>) {
    val markerPositions = listOf(
        Offset(0.395f, 0.515f),
        Offset(0.605f, 0.270f),
        Offset(0.780f, 0.800f),
        Offset(0.570f, 0.680f),
        Offset(0.300f, 0.320f)
    ).take(stops.size)

    val stopDescriptions = mutableListOf<String>()
    stops.forEachIndexed { index, place ->
        stopDescriptions.add(
            stringResource(
                R.string.itinerary_map_stop, index + 1, stringResource(place.nameId)
            )
        )
    }
    val mapDetails = if (stops.isEmpty()) {
        stringResource(R.string.itinerary_empty)
    } else {
        stopDescriptions.joinToString(" ")
    }
    val mapDescription = stringResource(R.string.itinerary_map_description, mapDetails)

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1.01f)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFFEDECDD))
            .clearAndSetSemantics { contentDescription = mapDescription }
    ) {
        val mapWidth = maxWidth
        val mapHeight = maxHeight

        Canvas(Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            fun position(x: Float, y: Float) = Offset(w * x, h * y)

            drawRoundRect(
                color = Color(0xFFD6E0C5),
                topLeft = position(0.735f, 0.04f),
                size = Size(w * 0.31f, h * 0.34f),
                cornerRadius = CornerRadius(w * 0.08f)
            )
            drawRoundRect(
                color = Color(0xFFD6E0C5),
                topLeft = position(0.03f, 0.76f),
                size = Size(w * 0.14f, h * 0.23f),
                cornerRadius = CornerRadius(w * 0.06f)
            )
            drawRoundRect(
                color = Color(0xFFE5D8BA),
                topLeft = position(0.305f, 0.36f),
                size = Size(w * 0.18f, h * 0.10f),
                cornerRadius = CornerRadius(w * 0.03f)
            )

            drawLine(
                Color(0xFFDDB67B), position(0f, 0.675f), position(1f, 0.675f),
                strokeWidth = 2.dp.toPx()
            )
            drawLine(
                Color(0xFFDDB67B), position(0.78f, 0f), position(0.78f, 1f),
                strokeWidth = 2.dp.toPx()
            )

            listOf(0.24f, 0.395f, 0.605f, 0.77f).forEach { x ->
                drawLine(
                    Color.White, position(x, 0.22f), position(x, 0.86f),
                    strokeWidth = 7.dp.toPx()
                )
            }
            listOf(0.22f, 0.515f, 0.675f, 0.86f).forEach { y ->
                drawLine(
                    Color.White, position(0.24f, y), position(0.77f, y),
                    strokeWidth = 7.dp.toPx()
                )
            }

            if (markerPositions.isNotEmpty()) {
                val first = markerPositions.first()
                val route = Path().apply {
                    moveTo(w * 0.18f, h * 0.88f)
                    lineTo(w * 0.235f, h * 0.88f)
                    lineTo(w * 0.235f, h * first.y)
                    lineTo(w * first.x, h * first.y)
                    markerPositions.drop(1).forEachIndexed { index, point ->
                        val previous = markerPositions[index]
                        lineTo(w * point.x, h * previous.y)
                        lineTo(w * point.x, h * point.y)
                    }
                }
                drawPath(route, Color.White, style = Stroke(width = 7.dp.toPx()))
                drawPath(route, ResultGreen, style = Stroke(width = 4.dp.toPx()))

                val origin = position(0.18f, 0.88f)
                drawCircle(ResultGreen.copy(alpha = 0.18f), 12.dp.toPx(), origin)
                drawCircle(Color.White, 6.dp.toPx(), origin)
                drawCircle(ResultGreen, 3.dp.toPx(), origin)
            }
        }

        Text(
            stringResource(R.string.itinerary_map_hofuf),
            modifier = Modifier.padding(start = 18.dp, top = 22.dp),
            color = ResultMuted,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            stringResource(R.string.itinerary_map_koot),
            modifier = Modifier.offset(x = mapWidth * 0.05f, y = mapHeight * 0.36f),
            color = ResultMuted,
            fontSize = 10.sp
        )
        Text(
            stringResource(R.string.itinerary_map_gardens),
            modifier = Modifier.offset(x = mapWidth * 0.80f, y = mapHeight * 0.30f),
            color = ResultGreen,
            fontSize = 9.sp
        )
        Text(
            stringResource(R.string.itinerary_map_road),
            modifier = Modifier.offset(x = mapWidth * 0.26f, y = mapHeight * 0.70f),
            color = ResultMuted,
            fontSize = 10.sp
        )

        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
                .size(40.dp)
                .background(Color.White, RoundedCornerShape(12.dp)),
            contentAlignment = Alignment.Center
        ) {
            ResultIcon("target", Modifier.size(23.dp))
        }

        markerPositions.forEachIndexed { index, position ->
            Box(
                modifier = Modifier
                    .offset(
                        x = mapWidth * position.x - 15.dp,
                        y = mapHeight * position.y - 15.dp
                    )
                    .size(30.dp)
                    .background(Color.White, CircleShape)
                    .padding(2.dp)
                    .background(ResultGreen, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    (index + 1).toString(),
                    color = Color.White,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Surface(
                modifier = Modifier.offset(
                    x = (mapWidth * position.x - 46.dp)
                        .coerceIn(4.dp, (mapWidth - 108.dp).coerceAtLeast(4.dp)),
                    y = mapHeight * position.y + 18.dp
                ),
                shape = RoundedCornerShape(4.dp),
                color = Color.White
            ) {
                Text(
                    stringResource(stops[index].mapLabelId),
                    modifier = Modifier.padding(horizontal = 5.dp, vertical = 3.dp),
                    fontSize = 9.sp,
                    color = ResultText
                )
            }
        }

        Text(
            stringResource(R.string.itinerary_map_scale),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 14.dp, bottom = 8.dp),
            fontSize = 9.sp,
            color = ResultMuted
        )
    }
}

@Composable
private fun ResultIcon(
    name: String,
    modifier: Modifier = Modifier,
    tint: Color = ResultGreen
) {
    Canvas(modifier) {
        val scale = size.minDimension / 24f
        val stroke = 1.7f * scale

        fun point(x: Float, y: Float) = Offset(x * scale, y * scale)

        fun line(x1: Float, y1: Float, x2: Float, y2: Float) {
            drawLine(
                color = tint,
                start = point(x1, y1),
                end = point(x2, y2),
                strokeWidth = stroke,
                cap = StrokeCap.Round
            )
        }

        fun circle(x: Float, y: Float, radius: Float) {
            drawCircle(
                color = tint,
                radius = radius * scale,
                center = point(x, y),
                style = Stroke(stroke)
            )
        }

        fun path(block: Path.() -> Unit) {
            val result = Path().apply(block)
            val matrix = androidx.compose.ui.graphics.Matrix()
            matrix.scale(scale, scale)
            result.transform(matrix)
            drawPath(result, tint, style = Stroke(width = stroke, cap = StrokeCap.Round))
        }

        when (name) {
            "back" -> {
                line(21f, 12f, 3f, 12f)
                line(3f, 12f, 10f, 5f)
                line(3f, 12f, 10f, 19f)
            }
            "edit" -> {
                path {
                    moveTo(3f, 21f)
                    lineTo(5f, 14f)
                    lineTo(17f, 2f)
                    quadraticTo(19f, 0f, 22f, 4f)
                    lineTo(9f, 18f)
                    close()
                }
                line(15f, 4f, 20f, 9f)
            }
            "refresh" -> {
                path {
                    moveTo(20f, 9f)
                    cubicTo(18f, 0f, 4f, 1f, 3f, 10f)
                    moveTo(4f, 15f)
                    cubicTo(7f, 24f, 21f, 22f, 21f, 13f)
                }
                line(20f, 3f, 20f, 9f)
                line(20f, 9f, 14f, 9f)
                line(4f, 21f, 4f, 15f)
                line(4f, 15f, 10f, 15f)
            }
            "save" -> path {
                moveTo(5f, 22f)
                lineTo(5f, 4f)
                quadraticTo(5f, 2f, 7f, 2f)
                lineTo(17f, 2f)
                quadraticTo(19f, 2f, 19f, 4f)
                lineTo(19f, 22f)
                lineTo(12f, 17f)
                close()
            }
            "send" -> path {
                moveTo(2f, 10f)
                lineTo(23f, 1f)
                lineTo(14f, 23f)
                lineTo(11f, 13f)
                close()
                moveTo(11f, 13f)
                lineTo(23f, 1f)
            }
            "pin" -> {
                path {
                    moveTo(12f, 23f)
                    cubicTo(-4f, 9f, 5f, 1f, 12f, 1f)
                    cubicTo(19f, 1f, 28f, 9f, 12f, 23f)
                    close()
                }
                circle(12f, 9f, 3f)
            }
            "target" -> {
                circle(12f, 12f, 8f)
                circle(12f, 12f, 3f)
                line(12f, 1f, 12f, 5f)
                line(12f, 19f, 12f, 23f)
                line(1f, 12f, 5f, 12f)
                line(19f, 12f, 23f, 12f)
            }
            "info" -> {
                circle(12f, 12f, 10f)
                line(12f, 11f, 12f, 17f)
                drawCircle(tint, scale, point(12f, 7f))
            }
            "coffee" -> {
                path {
                    moveTo(4f, 7f)
                    lineTo(18f, 7f)
                    lineTo(18f, 16f)
                    quadraticTo(18f, 21f, 13f, 21f)
                    lineTo(9f, 21f)
                    quadraticTo(4f, 21f, 4f, 16f)
                    close()
                    moveTo(18f, 9f)
                    cubicTo(25f, 7f, 25f, 17f, 18f, 15f)
                }
                line(6f, 2f, 6f, 4f)
                line(10f, 2f, 10f, 4f)
                line(14f, 2f, 14f, 4f)
            }
            "walk" -> {
                drawOval(
                    color = tint, topLeft = point(3f, 2f),
                    size = Size(5f * scale, 10f * scale), style = Stroke(stroke)
                )
                drawOval(
                    color = tint, topLeft = point(14f, 7f),
                    size = Size(5f * scale, 10f * scale), style = Stroke(stroke)
                )
                line(5f, 15f, 5f, 19f)
                line(16f, 20f, 16f, 23f)
            }
        }
    }
}

@Composable
private fun itineraryTime(totalMinutes: Int): String {
    val normalized = Math.floorMod(totalMinutes, 1440)
    val time = String.format(Locale.US, "%02d:%02d", normalized / 60, normalized % 60)
    val days = Math.floorDiv(totalMinutes, 1440)
    return if (days > 0) {
        pluralStringResource(R.plurals.itinerary_time_next_day, days, time, days)
    } else {
        time
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun ItineraryResultScreenPreview() {
    ProjectmobileappTheme {
        var selectedTab by remember { mutableStateOf(0) }
        var generation by remember { mutableStateOf(0) }

        ItineraryResultScreen(
            onBack = {},
            onEditPlan = {},
            selectedTab = selectedTab,
            generation = generation,
            onTabChanged = { selectedTab = it },
            onRegenerate = { generation += 1 }
        )
    }
}