package com.allmonitor.app.ui

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.getValue
import android.graphics.BitmapFactory
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.runtime.SideEffect
import androidx.compose.material3.darkColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.io.File

/** Palet biru putih (terang) dan biru malam (gelap); semua teks utama lolos kontras 4.5:1. */
object MuseColors {
    // Warm, airy surfaces inspired by the commerce reference
    val CanvasBg: Color get() = if (ThemeState.dark) Color(0xFF0B1220) else Color(0xFFF5F8FF)
    val SurfaceWhite: Color get() = if (ThemeState.dark) Color(0xFF131C2E) else Color(0xFFFFFFFF)
    val SurfaceSoft: Color get() = if (ThemeState.dark) Color(0xFF1A253B) else Color(0xFFEFF4FF)
    val SurfaceMuted: Color get() = if (ThemeState.dark) Color(0xFF243352) else Color(0xFFDBE6FB)

    // Borders
    val BorderSubtle: Color get() = if (ThemeState.dark) Color(0xFF25324D) else Color(0xFFDCE6F8)
    val BorderStrong: Color get() = if (ThemeState.dark) Color(0xFF374869) else Color(0xFFBFD0F0)

    // Text hierarchy
    val TextPrimary: Color get() = if (ThemeState.dark) Color(0xFFEEF3FF) else Color(0xFF0B1F45)
    val TextSecondary: Color get() = if (ThemeState.dark) Color(0xFFB6C4E0) else Color(0xFF42557A)
    val TextMuted: Color get() = if (ThemeState.dark) Color(0xFF93A3C2) else Color(0xFF5A6B8C)

    // Warm orange product accent
    val Accent: Color get() = if (ThemeState.dark) Color(0xFF2F6FEB) else Color(0xFF1D4ED8)
    val AccentSoft: Color get() = if (ThemeState.dark) Color(0xFF1C2C52) else Color(0xFFE8F0FF)
    val AccentBorder: Color get() = if (ThemeState.dark) Color(0xFF34508C) else Color(0xFFBFD3FF)
    val AccentText: Color get() = if (ThemeState.dark) Color(0xFF9CC2FF) else Color(0xFF1E40AF)
    val InkOnAccent = Color(0xFFFFFFFF)

    // Obsidian bottom navigation bar
    val NavBarBg: Color get() = if (ThemeState.dark) Color(0xFF111A2B) else Color(0xFFFFFFFF)
    val NavIconActive: Color get() = if (ThemeState.dark) Color(0xFF7FB0FF) else Color(0xFF1D4ED8)
    val NavIconInactive: Color get() = if (ThemeState.dark) Color(0xFF8B9BBB) else Color(0xFF64748B)

    // Semantic status tokens
    val StatusLive = Color(0xFF189E68)
    val StatusLiveBg: Color get() = if (ThemeState.dark) Color(0xFF10301F) else Color(0xFFE6F7F0)
    val StatusLiveText: Color get() = if (ThemeState.dark) Color(0xFF6EE0AE) else Color(0xFF0E6E47)

    val StatusInfo = Color(0xFF2D7FF9)
    val StatusInfoBg: Color get() = if (ThemeState.dark) Color(0xFF132B4D) else Color(0xFFEAF2FF)
    val StatusInfoText: Color get() = if (ThemeState.dark) Color(0xFF9CC4FF) else Color(0xFF1657B8)

    val StatusDanger = Color(0xFFE03E59)
    val StatusDangerBg: Color get() = if (ThemeState.dark) Color(0xFF3A1720) else Color(0xFFFDECEF)
    val StatusDangerText: Color get() = if (ThemeState.dark) Color(0xFFFF9DAE) else Color(0xFFA31B33)

    // Chart capsule accents
    val BarViolet = Color(0xFF1E40AF)
    val BarBlue = Color(0xFF2563EB)
    val BarOlive = Color(0xFF3B82F6)
    val BarOchre = Color(0xFF60A5FA)
    val BarOrange = Color(0xFF1D4ED8)

    // Dark WebView workspace overlay tokens
    val ObsidianBg: Color get() = if (ThemeState.dark) Color(0xFF0B1220) else Color(0xFF1E3A8A)
    val SurfaceGlass: Color get() = if (ThemeState.dark) Color(0xFF111A2B) else Color(0xFF1D4ED8)
    val SurfaceElevated: Color get() = if (ThemeState.dark) Color(0xFF1A253B) else Color(0xFF1E40AF)
    val SurfaceHigh: Color get() = if (ThemeState.dark) Color(0xFF243352) else Color(0xFF1E3A8A)
    val WorkspaceBorder: Color get() = if (ThemeState.dark) Color(0xFF2C3B5C) else Color(0xFF3B6FE0)
    val WorkspaceTextPrimary = Color(0xFFFFFFFF)
    val WorkspaceTextSecondary = Color(0xFFDBEAFE)
    val WorkspaceTextMuted = Color(0xFFBFDBFE)
}

