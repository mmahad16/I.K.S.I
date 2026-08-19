package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AuthUser
import com.example.data.model.SchoolSettingsEntity
import com.example.data.model.UserRole
import com.example.ui.components.ConfirmDialog
import com.example.ui.components.GlobalSearchModal
import com.example.ui.components.PrintableDocumentViewer
import com.example.ui.components.ThemeSelectorDialog
import com.example.ui.components.UpdateNotificationBanner
import com.example.ui.components.UpdateNotificationDialog
import com.example.ui.screens.*
import com.example.ui.theme.EduManageTheme
import com.example.ui.viewmodel.NavDestination
import com.example.ui.viewmodel.SchoolViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: SchoolViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val currentTheme by viewModel.selectedTheme.collectAsState()
            EduManageTheme(themePreset = currentTheme) {
                MainApp(viewModel = viewModel)
            }
        }
    }
}

data class NavItemSpec(
    val destination: NavDestination,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val label: String,
    val badge: String? = null
)

data class NavCategoryGroup(
    val categoryName: String,
    val items: List<NavItemSpec>
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: SchoolViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentDestination by viewModel.currentDestination.collectAsState()
    val isSearchOpen by viewModel.isSearchOpen.collectAsState()
    val activePrintDoc by viewModel.activePrintDocument.collectAsState()
    val snackbarMsg by viewModel.snackbarMessage.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val currentTheme by viewModel.selectedTheme.collectAsState()
    val activeUpdates by viewModel.activeAppUpdates.collectAsState()
    val activeUpdatePopup by viewModel.activeUpdateDialog.collectAsState()

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSplash by remember { mutableStateOf(true) }
    var isNewStudentOpen by remember { mutableStateOf(false) }
    var isNewNoticeOpen by remember { mutableStateOf(false) }
    var isLogoutConfirmOpen by remember { mutableStateOf(false) }
    var showThemeSelector by remember { mutableStateOf(false) }

    val latestUnackUpdate = activeUpdates.firstOrNull { !it.isAcknowledged }

    LaunchedEffect(snackbarMsg) {
        if (snackbarMsg != null) {
            snackbarHostState.showSnackbar(snackbarMsg!!)
            viewModel.clearMessage()
        }
    }

    // 1. Initial Animated Circular Splash Screen on App Launch
    if (showSplash) {
        SplashScreen(
            onSplashFinished = { showSplash = false }
        )
        return
    }

    // 2. If no user is logged in, show the 3-Portal Login Screen
    if (currentUser == null) {
        LoginScreen(viewModel = viewModel)
        return
    }

    val activeUser = currentUser!!

    // Role-filtered navigation categories
    val navigationGroups = remember(activeUser.role) {
        when (activeUser.role) {
            UserRole.PRINCIPAL -> listOf(
                NavCategoryGroup(
                    categoryName = "CORE MANAGEMENT",
                    items = listOf(
                        NavItemSpec(NavDestination.DASHBOARD, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "Dashboard Overview"),
                        NavItemSpec(NavDestination.STUDENTS, Icons.Filled.School, Icons.Outlined.School, "Students (SIS)", "Directory"),
                        NavItemSpec(NavDestination.TEACHERS, Icons.Filled.Groups, Icons.Outlined.Groups, "Faculty & Staff"),
                        NavItemSpec(NavDestination.CLASSES_SUBJECTS, Icons.Filled.Class, Icons.Outlined.Class, "Classes & Subjects"),
                        NavItemSpec(NavDestination.ATTENDANCE, Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable, "Daily Attendance", "Live")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "PORTAL ACCESS & BROADCASTS",
                    items = listOf(
                        NavItemSpec(NavDestination.PORTAL_USERS, Icons.Filled.AdminPanelSettings, Icons.Outlined.AdminPanelSettings, "User IDs & Passwords", "Principal"),
                        NavItemSpec(NavDestination.APP_UPDATES, Icons.Filled.CloudSync, Icons.Outlined.CloudSync, "App Updates & Broadcasts", "Live")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "FINANCE & ACADEMICS",
                    items = listOf(
                        NavItemSpec(NavDestination.FEES, Icons.Filled.AccountBalanceWallet, Icons.Outlined.AccountBalanceWallet, "Fee & Challans", "3-Part"),
                        NavItemSpec(NavDestination.EXAMS_RESULTS, Icons.Filled.Assignment, Icons.Outlined.Assignment, "Exams & DMC Cards", "Official"),
                        NavItemSpec(NavDestination.TIMETABLE, Icons.Filled.Schedule, Icons.Outlined.Schedule, "Class Timetable"),
                        NavItemSpec(NavDestination.EXPENSES_PAYROLL, Icons.Filled.Payments, Icons.Outlined.Payments, "Payroll & Expenses")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "CAMPUS LOGISTICS",
                    items = listOf(
                        NavItemSpec(NavDestination.LIBRARY, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "Library Catalog"),
                        NavItemSpec(NavDestination.TRANSPORT, Icons.Filled.DirectionsBus, Icons.Outlined.DirectionsBus, "Transport Fleet"),
                        NavItemSpec(NavDestination.PARENTS, Icons.Filled.FamilyRestroom, Icons.Outlined.FamilyRestroom, "Parents Directory"),
                        NavItemSpec(NavDestination.NOTICES_EVENTS, Icons.Filled.Campaign, Icons.Outlined.Campaign, "Notices & Events")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "INTELLIGENCE & SYSTEM",
                    items = listOf(
                        NavItemSpec(NavDestination.REPORTS, Icons.Filled.BarChart, Icons.Outlined.BarChart, "Reports & Analytics"),
                        NavItemSpec(NavDestination.BACKUP_SETTINGS, Icons.Filled.Settings, Icons.Outlined.Settings, "Institute Settings & Backup")
                    )
                )
            )

            UserRole.TEACHER -> listOf(
                NavCategoryGroup(
                    categoryName = "FACULTY WORKSPACE",
                    items = listOf(
                        NavItemSpec(NavDestination.TEACHER_PORTAL_HOME, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "Teacher Dashboard"),
                        NavItemSpec(NavDestination.ATTENDANCE, Icons.Filled.EventAvailable, Icons.Outlined.EventAvailable, "Daily Attendance", "Take"),
                        NavItemSpec(NavDestination.EXAMS_RESULTS, Icons.Filled.EditNote, Icons.Outlined.EditNote, "Marks Entry & DMC", "Exams")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "ACADEMICS & ROSTER",
                    items = listOf(
                        NavItemSpec(NavDestination.TIMETABLE, Icons.Filled.Schedule, Icons.Outlined.Schedule, "Class Timetable"),
                        NavItemSpec(NavDestination.STUDENTS, Icons.Filled.School, Icons.Outlined.School, "Students Directory"),
                        NavItemSpec(NavDestination.CLASSES_SUBJECTS, Icons.Filled.Class, Icons.Outlined.Class, "Classes & Subjects")
                    )
                ),
                NavCategoryGroup(
                    categoryName = "CAMPUS & COMPENSATION",
                    items = listOf(
                        NavItemSpec(NavDestination.APP_UPDATES, Icons.Filled.CloudSync, Icons.Outlined.CloudSync, "App Updates & Notices", "Live"),
                        NavItemSpec(NavDestination.NOTICES_EVENTS, Icons.Filled.Campaign, Icons.Outlined.Campaign, "Notices & Events"),
                        NavItemSpec(NavDestination.LIBRARY, Icons.Filled.MenuBook, Icons.Outlined.MenuBook, "Library Catalog"),
                        NavItemSpec(NavDestination.EXPENSES_PAYROLL, Icons.Filled.ReceiptLong, Icons.Outlined.ReceiptLong, "My Salary Payslip")
                    )
                )
            )

            UserRole.STUDENT -> listOf(
                NavCategoryGroup(
                    categoryName = "STUDENT PORTAL (I.K.S.I)",
                    items = listOf(
                        NavItemSpec(NavDestination.STUDENT_PORTAL_HOME, Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "My Student Portal", "All-in-One")
                    )
                )
            )
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth > 840.dp

        if (isWideScreen) {
            // Dual Pane Desktop/Tablet Enterprise Layout
            Row(modifier = Modifier.fillMaxSize().background(Color(0xFFF8FAFC))) {
                // Permanent Modern Sidebar
                PermanentSidebar(
                    settings = settings,
                    currentUser = activeUser,
                    navigationGroups = navigationGroups,
                    currentDestination = currentDestination,
                    onNavigate = { dest -> viewModel.navigateTo(dest) },
                    onOpenSearch = { viewModel.openSearch() },
                    onLogout = { isLogoutConfirmOpen = true },
                    modifier = Modifier.width(280.dp)
                )

                // Main Content Body
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    Scaffold(
                        topBar = {
                            EnterpriseTopBar(
                                currentDestination = currentDestination,
                                currentUser = activeUser,
                                settings = settings,
                                isWideScreen = true,
                                onOpenDrawer = {},
                                onOpenSearch = { viewModel.openSearch() },
                                onOpenTheme = { showThemeSelector = true },
                                onLogout = { isLogoutConfirmOpen = true }
                            )
                        },
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        containerColor = Color(0xFFF8FAFC)
                    ) { innerPadding ->
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            // Front-screen Update Notification Banner if unacknowledged update exists
                            if (latestUnackUpdate != null) {
                                UpdateNotificationBanner(
                                    update = latestUnackUpdate,
                                    onViewDetails = {
                                        viewModel.navigateTo(NavDestination.APP_UPDATES)
                                    },
                                    onDismiss = {
                                        viewModel.acknowledgeAppUpdate(latestUnackUpdate.id)
                                    },
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                                )
                            }

                            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                ScreenRouter(
                                    currentDestination = currentDestination,
                                    viewModel = viewModel,
                                    onOpenAddStudent = { isNewStudentOpen = true },
                                    onOpenAddNotice = { isNewNoticeOpen = true }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Mobile Navigation Layout with Drawer & Quick Nav Bottom Bar
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(320.dp),
                        drawerContainerColor = Color(0xFFFFFFFF)
                    ) {
                        SidebarContent(
                            settings = settings,
                            currentUser = activeUser,
                            navigationGroups = navigationGroups,
                            currentDestination = currentDestination,
                            onNavigate = { dest ->
                                viewModel.navigateTo(dest)
                                coroutineScope.launch { drawerState.close() }
                            },
                            onOpenSearch = {
                                viewModel.openSearch()
                                coroutineScope.launch { drawerState.close() }
                            },
                            onLogout = {
                                coroutineScope.launch { drawerState.close() }
                                isLogoutConfirmOpen = true
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    topBar = {
                        EnterpriseTopBar(
                            currentDestination = currentDestination,
                            currentUser = activeUser,
                            settings = settings,
                            isWideScreen = false,
                            onOpenDrawer = {
                                coroutineScope.launch { drawerState.open() }
                            },
                            onOpenSearch = { viewModel.openSearch() },
                            onOpenTheme = { showThemeSelector = true },
                            onLogout = { isLogoutConfirmOpen = true }
                        )
                    },
                    bottomBar = {
                        if (activeUser.role != UserRole.STUDENT) {
                            NavigationBar(
                                containerColor = Color.White,
                                tonalElevation = 8.dp,
                                modifier = Modifier.border(
                                    width = 1.dp,
                                    color = Color(0xFFE2E8F0),
                                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                                )
                            ) {
                                val bottomItems = when (activeUser.role) {
                                    UserRole.PRINCIPAL -> listOf(
                                        Pair(NavDestination.DASHBOARD, Icons.Default.Dashboard),
                                        Pair(NavDestination.PORTAL_USERS, Icons.Default.AdminPanelSettings),
                                        Pair(NavDestination.ATTENDANCE, Icons.Default.EventAvailable),
                                        Pair(NavDestination.FEES, Icons.Default.AccountBalanceWallet),
                                        Pair(NavDestination.APP_UPDATES, Icons.Default.CloudSync)
                                    )
                                    UserRole.TEACHER -> listOf(
                                        Pair(NavDestination.TEACHER_PORTAL_HOME, Icons.Default.Dashboard),
                                        Pair(NavDestination.ATTENDANCE, Icons.Default.EventAvailable),
                                        Pair(NavDestination.EXAMS_RESULTS, Icons.Default.EditNote),
                                        Pair(NavDestination.TIMETABLE, Icons.Default.Schedule),
                                        Pair(NavDestination.APP_UPDATES, Icons.Default.CloudSync)
                                    )
                                    UserRole.STUDENT -> emptyList()
                                }

                                bottomItems.forEach { (dest, icon) ->
                                    val isSelected = currentDestination == dest
                                    val roleColor = when (activeUser.role) {
                                        UserRole.PRINCIPAL -> Color(0xFF1E3A8A)
                                        UserRole.TEACHER -> Color(0xFF0D9488)
                                        UserRole.STUDENT -> Color(0xFF7C3AED)
                                    }

                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { viewModel.navigateTo(dest) },
                                        icon = {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = dest.title,
                                                tint = if (isSelected) roleColor else Color(0xFF64748B)
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = dest.title.take(10),
                                                fontSize = 11.sp,
                                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                                color = if (isSelected) roleColor else Color(0xFF64748B)
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = roleColor.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            }
                        }
                    },
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    containerColor = Color(0xFFF8FAFC)
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Front-screen Update Notification Banner if unacknowledged update exists
                        if (latestUnackUpdate != null) {
                            UpdateNotificationBanner(
                                update = latestUnackUpdate,
                                onViewDetails = {
                                    viewModel.navigateTo(NavDestination.APP_UPDATES)
                                },
                                onDismiss = {
                                    viewModel.acknowledgeAppUpdate(latestUnackUpdate.id)
                                },
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            )
                        }

                        Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                            ScreenRouter(
                                currentDestination = currentDestination,
                                viewModel = viewModel,
                                onOpenAddStudent = { isNewStudentOpen = true },
                                onOpenAddNotice = { isNewNoticeOpen = true }
                            )
                        }
                    }
                }
            }
        }
    }

    // Theme Selector Dialog
    if (showThemeSelector) {
        ThemeSelectorDialog(
            currentTheme = currentTheme,
            onSelectTheme = { theme ->
                viewModel.setThemePreset(theme)
            },
            onDismiss = { showThemeSelector = false }
        )
    }

    // Broadcast Update Pop-up Dialog on arrival
    if (activeUpdatePopup != null) {
        UpdateNotificationDialog(
            update = activeUpdatePopup!!,
            onDismiss = {
                viewModel.dismissActiveUpdateDialog()
            },
            onAcknowledge = {
                val updId = activeUpdatePopup!!.id
                viewModel.acknowledgeAppUpdate(updId)
                viewModel.navigateTo(NavDestination.APP_UPDATES)
            }
        )
    }

    // Logout Confirmation Dialog
    if (isLogoutConfirmOpen) {
        ConfirmDialog(
            title = "Switch Portal / Logout",
            message = "Are you sure you want to log out from ${activeUser.role.title} (${activeUser.displayName})?",
            confirmLabel = "Logout",
            dismissLabel = "Cancel",
            onConfirm = {
                isLogoutConfirmOpen = false
                viewModel.logout()
            },
            onDismiss = { isLogoutConfirmOpen = false }
        )
    }

    // Global Search Modal
    if (isSearchOpen) {
        GlobalSearchModal(
            viewModel = viewModel,
            onDismiss = { viewModel.closeSearch() }
        )
    }

    // High-Fidelity Printable Document Modal
    if (activePrintDoc != null) {
        PrintableDocumentViewer(
            activeDoc = activePrintDoc!!,
            settings = settings,
            onDismiss = { viewModel.closePrintDocument() }
        )
    }

    // Quick New Student Admission
    if (isNewStudentOpen) {
        StudentFormDialog(
            student = null,
            classes = listOf("Grade 10 (A)", "Grade 9 (A)", "Grade 8 (A)"),
            onDismiss = { isNewStudentOpen = false },
            onSave = { newStudent ->
                viewModel.saveStudent(newStudent)
                isNewStudentOpen = false
            }
        )
    }

    // Quick Notice Broadcast
    if (isNewNoticeOpen) {
        AddNoticeDialog(
            onDismiss = { isNewNoticeOpen = false },
            onSave = { newNotice ->
                viewModel.saveNotice(newNotice)
                isNewNoticeOpen = false
            }
        )
    }
}

@Composable
fun ScreenRouter(
    currentDestination: NavDestination,
    viewModel: SchoolViewModel,
    onOpenAddStudent: () -> Unit,
    onOpenAddNotice: () -> Unit
) {
    Crossfade(targetState = currentDestination, label = "ScreenTransition") { dest ->
        when (dest) {
            NavDestination.DASHBOARD -> DashboardScreen(
                viewModel = viewModel,
                onOpenAddStudent = onOpenAddStudent,
                onOpenAddNotice = onOpenAddNotice
            )
            NavDestination.STUDENT_PORTAL_HOME -> StudentPortalScreen(viewModel = viewModel)
            NavDestination.MY_ID_CARD -> StudentPortalScreen(viewModel = viewModel)
            NavDestination.MY_FEES -> FeesScreen(viewModel = viewModel)
            NavDestination.MY_RESULTS -> ExamsResultsScreen(viewModel = viewModel)
            NavDestination.MY_ATTENDANCE -> AttendanceScreen(viewModel = viewModel)
            NavDestination.MY_TIMETABLE -> TimetableScreen(viewModel = viewModel)
            NavDestination.TEACHER_PORTAL_HOME -> TeacherPortalScreen(viewModel = viewModel)
            NavDestination.TEACHER_ATTENDANCE -> AttendanceScreen(viewModel = viewModel)
            NavDestination.TEACHER_MARKS -> ExamsResultsScreen(viewModel = viewModel)
            NavDestination.MY_SALARY_SLIP -> SalaryPayrollScreen(viewModel = viewModel)
            NavDestination.STUDENTS -> StudentsScreen(viewModel = viewModel)
            NavDestination.TEACHERS -> TeachersScreen(viewModel = viewModel)
            NavDestination.CLASSES_SUBJECTS -> ClassesSubjectsScreen(viewModel = viewModel)
            NavDestination.ATTENDANCE -> AttendanceScreen(viewModel = viewModel)
            NavDestination.FEES -> FeesScreen(viewModel = viewModel)
            NavDestination.EXAMS_RESULTS -> ExamsResultsScreen(viewModel = viewModel)
            NavDestination.TIMETABLE -> TimetableScreen(viewModel = viewModel)
            NavDestination.LIBRARY -> LibraryTransportParentsScreen(viewModel = viewModel, initialTab = 0)
            NavDestination.TRANSPORT -> LibraryTransportParentsScreen(viewModel = viewModel, initialTab = 1)
            NavDestination.PARENTS -> LibraryTransportParentsScreen(viewModel = viewModel, initialTab = 2)
            NavDestination.NOTICES_EVENTS -> NoticesEventsExpensesScreen(viewModel = viewModel, initialTab = 0)
            NavDestination.EXPENSES_PAYROLL -> SalaryPayrollScreen(viewModel = viewModel)
            NavDestination.PORTAL_USERS -> PortalUsersScreen(viewModel = viewModel)
            NavDestination.APP_UPDATES -> AppUpdatesScreen(viewModel = viewModel)
            NavDestination.REPORTS -> ReportsScreen(viewModel = viewModel)
            NavDestination.BACKUP_SETTINGS -> BackupSettingsScreen(viewModel = viewModel)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EnterpriseTopBar(
    currentDestination: NavDestination,
    currentUser: AuthUser,
    settings: SchoolSettingsEntity,
    isWideScreen: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenTheme: () -> Unit,
    onLogout: () -> Unit
) {
    val roleColor = when (currentUser.role) {
        UserRole.PRINCIPAL -> Color(0xFF1E3A8A)
        UserRole.TEACHER -> Color(0xFF0D9488)
        UserRole.STUDENT -> Color(0xFF7C3AED)
    }

    TopAppBar(
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column {
                    Text(
                        text = currentDestination.title,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = settings.schoolName,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = roleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        },
        navigationIcon = {
            if (!isWideScreen) {
                IconButton(onClick = onOpenDrawer) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = "Menu",
                        tint = Color(0xFF0F172A)
                    )
                }
            }
        },
        actions = {
            // Quick Search Button with Search Pill Styling
            if (currentUser.role != UserRole.STUDENT) {
                Surface(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .clickable { onOpenSearch() },
                    color = Color(0xFFF1F5F9),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = Color(0xFF64748B),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Search...",
                            fontSize = 12.sp,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
            }

            // Theme Selector Quick Button
            IconButton(onClick = onOpenTheme) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = "Themes & Colors",
                    tint = roleColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            // User Role & Name Badge
            Surface(
                color = roleColor.copy(alpha = 0.1f),
                shape = RoundedCornerShape(20.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, roleColor.copy(alpha = 0.3f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = when (currentUser.role) {
                            UserRole.PRINCIPAL -> Icons.Filled.AdminPanelSettings
                            UserRole.TEACHER -> Icons.Filled.Person
                            UserRole.STUDENT -> Icons.Filled.School
                        },
                        contentDescription = null,
                        tint = roleColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = currentUser.displayName.take(14),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = roleColor
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Logout / Switch Portal Button
            IconButton(onClick = onLogout) {
                Icon(
                    imageVector = Icons.Filled.Logout,
                    contentDescription = "Logout / Switch Portal",
                    tint = Color(0xFFDC2626),
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(6.dp))
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = Color.White,
            titleContentColor = Color(0xFF0F172A)
        ),
        modifier = Modifier.shadow(1.dp)
    )
}

@Composable
fun PermanentSidebar(
    settings: SchoolSettingsEntity,
    currentUser: AuthUser,
    navigationGroups: List<NavCategoryGroup>,
    currentDestination: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    onOpenSearch: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxHeight(),
        color = Color(0xFFFFFFFF),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
    ) {
        SidebarContent(
            settings = settings,
            currentUser = currentUser,
            navigationGroups = navigationGroups,
            currentDestination = currentDestination,
            onNavigate = onNavigate,
            onOpenSearch = onOpenSearch,
            onLogout = onLogout
        )
    }
}

@Composable
fun SidebarContent(
    settings: SchoolSettingsEntity,
    currentUser: AuthUser,
    navigationGroups: List<NavCategoryGroup>,
    currentDestination: NavDestination,
    onNavigate: (NavDestination) -> Unit,
    onOpenSearch: () -> Unit,
    onLogout: () -> Unit
) {
    val roleColor = when (currentUser.role) {
        UserRole.PRINCIPAL -> Color(0xFF1E3A8A)
        UserRole.TEACHER -> Color(0xFF0D9488)
        UserRole.STUDENT -> Color(0xFF7C3AED)
    }

    val gradientColors = when (currentUser.role) {
        UserRole.PRINCIPAL -> listOf(Color(0xFF0F172A), Color(0xFF1E3A8A))
        UserRole.TEACHER -> listOf(Color(0xFF042F2E), Color(0xFF0D9488))
        UserRole.STUDENT -> listOf(Color(0xFF3B0764), Color(0xFF7C3AED))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Professional Header with School Crest & Brand Info
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(colors = gradientColors))
                .padding(horizontal = 16.dp, vertical = 18.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(50.dp),
                        shape = CircleShape,
                        color = Color.White,
                        shadowElevation = 6.dp,
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color(0xFFFCD34D))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.iksi_school_crest_1787083481245),
                            contentDescription = "School Logo",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize().padding(4.dp).clip(CircleShape)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Surface(
                            color = Color.White.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = currentUser.role.title.uppercase(),
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = currentUser.displayName,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = currentUser.subTitle,
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Quick Global Search Trigger in Sidebar
        if (currentUser.role != UserRole.STUDENT) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onOpenSearch() },
                color = Color(0xFFF8FAFC),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Quick Search...",
                        fontSize = 12.sp,
                        color = Color(0xFF64748B),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

        // Categorized Navigation List
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            navigationGroups.forEach { group ->
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = group.categoryName,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF94A3B8),
                        letterSpacing = 0.8.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                items(group.items.size) { index ->
                    val item = group.items[index]
                    val isSelected = currentDestination == item.destination

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 1.5.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigate(item.destination) },
                        color = if (isSelected) roleColor.copy(alpha = 0.1f) else Color.Transparent,
                        border = if (isSelected) androidx.compose.foundation.BorderStroke(1.dp, roleColor.copy(alpha = 0.3f)) else null
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(
                                    imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = if (isSelected) roleColor else Color(0xFF64748B),
                                    modifier = Modifier.size(20.dp)
                                )
                                Text(
                                    text = item.label,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) roleColor else Color(0xFF334155),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            if (item.badge != null) {
                                Surface(
                                    color = if (isSelected) roleColor else Color(0xFFF1F5F9),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text(
                                        text = item.badge,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else Color(0xFF64748B),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Switch Portal / Logout Button in Sidebar
            item {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onLogout() },
                    color = Color(0xFFFEF2F2),
                    border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Logout,
                            contentDescription = "Switch Portal",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Switch Portal / Logout",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFDC2626)
                        )
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(18.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "IB NE KHALDOON PORTAL",
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF94A3B8)
                    )
                    Text(
                        text = "Chander K Rajputan",
                        fontSize = 8.5.sp,
                        color = Color(0xFFCBD5E1)
                    )
                }
            }
        }
    }
}
