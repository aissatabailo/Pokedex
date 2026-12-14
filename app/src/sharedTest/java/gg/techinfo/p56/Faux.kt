package gg.techinfo.p56

import gg.techinfo.p56.data.ListePokemon
import gg.techinfo.p56.data.PokemonDetail
import gg.techinfo.p56.data.PokemonRepository
import gg.techinfo.p56.data.PokemonResume
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.ProfilRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

// "Faux" dépôts (fakes) partagés par les tests unitaires ET les tests instrumentés.
// Ils remplacent l'API et ROOM : tests rapides, sans réseau ni base de données.

class FauxPokemonRepository(
    var pokemons: List<PokemonResume> = emptyList(),
    var horsLigne: Boolean = false,
    var erreur: Exception? = null,
    var details: Map<Int, PokemonDetail> = emptyMap()
) : PokemonRepository {
    var dernierIdDemande: Int? = null   // permet de vérifier quel id le ViewModel a demandé

    override suspend fun getListe(): ListePokemon {
        erreur?.let { throw it }
        return ListePokemon(pokemons, horsLigne)
    }

    override suspend fun getDetail(id: Int): PokemonDetail {
        dernierIdDemande = id
        erreur?.let { throw it }
        return details[id] ?: throw NoSuchElementException("id $id")
    }
}

class FauxProfilRepository(initial: List<Profil> = emptyList()) : ProfilRepository {
    private val liste = MutableStateFlow(initial)
    private var prochainId = (initial.maxOfOrNull { it.id } ?: 0) + 1

    override val profils: Flow<List<Profil>> = liste
    override suspend fun trouver(id: Int): Profil? = liste.value.find { it.id == id }
    override suspend fun ajouter(profil: Profil) { liste.value = liste.value + profil.copy(id = prochainId++) }
    override suspend fun modifier(profil: Profil) { liste.value = liste.value.map { if (it.id == profil.id) profil else it } }
    override suspend fun supprimer(profil: Profil) { liste.value = liste.value.filter { it.id != profil.id } }
}

/** Données d'exemple utilisées dans plusieurs tests. */
val pikachu = PokemonResume(25, "Pikachu")
val bulbizarre = PokemonResume(1, "Bulbasaur")
val salameche = PokemonResume(4, "Charmander")

fun detailPikachu() = PokemonDetail(25, "Pikachu", tailleMetres = 0.4, poidsKg = 6.0, types = listOf("Électrik"))
