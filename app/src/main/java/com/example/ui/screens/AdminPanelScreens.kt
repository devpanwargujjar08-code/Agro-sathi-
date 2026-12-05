package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CurrencyRupee
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.TimerOff
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.data.local.AgroStaticData
import com.example.data.local.BoardPaperEntity
import com.example.data.local.PaymentRequestEntity
import com.example.data.local.StudentEntity
import com.example.data.model.AgroConstants
import com.example.data.model.DailyTrafficPoint
import com.example.ui.components.AgroBadge
import com.example.ui.components.BoardPickerBottomSheet
import com.example.ui.theme.AgroAmberDark
import com.example.ui.theme.AgroAmberSoft
import com.example.ui.theme.AgroForestGreen
import com.example.ui.theme.AgroLeafGreen
import com.example.ui.viewmodel.PlanStatusState
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminLoginScreen(
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (String, String) -> Unit,
    onBack: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Agro Sathi Admin Login") },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("admin_login_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(20.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(22.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.size(52.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Only Admin Login",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sirf authorized Admin (admin@agrostudent.com) hi login kar sakte hain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            onClearError()
                        },
                        label = { Text("Admin Email") },
                        placeholder = { Text("admin@agrostudent.com") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_email_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            onClearError()
                        },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_password_input")
                    )

                    if (!errorMessage.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = errorMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = { onLogin(email, password) },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_login_submit_button")
                    ) {
                        Text("Admin Panel Kholein")
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    TextButton(
                        onClick = {
                            email = "admin@agrostudent.com"
                            password = "agroadmin123"
                            onClearError()
                        },
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("admin_demo_autofill_button")
                    ) {
                        Text("Demo Admin Fill: admin@agrostudent.com / agroadmin123")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    papers: List<BoardPaperEntity>,
    students: List<StudentEntity>,
    paymentRequests: List<PaymentRequestEntity>,
    planStatus: PlanStatusState,
    todayEarningRupees: Int,
    onPublishPaper: (String, String, String, Int, String, String, Uri?, String?) -> Unit,
    onUpdatePaper: (BoardPaperEntity) -> Unit,
    onDeletePaper: (Long) -> Unit,
    onToggleVisibility: (Long, Boolean) -> Unit,
    onToggleStudentBlock: (StudentEntity) -> Unit,
    onSendNotification: (String, String, String) -> Unit,
    onApprovePayment: (PaymentRequestEntity) -> Unit,
    onRejectPayment: (PaymentRequestEntity) -> Unit,
    onForceExpirePlan: () -> Unit,
    onLogout: () -> Unit,
    onBackToStudentApp: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val pendingCount = paymentRequests.count { it.status == "PENDING" }
    val tabs = listOf(
        "Dashboard",
        if (pendingCount > 0) "Payments ($pendingCount)" else "Payments",
        "+ Upload",
        "Papers",
        "Students"
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Agro Admin Panel", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "admin@agrostudent.com",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBackToStudentApp) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to Student App")
                    }
                },
                actions = {
                    IconButton(onClick = onLogout, modifier = Modifier.testTag("admin_logout_button")) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout Admin")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = { Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                        modifier = Modifier.testTag("admin_tab_$index")
                    )
                }
            }

            when (selectedTab) {
                0 -> AdminOverviewTab(
                    papers = papers,
                    students = students,
                    pendingPaymentsCount = pendingCount,
                    todayEarningRupees = todayEarningRupees,
                    onGoToPayments = { selectedTab = 1 },
                    onGoToUpload = { selectedTab = 2 }
                )
                1 -> AdminPaymentsApprovalTab(
                    requests = paymentRequests,
                    planStatus = planStatus,
                    onApprove = onApprovePayment,
                    onReject = onRejectPayment,
                    onForceExpirePlan = onForceExpirePlan
                )
                2 -> AdminUploadPaperTab(
                    onPublish = { b, c, s, y, t, m, uri, name ->
                        onPublishPaper(b, c, s, y, t, m, uri, name)
                        selectedTab = 3
                    }
                )
                3 -> AdminManagePapersTab(
                    papers = papers,
                    onUpdatePaper = onUpdatePaper,
                    onDeletePaper = onDeletePaper,
                    onToggleVisibility = onToggleVisibility
                )
                4 -> AdminStudentsAndNotifyTab(
                    students = students,
                    onToggleBlock = onToggleStudentBlock,
                    onSendNotification = onSendNotification
                )
            }
        }
    }
}

