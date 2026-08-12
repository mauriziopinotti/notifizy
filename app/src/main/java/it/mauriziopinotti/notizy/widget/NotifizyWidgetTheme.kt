package it.mauriziopinotti.notizy.widget

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.glance.GlanceTheme
import androidx.glance.material3.ColorProviders
import it.mauriziopinotti.notizy.ui.theme.*

object NotifizyWidgetTheme {
    val colors = ColorProviders(
        light = androidx.compose.material3.lightColorScheme(
            primary = Color.White,
            onPrimary = Color.Black,
            primaryContainer = PrimaryContainerLight,
            onPrimaryContainer = OnPrimaryContainerLight,
            secondary = Color(0xFFBBDEFB),
            onSecondary = OnSecondaryLight,
            secondaryContainer = SecondaryContainerLight,
            onSecondaryContainer = OnSecondaryContainerLight,
            tertiary = TertiaryLight,
            onTertiary = OnTertiaryLight,
            tertiaryContainer = TertiaryContainerLight,
            onTertiaryContainer = OnTertiaryContainerLight,
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFE0E0E0),
            surface = Color.Transparent,
            background = Color.Transparent
        ),
        dark = androidx.compose.material3.darkColorScheme(
            primary = Color.White,
            onPrimary = Color.Black,
            primaryContainer = PrimaryContainerDark,
            onPrimaryContainer = OnPrimaryContainerDark,
            secondary = Color(0xFFBBDEFB),
            onSecondary = OnSecondaryDark,
            secondaryContainer = SecondaryContainerDark,
            onSecondaryContainer = OnSecondaryContainerDark,
            tertiary = TertiaryDark,
            onTertiary = OnTertiaryDark,
            tertiaryContainer = TertiaryContainerDark,
            onTertiaryContainer = OnTertiaryContainerDark,
            onSurface = Color.White,
            onSurfaceVariant = Color(0xFFE0E0E0),
            surface = Color.Transparent,
            background = Color.Transparent
        )
    )
}

@Composable
fun NotifizyGlanceTheme(content: @Composable () -> Unit) {
    GlanceTheme(colors = NotifizyWidgetTheme.colors) {
        content()
    }
}
