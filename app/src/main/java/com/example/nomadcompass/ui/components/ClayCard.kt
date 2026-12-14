package com.example.nomadcompass.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import android.os.Build
import android.view.WindowManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.window.DialogWindowProvider
import com.example.nomadcompass.ui.theme.GlassCardBackground
import com.example.nomadcompass.ui.theme.GlassCardBorder
import com.example.nomadcompass.ui.theme.LocalThemeController
import com.example.nomadcompass.ui.theme.SurfaceContainer

/**
 * A composable that renders a modern frosted glassmorphic card:
 * - Standard dark translucent glass background: rgba(18, 18, 18, 0.5)
 * - Standard translucent glass border: rgba(255, 255, 255, 0.1)
 * - Vertical frosted glass specular gradient sheen
 * - Omni-directional ambient & spot drop shadows
 * - Top-edge specular light highlight reflection
 */
@Composable
fun ClayCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    backgroundColor: Color = GlassCardBackground,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val isDark = LocalThemeController.current.isDarkMode
    val shape = remember(cornerRadius) { RoundedCornerShape(cornerRadius) }

    val surfaceContainer = SurfaceContainer
    val effectiveBg = remember(backgroundColor, surfaceContainer, isDark) {
        if (backgroundColor == GlassCardBackground || backgroundColor == surfaceContainer) {
            Color(0x80121212)
        } else if (backgroundColor.alpha == 1f) {
            backgroundColor.copy(alpha = 0.50f)
        } else {
            backgroundColor
        }
    }

    val ambientShadow = remember { Color.Black.copy(alpha = 0.40f) }
    val spotShadow = remember { Color.Black.copy(alpha = 0.50f) }

    val borderBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                GlassCardBorder,
                GlassCardBorder,
            )
        )
    }

    val frostedSheenBrush = remember {
        Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.08f),
                Color.White.copy(alpha = 0.02f),
                Color.Transparent,
            )
        )
    }

    val topHighlightBrush = remember {
        Brush.horizontalGradient(
            colors = listOf(
                Color.Transparent,
                Color.White.copy(alpha = 0.25f),
                Color.Transparent,
            )
        )
    }

    Box(
        modifier = modifier
            .then(
                if (onClick != null) {
                    Modifier.bounceClick(scaleDown = 0.98f, onClick = onClick)
                } else {
                    Modifier
                }
            )
            .clayShadow(
                cornerRadius = cornerRadius,
                ambientShadowColor = ambientShadow,
                spotShadowColor = spotShadow,
                blurRadius = 14.dp,
            )
            .clip(shape)
            .background(effectiveBg, shape)
            .background(brush = frostedSheenBrush, shape = shape)
            .border(width = 1.dp, brush = borderBrush, shape = shape)
            .drawBehind {
                // Subtle frosted top-edge specular light highlight reflection
                drawRect(
                    brush = topHighlightBrush,
                    size = size.copy(height = 1.5.dp.toPx()),
                )
            },
        content = content,
    )
}

/**
 * Semantic alias for ClayCard with Frosted Glassmorphism aesthetics.
 */
@Composable
fun FrostedGlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    backgroundColor: Color = GlassCardBackground,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) = ClayCard(
    modifier = modifier,
    cornerRadius = cornerRadius,
    backgroundColor = backgroundColor,
    onClick = onClick,
    content = content,
)

/**
 * Semantic alias for ClayCard.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp,
    backgroundColor: Color = GlassCardBackground,
    onClick: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit,
) = ClayCard(
    modifier = modifier,
    cornerRadius = cornerRadius,
    backgroundColor = backgroundColor,
    onClick = onClick,
    content = content,
)

/**
 * Hardware-accelerated GPU 360-degree omni-directional shadow modifier running on Android RenderThread.
 * Emits strong ambient shadow on all sides and directional spot shadow to make elements pop out.
 */
fun Modifier.clayShadow(
    cornerRadius: Dp = 24.dp,
    ambientShadowColor: Color = Color.Black.copy(alpha = 0.5f),
    spotShadowColor: Color = Color.Black.copy(alpha = 0.6f),
    blurRadius: Dp = 14.dp,
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this.graphicsLayer {
        val elevationPx = blurRadius.toPx()
        if (elevationPx > 0f) {
            this.shadowElevation = elevationPx
            this.shape = shape
            this.clip = false
            this.ambientShadowColor = ambientShadowColor
            this.spotShadowColor = spotShadowColor
        }
    }
}