@Composable
private fun AdminOverviewTab(
    papers: List<BoardPaperEntity>,
    students: List<StudentEntity>,
    pendingPaymentsCount: Int,
    todayEarningRupees: Int,
    onGoToPayments: () -> Unit,
    onGoToUpload: () -> Unit
) {
    val totalViews = remember(papers) { papers.sumOf { it.viewCount } }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminKpiCard(
                        title = "Total Students",
                        value = "${1240 + students.size}",
                        icon = Icons.Filled.Group,
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Total Papers",
                        value = "${papers.size}",
                        icon = Icons.Filled.Description,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    AdminKpiCard(
                        title = "Total Reads",
                        value = "$totalViews",
                        icon = Icons.Filled.Visibility,
                        modifier = Modifier.weight(1f)
                    )
                    AdminKpiCard(
                        title = "Today Earning",
                        value = "₹$todayEarningRupees",
                        icon = Icons.Filled.CurrencyRupee,
                        highlight = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        if (pendingPaymentsCount > 0) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AgroAmberSoft),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$pendingPaymentsCount Payment Approval Pending",
                                style = MaterialTheme.typography.titleSmall,
                                color = AgroAmberDark
                            )
                            Text(
                                text = "FamPay UTR verify karke plan unlock karein",
                                style = MaterialTheme.typography.bodySmall,
                                color = AgroAmberDark
                            )
                        }
                        Button(onClick = onGoToPayments) {
                            Text("Verify")
                        }
                    }
                }
            }
        }

        item {
            Button(
                onClick = onGoToUpload,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("admin_cta_upload_paper")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("+ Naya Paper Upload Karo", style = MaterialTheme.typography.titleMedium)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column {
                            Text(
                                text = "Kis Din Kitne Bacche Aaye",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Last 7 Days Active Agriculture Students",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        AgroBadge(text = "Peak: 1040")
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    StudentTrafficBarChart(points = AgroStaticData.weeklyTraffic)
                }
            }
        }
    }
}

