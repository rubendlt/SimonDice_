package com.example.myapplicationsimondice.data

import android.content.Context
import androidx.core.content.edit
import com.example.myapplicationsimondice.model.HighScore
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

/**
 * Fuente de datos local (LocalDataSource) para gestionar la persistencia de la Puntuación Máxima.
 * Utiliza SharedPreferences para almacenar datos simples (clave-valor).
 * 
 * Referencias:
 * - [Save key-value data](https://developer.android.com/training/data-storage/shared-preferences)
 */
class HighScoreLocalDataSource(context: Context) {

    // Inicializa SharedPreferences con un nombre de archivo específico para este componente.
    private val sharedPrefs = context.getSharedPreferences(
        "com.example.myapplicationsimondice.HIGH_SCORE_PREFS",
        Context.MODE_PRIVATE
    )

    companion object {
        // Claves constantes para SharedPreferences, evitando errores de tipeo.
        private const val KEY_SCORE = "high_score_round"
        private const val KEY_TIMESTAMP = "high_score_timestamp"
    }

    /**
     * Recupera el récord almacenado.
     * @return Objeto HighScore con los datos recuperados, o valores por defecto si no existen.
     */
    fun getHighScore(): HighScore {
        val score = sharedPrefs.getInt(KEY_SCORE, 0)
        // Usamos el operador Elvis (?: "") para garantizar que el timestamp nunca sea nulo.
        val timestamp = sharedPrefs.getString(KEY_TIMESTAMP, "") ?: ""
        return HighScore(score, timestamp)
    }

    /**
     * Guarda una nueva puntuación solo si supera el récord actual.
     * Guarda también la fecha y hora actual en formato ISO.
     * 
     * @param newScore La nueva puntuación obtenida por el jugador.
     */
    fun saveHighScore(newScore: Int) {
        val currentRecord = getHighScore()

        // Verifica si la nueva puntuación es un récord.
        if (newScore > currentRecord.score) {
            val now = LocalDateTime.now()
            // Formato ISO 8601 para la marca de tiempo, fácil de leer y parsear.
            val timestamp = now.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME)

            // 'edit' ejecuta un 'apply()' al finalizar el bloque, guardando de forma asíncrona.
            sharedPrefs.edit {
                putInt(KEY_SCORE, newScore)
                putString(KEY_TIMESTAMP, timestamp)
            }
        }
    }
}