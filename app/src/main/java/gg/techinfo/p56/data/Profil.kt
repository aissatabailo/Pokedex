package gg.techinfo.p56.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Les rôles possibles d'un profil.
 * ROOM sait stocker un enum directement (il sauvegarde son nom : "DEBUTANT", "EXPERT"...).
 * [libelle] est le texte affiché à l'écran.
 */
enum class Role(val libelle: String) {
    DEBUTANT("Débutant"),
    EXPERT("Expert"),
    CHAMPION("Champion")
}

/**
 * ENTITÉ ROOM = une ligne de la table "profils".
 * La photo est stockée sous forme de texte Base64 (même technique que la démo du prof).
 */
@Entity(tableName = "profils")
data class Profil(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // 0 = "nouveau" : ROOM génère le vrai id
    val nom: String,
    val photo: String,
    val role: Role
)
