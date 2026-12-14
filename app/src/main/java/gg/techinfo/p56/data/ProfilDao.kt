package gg.techinfo.p56.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * DAO (Data Access Object) = les opérations CRUD sur la table "profils".
 *  C = Create -> @Insert
 *  R = Read   -> @Query
 *  U = Update -> @Update
 *  D = Delete -> @Delete
 * Les fonctions "suspend" s'exécutent hors du thread principal (coroutines).
 */
@Dao
interface ProfilDao {

    @Insert
    suspend fun inserer(profil: Profil)

    @Update
    suspend fun modifier(profil: Profil)

    @Delete
    suspend fun supprimer(profil: Profil)

    // Retourne un Flow : à chaque changement dans la table, la nouvelle liste est émise
    // automatiquement -> l'écran se met à jour tout seul (plus besoin de "refreshTrigger").
    @Query("SELECT * FROM profils ORDER BY nom COLLATE NOCASE")
    fun observerTous(): Flow<List<Profil>>

    @Query("SELECT * FROM profils WHERE id = :id")
    suspend fun trouverParId(id: Int): Profil?
}
