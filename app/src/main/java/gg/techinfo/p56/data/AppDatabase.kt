package gg.techinfo.p56.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * La base de données ROOM. Contrairement à la démo (base en mémoire effacée à chaque
 * redémarrage), ici la base est PERSISTANTE : fichier "p56.db" sur le téléphone.
 */
@Database(entities = [Profil::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {

    abstract fun profilDao(): ProfilDao

    companion object {
        @Volatile
        private var instance: AppDatabase? = null

        // Singleton : une seule instance de la base pour toute l'application
        fun getDatabase(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "p56.db"
                ).build().also { instance = it }
            }
    }
}
