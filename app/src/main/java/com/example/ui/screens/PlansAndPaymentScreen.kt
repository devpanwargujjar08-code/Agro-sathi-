package com.example.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.PaymentRequestEntity
import com.example.data.model.AgroConstants
import com.example.data.model.SubscriptionPlan
import com.example.ui.components.AgroBadge
import com.example.ui.theme.AgroAmberDark
import com.example.ui.theme.AgroAmberSoft
import com.example.ui.viewmodel.PlanStatusState
import com.example.util.QrCodeGenerator

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlansAndPaymentScreen(
    planStatus: PlanStatusState,
    latestRequest: PaymentRequestEntity?,
    initialPlan: SubscriptionPlan? = null,
    onSubmitPayment: (SubscriptionPlan, String, Uri?, () -> Unit) -> Unit,
    onShowMessage: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var selectedPlan by remember(initialPlan) { mutableStateOf(initialPlan) }
    var utrNumber by remember { mutableStateOf("") }
    var screenshotUri by remember { mutableStateOf<Uri?>(null) }

    val screenshotLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            screenshotUri = uri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            if (selectedPlan == null) "Agro Sathi Plans" else "Smart FamPay Payment",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            "Sirf 2 Time-Based Plans • No Free Papers",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = {
                            if (selectedPlan != null && initialPlan == null) {
                                selectedPlan = null
                            } else {
                                onBack()
                            }
                        },
                        modifier = Modifier.testTag("plans_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Current Plan Status Banner
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (planStatus.isUnlocked) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Icon(
                            imageVector = if (planStatus.isUnlocked) Icons.Filled.Schedule else Icons.Filled.Lock,
                            contentDescription = null,
                            tint = if (planStatus.isUnlocked) Color.White else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = if (planStatus.isUnlocked) "${planStatus.activePlan.title} Active"
                                else "Abhi Koi Plan Active Nahi Hai",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (planStatus.isUnlocked) Color.White else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = planStatus.remainingTimerText,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (planStatus.isUnlocked) Color.White.copy(alpha = 0.9f)
                                else MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }

            // Latest Payment Verification Status
            if (latestRequest != null) {
                item {
                    val statusColor = when (latestRequest.status) {
                        "APPROVED" -> MaterialTheme.colorScheme.primaryContainer
                        "REJECTED" -> MaterialTheme.colorScheme.errorContainer
                        else -> AgroAmberSoft
                    }
                    val statusTextColor = when (latestRequest.status) {
                        "APPROVED" -> MaterialTheme.colorScheme.primary
                        "REJECTED" -> MaterialTheme.colorScheme.error
                        else -> AgroAmberDark
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = statusColor),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Last Payment Status: ${latestRequest.status}",
                                style = MaterialTheme.typography.titleSmall,
                                color = statusTextColor
                            )
                            Text(
                                text = "Plan: Rs. ${latestRequest.amountRupees} • UTR: ${latestRequest.utrNumber}",
                                style = MaterialTheme.typography.bodySmall,
                                color = statusTextColor
                            )
                            if (latestRequest.status == "PENDING") {
                                Text(
                                    text = "Admin approval ka intezaar hai. Approve hote hi Papers unlock ho jayenge.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = statusTextColor
                                )
                            }
                        }
                    }
                }
            }

            if (selectedPlan == null) {
                // Show the ONLY 2 Plans
                item {
                    Text(
                        text = "Apna Time-Based Plan Chunein",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                item {
                    PlanOfferCard(
                        plan = SubscriptionPlan.DAILY_19,
                        badgeText = "24 Hours Validity",
                        isRecommended = false,
                        bullets = listOf(
                            "All Board Papers - Class 10th, 11th, 12th - All Boards",
                            "24 Ghante ke baad Auto Lock ho jayega",
                            "In-App Secure Reader (No Download / Screenshot Blocked)"
                        ),
                        onSelect = { selectedPlan = SubscriptionPlan.DAILY_19 },
                        buttonTag = "plan_daily_19_button"
                    )
                }

                item {
                    PlanOfferCard(
                        plan = SubscriptionPlan.MONTHLY_49,
                        badgeText = "Best Value • 30 Days",
                        isRecommended = true,
                        bullets = listOf(
                            "All Board Papers + Guess Paper + Topper Copy + Model Paper",
                            "Poore 30 Din (1 Mahina) ke liye Unlimited Padhai",
                            "30 Din ke baad Auto Lock ho jayega",
                            "In-App Secure Reader (No Download / Screenshot Blocked)"
                        ),
                        onSelect = { selectedPlan = SubscriptionPlan.MONTHLY_49 },
                        buttonTag = "plan_monthly_49_button"
                    )
                }
            } else {
                val activeSelection = selectedPlan!!
                val upiUri = "upi://pay?pa=${AgroConstants.FAMPAY_UPI_ID}&pn=Agro%20Sathi&am=${activeSelection.priceRupees}&cu=INR&tn=${activeSelection.title}"

                // Locked Auto-Filled Amount + Switch Plan Option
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
                                Text(
                                    text = activeSelection.title,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                OutlinedButton(
                                    onClick = { selectedPlan = null },
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text("Plan Badlein")
                                }
                            }
                            Text(
                                text = "Validity: ${activeSelection.validityLabel}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            // Non-editable Auto-Filled Amount Field
                            OutlinedTextField(
                                value = "Rs. ${activeSelection.priceRupees}",
                                onValueChange = { /* Fixed amount - user cannot change */ },
                                readOnly = true,
                                enabled = false,
                                label = { Text("Payable Amount (Auto Fixed)") },
                                leadingIcon = {
                                    Icon(Icons.Filled.Lock, contentDescription = null)
                                },
                                supportingText = {
                                    Text("User amount change nahi kar sakta — wahi Rs. ${activeSelection.priceRupees} pay karein")
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_fixed_amount_field")
                            )
                        }
                    }
                }

                // FamPay QR Code + UPI ID
                item {
                    val qrBitmap: Bitmap = remember(upiUri) {
                        QrCodeGenerator.generateUpiQrBitmap(upiUri)
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.QrCode2,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "FamPay QR Code Scan Karein",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                color = Color.White,
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                            ) {
                                Image(
                                    bitmap = qrBitmap.asImageBitmap(),
                                    contentDescription = "FamPay UPI QR Code for Rs. ${activeSelection.priceRupees}",
                                    modifier = Modifier
                                        .size(210.dp)
                                        .padding(10.dp)
                                )
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                                ) {
                                    Column {
                                        Text("FamPay UPI ID", style = MaterialTheme.typography.labelSmall)
                                        Text(
                                            text = AgroConstants.FAMPAY_UPI_ID,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            cm.setPrimaryClip(ClipData.newPlainText("UPI ID", AgroConstants.FAMPAY_UPI_ID))
                                            onShowMessage("UPI ID copy ho gaya: ${AgroConstants.FAMPAY_UPI_ID}")
                                        },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("copy_upi_id_button")
                                    ) {
                                        Icon(Icons.Filled.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Copy")
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(upiUri))
                                    runCatching { context.startActivity(intent) }
                                        .onFailure {
                                            onShowMessage("UPI app nahi mila — QR scan karein ya UPI ID copy karein")
                                        }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("FamPay / UPI App Se Rs. ${activeSelection.priceRupees} Pay Karein")
                            }
                        }
                    }
                }

                // UTR Number + Screenshot Upload + Submit
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(18.dp),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "Payment Proof Upload Karein",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Payment karne ke baad UTR Number aur Screenshot daalein, Admin verify karke turant unlock karega.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = utrNumber,
                                onValueChange = { utrNumber = it },
                                label = { Text("12-Digit UTR / Transaction Reference Number") },
                                placeholder = { Text("e.g. 433918274612") },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_utr_input")
                            )

                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    screenshotLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("payment_screenshot_button")
                            ) {
                                Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    if (screenshotUri != null) "Screenshot Selected (Badlein)"
                                    else "Payment Screenshot Upload Karein"
                                )
                            }

                            screenshotUri?.let { uri ->
                                Spacer(modifier = Modifier.height(10.dp))
                                AsyncImage(
                                    model = uri,
                                    contentDescription = "Uploaded payment screenshot",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(160.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = {
                                    onSubmitPayment(activeSelection, utrNumber, screenshotUri) {
                                        utrNumber = ""
                                        screenshotUri = null
                                        selectedPlan = null
                                    }
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("payment_submit_button")
                            ) {
                                Icon(Icons.Filled.VerifiedUser, contentDescription = null)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Submit For Admin Approval (Rs. ${activeSelection.priceRupees})")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanOfferCard(
    plan: SubscriptionPlan,
    badgeText: String,
    isRecommended: Boolean,
    bullets: List<String>,
    onSelect: () -> Unit,
    buttonTag: String
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isRecommended) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = if (isRecommended) 2.dp else 1.dp,
            color = if (isRecommended) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isRecommended) 4.dp else 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                AgroBadge(
                    text = badgeText,
                    containerColor = if (isRecommended) AgroAmberSoft else MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = if (isRecommended) AgroAmberDark else MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = "Rs. ${plan.priceRupees}",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = plan.title,
                style = MaterialTheme.typography.titleLarge
            )
            Spacer(modifier = Modifier.height(8.dp))
            bullets.forEach { line ->
                Row(
                    verticalAlignment = Alignment.Top,
                    modifier = Modifier.padding(vertical = 3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(line, style = MaterialTheme.typography.bodySmall)
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = onSelect,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag(buttonTag)
            ) {
                Text(
                    text = plan.buttonText,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
