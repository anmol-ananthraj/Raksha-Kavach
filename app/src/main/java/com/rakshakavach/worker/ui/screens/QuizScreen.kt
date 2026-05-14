package com.rakshakavach.worker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rakshakavach.worker.R
import com.rakshakavach.worker.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(navController: NavController, viewModel: MainViewModel, taskId: String) {
    var currentQuestionIndex by remember { mutableStateOf(0) }
    var selectedAnswerIndex by remember { mutableStateOf(-1) }
    var score by remember { mutableStateOf(0) }
    var isQuizFinished by remember { mutableStateOf(false) }

    // Localized Questions for all tasks
    val questions = when(taskId) {
        "welding" -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q1), listOf(stringResource(R.string.quiz_q1_o1), stringResource(R.string.quiz_q1_o2), stringResource(R.string.quiz_q1_o3), stringResource(R.string.quiz_q1_o4)), 1),
            QuizQuestion(stringResource(R.string.quiz_q2), listOf(stringResource(R.string.quiz_q2_o1), stringResource(R.string.quiz_q2_o2), stringResource(R.string.quiz_q2_o3), stringResource(R.string.quiz_q2_o4)), 1)
        )
        "height" -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q3), listOf(stringResource(R.string.quiz_q3_o1), stringResource(R.string.quiz_q3_o2), stringResource(R.string.quiz_q3_o3), stringResource(R.string.quiz_q3_o4)), 0),
            QuizQuestion(stringResource(R.string.quiz_q4), listOf(stringResource(R.string.quiz_q4_o1), stringResource(R.string.quiz_q4_o2), stringResource(R.string.quiz_q4_o3), stringResource(R.string.quiz_q4_o4)), 1)
        )
        "electrical" -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q_elec_1), listOf(stringResource(R.string.quiz_q_elec_1_o1), stringResource(R.string.quiz_q_elec_1_o2), stringResource(R.string.quiz_q_elec_1_o3), stringResource(R.string.quiz_q_elec_1_o4)), 1),
            QuizQuestion(stringResource(R.string.quiz_q_elec_2), listOf(stringResource(R.string.quiz_q_elec_2_o1), stringResource(R.string.quiz_q_elec_2_o2), stringResource(R.string.quiz_q_elec_2_o3), stringResource(R.string.quiz_q_elec_2_o4)), 1)
        )
        "concrete" -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q_conc_1), listOf(stringResource(R.string.quiz_q_conc_1_o1), stringResource(R.string.quiz_q_conc_1_o2), stringResource(R.string.quiz_q_conc_1_o3), stringResource(R.string.quiz_q_conc_1_o4)), 1)
        )
        "excavation" -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q_exca_1), listOf(stringResource(R.string.quiz_q_exca_1_o1), stringResource(R.string.quiz_q_exca_1_o2), stringResource(R.string.quiz_q_exca_1_o3), stringResource(R.string.quiz_q_exca_1_o4)), 0)
        )
        else -> listOf(
            QuizQuestion(stringResource(R.string.quiz_q1), listOf("A", "B", "C", "D"), 1)
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.quiz).uppercase(), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (isQuizFinished) {
            QuizResultSection(score, questions.size) {
                viewModel.submitQuizResult(taskId, score, questions.size)
                navController.popBackStack()
            }
        } else {
            val currentQuestion = questions[currentQuestionIndex]
            
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(24.dp)
            ) {
                Text(
                    "Question ${currentQuestionIndex + 1} of ${questions.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Text(
                    currentQuestion.question,
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White
                )
                
                Spacer(modifier = Modifier.height(32.dp))
                
                currentQuestion.options.forEachIndexed { index, option ->
                    val isSelected = selectedAnswerIndex == index
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp)
                            .background(
                                if (isSelected) Color(0x22FACC15) else MaterialTheme.colorScheme.surface,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF374151),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { selectedAnswerIndex = index }
                            .padding(20.dp)
                    ) {
                        Text(
                            option,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
                
                Spacer(modifier = Modifier.weight(1f))
                
                Button(
                    onClick = {
                        if (selectedAnswerIndex == currentQuestion.correctAnswerIndex) {
                            score++
                        }
                        
                        if (currentQuestionIndex < questions.size - 1) {
                            currentQuestionIndex++
                            selectedAnswerIndex = -1
                        } else {
                            isQuizFinished = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    enabled = selectedAnswerIndex != -1,
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Text(
                        if (currentQuestionIndex < questions.size - 1) stringResource(R.string.next_question) else stringResource(R.string.finish_quiz),
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun QuizResultSection(score: Int, total: Int, onFinish: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(stringResource(R.string.quiz_completed), style = MaterialTheme.typography.headlineLarge, color = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            stringResource(R.string.quiz_score_msg, score, total),
            textAlign = TextAlign.Center,
            color = Color.Gray
        )
        Spacer(modifier = Modifier.height(48.dp))
        Button(
            onClick = onFinish,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text(stringResource(R.string.finish), color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}

data class QuizQuestion(
    val question: String,
    val options: List<String>,
    val correctAnswerIndex: Int
)
