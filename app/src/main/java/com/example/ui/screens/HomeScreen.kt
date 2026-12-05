package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.AgroStaticData
import com.example.data.local.BoardPaperEntity
import com.example.data.local.NotificationEntity
import com.example.data.local.UserPreferences
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.AgroBadge
import com.example.ui.theme.AgroAmberDark
import com.example.ui.theme.AgroAmberSoft
import com.example.ui.theme.AgroForestGreen
import com.example.ui.viewmodel.PlanStatusState

@Composable
fun HomeScreen(
    prefs: UserPreferences,
    planStatus: PlanStatusState,
    papers: List<BoardPaperEntity>,
    notifications: List<NotificationEntity>,
    unreadCount: Int,
    onOpenBoardPapers: () -> Unit,
    onOpenSeekho: () -> Unit,
    onOpenAiDoctor: () -> Unit,
    onOpenMandiBhav: () -> Unit,
    onOpenSarkariYojana: () -> Unit,
    onOpenModelExam: () -> Unit,
    onOpenNotifications: () -> Unit,
    onOpenAdminPanel: () -> Unit,
    onOpenPlans: (SubscriptionPlan?) -> Unit,
    onOpenPdf: (Long) -> Unit
) {
    val recommendedPapers = papers.filter {
        it.board == prefs.selectedBoard && it.classLevel == prefs.selectedClass
    }.take(5).ifEmpty { papers.take(5) }

    val latestNotification = notifications.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Top Brand Bar + Hero Banner
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Agro Sathi • Agro Student",
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "${prefs.selectedBoard.substringBefore(" (")} • Class ${prefs.selectedClass}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onOpenAdminPanel)
                                .testTag("home_admin_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AdminPanelSettings,
                                    contentDescription = "Admin Panel",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Admin",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        IconButton(
                            onClick = onOpenNotifications,
                            modifier = Modifier.testTag("home_notifications_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadCount > 0) {
                                        Badge { Text(unreadCount.toString()) }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = "Notifications",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                // Hero Card
                Card(
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(190.dp)
                        .clickable(onClick = onOpenBoardPapers)
                        .testTag("home_hero_card")
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_agro_hero),
                            contentDescription = "Agriculture fields hero banner",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(
                                            AgroForestGreen.copy(alpha = 0.92f),
                                            AgroForestGreen.copy(alpha = 0.65f),
                                            Color.Transparent
                                        )
                                    )
                                )
                        )
                        Column(
                            verticalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp)
                        ) {
                            AgroBadge(
                                text = "Class 10, 11, 12 • All State Boards",
                                containerColor = AgroAmberSoft,
                                contentColor = Color(0xFF78350F)
                            )
                            Column {
                                Text(
                                    text = "Board Papers & Topper Copies",
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = Color.White
                                )
                                Text(
                                    text = "Sirf Rs. 19 (1 Din) ya Rs. 49 (1 Mahina) me sabhi Papers unlock karein",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Button(
                                    onClick = onOpenBoardPapers,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Papers Dekho")
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Time-Based Plan Status Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primaryContainer
                    else AgroAmberSoft
                ),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { onOpenPlans(null) }
                    .testTag("home_plan_card")
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (planStatus.isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (planStatus.isUnlocked) "${planStatus.activePlan.title} Active"
                                else "Board Papers Locked • Pehle Plan Lo",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                            )
                            Text(
                                text = planStatus.remainingTimerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (planStatus.isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer else AgroAmberDark
                            )
                        }
                        if (planStatus.isUnlocked) {
                            AgroBadge(text = "Active")
                        }
                    }
                    if (!planStatus.isUnlocked) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpenPlans(SubscriptionPlan.DAILY_19) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("1 Din - Rs. 19", maxLines = 1)
                            }
                            Button(
                                onClick = { onOpenPlans(SubscriptionPlan.MONTHLY_49) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Text("1 Mahina - Rs. 49", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Latest Admin Notification Strip
        if (latestNotification != null) {
            item {
                Surface(
                    color = MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenNotifications)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primary,
                            shape = CircleShape,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Notifications,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = latestNotification.title,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = latestNotification.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // Quick Features Grid
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Sabhi Agro Features",
                    style = MaterialTheme.typography.titleLarge
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeFeatureTile(
                        title = "Board Papers",
                        subtitle = "10th-12th PDF",
                        icon = Icons.Filled.Description,
                        onClick = onOpenBoardPapers,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_papers")
                    )
                    HomeFeatureTile(
                        title = "Seekho Notes",
                        subtitle = "B.Sc Ag Sem 1-4",
                        icon = Icons.Filled.MenuBook,
                        onClick = onOpenSeekho,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_seekho")
                    )
                    HomeFeatureTile(
                        title = "AI Crop Doctor",
                        subtitle = "Photo se Ilaj",
                        icon = Icons.Filled.LocalHospital,
                        onClick = onOpenAiDoctor,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_doctor")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    HomeFeatureTile(
                        title = "Mandi Bhav",
                        subtitle = "Aaj ke Rate",
                        icon = Icons.Filled.Storefront,
                        onClick = onOpenMandiBhav,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_mandi")
                    )
                    HomeFeatureTile(
                        title = "Sarkari Yojana",
                        subtitle = "PM-KISAN & KCC",
                        icon = Icons.Filled.AccountBalance,
                        onClick = onOpenSarkariYojana,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_yojana")
                    )
                    HomeFeatureTile(
                        title = "3-Hr Exam",
                        subtitle = "Rs. 49 Plan",
                        icon = Icons.Filled.Timer,
                        onClick = {
                            if (planStatus.isUnlocked && planStatus.activePlan == SubscriptionPlan.MONTHLY_49) {
                                onOpenModelExam()
                            } else {
                                onOpenPlans(SubscriptionPlan.MONTHLY_49)
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_tile_exam")
                    )
                }
            }
        }

        // Recommended Board Papers Horizontal Strip
        item {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                ) {
                    Text(
                        text = "${prefs.selectedBoard.substringBefore(" (")} (${prefs.selectedClass})",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TextButton(onClick = onOpenBoardPapers) {
                        Text("Sabhi Dekho")
                    }
                }
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(recommendedPapers, key = { it.id }) { paper ->
                        val isUnlocked = planStatus.isUnlocked && planStatus.activePlan.canAccessPaperType(paper.paperType)
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .width(235.dp)
                                .clickable {
                                    if (isUnlocked) onOpenPdf(paper.id)
                                    else onOpenPlans(null)
                                }
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    AgroBadge(text = paper.year.toString())
                                    AgroBadge(text = paper.paperType)
                                    AgroBadge(
                                        text = if (isUnlocked) "Open" else "Locked",
                                        containerColor = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer else AgroAmberSoft,
                                        contentColor = if (isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = paper.title,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${paper.medium} Medium • In-App Only",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Today Mandi Bhav Highlight
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Aaj ke Mandi Bhav", style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onOpenMandiBhav) { Text("Full List") }
                }
                val topRates = AgroStaticData.mandiRates.take(3)
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        topRates.forEach { rate ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 6.dp)
                            ) {
                                Column {
                                    Text(rate.cropName, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${rate.mandiName}, ${rate.state}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        "₹${rate.modalPrice}/q",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val prefix = if (rate.changePercent >= 0) "+" else ""
                                    Text(
                                        "$prefix${rate.changePercent}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rate.changePercent >= 0) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeFeatureTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 14.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = CircleShape,
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