@Composable
private fun AdminPaymentsApprovalTab(
    requests: List<PaymentRequestEntity>,
    planStatus: PlanStatusState,
    onApprove: (PaymentRequestEntity) -> Unit,
    onReject: (PaymentRequestEntity) -> Unit,
    onForceExpirePlan: () -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Current Device Plan Status: ${planStatus.activePlan.title}",
                        style = MaterialTheme.typography.titleSmall
                    )
                    Text(
                        text = planStatus.remainingTimerText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    if (planStatus.isUnlocked) {
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedButton(
                            onClick = onForceExpirePlan,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.testTag("admin_expire_plan_test_button")
                        ) {
                            Icon(Icons.Filled.TimerOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Expire Plan (Test Auto-Lock)")
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "FamPay Payment Requests (${requests.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(requests, key = { it.id }) { req ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AgroBadge(text = "Rs. ${req.amountRupees} (${if (req.amountRupees == 19) "24 Hr" else "30 Days"})")
                        AgroBadge(
                            text = req.status,
                            containerColor = when (req.status) {
                                "APPROVED" -> MaterialTheme.colorScheme.primaryContainer
                                "REJECTED" -> MaterialTheme.colorScheme.errorContainer
                                else -> AgroAmberSoft
                            },
                            contentColor = when (req.status) {
                                "APPROVED" -> MaterialTheme.colorScheme.primary
                                "REJECTED" -> MaterialTheme.colorScheme.error
                                else -> AgroAmberDark
                            }
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(req.studentName, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = "UTR Number: ${req.utrNumber}",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    req.screenshotUri?.let { path ->
                        val file = File(path)
                        if (file.exists()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            AsyncImage(
                                model = file,
                                contentDescription = "Payment screenshot proof",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(10.dp))
                            )
                        }
                    }

                    if (req.status == "PENDING") {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onApprove(req) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_approve_payment_${req.id}")
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Approve & Unlock")
                            }
                            OutlinedButton(
                                onClick = { onReject(req) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_reject_payment_${req.id}")
                            ) {
                                Icon(Icons.Filled.Close, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reject")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    highlight: Boolean = false,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (highlight) AgroAmberSoft else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (highlight) AgroAmberDark else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                color = if (highlight) AgroAmberDark else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun StudentTrafficBarChart(points: List<DailyTrafficPoint>) {
    val maxVal = (points.maxOfOrNull { it.studentCount } ?: 1000).toFloat()
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp)
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.studentCount.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(145.dp)
        ) {
            val barSpacing = size.width / points.size
            val barWidth = barSpacing * 0.52f
            points.forEachIndexed { idx, point ->
                val ratio = (point.studentCount / maxVal).coerceIn(0.1f, 1f)
                val barHeight = size.height * ratio
                val left = idx * barSpacing + (barSpacing - barWidth) / 2f
                val top = size.height - barHeight
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(AgroLeafGreen, AgroForestGreen)
                    ),
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(14f, 14f)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp)
        ) {
            points.forEach { pt ->
                Text(
                    text = pt.dayLabel,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AdminUploadPaperTab(
    onPublish: (String, String, String, Int, String, String, Uri?, String?) -> Unit
) {
    val context = LocalContext.current
    var board by remember { mutableStateOf(AgroConstants.ALL_BOARDS.first()) }
    var classLevel by remember { mutableStateOf("12th") }
    var subject by remember { mutableStateOf("Agriculture / Krishi Vigyan") }
    var year by remember { mutableIntStateOf(2025) }
    var paperType by remember { mutableStateOf("Original Paper") }
    var medium by remember { mutableStateOf("Hindi") }
    var selectedPdfUri by remember { mutableStateOf<Uri?>(null) }
    var selectedPdfName by remember { mutableStateOf<String?>(null) }
    var showBoardPicker by remember { mutableStateOf(false) }

    val pdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedPdfUri = uri
            var displayName = "selected_paper.pdf"
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (idx >= 0 && cursor.moveToFirst()) {
                    displayName = cursor.getString(idx)
                }
            }
            selectedPdfName = displayName
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "+ Naya Paper Upload Karo",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Sabhi papers Plan-based hain (Rs. 19 Daily / Rs. 49 Monthly)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Text("1. Board Select Karo", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { showBoardPicker = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_upload_board_button")
                    ) {
                        Text(board)
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("2. Class Select Karo", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroConstants.CLASS_LEVELS.forEach { cls ->
                            FilterChip(
                                selected = classLevel == cls,
                                onClick = { classLevel = cls },
                                label = { Text(cls) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("3. Subject", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = subject,
                        onValueChange = { subject = it },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("4. Year Select Karo", style = MaterialTheme.typography.labelLarge)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        AgroConstants.YEARS.forEach { yr ->
                            FilterChip(
                                selected = year == yr,
                                onClick = { year = yr },
                                label = { Text(yr.toString()) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("5. Paper Type", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        AgroConstants.PAPER_TYPES.forEach { pt ->
                            FilterChip(
                                selected = paperType == pt,
                                onClick = { paperType = pt },
                                label = { Text(pt) }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("6. Medium", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AgroConstants.MEDIUMS.forEach { m ->
                            FilterChip(
                                selected = medium == m,
                                onClick = { medium = m },
                                label = { Text("$m Medium") }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Text("7. PDF Upload Button (Phone se PDF select karo)", style = MaterialTheme.typography.labelLarge)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedButton(
                        onClick = { pdfLauncher.launch(arrayOf("application/pdf")) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_pick_pdf_button")
                    ) {
                        Icon(Icons.Filled.UploadFile, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(selectedPdfName ?: "Phone Se PDF Select Karein (Optional)")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            onPublish(
                                board,
                                classLevel,
                                subject.ifBlank { "Agriculture / Krishi Vigyan" },
                                year,
                                paperType,
                                medium,
                                selectedPdfUri,
                                selectedPdfName
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("admin_publish_paper_button")
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Publish Paper")
                    }
                }
            }
        }
    }

    if (showBoardPicker) {
        BoardPickerBottomSheet(
            selectedBoard = board,
            onSelectBoard = { board = it },
            onDismiss = { showBoardPicker = false }
        )
    }
}

@Composable
private fun AdminManagePapersTab(
    papers: List<BoardPaperEntity>,
    onUpdatePaper: (BoardPaperEntity) -> Unit,
    onDeletePaper: (Long) -> Unit,
    onToggleVisibility: (Long, Boolean) -> Unit
) {
    var editingPaper by remember { mutableStateOf<BoardPaperEntity?>(null) }
    var deletingPaper by remember { mutableStateOf<BoardPaperEntity?>(null) }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Text(
                text = "Paper Manage Karo (${papers.size} Total)",
                style = MaterialTheme.typography.titleMedium
            )
        }
        items(papers, key = { it.id }) { paper ->
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (paper.isVisible) MaterialTheme.colorScheme.surface
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        AgroBadge(text = paper.year.toString())
                        AgroBadge(text = paper.classLevel)
                        AgroBadge(text = paper.paperType)
                        Spacer(modifier = Modifier.weight(1f))
                        AgroBadge(
                            text = if (paper.isVisible) "Shown" else "Hidden",
                            containerColor = if (paper.isVisible) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.errorContainer,
                            contentColor = if (paper.isVisible) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.error
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(paper.title, style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${paper.board} • ${paper.medium} Medium",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedButton(
                            onClick = { editingPaper = paper },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit")
                        }
                        OutlinedButton(
                            onClick = { onToggleVisibility(paper.id, !paper.isVisible) },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                if (paper.isVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (paper.isVisible) "Hide" else "Show")
                        }
                        IconButton(
                            onClick = { deletingPaper = paper },
                            modifier = Modifier.testTag("admin_delete_paper_${paper.id}")
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = "Delete Paper",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }

    editingPaper?.let { paper ->
        var title by remember { mutableStateOf(paper.title) }
        var yearText by remember { mutableStateOf(paper.year.toString()) }

        AlertDialog(
            onDismissRequest = { editingPaper = null },
            title = { Text("Paper Edit Karein") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Paper Title") }
                    )
                    OutlinedTextField(
                        value = yearText,
                        onValueChange = { yearText = it.filter { ch -> ch.isDigit() } },
                        label = { Text("Year") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    val parsedYear = yearText.toIntOrNull() ?: paper.year
                    onUpdatePaper(paper.copy(title = title.ifBlank { paper.title }, year = parsedYear))
                    editingPaper = null
                }) { Text("Update") }
            },
            dismissButton = {
                TextButton(onClick = { editingPaper = null }) { Text("Cancel") }
            }
        )
    }

    deletingPaper?.let { paper ->
        AlertDialog(
            onDismissRequest = { deletingPaper = null },
            title = { Text("Paper Delete Karein?") },
            text = { Text("\"${paper.title}\" ko permanently delete karna chahte hain?") },
            confirmButton = {
                Button(
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    onClick = {
                        onDeletePaper(paper.id)
                        deletingPaper = null
                    }
                ) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { deletingPaper = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun AdminStudentsAndNotifyTab(
    students: List<StudentEntity>,
    onToggleBlock: (StudentEntity) -> Unit,
    onSendNotification: (String, String, String) -> Unit
) {
    val context = LocalContext.current
    var notifTitle by remember { mutableStateOf("UP Board 12th ka 2024 ka Paper Aa Gaya!") }
    var notifMessage by remember { mutableStateOf("Abhi Board Papers tab kholein aur Agro Sathi Plan se padhein.") }
    var boardTag by remember { mutableStateOf("All Boards") }

    val notifPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        onSendNotification(notifTitle, notifMessage, boardTag)
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)),
                shape = RoundedCornerShape(18.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Notification Bhejo", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = notifTitle,
                        onValueChange = { notifTitle = it },
                        label = { Text("Notification Headline") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_title_input")
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = notifMessage,
                        onValueChange = { notifMessage = it },
                        label = { Text("Message Details") },
                        minLines = 2,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_notif_message_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                            ) {
                                notifPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                onSendNotification(notifTitle, notifMessage, boardTag)
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_send_notification_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sabko Notification Bhejo")
                    }
                }
            }
        }

        item {
            Text(
                text = "Student Manage Karo (${students.size})",
                style = MaterialTheme.typography.titleMedium
            )
        }

        items(students, key = { it.id }) { student ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(student.name, style = MaterialTheme.typography.titleSmall)
                            if (student.isBlocked) {
                                AgroBadge(
                                    text = "Blocked",
                                    containerColor = MaterialTheme.colorScheme.errorContainer,
                                    contentColor = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Text(student.phone, style = MaterialTheme.typography.bodySmall)
                        Text(
                            "${student.board.substringBefore(" (")} • Class ${student.classLevel} • ${student.readsCount} reads",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    OutlinedButton(
                        onClick = { onToggleBlock(student) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("admin_block_student_${student.id}")
                    ) {
                        Icon(
                            imageVector = if (student.isBlocked) Icons.Filled.CheckCircle else Icons.Filled.Block,
                            contentDescription = null,
                            tint = if (student.isBlocked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (student.isBlocked) "Unblock" else "Block")
                    }
                }
            }
        }
    }
}
