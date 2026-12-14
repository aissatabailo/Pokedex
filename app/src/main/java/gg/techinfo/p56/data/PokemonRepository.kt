package gg.techinfo.p56.data

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/** Contrat utilisé par les ViewModels (remplaçable par un faux dans les tests). */
interface PokemonRepository {
    suspend fun getListe(): ListePokemon
    suspend fun getDetail(id: Int): PokemonDetail
}

/** Format du fichier de secours assets/pokemon_fallback.json (mêmes unités que PokéAPI). */
private data class SecoursDto(val id: Int, val name: String, val height: Int, val weight: Int, val types: List<String>)

/**
 * Repository : essaie d'abord l'API. Si le réseau est bloqué ou en panne,
 * il lit le fichier JSON de secours -> l'application fonctionne toujours.
 *
 * @param lireSecours fonction qui retourne le texte du fichier JSON
 */
class PokeApiRepository(
    private val api: PokeApi,
    private val lireSecours: () -> String
) : PokemonRepository {

    private val gson = Gson()

    // Lecture du JSON de secours (une seule fois grâce à "lazy")
    private val secours: List<SecoursDto> by lazy {
        val type = object : TypeToken<List<SecoursDto>>() {}.type
        gson.fromJson(lireSecours(), type)
    }

    override suspend fun getListe(): ListePokemon = withContext(Dispatchers.IO) {
        try {
            val reponse = api.getListe(LIMITE)
            ListePokemon(
                pokemons = reponse.results.map { PokemonResume(idDepuisUrl(it.url), it.name.enMajuscule()) },
                horsLigne = false
            )
        } catch (e: CancellationException) {
            throw e                                   // une annulation n'est pas une erreur réseau
        } catch (e: Exception) {
            ListePokemon(secours.map { PokemonResume(it.id, it.name.enMajuscule()) }, horsLigne = true)
        }
    }

    override suspend fun getDetail(id: Int): PokemonDetail = withContext(Dispatchers.IO) {
        try {
            val d = api.getDetail(id)
            PokemonDetail(
                id = d.id,
                nom = d.name.enMajuscule(),
                tailleMetres = d.height / 10.0,       // décimètres -> mètres
                poidsKg = d.weight / 10.0,            // hectogrammes -> kilogrammes
                types = d.types.sortedBy { it.slot }.map { typeEnFrancais(it.type.name) }
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            val s = secours.find { it.id == id } ?: throw e   // introuvable aussi dans le secours : on laisse l'erreur
            PokemonDetail(s.id, s.name.enMajuscule(), s.height / 10.0, s.weight / 10.0, s.types.map(::typeEnFrancais))
        }
    }

    companion object {
        const val LIMITE = 151                        // les 151 Pokémon de la 1re génération

        // ".../api/v2/pokemon/25/" -> 25
        fun idDepuisUrl(url: String): Int = url.trimEnd('/').substringAfterLast('/').toInt()

        /** Construit le vrai repository (Retrofit + OkHttp) avec un délai court pour basculer vite sur le secours. */
        fun creer(lireSecours: () -> String): PokeApiRepository {
            val client = OkHttpClient.Builder()
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(8, TimeUnit.SECONDS)
                .build()
            val api = Retrofit.Builder()
                .baseUrl("https://pokeapi.co/api/v2/")        // doit se terminer par "/"
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PokeApi::class.java)
            return PokeApiRepository(api, lireSecours)
        }
    }
}
