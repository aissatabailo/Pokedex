package gg.techinfo.p56.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Schéma de couleurs CLAIR : on associe nos couleurs aux "rôles" Material 3
private val SchemaClair = lightColorScheme(
    primary = RougePrimaire, onPrimary = SurRougePrimaire,
    primaryContainer = RougeConteneur, onPrimaryContainer = SurRougeConteneur,
    secondary = BleuSecondaire, onSecondary = SurBleu,
    secondaryContainer = BleuConteneur, onSecondaryContainer = SurBleuConteneur,
    tertiary = AmbreTertiaire, onTertiary = SurAmbre,
    tertiaryContainer = AmbreConteneur, onTertiaryContainer = SurAmbreConteneur,
    background = FondClair, onBackground = SurFondClair,
    surface = FondClair, onSurface = SurFondClair,
    surfaceVariant = VarianteClaire, onSurfaceVariant = SurVarianteClaire
)

// Schéma de couleurs SOMBRE
private val SchemaSombre = darkColorScheme(
    primary = RougePrimaireSombre, onPrimary = SurRougePrimaireSombre,
    primaryContainer = RougeConteneurSombre, onPrimaryContainer = SurRougeConteneurSombre,
    secondary = BleuSecondaireSombre, onSecondary = SurBleuSombre,
    secondaryContainer = BleuConteneurSombre, onSecondaryContainer = SurBleuConteneurSombre,
    tertiary = AmbreSombre, onTertiary = SurAmbreSombre,
    tertiaryContainer = AmbreConteneurSombre, onTertiaryContainer = SurAmbreConteneurSombre,
    background = FondSombre, onBackground = SurFondSombre,
    surface = FondSombre, onSurface = SurFondSombre,
    surfaceVariant = VarianteSombre, onSurfaceVariant = SurVarianteSombre
)

/**
 * Thème de l'application (palette Pokédex : rouge, bleu, ambre). Toute l'interface est enveloppée dans P56Theme { ... }.
 * NOTE : on a retiré les "couleurs dynamiques" du modèle par défaut,
 * sinon le téléphone remplacerait NOS couleurs par celles du fond d'écran.
 */
@Composable
fun P56Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) SchemaSombre else SchemaClair,
        typography = Typography,
        content = content
    )
}
