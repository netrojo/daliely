package com.daliely.touristguide.presentation.splash

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.daliely.touristguide.R
import com.daliely.touristguide.presentation.theme.DalielySpacing
import com.daliely.touristguide.presentation.theme.DalielyTheme
import com.daliely.touristguide.presentation.theme.rememberPrefersReducedMotion
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    val reducedMotion = rememberPrefersReducedMotion()
    val scale by animateFloatAsState(
        targetValue = if (visible || reducedMotion) 1f else 0.92f,
        animationSpec = if (reducedMotion) snap<Float>() else tween(450),
        label = "splashScale"
    )

    LaunchedEffect(Unit) {
        visible = true
        delay(900)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DalielyTheme.colors.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            Surface(
                shape = androidx.compose.foundation.shape.CircleShape,
                color = DalielyTheme.colors.accent,
                modifier = Modifier.size(88.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        Icons.Filled.Explore,
                        contentDescription = null,
                        tint = DalielyTheme.colors.onAccent,
                        modifier = Modifier.size(44.dp)
                    )
                }
            }
            Spacer(Modifier.height(DalielySpacing.Lg))
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                color = DalielyTheme.colors.onPrimary,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(Modifier.height(DalielySpacing.Xs))
            Text(
                text = stringResource(R.string.tagline),
                style = MaterialTheme.typography.bodyLarge,
                color = DalielyTheme.colors.onPrimary.copy(alpha = 0.84f)
            )
        }
    }
}
