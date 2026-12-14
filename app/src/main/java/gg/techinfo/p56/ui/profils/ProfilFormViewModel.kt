package gg.techinfo.p56.ui.profils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.ProfilRepository
import gg.techinfo.p56.data.Role
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** État du formulaire (création OU modification d'un profil). */
data class ProfilFormState(
    val nom: String = "",
    val photo: String = "",            // photo en Base64 ("" = pas de photo)
    val role: Role = Role.DEBUTANT,
    val enEdition: Boolean = false     // true = on modifie un profil existant
) {
    // Règle métier : le nom est obligatoire pour sauvegarder
    val peutSauvegarder: Boolean get() = nom.isNotBlank()
}

/**
 * ViewModel du formulaire (Create + Update).
 * @param profilId [NOUVEAU] pour une création, sinon l'id du profil à modifier.
 */
class ProfilFormViewModel(
    private val repository: ProfilRepository,
    private val profilId: Int = NOUVEAU
) : ViewModel() {

    private val _etat = MutableStateFlow(ProfilFormState())
    val etat: StateFlow<ProfilFormState> = _etat.asStateFlow()

    init {
        // Mode modification : on charge le profil existant pour pré-remplir le formulaire
        if (profilId != NOUVEAU) {
            viewModelScope.launch {
                repository.trouver(profilId)?.let { p ->
                    _etat.value = ProfilFormState(p.nom, p.photo, p.role, enEdition = true)
                }
            }
        }
    }

    fun changerNom(nom: String) = _etat.update { it.copy(nom = nom) }
    fun changerRole(role: Role) = _etat.update { it.copy(role = role) }
    fun changerPhoto(photoBase64: String) = _etat.update { it.copy(photo = photoBase64) }

    /** Sauvegarde (insert ou update selon le mode) puis appelle [onTermine] pour fermer l'écran. */
    fun sauvegarder(onTermine: () -> Unit) {
        val s = _etat.value
        if (!s.peutSauvegarder) return
        viewModelScope.launch {
            if (s.enEdition) {
                repository.modifier(Profil(id = profilId, nom = s.nom.trim(), photo = s.photo, role = s.role))
            } else {
                repository.ajouter(Profil(nom = s.nom.trim(), photo = s.photo, role = s.role))
            }
            onTermine()
        }
    }

    companion object {
        const val NOUVEAU = -1

        // Fabrique : Android ne sait pas créer un ViewModel qui a des paramètres,
        // on lui explique comment le construire.
        fun factory(repository: ProfilRepository, profilId: Int) = viewModelFactory {
            initializer { ProfilFormViewModel(repository, profilId) }
        }
    }
}
