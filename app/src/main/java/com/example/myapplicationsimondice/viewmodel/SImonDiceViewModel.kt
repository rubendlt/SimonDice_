package com.example.myapplicationsimondice.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplicationsimondice.model.HighScore
import com.example.myapplicationsimondice.repository.HighScoreRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

// Enum para los estados del juego
enum class GameState {
    START, SHOWING_SEQUENCE, WAITING_INPUT, GAME_OVER
}

// Colores representados por enteros (0 a 3)
enum class SimonColor(val id: Int) {
    RED(0), GREEN(1), BLUE(2), YELLOW(3);
    
    companion object {
        fun fromId(id: Int) = entries.first { it.id == id }
    }
}

/**
 * ViewModel para gestionar la lógica del juego Simon Dice.
 * Sigue el patrón MVVM y utiliza LiveData para comunicar cambios a la UI.
 * 
 * Referencias:
 * - [ViewModel Overview](https://developer.android.com/topic/libraries/architecture/viewmodel)
 * - [LiveData Overview](https://developer.android.com/topic/libraries/architecture/livedata)
 */
class SimonDiceViewModel(private val repository: HighScoreRepository) : ViewModel() {
    
    // Datos de la Puntuación Máxima (Record)
    private val _highScore = MutableLiveData<HighScore>()
    val highScore: LiveData<HighScore> get() = _highScore

    // Datos de la Lógica del Juego
    private val _sequence = MutableLiveData<List<SimonColor>>(emptyList())
    val sequence: LiveData<List<SimonColor>> get() = _sequence

    private val _gameState = MutableLiveData(GameState.START)
    val gameState: LiveData<GameState> get() = _gameState

    private val _currentRound = MutableLiveData(0)
    val currentRound: LiveData<Int> get() = _currentRound
    
    // Para mostrar qué color está activo actualmente (iluminado)
    private val _activeColor = MutableLiveData<SimonColor?>()
    val activeColor: LiveData<SimonColor?> get() = _activeColor

    private var playerInputIndex = 0

    init {
        loadHighScore()
    }

    /**
     * Carga el récord actual desde el repositorio.
     */
    private fun loadHighScore() {
        _highScore.value = repository.getRecord()
    }

    /**
     * Inicia una nueva partida, reseteando la secuencia y el estado.
     */
    fun startGame() {
        _sequence.value = emptyList()
        _currentRound.value = 0
        _gameState.value = GameState.SHOWING_SEQUENCE
        addToSequence()
    }
    
    /**
     * Añade un nuevo color aleatorio a la secuencia y actualiza la ronda.
     */
    private fun addToSequence() {
        val newColor = SimonColor.fromId(Random.nextInt(4))
        val currentList = _sequence.value.orEmpty().toMutableList()
        currentList.add(newColor)
        _sequence.value = currentList
        _currentRound.value = currentList.size
        
        showSequence()
    }
    
    /**
     * Muestra la secuencia de colores al usuario iluminándolos uno por uno.
     * Utiliza corrutinas para manejar los retrasos sin bloquear el hilo principal.
     */
    private fun showSequence() {
        viewModelScope.launch {
            _gameState.value = GameState.SHOWING_SEQUENCE
            delay(1000) // Retraso inicial antes de mostrar
            
            _sequence.value?.forEach { color ->
                _activeColor.value = color
                delay(500) // Tiempo de encendido
                _activeColor.value = null
                delay(300) // Retraso entre colores
            }
            
            playerInputIndex = 0
            _gameState.value = GameState.WAITING_INPUT
        }
    }

    /**
     * Procesa la entrada del usuario (color pulsado).
     * Verifica si es correcto con respecto a la secuencia actual.
     * 
     * @param color El color pulsado por el usuario.
     */
    fun inputColor(color: SimonColor) {
        if (_gameState.value != GameState.WAITING_INPUT) return

        val currentSequence = _sequence.value ?: return
        
        // Ilumina brevemente el color pulsado
        viewModelScope.launch {
            _activeColor.value = color
            delay(200)
            _activeColor.value = null
        }

        if (color == currentSequence[playerInputIndex]) {
            playerInputIndex++
            
            if (playerInputIndex == currentSequence.size) {
                // El jugador completó la secuencia correctamente
                viewModelScope.launch {
                    delay(500)
                    addToSequence()
                }
            }
        } else {
            // Juego Terminado
            _gameState.value = GameState.GAME_OVER
            checkAndSaveNewHighScore(_currentRound.value ?: 0)
        }
    }

    /**
     * Verifica si la puntuación actual es un nuevo récord y lo guarda si es así.
     */
    private fun checkAndSaveNewHighScore(score: Int) {
        repository.updateRecord(score)
        loadHighScore()
    }
}