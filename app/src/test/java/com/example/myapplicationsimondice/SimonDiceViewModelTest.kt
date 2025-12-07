package com.example.myapplicationsimondice

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.example.myapplicationsimondice.model.HighScore
import com.example.myapplicationsimondice.repository.HighScoreRepository
import com.example.myapplicationsimondice.viewmodel.GameState
import com.example.myapplicationsimondice.viewmodel.SimonDiceViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.mock
import org.mockito.Mockito.`when`
import org.mockito.kotlin.verify

/**
 * Tests unitarios para [SimonDiceViewModel].
 * Referencias:
 * - [Testing ViewModels](https://developer.android.com/topic/libraries/architecture/viewmodel#testing)
 * - [Coroutines Testing](https://developer.android.com/kotlin/coroutines/test)
 */
@ExperimentalCoroutinesApi
class SimonDiceViewModelTest {

    // Regla para intercambiar el ejecutor en segundo plano utilizado por los Componentes de Arquitectura 
    // por uno diferente que ejecuta cada tarea de forma síncrona.
    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    private lateinit var viewModel: SimonDiceViewModel
    private lateinit var repository: HighScoreRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        // Establecer el despachador Main al despachador de prueba
        Dispatchers.setMain(testDispatcher)
        
        // Simular (Mock) el repositorio
        repository = mock(HighScoreRepository::class.java)
        
        // Definir el comportamiento (Stub) del método getRecord
        `when`(repository.getRecord()).thenReturn(HighScore(5, "2023-10-27T10:00:00"))
        
        viewModel = SimonDiceViewModel(repository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `el estado inicial es correcto`() {
        assertEquals(GameState.START, viewModel.gameState.value)
        assertEquals(0, viewModel.currentRound.value)
        assertEquals(5, viewModel.highScore.value?.score)
    }

    @Test
    fun `startGame cambia el estado a SHOWING_SEQUENCE`() {
        viewModel.startGame()
        // Nota: Debido a los retrasos (delays) de las corrutinas, necesitaríamos avanzar el tiempo 
        // para probar completamente el flujo, pero comprobar el activador inicial es suficiente para este test unitario.
        assertEquals(GameState.SHOWING_SEQUENCE, viewModel.gameState.value)
        assertEquals(1, viewModel.sequence.value?.size)
    }
}