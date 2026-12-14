package gg.techinfo.p56

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.rememberNavController
import gg.techinfo.p56.ui.pokedex.PokedexViewModel
import gg.techinfo.p56.ui.navigation.P56App
import gg.techinfo.p56.ui.profils.ProfilsViewModel
import gg.techinfo.p56.ui.theme.P56Theme

class MainActivity : ComponentActivity() {

    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class, ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Les dépôts sont créés une seule fois dans la classe Application
        val app = application as P56Application

        setContent {
            P56Theme {
                // Classe de taille de la fenêtre : Compact (téléphone), Medium, Expanded (tablette)
                val tailleFenetre = calculateWindowSizeClass(this)
                val navController = rememberNavController()

                // ViewModels liés à l'activité : ils survivent aux rotations
                val pokedexViewModel: PokedexViewModel = viewModel(
                    factory = viewModelFactory { initializer { PokedexViewModel(app.pokemonRepository) } }
                )
                val profilsViewModel: ProfilsViewModel = viewModel(
                    factory = viewModelFactory { initializer { ProfilsViewModel(app.profilRepository) } }
                )

                P56App(
                    navController = navController,
                    pokedexViewModel = pokedexViewModel,
                    profilsViewModel = profilsViewModel,
                    profilRepository = app.profilRepository,
                    pokemonRepository = app.pokemonRepository,
                    largeur = tailleFenetre.widthSizeClass
                )
            }
        }
    }
}
