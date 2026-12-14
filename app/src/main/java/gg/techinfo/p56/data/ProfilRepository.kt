package gg.techinfo.p56.data

import kotlinx.coroutines.flow.Flow

/**
 * Le REPOSITORY est l'intermédiaire entre les ViewModels et la source de données.
 * On définit une INTERFACE pour pouvoir la remplacer par un "faux" dépôt dans les tests
 * (voir Faux.kt) sans avoir besoin d'une vraie base de données.
 */
interface ProfilRepository {
    val profils: Flow<List<Profil>>
    suspend fun trouver(id: Int): Profil?
    suspend fun ajouter(profil: Profil)
    suspend fun modifier(profil: Profil)
    suspend fun supprimer(profil: Profil)
}

/** Implémentation réelle : délègue tout au DAO de ROOM. */
class RoomProfilRepository(private val dao: ProfilDao) : ProfilRepository {
    override val profils: Flow<List<Profil>> = dao.observerTous()
    override suspend fun trouver(id: Int): Profil? = dao.trouverParId(id)
    override suspend fun ajouter(profil: Profil) = dao.inserer(profil)
    override suspend fun modifier(profil: Profil) = dao.modifier(profil)
    override suspend fun supprimer(profil: Profil) = dao.supprimer(profil)
}
