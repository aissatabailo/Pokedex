package gg.techinfo.p56.ui.profils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.ProfilRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** ViewModel de la LISTE des profils (Read + Delete). */
class ProfilsViewModel(private val repository: ProfilRepository) : ViewModel() {

    // On transforme le Flow de ROOM en StateFlow. WhileSubscribed(5000) : on arrête d'écouter
    // la base 5 s après que l'écran a disparu (économie de ressources, survit à la rotation).
    val profils: StateFlow<List<Profil>> = repository.profils
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun supprimer(profil: Profil) {
        viewModelScope.launch { repository.supprimer(profil) }
    }
}
