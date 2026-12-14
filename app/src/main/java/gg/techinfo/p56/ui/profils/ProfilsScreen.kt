package gg.techinfo.p56.ui.profils

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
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
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.ui.components.EtiquetteRole
import gg.techinfo.p56.ui.components.PhotoProfil

@Composable
fun ProfilsScreen(
    viewModel: ProfilsViewModel,
    onAjouter: () -> Unit,
    onModifier: (Profil) -> Unit
) {
    val profils by viewModel.profils.collectAsStateWithLifecycle()
    ProfilsContent(profils, onAjouter, onModifier, onSupprimer = viewModel::supprimer)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilsContent(
    profils: List<Profil>,
    onAjouter: () -> Unit,
    onModifier: (Profil) -> Unit,
    onSupprimer: (Profil) -> Unit
) {
    // État purement visuel (quel profil attend une confirmation ?) -> reste dans l'interface
    var profilASupprimer by remember { mutableStateOf<Profil?>(null) }

    // Boîte de dialogue de confirmation avant la suppression (le D de CRUD)
    profilASupprimer?.let { profil ->
        AlertDialog(
            onDismissRequest = { profilASupprimer = null },
            title = { Text("Supprimer le profil") },
            text = { Text("Voulez-vous vraiment supprimer ${profil.nom} ?") },
            confirmButton = {
                TextButton(
                    onClick = { onSupprimer(profil); profilASupprimer = null },
                    modifier = Modifier.testTag("confirmer_suppression")
                ) { Text("Supprimer") }
            },
            dismissButton = { TextButton(onClick = { profilASupprimer = null }) { Text("Annuler") } }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profils") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAjouter, modifier = Modifier.testTag("bouton_ajouter")) {
                Icon(Icons.Default.Add, contentDescription = "Ajouter un profil")
            }
        }
    ) { padding ->
        if (profils.isEmpty()) {
            Box(Modifier.padding(padding).fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Aucun profil enregistré.")
            }
        } else {
            // Grille adaptative : 1 colonne sur téléphone, plusieurs sur tablette
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(padding).fillMaxSize().testTag("liste_profils")
            ) {
                items(profils) { profil ->
                    CarteProfil(
                        profil = profil,
                        onModifier = { onModifier(profil) },
                        onSupprimer = { profilASupprimer = profil }
                    )
                }
            }
        }
    }
}

@Composable
fun CarteProfil(profil: Profil, onModifier: () -> Unit, onSupprimer: () -> Unit) {
    Card(Modifier.fillMaxWidth().testTag("profil_${profil.id}")) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            PhotoProfil(profil.photo, taille = 64.dp)
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f)) {
                Text(profil.nom, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(4.dp))
                EtiquetteRole(profil.role)
            }
            IconButton(onClick = onModifier) {
                Icon(Icons.Default.Edit, contentDescription = "Modifier ${profil.nom}")
            }
            IconButton(onClick = onSupprimer) {
                Icon(Icons.Default.Delete, contentDescription = "Supprimer ${profil.nom}")
            }
        }
    }
}
