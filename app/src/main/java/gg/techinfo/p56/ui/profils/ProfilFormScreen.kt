package gg.techinfo.p56.ui.profils

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import gg.techinfo.p56.data.Role
import gg.techinfo.p56.ui.components.PhotoProfil
import gg.techinfo.p56.util.encodeJpegToBase64

@Composable
fun ProfilFormScreen(viewModel: ProfilFormViewModel, onTermine: () -> Unit) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()

    // Lance l'appareil photo et reçoit une miniature (Bitmap). Aucune permission nécessaire.
    val camera = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) viewModel.changerPhoto(encodeJpegToBase64(bitmap))
    }

    ProfilFormContent(
        etat = etat,
        onNomChange = viewModel::changerNom,
        onRoleChange = viewModel::changerRole,
        onPrendrePhoto = { camera.launch(null) },
        onSauvegarder = { viewModel.sauvegarder(onTermine) },
        onAnnuler = onTermine
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilFormContent(
    etat: ProfilFormState,
    onNomChange: (String) -> Unit,
    onRoleChange: (Role) -> Unit,
    onPrendrePhoto: () -> Unit,
    onSauvegarder: () -> Unit,
    onAnnuler: () -> Unit
) {
    var menuOuvert by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (etat.enEdition) "Modifier le profil" else "Nouveau profil") },
                navigationIcon = {
                    IconButton(onClick = onAnnuler) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        // Box centré + widthIn(max) : sur tablette, le formulaire ne s'étire pas sur tout l'écran
        Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.widthIn(max = 480.dp).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Cliquer sur la photo ouvre l'appareil photo
                PhotoProfil(
                    photoBase64 = etat.photo,
                    taille = 140.dp,
                    modifier = Modifier.clickable(onClick = onPrendrePhoto).testTag("photo_profil")
                )
                Spacer(Modifier.height(8.dp))
                Text("Touchez la photo pour en prendre une", style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(24.dp))

                OutlinedTextField(
                    value = etat.nom,
                    onValueChange = onNomChange,
                    label = { Text("Nom complet") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("champ_nom")
                )
                Spacer(Modifier.height(16.dp))

                // Liste déroulante pour choisir le rôle
                ExposedDropdownMenuBox(expanded = menuOuvert, onExpandedChange = { menuOuvert = it }) {
                    OutlinedTextField(
                        value = etat.role.libelle,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Rôle") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuOuvert) },
                        modifier = Modifier.menuAnchor().fillMaxWidth().testTag("champ_role")
                    )
                    ExposedDropdownMenu(expanded = menuOuvert, onDismissRequest = { menuOuvert = false }) {
                        Role.values().forEach { role ->
                            DropdownMenuItem(
                                text = { Text(role.libelle) },
                                onClick = { onRoleChange(role); menuOuvert = false }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(32.dp))

                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    OutlinedButton(onClick = onAnnuler, modifier = Modifier.testTag("bouton_annuler")) {
                        Text("Annuler")
                    }
                    // Désactivé tant que le nom est vide (règle définie dans le ViewModel)
                    Button(
                        onClick = onSauvegarder,
                        enabled = etat.peutSauvegarder,
                        modifier = Modifier.testTag("bouton_sauvegarder")
                    ) { Text("Sauvegarder") }
                }
            }
        }
    }
}
