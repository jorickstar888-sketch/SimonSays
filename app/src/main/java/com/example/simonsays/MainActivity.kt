package com.example.simonsays

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.simonsays.ui.theme.SimonSaysTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SimonSaysTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SimonSaysGame(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun SimonSaysGame(modifier: Modifier = Modifier) {
    var sequence by remember { mutableStateOf(listOf<Int>()) }
    var userSequenceIndex by remember { mutableStateOf(0) }
    var highlightedIndex by remember { mutableStateOf<Int?>(null) }
    var isShowingSequence by remember { mutableStateOf(false) }
    var isGameOver by remember { mutableStateOf(false) }
    var grid by remember { mutableIntStateOf(3) }

    val coroutineScope = rememberCoroutineScope()

    val baseColor = Color.Gray
    val highlightColor = Color.Cyan

    suspend fun playSequence() {
        isShowingSequence = true
        delay(500)
        for (index in sequence) {
            highlightedIndex = index
            delay(600)
            highlightedIndex = null
            delay(200)
        }
        isShowingSequence = false
        userSequenceIndex = 0
    }

    fun startGame() {
        sequence = listOf((0 until grid * grid).random())
        isGameOver = false
        userSequenceIndex = 0
        coroutineScope.launch {
            playSequence()
        }
    }

    fun onSquareClick(index: Int) {
        if (isShowingSequence || isGameOver || sequence.isEmpty()) return

        coroutineScope.launch {
            highlightedIndex = index
            delay(200)
            if (highlightedIndex == index) {
                highlightedIndex = null
            }
        }

        if (index == sequence[userSequenceIndex]) {
            if (userSequenceIndex == sequence.size - 1) {
                isShowingSequence = true
                sequence = sequence + (0 until grid * grid).random()
                coroutineScope.launch {
                    playSequence()
                }
            } else {
                userSequenceIndex++
            }
        } else {
            isGameOver = true
        }
    }

    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (isGameOver) {
            Text(
                text = "Game Over",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Red,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        } else if (sequence.isNotEmpty()) {
            Text(
                text = if (isShowingSequence) {"Wait" } else  {"Repeat Sequence ${sequence.size} Square(s)"},
                fontSize = 24.sp,
                modifier = Modifier.padding(bottom = 20.dp)
            )
        }

        // Variable Grid
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
                for (row in 0 until grid) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        for (col in 0 until grid) {
                            val index = row * grid + col
                            Box(
                                Modifier
                                    .weight(1f)
                                    .padding(4.dp)
                                    .aspectRatio(1f)
                                    .background(if (highlightedIndex == index) highlightColor else baseColor)
                                    .clickable { onSquareClick(index) }
                            )
                        }
                    }
                }
        }

        Button(
            onClick = { startGame() },
            modifier = Modifier.padding(top = 40.dp),
            enabled = !isShowingSequence
        ) {
            Text(text = if (isGameOver) "Restart" else if (sequence.isEmpty()) "Start Game" else "Reset Game")
        }
        Slider(
            value = grid.toFloat(),
            onValueChange = {
                grid = it.toInt()
                // Reset state on grid change
                sequence = emptyList()
                isGameOver = false
                userSequenceIndex = 0
                highlightedIndex = null
                isShowingSequence = false
            },
            valueRange = 2f..6f,
            steps = 3,
            modifier = Modifier.padding(all = 40.dp)
        )
    }
}
