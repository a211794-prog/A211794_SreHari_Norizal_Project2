package com.example.a211794_srehari_norizal_project2.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.a211794_srehari_norizal_project2.ui.screens.CommunityBoardScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.HomeScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.LogSessionScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.SafetyCalculatorScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.SensorMonitorScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.SessionDetailScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.SessionHistoryScreen
import com.example.a211794_srehari_norizal_project2.ui.screens.WellnessApiScreen
import com.example.a211794_srehari_norizal_project2.ui.viewmodel.AcousticViewModel

private data class BottomNavTab(
    val screen: Project2Screen,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AcousticNavHost(
    viewModel: AcousticViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val sessions by viewModel.sessions.collectAsState()
    val motionReading by viewModel.motionReading.collectAsState()
    val weatherState by viewModel.weatherState.collectAsState()
    val cloudState by viewModel.cloudState.collectAsState()
    val calcState by viewModel.calcState.collectAsState()
    val feedback by viewModel.feedbackMessage.collectAsState()

    LaunchedEffect(feedback) {
        feedback?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearFeedback()
        }
    }

    val tabs = remember {
        listOf(
            BottomNavTab(Project2Screen.Home, "Home", Icons.Rounded.Home),
            BottomNavTab(Project2Screen.SessionHistory, "Room", Icons.Rounded.History),
            BottomNavTab(Project2Screen.SensorMonitor, "Sensor", Icons.Rounded.Sensors),
            BottomNavTab(Project2Screen.WellnessApi, "API", Icons.Rounded.Cloud),
            BottomNavTab(Project2Screen.CommunityBoard, "Cloud", Icons.Rounded.Groups)
        )
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Project2Screen.Home.name

    val currentTitle = when {
        currentRoute.startsWith(Project2Screen.SessionDetail.name) -> Project2Screen.SessionDetail.title
        else -> Project2Screen.entries.firstOrNull { it.name == currentRoute }?.title ?: "Acoustic Wellness"
    }

    val isTopLevelTab = tabs.any { it.screen.name == currentRoute }

    fun navigateToTab(screen: Project2Screen) {
        navController.navigate(screen.name) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(currentTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                ),
                navigationIcon = {
                    if (!isTopLevelTab) {
                        IconButton(onClick = { navController.popBackStack() }) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            )
        },
        floatingActionButton = {
            if (currentRoute == Project2Screen.Home.name || currentRoute == Project2Screen.SessionHistory.name) {
                FloatingActionButton(
                    onClick = { navController.navigate(Project2Screen.LogSession.name) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = "Add Session")
                }
            }
        },
        bottomBar = {
            if (isTopLevelTab) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.screen.name,
                            onClick = { navigateToTab(tab.screen) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Project2Screen.Home.name,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. HOME
            composable(Project2Screen.Home.name) {
                HomeScreen(
                    sessions = sessions,
                    motionReading = motionReading,
                    weatherState = weatherState,
                    cloudState = cloudState,
                    onNavigateLog = { navController.navigate(Project2Screen.LogSession.name) },
                    onNavigateCalculator = { navController.navigate(Project2Screen.SafetyCalculator.name) },
                    onNavigateHistory = { navigateToTab(Project2Screen.SessionHistory) },
                    onNavigateSensor = { navigateToTab(Project2Screen.SensorMonitor) },
                    onNavigateApi = { navigateToTab(Project2Screen.WellnessApi) },
                    onNavigateCloud = { navigateToTab(Project2Screen.CommunityBoard) },
                    onSeedSamples = { viewModel.seedDemoSessions() }
                )
            }

            // 2. LOG SESSION
            composable(Project2Screen.LogSession.name) {
                LogSessionScreen(
                    motionReading = motionReading,
                    onSave = { title, preset, device, mins, db, share, note ->
                        viewModel.saveSession(
                            title = title,
                            eqPreset = preset,
                            outputDevice = device,
                            durationMins = mins,
                            estimatedDb = db,
                            shareToCloud = share,
                            note = note,
                            onDone = {
                                navController.popBackStack()
                                navigateToTab(Project2Screen.SessionHistory)
                            }
                        )
                    }
                )
            }

            // 3. SAFETY CALCULATOR
            composable(Project2Screen.SafetyCalculator.name) {
                SafetyCalculatorScreen(
                    calcState = calcState,
                    onUpdate = { db, mins -> viewModel.updateCalculator(db, mins) }
                )
            }

            // 4. SESSION HISTORY (ROOM)
            composable(Project2Screen.SessionHistory.name) {
                SessionHistoryScreen(
                    sessions = sessions,
                    onToggleComplete = { viewModel.toggleSessionCompleted(it) },
                    onDelete = { viewModel.deleteSession(it) },
                    onOpenDetail = { id ->
                        navController.navigate("${Project2Screen.SessionDetail.name}/$id")
                    },
                    onAddNew = { navController.navigate(Project2Screen.LogSession.name) },
                    onSeedSamples = { viewModel.seedDemoSessions() }
                )
            }

            // 5. SESSION DETAIL (ROOM EDIT + CLOUD SYNC)
            composable(
                route = "${Project2Screen.SessionDetail.name}/{sessionId}",
                arguments = listOf(navArgument("sessionId") { type = NavType.IntType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getInt("sessionId") ?: -1
                val sessionFlow = remember(sessionId) { viewModel.observeSessionById(sessionId) }
                val session by sessionFlow.collectAsState(initial = null)
                SessionDetailScreen(
                    session = session,
                    onUpdate = { target, title, preset, device, mins, db ->
                        viewModel.updateSessionDetails(target, title, preset, device, mins, db)
                    },
                    onPushToCloud = { target, note ->
                        viewModel.shareExistingSessionToCloud(target, note = note)
                    },
                    onDelete = { target ->
                        viewModel.deleteSession(target) {
                            navController.popBackStack()
                        }
                    }
                )
            }

            // 6. SENSOR MONITOR (ACCELEROMETER)
            composable(Project2Screen.SensorMonitor.name) {
                SensorMonitorScreen(
                    reading = motionReading,
                    onStartSensor = { viewModel.startMotionSensor() },
                    onStopSensor = { viewModel.stopMotionSensor() },
                    onLogSnapshot = { viewModel.logSensorSnapshotToRoom() }
                )
            }

            // 7. LIVE AMBIENT API (RETROFIT + OPEN-METEO)
            composable(Project2Screen.WellnessApi.name) {
                WellnessApiScreen(
                    weatherState = weatherState,
                    onSelectLocation = { viewModel.fetchWeather(it) },
                    onRefresh = { viewModel.fetchWeather() }
                )
            }

            // 8. COMMUNITY BOARD (FIREBASE FIRESTORE)
            composable(Project2Screen.CommunityBoard.name) {
                CommunityBoardScreen(
                    cloudState = cloudState,
                    onReconnect = { viewModel.startCloudListener() },
                    onPublish = { author, title, preset, db, mins, note, onDone ->
                        viewModel.publishCommunityPledge(
                            author = author,
                            title = title,
                            eqPreset = preset,
                            estimatedDb = db,
                            durationMins = mins,
                            note = note,
                            onDone = onDone
                        )
                    },
                    onCheer = { viewModel.cheerCommunityPost(it) },
                    onDeletePost = { viewModel.deleteCommunityPost(it) }
                )
            }
        }
    }
}
