package gg.techinfo.p56.ui.pokedex

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import gg.techinfo.p56.data.PokemonDetail

@Composable
fun PokemonDetailScreen(viewModel: PokemonDetailViewModel, onRetour: () -> Unit) {
    val etat by viewModel.etat.collectAsStateWithLifecycle()
    PokemonDetailContent(etat, onRetour)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailContent(etat: PokemonDetailUiState, onRetour: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Détail du Pokémon") },
                navigationIcon = {
                    IconButton(onClick = onRetour, modifier = Modifier.testTag("bouton_retour")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour")
                    }
                }
            )
        }
    ) { padding ->
        // BoxWithConstraints connaît la largeur disponible :
        // écran large (tablette ou téléphone en paysage) -> image À CÔTÉ des infos ; sinon -> l'une SOUS l'autre.
        BoxWithConstraints(Modifier.padding(padding).fillMaxSize()) {
            val ecranLarge = maxWidth >= 600.dp
            when {
                etat.chargement -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                etat.pokemon == null -> Text(
                    etat.erreur ?: "Pokémon introuvable.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(24.dp).testTag("message_erreur")
                )
                ecranLarge -> Row(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ImagePokemon(etat.pokemon, Modifier.weight(1f))
                    InfosPokemon(etat.pokemon, Modifier.weight(1f))
                }
                else -> Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    ImagePokemon(etat.pokemon, Modifier.fillMaxWidth())
                    Spacer(Modifier.height(16.dp))
                    InfosPokemon(etat.pokemon, Modifier.fillMaxWidth())
                }
            }
        }
    }
}

@Composable
private fun ImagePokemon(pokemon: PokemonDetail, modifier: Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        AsyncImage(
            model = pokemon.imageUrl,
            contentDescription = "Image de ${pokemon.nom}",
            modifier = Modifier.size(220.dp)
        )
    }
}

@Composable
private fun InfosPokemon(pokemon: PokemonDetail, modifier: Modifier) {
    Column(modifier) {
        Text("#${pokemon.id.toString().padStart(3, '0')}", style = MaterialTheme.typography.labelLarge)
        Text(pokemon.nom, style = MaterialTheme.typography.headlineLarge, modifier = Modifier.testTag("nom_pokemon"))
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            pokemon.types.forEach { type ->
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(type, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        // "%.1f".format(0.7) -> "0.7" ; on remplace le point par une virgule (format français)
        Text("Taille : ${"%.1f".format(pokemon.tailleMetres).replace('.', ',')} m")
        Text("Poids : ${"%.1f".format(pokemon.poidsKg).replace('.', ',')} kg")
    }
}
