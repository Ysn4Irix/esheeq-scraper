package com.esheeq.app.ui.util

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.esheeq.app.ui.theme.EsheeqTheme

val LocalIsTv = staticCompositionLocalOf { false }

/**
 * Returns true when running on Android TV / Google TV / Leanback devices.
 */
fun Context.isAndroidTv(): Boolean {
    val uiModeManager = getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val hasLeanback = packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    return isTvMode || hasLeanback
}

/**
 * Single-focus-stop clickable modifier with a crisp D-pad/keyboard focus ring and subtle scale.
 * Avoids double focus stops by driving focus visuals directly from [MutableInteractionSource].
 */
@Composable
fun Modifier.tvClickable(
    enabled: Boolean = true,
    shape: Shape = RoundedCornerShape(8.dp),
    backgroundColor: Color = Color.Transparent,
    focusedBackgroundColor: Color = backgroundColor,
    borderColor: Color = Color.Transparent,
    focusedBorderColor: Color = EsheeqTheme.colors.blue,
    borderWidth: Dp = if (borderColor == Color.Transparent) 0.dp else 1.dp,
    focusedBorderWidth: Dp = 2.5.dp,
    focusedScale: Float = 1.02f,
    onFocused: (() -> Unit)? = null,
    onClick: () -> Unit
): Modifier {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val currentOnFocused by rememberUpdatedState(onFocused)
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "tvFocusScale"
    )

    LaunchedEffect(isFocused) {
        if (isFocused) {
            currentOnFocused?.invoke()
        }
    }

    val activeBorderWidth = if (isFocused) focusedBorderWidth else borderWidth
    val activeBorderColor = if (isFocused) focusedBorderColor else borderColor

    return this
        .zIndex(if (isFocused) 1f else 0f)
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clip(shape)
        .background(if (isFocused) focusedBackgroundColor else backgroundColor)
        .then(
            if (activeBorderWidth > 0.dp && activeBorderColor != Color.Transparent) {
                Modifier.border(activeBorderWidth, activeBorderColor, shape)
            } else {
                Modifier
            }
        )
        .clickable(
            enabled = enabled,
            interactionSource = interactionSource,
            indication = ripple(color = focusedBorderColor),
            onClick = onClick
        )
}

/**
 * Accessible icon button with a clear D-pad focus ring for TV navigation.
 */
@Composable
fun TvIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    enabled: Boolean = true,
    shape: Shape = CircleShape,
    backgroundColor: Color = Color.Transparent,
    focusedBackgroundColor: Color = EsheeqTheme.colors.blueDim,
    borderColor: Color = Color.Transparent,
    focusedBorderColor: Color = EsheeqTheme.colors.blue,
    focusedScale: Float = 1.06f,
    onFocused: (() -> Unit)? = null,
    content: @Composable BoxScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val currentOnFocused by rememberUpdatedState(onFocused)
    val scale by animateFloatAsState(
        targetValue = if (isFocused) focusedScale else 1f,
        animationSpec = tween(durationMillis = 120),
        label = "tvIconScale"
    )

    LaunchedEffect(isFocused) {
        if (isFocused) {
            currentOnFocused?.invoke()
        }
    }

    val activeBorderWidth = if (isFocused) 2.dp else if (borderColor == Color.Transparent) 0.dp else 1.dp
    val activeBorderColor = if (isFocused) focusedBorderColor else borderColor

    Box(
        modifier = modifier
            .zIndex(if (isFocused) 1f else 0f)
            .size(size)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .background(if (isFocused) focusedBackgroundColor else backgroundColor)
            .then(
                if (activeBorderWidth > 0.dp && activeBorderColor != Color.Transparent) {
                    Modifier.border(activeBorderWidth, activeBorderColor, shape)
                } else {
                    Modifier
                }
            )
            .clickable(
                enabled = enabled,
                role = Role.Button,
                interactionSource = interactionSource,
                indication = ripple(bounded = true, color = focusedBorderColor),
                onClick = onClick
            ),
        contentAlignment = Alignment.Center,
        content = content
    )
}
