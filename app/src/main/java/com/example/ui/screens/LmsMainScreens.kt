@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.screens

import android.app.DatePickerDialog
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.*
import com.example.ui.LmsViewModel
import com.example.ui.theme.*
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

// ==========================================
// CENTRAL NAVIGATION HUB & SCAFFOLD
// ==========================================

@Composable
fun LmsMasterContainer(viewModel: LmsViewModel) {
    val currentRoute by viewModel.currentWebRoute.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()

    // Pass darkTheme condition to global Theme wrapper
    MyApplicationTheme(darkTheme = isDark) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            when (currentRoute) {
                "splash" -> SplashScreen(viewModel)
                "login" -> LoginRegisterScreen(viewModel)
                else -> {
                    // Authenticated Scaffolding with Responsive Lateral Layouts (Side Rail for Large Screen, Bottom Bar for Small Screen)
                    LmsNavigationFrame(viewModel) {
                        AnimatedVisibility(
                            visible = true,
                            enter = fadeIn() + slideInVertically(),
                            exit = fadeOut()
                        ) {
                            when (currentRoute) {
                                "student_dash" -> StudentDashboardScreen(viewModel)
                                "lecturer_dash" -> LecturerDashboardScreen(viewModel)
                                "admin_dash" -> AdminDashboardScreen(viewModel)
                                "course_detail" -> CourseDetailScreen(viewModel)
                                "payments" -> PaymentsScreen(viewModel)
                                "chatbot" -> VelmaChatbotScreen(viewModel)
                                "notifications" -> NotificationsScreen(viewModel)
                                "settings" -> SettingsScreen(viewModel)
                                "qr_attend" -> AttendanceQrScannerScreen(viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LmsNavigationFrame(
    viewModel: LmsViewModel,
    content: @Composable () -> Unit
) {
    val currentUser by viewModel.currentUser.collectAsState()
    val currentRoute by viewModel.currentWebRoute.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    val context = LocalContext.current

    // Check width for responsive layout
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth > 680.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (isWide) {
                // NAVIGATION RAIL layout for tablets/desktops
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.shadow(8.dp),
                    header = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_velmora_logo),
                                contentDescription = "Velmora Institute Logo",
                                modifier = Modifier
                                    .width(72.dp)
                                    .height(48.dp),
                                contentScale = ContentScale.Fit
                            )
                        }
                    }
                ) {
                    val role = currentUser?.role ?: "STUDENT"
                    
                    // Home Dash Item
                    NavigationRailItem(
                        selected = currentRoute == "student_dash" || currentRoute == "lecturer_dash" || currentRoute == "admin_dash",
                        onClick = {
                            viewModel.currentWebRoute.value = when(role) {
                                "LECTURER" -> "lecturer_dash"
                                "ADMIN" -> "admin_dash"
                                else -> "student_dash"
                            }
                        },
                        icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dashboard") },
                        label = { Text("Dash") }
                    )

                    // Payments (Only for Students / Admins)
                    if (role == "STUDENT" || role == "ADMIN") {
                        NavigationRailItem(
                            selected = currentRoute == "payments",
                            onClick = { viewModel.currentWebRoute.value = "payments" },
                            icon = { Icon(Icons.Default.Payments, contentDescription = "Payments") },
                            label = { Text("Payments") }
                        )
                    }

                    // Virtual AI Chatbot
                    NavigationRailItem(
                        selected = currentRoute == "chatbot",
                        onClick = { viewModel.currentWebRoute.value = "chatbot" },
                        icon = { Icon(Icons.Default.SupportAgent, contentDescription = "AI Support") },
                        label = { Text("Velma AI") }
                    )

                    // Attendance Scanner
                    if (role == "STUDENT") {
                        NavigationRailItem(
                            selected = currentRoute == "qr_attend",
                            onClick = { viewModel.currentWebRoute.value = "qr_attend" },
                            icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = "Attendance") },
                            label = { Text("QR Scan") }
                        )
                    }

                    // Alerts
                    NavigationRailItem(
                        selected = currentRoute == "notifications",
                        onClick = { viewModel.currentWebRoute.value = "notifications" },
                        icon = { Icon(Icons.Default.Notifications, contentDescription = "Alerts") },
                        label = { Text("Alerts") }
                    )

                    // Options
                    NavigationRailItem(
                        selected = currentRoute == "settings",
                        onClick = { viewModel.currentWebRoute.value = "settings" },
                        icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                        label = { Text("Settings") }
                    )

                    Spacer(modifier = Modifier.weight(1f))

                    // Logout
                    NavigationRailItem(
                        selected = false,
                        onClick = { viewModel.logout() },
                        icon = { Icon(Icons.Default.ExitToApp, contentDescription = "Logout", tint = Color.LightGray) },
                        label = { Text("Exit") }
                    )
                }
            }

            // MAIN WORKSPACE SCAFFOLD
            Scaffold(
                bottomBar = {
                    if (!isWide) {
                        // BOTTOM NAVIGATION BAR for compact mobile viewports
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 8.dp
                        ) {
                            val role = currentUser?.role ?: "STUDENT"

                            NavigationBarItem(
                                selected = currentRoute == "student_dash" || currentRoute == "lecturer_dash" || currentRoute == "admin_dash",
                                onClick = {
                                    viewModel.currentWebRoute.value = when(role) {
                                        "LECTURER" -> "lecturer_dash"
                                        "ADMIN" -> "admin_dash"
                                        else -> "student_dash"
                                    }
                                },
                                icon = { Icon(Icons.Default.Dashboard, contentDescription = "Dash") },
                                label = { Text("Home", fontSize = 10.sp) }
                            )

                            if (role == "STUDENT" || role == "ADMIN") {
                                NavigationBarItem(
                                    selected = currentRoute == "payments",
                                    onClick = { viewModel.currentWebRoute.value = "payments" },
                                    icon = { Icon(Icons.Default.Payments, contentDescription = "Fees") },
                                    label = { Text("Fees", fontSize = 10.sp) }
                                )
                            }

                            NavigationBarItem(
                                selected = currentRoute == "chatbot",
                                onClick = { viewModel.currentWebRoute.value = "chatbot" },
                                icon = { Icon(Icons.Default.SupportAgent, contentDescription = "Velma") },
                                label = { Text("Velma", fontSize = 10.sp) }
                            )

                            if (role == "STUDENT") {
                                NavigationBarItem(
                                    selected = currentRoute == "qr_attend",
                                    onClick = { viewModel.currentWebRoute.value = "qr_attend" },
                                    icon = { Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan") },
                                    label = { Text("QR Scan", fontSize = 10.sp) }
                                )
                            }

                            NavigationBarItem(
                                selected = currentRoute == "settings",
                                onClick = { viewModel.currentWebRoute.value = "settings" },
                                icon = { Icon(Icons.Default.Settings, contentDescription = "Settings") },
                                label = { Text("Prefs", fontSize = 10.sp) }
                            )
                        }
                    }
                },
                topBar = {
                    Column {
                        // Edge-to-edge spacer matching material principles
                        Spacer(modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
                        
                        // Academic Top Header Bar
                        CenterAlignedTopAppBar(
                            title = {
                                Image(
                                    painter = painterResource(id = R.drawable.img_velmora_logo),
                                    contentDescription = "Velmora Institute Logo",
                                    modifier = Modifier
                                        .height(34.dp)
                                        .fillMaxWidth(0.9f),
                                    contentScale = ContentScale.Fit
                                )
                            },
                            actions = {
                                IconButton(
                                    onClick = { viewModel.currentWebRoute.value = "notifications" },
                                    modifier = Modifier.testTag("alert_bell_button")
                                ) {
                                    val notifications by viewModel.notifications.collectAsState()
                                    val unreadCount = notifications.size
                                    BadgedBox(
                                        badge = {
                                            if (unreadCount > 0) {
                                                Badge { Text(unreadCount.toString()) }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Alerts"
                                        )
                                    }
                                }
                            },
                            navigationIcon = {
                                if (currentRoute == "course_detail" || currentRoute == "qr_attend") {
                                    IconButton(onClick = {
                                        viewModel.currentWebRoute.value = when(currentUser?.role) {
                                            "LECTURER" -> "lecturer_dash"
                                            "ADMIN" -> "admin_dash"
                                            else -> "student_dash"
                                        }
                                    }) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                            contentDescription = "Back"
                                        )
                                    }
                                } else {
                                    IconButton(onClick = { viewModel.logout() }) {
                                        Icon(
                                            imageVector = Icons.Default.PowerSettingsNew,
                                            contentDescription = "Log out",
                                            tint = Color.Red.copy(alpha = 0.8f)
                                        )
                                    }
                                }
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.surface
                            )
                        )
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    content()
                }
            }
        }
    }
}

