package gg.techinfo.p56

import android.app.Application
import gg.techinfo.p56.data.AppDatabase
import gg.techinfo.p56.data.PokeApiRepository
import gg.techinfo.p56.data.PokemonRepository
import gg.techinfo.p56.data.ProfilRepository
import gg.techinfo.p56.data.RoomProfilRepository

/**
 * Classe Application : créée une seule fois au démarrage de l'app.
 * Elle sert de "conteneur" pour créer les dépôts une seule fois (injection de dépendances manuelle).
 * Déclarée dans AndroidManifest.xml (android:name=".P56Application").
 */
class P56Application : Application() {
    private val database by lazy { AppDatabase.getDatabase(this) }

    val profilRepository: ProfilRepository by lazy { RoomProfilRepository(database.profilDao()) }

    // Le JSON de secours est lu dans le dossier "assets" seulement si l'API échoue
    val pokemonRepository: PokemonRepository by lazy {
        PokeApiRepository.creer {
            assets.open("pokemon_fallback.json").bufferedReader().use { it.readText() }
        }
    }
}
