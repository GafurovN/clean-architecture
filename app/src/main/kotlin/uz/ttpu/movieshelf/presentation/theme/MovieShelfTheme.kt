package uz.ttpu.movieshelf.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF8A382C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDAD1),
    onPrimaryContainer = Color(0xFF371008),
    surface = Color(0xFFFFF8F5),
    onSurface = Color(0xFF241916),
    surfaceVariant = Color(0xFFF4DED7),
    onSurfaceVariant = Color(0xFF55433E),
    outlineVariant = Color(0xFFE3CDC5),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFFB4A4),
    onPrimary = Color(0xFF561F15),
    primaryContainer = Color(0xFF713226),
    onPrimaryContainer = Color(0xFFFFDAD1),
    surface = Color(0xFF1D1412),
    onSurface = Color(0xFFF4E6E1),
    surfaceVariant = Color(0xFF45332E),
    onSurfaceVariant = Color(0xFFDFC2B9),
    outlineVariant = Color(0xFF594540),
)

@Composable
fun MovieShelfTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = if (isSystemInDarkTheme()) DarkColors else LightColors, content = content)
}
