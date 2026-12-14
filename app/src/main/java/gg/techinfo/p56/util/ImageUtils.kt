package gg.techinfo.p56.util

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Base64
import java.io.ByteArrayOutputStream

/** Bitmap -> texte Base64 (JPEG) pour le stocker dans la colonne "photo" de ROOM. */
fun encodeJpegToBase64(bitmap: Bitmap, qualite: Int = 85): String =
    try {
        val sortie = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, qualite, sortie)
        Base64.encodeToString(sortie.toByteArray(), Base64.NO_WRAP)
    } catch (e: Exception) {
        ""
    }

/** Texte Base64 -> Bitmap pour l'afficher. Retourne null si le texte est vide ou invalide. */
fun decodeBase64ToBitmap(base64: String): Bitmap? =
    try {
        if (base64.isBlank()) null
        else {
            val octets = Base64.decode(base64, Base64.DEFAULT)
            BitmapFactory.decodeByteArray(octets, 0, octets.size)
        }
    } catch (e: Exception) {
        null
    }
