package com.rakshakavach.worker.ui.screens

import android.net.Uri
import android.widget.VideoView
import android.view.Gravity
import android.widget.FrameLayout
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.rakshakavach.worker.R
import com.rakshakavach.worker.ui.Screen
import com.rakshakavach.worker.viewmodel.MainViewModel
import com.airbnb.lottie.compose.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChecklistScreen(navController: NavController, viewModel: MainViewModel, taskId: String) {
    val context = LocalContext.current
    val tasks by viewModel.tasks.collectAsState()
    val task = tasks.find { it.taskId == taskId }
    
    var currentStepIndex by remember { mutableStateOf(0) }
    var showRiskWarning by remember { mutableStateOf(false) }
    var showQuizDialog by remember { mutableStateOf(false) }

    val translatedTaskName = remember(taskId) {
        val resId = context.resources.getIdentifier("task_$taskId", "string", context.packageName)
        if (resId != 0) context.getString(resId) else task?.name ?: ""
    }

    val stepKeys = when(taskId) {
        "welding" -> listOf("step_welding_1", "step_welding_2", "step_welding_3", "step_welding_4", "step_welding_5")
        "height" -> listOf("step_height_1", "step_height_2", "step_height_3", "step_height_4", "step_height_5")
        "electrical" -> listOf("step_electrical_1", "step_electrical_2", "step_electrical_3", "step_electrical_4")
        "concrete" -> listOf("step_concrete_1", "step_concrete_2", "step_concrete_3", "step_concrete_4", "step_concrete_5")
        "excavation" -> listOf("step_excavation_1", "step_excavation_2", "step_excavation_3", "step_excavation_4")
        else -> listOf("mandatory_check")
    }

    val currentStepText = stringResource(context.resources.getIdentifier(stepKeys[currentStepIndex], "string", context.packageName))

    val mediaResId = remember(currentStepIndex) {
        context.resources.getIdentifier(stepKeys[currentStepIndex], "raw", context.packageName)
    }
    
    val lottieComposition by rememberLottieComposition(LottieCompositionSpec.RawRes(if (mediaResId != 0) mediaResId else R.raw.safety))
    val lottieProgress by animateLottieCompositionAsState(lottieComposition, iterations = LottieConstants.IterateForever)

    if (showRiskWarning) {
        RiskWarningDialog(
            stepName = currentStepText,
            onDismiss = { showRiskWarning = false },
            onConfirm = {
                showRiskWarning = false
                viewModel.updateSafetyScore(-10)
                if (currentStepIndex < stepKeys.size - 1) {
                    currentStepIndex++
                } else {
                    showQuizDialog = true
                }
            }
        )
    }

    if (showQuizDialog) {
        TakeQuizDialog(
            onTakeNow = {
                showQuizDialog = false
                navController.navigate(Screen.Quiz.createRoute(taskId))
            },
            onLater = {
                showQuizDialog = false
                navController.popBackStack()
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(translatedTaskName.uppercase(), fontWeight = FontWeight.Black) },
                navigationIcon = {
                    IconButton(onClick = { 
                        if (currentStepIndex > 0) {
                            currentStepIndex--
                        } else {
                            navController.popBackStack()
                        }
                    }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 24.dp, vertical = 16.dp)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF374151))
            ) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        stringResource(R.string.mandatory_check).uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        currentStepText,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White,
                        textAlign = TextAlign.Center,
                        lineHeight = 36.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        stringResource(R.string.step_x_of_y, currentStepIndex + 1, stepKeys.size),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.Gray,
                        textAlign = TextAlign.Center
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(280.dp)
                    .background(Color(0xFF1F2937), RoundedCornerShape(24.dp))
                    .border(1.dp, Color(0xFF374151), RoundedCornerShape(24.dp))
                    .clip(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                if (mediaResId != 0) {
                    AndroidView(
                        factory = { ctx ->
                            val frameLayout = FrameLayout(ctx)
                            val videoView = VideoView(ctx).apply {
                                val uri = Uri.parse("android.resource://${ctx.packageName}/$mediaResId")
                                setVideoURI(uri)
                                setOnPreparedListener { mp ->
                                    mp.isLooping = true
                                    // Use SCALE_TO_FIT to maintain natural aspect ratio and prevent compression
                                    mp.setVideoScalingMode(android.media.MediaPlayer.VIDEO_SCALING_MODE_SCALE_TO_FIT)
                                }
                                start()
                            }
                            val params = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.MATCH_PARENT
                            ).apply { gravity = Gravity.CENTER }
                            frameLayout.addView(videoView, params)
                            frameLayout
                        },
                        modifier = Modifier.fillMaxSize(),
                        update = { frameLayout ->
                            val videoView = frameLayout.getChildAt(0) as VideoView
                            val uri = Uri.parse("android.resource://${frameLayout.context.packageName}/$mediaResId")
                            videoView.setVideoURI(uri)
                            videoView.start()
                        }
                    )
                } else {
                    LottieAnimation(
                        composition = lottieComposition,
                        progress = { lottieProgress },
                        modifier = Modifier.size(220.dp)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))

            LinearProgressIndicator(
                progress = (currentStepIndex + 1).toFloat() / stepKeys.size,
                modifier = Modifier.fillMaxWidth().height(8.dp).background(Color(0xFF374151), RoundedCornerShape(4.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color.Transparent
            )
            
            Spacer(modifier = Modifier.weight(1f))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Button(
                    onClick = { showRiskWarning = true },
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.no), fontWeight = FontWeight.Bold, color = Color.White)
                }
                
                Button(
                    onClick = {
                        viewModel.completeTaskStep(taskId)
                        if (currentStepIndex < stepKeys.size - 1) {
                            currentStepIndex++
                        } else {
                            showQuizDialog = true
                        }
                    },
                    modifier = Modifier.weight(1f).height(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(stringResource(R.string.yes), fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun RiskWarningDialog(stepName: String, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1F2937),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.Warning, 
                    contentDescription = null, 
                    tint = Color(0xFFFFB4AB), 
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    stringResource(R.string.risk_warning_title),
                    color = Color.White,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    stringResource(R.string.risk_warning_desc, stepName),
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                // CENTERED BUTTONS
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onConfirm,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB4AB)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.understood), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.go_back), color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun TakeQuizDialog(onTakeNow: () -> Unit, onLater: () -> Unit) {
    Dialog(onDismissRequest = onLater) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF1F2937),
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    stringResource(R.string.task_completed),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    stringResource(R.string.daily_safety_drill),
                    color = Color.Gray,
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(modifier = Modifier.height(32.dp))
                
                // CENTERED BUTTONS
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onTakeNow,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.take_quiz_now), color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = onLater) {
                        Text(stringResource(R.string.later), color = Color.Gray, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
