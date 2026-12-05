package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BoardPaperEntity
import com.example.data.model.AgroConstants
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.AgroBadge
import com.example.ui.components.BoardPickerBottomSheet
import com.example.ui.theme.AgroAmberDark
import com.example.ui.theme.AgroAmberSoft
import com.example.ui.theme.AgroForestGreen
import com.example.ui.theme.AgroLeafGreen
import com.example.ui.viewmodel.PlanStatusState

@Composable
fun BoardPapersScreen(
    papers: List<BoardPaperEntity>,
    selectedBoard: String,
    selectedClass: String,
    planStatus: PlanStatusState,
    onBoardClassChange: (String, String) -> Unit,
    onOpenPdf: (Long) -> Unit,
    onOpenPlans: (SubscriptionPlan?) -> Unit,
    onOpenVviSheet: () -> Unit,
    onOpenGuessPaperSheet: () -> Unit,
    onOpenModelExam: () -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf<Int?>(null) }
    var selectedMedium by remember { mutableStateOf("All") }
    var selectedType by remember { mutableStateOf("All") }
    var showBoardSheet by remember { mutableStateOf(false) }
    var lockPromptMessage by remember { mutableStateOf<String?>(null) }

    val filteredPapers = remember(
        papers, selectedBoard, selectedClass, searchQuery, selectedYear, selectedMedium, selectedType
    ) {
        val query = searchQuery.trim().lowercase()
        papers.filter { paper ->
            val matchesQuery = if (query.isNotEmpty()) {
                val haystack = "${paper.board} ${paper.classLevel} ${paper.subject} ${paper.year} ${paper.paperType} ${paper.medium} ${paper.title}".lowercase()
                query.split(" ").filter { it.isNotBlank() }.all { token -> haystack.contains(token) }
            } else {
                paper.board == selectedBoard && paper.classLevel == selectedClass
            }
            val matchesYear = selectedYear == null || paper.year == selectedYear
            val matchesMedium = selectedMedium == "All" || paper.medium.equals(selectedMedium, ignoreCase = true)
            val matchesType = selectedType == "All" || paper.paperType.equals(selectedType, ignoreCase = true)
            matchesQuery && matchesYear && matchesMedium && matchesType
        }
    }

    fun tryAccessPaper(paper: BoardPaperEntity) {
        if (!planStatus.isUnlocked) {
            lockPromptMessage = "Pehle Plan Lo! Saare Board Papers lock hain. Rs. 19 (1 Din) ya Rs. 49 (1 Mahina) ka plan lein."
            return
        }
        if (!planStatus.activePlan.canAccessPaperType(paper.paperType)) {
            lockPromptMessage = "${paper.paperType} sirf Monthly Plan (Rs. 49) me unlock hota hai!"
            return
        }
        onOpenPdf(paper.id)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Header Banner with Active Plan Timer / Lock State
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(AgroForestGreen, AgroLeafGreen)
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Board Papers Hub",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Class 10, 11, 12 • View Inside App Only",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                        Surface(
                            color = if (planStatus.isUnlocked) Color.White.copy(alpha = 0.22f) else AgroAmberSoft,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onOpenPlans(null) }
                                .testTag("papers_plan_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = if (planStatus.isUnlocked) Icons.Filled.Schedule else Icons.Filled.Lock,
                                    contentDescription = "Plan status",
                                    tint = if (planStatus.isUnlocked) Color.White else AgroAmberDark,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (planStatus.isUnlocked) planStatus.remainingTimerText else "Pehle Plan Lo",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (planStatus.isUnlocked) Color.White else AgroAmberDark
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                "Search: \"UP Board 12th Agriculture 2023 Paper\"",
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "Search papers",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("board_papers_search_input")
                    )
                }
            }
        }

        // Plan Lock / Countdown CTA Card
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
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (planStatus.isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (planStatus.isUnlocked) "${planStatus.activePlan.title} Active"
                                else "Saare Board Papers Locked Hain",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                            )
                            Text(
                                text = planStatus.remainingTimerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (planStatus.isUnlocked) MaterialTheme.colorScheme.onPrimaryContainer else AgroAmberDark
                            )
                        }
                    }
                    if (!planStatus.isUnlocked) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Button(
                                onClick = { onOpenPlans(SubscriptionPlan.DAILY_19) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("papers_cta_19")
                            ) {
                                Text("1 Din - Rs. 19", maxLines = 1)
                            }
                            Button(
                                onClick = { onOpenPlans(SubscriptionPlan.MONTHLY_49) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("papers_cta_49")
                            ) {
                                Text("1 Mahina - Rs. 49", maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // Board & Class Selector Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(18.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "1. Apna Board Chunein",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { showBoardSheet = true }
                            .testTag("select_board_button")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = selectedBoard,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Filled.ArrowDropDown,
                                contentDescription = "Change board",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "2. Class Select Karein",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        AgroConstants.CLASS_LEVELS.forEach { cls ->
                            val isSelected = cls == selectedClass
                            FilterChip(
                                selected = isSelected,
                                onClick = { onBoardClassChange(selectedBoard, cls) },
                                label = {
                                    Text(
                                        text = if (cls == "10th") "10th Krishi" else "$cls Agri",
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                                    selectedLabelColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("class_chip_$cls")
                            )
                        }
                    }
                }
            }
        }

        // Extra Study Tools for Board (Gated by Plan)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Board Exam Special Tools",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StudyToolTile(
                        title = "VVI Questions",
                        subtitle = if (planStatus.isUnlocked) "Unlocked" else "Plan Required",
                        icon = Icons.Filled.AutoAwesome,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        onClick = {
                            if (planStatus.isUnlocked) onOpenVviSheet()
                            else lockPromptMessage = "Pehle Plan Lo! VVI Questions ke liye Rs. 19 ya Rs. 49 plan activate karein."
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_vvi_button")
                    )
                    StudyToolTile(
                        title = "90% Guess Paper",
                        subtitle = if (planStatus.activePlan == SubscriptionPlan.MONTHLY_49) "Unlocked" else "Rs. 49 Plan",
                        icon = Icons.Filled.MenuBook,
                        containerColor = AgroAmberSoft,
                        onClick = {
                            if (planStatus.isUnlocked && planStatus.activePlan == SubscriptionPlan.MONTHLY_49) {
                                onOpenGuessPaperSheet()
                            } else {
                                lockPromptMessage = "Guess Paper sirf Monthly Plan (Rs. 49) me unlock hota hai!"
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tool_guess_button")
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                StudyToolTile(
                    title = "3-Hr Model Paper Exam Timer",
                    subtitle = if (planStatus.activePlan == SubscriptionPlan.MONTHLY_49) "Live 3-Hour Mock Test Unlocked" else "Monthly Plan (Rs. 49) Required",
                    icon = Icons.Filled.Timer,
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    onClick = {
                        if (planStatus.isUnlocked && planStatus.activePlan == SubscriptionPlan.MONTHLY_49) {
                            onOpenModelExam()
                        } else {
                            lockPromptMessage = "Model Paper Exam sirf Monthly Plan (Rs. 49) me unlock hota hai!"
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tool_timer_button")
                )
            }
        }

        // Medium & Year Filters
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("All", "Hindi", "English").forEach { medium ->
                        FilterChip(
                            selected = selectedMedium == medium,
                            onClick = { selectedMedium = medium },
                            label = { Text(medium) },
                            modifier = Modifier.testTag("medium_chip_$medium")
                        )
                    }
                }

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        FilterChip(
                            selected = selectedYear == null,
                            onClick = { selectedYear = null },
                            label = { Text("All Years") }
                        )
                    }
                    items(AgroConstants.YEARS) { yr ->
                        FilterChip(
                            selected = selectedYear == yr,
                            onClick = { selectedYear = if (selectedYear == yr) null else yr },
                            label = { Text(yr.toString()) },
                            modifier = Modifier.testTag("year_chip_$yr")
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                ) {
                    (listOf("All") + AgroConstants.PAPER_TYPES).forEach { pType ->
                        FilterChip(
                            selected = selectedType == pType,
                            onClick = { selectedType = pType },
                            label = { Text(pType) }
                        )
                    }
                }
            }
        }

        // Papers Count Banner
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "${filteredPapers.size} Papers Available",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                AgroBadge(text = "In-App Read Only")
            }
        }

        items(filteredPapers, key = { it.id }) { paper ->
            val paperUnlocked = planStatus.isUnlocked && planStatus.activePlan.canAccessPaperType(paper.paperType)
            BoardPaperCard(
                paper = paper,
                isUnlocked = paperUnlocked,
                onClick = { tryAccessPaper(paper) },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }

    if (showBoardSheet) {
        BoardPickerBottomSheet(
            selectedBoard = selectedBoard,
            onSelectBoard = { newBoard -> onBoardClassChange(newBoard, selectedClass) },
            onDismiss = { showBoardSheet = false }
        )
    }

    lockPromptMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { lockPromptMessage = null },
            icon = { Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            title = { Text("Pehle Plan Lo") },
            text = { Text(msg) },
            confirmButton = {
                Button(onClick = {
                    lockPromptMessage = null
                    onOpenPlans(null)
                }) {
                    Text("Plans Dekhein")
                }
            },
            dismissButton = {
                TextButton(onClick = { lockPromptMessage = null }) {
                    Text("Band Karein")
                }
            }
        )
    }
}

