package com.qizhi.pwt

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.navigation.navDeepLink
import com.qizhi.pwt.data.repository.AuthRepository
import com.qizhi.pwt.ui.admin.AdminDashboardScreen
import com.qizhi.pwt.ui.admin.AdminEntriesScreen
import com.qizhi.pwt.ui.admin.HolidayCalendarScreen
import com.qizhi.pwt.ui.admin.UserManagementScreen
import com.qizhi.pwt.ui.auth.LoginScreen
import com.qizhi.pwt.ui.entry.TimeEntryScreen
import com.qizhi.pwt.ui.approval.ApprovalListScreen
import com.qizhi.pwt.ui.dashboard.DashboardScreen
import com.qizhi.pwt.ui.export.ExportBottomSheet
import com.qizhi.pwt.ui.home.HomeScreen
import com.qizhi.pwt.ui.projects.ProjectDetailScreen
import com.qizhi.pwt.ui.projects.ProjectManagementScreen
import com.qizhi.pwt.ui.theme.PwtTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject
    lateinit var authRepository: AuthRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            PwtTheme {
                val startDestination = remember {
                    if (authRepository.isLoggedIn()) "home" else "login"
                }
                val userRole = remember { authRepository.getUserRole() }
                PwtNavGraph(
                    startDestination = startDestination,
                    userRole = userRole,
                    isLoggedIn = authRepository.isLoggedIn(),
                    intentData = intent?.dataString
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
    }
}

@Composable
fun PwtNavGraph(
    startDestination: String = "login",
    userRole: String? = null,
    isLoggedIn: Boolean = false,
    intentData: String? = null
) {
    val navController = rememberNavController()
    val isAdmin = userRole == "ADMIN"
    val isPmo = userRole == "PMO"
    val isPm = userRole == "PM"
    val isTeamMember = userRole == "TEAM_MEMBER"
    var homeRefreshKey by remember { mutableIntStateOf(0) }

    // Handle deep link from notification
    LaunchedEffect(intentData) {
        if (intentData?.startsWith("pwt://time-entry") == true && isLoggedIn) {
            navController.navigate("time-entry") {
                popUpTo("home") { inclusive = false }
            }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable("login") {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate("home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            )
        }
        composable("home") {
            HomeScreen(
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("home") { inclusive = true }
                    }
                },
                onNavigateToAdmin = {
                    navController.navigate("admin")
                },
                onNavigateToProjects = {
                    navController.navigate("projects")
                },
                onNavigateToProjectDetail = { projectId, projectName ->
                    val encodedName = java.net.URLEncoder.encode(projectName, "UTF-8")
                    navController.navigate("project-detail/$projectId/$encodedName")
                },
                onNavigateToTimeEntry = {
                    navController.navigate("time-entry")
                },
                onNavigateToApprovals = {
                    navController.navigate("approvals")
                },
                onNavigateToDashboard = {
                    navController.navigate("dashboard")
                },
                onNavigateToExport = {
                    navController.navigate("export")
                },
                onNavigateToHolidays = {
                    navController.navigate("holidays")
                },
                onNavigateToAdminDashboard = {
                    navController.navigate("admin-dashboard")
                },
                isAdmin = isAdmin,
                isPmo = isPmo,
                isPm = isPm,
                isTeamMember = isTeamMember,
                refreshKey = homeRefreshKey
            )
        }
        composable("admin") {
            UserManagementScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("projects") {
            ProjectManagementScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable(
            route = "project-detail/{projectId}/{projectName}",
            arguments = listOf(
                navArgument("projectId") { type = NavType.LongType },
                navArgument("projectName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val projectId = backStackEntry.arguments?.getLong("projectId") ?: 0L
            val projectName = backStackEntry.arguments?.getString("projectName") ?: ""
            ProjectDetailScreen(
                projectId = projectId,
                projectName = projectName,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("approvals") {
            ApprovalListScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("dashboard") {
            DashboardScreen(
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
        composable("export") {
            ExportScreen(isPmo = isPmo || isAdmin, onNavigateBack = { navController.popBackStack() })
        }
        composable("holidays") {
            HolidayCalendarScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable("admin-dashboard") {
            AdminDashboardScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToAllProjects = { navController.navigate("projects") },
                onNavigateToAllEntries = { navController.navigate("admin-entries") }
            )
        }
        composable("admin-entries") {
            AdminEntriesScreen(onNavigateBack = { navController.popBackStack() })
        }
        composable(
            route = "time-entry",
            deepLinks = listOf(navDeepLink { uriPattern = "pwt://time-entry" })
        ) {
            TimeEntryScreen(
                onNavigateBack = {
                    homeRefreshKey++
                    navController.popBackStack()
                },
                onNavigateBackWithResult = {
                    homeRefreshKey++
                    navController.popBackStack()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExportScreen(isPmo: Boolean, onNavigateBack: () -> Unit) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Export Time Entries") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { paddingValues ->
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            ExportBottomSheet(
                isPmo = isPmo,
                onDismiss = onNavigateBack
            )
        }
    }
}
