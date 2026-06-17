package com.example.fp_ppb_b_v_xedoc.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.fp_ppb_b_v_xedoc.data.ExerciseCatalog
import com.example.fp_ppb_b_v_xedoc.data.model.EditableExercise
import com.example.fp_ppb_b_v_xedoc.data.model.WorkoutLogWithExercises
import com.example.fp_ppb_b_v_xedoc.ui.viewmodel.GymViewModel
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import kotlin.math.max

// ── Palette ───────────────────────────────────────────────────────────────────

private val GymGreen      = Color(0xFFBEF264)
private val GymDark       = Color(0xFF1C1C1C)
private val GymRed        = Color(0xFFEF4444)
private val GymDarkGreen  = Color(0xFF365314)
private val GymGreenSoft  = Color(0xFFECFCCB) // very light green for subtle fills
private val GymSurface    = Color(0xFFF8FAFC) // off-white card surface
private val GymBorder     = Color(0xFFE5E7EB) // subtle border

// ── LOGIN ─────────────────────────────────────────────────────────────────────

@Composable
fun LoginScreen(
    viewModel: GymViewModel,
    onLogin: (String, String) -> Unit,
    onRegister: () -> Unit
) {
    val message  by viewModel.authMessage.collectAsState()
    var identity by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPw   by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Column(Modifier.padding(horizontal = 24.dp, vertical = 20.dp)) {
                Button(
                    onClick = { onLogin(identity, password) },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDark)
                ) {
                    Text("Log In", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onRegister,
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text("Create Account", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(64.dp))

            // App logo
            Box(
                Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .background(GymGreen),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.FitnessCenter, null,
                    tint = GymDark, modifier = Modifier.size(44.dp)
                )
            }
            Spacer(Modifier.height(22.dp))

            Text(
                "Welcome Back",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Sign in to continue your fitness journey",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(40.dp))

            OutlinedTextField(
                value = identity,
                onValueChange = { identity = it },
                label = { Text("Username or Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(14.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ showPw = !showPw }) {
                        Icon(
                            if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility, null
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            message?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ── REGISTER ──────────────────────────────────────────────────────────────────

@Composable
fun RegisterScreen(
    viewModel: GymViewModel,
    onRegister: (String, String, String, String?) -> Unit,
    onBack: () -> Unit
) {
    val message    by viewModel.authMessage.collectAsState()
    var username   by remember { mutableStateOf("") }
    var email      by remember { mutableStateOf("") }
    var password   by remember { mutableStateOf("") }
    var confirm    by remember { mutableStateOf("") }
    var showPw     by remember { mutableStateOf(false) }
    var showCf     by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 20.dp)) {
                Button(
                    onClick = {
                        if (password != confirm) {
                            localError = "Passwords do not match."
                        } else {
                            localError = null
                            onRegister(email, username, password, null)
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GymDark)
                ) {
                    Text("Create Account", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    ) { pad ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(12.dp))
            Row(Modifier.fillMaxWidth()) {
                IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            }
            Spacer(Modifier.height(8.dp))
            Text(
                "Create Account",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "Fill in your details to get started",
                color = Color.Gray,
                style = MaterialTheme.typography.bodyMedium
            )
            Spacer(Modifier.height(28.dp))

            OutlinedTextField(
                username, { username = it },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                email, { email = it },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                password, { password = it },
                label = { Text("Password") },
                singleLine = true,
                visualTransformation = if (showPw) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ showPw = !showPw }) {
                        Icon(
                            if (showPw) Icons.Default.VisibilityOff else Icons.Default.Visibility, null
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                confirm, { confirm = it },
                label = { Text("Confirm Password") },
                singleLine = true,
                visualTransformation = if (showCf) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton({ showCf = !showCf }) {
                        Icon(
                            if (showCf) Icons.Default.VisibilityOff else Icons.Default.Visibility, null
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            (localError ?: message)?.let {
                Spacer(Modifier.height(10.dp))
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}

// ── MAIN SCAFFOLD (Home / History / Profile tabs) ─────────────────────────────

private enum class MainTab { HOME, HISTORY, PROFILE }

@Composable
fun MainScaffold(
    viewModel: GymViewModel,
    onAddPlan: () -> Unit,
    onEditPlan: (String) -> Unit,
    onStartWorkout: (String) -> Unit,
    onLogout: () -> Unit
) {
    var tab by remember { mutableStateOf(MainTab.HOME) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                NavigationBarItem(
                    selected = tab == MainTab.HOME,
                    onClick  = { tab = MainTab.HOME },
                    icon     = { Icon(Icons.Default.Home, "Home") },
                    label    = { Text("Home") }
                )
                NavigationBarItem(
                    selected = tab == MainTab.HISTORY,
                    onClick  = { tab = MainTab.HISTORY },
                    icon     = { Icon(Icons.Default.Refresh, "History") },
                    label    = { Text("History") }
                )
                NavigationBarItem(
                    selected = tab == MainTab.PROFILE,
                    onClick  = { tab = MainTab.PROFILE },
                    icon     = { Icon(Icons.Default.Person, "Profile") },
                    label    = { Text("Profile") }
                )
            }
        }
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            when (tab) {
                MainTab.HOME    -> HomeTabContent(viewModel, onAddPlan, onEditPlan, onStartWorkout)
                MainTab.HISTORY -> HistoryTabContent(viewModel)
                MainTab.PROFILE -> ProfileTabContent(viewModel, onLogout)
            }
        }
    }
}

// ── HOME TAB ──────────────────────────────────────────────────────────────────

@Composable
private fun HomeTabContent(
    viewModel: GymViewModel,
    onAdd: () -> Unit,
    onEdit: (String) -> Unit,
    onStart: (String) -> Unit
) {
    val user  by viewModel.activeUser.collectAsState()
    val plans by viewModel.plans.collectAsState()
    val stats by viewModel.stats.collectAsState()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Greeting header
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Hello, ${user?.username ?: "Athlete"}",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        "Ready to train today?",
                        color = Color.Gray,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Box(
                    Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GymGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FitnessCenter, null,
                        tint = GymDark, modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(Modifier.height(20.dp))

            // Plans section header
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Workout Plans",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Button(
                    onClick = onAdd,
                    colors = ButtonDefaults.buttonColors(containerColor = GymGreen),
                    shape = RoundedCornerShape(20.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = GymDark, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("New Plan", color = GymDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }

        if (plans.isEmpty()) {
            item {
                EmptyState(
                    icon     = Icons.Default.FitnessCenter,
                    title    = "No workout plans yet",
                    subtitle = "Tap \"New Plan\" to create your first workout"
                )
            }
        } else {
            items(plans) { plan ->
                Card(
                    modifier  = Modifier.fillMaxWidth().clickable { onStart(plan.id) },
                    colors    = CardDefaults.cardColors(containerColor = GymGreen),
                    shape     = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                plan.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GymDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(Modifier.height(2.dp))
                            Text(
                                plan.modifiedAt.formatDate(),
                                style = MaterialTheme.typography.bodySmall,
                                color = GymDarkGreen
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = { onEdit(plan.id) },
                                contentPadding = PaddingValues(horizontal = 8.dp)
                            ) {
                                Text("Edit", color = GymDark, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                            }
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = GymDark)
                        }
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            HorizontalDivider(color = GymBorder)
            Spacer(Modifier.height(12.dp))
            Text(
                "Statistics",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            if (stats.isEmpty()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Complete a workout to see your stats here",
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        items(stats) { stat ->
            Card(
                Modifier.fillMaxWidth(),
                colors    = CardDefaults.cardColors(containerColor = GymSurface),
                shape     = RoundedCornerShape(12.dp),
                border    = BorderStroke(1.dp, GymBorder),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            stat.exercise,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            "${stat.workout}  ·  ${stat.week}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            "${stat.volume} kg",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GymDarkGreen
                        )
                        Text(
                            "volume",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(8.dp)) }
    }
}

// ── HISTORY TAB ───────────────────────────────────────────────────────────────

@Composable
private fun HistoryTabContent(viewModel: GymViewModel) {
    val logs   by viewModel.logs.collectAsState()
    val detail by viewModel.selectedLog.collectAsState()
    var openId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(openId) { openId?.let { viewModel.loadLog(it) } }

    if (openId != null) {
        HistoryDetailView(detail, onBack = { openId = null })
    } else {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    "Workout History",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "${logs.size} session${if (logs.size != 1) "s" else ""} recorded",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(Modifier.height(8.dp))
            }

            if (logs.isEmpty()) {
                item {
                    EmptyState(
                        icon     = Icons.Default.Refresh,
                        title    = "No workouts yet",
                        subtitle = "Your completed workouts will appear here"
                    )
                }
            } else {
                items(logs) { log ->
                    Card(
                        modifier  = Modifier.fillMaxWidth().clickable { openId = log.id },
                        colors    = CardDefaults.cardColors(containerColor = GymGreen),
                        shape     = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text(
                                    log.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = GymDark,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.CalendarToday, null,
                                            tint = GymDarkGreen, modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            log.completeAt.formatDate(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GymDarkGreen
                                        )
                                    }
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.AccessTime, null,
                                            tint = GymDarkGreen, modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            log.duration.formatDuration(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = GymDarkGreen
                                        )
                                    }
                                }
                            }
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = GymDark)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

@Composable
private fun HistoryDetailView(detail: WorkoutLogWithExercises?, onBack: () -> Unit) {
    Column(Modifier.fillMaxSize()) {
        // Top bar
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") }
            Text(
                detail?.log?.name ?: "",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        LazyColumn(
            Modifier.fillMaxSize().padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                // Summary card
                Card(
                    Modifier.fillMaxWidth(),
                    colors    = CardDefaults.cardColors(containerColor = GymGreen),
                    shape     = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        detail?.log?.let {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.CalendarToday, null,
                                    tint = GymDark, modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    it.completeAt.formatDate(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = GymDark
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    Icons.Default.AccessTime, null,
                                    tint = GymDark, modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    it.duration.formatDuration(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium,
                                    color = GymDark
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))

                // Table header
                Surface(
                    color = GymSurface,
                    shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                    border = BorderStroke(1.dp, GymBorder)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Text("Type",     Modifier.weight(1.2f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Name",     Modifier.weight(2f),   fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Wt\n(kg)", Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Reps",    Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Sets",    Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }

            items(detail?.exercises.orEmpty()) { ex ->
                val completed = ex.setsCompleted > 0
                val bg        = if (completed) GymGreen else Color(0xFFFEE2E2)
                val txtColor  = if (completed) GymDark   else Color(0xFF991B1B)
                Card(
                    Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = bg),
                    shape  = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ex.type,                    Modifier.weight(1.2f), color = txtColor, fontSize = 11.sp)
                        Text(ex.exerciseName,            Modifier.weight(2f),   color = txtColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("${ex.weights}",            Modifier.weight(0.8f), color = txtColor, fontSize = 11.sp)
                        Text("${ex.reps}",               Modifier.weight(0.8f), color = txtColor, fontSize = 11.sp)
                        Text("${ex.setsCompleted}",      Modifier.weight(0.8f), color = txtColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

// ── PROFILE TAB ───────────────────────────────────────────────────────────────

@Composable
private fun ProfileTabContent(viewModel: GymViewModel, onLogout: () -> Unit) {
    val user    by viewModel.activeUser.collectAsState()
    val message by viewModel.profileMessage.collectAsState()
    var username by remember(user?.id) { mutableStateOf(user?.username.orEmpty()) }
    var email    by remember(user?.id) { mutableStateOf(user?.email.orEmpty()) }
    var dob      by remember(user?.id) { mutableStateOf(user?.dateOfBirth.orEmpty()) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Avatar + name
            Column(
                Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(Modifier.height(12.dp))
                Box(
                    Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(GymGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Person, null, tint = GymDark, modifier = Modifier.size(52.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text(
                    user?.username ?: "Athlete",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    user?.email ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray
                )
                Spacer(Modifier.height(16.dp))
            }
        }

        item {
            HorizontalDivider(color = GymBorder)
            Spacer(Modifier.height(8.dp))
            Text(
                "Personal Information",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.Gray
            )
            Spacer(Modifier.height(10.dp))
        }

        item {
            OutlinedTextField(
                username, { username = it },
                label = { Text("Username") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                email, { email = it },
                label = { Text("Email") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }
        item {
            OutlinedTextField(
                dob, { dob = it },
                label = { Text("Date of Birth") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        user?.let { u ->
            item {
                OutlinedTextField(
                    value = u.id.take(8),
                    onValueChange = {},
                    label = { Text("User ID") },
                    readOnly = true,
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        message?.let {
            item {
                Text(
                    it,
                    color = if (it.contains("updated", ignoreCase = true))
                        Color(0xFF16A34A) else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }

        item {
            Spacer(Modifier.height(4.dp))
            Button(
                onClick   = { viewModel.updateProfile(username, email, dob) },
                modifier  = Modifier.fillMaxWidth().height(52.dp),
                shape     = RoundedCornerShape(16.dp),
                colors    = ButtonDefaults.buttonColors(containerColor = GymGreen)
            ) {
                Text("Save Changes", color = GymDark, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(10.dp))
            OutlinedButton(
                onClick = { viewModel.logout(); onLogout() },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(16.dp),
                border   = BorderStroke(1.dp, GymRed)
            ) {
                Text("Log Out", color = GymRed, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

// ── PLAN EDITOR ───────────────────────────────────────────────────────────────

@Composable
fun PlanEditorScreen(viewModel: GymViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val state by viewModel.editorState.collectAsState()
    var editingIndex by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp)) {
                Button(
                    onClick   = { viewModel.savePlan(onSaved) },
                    modifier  = Modifier.fillMaxWidth().height(54.dp),
                    shape     = RoundedCornerShape(16.dp),
                    colors    = ButtonDefaults.buttonColors(containerColor = GymDark)
                ) {
                    Text(
                        if (state.planId == null) "Create Plan" else "Save Changes",
                        color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp
                    )
                }
            }
        }
    ) { pad ->
        LazyColumn(
            Modifier.fillMaxSize().padding(pad),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                // Header
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterStart) {
                    IconButton(onBack) { Icon(Icons.Default.ArrowBack, "Back") }
                    Text(
                        if (state.planId == null) "New Workout Plan" else "Edit Workout Plan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    state.name, viewModel::setPlanName,
                    label = { Text("Workout Title") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                state.message?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            item {
                Button(
                    onClick   = viewModel::addExerciseRow,
                    modifier  = Modifier.fillMaxWidth().height(48.dp),
                    colors    = ButtonDefaults.buttonColors(containerColor = GymGreen),
                    shape     = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.Add, null, tint = GymDark, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Add Exercise", color = GymDark, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }
            }

            if (state.rows.isEmpty()) {
                item {
                    EmptyState(
                        icon     = Icons.Default.FitnessCenter,
                        title    = "No exercises added",
                        subtitle = "Tap \"Add Exercise\" to build your workout plan"
                    )
                }
            }

            itemsIndexed(state.rows) { i, row ->
                val imageRes = ExerciseCatalog.option(row.type, row.exerciseName).imageRes
                Card(
                    Modifier.fillMaxWidth(),
                    shape     = RoundedCornerShape(14.dp),
                    colors    = CardDefaults.cardColors(containerColor = GymSurface),
                    border    = BorderStroke(1.dp, GymBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Exercise image
                        Image(
                            painter = painterResource(imageRes),
                            contentDescription = row.exerciseName,
                            modifier = Modifier
                                .size(72.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color.White),
                            contentScale = ContentScale.Fit
                        )
                        // Details
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                row.exerciseName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                row.type,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.Gray
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                InfoChip("${row.weight} kg")
                                InfoChip("${row.sets} sets")
                                InfoChip("${row.reps} reps")
                            }
                        }
                        // Action icon buttons
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            IconButton(
                                onClick = { editingIndex = i },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Edit, "Edit exercise", tint = GymDark, modifier = Modifier.size(18.dp))
                            }
                            IconButton(
                                onClick = { viewModel.removeExerciseRow(i) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Default.Delete, "Remove exercise", tint = GymRed, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }

    editingIndex?.let { idx ->
        if (idx < state.rows.size) {
            ExerciseEditorDialog(
                row      = state.rows[idx],
                onChange = { viewModel.updateExerciseRow(idx, it) },
                onDismiss = { editingIndex = null }
            )
        }
    }
}

@Composable
private fun ExerciseEditorDialog(
    row: EditableExercise,
    onChange: (EditableExercise) -> Unit,
    onDismiss: () -> Unit
) {
    var current by remember { mutableStateOf(row) }
    val imageRes = ExerciseCatalog.option(current.type, current.exerciseName).imageRes

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Exercise", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Live-updating preview image
                Image(
                    painter = painterResource(imageRes),
                    contentDescription = current.exerciseName,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(GymSurface),
                    contentScale = ContentScale.Fit
                )
                OptionMenu(
                    "Type", current.type,
                    ExerciseCatalog.byType.keys.toList()
                ) { t ->
                    val first = ExerciseCatalog.exercisesFor(t).first().name
                    current = current.copy(type = t, exerciseName = first)
                }
                OptionMenu(
                    "Exercise", current.exerciseName,
                    ExerciseCatalog.exercisesFor(current.type).map { it.name }
                ) { current = current.copy(exerciseName = it) }
                OptionMenu(
                    "Weight", "${current.weight} kg",
                    ExerciseCatalog.weights.map { "$it kg" }
                ) { current = current.copy(weight = it.removeSuffix(" kg").toInt()) }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        current.sets,
                        { current = current.copy(sets = it.filter(Char::isDigit)) },
                        label = { Text("Sets") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                    OutlinedTextField(
                        current.reps,
                        { current = current.copy(reps = it.filter(Char::isDigit)) },
                        label = { Text("Reps") },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onChange(current); onDismiss() },
                colors  = ButtonDefaults.buttonColors(containerColor = GymDark),
                shape   = RoundedCornerShape(10.dp)
            ) {
                Text("Done", color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// ── WORKOUT ───────────────────────────────────────────────────────────────────

@Composable
fun WorkoutScreen(
    viewModel: GymViewModel,
    onFinished: () -> Unit
) {
    val state     by viewModel.sessionState.collectAsState()
    val exercises  = state.plan?.exercises.orEmpty()

    var activeId by remember(exercises) {
        mutableStateOf(exercises.firstOrNull()?.exerciseId)
    }

    val heroImage = exercises.firstOrNull { it.exerciseId == activeId }?.imageRes
        ?: exercises.firstOrNull()?.imageRes

    val completedCount = exercises.count { ex -> (state.completedSets[ex.exerciseId] ?: 0) >= ex.sets }
    val totalCount     = exercises.size

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            Box(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 14.dp)) {
                Button(
                    onClick   = { viewModel.finishWorkout(false, onFinished) },
                    modifier  = Modifier.fillMaxWidth().height(54.dp),
                    shape     = RoundedCornerShape(16.dp),
                    colors    = ButtonDefaults.buttonColors(containerColor = GymGreen)
                ) {
                    Text("Finish Workout", color = GymDark, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }
            }
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad)) {
            item {
                // Title
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        state.plan?.plan?.name ?: "Loading…",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Hero image
                if (heroImage != null) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(GymSurface)
                            .height(200.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(heroImage),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Progress bar
                if (totalCount > 0) {
                    Column(Modifier.padding(horizontal = 20.dp)) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "Progress",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.Gray
                            )
                            Text(
                                "$completedCount / $totalCount exercises",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (completedCount == totalCount) GymDarkGreen else GymDark
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { completedCount.toFloat() / totalCount.coerceAtLeast(1) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp)),
                            color      = GymDarkGreen,
                            trackColor = GymGreenSoft,
                            strokeCap  = StrokeCap.Round
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                }

                HorizontalDivider(color = GymBorder, modifier = Modifier.padding(horizontal = 16.dp))
                Spacer(Modifier.height(4.dp))

                Text(
                    "Exercises",
                    Modifier.padding(horizontal = 20.dp, vertical = 6.dp),
                    color = Color.Gray,
                    style = MaterialTheme.typography.labelLarge
                )

                // Table header
                Surface(
                    color  = GymSurface,
                    modifier = Modifier
                        .padding(horizontal = 12.dp)
                        .fillMaxWidth()
                ) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text("Type",     Modifier.weight(1.2f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Name",     Modifier.weight(2f),   fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Wt\n(kg)", Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Reps",    Modifier.weight(0.8f), fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                        Text("Sets",    Modifier.weight(1f),   fontWeight = FontWeight.SemiBold, fontSize = 11.sp, color = Color.Gray)
                    }
                }

                state.message?.let {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        it,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(horizontal = 20.dp),
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            items(exercises) { ex ->
                val done       = state.completedSets[ex.exerciseId] ?: 0
                val isComplete = done >= ex.sets
                val isActive   = ex.exerciseId == activeId

                val bg = when {
                    isComplete -> GymGreen
                    isActive   -> GymGreenSoft
                    else       -> Color.White
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .clickable { activeId = ex.exerciseId },
                    colors = CardDefaults.cardColors(containerColor = bg),
                    shape  = RoundedCornerShape(10.dp),
                    border = if (isActive && !isComplete)
                        BorderStroke(1.5.dp, GymDarkGreen) else null,
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(ex.type,         Modifier.weight(1.2f), color = GymDark, fontSize = 11.sp)
                        Text(ex.exerciseName, Modifier.weight(2f),   color = GymDark, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        Text("${ex.weights}", Modifier.weight(0.8f), color = GymDark, fontSize = 11.sp)
                        Text("${ex.reps}",    Modifier.weight(0.8f), color = GymDark, fontSize = 11.sp)

                        // Sets counter + circular +/- controls
                        Row(
                            Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                "$done/${ex.sets}",
                                color = if (isComplete) GymDarkGreen else GymDark,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp
                            )
                            Spacer(Modifier.width(6.dp))
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(GymDark.copy(alpha = 0.10f))
                                        .clickable {
                                            activeId = ex.exerciseId
                                            viewModel.completeSet(ex.exerciseId, 1)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("+", color = GymDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.height(3.dp))
                                Box(
                                    Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(GymDark.copy(alpha = 0.10f))
                                        .clickable {
                                            activeId = ex.exerciseId
                                            viewModel.completeSet(ex.exerciseId, -1)
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("−", color = GymDark, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(8.dp)) }
        }
    }
}

// ── SHARED HELPERS ────────────────────────────────────────────────────────────

@Composable
private fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String
) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(GymGreenSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = GymDarkGreen, modifier = Modifier.size(32.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(
            title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Color.Gray,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun InfoChip(text: String) {
    Box(
        modifier = Modifier
            .background(GymGreenSoft, shape = RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp)
    ) {
        Text(text, fontSize = 10.sp, color = GymDarkGreen, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun OptionMenu(
    label: String,
    selected: String,
    options: List<String>,
    onSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = Color.Gray)
        Spacer(Modifier.height(2.dp))
        OutlinedButton(
            onClick   = { expanded = true },
            modifier  = Modifier.fillMaxWidth(),
            shape     = RoundedCornerShape(10.dp)
        ) {
            Text(selected, modifier = Modifier.weight(1f))
            Icon(Icons.Default.KeyboardArrowDown, null, modifier = Modifier.size(16.dp))
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text    = { Text(opt) },
                    onClick = { expanded = false; onSelected(opt) }
                )
            }
        }
    }
}

private fun Long.formatDate(): String =
    DateTimeFormatter.ofPattern("d MMM yyyy")
        .withZone(ZoneId.systemDefault())
        .format(Instant.ofEpochMilli(this))

private fun Long.formatDuration(): String {
    val s = max(0L, this / 1000)
    return "${s / 60} min"
}
