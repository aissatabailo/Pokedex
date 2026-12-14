package gg.techinfo.p56.ui.pokedex

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import gg.techinfo.p56.data.PokemonResume

/**
 * Version "avec état" : branche le ViewModel à l'interface.
 * collectAsStateWithLifecycle() transforme le StateFlow en State Compose :
 * chaque changement d'état redessine l'écran automatiquement.
 */
@Composable
fun PokedexScreen(viewModel: PokedexViewModel, onPokemonClick: (PokemonResume) -> Unit) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    PokedexContent(
        etat = etat,
        onRechercheChange = viewModel::changerRecherche,
        onRecharger = viewModel::charger,
        onPokemonClick = onPokemonClick
    )
}

/**
 * Version "sans état" (stateless) : reçoit l'état et des fonctions à appeler, ne connaît pas le ViewModel.
 * C'est le "state hoisting" : on peut donc la tester facilement avec un état fabriqué (voir ContenuEcranTests).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokedexContent(
    etat: PokedexUiState,
    onRechercheChange: (String) -> Unit,
    onRecharger: () -> Unit,
    onPokemonClick: (PokemonResume) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pokédex") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = etat.recherche,
                    onValueChange = onRechercheChange,
                    label = { Text("Rechercher un Pokémon") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("champ_recherche")
                )
                Button(
                    onClick = onRecharger,
                    enabled = !etat.chargement,
                    modifier = Modifier.testTag("bouton_recharger")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Recharger")
                }
            }

            Spacer(Modifier.height(8.dp))
            if (etat.chargement) LinearProgressIndicator(Modifier.fillMaxWidth())

            // Bandeau d'information quand on utilise le fichier JSON de secours
            if (etat.horsLigne) {
                Surface(
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth().testTag("bandeau_hors_ligne")
                ) {
                    Text(
                        "Mode hors ligne : données locales de secours",
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
            Spacer(Modifier.height(8.dp))

            if (etat.erreur != null) {
                Text(
                    text = etat.erreur,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.testTag("message_erreur")
                )
            } else {
                Text(
                    text = "${etat.affiches.size} Pokémon",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.testTag("nb_pokemon")
                )
            }
            Spacer(Modifier.height(8.dp))

            // MISE EN PAGE ADAPTATIVE : Adaptive(150.dp) = autant de colonnes que possible
            // d'au moins 150dp -> environ 2 colonnes sur téléphone, 4 à 6 sur tablette.
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 150.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().testTag("liste_pokemon")
            ) {
                items(etat.affiches, key = { it.id }) { pokemon ->
                    CartePokemon(pokemon, onClick = { onPokemonClick(pokemon) })
                }
            }
        }
    }
}

@Composable
fun CartePokemon(pokemon: PokemonResume, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("pokemon_${pokemon.id}"),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Coil télécharge et affiche l'image à partir de son URL
            AsyncImage(
                model = pokemon.imageUrl,
                contentDescription = "Image de ${pokemon.nom}",
                modifier = Modifier.size(96.dp)
            )
            Text("#${pokemon.id.toString().padStart(3, '0')}", style = MaterialTheme.typography.labelMedium)
            Text(pokemon.nom, style = MaterialTheme.typography.titleMedium)
        }
    }
}
