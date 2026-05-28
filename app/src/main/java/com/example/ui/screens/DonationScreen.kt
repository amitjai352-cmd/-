package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ShyamSevaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DonationScreen(
    viewModel: ShyamSevaViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val selectedAmount by viewModel.selectedAmount.collectAsState()
    val customAmount by viewModel.customAmount.collectAsState()
    val donorName by viewModel.donorName.collectAsState()
    val donorPhone by viewModel.donorPhone.collectAsState()
    val donationCategory by viewModel.donationCategory.collectAsState()
    val donationMessage by viewModel.donationMessage.collectAsState()

    val isProcessing by viewModel.isDonationProcessing.collectAsState()
    val isSuccess by viewModel.isDonationSuccess.collectAsState()
    val transactionId by viewModel.lastTransactionId.collectAsState()
    val receiptDate by viewModel.lastReceiptDate.collectAsState()

    val allDonations by viewModel.allDonations.collectAsState()
    var selectedActiveReceiptForDetail by remember { mutableStateOf<com.example.data.DonationRecord?>(null) }

    val actualAmount = if (customAmount.isNotBlank()) {
        customAmount.toIntOrNull() ?: selectedAmount
    } else {
        selectedAmount
    }

    var donorNameError by remember { mutableStateOf(false) }
    var downloadingReceipt by remember { mutableStateOf(false) }

    if (selectedActiveReceiptForDetail != null) {
        val record = selectedActiveReceiptForDetail!!
        var downloadingDialogReceipt by remember { mutableStateOf(false) }
        
        AlertDialog(
            onDismissRequest = { selectedActiveReceiptForDetail = null },
            title = {
                Text(
                    text = "ऐतिहासिक दान पावती",
                    style = MaterialTheme.typography.titleLarge.copy(color = SaffronPrimary, fontWeight = FontWeight.Bold),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, Color(0xFFE0E0E0), RoundedCornerShape(12.dp))
                        .background(Color.White)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "श्री श्याम सेवा समिति",
                        style = MaterialTheme.typography.titleMedium.copy(color = SaffronPrimary, fontWeight = FontWeight.Bold),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "दान ऐतिहासिक रसीद",
                        style = MaterialTheme.typography.labelSmall.copy(color = TextBrown, fontWeight = FontWeight.Medium),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 4.dp))
                    
                    ReceiptRow(label = "दाता का नाम", value = record.donorName)
                    ReceiptRow(label = "मोबाइल नंबर", value = record.donorPhone.ifBlank { "नदारद" })
                    ReceiptRow(label = "दान का उद्देश्य", value = record.category)
                    ReceiptRow(label = "दान राशि", value = "₹${record.amount}.00", highlight = true)
                    
                    Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 4.dp))
                    
                    ReceiptRow(label = "लेनदेन क्रमांक", value = record.transactionId)
                    ReceiptRow(label = "दिनांक", value = record.dateText)
                    ReceiptRow(label = "स्थिति", value = record.statusText, statusGreen = true)
                    
                    if (record.message.isNotBlank()) {
                        Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 4.dp))
                        Text(
                            "संदेश / प्रार्थना:",
                            style = MaterialTheme.typography.labelSmall.copy(color = TextBrown.copy(alpha = 0.5f))
                        )
                        Text(
                            text = "“${record.message}”",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextBrown,
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                            ),
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "हस्ताक्षर (कोषाध्यक्ष)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextBrown,
                                textDecoration = TextDecoration.Underline,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(modifier = Modifier.size(28.dp)) {
                                drawCircle(
                                    color = SaffronPrimary,
                                    style = Stroke(width = 1.dp.toPx())
                                )
                            }
                            Text("मुहर", style = MaterialTheme.typography.labelSmall.copy(color = SaffronPrimary, fontSize = 7.sp))
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        scope.launch {
                            downloadingDialogReceipt = true
                            delay(1000)
                            downloadingDialogReceipt = false
                            Toast.makeText(context, "रसीद डाउनलोड सफल!\nक्रमांक: ${record.transactionId}", Toast.LENGTH_SHORT).show()
                            selectedActiveReceiptForDetail = null
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                    modifier = Modifier.testTag("dialog_download_receipt_button")
                ) {
                    if (downloadingDialogReceipt) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(18.dp))
                    } else {
                        Icon(imageOf = Icons.Filled.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("रसीद डाउनलोड")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedActiveReceiptForDetail = null }) {
                    Text("बंद करें", color = TextBrown)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.testTag("view_receipt_dialog")
        )
    }

    AnimatedContent(
        targetState = isSuccess,
        transitionSpec = {
            fadeIn(animationSpec = tween(400)) togetherWith fadeOut(animationSpec = tween(400))
        },
        label = "donation_success_switch"
    ) { hasSucceeded ->
        if (hasSucceeded) {
            // --- VIEW DONATION SUCCESS RECEIPT ---
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Success message
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFE8F5E9)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageOf = Icons.Filled.CheckCircle,
                        contentDescription = "Success",
                        tint = Color(0xFF2E7D32),
                        modifier = Modifier.size(48.dp)
                    )
                }

                Text(
                    text = "दान सफलतापूर्वक स्वीकृत हुआ!",
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "बाबा श्याम आपके परिवार पर सदा कृपा बनाए रखें।",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color(0xFF2E7D32),
                        fontWeight = FontWeight.Medium
                    ),
                    textAlign = TextAlign.Center
                )

                // --- SPIRITUAL RECEIPT GRAPHIC ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(6.dp, RoundedCornerShape(16.dp))
                        .border(1.5.dp, Color(0xFFE0E0E0), RoundedCornerShape(16.dp))
                        .testTag("receipt_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        // Receipt Header
                        Text(
                            text = "श्री श्याम सेवा समिति",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SaffronPrimary,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text(
                            text = "दान पावती एवं रसीद (Donation Receipt)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Medium
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 12.dp))

                        // Donor Details
                        ReceiptRow(label = "दाता का नाम (Donor Name)", value = donorName.ifBlank { "अनाम भक्त (Anonymous)" })
                        ReceiptRow(label = "मोबाइल नंबर (Mobile No)", value = donorPhone.ifBlank { "नदारद" })
                        ReceiptRow(label = "दान का उद्देश्य (Purpose)", value = donationCategory)
                        ReceiptRow(label = "दान राशि (Amount)", value = "₹$actualAmount.00", highlight = true)
                        
                        // Transaction Details
                        Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 12.dp))
                        ReceiptRow(label = "लेनदेन क्रमांक (Txn ID)", value = transactionId)
                        ReceiptRow(label = "दिनांक (Date & Time)", value = receiptDate)
                        ReceiptRow(label = "स्थिति (Status)", value = "सफल (PAID)", statusGreen = true)

                        if (donationMessage.isNotBlank()) {
                            Divider(color = Color(0xFFE0E0E0), modifier = Modifier.padding(vertical = 12.dp))
                            Text(
                                "संतोष प्रार्थना संदेश:",
                                style = MaterialTheme.typography.labelSmall.copy(color = TextBrown.copy(alpha = 0.5f))
                            )
                            Text(
                                text = "“$donationMessage”",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = TextBrown,
                                    fontStyle = androidx.compose.ui.text.font.FontStyle.Italic
                                ),
                                modifier = Modifier.padding(top = 4.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        // Custom Stamp
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Virtual Auth signature
                            Text(
                                text = "हस्ताक्षर (कोषाध्यक्ष)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = TextBrown, 
                                    textDecoration = TextDecoration.Underline,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            // Stamp
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Canvas(modifier = Modifier.size(36.dp)) {
                                    drawCircle(
                                        color = SaffronPrimary,
                                        style = Stroke(width = 1.dp.toPx())
                                    )
                                }
                                Text("श्याम समिति मुहर", style = MaterialTheme.typography.labelSmall.copy(color = SaffronPrimary, fontSize = 8.sp))
                            }
                        }
                    }
                }

                // Options Buttons
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                downloadingReceipt = true
                                delay(1200)
                                downloadingReceipt = false
                                Toast.makeText(context, "दान रसीद फ़ोन में सुरक्षित की गयी!", Toast.LENGTH_SHORT).show()
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("download_receipt_button")
                    ) {
                        if (downloadingReceipt) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(imageOf = Icons.Filled.Download, contentDescription = "Download Receipt", tint = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("रसीद डाउनलोड करें", style = MaterialTheme.typography.bodyLarge.copy(color = Color.White, fontWeight = FontWeight.Bold))
                        }
                    }

                    OutlinedButton(
                        onClick = { viewModel.resetDonation() },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.5.dp, SaffronPrimary),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("new_donation_button")
                    ) {
                        Icon(imageOf = Icons.Filled.VolunteerActivism, contentDescription = "New Donation", tint = SaffronPrimary)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("पुनः दान समर्पण करें", style = MaterialTheme.typography.bodyMedium.copy(color = SaffronPrimary, fontWeight = FontWeight.Bold))
                    }
                }
            }
        } else if (isProcessing) {
            // --- UPI / GATEWAY SECURE PROCESSING MODAL ---
            Box(
                modifier = modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.background),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(32.dp)
                ) {
                    CircularProgressIndicator(
                        color = SaffronPrimary,
                        strokeWidth = 4.dp,
                        modifier = Modifier.size(64.dp)
                    )

                    Text(
                        text = "सुरक्षित भुगतान गेटवे (Secure Gateway)",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextBrown,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "कृपया प्रतीक्षा करें। बैंकों के सर्वर से सुरक्षित संपर्क स्थापित किया जा रहा है...",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextBrown.copy(alpha = 0.7f),
                            lineHeight = 18.sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(
                        color = SaffronSecondary.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Icon(imageOf = Icons.Filled.Lock, contentDescription = null, tint = SaffronSecondary, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "UPI & SSL Secured",
                                style = MaterialTheme.typography.labelSmall.copy(color = SaffronSecondary, fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        } else {
            // --- ENTER DONATION FORM VIEW ---
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header decoration and introduction
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(imageOf = Icons.Filled.VolunteerActivism, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "ऑनलाइन दान एवं सेवा निधि",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SaffronPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "बाबा श्याम के भंडारे, गौशाला विकास, तथा सामाजिक जन-कल्याण कार्यों में अपनी श्रद्धानुसार दान देकर सहयोग दें।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextBrown.copy(alpha = 0.8f),
                                lineHeight = 18.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // 2. Select predefined amount quick keys
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "दान समर्पण राशि चुनें (Select Amount)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        val amounts = listOf(101, 251, 501, 1101, 2100)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            amounts.forEach { amt ->
                                val isSelected = selectedAmount == amt && customAmount.isBlank()
                                FilterChip(
                                    selected = isSelected,
                                    onClick = {
                                        viewModel.selectedAmount.value = amt
                                        viewModel.customAmount.value = ""
                                    },
                                    label = { Text("₹$amt") },
                                    modifier = Modifier.testTag("quick_amount_chip_$amt"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SaffronPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        // Custom amount text insertion
                        OutlinedTextField(
                            value = customAmount,
                            onValueChange = { viewModel.customAmount.value = it },
                            label = { Text("अन्य राशि दर्ज करें (Or Enter Custom Amount)") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.CurrencyRupee, contentDescription = null, tint = SaffronPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_amount_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )
                    }
                }

                // 3. Donor personal details
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(3.dp, RoundedCornerShape(16.dp))
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "दाता विवरण एवं संकल्प (Donor Info)",
                            style = MaterialTheme.typography.titleSmall.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        // Donor Name
                        OutlinedTextField(
                            value = donorName,
                            onValueChange = {
                                viewModel.donorName.value = it
                                if (it.isNotBlank()) donorNameError = false
                            },
                            label = { Text("दाता का नाम *") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Person, contentDescription = null, tint = SaffronPrimary) },
                            isError = donorNameError,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("donor_name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )
                        if (donorNameError) {
                            Text("कृपया दाता का नाम संकल्प हेतु दर्ज करें", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                        }

                        // Donor Contact Number
                        OutlinedTextField(
                            value = donorPhone,
                            onValueChange = { viewModel.donorPhone.value = it },
                            label = { Text("मोबाइल नंबर (यदि पावती SMS चाहिए)") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Phone, contentDescription = null, tint = SaffronPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("donor_phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )

                        // Donation Category dropdown selection list (as Filter Chips)
                        Text(
                            text = "दान का उद्देश्य चुनें (Select Service Category)",
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold, color = TextBrown)
                        )
                        Column(
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            viewModel.donationCategories.forEach { category ->
                                val isSelected = donationCategory == category
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { viewModel.donationCategory.value = category }
                                        .border(
                                            width = 1.dp,
                                            color = if (isSelected) SaffronPrimary else Color.LightGray.copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .background(
                                            color = if (isSelected) SaffronPrimary.copy(alpha = 0.08f) else Color.Transparent,
                                            shape = RoundedCornerShape(10.dp)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { viewModel.donationCategory.value = category },
                                        colors = RadioButtonDefaults.colors(selectedColor = SaffronPrimary)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = category,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                            color = TextBrown
                                        )
                                    )
                                }
                            }
                        }

                        // Donation special messages/prayers
                        OutlinedTextField(
                            value = donationMessage,
                            onValueChange = { viewModel.donationMessage.value = it },
                            label = { Text("मनोकामना / संदेश / प्रार्थना") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Message, contentDescription = null, tint = SaffronPrimary) },
                            maxLines = 2,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("donation_message_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Trigger Donation Button
                        Button(
                            onClick = {
                                if (donorName.isBlank()) {
                                    donorNameError = true
                                } else {
                                    viewModel.startDonation {
                                        Toast.makeText(context, "शुभ संकल्प! दान स्वीकार हुआ।", Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_donation_button")
                        ) {
                            Text(
                                text = "₹$actualAmount.00 दान समर्पित करें",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }

                // Past Donations Section
                if (allDonations.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(3.dp, RoundedCornerShape(16.dp))
                            .testTag("past_donations_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageOf = Icons.Filled.History,
                                        contentDescription = null,
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(24.dp)
                                    )
                                    Text(
                                        text = "आपके विगत दान समर्पण (${allDonations.size})",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            color = TextBrown,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                                
                                // Decorative label
                                Surface(
                                    color = SaffronPrimary.copy(alpha = 0.1f),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = "इतिहास",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = SaffronPrimary,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            
                            Divider(color = Color.LightGray.copy(alpha = 0.3f))
                            
                            allDonations.forEach { donation ->
                                PastDonationItem(
                                    donation = donation,
                                    onViewReceipt = {
                                        selectedActiveReceiptForDetail = donation
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReceiptRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    statusGreen: Boolean = false
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(color = TextBrown.copy(alpha = 0.6f))
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (highlight || statusGreen) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    statusGreen -> Color(0xFF2E7D32)
                    highlight -> SaffronPrimary
                    else -> TextBrown
                },
                fontSize = if (highlight) 18.sp else 14.sp
            )
        )
    }
}

@Composable
fun PastDonationItem(
    donation: com.example.data.DonationRecord,
    onViewReceipt: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, Color.LightGray.copy(alpha = 0.2f), RoundedCornerShape(12.dp))
            .clickable { onViewReceipt() }
            .testTag("past_donation_item_${donation.transactionId}")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = donation.category,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextBrown,
                            fontWeight = FontWeight.Bold
                        )
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = donation.dateText,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.Gray,
                            fontSize = 11.sp
                        )
                    )
                }
                
                Text(
                    text = "₹${donation.amount}.00",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SaffronPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "आईडी: ${donation.transactionId}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.Gray.copy(alpha = 0.8f),
                            fontSize = 10.sp
                        )
                    )
                    if (donation.message.isNotBlank()) {
                        Text(
                            text = "संकल्प: “${donation.message}”",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextBrown.copy(alpha = 0.8f),
                                fontStyle = androidx.compose.ui.text.font.FontStyle.Italic,
                                fontSize = 11.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                
                // Receipt Button
                TextButton(
                    onClick = onViewReceipt,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                    colors = ButtonDefaults.textButtonColors(contentColor = SaffronPrimary),
                    modifier = Modifier
                        .height(32.dp)
                        .testTag("btn_receipt_${donation.transactionId}")
                ) {
                    Icon(
                        imageOf = Icons.Filled.ReceiptLong,
                        contentDescription = "रसीद डाउनलोड",
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "रसीद",
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                    )
                }
            }
        }
    }
}
