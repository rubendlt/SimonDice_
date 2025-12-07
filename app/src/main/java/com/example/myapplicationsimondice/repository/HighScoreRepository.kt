package com.example.myapplicationsimondice.repository

import com.example.myapplicationsimondice.data.HighScoreLocalDataSource
import com.example.myapplicationsimondice.model.HighScore

/**
 * Repositorio para gestionar los datos de la Puntuación Máxima (High Score).
 * Actúa como intermediario entre la fuente de datos (DataSource) y el ViewModel.
 * 
 * Referencias:
 * - [App Architecture Guide](https://developer.android.com/topic/architecture)
 */
class HighScoreRepository(private val localDataSource: HighScoreLocalDataSource) {

    /**
     * Obtiene el récord actual almacenado.
     * @return El objeto HighScore con la puntuación y fecha.
     */
    fun getRecord(): HighScore {
        return localDataSource.getHighScore()
    }

    /**
     * Actualiza el récord si la nueva puntuación es mayor.
     * (La lógica de comprobación se delega al DataSource en esta implementación).
     * @param score La nueva puntuación potencial.
     */
    fun updateRecord(score: Int) {
        localDataSource.saveHighScore(score)
    }
}