@Composable
private fun StudyToolTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    containerColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(16.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(12.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.8f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
private fun BoardPaperCard(
    paper: BoardPaperEntity,
    isUnlocked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(18.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                AgroBadge(text = paper.year.toString())
                AgroBadge(
                    text = paper.paperType,
                    containerColor = if (paper.paperType == "Topper Copy") AgroAmberSoft
                    else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (paper.paperType == "Topper Copy") AgroAmberDark
                    else MaterialTheme.colorScheme.onSecondaryContainer
                )
                AgroBadge(text = "${paper.medium} Medium")
                Spacer(modifier = Modifier.weight(1f))
                AgroBadge(
                    text = if (isUnlocked) "UNLOCKED" else "LOCKED",
                    containerColor = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer else AgroAmberSoft,
                    contentColor = if (isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.Top) {
                Surface(
                    color = if (isUnlocked) MaterialTheme.colorScheme.primaryContainer else AgroAmberSoft,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when {
                                !isUnlocked -> Icons.Filled.Lock
                                paper.paperType == "Topper Copy" -> Icons.Filled.EmojiEvents
                                else -> Icons.Filled.PictureAsPdf
                            },
                            contentDescription = null,
                            tint = if (isUnlocked) MaterialTheme.colorScheme.primary else AgroAmberDark,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = paper.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${paper.board} • Class ${paper.classLevel} • ${paper.viewCount} views",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isUnlocked) {
                    Button(
                        onClick = onClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("open_pdf_button_${paper.id}")
                    ) {
                        Icon(Icons.Filled.LockOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Padho (In-App)")
                    }
                } else {
                    OutlinedButton(
                        onClick = onClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.testTag("locked_paper_button_${paper.id}")
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            if (paper.paperType in listOf("Guess Paper", "Topper Copy", "Model Paper"))
                                "Rs. 49 Plan Se Kholein"
                            else "Pehle Plan Lo"
                        )
                    }
                }
            }
        }
    }
}
