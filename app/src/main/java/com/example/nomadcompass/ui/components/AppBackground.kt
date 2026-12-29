package com.example.nomadcompass.ui.components

import android.app.ActivityManager
import android.content.Context
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.size.Size
import com.example.nomadcompass.R
import com.example.nomadcompass.ui.theme.LocalAppBackground
import java.io.File

/**
 * Global App Background with user-customizable wallpaper and real-time blur effect.
 * Defaults to the iconic Ferris Wheel night photograph with customizable blurriness.
 */
@Composable
fun AppBackground(
    bgPhotoUri: String? = LocalAppBackground.current.bgPhotoUri,
    blurRadius: Float = LocalAppBackground.current.bgBlurRadius,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val canBlur = remember(context) {
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !(am?.isLowRamDevice ?: false)
    }
    val bgFile = remember(bgPhotoUri) {
        if (!bgPhotoUri.isNullOrBlank()) {
            File(bgPhotoUri).takeIf { it.exists() }
        } else null
    }
    val effectiveBlur = if (canBlur) blurRadius.coerceIn(0f, 60f) else 0f

    val gradientBrush = remember(canBlur) {
        val extraScrim = if (canBlur) 0f else 0.15f
        Brush.verticalGradient(
            colors = listOf(
                Color(0xFF091612).copy(alpha = 0.55f + extraScrim),
                Color(0xFF0E1E19).copy(alpha = 0.65f + extraScrim),
                Color(0xFF07120E).copy(alpha = 0.75f + extraScrim)
            )
        )
    }

    Box(modifier = modifier.fillMaxSize()) {
        // Blurred Background Wallpaper with GPU layer caching
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    clip = true
                    compositingStrategy = CompositingStrategy.Offscreen
                }
        ) {
            val imageModifier = Modifier
                .fillMaxSize()
                .then(
                    if (effectiveBlur > 0f) Modifier.blur(effectiveBlur.dp)
                    else Modifier
                )

            if (bgFile != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(bgFile)
                        .size(Size(1080, 1920))
                        .build(),
                    contentDescription = "App Background",
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.app_default_bg),
                    contentDescription = "Default App Background",
                    contentScale = ContentScale.Crop,
                    modifier = imageModifier
                )
            }

            // Deep emerald & slate darkening scrim overlay for contrast & readability
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(brush = gradientBrush)
            )
        }

        // Foreground App Screen Content
        content()
    }
}
