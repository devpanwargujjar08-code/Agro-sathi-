package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.local.UserPreferences
import com.example.data.model.AgroConstants
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.AgroBadge
import com.example.ui.components.BoardPickerBottomSheet
import com.example.ui.theme.AgroAmberDark
import com.example.ui.theme.AgroAmberSoft
import com.example.ui.viewmodel.PlanStatusState

@Composable
fun ProfileAndMoreScreen(
    prefs: UserPreferences,
    planStatus: PlanStatusState,
    onUpdateProfile: (String, String, String, String, String) -> Unit,
    onToggleDarkMode: (Boolean) -> Unit,
    onOpenPlans: (SubscriptionPlan?) -> Unit,
    onOpenMandiBhav: () -> Unit,
    onOpenSarkariYojana: () -> Unit,
    onOpenAdminPanel: () -> Unit
) {
    var showEditDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Student Profile Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(22.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    Surface(
                        color = Color.White.copy(alpha = 0.22f),
                        shape = CircleShape,
                        modifier = Modifier.size(56.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.Person,
                                contentDescription = "Student avatar",
                                tint = Color.White,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = prefs.studentName,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "${prefs.selectedBoard.substringBefore(" (")} • Class ${prefs.selectedClass}",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        AgroBadge(
                            text = "${prefs.preferredMedium} Medium",
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        )
                    }
                    IconButton(
                        onClick = { showEditDialog = true },
                        modifier = Modifier.testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = "Edit Profile", tint = Color.White)
                    }
                }
            }
        }

        // Active Plan & Validity Countdown Card
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primaryContainer
                    else MaterialTheme.colorScheme.surface
                ),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (planStatus.isUnlocked) Icons.Filled.Schedule else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (planStatus.isUnlocked) "${planStatus.activePlan.title} Active"
                                else "Agro Sathi Plan (Locked)",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                text = planStatus.remainingTimerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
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

        // Security & Watermark Rule Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(14.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Security,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("In-App Secure Study Mode", style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Watermark: Sirf aapka naam (${prefs.studentName}) • No Phone Number • Screenshot, Recording, Download aur Share band hain.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Admin Panel Entry Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = AgroAmberSoft),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable(onClick = onOpenAdminPanel)
                    .testTag("profile_open_admin_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(16.dp)
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Admin Panel (Only Admin)",
                            style = MaterialTheme.typography.titleMedium,
                            color = AgroAmberDark
                        )
                        Text(
                            text = "Payments approve karein, Naye Board Papers upload, manage & notification bhejein",
                            style = MaterialTheme.typography.bodySmall,
                            color = AgroAmberDark.copy(alpha = 0.85f)
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = AgroAmberDark
                    )
                }
            }
        }

        // Mandi Bhav & Sarkari Yojana & Dark Mode
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MoreMenuItem(
                    title = "Mandi Bhav (Live Rates)",
                    subtitle = "Gehun, Sarson, Dhan, Soyabean ke aaj ke rate",
                    icon = Icons.Filled.Storefront,
                    onClick = onOpenMandiBhav,
                    tag = "more_mandi_button"
                )
                MoreMenuItem(
                    title = "Sarkari Krishi Yojana",
                    subtitle = "PM-KISAN, Fasal Bima, KCC, Soil Health Card",
                    icon = Icons.Filled.AccountBalance,
                    onClick = onOpenSarkariYojana,
                    tag = "more_yojana_button"
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DarkMode,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Dark Theme", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Raat me padhai ke liye aankhon ko aaram",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = prefs.darkMode,
                            onCheckedChange = onToggleDarkMode,
                            modifier = Modifier.testTag("profile_dark_mode_switch")
                        )
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        EditProfileDialog(
            prefs = prefs,
            onDismiss = { showEditDialog = false },
            onSave = { name, phone, board, cls, medium ->
                onUpdateProfile(name, phone, board, cls, medium)
                showEditDialog = false
            }
        )
    }
}

@Composable
private fun MoreMenuItem(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(tag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp)
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                Text(
                    subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
private fun EditProfileDialog(
    prefs: UserPreferences,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(prefs.studentName) }
    var phone by remember { mutableStateOf(prefs.studentPhone) }
    var board by remember { mutableStateOf(prefs.selectedBoard) }
    var cls by remember { mutableStateOf(prefs.selectedClass) }
    var medium by remember { mutableStateOf(prefs.preferredMedium) }
    var showBoardPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Apna Profile Update Karein") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Student Name (Watermark ke liye)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { phone = it },
                    label = { Text("Phone Number") },
                    singleLine = true
                )
                OutlinedButton(
                    onClick = { showBoardPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(board)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AgroConstants.CLASS_LEVELS.forEach { level ->
                        FilterChip(
                            selected = cls == level,
                            onClick = { cls = level },
                            label = { Text(level) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AgroConstants.MEDIUMS.forEach { m ->
                        FilterChip(
                            selected = medium == m,
                            onClick = { medium = m },
                            label = { Text(m) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name.ifBlank { "Agro Student" }, phone, board, cls, medium) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )

    if (showBoardPicker) {
        BoardPickerBottomSheet(
            selectedBoard = board,
            onSelectBoard = { board = it },
            onDismiss = { showBoardPicker = false }
        )
    }
}
