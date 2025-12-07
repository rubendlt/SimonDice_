package com.example.myapplicationsimondice.view

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.myapplicationsimondice.data.HighScoreLocalDataSource
import com.example.myapplicationsimondice.repository.HighScoreRepository
import com.example.myapplicationsimondice.ui.theme.MyApplicationSImonDiceTheme
import com.example.myapplicationsimondice.viewmodel.GameState
import com.example.myapplicationsimondice.viewmodel.SimonColor
import com.example.myapplicationsimondice.viewmodel.SimonDiceViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        
        // Manual Dependency Injection
        val dataSource = HighScoreLocalDataSource(applicationContext)
        val repository = HighScoreRepository(dataSource)
        val viewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return SimonDiceViewModel(repository) as T
            }
        }
        val viewModel = ViewModelProvider(this, viewModelFactory)[SimonDiceViewModel::class.java]

        setContent {
            MyApplicationSImonDiceTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SimonGameScreen(
                        viewModel = viewModel,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SimonGameScreen(viewModel: SimonDiceViewModel, modifier: Modifier = Modifier) {
    val gameState by viewModel.gameState.observeAsState(GameState.START)
    val currentRound by viewModel.currentRound.observeAsState(0)
    val highScore by viewModel.highScore.observeAsState()
    val activeColor by viewModel.activeColor.observeAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Simon Says",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Status Text
        Text(
            text = when (gameState) {
                GameState.START -> "Press Start to Play"
                GameState.SHOWING_SEQUENCE -> "Watch carefully..."
                GameState.WAITING_INPUT -> "Your Turn!"
                GameState.GAME_OVER -> "Game Over!"
            },
            fontSize = 20.sp,
            color = if (gameState == GameState.GAME_OVER) Color.Red else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 8.dp)
        )

        // Score Display
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Text(text = "Round: $currentRound")
            Text(text = "High Score: ${highScore?.score ?: 0}")
        }

        // Game Board (2x2 Grid)
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                SimonButton(
                    color = SimonColor.RED,
                    activeColor = activeColor,
                    enabled = gameState == GameState.WAITING_INPUT,
                    onClick = { viewModel.inputColor(SimonColor.RED) }
                )
                Spacer(modifier = Modifier.width(16.dp))
                SimonButton(
                    color = SimonColor.GREEN,
                    activeColor = activeColor,
                    enabled = gameState == GameState.WAITING_INPUT,
                    onClick = { viewModel.inputColor(SimonColor.GREEN) }
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row {
                SimonButton(
                    color = SimonColor.BLUE,
                    activeColor = activeColor,
                    enabled = gameState == GameState.WAITING_INPUT,
                    onClick = { viewModel.inputColor(SimonColor.BLUE) }
                )
                Spacer(modifier = Modifier.width(16.dp))
                SimonButton(
                    color = SimonColor.YELLOW,
                    activeColor = activeColor,
                    enabled = gameState == GameState.WAITING_INPUT,
                    onClick = { viewModel.inputColor(SimonColor.YELLOW) }
                )
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Start / Restart Button
        if (gameState == GameState.START || gameState == GameState.GAME_OVER) {
            Button(
                onClick = { viewModel.startGame() },
                modifier = Modifier.fillMaxWidth(0.5f)
            ) {
                Text(text = if (gameState == GameState.START) "Start Game" else "Play Again")
            }
        }
    }
}

@Composable
fun SimonButton(
    color: SimonColor,
    activeColor: SimonColor?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    val baseColor = when (color) {
        SimonColor.RED -> Color.Red
        SimonColor.GREEN -> Color.Green
        SimonColor.BLUE -> Color.Blue
        SimonColor.YELLOW -> Color.Yellow
    }
    
    val displayColor = if (activeColor == color) {
        baseColor 
    } else {
        baseColor.copy(alpha = 0.3f) 
    }

    Box(
        modifier = Modifier
            .size(120.dp)
            .clip(CircleShape)
            .background(displayColor)
            .clickable(enabled = enabled) { onClick() }
    )
}