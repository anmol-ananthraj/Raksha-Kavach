package com.rakshakavach.worker.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.rakshakavach.worker.R
import com.rakshakavach.worker.ui.Screen
import java.util.*

@Composable
fun LanguageSelectionScreen(navController: NavController) {
    val context = LocalContext.current
    var selectedLanguage by remember { mutableStateOf("English") }
    val languages = listOf("English", "Hindi", "Kannada")
    
    // Key to force recomposition when locale changes
    var localeKey by remember { mutableStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Use key to force update of strings
        key(localeKey) {
            Text(
                text = stringResource(R.string.select_language),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Black,
                textAlign = TextAlign.Center
            )
            Text(
                text = stringResource(R.string.choose_language_desc),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 8.dp, bottom = 48.dp)
            )
        }

        languages.forEach { language ->
            LanguageCard(
                language = language,
                isSelected = selectedLanguage == language,
                onClick = { 
                    selectedLanguage = language
                    setLocale(context, language)
                    localeKey++ // Trigger recomposition
                }
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        Spacer(modifier = Modifier.height(48.dp))

        Button(
            onClick = { navController.navigate(Screen.Home.route) },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            key(localeKey) {
                Text(stringResource(R.string.continue_btn), color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

fun setLocale(context: Context, language: String) {
    val localeCode = when(language) {
        "Hindi" -> "hi"
        "Kannada" -> "kn"
        else -> "en"
    }
    val locale = Locale(localeCode)
    Locale.setDefault(locale)
    val config = context.resources.configuration
    config.setLocale(locale)
    context.resources.updateConfiguration(config, context.resources.displayMetrics)
}

@Composable
fun LanguageCard(language: String, isSelected: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .background(
                if (isSelected) Color(0x22FACC15) else MaterialTheme.colorScheme.surface,
                RoundedCornerShape(16.dp)
            )
            .border(
                1.dp,
                if (isSelected) MaterialTheme.colorScheme.primary else Color(0xFF374151),
                RoundedCornerShape(16.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val displayName = when(language) {
                "Hindi" -> "हिंदी (Hindi)"
                "Kannada" -> "ಕನ್ನಡ (Kannada)"
                else -> "English"
            }
            Text(
                text = displayName,
                color = if (isSelected) MaterialTheme.colorScheme.primary else Color.White,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold
            )
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
