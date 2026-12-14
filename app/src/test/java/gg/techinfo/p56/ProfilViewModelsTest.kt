package gg.techinfo.p56

import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.Role
import gg.techinfo.p56.ui.profils.ProfilFormViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ProfilViewModelsTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    // ---------- Liste des profils (Read + Delete) ----------

    @Test
    fun `la liste expose les profils du depot`() = runTest {
        val repo = FauxProfilRepository(listOf(Profil(1, "Alice", "", Role.CHAMPION)))
        val vm = ProfilsViewModel(repo)
        // Un StateFlow "WhileSubscribed" ne travaille que s'il y a un collecteur
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.profils.collect {} }

        assertEquals(listOf("Alice"), vm.profils.value.map { it.nom })
    }

    @Test
    fun `supprimer retire le profil`() = runTest {
        val alice = Profil(1, "Alice", "", Role.CHAMPION)
        val bob = Profil(2, "Bob", "", Role.DEBUTANT)
        val repo = FauxProfilRepository(listOf(alice, bob))
        val vm = ProfilsViewModel(repo)

        vm.supprimer(alice)

        assertEquals(listOf("Bob"), repo.profils.first().map { it.nom })
    }

    // ---------- Formulaire (Create + Update) ----------

    @Test
    fun `nouveau profil - sauvegarde impossible sans nom`() {
        val vm = ProfilFormViewModel(FauxProfilRepository())
        assertFalse(vm.etat.value.peutSauvegarder)

        vm.changerNom("Zoé")
        assertTrue(vm.etat.value.peutSauvegarder)
    }

    @Test
    fun `nouveau profil - sauvegarder ajoute au depot et ferme l'ecran`() = runTest {
        val repo = FauxProfilRepository()
        val vm = ProfilFormViewModel(repo)
        vm.changerNom("  Zoé  ")
        vm.changerRole(Role.EXPERT)

        var termine = false
        vm.sauvegarder { termine = true }

        val profils = repo.profils.first()
        assertEquals(1, profils.size)
        assertEquals("Zoé", profils[0].nom)           // espaces retirés (trim)
        assertEquals(Role.EXPERT, profils[0].role)
        assertTrue(termine)
    }

    @Test
    fun `modification - le formulaire est pre-rempli puis le profil est mis a jour`() = runTest {
        val repo = FauxProfilRepository(listOf(Profil(1, "Alice", "", Role.CHAMPION)))
        val vm = ProfilFormViewModel(repo, profilId = 1)

        assertEquals("Alice", vm.etat.value.nom)       // pré-rempli
        assertTrue(vm.etat.value.enEdition)

        vm.changerNom("Alicia")
        vm.sauvegarder {}

        val profils = repo.profils.first()
        assertEquals(1, profils.size)                  // pas de doublon : c'est un UPDATE
        assertEquals("Alicia", profils[0].nom)
    }
}
