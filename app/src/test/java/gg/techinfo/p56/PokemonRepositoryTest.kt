package gg.techinfo.p56

import gg.techinfo.p56.data.DetailDto
import gg.techinfo.p56.data.ListeReponseDto
import gg.techinfo.p56.data.NomDto
import gg.techinfo.p56.data.PokeApi
import gg.techinfo.p56.data.PokeApiRepository
import gg.techinfo.p56.data.ResumeDto
import gg.techinfo.p56.data.TypeSlotDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

// Teste le REPOSITORY : conversion des données de l'API + bascule sur le JSON de secours.
class PokemonRepositoryTest {

    // Même format que assets/pokemon_fallback.json
    private val jsonSecours = """[
        {"id":25,"name":"pikachu","height":4,"weight":60,"types":["electric"]},
        {"id":6,"name":"charizard","height":17,"weight":905,"types":["fire","flying"]}
    ]"""

    // Fausse API : réussit ou échoue selon le paramètre
    private class FausseApi(private val panne: Boolean) : PokeApi {
        override suspend fun getListe(limite: Int): ListeReponseDto {
            if (panne) throw IOException("réseau bloqué")
            return ListeReponseDto(listOf(ResumeDto("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/")))
        }

        override suspend fun getDetail(id: Int): DetailDto {
            if (panne) throw IOException("réseau bloqué")
            return DetailDto(
                id = 1, name = "bulbasaur", height = 7, weight = 69,
                types = listOf(TypeSlotDto(2, NomDto("poison")), TypeSlotDto(1, NomDto("grass")))
            )
        }
    }

    @Test
    fun `idDepuisUrl extrait l'identifiant`() {
        assertEquals(25, PokeApiRepository.idDepuisUrl("https://pokeapi.co/api/v2/pokemon/25/"))
    }

    @Test
    fun `liste - l'API fonctionne`() = runTest {
        val liste = PokeApiRepository(FausseApi(panne = false)) { jsonSecours }.getListe()

        assertFalse(liste.horsLigne)
        assertEquals(1, liste.pokemons[0].id)
        assertEquals("Bulbasaur", liste.pokemons[0].nom)
    }

    @Test
    fun `liste - si l'API echoue on utilise le JSON de secours`() = runTest {
        val liste = PokeApiRepository(FausseApi(panne = true)) { jsonSecours }.getListe()

        assertTrue(liste.horsLigne)
        assertEquals(listOf("Pikachu", "Charizard"), liste.pokemons.map { it.nom })
    }

    @Test
    fun `detail - conversion des unites et traduction des types dans l'ordre des slots`() = runTest {
        val d = PokeApiRepository(FausseApi(panne = false)) { jsonSecours }.getDetail(1)

        assertEquals(0.7, d.tailleMetres, 0.001)         // 7 dm -> 0,7 m
        assertEquals(6.9, d.poidsKg, 0.001)              // 69 hg -> 6,9 kg
        assertEquals(listOf("Plante", "Poison"), d.types)
    }

    @Test
    fun `detail - si l'API echoue on lit le JSON de secours`() = runTest {
        val d = PokeApiRepository(FausseApi(panne = true)) { jsonSecours }.getDetail(6)

        assertEquals("Charizard", d.nom)
        assertEquals(1.7, d.tailleMetres, 0.001)
        assertEquals(listOf("Feu", "Vol"), d.types)
    }

    @Test(expected = IOException::class)
    fun `detail - introuvable partout lance l'erreur`() = runTest {
        PokeApiRepository(FausseApi(panne = true)) { jsonSecours }.getDetail(999)
    }
}
