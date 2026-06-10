package com.bioauth.companion.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bioauth.companion.R
import com.bioauth.companion.ui.theme.BioCyan
import com.bioauth.companion.ui.theme.BioDark
import com.bioauth.companion.ui.theme.BioGreen
import com.bioauth.companion.ui.theme.BioMuted
import kotlinx.coroutines.delay

@Composable
fun IntroScreen(
    onFinished: () -> Unit
) {
    val fullText = "BioAuth"
    var started by remember { mutableStateOf(false) }
    var visibleCount by remember { mutableIntStateOf(0) }
    var cursorVisible by remember { mutableStateOf(true) }

    val logoScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.82f,
        animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
        label = "introLogoScale"
    )
    val logoAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(durationMillis = 620, easing = FastOutSlowInEasing),
        label = "introLogoAlpha"
    )
    val textAlpha by animateFloatAsState(
        targetValue = if (visibleCount > 0) 1f else 0f,
        animationSpec = tween(durationMillis = 250),
        label = "introTextAlpha"
    )

    LaunchedEffect(Unit) {
        started = true
        delay(360)
        for (index in 1..fullText.length) {
            visibleCount = index
            delay(105)
        }
        delay(850)
        onFinished()
    }

    LaunchedEffect(Unit) {
        while (true) {
            cursorVisible = !cursorVisible
            delay(360)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF071827),
                        BioDark,
                        Color(0xFF061407)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bioauth_logo),
                contentDescription = "BioAuth logo",
                modifier = Modifier
                    .size(158.dp)
                    .scale(logoScale)
                    .alpha(logoAlpha)
                    .clip(RoundedCornerShape(32.dp)),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(26.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.alpha(textAlpha)
            ) {
                BioAuthTypewriterText(visibleText = fullText.take(visibleCount))
                Text(
                    text = if (cursorVisible && visibleCount < fullText.length) "|" else " ",
                    color = BioCyan,
                    fontSize = 42.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Read-only security status companion",
                color = BioMuted,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.alpha(logoAlpha)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Local Desktop API · QR pairing · No raw biometrics",
                color = BioCyan,
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.alpha(logoAlpha)
            )
        }
    }
}

@Composable
private fun BioAuthTypewriterText(visibleText: String) {
    Text(
        text = buildAnnotatedString {
            val bioPart = visibleText.take(3)
            val authPart = if (visibleText.length > 3) visibleText.drop(3) else ""
            withStyle(
                SpanStyle(
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append(bioPart)
            }
            withStyle(
                SpanStyle(
                    color = BioGreen,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append(authPart)
            }
        },
        fontSize = 42.sp,
        letterSpacing = 0.4.sp
    )
}