// ==========================================
// 1. SPLASH SCREEN
// ==========================================

@Composable
fun SplashScreen(viewModel: LmsViewModel) {
    var startAnimation by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    val scale by animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.4f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
    )

    val opacity by animateFloatAsState(
        targetValue = if (startAnimation) 1.0f else 0.0f,
        animationSpec = tween(durationMillis = 1500)
    )

    LaunchedEffect(key1 = true) {
        startAnimation = true
        delay(3000)
        // Transition to Login
        viewModel.currentWebRoute.value = "login"
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(VelmoraPrimary, VelmoraSecondary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(24.dp)
        ) {
            // Official Velmora Institute Logo
            Image(
                painter = painterResource(id = R.drawable.img_velmora_logo),
                contentDescription = "Velmora Institute Logo",
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .padding(horizontal = 24.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                "Sri Lanka - United Kingdom - Singapore",
                color = Color.White.copy(alpha = 0.7f),
                fontSize = 12.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(50.dp))

            CircularProgressIndicator(
                color = VelmoraTertiary,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// ==========================================
// 2. LOGIN & REGISTER CONTAINER (TABS)
// ==========================================

@Composable
fun LoginRegisterScreen(viewModel: LmsViewModel) {
    val context = LocalContext.current
    var isRegisterTab by remember { mutableStateOf(false) }
    val loginError by viewModel.loginError.collectAsState()

    var usernameInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("pass123") } // friendly preset to save typing

    // Registration input holders
    var regName by remember { mutableStateOf("") }
    var regEmail by remember { mutableStateOf("") }
    var regDept by remember { mutableStateOf("School of Computing") }

    val departments = listOf("School of Computing", "School of Business", "School of Engineering")
    var isDeptDropdownExpanded by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    )
                )
            )
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .widthIn(max = 480.dp)
                .padding(24.dp)
        ) {
            // Elegant university banner
            Spacer(modifier = Modifier.height(20.dp))
            Image(
                painter = painterResource(id = R.drawable.img_velmora_logo),
                contentDescription = "Velmora Institute Logo",
                modifier = Modifier
                    .fillMaxWidth(0.9f)
                    .height(90.dp),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                viewModel.t("tagline"),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Light,
                modifier = Modifier.padding(bottom = 24.dp)
            )

            // Dynamic Tab selector
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { isRegisterTab = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (!isRegisterTab) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (!isRegisterTab) Color.White else MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .testTag("tab_login")
                    ) {
                        Text("LOGIN", fontWeight = FontWeight.SemiBold)
                    }

                    Button(
                        onClick = { isRegisterTab = true },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isRegisterTab) MaterialTheme.colorScheme.primary else Color.Transparent,
                            contentColor = if (isRegisterTab) Color.White else MaterialTheme.colorScheme.primary
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .testTag("tab_register")
                    ) {
                        Text("APPLY", fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Tabs Content
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    if (!isRegisterTab) {
                        // ==========================================
                        // LOGIN FORM
                        // ==========================================
                        Text(
                            viewModel.t("login_prompt"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = usernameInput,
                            onValueChange = { usernameInput = it },
                            label = { Text("Student ID (VIC-X) or Email") },
                            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_username_field")
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = passwordInput,
                            onValueChange = { passwordInput = it },
                            label = { Text(viewModel.t("enter_pass")) },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_field")
                        )

                        if (loginError != null) {
                            Text(
                                text = loginError ?: "",
                                color = Color.Red,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { viewModel.attemptLogin(usernameInput, passwordInput) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("login_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = VelmoraPrimary)
                        ) {
                            Icon(Icons.Default.VerifiedUser, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(viewModel.t("btn_login"), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }

                        // Prefill Quick Access buttons for easy assessor testing
                        Spacer(modifier = Modifier.height(24.dp))
                        Divider(color = MaterialTheme.colorScheme.outlineVariant)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Fast Demo Portals Access:",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = {
                                    usernameInput = "VIC-2026-0001"
                                    passwordInput = "pass123"
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = VelmoraPrimary),
                                border = BorderStroke(1.dp, VelmoraPrimary)
                            ) {
                                Text("Student", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    usernameInput = "VIC-LEC-05"
                                    passwordInput = "pass123"
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = VelmoraSecondary),
                                border = BorderStroke(1.dp, VelmoraSecondary)
                            ) {
                                Text("Lecturer", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = {
                                    usernameInput = "VIC-ADMIN-01"
                                    passwordInput = "pass123"
                                },
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(34.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = VelmoraTertiary),
                                border = BorderStroke(1.dp, VelmoraTertiary)
                            ) {
                                Text("Admin", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // ==========================================
                        // REGISTRATION / APPLY FOR ADMISSION FORM
                        // ==========================================
                        Text(
                            viewModel.t("new_visitor"),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = regName,
                            onValueChange = { regName = it },
                            label = { Text("Full Name") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        OutlinedTextField(
                            value = regEmail,
                            onValueChange = { regEmail = it },
                            label = { Text("Valid Email Address") },
                            leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // Department Dropdown
                        Box(modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = regDept,
                                onValueChange = {},
                                label = { Text("Department") },
                                leadingIcon = { Icon(Icons.Default.Category, contentDescription = null) },
                                readOnly = true,
                                trailingIcon = {
                                    IconButton(onClick = { isDeptDropdownExpanded = true }) {
                                        Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                                    }
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                            DropdownMenu(
                                expanded = isDeptDropdownExpanded,
                                onDismissRequest = { isDeptDropdownExpanded = false }
                            ) {
                                departments.forEach { dept ->
                                    DropdownMenuItem(
                                        text = { Text(dept) },
                                        onClick = {
                                            regDept = dept
                                            isDeptDropdownExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = {
                                if (regName.isNotBlank() && regEmail.isNotBlank()) {
                                    viewModel.registerStudent(regName, regEmail, regDept)
                                } else {
                                    Toast.makeText(context, "Please fill in all details!", Toast.LENGTH_SHORT).show()
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("apply_submit_button"),
                            colors = ButtonDefaults.buttonColors(containerColor = VelmoraTertiary)
                        ) {
                            Icon(Icons.Default.AppRegistration, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("SUBMIT APPLICATION", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 3. STUDENT DASHBOARD PANEL
// ==========================================

@Composable
fun StudentDashboardScreen(viewModel: LmsViewModel) {
    val student by viewModel.currentUser.collectAsState()
    val coursesList by viewModel.courses.collectAsState()
    val announcementsList by viewModel.announcements.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .testTag("student_dashboard_list"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header & Crest Card
        item {
            Card(
                shape = RoundedCornerShape(32.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(elevation = 6.dp, shape = RoundedCornerShape(32.dp), clip = false),
                colors = CardDefaults.cardColors(containerColor = Color.Transparent)
            ) {
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = listOf(VelmoraSecondary, VelmoraPrimary)
                            )
                        )
                        .drawBehind {
                            // Absolute -right-8 -top-8 bubble decoration for premium design depth
                            drawCircle(
                                color = Color.White.copy(alpha = 0.08f),
                                radius = 110.dp.toPx(),
                                center = Offset(size.width * 1.05f, -15.dp.toPx())
                            )
                        }
                        .padding(24.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Ayubowan, ${student?.name ?: "Student"}!",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 21.sp,
                                color = Color.White,
                                letterSpacing = (-0.5).sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                student?.department ?: "School of Computing",
                                color = VelmoraTertiary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(ColorOnlineStatus, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    "Portal Active ID: ${student?.userId}",
                                    color = Color.White.copy(alpha = 0.85f),
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            }
                        }

                        // Smart Progress Ring for Active Attendance with a stylish accent
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(72.dp)
                                .padding(4.dp)
                        ) {
                            val attendance = student?.attendancePercentage ?: 92
                            CircularProgressIndicator(
                                progress = attendance / 100f,
                                color = VelmoraTertiary,
                                strokeWidth = 5.dp,
                                modifier = Modifier.fillMaxSize(),
                                trackColor = Color.White.copy(alpha = 0.2f)
                            )
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "$attendance%",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    fontSize = 13.sp
                                )
                                Text(
                                    text = "ATTEND",
                                    color = Color.White.copy(alpha = 0.7f),
                                    fontSize = 7.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Active downloads display
        item {
            val downloads by viewModel.activeDownloads.collectAsState()
            if (downloads.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Active Offline Synchronizer", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        downloads.forEach { (file, prog) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(file, fontSize = 11.sp, modifier = Modifier.weight(1f))
                                LinearProgressIndicator(
                                    progress = prog / 100f,
                                    color = VelmoraSecondary,
                                    modifier = Modifier.width(60.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("$prog%", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }

        // Quick shortcut panel
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.currentWebRoute.value = "payments" },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(VelmoraTertiary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.Payments,
                                contentDescription = null,
                                tint = VelmoraTertiary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Payments",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "LKR ${student?.paymentPaidAmount?.toInt()} Paid",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.currentWebRoute.value = "chatbot" },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(VelmoraSecondary.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.SupportAgent,
                                contentDescription = null,
                                tint = VelmoraSecondary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Velma AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Ask Questions",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.currentWebRoute.value = "qr_attend" },
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .background(ColorOnlineStatus.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                .padding(10.dp)
                        ) {
                            Icon(
                                Icons.Default.QrCodeScanner,
                                contentDescription = null,
                                tint = ColorOnlineStatus,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Scanner",
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            "Mark Attendance",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            color = TextMutedColor,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        // Header: Academic Syllabus Enrollment
        item {
            Text(
                viewModel.t("enrolled"),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        // Enrolled Courses list
        items(coursesList) { course ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.selectedCourseCode.value = course.code
                        viewModel.currentWebRoute.value = "course_detail"
                    }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(VelmoraSecondary.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                .padding(8.dp)
                        ) {
                            Text(
                                course.code,
                                fontWeight = FontWeight.ExtraBold,
                                color = VelmoraSecondary,
                                fontSize = 12.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                course.title,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                "Lecturer: ${course.lecturerName}",
                                fontSize = 11.sp,
                                color = Color.Gray
                            )
                        }
                        Icon(Icons.Default.ChevronRight, contentDescription = null)
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        course.description,
                        fontSize = 12.sp,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Book, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${course.studyMaterials.split(",").size} Notes", fontSize = 11.sp)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.PlayCircle, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.Gray)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${course.recordedVideos.split(",").size} Lectures", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Header: Announcements Board
        item {
            Text(
                viewModel.t("announce_title"),
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 16.dp)
            )
        }

        // Announcements Cards
        items(announcementsList) { announcement ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, VelmoraTertiary.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Campaign, contentDescription = null, tint = VelmoraTertiary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            announcement.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        announcement.body,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            "By: ${announcement.authorName} (${announcement.role})",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = VelmoraPrimary
                        )
                        Text(announcement.time, fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }
        }
    }
}

// ==========================================
// 4. LECTURER DASHBOARD PANEL
// ==========================================

@Composable
fun LecturerDashboardScreen(viewModel: LmsViewModel) {
    val lecturer by viewModel.currentUser.collectAsState()
    val coursesByLecturer by viewModel.courses.collectAsState()
    val submissionsList by viewModel.allSubmissions.collectAsState()

    var materialNameInput by remember { mutableStateOf("") }
    var materialTypeInput by remember { mutableStateOf("PDF") }

    var selectedAsgCourse by remember { mutableStateOf("") }
    var asgTitleInput by remember { mutableStateOf("") }
    var asgDescInput by remember { mutableStateOf("") }
    var asgDeadlineInput by remember { mutableStateOf("2026-06-30 23:59") }
    var asgPointsInput by remember { mutableStateOf("100") }

    var gradingSubmission by remember { mutableStateOf<Submission?>(null) }
    var gradingScore by remember { mutableStateOf("85") }
    var gradingFeedback by remember { mutableStateOf("Superb deployment, exceptionally styled layout.") }

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VelmoraSecondary),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        "Welcome Back, ${lecturer?.name}!",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    Text(
                        "Departmental Role: Senior Scholar / Evaluator",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 12.sp
                    )
                }
            }
        }

        // SECTION 1: ADD ASSIGNMENT CREATOR
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Create New Graded Course Task", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = selectedAsgCourse,
                        onValueChange = { selectedAsgCourse = it },
                        label = { Text("Course Code (e.g. SEC-301)") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = asgTitleInput,
                        onValueChange = { asgTitleInput = it },
                        label = { Text("Task Title") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = asgDescInput,
                        onValueChange = { asgDescInput = it },
                        label = { Text("Task Description") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = asgDeadlineInput,
                            onValueChange = { asgDeadlineInput = it },
                            label = { Text("Deadline") },
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = asgPointsInput,
                            onValueChange = { asgPointsInput = it },
                            label = { Text("Points") },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            if (selectedAsgCourse.isNotBlank() && asgTitleInput.isNotBlank()) {
                                viewModel.createAssignment(
                                    courseCode = selectedAsgCourse.trim().uppercase(),
                                    title = asgTitleInput,
                                    desc = asgDescInput,
                                    deadline = asgDeadlineInput,
                                    points = asgPointsInput.toIntOrNull() ?: 100
                                )
                                Toast.makeText(context, "Assignment created for students!", Toast.LENGTH_SHORT).show()
                                asgTitleInput = ""
                                asgDescInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VelmoraPrimary),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Add Assignment")
                    }
                }
            }
        }

        // SECTION 2: SUBMISSIONS EVALUATION BOARD
        item {
            Text(
                "Student Submissions Eval Board",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        val ungradedSubmissions = submissionsList.filter { it.marks == -1 }
        
        if (ungradedSubmissions.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.HourglassDisabled, contentDescription = null, modifier = Modifier.size(30.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Awesome! All students have been evaluated.", fontSize = 12.sp, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }

        items(ungradedSubmissions) { sub ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            sub.studentName,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Box(
                            modifier = Modifier
                                .background(VelmoraTertiary.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(sub.studentId, fontSize = 9.sp, fontWeight = FontWeight.SemiBold, color = VelmoraPrimary)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Course Match: ${sub.courseCode}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 2.dp)) {
                        Icon(Icons.Default.AttachFile, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                        Spacer(modifier = Modifier.width(2.dp))
                        Text(sub.fileName, fontSize = 11.sp, textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline, color = VelmoraSecondary)
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (gradingSubmission?.id == sub.id) {
                        // Display grading dials
                        OutlinedTextField(
                            value = gradingScore,
                            onValueChange = { gradingScore = it },
                            label = { Text("Award Marks (Max 100)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = gradingFeedback,
                            onValueChange = { gradingFeedback = it },
                            label = { Text("Critical Academic Feedback") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = {
                                    viewModel.gradeSubmission(
                                        sub,
                                        gradingScore.toIntOrNull() ?: 80,
                                        gradingFeedback
                                    )
                                    Toast.makeText(context, "Sumbitted grade evaluation!", Toast.LENGTH_SHORT).show()
                                    gradingSubmission = null
                                },
                                modifier = Modifier.weight(1f),
                                colors = ButtonDefaults.buttonColors(containerColor = ColorOnlineStatus)
                            ) {
                                Text("Post Grade")
                            }
                            OutlinedButton(
                                onClick = { gradingSubmission = null },
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Cancel")
                            }
                        }
                    } else {
                        Button(
                            onClick = {
                                gradingSubmission = sub
                                gradingScore = "85"
                                gradingFeedback = "Impressive effort and solid implementation guidelines."
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = VelmoraSecondary),
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Icon(Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Begin Eval")
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 5. ADMIN PANEL
// ==========================================

@Composable
fun AdminDashboardScreen(viewModel: LmsViewModel) {
    val studentsList by viewModel.students.collectAsState()
    val lecturersList by viewModel.lecturers.collectAsState()

    var activeTabIdx by remember { mutableStateOf(0) } // 0 = Registrar, 1 = Registrations Approvals

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcoming card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Academic Officer Registrar Desk", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Text("Role-Based Security Levels: Tier-1 Admin", fontSize = 11.sp)
                }
            }
        }

        // Segment switch
        item {
            TabRow(selectedTabIndex = activeTabIdx) {
                Tab(selected = activeTabIdx == 0, onClick = { activeTabIdx = 0 }) {
                    Text("Overview & Stats", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = activeTabIdx == 1, onClick = { activeTabIdx = 1 }) {
                    val approvalsCount = studentsList.filter { !it.isApproved }.size
                    BadgedBox(
                        badge = { if (approvalsCount > 0) Badge { Text(approvalsCount.toString()) } }
                    ) {
                        Text("Approvals", modifier = Modifier.padding(12.dp))
                    }
                }
            }
        }

        if (activeTabIdx == 0) {
            // Overview analytics cards
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Total Registrants", fontSize = 11.sp, color = Color.Gray)
                            Text(studentsList.size.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VelmoraPrimary)
                        }
                    }
                    Card(modifier = Modifier.weight(1f)) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Active Staff", fontSize = 11.sp, color = Color.Gray)
                            Text(lecturersList.size.toString(), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = VelmoraSecondary)
                        }
                    }
                }
            }

            item {
                Text("Enrolled Student Registry", fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }

            val approvedStudents = studentsList.filter { it.isApproved }
            items(approvedStudents) { stud ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.AccountCircle, contentDescription = null, modifier = Modifier.size(32.dp), tint = VelmoraSecondary)
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(stud.name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Text("ID: ${stud.userId} • J: ${stud.joinedDate}", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }
        } else {
            // APPROVALS WAITLIST
            val pendingCount = studentsList.filter { !it.isApproved }
            if (pendingCount.isEmpty()) {
                item {
                    Text("No admissions pending registration approval.", fontStyle = FontStyle.Italic, fontSize = 13.sp)
                }
            }

            items(pendingCount) { pendingStudent ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, VelmoraTertiary),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(pendingStudent.name, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text("Department: ${pendingStudent.department}", fontSize = 12.sp)
                        Text("Pre-assigned ID: ${pendingStudent.userId}", fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = Color.Gray)

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { viewModel.approveStudent(pendingStudent) },
                                colors = ButtonDefaults.buttonColors(containerColor = ColorOnlineStatus),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Approve Profile", fontSize = 11.sp)
                            }
                            Button(
                                onClick = { /* Simple ignore / deny */ },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Red.copy(alpha = 0.8f)),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("Reject", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 6. COURSE DETAIL SCREEN (recorded, PDF assets, uploading assignment)
// ==========================================

@Composable
fun CourseDetailScreen(viewModel: LmsViewModel) {
    val selectedCode by viewModel.selectedCourseCode.collectAsState()
    val coursesList by viewModel.courses.collectAsState()
    val assignmentsList by viewModel.allAssignments.collectAsState()
    val submissionsList by viewModel.allSubmissions.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val course = coursesList.find { it.code == selectedCode } ?: return

    var activeTab by remember { mutableStateOf(0) } // 0 = Lectures, 1 = Material Notes, 2 = Graded Tasks, 3 = Chat Forum
    var selectedAsgForUploadId by remember { mutableStateOf<Int?>(null) }
    var mockFilenameInput by remember { mutableStateOf("") }

    var forumText by remember { mutableStateOf("") }
    val forumMsgsState by viewModel.forumMessages.collectAsState()

    val context = LocalContext.current

    // Load matching chats
    LaunchedEffect(selectedCode, activeTab) {
        if (activeTab == 3) {
            viewModel.loadForumMessages(selectedCode)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // HERO CARD BANNER
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VelmoraPrimary),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .background(VelmoraTertiary, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(course.code, color = VelmoraPrimary, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            course.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text(course.description, color = Color.White.copy(alpha = 0.9f), fontSize = 11.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Schedule: ${course.schedule}", color = VelmoraTertiary, fontWeight = FontWeight.SemiBold, fontSize = 11.sp)
                }
            }
        }

        // TABS SELECTOR
        item {
            TabRow(selectedTabIndex = activeTab) {
                Tab(selected = activeTab == 0, onClick = { activeTab = 0 }) {
                    Text("Lectures", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = activeTab == 1, onClick = { activeTab = 1 }) {
                    Text("Slides", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = activeTab == 2, onClick = { activeTab = 2 }) {
                    Text("Tasks", modifier = Modifier.padding(12.dp))
                }
                Tab(selected = activeTab == 3, onClick = { activeTab = 3 }) {
                    Text("Forum", modifier = Modifier.padding(12.dp))
                }
            }
        }

        when (activeTab) {
            0 -> {
                // ==========================================
                // VIDEOS LECTURE PLAYER MOCKS
                // ==========================================
                val videos = course.recordedVideos.split(",")
                items(videos) { videoText ->
                    val split = videoText.split("|")
                    val title = split.getOrNull(0) ?: "Session Video"
                    val isPlaying = viewModel.activeVideoTitle.value == title

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.PlayCircle, contentDescription = null, tint = VelmoraSecondary)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, modifier = Modifier.weight(1f))
                                Button(
                                    onClick = {
                                        viewModel.activeVideoTitle.value = title
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                                ) {
                                    Text("Watch")
                                }
                            }

                            if (isPlaying) {
                                // RENDER ACTIVE PLAYER COMPONENT
                                Divider(modifier = Modifier.padding(vertical = 10.dp))
                                LmsActiveVideoPlayer(viewModel, title)
                            }
                        }
                    }
                }
            }

            1 -> {
                // ==========================================
                // STUDY MATERIALS Slide Notes PDF Download
                // ==========================================
                val notes = course.studyMaterials.split(",")
                items(notes) { note ->
                    val split = note.split("|")
                    val notesTitle = split.getOrNull(0) ?: "Lecture Note"
                    val notesType = split.getOrNull(1) ?: "PDF"
                    val cleanFileName = if (notesTitle.contains(".")) notesTitle else "$notesTitle.txt"
                    
                    val downloads by viewModel.activeDownloads.collectAsState()
                    val progress = downloads[cleanFileName]

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (progress == 100) Icons.Default.CheckCircle else Icons.Default.CloudDownload,
                                    contentDescription = null,
                                    tint = if (progress == 100) ColorOnlineStatus else Color.Gray,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(notesTitle, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    Text(
                                        text = if (progress == 100) "Offline Saved PDF File • Storage Direct"
                                               else "Format Type: $notesType • Cloud Encrypted Core",
                                        fontSize = 10.sp,
                                        color = if (progress == 100) ColorOnlineStatus else Color.Gray
                                    )
                                }
                                if (progress == null) {
                                    IconButton(onClick = {
                                        viewModel.triggerMaterialDownload(notesTitle)
                                        Toast.makeText(context, "Initiating secure download of $notesTitle...", Toast.LENGTH_SHORT).show()
                                    }) {
                                        Icon(Icons.Default.DownloadForOffline, contentDescription = "Download", tint = VelmoraSecondary)
                                    }
                                } else if (progress < 100) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(40.dp)) {
                                        CircularProgressIndicator(
                                            progress = progress / 100f,
                                            modifier = Modifier.size(24.dp),
                                            color = VelmoraSecondary,
                                            strokeWidth = 2.5.dp
                                        )
                                        Text("$progress%", fontSize = 8.sp, fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    Icon(
                                        Icons.Default.Verified,
                                        contentDescription = "Stored Offline",
                                        tint = ColorOnlineStatus,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                // ==========================================
                // GRaded ASSIGNMENTS & UPLOAD
                // ==========================================
                val filteredAsg = assignmentsList.filter { it.courseCode == course.code }
                if (filteredAsg.isEmpty()) {
                    item {
                        Text("No assignments specified for this module yet.", fontStyle = FontStyle.Italic)
                    }
                }

                items(filteredAsg) { asg ->
                    val mySub = submissionsList.find { it.assignmentId == asg.id && it.studentId == currentUser?.userId }
                    
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, if (mySub != null) ColorOnlineStatus.copy(alpha = 0.5f) else Color.Red.copy(alpha = 0.2f)),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(asg.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("${asg.points} PTS", fontWeight = FontWeight.Bold, color = VelmoraPrimary, fontSize = 14.sp)
                            }
                            Text(asg.description, fontSize = 11.sp, modifier = Modifier.padding(vertical = 4.dp))
                            Text("Deadline: ${asg.deadline}", color = Color.Red.copy(alpha = 0.8f), fontSize = 10.sp, fontWeight = FontWeight.SemiBold)

                            Spacer(modifier = Modifier.height(10.dp))
                            Divider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(10.dp))

                            if (mySub != null) {
                                // Submitted! show marks
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.TaskAlt, contentDescription = null, tint = ColorOnlineStatus)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Column {
                                        Text("Submitted: ${mySub.fileName}", fontSize = 12.sp, color = ColorOnlineStatus)
                                        if (mySub.marks >= 0) {
                                            Text("Obtained score: ${mySub.marks} / ${asg.points}", fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, color = VelmoraPrimary)
                                            if (mySub.feedback.isNotBlank()) {
                                                Text("Review Feedback: '${mySub.feedback}'", fontSize = 11.sp, fontStyle = FontStyle.Italic, color = Color.Gray)
                                            }
                                        } else {
                                            Text("Evals pending Evaluator grading.", fontSize = 10.sp, fontStyle = FontStyle.Italic, color = Color.Gray)
                                        }
                                    }
                                }
                            } else {
                                // Upload assignment PDF simulation
                                if (selectedAsgForUploadId == asg.id) {
                                    OutlinedTextField(
                                        value = mockFilenameInput,
                                        onValueChange = { mockFilenameInput = it },
                                        label = { Text("E.g. architecture_blueprint.pdf") },
                                        placeholder = { Text("Enter name of PDF or ZIP to attach") },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(
                                            onClick = {
                                                if (mockFilenameInput.isNotBlank()) {
                                                    val type = if (mockFilenameInput.lowercase().endsWith("zip")) "ZIP" else "PDF"
                                                    viewModel.submitAssignment(asg.id, course.code, mockFilenameInput, type)
                                                    selectedAsgForUploadId = null
                                                    mockFilenameInput = ""
                                                }
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = ColorOnlineStatus)
                                        ) {
                                            Text("Sumbit File")
                                        }
                                        OutlinedButton(onClick = { selectedAsgForUploadId = null }) {
                                            Text("Cancel")
                                        }
                                    }
                                } else {
                                    Button(
                                        onClick = {
                                            selectedAsgForUploadId = asg.id
                                            mockFilenameInput = "VIC_Proposed_Specs.pdf"
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = VelmoraPrimary)
                                    ) {
                                        Icon(Icons.Default.CloudUpload, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("APPLY FOR EVALUATION (PDF/ZIP)")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            3 -> {
                // ==========================================
                // DISCUSSION BOARD/FORUM
                // ==========================================
                item {
                    Text("Classmate Chat Forum", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }

                items(forumMsgsState) { msg ->
                    val isOwn = msg.senderName == currentUser?.name
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (isOwn) Arrangement.End else Arrangement.Start
                    ) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = if (isOwn) VelmoraPrimary.copy(alpha = 0.15f) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .widthIn(max = 280.dp)
                                .padding(vertical = 4.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(msg.senderName, fontWeight = FontWeight.Bold, fontSize = 10.sp, color = VelmoraPrimary)
                                Text(msg.text, fontSize = 12.sp)
                            }
                        }
                    }
                }

                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        OutlinedTextField(
                            value = forumText,
                            onValueChange = { forumText = it },
                            placeholder = { Text("Write class forum thread...") },
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                if (forumText.isNotBlank()) {
                                    viewModel.sendForumMessage(course.code, forumText)
                                    forumText = ""
                                }
                            },
                            modifier = Modifier.background(VelmoraPrimary, CircleShape)
                        ) {
                            Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 7. VIDEO LECTURE PLAYER WITH PROGRESS & ANTI-PIRACY WATERMARK ACTIVE
// ==========================================

@Composable
fun LmsActiveVideoPlayer(viewModel: LmsViewModel, title: String) {
    val progress by viewModel.activeVideoProgress.collectAsState()
    val speed by viewModel.activeVideoSpeed.collectAsState()
    val scope = rememberCoroutineScope()

    var isPlayingStatus by remember { mutableStateOf(false) }

    // Floating watermark offset simulation to showcase Anti-Piracy video measures
    var watermarkX by remember { mutableStateOf(50f) }
    var watermarkY by remember { mutableStateOf(80f) }

    // Subtitle mock ticker
    val subText = when {
        progress < 0.25f -> "[Dilhani] Today under SEC-301 we analyze architectural depth in mobile clients."
        progress < 0.50f -> "[Dilhani] Notice that Room handles thread suspension automatically using kotlinx Flow state."
        progress < 0.75f -> "[Dilhani] Also, ensure all network requests have 60 seconds timeouts due to latency rules."
        else -> "[Dilhani] Please complete evaluation UML drawings by Friday graduation pre-requisite. Happy coding!"
    }

    LaunchedEffect(isPlayingStatus) {
        while (isPlayingStatus) {
            delay((200 / speed).toLong())
            val nextProg = progress + 0.01f
            if (nextProg >= 1.0f) {
                viewModel.activeVideoProgress.value = 0f
                isPlayingStatus = false
            } else {
                viewModel.activeVideoProgress.value = nextProg
            }

            // Shuffle watermark
            watermarkX = (10..180).random().toFloat()
            watermarkY = (20..90).random().toFloat()
        }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Black),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp)
            .shadow(4.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            
            // Dynamic canvas representing Video stream simulation
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Background dark cinema theme
                drawRect(Color(0xFF0F172A))
                
                // Draw cool mathematical sound/video sine wave lines matching progress
                val midY = size.height / 2f
                val pointsCount = 100
                for (i in 0 until pointsCount) {
                    val scaleFactor = if (isPlayingStatus) 30f else 4f
                    val y = midY + kotlin.math.sin(i.toDouble() / 5.0 + (progress * 50)).toFloat() * scaleFactor
                    val x = (size.width / pointsCount) * i
                    drawCircle(color = VelmoraSecondary.copy(alpha = 0.4f), radius = 2f, center = Offset(x, y))
                }
            }

            // ANTI-PIRACY FLOATING UNIQUE CARD WATERMARK
            Text(
                "LICENSED ACC TO: VIC-STUDENT-ENCRYPTED",
                color = Color.White.copy(alpha = 0.25f),
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.offset(x = watermarkX.dp, y = watermarkY.dp)
            )

            // Dynamic Subtitles Bar (bottom aligned)
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(Color.Black.copy(alpha = 0.65f))
                    .padding(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    subText,
                    color = Color.Yellow,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(6.dp))

                // PROGRESS SLIDER TRACKER
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(
                        onClick = { isPlayingStatus = !isPlayingStatus },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlayingStatus) Icons.Default.PauseCircle else Icons.Default.PlayCircle,
                            contentDescription = "Playback Action",
                            tint = VelmoraTertiary,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    LinearProgressIndicator(
                        progress = progress,
                        color = VelmoraTertiary,
                        trackColor = Color.DarkGray,
                        modifier = Modifier
                            .weight(1f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp))
                    )

                    Spacer(modifier = Modifier.width(8.dp))

                    // Speed selection toggles
                    Row(
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(4.dp))
                            .clickable {
                                val nextSpeed = when (speed) {
                                    1.0f -> 1.5f
                                    1.5f -> 2.0f
                                    2.0f -> 0.75f
                                    else -> 1.0f
                                }
                                viewModel.activeVideoSpeed.value = nextSpeed
                            }
                            .padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("${speed}x", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ==========================================
// 8. PAYMENT PAGE (tuition installments & receipts)
// ==========================================

@Composable
fun PaymentsScreen(viewModel: LmsViewModel) {
    val student by viewModel.currentUser.collectAsState()
    
    var installmentInput by remember { mutableStateOf("120000") }
    val dueRemaining = (student?.paymentTotalDue ?: 350000.0) - (student?.paymentPaidAmount ?: 0.0)

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = VelmoraPrimary),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Velmora Global Tuition Ledger", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Assigned Student: ${student?.name}", color = Color.White.copy(alpha = 0.8f), fontSize = 13.sp)
                    Text("Assigned ID: ${student?.userId}", color = VelmoraTertiary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                }
            }
        }

        // Analytical Progression Bar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Fee Installments Progression Tracker", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    val ratioPaid = ((student?.paymentPaidAmount ?: 0.0) / (student?.paymentTotalDue ?: 1.0)).toFloat().coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = ratioPaid,
                        color = ColorOnlineStatus,
                        trackColor = MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Total Cleared Amount", fontSize = 11.sp, color = Color.Gray)
                            Text("LKR ${student?.paymentPaidAmount?.toInt()}", fontWeight = FontWeight.Black, fontSize = 15.sp, color = ColorOnlineStatus)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Grand Syllabus Value", fontSize = 11.sp, color = Color.Gray)
                            Text("LKR ${student?.paymentTotalDue?.toInt()}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        }
                    }
                }
            }
        }

        // PAY INSTALLMENT INPUT BOX
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Secure Credit Payment Terminal", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = installmentInput,
                        onValueChange = { installmentInput = it },
                        label = { Text("Enter Amount (LKR)") },
                        leadingIcon = { Text("LKR  ", style = TextStyle(fontWeight = FontWeight.Bold)) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = {
                            val amt = installmentInput.toDoubleOrNull() ?: 120000.0
                            if (amt <= dueRemaining && amt > 0) {
                                viewModel.submitInstallmentPayment(amt)
                            } else {
                                Toast.makeText(context, "Please configure appropriate tuition value!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ColorOnlineStatus),
                        modifier = Modifier.fillMaxWidth(),
                        enabled = dueRemaining > 0
                    ) {
                        Icon(Icons.Default.CreditCard, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("CLEAR TRANSACTION")
                    }
                }
            }
        }

        // LIST PAYMENTS HISTORY (Receipt digital display) if installments paid > 0
        val historyPaid = student?.paymentInstallmentsPaid ?: 0
        if (historyPaid > 0) {
            item {
                Text("Official Campus Receipt Tokens", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }

            items(historyPaid) { idx ->
                val receiptId = "RECEIPT_VIC-2026-${(100 + idx) * 87}"
                val cleanFileName = "$receiptId.txt"
                val downloads by viewModel.activeDownloads.collectAsState()
                val progress = downloads[cleanFileName]

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, ColorOnlineStatus),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("RECEIPT #VIC-2026-${(100+idx)*87}", fontWeight = FontWeight.Bold, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            Box(modifier = Modifier.background(ColorOnlineStatus.copy(alpha = 0.15f)).padding(horizontal = 6.dp, vertical = 2.dp)) {
                                Text("CLEARED", fontSize = 8.sp, color = ColorOnlineStatus, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Term Installment Cleared Token: ${idx + 1}", fontSize = 12.sp)
                        
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Amount Cleared: LKR 120,000", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = VelmoraPrimary)
                            
                            if (progress == null) {
                                TextButton(
                                    onClick = {
                                        viewModel.triggerReceiptDownload(receiptId, "120,000", idx + 1)
                                        Toast.makeText(context, "Initiating secure file receipt download...", Toast.LENGTH_SHORT).show()
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Icon(Icons.Default.DownloadForOffline, contentDescription = "Download Receipt", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Download (.txt)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            } else if (progress < 100) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        progress = progress / 100f,
                                        modifier = Modifier.size(14.dp),
                                        color = VelmoraSecondary,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Saving $progress%", fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = Color.Gray)
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Check, contentDescription = "Saved", tint = ColorOnlineStatus, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Saved to Downloads!", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ColorOnlineStatus)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// 9. ACADEMIC AI BOT (VELMA GEMINI INTERACTIVE WINDOW)
// ==========================================

@Composable
fun VelmaChatbotScreen(viewModel: LmsViewModel) {
    val messages by viewModel.chatbotMessages.collectAsState()
    val isSearchingAI by viewModel.isChatbotLoading.collectAsState()

    var inputPrompt by remember { mutableStateOf("") }

    val scrollState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Scroll to latest message
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            scrollState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Chatbot Header Advice banner
        Card(
            colors = CardDefaults.cardColors(containerColor = VelmoraPrimary),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.SupportAgent, contentDescription = null, tint = VelmoraTertiary, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text("Velma: Scholar Support Companion", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 14.sp)
                    Text("Powered securely by Google Gemini API integrations", color = Color.White.copy(alpha = 0.8f), fontSize = 10.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Chats lists
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages) { (text, isUserPost) ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = if (isUserPost) Alignment.CenterEnd else Alignment.CenterStart
                ) {
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = if (isUserPost) VelmoraSecondary else MaterialTheme.colorScheme.surfaceVariant
                        ),
                        shape = RoundedCornerShape(
                            topStart = 12.dp,
                            topEnd = 12.dp,
                            bottomEnd = if (isUserPost) 0.dp else 12.dp,
                            bottomStart = if (isUserPost) 12.dp else 0.dp
                        ),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = text,
                                fontSize = 13.sp,
                                color = if (isUserPost) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (isSearchingAI) {
                item {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(8.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), color = VelmoraTertiary)
                        Text("Velma is formulating answer...", fontSize = 11.sp, fontStyle = FontStyle.Italic)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Text input field
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = inputPrompt,
                onValueChange = { inputPrompt = it },
                placeholder = { Text("Ask about courses, codes, UML strategy...") },
                modifier = Modifier
                    .weight(1f)
                    .testTag("chatbot_input_box"),
                singleLine = true
            )

            Spacer(modifier = Modifier.width(6.dp))

            IconButton(
                onClick = {
                    if (inputPrompt.isNotBlank()) {
                        viewModel.sendChatbotPrompt(inputPrompt)
                        inputPrompt = ""
                    }
                },
                modifier = Modifier
                    .background(VelmoraPrimary, CircleShape)
                    .testTag("chatbot_send_button")
            ) {
                Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.White)
            }
        }
    }
}

// ==========================================
// 10. NOTIFICATIONS SCREEN
// ==========================================

@Composable
fun NotificationsScreen(viewModel: LmsViewModel) {
    val alertsList by viewModel.notifications.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Alert Notification Inbox", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                TextButton(onClick = { viewModel.markAllNotificationsAsRead() }) {
                    Text("Clear All")
                }
            }
        }

        if (alertsList.isEmpty()) {
            item {
                Text("Inbox empty! Awesome, you are all up to date.", fontStyle = FontStyle.Italic)
            }
        }

        items(alertsList) { not ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(not.title, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(not.body, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(not.time, fontSize = 9.sp, color = Color.Gray, modifier = Modifier.align(Alignment.End))
                }
            }
        }
    }
}

// ==========================================
// 11. RATINGS & LOCALIZATION SETTINGS
// ==========================================

@Composable
fun SettingsScreen(viewModel: LmsViewModel) {
    val language by viewModel.uiLanguage.collectAsState()
    val isDark by viewModel.isDarkMode.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()

    val context = LocalContext.current

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(viewModel.t("profile_card"), fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))
                    
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.AccountBox, contentDescription = null, tint = VelmoraPrimary, modifier = Modifier.size(46.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(currentUser?.name ?: "Guest Academic", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("Assigned Role: ${currentUser?.role}", fontSize = 12.sp, color = Color.Gray)
                        }
                    }

                    // Certificate of academic status if student completion rating is high
                    if (currentUser?.role == "STUDENT") {
                        val scoreRating = viewModel.getCourseCompletionRating(currentUser?.userId ?: "")
                        if (scoreRating >= 80) {
                            Spacer(modifier = Modifier.height(16.dp))
                            Divider(color = VelmoraTertiary)
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(viewModel.t("certificate"), fontWeight = FontWeight.Bold, fontSize = 11.sp, color = VelmoraTertiary)
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Column(modifier = Modifier.padding(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(Icons.Default.WorkspacePremium, contentDescription = null, tint = VelmoraTertiary, modifier = Modifier.size(32.dp))
                                    Text("VELMORA ACADEMIC HONOUR BOARD", fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center)
                                    Spacer(modifier = Modifier.height(10.dp))
                                    
                                    val certFileName = "Velmora_Certificate_${currentUser?.userId ?: "Student"}.txt"
                                    val downloads by viewModel.activeDownloads.collectAsState()
                                    val certProgress = downloads[certFileName]

                                    if (certProgress == null) {
                                         Button(
                                             onClick = {
                                                 viewModel.triggerCertificateDownload(scoreRating)
                                                 Toast.makeText(context, "Assembling secure digital credential token...", Toast.LENGTH_SHORT).show()
                                             },
                                             colors = ButtonDefaults.buttonColors(containerColor = VelmoraTertiary),
                                             contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                                             shape = RoundedCornerShape(12.dp)
                                         ) {
                                             Icon(Icons.Default.CloudDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                                             Spacer(modifier = Modifier.width(6.dp))
                                             Text("Download Certified Certificate", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                         }
                                    } else if (certProgress < 100) {
                                         Row(verticalAlignment = Alignment.CenterVertically) {
                                             CircularProgressIndicator(
                                                 progress = certProgress / 100f,
                                                 color = VelmoraTertiary,
                                                 modifier = Modifier.size(16.dp),
                                                 strokeWidth = 2.1.dp
                                             )
                                             Spacer(modifier = Modifier.width(6.dp))
                                             Text("Signing Certificate ($certProgress%)", fontSize = 11.sp, color = VelmoraTertiary, fontWeight = FontWeight.Bold)
                                         }
                                    } else {
                                         Row(verticalAlignment = Alignment.CenterVertically) {
                                             Icon(Icons.Default.Verified, contentDescription = null, tint = Color.Green, modifier = Modifier.size(16.dp))
                                             Spacer(modifier = Modifier.width(6.dp))
                                             Text("Saved to Downloads!", fontSize = 11.sp, color = VelmoraPrimary, fontWeight = FontWeight.Bold)
                                         }
                                    }
                                    Text("Certified completion representing 1st Class with standard: $scoreRating%", fontSize = 10.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Language Switcher Options
        item {
            Text("Select System Language / භාෂාව තෝරන්න", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("English", "Sinhala", "Tamil").forEach { lang ->
                    Button(
                        onClick = { viewModel.uiLanguage.value = lang },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (language == lang) VelmoraPrimary else Color.White,
                            contentColor = if (language == lang) Color.White else VelmoraPrimary
                        ),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.weight(1f),
                        border = BorderStroke(1.dp, VelmoraPrimary)
                    ) {
                        Text(lang, fontSize = 11.sp)
                    }
                }
            }
        }

        // Night Theme Trigger Toggle
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.DarkMode, contentDescription = null)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(viewModel.t("dark_mode"), fontSize = 13.sp)
                    }
                    Switch(
                        checked = isDark,
                        onCheckedChange = { viewModel.isDarkMode.value = it }
                    )
                }
            }
        }
    }
}

// ==========================================
// 12. QR CODE ATTENDANCE MARKER SYSTEM
// ==========================================

@Composable
fun AttendanceQrScannerScreen(viewModel: LmsViewModel) {
    val currentUser by viewModel.currentUser.collectAsState()
    val scope = rememberCoroutineScope()
    var isScannedSuccessfully by remember { mutableStateOf(false) }

    val studentId = currentUser?.userId ?: "VIC-2026-0001"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.width(320.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Attendance Match Token",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = VelmoraPrimary
                )
                Text(
                    "Hold this QR terminal to the classroom scanner to register attendance.",
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                    color = Color.Gray,
                    modifier = Modifier.padding(vertical = 8.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                // DRAW BEAUTIFUL RECURSIVE QR CODE BLOCK
                Box(
                    modifier = Modifier
                        .size(170.dp)
                        .background(Color.White)
                        .border(4.dp, VelmoraPrimary)
                        .padding(12.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color.Black, size = Size(35f, 35f))
                        drawRect(color = Color.Black, size = Size(35f, 35f), topLeft = Offset(size.width - 35f, 0f))
                        drawRect(color = Color.Black, size = Size(35f, 35f), topLeft = Offset(0f, size.height - 35f))

                        // Seed lines inside to simulate QR code grids
                        val codeVal = studentId.hashCode()
                        val rows = 8
                        val cols = 8
                        val unitWidth = size.width / cols
                        val unitHeight = size.height / rows
                        val rand = Random(codeVal.toLong())

                        for (r in 1 until rows - 1) {
                            for (c in 1 until cols - 1) {
                                if (rand.nextBoolean()) {
                                    drawRect(
                                        color = Color.Black,
                                        topLeft = Offset(c * unitWidth, r * unitHeight),
                                        size = Size(unitWidth, unitHeight)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    "Student ID Reference: $studentId",
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (isScannedSuccessfully) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = ColorOnlineStatus.copy(alpha = 0.15f))
                    ) {
                        Text(
                            "SCANNED & PRESENT LOGGED ✅",
                            fontWeight = FontWeight.Bold,
                            color = ColorOnlineStatus,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            viewModel.logScannedAttendance(studentId, "SEC-301")
                            isScannedSuccessfully = true
                            scope.launch {
                                delay(300)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = VelmoraPrimary)
                    ) {
                        Text("SIMULATE LECTURE SCAN MATCH")
                    }
                }
            }
        }
    }
}
