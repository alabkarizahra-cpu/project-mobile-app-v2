
package ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.project_mobile_app.R

private val Green = Color(0xFF176B50)
private val OnboardingDarkText = Color(0xFF25313B)
private val GrayText = Color(0xFF6E7890)
private val Beige = Color(0xFFF6F0E3)

@Composable
fun OnboardingScreen(
    onGetStarted: () -> Unit = {},
    onSkip: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
    ) {
        Spacer(Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.app_name),
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = Green
            )

            TextButton(onClick = onSkip) {
                Text(
                    text = stringResource(R.string.onboarding_skip),
                    color = GrayText
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        Text(
            text = stringResource(
                R.string.onboarding_discover_title
            ),
            fontSize = 22.sp,
            fontWeight = FontWeight.SemiBold,
            color = OnboardingDarkText,
            lineHeight = 29.sp
        )

        Spacer(Modifier.height(16.dp))

        Image(
            painter = painterResource(
                id = R.drawable.onboarding_destination
            ),
            contentDescription = stringResource(
                R.string.onboarding_image_description
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(185.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Beige),
            contentScale = ContentScale.Crop
        )

        Spacer(Modifier.height(22.dp))

        Text(
            text = stringResource(
                R.string.onboarding_heading
            ),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = OnboardingDarkText,
            lineHeight = 30.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = stringResource(R.string.onboarding_body),
            fontSize = 14.sp,
            color = GrayText,
            lineHeight = 21.sp
        )

        Spacer(Modifier.height(24.dp))

        FeatureItem(
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Explore,
                    contentDescription = null,
                    tint = Green
                )
            },
            title = stringResource(
                R.string.onboarding_feature_one_title
            ),
            description = stringResource(
                R.string.onboarding_feature_one_description
            )
        )

        Spacer(Modifier.height(18.dp))

        FeatureItem(
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Route,
                    contentDescription = null,
                    tint = Green
                )
            },
            title = stringResource(
                R.string.onboarding_feature_two_title
            ),
            description = stringResource(
                R.string.onboarding_feature_two_description
            )
        )

        Spacer(Modifier.height(18.dp))

        FeatureItem(
            icon = {
                Icon(
                    imageVector = Icons.Outlined.Groups,
                    contentDescription = null,
                    tint = Green
                )
            },
            title = stringResource(
                R.string.onboarding_feature_three_title
            ),
            description = stringResource(
                R.string.onboarding_feature_three_description
            )
        )

        Spacer(Modifier.height(30.dp))

        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Green
            )
        ) {
            Text(
                text = stringResource(
                    R.string.onboarding_get_started
                ),
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }

        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun FeatureItem(
    icon: @Composable () -> Unit,
    title: String,
    description: String
) {
    Row(verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier.size(30.dp),
            contentAlignment = Alignment.Center
        ) {
            icon()
        }

        Spacer(Modifier.width(12.dp))

        Column {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = OnboardingDarkText
            )

            Spacer(Modifier.height(3.dp))

            Text(
                text = description,
                fontSize = 12.sp,
                color = GrayText,
                lineHeight = 17.sp
            )
        }
    }
}
