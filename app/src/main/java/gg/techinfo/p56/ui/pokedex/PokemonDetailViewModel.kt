package gg.techinfo.p56.ui.pokedex

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import gg.techinfo.p56.data.PokemonDetail
import gg.techinfo.p56.data.PokemonRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val pokemon: PokemonDetail? = null,
    val chargement: Boolean = true,
    val erreur: String? = null
)

/** ViewModel de l'écran de détail : charge UN Pokémon à partir de son id (argument de navigation). */
class PokemonDetailViewModel(
    private val repository: PokemonRepository,
    private val id: Int
) : ViewModel() {

    private val _etat = MutableStateFlow(PokemonDetailUiState())
    val etat: StateFlow<PokemonDetailUiState> = _etat.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                val p = repository.getDetail(id)
                _etat.update { it.copy(pokemon = p, chargement = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _etat.update { it.copy(chargement = false, erreur = "Pokémon introuvable : ${e.message ?: "erreur inconnue"}") }
            }
        }
    }

    companion object {
        // Fabrique : Android ne sait pas créer un ViewModel qui a des paramètres
        fun factory(repository: PokemonRepository, id: Int) = viewModelFactory {
            initializer { PokemonDetailViewModel(repository, id) }
        }
    }
}
