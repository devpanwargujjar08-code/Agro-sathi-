package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocalHospital
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.NotificationsSheet
import com.example.ui.screens.AdminDashboardScreen
import com.example.ui.screens.AdminLoginScreen
import com.example.ui.screens.AiCropDoctorScreen
import com.example.ui.screens.BoardPapersScreen
import com.example.ui.screens.GuessPaperBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MandiBhavScreen
import com.example.ui.screens.ModelExamTimerScreen
import com.example.ui.screens.PdfViewerScreen
import com.example.ui.screens.PlansAndPaymentScreen
import com.example.ui.screens.ProfileAndMoreScreen
import com.example.ui.screens.SarkariYojanaScreen
import com.example.ui.screens.SeekhoNotesScreen
import com.example.ui.screens.VviQuestionsBottomSheet
import com.example.ui.theme.AgroStudentTheme
import com.example.ui.viewmodel.AgroAppViewModel

object Routes {
    const val HOME = "home"
    const val PAPERS = "papers"
    const val SEEKHO = "seekho"
    const val AI_DOCTOR = "ai_doctor"
    const val PROFILE = "profile"
    const val MANDI_BHAV = "mandi_bhav"
    const val SARKARI_YOJANA = "sarkari_yojana"
    const val PDF_VIEWER = "pdf_viewer/{paperId}"
    const val MODEL_EXAM = "model_exam"
    const val PLANS = "plans/{planId}"
    const val ADMIN_LOGIN = "admin_login"
    const val ADMIN_DASHBOARD = "admin_dashboard"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val bottomTabs = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
    BottomTab(Routes.PAPERS, "Papers", Icons.Filled.Description, Icons.Outlined.Description, "nav_papers"),
    BottomTab(Routes.SEEKHO, "Seekho", Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "nav_seekho"),
    BottomTab(Routes.AI_DOCTOR, "AI Doctor", Icons.Filled.LocalHospital, Icons.Outlined.LocalHospital, "nav_ai_doctor"),
    BottomTab(Routes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile")
)

@Composable
fun AgroStudentApp(viewModel: AgroAppViewModel = viewModel()) {
    val prefs by viewModel.userPreferences.collectAsStateWithLifecycle()
    val planStatus by viewModel.planStatus.collectAsStateWithLifecycle()
    val visiblePapers by viewModel.visiblePapers.collectAsStateWithLifecycle()
    val allPapersForAdmin by viewModel.allPapersForAdmin.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val paymentRequests by viewModel.paymentRequests.collectAsStateWithLifecycle()
    val latestPaymentRequest by viewModel.latestPaymentRequest.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadCount by viewModel.unreadNotificationCount.collectAsStateWithLifecycle()
    val cropDoctorState by viewModel.cropDoctorState.collectAsStateWithLifecycle()
    val recentDiagnoses by viewModel.recentDiagnoses.collectAsStateWithLifecycle()
    val examTimerState by viewModel.examTimerState.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val adminLoginError by viewModel.adminLoginError.collectAsStateWithLifecycle()

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    var showNotificationsSheet by remember { mutableStateOf(false) }
    var showVviSheet by remember { mutableStateOf(false) }
    var showGuessSheet by remember { mutableStateOf(false) }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val currentRoute = currentDestination?.route
    val showBottomBar = bottomTabs.any { it.route == currentRoute }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val openPlansFlow: (SubscriptionPlan?) -> Unit = { preselected ->
        val arg = preselected?.id ?: "SELECT"
        navController.navigate("plans/$arg")
    }

    val openAdminFlow: () -> Unit = {
        if (prefs.isAdminLoggedIn) {
            navController.navigate(Routes.ADMIN_DASHBOARD)
        } else {
            navController.navigate(Routes.ADMIN_LOGIN)
        }
    }

    AgroStudentTheme(darkTheme = prefs.darkMode) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        bottomTabs.forEach { tab ->
                            val selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true
                            NavigationBarItem(
                                selected = selected,
                                onClick = { navigateToTab(tab.route) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label
                                    )
                                },
                                label = {
                                    Text(
                                        text = tab.label,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer
                                ),
                                modifier = Modifier.testTag(tab.tag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            prefs = prefs,
                            planStatus = planStatus,
                            papers = visiblePapers,
                            notifications = notifications,
                            unreadCount = unreadCount,
                            onOpenBoardPapers = { navigateToTab(Routes.PAPERS) },
                            onOpenSeekho = { navigateToTab(Routes.SEEKHO) },
                            onOpenAiDoctor = { navigateToTab(Routes.AI_DOCTOR) },
                            onOpenMandiBhav = { navController.navigate(Routes.MANDI_BHAV) },
                            onOpenSarkariYojana = { navController.navigate(Routes.SARKARI_YOJANA) },
                            onOpenModelExam = { navController.navigate(Routes.MODEL_EXAM) },
                            onOpenNotifications = { showNotificationsSheet = true },
                            onOpenAdminPanel = openAdminFlow,
                            onOpenPlans = openPlansFlow,
                            onOpenPdf = { paperId -> navController.navigate("pdf_viewer/$paperId") }
                        )
                    }

                    composable(Routes.PAPERS) {
                        BoardPapersScreen(
                            papers = visiblePapers,
                            selectedBoard = prefs.selectedBoard,
                            selectedClass = prefs.selectedClass,
                            planStatus = planStatus,
                            onBoardClassChange = { board, cls -> viewModel.setBoardAndClass(board, cls) },
                            onOpenPdf = { paperId -> navController.navigate("pdf_viewer/$paperId") },
                            onOpenPlans = openPlansFlow,
                            onOpenVviSheet = { showVviSheet = true },
                            onOpenGuessPaperSheet = { showGuessSheet = true },
                            onOpenModelExam = { navController.navigate(Routes.MODEL_EXAM) }
                        )
                    }

                    composable(Routes.SEEKHO) {
                        SeekhoNotesScreen()
                    }

                    composable(Routes.AI_DOCTOR) {
                        AiCropDoctorScreen(
                            uiState = cropDoctorState,
                            recentDiagnoses = recentDiagnoses,
                            onDiagnose = { crop, symptoms, bmp -> viewModel.diagnoseCrop(crop, symptoms, bmp) },
                            onReset = { viewModel.resetCropDoctor() }
                        )
                    }

                    composable(Routes.PROFILE) {
                        ProfileAndMoreScreen(
                            prefs = prefs,
                            planStatus = planStatus,
                            onUpdateProfile = { name, phone, board, cls, medium ->
                                viewModel.updateStudentProfile(name, phone, board, cls, medium)
                            },
                            onToggleDarkMode = { viewModel.toggleDarkMode(it) },
                            onOpenPlans = openPlansFlow,
                            onOpenMandiBhav = { navController.navigate(Routes.MANDI_BHAV) },
                            onOpenSarkariYojana = { navController.navigate(Routes.SARKARI_YOJANA) },
                            onOpenAdminPanel = openAdminFlow
                        )
                    }

                    composable(Routes.MANDI_BHAV) {
                        MandiBhavScreen(onBack = { navController.popBackStack() })
                    }

                    composable(Routes.SARKARI_YOJANA) {
                        SarkariYojanaScreen(onBack = { navController.popBackStack() })
                    }

                    composable(
                        route = Routes.PLANS,
                        arguments = listOf(navArgument("planId") { type = NavType.StringType })
                    ) { backStack ->
                        val planArg = backStack.arguments?.getString("planId")
                        val initialPlan = if (planArg == SubscriptionPlan.DAILY_19.id || planArg == SubscriptionPlan.MONTHLY_49.id) {
                            SubscriptionPlan.fromId(planArg)
                        } else null

                        PlansAndPaymentScreen(
                            planStatus = planStatus,
                            latestRequest = latestPaymentRequest,
                            initialPlan = initialPlan,
                            onSubmitPayment = { plan, utr, uri, onDone ->
                                viewModel.submitPaymentRequest(plan, utr, uri, onDone)
                            },
                            onShowMessage = { msg -> viewModel.showToast(msg) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.PDF_VIEWER,
                        arguments = listOf(navArgument("paperId") { type = NavType.LongType })
                    ) { backStack ->
                        val paperId = backStack.arguments?.getLong("paperId") ?: 0L
                        PdfViewerScreen(
                            paperId = paperId,
                            studentName = prefs.studentName,
                            planStatus = planStatus,
                            loadPaper = { id -> viewModel.getPaperById(id) },
                            onPaperViewed = { id -> viewModel.recordPaperView(id) },
                            onOpenPlans = { openPlansFlow(null) },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.MODEL_EXAM) {
                        ModelExamTimerScreen(
                            selectedBoard = prefs.selectedBoard,
                            selectedClass = prefs.selectedClass,
                            timerState = examTimerState,
                            onStartResume = { viewModel.startOrResumeTimer() },
                            onPause = { viewModel.pauseTimer() },
                            onReset = { viewModel.resetTimer() },
                            onSelectOption = { qId, opt -> viewModel.selectExamOption(qId, opt) },
                            onSubmit = { viewModel.submitModelExam() },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ADMIN_LOGIN) {
                        AdminLoginScreen(
                            errorMessage = adminLoginError,
                            onClearError = { viewModel.clearAdminLoginError() },
                            onLogin = { email, pass ->
                                viewModel.loginAdmin(email, pass) {
                                    navController.navigate(Routes.ADMIN_DASHBOARD) {
                                        popUpTo(Routes.ADMIN_LOGIN) { inclusive = true }
                                    }
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.ADMIN_DASHBOARD) {
                        AdminDashboardScreen(
                            papers = allPapersForAdmin,
                            students = students,
                            paymentRequests = paymentRequests,
                            planStatus = planStatus,
                            todayEarningRupees = prefs.todayEarningRupees,
                            onPublishPaper = { board, cls, subj, yr, type, med, uri, name ->
                                viewModel.publishPaperFromAdmin(board, cls, subj, yr, type, med, uri, name)
                            },
                            onUpdatePaper = { updated -> viewModel.updatePaperFromAdmin(updated) },
                            onDeletePaper = { id -> viewModel.deletePaperFromAdmin(id) },
                            onToggleVisibility = { id, visible -> viewModel.togglePaperVisibility(id, visible) },
                            onToggleStudentBlock = { student -> viewModel.toggleStudentBlock(student) },
                            onSendNotification = { title, msg, tag ->
                                viewModel.sendNotificationToAllStudents(title, msg, tag)
                            },
                            onApprovePayment = { req -> viewModel.approvePaymentRequest(req) },
                            onRejectPayment = { req -> viewModel.rejectPaymentRequest(req) },
                            onForceExpirePlan = { viewModel.forceExpireActivePlanForTest() },
                            onLogout = {
                                viewModel.logoutAdmin()
                                navController.popBackStack()
                            },
                            onBackToStudentApp = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (showNotificationsSheet) {
            NotificationsSheet(
                notifications = notifications,
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onDismiss = { showNotificationsSheet = false }
            )
        }

        if (showVviSheet) {
            VviQuestionsBottomSheet(
                selectedBoard = prefs.selectedBoard,
                selectedClass = prefs.selectedClass,
                onDismiss = { showVviSheet = false }
            )
        }

        if (showGuessSheet) {
            GuessPaperBottomSheet(
                selectedBoard = prefs.selectedBoard,
                selectedClass = prefs.selectedClass,
                onDismiss = { showGuessSheet = false }
            )
        }
    }
}
