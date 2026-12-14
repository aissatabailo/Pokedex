package gg.techinfo.p56.data

/** Un Pokémon dans la LISTE (version courte : seulement ce qu'il faut pour afficher une carte). */
data class PokemonResume(val id: Int, val nom: String) {
    // Petite image (sprite) hébergée par le projet PokéAPI sur GitHub
    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/$id.png"
}

/** Un Pokémon dans le DÉTAIL (version complète). */
data class PokemonDetail(
    val id: Int,
    val nom: String,
    val tailleMetres: Double,
    val poidsKg: Double,
    val types: List<String>            // déjà traduits en français
) {
    // Grande image officielle pour l'écran de détail
    val imageUrl: String
        get() = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
}

/** Résultat de la liste : [horsLigne] = true si les données viennent du fichier JSON de secours. */
data class ListePokemon(val pokemons: List<PokemonResume>, val horsLigne: Boolean)

/** "pikachu" -> "Pikachu" */
fun String.enMajuscule(): String = replaceFirstChar { it.uppercase() }

/** PokéAPI donne les types en anglais : on les traduit pour l'affichage. */
fun typeEnFrancais(type: String): String = when (type) {
    "normal" -> "Normal"; "fire" -> "Feu"; "water" -> "Eau"; "grass" -> "Plante"
    "electric" -> "Électrik"; "ice" -> "Glace"; "fighting" -> "Combat"; "poison" -> "Poison"
    "ground" -> "Sol"; "flying" -> "Vol"; "psychic" -> "Psy"; "bug" -> "Insecte"
    "rock" -> "Roche"; "ghost" -> "Spectre"; "dragon" -> "Dragon"; "dark" -> "Ténèbres"
    "steel" -> "Acier"; "fairy" -> "Fée"
    else -> type.enMajuscule()
}
