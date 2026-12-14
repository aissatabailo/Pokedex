package gg.techinfo.p56.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.PokemonRepository
import gg.techinfo.p56.data.PokemonResume
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** L'ÉTAT de l'écran Pokédex : tout ce que l'interface a besoin d'afficher, en un seul objet. */
data class PokedexUiState(
    val tous: List<PokemonResume> = emptyList(),   // la liste complète reçue
    val recherche: String = "",                    // texte tapé dans la barre de recherche
    val chargement: Boolean = false,
    val erreur: String? = null,
    val horsLigne: Boolean = false                 // true = données du fichier JSON de secours
) {
    // Liste affichée = liste complète filtrée par la recherche (calculée, jamais stockée)
    val affiches: List<PokemonResume>
        get() = if (recherche.isBlank()) tous
        else tous.filter { it.nom.contains(recherche.trim(), ignoreCase = true) }
}

/**
 * ViewModel = garde l'état et la logique AU-DESSUS de l'interface.
 * Il survit aux rotations d'écran (contrairement à un simple remember) et ne connaît
 * AUCUN composable : on peut donc le tester sans émulateur.
 */
class PokedexViewModel(private val repository: PokemonRepository) : ViewModel() {

    // _etat = modifiable (privé) ; etat = lecture seule exposée à l'interface
    private val _etat = MutableStateFlow(PokedexUiState())
    val etat: StateFlow<PokedexUiState> = _etat.asStateFlow()

    init {
        charger() // charge la liste dès la création du ViewModel
    }

    fun changerRecherche(texte: String) = _etat.update { it.copy(recherche = texte) }

    fun charger() {
        // viewModelScope : coroutine annulée automatiquement quand le ViewModel est détruit
        viewModelScope.launch {
            _etat.update { it.copy(chargement = true, erreur = null) }
            try {
                val liste = repository.getListe()
                _etat.update { it.copy(tous = liste.pokemons, horsLigne = liste.horsLigne, chargement = false) }
            } catch (e: CancellationException) {
                throw e // une annulation n'est pas une erreur : on la laisse passer
            } catch (e: Exception) {
                _etat.update {
                    it.copy(chargement = false, erreur = "Impossible de charger les Pokémon : ${e.message ?: "erreur inconnue"}")
                }
            }
        }
    }
}
