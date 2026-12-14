package gg.techinfo.p56

import gg.techinfo.p56.ui.pokedex.PokedexViewModel
import gg.techinfo.p56.ui.pokedex.PokemonDetailViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

// ===== TESTS 1/3 : VIEWMODEL (tests unitaires, sans émulateur) =====
class PokedexViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    @Test
    fun `au demarrage la liste des pokemon est chargee`() {
        val vm = PokedexViewModel(FauxPokemonRepository(pokemons = listOf(pikachu, bulbizarre)))

        assertEquals(2, vm.etat.value.tous.size)
        assertFalse(vm.etat.value.chargement)
        assertNull(vm.etat.value.erreur)
        assertFalse(vm.etat.value.horsLigne)
    }

    @Test
    fun `la recherche filtre la liste sans tenir compte des majuscules`() {
        val vm = PokedexViewModel(FauxPokemonRepository(pokemons = listOf(pikachu, bulbizarre, salameche)))

        vm.changerRecherche("CHAR")

        assertEquals(listOf("Charmander"), vm.etat.value.affiches.map { it.nom })
        assertEquals(3, vm.etat.value.tous.size)        // la liste complète n'est pas modifiée
    }

    @Test
    fun `recherche vide affiche tous les pokemon`() {
        val vm = PokedexViewModel(FauxPokemonRepository(pokemons = listOf(pikachu, bulbizarre)))
        vm.changerRecherche("pika")
        vm.changerRecherche("")

        assertEquals(2, vm.etat.value.affiches.size)
    }

    @Test
    fun `le mode hors ligne du depot est expose dans l'etat`() {
        val vm = PokedexViewModel(FauxPokemonRepository(pokemons = listOf(pikachu), horsLigne = true))

        assertTrue(vm.etat.value.horsLigne)
    }

    @Test
    fun `une erreur est exposee dans l'etat`() {
        val vm = PokedexViewModel(FauxPokemonRepository(erreur = IOException("panne")))

        assertNotNull(vm.etat.value.erreur)
        assertFalse(vm.etat.value.chargement)
    }

    @Test
    fun `recharger remplace la liste par la nouvelle reponse`() {
        val repo = FauxPokemonRepository(pokemons = listOf(pikachu))
        val vm = PokedexViewModel(repo)

        repo.pokemons = listOf(pikachu, bulbizarre)
        vm.charger()

        assertEquals(2, vm.etat.value.tous.size)
    }

    // ---------- Détail d'un Pokémon ----------

    @Test
    fun `le detail charge le pokemon demande`() {
        val repo = FauxPokemonRepository(details = mapOf(25 to detailPikachu()))
        val vm = PokemonDetailViewModel(repo, id = 25)

        assertEquals(25, repo.dernierIdDemande)
        assertEquals("Pikachu", vm.etat.value.pokemon?.nom)
        assertFalse(vm.etat.value.chargement)
    }

    @Test
    fun `le detail expose une erreur si le pokemon est introuvable`() {
        val vm = PokemonDetailViewModel(FauxPokemonRepository(), id = 999)

        assertNull(vm.etat.value.pokemon)
        assertNotNull(vm.etat.value.erreur)
    }
}
