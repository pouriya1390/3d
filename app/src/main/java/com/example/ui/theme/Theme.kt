package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val SeismoDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = DeepSpaceNavy,
    primaryContainer = DeepCyanContainer,
    onPrimaryContainer = IceBlue,
    secondary = MagmaOrange,
    onSecondary = DeepSpaceNavy,
    secondaryContainer = DeepMagmaContainer,
    onSecondaryContainer = WarningAmber,
    tertiary = WarningAmber,
    onTertiary = DeepSpaceNavy,
    tertiaryContainer = DeepAmberContainer,
    onTertiaryContainer = InnerCoreGold,
    background = DeepSpaceNavy,
    onBackground = SoftWhite,
    surface = MidnightBlue,
    onSurface = SoftWhite,
    surfaceVariant = PanelNavy,
    onSurfaceVariant = SecondaryText,
    surfaceContainerLowest = VoidAbyss,
    surfaceContainerLow = DeepSpaceNavy,
    surfaceContainer = MidnightBlue,
    surfaceContainerHigh = PanelNavy,
    surfaceContainerHighest = ElevatedSlate,
    outline = HairlineCyan,
    outlineVariant = HairlineSubtle,
    error = ErrorCoral,
    onError = DeepSpaceNavy,
)

val SeismoShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(22.dp),
)

@Composable
fun Seismo3DTheme(
    forceRtl: Boolean = true,
    content: @Composable () -> Unit,
) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = false
            insetsController.isAppearanceLightNavigationBars = false
        }
    }

    val layoutDir = if (forceRtl) LayoutDirection.Rtl else LayoutDirection.Ltr
    CompositionLocalProvider(LocalLayoutDirection provides layoutDir) {
        MaterialTheme(
            colorScheme = SeismoDarkColorScheme,
            typography = SeismoTypography,
            shapes = SeismoShapes,
            content = content,
        )
    }
}