/**
 * Enables native OS window background blur behind dialogs on Android 12+ (API 31+).
 */
@Composable
fun DialogBlurBehind(blurRadius: Int = 32) {
    val view = LocalView.current
    DisposableEffect(view, blurRadius) {
        val window = (view.parent as? DialogWindowProvider)?.window
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND)
            window?.attributes = window?.attributes?.apply {
                blurBehindRadius = blurRadius
            }
        }
        onDispose {}
    }
}

/**
 * Frosted glass popup dialog with specular gradient sheen, ambient/spot shadows, and translucent glass backdrop.
 */
@Composable
fun FrostedGlassDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 28.dp,
    backgroundColor: Color = GlassCardBackground,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
    content: @Composable BoxScope.() -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = properties,
    ) {
        DialogBlurBehind(blurRadius = 32)

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.40f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onDismissRequest
                ),
            contentAlignment = Alignment.Center
        ) {
            val cardModifier = if (modifier == Modifier) {
                Modifier
                    .fillMaxWidth(0.92f)
                    .wrapContentHeight()
            } else {
                modifier
            }
            var isDialogVisible by remember { mutableStateOf(false) }
            LaunchedEffect(Unit) {
                isDialogVisible = true
            }

            AnimatedVisibility(
                visible = isDialogVisible,
                enter = fadeIn(tween(180, easing = FastOutSlowInEasing)) + scaleIn(initialScale = 0.92f, animationSpec = tween(180, easing = FastOutSlowInEasing)),
                exit = fadeOut(tween(140, easing = FastOutSlowInEasing)) + scaleOut(targetScale = 0.95f, animationSpec = tween(140, easing = FastOutSlowInEasing))
            ) {
                ClayCard(
                    modifier = cardModifier
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = {}
                        ),
                    cornerRadius = cornerRadius,
                    backgroundColor = backgroundColor,
                    content = content,
                )
            }
        }
    }
}

/**
 * Frosted glass popup alert dialog that replaces standard opaque AlertDialog with modern glassmorphism.
 */
@Composable
fun FrostedGlassAlertDialog(
    onDismissRequest: () -> Unit,
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: @Composable (() -> Unit)? = null,
    icon: @Composable (() -> Unit)? = null,
    title: @Composable (() -> Unit)? = null,
    text: @Composable (() -> Unit)? = null,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(28.dp),
    containerColor: Color = GlassCardBackground,
    tonalElevation: Dp = 0.dp,
    properties: DialogProperties = DialogProperties(usePlatformDefaultWidth = false),
) {
    FrostedGlassDialog(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        cornerRadius = 28.dp,
        backgroundColor = containerColor,
        properties = properties,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (icon != null) {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    icon()
                }
            }
            if (title != null) {
                title()
            }
            if (text != null) {
                text()
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (dismissButton != null) {
                    dismissButton()
                    Spacer(modifier = Modifier.width(8.dp))
                }
                confirmButton()
            }
        }
    }
}

/**
 * Reusable frosted dark glass empty state card with unDraw-style illustration,
 * title, subtitle, optional Cyan-to-Emerald primary CTA, and optional footer slot.
 */
@Composable
fun GlassEmptyStateCard(
    @DrawableRes illustrationRes: Int,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    buttonText: String? = null,
    onButtonClick: (() -> Unit)? = null,
    footerContent: (@Composable ColumnScope.() -> Unit)? = null,
) {
    val cardShape = RoundedCornerShape(20.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clayShadow(
                cornerRadius = 20.dp,
                ambientShadowColor = Color.Black.copy(alpha = 0.35f),
                spotShadowColor = Color.Black.copy(alpha = 0.45f),
                blurRadius = 24.dp
            )
            .clip(cardShape)
            .background(Color(0xFF0B121D).copy(alpha = 0.85f))
            .border(1.dp, Color(0x1AFFFFFF), cardShape)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 14.sp,
                    lineHeight = 20.sp
                ),
                color = Color(0xFF94A3B8),
                textAlign = TextAlign.Center
            )
            if (buttonText != null && onButtonClick != null) {
                Spacer(modifier = Modifier.height(16.dp))
                GradientPrimaryButton(
                    onClick = onButtonClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text(
                        text = buttonText,
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            if (footerContent != null) {
                Spacer(modifier = Modifier.height(8.dp))
                footerContent()
            }
        }
    }
}

