package ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val LocalLensGreen = Color(0xFF0E7654)
private val InactiveGray = Color.Gray

@Composable
fun CommunityBottomBar(
    onHomeClick: () -> Unit,
    onExploreClick: () -> Unit,
    onMapClick: () -> Unit,
    onCommunitiesClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val items = listOf(
        BottomNavItem("Home", Icons.Outlined.Home, onHomeClick),
        BottomNavItem("Explore", Icons.Outlined.Explore, onExploreClick),
        BottomNavItem("Map", Icons.Outlined.Map, onMapClick),
        BottomNavItem("Communities", Icons.Outlined.Groups, onCommunitiesClick),
        BottomNavItem("Profile", Icons.Outlined.Person, onProfileClick)
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEachIndexed { index, item ->
            val selected = index == 3
            val color = if (selected) LocalLensGreen else InactiveGray

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable { item.onClick() }
                    .padding(vertical = 4.dp)
            ) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )

                Text(
                    text = item.label,
                    color = color,
                    fontSize = 11.sp
                )
            }
        }
    }
}

private data class BottomNavItem(
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)
