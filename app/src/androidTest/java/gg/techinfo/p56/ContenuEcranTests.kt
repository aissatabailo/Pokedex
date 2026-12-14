package gg.techinfo.p56

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import gg.techinfo.p56.data.Profil
import gg.techinfo.p56.data.Role
import gg.techinfo.p56.data.PokemonResume
import gg.techinfo.p56.ui.pokedex.PokedexContent
import gg.techinfo.p56.ui.pokedex.PokedexUiState
import gg.techinfo.p56.ui.pokedex.PokemonDetailContent
import gg.techinfo.p56.ui.pokedex.PokemonDetailUiState
import gg.techinfo.p56.ui.profils.ProfilFormContent
import gg.techinfo.p56.ui.profils.ProfilFormState
import gg.techinfo.p56.ui.profils.ProfilsContent
import gg.techinfo.p56.ui.theme.P56Theme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

// ===== TESTS 3/3 : CONTENU DES ÉCRANS (composables testés avec un état fabriqué) =====
class ContenuEcranTests {

    @get:Rule
    val regle = createComposeRule()

    // ---------- Écran du Pokédex ----------

    @Test
    fun pokedex_affiche_le_nombre_et_les_cartes() {
        regle.setContent {
            P56Theme {
                PokedexContent(
                    etat = PokedexUiState(tous = listOf(pikachu, bulbizarre)),
                    onRechercheChange = {}, onRecharger = {}, onPokemonClick = {}
                )
            }
        }
        regle.onNodeWithText("2 Pokémon").assertIsDisplayed()
        regle.onNodeWithText("Pikachu").assertIsDisplayed()
        regle.onNodeWithTag("pokemon_1").assertIsDisplayed()
    }

    @Test
    fun pokedex_affiche_le_bandeau_hors_ligne() {
        regle.setContent {
            P56Theme {
                PokedexContent(
                    PokedexUiState(tous = listOf(pikachu), horsLigne = true),
                    onRechercheChange = {}, onRecharger = {}, onPokemonClick = {}
                )
            }
        }
        regle.onNodeWithTag("bandeau_hors_ligne").assertIsDisplayed()
    }

    @Test
    fun pokedex_affiche_le_message_d_erreur() {
        regle.setContent {
            P56Theme {
                PokedexContent(
                    PokedexUiState(erreur = "Panne réseau"),
                    onRechercheChange = {}, onRecharger = {}, onPokemonClick = {}
                )
            }
        }
        regle.onNodeWithText("Panne réseau").assertIsDisplayed()
    }

    @Test
    fun pokedex_le_clic_sur_une_carte_transmet_le_pokemon() {
        var clique: PokemonResume? = null
        regle.setContent {
            P56Theme {
                PokedexContent(
                    PokedexUiState(tous = listOf(pikachu)),
                    onRechercheChange = {}, onRecharger = {}, onPokemonClick = { clique = it }
                )
            }
        }
        regle.onNodeWithTag("pokemon_25").performClick()
        assertEquals(pikachu, clique)
    }

    @Test
    fun detail_affiche_les_informations_du_pokemon() {
        regle.setContent {
            P56Theme {
                PokemonDetailContent(PokemonDetailUiState(pokemon = detailPikachu(), chargement = false), onRetour = {})
            }
        }
        regle.onNodeWithText("Pikachu").assertIsDisplayed()
        regle.onNodeWithText("Électrik").assertIsDisplayed()
        regle.onNodeWithText("Taille : 0,4 m").assertIsDisplayed()
        regle.onNodeWithText("Poids : 6,0 kg").assertIsDisplayed()
    }

    // ---------- Écran des profils ----------

    @Test
    fun profils_affiche_les_noms_et_roles() {
        val profils = listOf(
            Profil(1, "Alice", "", Role.CHAMPION),
            Profil(2, "Bob", "", Role.EXPERT)
        )
        regle.setContent {
            P56Theme { ProfilsContent(profils, onAjouter = {}, onModifier = {}, onSupprimer = {}) }
        }
        regle.onNodeWithText("Alice").assertIsDisplayed()
        regle.onNodeWithText("Champion").assertIsDisplayed()
        regle.onNodeWithText("Bob").assertIsDisplayed()
    }

    @Test
    fun profils_liste_vide_affiche_un_message() {
        regle.setContent {
            P56Theme { ProfilsContent(emptyList(), onAjouter = {}, onModifier = {}, onSupprimer = {}) }
        }
        regle.onNodeWithText("Aucun profil enregistré.").assertIsDisplayed()
    }

    @Test
    fun profils_supprimer_demande_une_confirmation() {
        var supprime: Profil? = null
        val alice = Profil(1, "Alice", "", Role.CHAMPION)
        regle.setContent {
            P56Theme { ProfilsContent(listOf(alice), onAjouter = {}, onModifier = {}, onSupprimer = { supprime = it }) }
        }
        regle.onNodeWithContentDescription("Supprimer Alice").performClick()
        regle.onNodeWithText("Voulez-vous vraiment supprimer Alice ?").assertIsDisplayed()
        assertNull(supprime)                           // pas encore supprimé

        regle.onNodeWithTag("confirmer_suppression").performClick()
        assertEquals(alice, supprime)                  // supprimé après confirmation
    }

    // ---------- Formulaire ----------

    @Test
    fun formulaire_le_bouton_sauvegarder_s_active_quand_le_nom_est_saisi() {
        regle.setContent {
            P56Theme {
                // On simule le rôle du ViewModel avec un état local
                var etat by remember { mutableStateOf(ProfilFormState()) }
                ProfilFormContent(
                    etat = etat,
                    onNomChange = { etat = etat.copy(nom = it) },
                    onRoleChange = { etat = etat.copy(role = it) },
                    onPrendrePhoto = {}, onSauvegarder = {}, onAnnuler = {}
                )
            }
        }
        regle.onNodeWithTag("bouton_sauvegarder").assertIsNotEnabled()
        regle.onNodeWithTag("champ_nom").performTextInput("Zoé")
        regle.onNodeWithTag("bouton_sauvegarder").assertIsEnabled()
    }

    @Test
    fun formulaire_le_titre_depend_du_mode() {
        regle.setContent {
            P56Theme {
                ProfilFormContent(ProfilFormState(enEdition = true), {}, {}, {}, {}, {})
            }
        }
        regle.onNodeWithText("Modifier le profil").assertIsDisplayed()
    }
}
