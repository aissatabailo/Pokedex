package gg.techinfo.p56.ui.navigation

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import gg.techinfo.p56.data.ProfilRepository
import gg.techinfo.p56.data.PokemonRepository
import gg.techinfo.p56.ui.pokedex.PokedexScreen
import gg.techinfo.p56.ui.pokedex.PokedexViewModel
import gg.techinfo.p56.ui.pokedex.PokemonDetailScreen
import gg.techinfo.p56.ui.pokedex.PokemonDetailViewModel
import gg.techinfo.p56.ui.profils.ProfilFormScreen
import gg.techinfo.p56.ui.profils.ProfilFormViewModel
import gg.techinfo.p56.ui.profils.ProfilsScreen
import gg.techinfo.p56.ui.profils.ProfilsViewModel

/** Les "adresses" des écrans de l'application. */
object Routes {
    const val POKEDEX = "pokedex"
    const val POKEMON_DETAIL = "pokemon/{id}"          // {id} = argument de navigation
    const val PROFILS = "profils"
    const val PROFIL_FORM = "profil_form?id={id}"      // ?id= argument optionnel (absent = nouveau profil)

    fun pokemonDetail(id: Int) = "pokemon/$id"
    fun profilForm(id: Int = ProfilFormViewModel.NOUVEAU) = "profil_form?id=$id"
}

/** Les deux onglets principaux (barre du bas sur téléphone, rail sur tablette). */
enum class Onglet(val route: String, val libelle: String, val icone: ImageVector, val tag: String) {
    POKEDEX(Routes.POKEDEX, "Pokédex", Icons.Default.Search, "onglet_pokedex"),
    PROFILS(Routes.PROFILS, "Profils", Icons.Default.Person, "onglet_profils")
}

/**
 * Racine de l'application : choisit la navigation selon la taille de l'écran.
 *  - Compact (téléphone portrait)  -> NavigationBar en bas
 *  - Medium / Expanded (tablette)  -> NavigationRail à gauche
 * Les ViewModels sont reçus en paramètres : les tests peuvent donc fournir des versions avec faux dépôts.
 */
@Composable
fun P56App(
    navController: NavHostController,
    pokedexViewModel: PokedexViewModel,
    profilsViewModel: ProfilsViewModel,
    profilRepository: ProfilRepository,
    pokemonRepository: PokemonRepository,
    largeur: WindowWidthSizeClass
) {
    val entreeCourante by navController.currentBackStackEntryAsState()
    val route = entreeCourante?.destination?.route

    // La barre de navigation n'apparaît que sur les 2 écrans principaux
    val ecranPrincipal = route == Routes.POKEDEX || route == Routes.PROFILS
    val utiliserRail = largeur != WindowWidthSizeClass.Compact

    // Onglet à surligner (le détail d'un Pokémon et le formulaire dépendent de leur onglet parent)
    val ongletActif = when {
        route?.startsWith("pokemon") == true || route == Routes.POKEDEX -> Onglet.POKEDEX
        route?.startsWith("profil") == true -> Onglet.PROFILS
        else -> null
    }

    Scaffold(
        bottomBar = {
            if (!utiliserRail && ecranPrincipal) {
                NavigationBar {
                    Onglet.values().forEach { onglet ->
                        NavigationBarItem(
                            selected = onglet == ongletActif,
                            onClick = { navController.allerAOnglet(onglet.route) },
                            icon = { Icon(onglet.icone, contentDescription = onglet.libelle) },
                            label = { Text(onglet.libelle) },
                            modifier = Modifier.testTag(onglet.tag)
                        )
                    }
                }
            }
        }
    ) { padding ->
        Row(Modifier.padding(padding).consumeWindowInsets(padding)) {
            if (utiliserRail && ecranPrincipal) {
                NavigationRail {
                    Onglet.values().forEach { onglet ->
                        NavigationRailItem(
                            selected = onglet == ongletActif,
                            onClick = { navController.allerAOnglet(onglet.route) },
                            icon = { Icon(onglet.icone, contentDescription = onglet.libelle) },
                            label = { Text(onglet.libelle) },
                            modifier = Modifier.testTag(onglet.tag)
                        )
                    }
                }
            }
            AppNavHost(
                navController = navController,
                pokedexViewModel = pokedexViewModel,
                profilsViewModel = profilsViewModel,
                profilRepository = profilRepository,
                pokemonRepository = pokemonRepository,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

/** Le graphe de navigation : associe chaque route à un écran. */
@Composable
fun AppNavHost(
    navController: NavHostController,
    pokedexViewModel: PokedexViewModel,
    profilsViewModel: ProfilsViewModel,
    profilRepository: ProfilRepository,
    pokemonRepository: PokemonRepository,
    modifier: Modifier = Modifier
) {
    NavHost(navController = navController, startDestination = Routes.POKEDEX, modifier = modifier) {

        // Écran 1 : liste des Pokémon (API PokéAPI, avec JSON de secours)
        composable(Routes.POKEDEX) {
            PokedexScreen(
                viewModel = pokedexViewModel,
                onPokemonClick = { navController.navigate(Routes.pokemonDetail(it.id)) }
            )
        }

        // Écran 2 : détail d'un Pokémon (reçoit l'id dans la route)
        composable(
            route = Routes.POKEMON_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { entree ->
            val id = entree.arguments?.getInt("id") ?: 1
            // Un ViewModel par écran de détail (détruit quand on quitte l'écran)
            val detailViewModel: PokemonDetailViewModel =
                viewModel(factory = PokemonDetailViewModel.factory(pokemonRepository, id))
            PokemonDetailScreen(viewModel = detailViewModel, onRetour = { navController.popBackStack() })
        }

        // Écran 3 : liste des profils (ROOM)
        composable(Routes.PROFILS) {
            ProfilsScreen(
                viewModel = profilsViewModel,
                onAjouter = { navController.navigate(Routes.profilForm()) },
                onModifier = { navController.navigate(Routes.profilForm(it.id)) }
            )
        }

        // Écran 4 : formulaire de création / modification d'un profil
        composable(
            route = Routes.PROFIL_FORM,
            arguments = listOf(navArgument("id") {
                type = NavType.IntType
                defaultValue = ProfilFormViewModel.NOUVEAU
            })
        ) { entree ->
            val id = entree.arguments?.getInt("id") ?: ProfilFormViewModel.NOUVEAU
            // Un ViewModel par écran de formulaire (détruit quand on quitte l'écran)
            val formViewModel: ProfilFormViewModel =
                viewModel(factory = ProfilFormViewModel.factory(profilRepository, id))
            ProfilFormScreen(viewModel = formViewModel, onTermine = { navController.popBackStack() })
        }
    }
}

/** Navigation entre onglets : évite d'empiler les écrans et garde l'état de chaque onglet. */
private fun NavController.allerAOnglet(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
