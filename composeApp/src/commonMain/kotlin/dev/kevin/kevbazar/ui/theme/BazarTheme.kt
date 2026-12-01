package dev.kevin.kevbazar.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/** Thème du jeu : crème, encre brune, vert feuille pour agir ; Material 3 pour les composants système. */
@Composable
fun BazarTheme(content: @Composable () -> Unit) {
    val scheme =
        lightColorScheme(
            primary = BazarColors.Action,
            onPrimary = BazarColors.White,
            secondary = BazarColors.Gold,
            onSecondary = BazarColors.Ink,
            background = BazarColors.Cream,
            onBackground = BazarColors.Ink,
            surface = BazarColors.Paper,
            onSurface = BazarColors.Ink,
            surfaceVariant = BazarColors.CreamDeep,
            onSurfaceVariant = BazarColors.InkSoft,
            outline = BazarColors.Line,
            error = BazarColors.Danger,
        )
    MaterialTheme(colorScheme = scheme) {
        CompositionLocalProvider(LocalBazarTypography provides bazarTypography(), content = content)
    }
}

/** Accès court aux styles du jeu : `BazarTheme.type.title`. */
object BazarTheme {
    val type: BazarTypography
        @Composable @ReadOnlyComposable
        get() = LocalBazarTypography.current
}
