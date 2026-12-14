package gg.techinfo.p56.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import gg.techinfo.p56.data.Role
import gg.techinfo.p56.util.decodeBase64ToBitmap

/** Photo ronde d'un profil. Si pas de photo (ou photo invalide) : icône "personne" par défaut. */
@Composable
fun PhotoProfil(photoBase64: String, taille: Dp, modifier: Modifier = Modifier) {
    // remember(photoBase64) : on décode UNE fois, pas à chaque recomposition
    val bitmap = remember(photoBase64) { decodeBase64ToBitmap(photoBase64) }
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Photo de profil",
            contentScale = ContentScale.Crop,
            modifier = modifier.size(taille).clip(CircleShape)
        )
    } else {
        Box(
            modifier = modifier
                .size(taille)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Aucune photo",
                modifier = Modifier.size(taille / 2),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

/** Petite étiquette colorée selon le rôle. */
@Composable
fun EtiquetteRole(role: Role) {
    val couleurs = MaterialTheme.colorScheme
    val (fond, texte) = when (role) {
        Role.DEBUTANT -> couleurs.secondaryContainer to couleurs.onSecondaryContainer
        Role.EXPERT -> couleurs.tertiaryContainer to couleurs.onTertiaryContainer
        Role.CHAMPION -> couleurs.primaryContainer to couleurs.onPrimaryContainer
    }
    Surface(color = fond, contentColor = texte, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = role.libelle,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
