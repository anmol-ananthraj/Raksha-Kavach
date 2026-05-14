package com.rakshakavach.worker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rakshakavach.worker.ui.Screen

@Composable
fun OnboardingScreen(navController: NavController) {
    var currentPage by remember { mutableStateOf(0) }
    val pages = listOf(
        OnboardingPageData(
            "Welcome to Raksha Kavach",
            "Your digital companion for workplace safety and compliance. Let's get started.",
            "🛡️"
        ),
        OnboardingPageData(
            "Guided Checklists",
            "Ensure you're using the right gear for every task. Never skip a safety step again.",
            "📋"
        ),
        OnboardingPageData(
            "Earn Safety Rewards",
            "Complete quizzes and maintain protocols to increase your safety score and earn recognition.",
            "⭐"
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = pages[currentPage].icon,
            fontSize = 80.sp
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Text(
            text = pages[currentPage].title,
            style = MaterialTheme.typography.headlineLarge,
            color = Color.White,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = pages[currentPage].description,
            style = MaterialTheme.typography.bodyLarge,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(pages.size) { index ->
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(if (index == currentPage) MaterialTheme.colorScheme.primary else Color.DarkGray)
                )
            }
        }
        
        Spacer(modifier = Modifier.height(48.dp))
        
        Button(
            onClick = {
                if (currentPage < pages.size - 1) {
                    currentPage++
                } else {
                    navController.navigate(Screen.LanguageSelection.route)
                }
            },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape = MaterialTheme.shapes.medium
        ) {
            Text(
                if (currentPage < pages.size - 1) "NEXT" else "GET STARTED",
                color = Color.Black,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

data class OnboardingPageData(val title: String, val description: String, val icon: String)