private fun museColorScheme(dark: Boolean) =
    (if (dark) darkColorScheme() else lightColorScheme()).copy(
    primary = MuseColors.Accent,
    onPrimary = Color.White,
    primaryContainer = MuseColors.AccentSoft,
    onPrimaryContainer = MuseColors.AccentText,
    secondary = MuseColors.StatusLive,
    onSecondary = Color.White,
    background = MuseColors.CanvasBg,
    onBackground = MuseColors.TextPrimary,
    surface = MuseColors.SurfaceWhite,
    onSurface = MuseColors.TextPrimary,
    surfaceVariant = MuseColors.SurfaceSoft,
    onSurfaceVariant = MuseColors.TextSecondary,
    outline = MuseColors.BorderStrong,
    outlineVariant = MuseColors.BorderSubtle,
    secondaryContainer = MuseColors.AccentSoft,
    onSecondaryContainer = MuseColors.AccentText,
    surfaceContainerHighest = MuseColors.SurfaceMuted,
    error = MuseColors.StatusDanger,
    onError = Color.White
)

val MuseTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 34.sp,
        lineHeight = 38.sp,
        letterSpacing = (-1.0).sp,
        fontFeatureSettings = "tnum"
    ),
    headlineSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 27.sp,
        letterSpacing = (-0.5).sp
    ),
    titleMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontFeatureSettings = "tnum"
    ),
    titleSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontFeatureSettings = "tnum"
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        fontFeatureSettings = "tnum"
    ),
    labelLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontFeatureSettings = "tnum"
    )
)

@Composable
fun MuseVaultTheme(
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val dark = ThemeState.resolve(systemDark)
    SideEffect { ThemeState.dark = dark }
    MaterialTheme(
        colorScheme = museColorScheme(dark),
        typography = MuseTypography,
        content = content
    )
}

@Composable
fun MonitorCanvasBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MuseColors.CanvasBg),
        content = content
    )
}

@Composable
fun EditorialCard(
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(22.dp),
    containerColor: Color = MuseColors.SurfaceWhite,
    borderColor: Color = MuseColors.BorderSubtle,
    borderWidth: Dp = 1.dp,
    shadowElevation: Dp = 0.dp,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    if (onClick != null) {
        val interaction = remember { MutableInteractionSource() }
        val pressed by interaction.collectIsPressedAsState()
        val pressScale by animateFloatAsState(
            targetValue = if (pressed) 0.97f else 1f,
            animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
            label = "card_press"
        )
        Surface(
            onClick = onClick,
            interactionSource = interaction,
            modifier = modifier.graphicsLayer {
                scaleX = pressScale
                scaleY = pressScale
            },
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = shadowElevation,
            content = content
        )
    } else {
        Surface(
            modifier = modifier,
            shape = shape,
            color = containerColor,
            border = BorderStroke(borderWidth, borderColor),
            shadowElevation = shadowElevation,
            content = content
        )
    }
}

fun avatarPresetVector(preset: AvatarIconPreset): ImageVector? = when (preset) {
    AvatarIconPreset.INITIALS -> null
    AvatarIconPreset.PERSON -> Icons.Rounded.Person
    AvatarIconPreset.HEADPHONES -> Icons.Rounded.Headphones
    AvatarIconPreset.WORK -> Icons.Rounded.WorkOutline
    AvatarIconPreset.CODE -> Icons.Rounded.Code
    AvatarIconPreset.FACE -> Icons.Rounded.Face
    AvatarIconPreset.BOLT -> Icons.Rounded.Bolt
}

@Composable
fun AccountAvatar(
    account: MuseAccount,
    size: Dp = 46.dp,
    showLiveDot: Boolean = false,
    modifier: Modifier = Modifier
) {
    val bitmap = remember(account.avatarPath) {
        account.avatarPath?.takeIf { File(it).exists() }?.let { path ->
            runCatching { BitmapFactory.decodeFile(path)?.asImageBitmap() }.getOrNull()
        }
    }
    val iconVector = avatarPresetVector(AvatarIconPreset.fromId(account.avatarIconId))

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(
                bitmap = bitmap,
                contentDescription = "Avatar ${account.label}",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .border(1.5.dp, account.accentColor.copy(alpha = 0.45f), CircleShape)
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(account.accentColor.copy(alpha = 0.14f))
                    .border(1.dp, account.accentColor.copy(alpha = 0.30f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (iconVector != null) {
                    Icon(
                        imageVector = iconVector,
                        contentDescription = "Avatar ${account.label}",
                        tint = account.accentColor,
                        modifier = Modifier.size(size * 0.48f)
                    )
                } else {
                    Text(
                        text = account.initials,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = (size.value * 0.33f).sp
                        ),
                        color = account.accentColor
                    )
                }
            }
        }

        if (showLiveDot) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .size(13.dp)
                    .clip(CircleShape)
                    .background(MuseColors.SurfaceWhite)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(MuseColors.StatusLive)
            )
        }
    }
}
