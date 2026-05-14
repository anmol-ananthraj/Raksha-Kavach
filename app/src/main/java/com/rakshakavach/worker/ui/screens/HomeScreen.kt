package com.rakshakavach.worker.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.rakshakavach.worker.R
import com.rakshakavach.worker.data.local.TaskProgress
import com.rakshakavach.worker.ui.Screen
import com.rakshakavach.worker.viewmodel.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(navController: NavController, viewModel: MainViewModel) {
    val tasks by viewModel.tasks.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    var showAddTaskDialog by remember { mutableStateOf(false) }

    if (showAddTaskDialog) {
        AddTaskDialog(
            onDismiss = { showAddTaskDialog = false },
            onTaskAdded = { id, name, category ->
                viewModel.addTask(id, name, category)
                showAddTaskDialog = false
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(R.string.app_name).uppercase(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary
                    )
                },
                actions = {
                    IconButton(onClick = { /* TODO: Notifications */ }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = Color.Gray)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            RakshaBottomBar(navController)
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        // Use LazyColumn for efficient scrolling of all content
        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                UserSection(userProfile?.name ?: stringResource(R.string.worker_placeholder), userProfile?.safetyScore ?: 100)
            }

            item {
                SectionHeader(stringResource(R.string.assigned_tasks)) {
                    showAddTaskDialog = true
                }
            }

            // Task list items
            items(tasks) { task ->
                TaskCard(
                    task = task,
                    onClick = { navController.navigate(Screen.Checklist.createRoute(task.taskId)) },
                    onDelete = { viewModel.removeTask(task.taskId) }
                )
            }

            item {
                QuizTeaser {
                    navController.navigate(Screen.Quiz.createRoute("daily"))
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun UserSection(name: String, score: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                stringResource(R.string.personnel_dashboard).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Color.Gray,
                letterSpacing = 1.sp
            )
            Text(
                stringResource(R.string.welcome_back, name),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White
            )
            Text(
                stringResource(R.string.safety_compliance_optimal),
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
        
        SafetyScoreRing(score)
    }
}

@Composable
fun SafetyScoreRing(score: Int) {
    // Animated progress for the ring
    val animatedScore by animateFloatAsState(
        targetValue = score.toFloat(),
        animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
        label = "scoreAnimation"
    )

    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(100.dp)) {
        Canvas(modifier = Modifier.size(80.dp)) {
            // Background track
            drawCircle(
                color = Color(0xFF1F2937),
                style = Stroke(width = 8.dp.toPx())
            )
            // Animated yellow progress arc
            drawArc(
                color = Color(0xFFFACC15),
                startAngle = -90f,
                sweepAngle = (animatedScore / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Displaying the animated whole number
            Text("${animatedScore.toInt()}%", color = Color(0xFFFACC15), fontWeight = FontWeight.Black, fontSize = 20.sp)
            Text(stringResource(R.string.safety_score).uppercase(), color = Color.Gray, fontSize = 8.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun SectionHeader(title: String, onAddClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .width(4.dp)
                .height(24.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(2.dp))
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(modifier = Modifier.weight(1f))
        IconButton(
            onClick = onAddClick,
            modifier = Modifier
                .size(40.dp)
                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add", tint = Color.Black)
        }
    }
}

@Composable
fun TaskCard(task: TaskProgress, onClick: () -> Unit, onDelete: () -> Unit) {
    val context = LocalContext.current
    val translatedName = remember(task.taskId) {
        val resId = context.resources.getIdentifier("task_${task.taskId}", "string", context.packageName)
        if (resId != 0) context.getString(resId) else task.name
    }
    val translatedCategory = remember(task.category) {
        val resId = context.resources.getIdentifier("cat_${task.category.lowercase()}", "string", context.packageName)
        if (resId != 0) context.getString(resId) else task.category
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFF374151))
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(translatedName, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                    Text(translatedCategory, style = MaterialTheme.typography.bodyMedium, color = Color.Gray)
                }
                Row {
                    Icon(
                        imageVector = when(task.taskId) {
                            "welding" -> Icons.Default.PrecisionManufacturing
                            "height" -> Icons.Default.Height
                            "electrical" -> Icons.Default.ElectricBolt
                            else -> Icons.Default.Build
                        },
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    IconButton(onClick = onDelete, modifier = Modifier.size(24.dp)) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Gray, modifier = Modifier.size(18.dp))
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stringResource(R.string.progress), style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                Text(stringResource(R.string.modules, task.completedSteps, task.totalSteps), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            }
            
            Spacer(modifier = Modifier.height(8.dp))
            
            LinearProgressIndicator(
                progress = task.completedSteps.toFloat() / task.totalSteps.toFloat(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = MaterialTheme.colorScheme.primary,
                trackColor = Color(0xFF374151)
            )
        }
    }
}

@Composable
fun QuizTeaser(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0x11FACC15), RoundedCornerShape(16.dp))
            .border(1.dp, Color(0x33FACC15), RoundedCornerShape(16.dp))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(Color(0x22FACC15), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Quiz, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.daily_safety_drill), style = MaterialTheme.typography.headlineSmall, color = Color.White)
                Text(stringResource(R.string.complete_quiz_badges), style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }
            Button(
                onClick = onClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF374151)),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(stringResource(R.string.start_now).uppercase(), style = MaterialTheme.typography.labelSmall, color = Color.White)
            }
        }
    }
}

@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onTaskAdded: (String, String, String) -> Unit) {
    val availableTasks = listOf(
        Triple("welding", R.string.task_welding, R.string.cat_industrial),
        Triple("height", R.string.task_height, R.string.cat_safety),
        Triple("electrical", R.string.task_electrical, R.string.cat_maintenance),
        Triple("concrete", R.string.task_concrete, R.string.cat_construction),
        Triple("excavation", R.string.task_excavation, R.string.cat_infrastructure)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_task_title), color = Color.White, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                availableTasks.forEach { (id, nameRes, catRes) ->
                    val name = stringResource(nameRes)
                    val cat = stringResource(catRes)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF374151), RoundedCornerShape(12.dp))
                            .clickable { onTaskAdded(id, name, cat) }
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(name, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(cat, color = Color.Gray, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.cancel), color = MaterialTheme.colorScheme.primary)
            }
        },
        containerColor = Color(0xFF1F2937),
        shape = RoundedCornerShape(24.dp)
    )
}

@Composable
fun RakshaBottomBar(navController: NavController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = Color(0xFF1F2937),
        tonalElevation = 8.dp,
        modifier = Modifier.height(80.dp)
    ) {
        val navItems = listOf(
            Triple(stringResource(R.string.home), Screen.Home.route, Icons.Default.Home),
            Triple(stringResource(R.string.incident_logging), Screen.IncidentLog.route, Icons.Default.Warning)
        )
        
        navItems.forEach { (label, route, icon) ->
            NavigationBarItem(
                selected = currentRoute == route,
                onClick = { 
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(Screen.Home.route) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                icon = { Icon(icon, contentDescription = label) },
                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = Color(0xFFFACC15),
                    selectedTextColor = Color(0xFFFACC15),
                    unselectedIconColor = Color.Gray,
                    unselectedTextColor = Color.Gray,
                    indicatorColor = Color(0x22FACC15)
                )
            )
        }
    }
}
