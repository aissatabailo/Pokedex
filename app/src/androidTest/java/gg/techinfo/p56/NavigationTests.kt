package gg.techinfo.p56

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.navigation.compose.ComposeNavigator
import androidx.navigation.testing.TestNavHostController
import gg.techinfo.p56.ui.navigation.P56App
import gg.techinfo.p56.ui.navigation.Routes
import gg.techinfo.p56.ui.pokedex.PokedexViewModel
import gg.techinfo.p56.ui.profils.ProfilsViewModel
import gg.techinfo.p56.ui.theme.P56Theme
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

// ===== TESTS 2/3 : NAVIGATION =====
// TestNavHostController = un NavController "de test" dont on peut lire la destination courante.
class NavigationTests {

    @get:Rule
    val regle = createComposeRule()

    private lateinit var navController: TestNavHostController

    @Before
    fun demarrerApplication() {
        val depotProfils = FauxProfilRepository()
        val depotPokemon = FauxPokemonRepository(
            pokemons = listOf(pikachu, bulbizarre),
            details = mapOf(25 to detailPikachu())
        )
        val pokedexVm = PokedexViewModel(depotPokemon)
        val profilsVm = ProfilsViewModel(depotProfils)

        regle.setContent {
            navController = TestNavHostController(LocalContext.current).apply {
                navigatorProvider.addNavigator(ComposeNavigator())
            }
            P56Theme {
                P56App(navController, pokedexVm, profilsVm, depotProfils, depotPokemon, WindowWidthSizeClass.Compact)
            }
        }
    }

    private fun routeCourante(): String? = navController.currentBackStackEntry?.destination?.route

    @Test
    fun l_ecran_de_depart_est_le_pokedex() {
        assertEquals(Routes.POKEDEX, routeCourante())
    }

    @Test
    fun cliquer_sur_l_onglet_profils_ouvre_l_ecran_des_profils() {
        regle.onNodeWithTag("onglet_profils").performClick()
        regle.waitForIdle()
        assertEquals(Routes.PROFILS, routeCourante())
    }

    @Test
    fun le_bouton_ajouter_ouvre_le_formulaire_et_annuler_revient_a_la_liste() {
        regle.onNodeWithTag("onglet_profils").performClick()
        regle.onNodeWithTag("bouton_ajouter").performClick()
        regle.waitForIdle()
        assertEquals(Routes.PROFIL_FORM, routeCourante())

        regle.onNodeWithTag("bouton_annuler").performClick()
        regle.waitForIdle()
        assertEquals(Routes.PROFILS, routeCourante())
    }

    @Test
    fun cliquer_sur_un_pokemon_ouvre_son_detail_et_retour_revient_a_la_liste() {
        // Le chargement est asynchrone : on attend que la carte apparaisse
        regle.waitUntil(timeoutMillis = 5_000) {
            regle.onAllNodesWithTag("pokemon_25").fetchSemanticsNodes().isNotEmpty()
        }
        regle.onNodeWithTag("pokemon_25").performClick()
        regle.waitForIdle()
        assertEquals(Routes.POKEMON_DETAIL, routeCourante())

        regle.onNodeWithTag("bouton_retour").performClick()
        regle.waitForIdle()
        assertEquals(Routes.POKEDEX, routeCourante())
    }
}
