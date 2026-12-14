package gg.techinfo.p56.data

import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

// Documentation : https://pokeapi.co/docs/v2  (gratuite, SANS clé API)

// ----- DTO = objets qui reflètent EXACTEMENT le JSON reçu (Gson les remplit automatiquement) -----
data class ListeReponseDto(val results: List<ResumeDto>)
data class ResumeDto(val name: String, val url: String)          // url = ".../pokemon/25/"

data class DetailDto(
    val id: Int,
    val name: String,
    val height: Int,                  // en décimètres  (7 -> 0,7 m)
    val weight: Int,                  // en hectogrammes (69 -> 6,9 kg)
    val types: List<TypeSlotDto>
)
data class TypeSlotDto(val slot: Int, val type: NomDto)
data class NomDto(val name: String)

/**
 * Interface Retrofit : chaque fonction = un appel HTTP GET.
 * "suspend" : s'exécute dans une coroutine, sans bloquer l'interface.
 */
interface PokeApi {
    // GET https://pokeapi.co/api/v2/pokemon?limit=151
    @GET("pokemon")
    suspend fun getListe(@Query("limit") limite: Int): ListeReponseDto

    // GET https://pokeapi.co/api/v2/pokemon/25
    @GET("pokemon/{id}")
    suspend fun getDetail(@Path("id") id: Int): DetailDto
}
