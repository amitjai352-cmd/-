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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ShyamSevaViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun MemberScreen(
    viewModel: ShyamSevaViewModel,
    modifier: Modifier = Modifier
) {
    val registeredMember by viewModel.registeredMember.collectAsState()
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    // Input fields state
    val name by viewModel.nameInput.collectAsState()
    val phone by viewModel.phoneInput.collectAsState()
    val email by viewModel.emailInput.collectAsState()
    val address by viewModel.addressInput.collectAsState()
    val bloodGroup by viewModel.bloodGroupInput.collectAsState()

    var nameError by remember { mutableStateOf(false) }
    var phoneError by remember { mutableStateOf(false) }
    var isSavingCard by remember { mutableStateOf(false) }
    var showDownloadSuccessDialog by remember { mutableStateOf(false) }

    AnimatedContent(
        targetState = registeredMember != null,
        transitionSpec = {
            fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
        },
        label = "membership_switch"
    ) { hasCard ->
        if (hasCard) {
            // Already Registered - View the ID Card
            val member = registeredMember!!
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "आपका डिजिटल सदस्यता पहचान पत्र",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = SaffronPrimary,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // --- THE GOLDEN DIGITAL ID CARD ---
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFDF6)),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(8.dp, RoundedCornerShape(20.dp))
                        .border(3.dp, SpiritualGold, RoundedCornerShape(20.dp))
                        .testTag("id_card_container"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color(0xFFFFFEE9), Color(0xFFFFF9E0))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        // Card Header
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(SaffronPrimary),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageOf = Icons.Filled.AccountBalance,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1.0f)) {
                                Text(
                                    text = "श्री श्याम सेवा समिति",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = SaffronPrimary,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                )
                                Text(
                                    text = "हारे के सहारे बाबा श्याम हमारे",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextBrown,
                                        fontWeight = FontWeight.Medium
                                    )
                                )
                            }
                        }

                        Divider(color = SaffronPrimary.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 16.dp))

                        // Card Body
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1.0f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                IdCardLabelValue(label = "सदस्य का नाम", value = member.fullName)
                                IdCardLabelValue(label = "सदस्यता क्रमांक", value = member.membershipId, highlight = true)
                                IdCardLabelValue(label = "मोबाइल नंबर", value = member.phoneNumber)
                                IdCardLabelValue(label = "रक्त समूह", value = member.bloodGroup)
                                IdCardLabelValue(
                                    label = "दिनांक",
                                    value = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(member.joinDate))
                                )
                                IdCardLabelValue(label = "स्थायी पता", value = member.address)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Custom Stamp and QR depiction
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Member Avatar Mock Frame
                                Box(
                                    modifier = Modifier
                                        .size(70.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(SaffronPrimary.copy(alpha = 0.1f))
                                        .border(1.dp, SaffronPrimary, RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageOf = Icons.Filled.Person,
                                        contentDescription = "Avatar",
                                        tint = SaffronPrimary,
                                        modifier = Modifier.size(45.dp)
                                    )
                                }

                                // Verified Seal Stamp Canvas representation
                                SealStamp()
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Divider(color = SaffronPrimary.copy(alpha = 0.3f), modifier = Modifier.padding(bottom = 8.dp))

                        // Barcode decoration
                        BarcodeCanvas(idText = member.membershipId)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // --- DOWNLOAD / SHARE / RESET CONTROL BUTTONS ---
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                isSavingCard = true
                                delay(1500) // Simulating image rendering
                                isSavingCard = false
                                showDownloadSuccessDialog = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("download_card_button")
                    ) {
                        if (isSavingCard) {
                            CircularProgressIndicator(color = Color.White, modifier = Modifier.size(24.dp))
                        } else {
                            Icon(imageOf = Icons.Filled.Download, contentDescription = "Download", tint = Color.White)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "आईडी कार्ड डाउनलोड करें",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                Toast.makeText(context, "कार्ड की जानकारी साझा की जा रही है...", Toast.LENGTH_SHORT).show()
                            },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.5.dp, SaffronPrimary),
                            modifier = Modifier
                                .weight(1.0f)
                                .height(48.dp)
                                .testTag("share_card_button")
                        ) {
                            Icon(imageOf = Icons.Filled.Share, contentDescription = "Share", tint = SaffronPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("साझा करें", style = MaterialTheme.typography.bodyMedium.copy(color = SaffronPrimary, fontWeight = FontWeight.Bold))
                        }

                        OutlinedButton(
                            onClick = { viewModel.logoutMember() },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.0f)
                                .height(48.dp)
                                .testTag("new_registration_button"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = TextBrown)
                        ) {
                            Icon(imageOf = Icons.Filled.AppRegistration, contentDescription = "New User", tint = TextBrown)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("नया पंजीकरण", style = MaterialTheme.typography.bodyMedium.copy(color = TextBrown, fontWeight = FontWeight.Bold))
                        }
                    }
                }
            }
        } else {
            // Not Registered yet - View Registration Form
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Intro text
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
                        Icon(imageOf = Icons.Filled.Badge, contentDescription = null, tint = SaffronPrimary, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "सेवा समिति सदस्यता पंजीकरण",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SaffronPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "समिति से जुड़कर बाबा श्याम की निस्वार्थ सेवा में अपना अमूल्य सहयोग प्रदान करें। पंजीकरण के बाद अपना डिजिटल सदस्यता पहचान पत्र (ID Card) डाउनलोड करें।",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextBrown.copy(alpha = 0.8f),
                                lineHeight = 18.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                // Input fields form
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
                            text = "पंजीकरण विवरण भरें",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Bold
                            )
                        )

                        // 1. Full Name
                        OutlinedTextField(
                            value = name,
                            onValueChange = {
                                viewModel.nameInput.value = it
                                if (it.isNotBlank()) nameError = false
                            },
                            label = { Text("पूरा नाम (Full Name) *") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Person, contentDescription = null, tint = SaffronPrimary) },
                            isError = nameError,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("name_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )
                        if (nameError) {
                            Text("कृपया अपना पूरा नाम दर्ज करें", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                        }

                        // 2. Mobile Phone Number
                        OutlinedTextField(
                            value = phone,
                            onValueChange = {
                                if (it.length <= 10) {
                                    viewModel.phoneInput.value = it
                                    if (it.length == 10) phoneError = false
                                }
                            },
                            label = { Text("मोबाइल नंबर (10 अंक) *") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Phone, contentDescription = null, tint = SaffronPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            isError = phoneError,
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("phone_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )
                        if (phoneError) {
                            Text("कृपया वैध १०-अंकीय मोबाइल नंबर दर्ज करें", color = Color.Red, style = MaterialTheme.typography.bodySmall)
                        }

                        // 3. Email
                        OutlinedTextField(
                            value = email,
                            onValueChange = { viewModel.emailInput.value = it },
                            label = { Text("ईमेल पता (Email Address)") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Email, contentDescription = null, tint = SaffronPrimary) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("email_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )

                        // 4. Blood Group Box Selection
                        Text(
                            text = "रक्त समूह (Blood Group Selection)",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = TextBrown),
                            modifier = Modifier.padding(top = 4.dp)
                        )
                        val bloodGroups = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            bloodGroups.forEach { bg ->
                                val selected = bloodGroup == bg
                                FilterChip(
                                    selected = selected,
                                    onClick = { viewModel.bloodGroupInput.value = bg },
                                    label = { Text(bg) },
                                    modifier = Modifier.testTag("blood_chip_$bg"),
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = SaffronPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }

                        // 5. Permanent Address
                        OutlinedTextField(
                            value = address,
                            onValueChange = { viewModel.addressInput.value = it },
                            label = { Text("पूरा पता (Full Address)") },
                            leadingIcon = { Icon(imageOf = Icons.Filled.Home, contentDescription = null, tint = SaffronPrimary) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("address_input"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                focusedLabelColor = SaffronPrimary
                            )
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Submit Button
                        Button(
                            onClick = {
                                val isNameVal = name.isNotBlank()
                                val isPhoneVal = phone.length == 10
                                nameError = !isNameVal
                                phoneError = !isPhoneVal

                                if (isNameVal && isPhoneVal) {
                                    viewModel.registerMember(
                                        name = name,
                                        phone = phone,
                                        email = email,
                                        address = address,
                                        bloodGroup = bloodGroup,
                                        onSuccess = {
                                            Toast.makeText(context, "सफलतापूर्वक सदस्य पंजीकृत हुआ!", Toast.LENGTH_LONG).show()
                                        }
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("submit_registration_button")
                        ) {
                            Text(
                                text = "पंजीकरण करें एवं कार्ड पाएं",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }
            }
        }
    }

    // --- SUCCESS ID CARD DOWNLOAD MODAL DIALOG ---
    if (showDownloadSuccessDialog) {
        AlertDialog(
            onDismissRequest = { showDownloadSuccessDialog = false },
            confirmButton = {
                Button(
                    onClick = { showDownloadSuccessDialog = false },
                    colors = ButtonDefaults.buttonColors(containerColor = SaffronPrimary)
                ) {
                    Text("धन्यवाद (OK)", color = Color.White)
                }
            },
            icon = {
                Icon(
                    imageOf = Icons.Filled.CheckCircle,
                    contentDescription = "Success",
                    tint = Color(0xFF4CAF50),
                    modifier = Modifier.size(54.dp)
                )
            },
            title = {
                Text(
                    "कार्ड सुरक्षित किया गया!",
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
            },
            text = {
                Text(
                    "श्री श्याम सेवा समिति डिजिटल पहचान पत्र फ़ोन गैलरी (Mime: image/png) में सफलतापूर्वक सुरक्षित कर दिया गया है। आप इसे प्रिंट करवा कर गले में लटका सकते हैं या सेवा संकीर्तन में दिखा सकते हैं।",
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        )
    }
}

@Composable
fun IdCardLabelValue(
    label: String,
    value: String,
    highlight: Boolean = false
) {
    Column {
        Text(
            text = label.uppercase(),
            style = MaterialTheme.typography.labelSmall.copy(
                letterSpacing = 0.5.sp,
                fontWeight = FontWeight.Medium,
                color = TextBrown.copy(alpha = 0.6f)
            )
        )
        Text(
            text = value.ifBlank { "नदारद" },
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.Bold,
                color = if (highlight) SaffronPrimary else TextBrown
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SealStamp() {
    Canvas(modifier = Modifier.size(60.dp)) {
        val center = Offset(size.width / 2, size.height / 2)
        val radius = size.width / 2 - 2

        // Seal circle outline
        drawCircle(
            color = Color(0xFF2E7D32),
            radius = radius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color(0xFF2E7D32),
            radius = radius - 4.dp.toPx(),
            center = center,
            style = Stroke(width = 0.8f.dp.toPx())
        )

        // Seal star in center or ticks
        drawCircle(
            color = Color(0xFF2E7D32).copy(alpha = 0.2f),
            radius = radius - 10.dp.toPx(),
            center = center
        )
    }
    Text(
        text = "समिति स्वीकृत",
        style = MaterialTheme.typography.labelSmall.copy(
            color = Color(0xFF2E7D32),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 9.sp
        ),
        textAlign = TextAlign.Center
    )
}

@Composable
fun BarcodeCanvas(idText: String) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(40.dp)
            .padding(horizontal = 4.dp)
    ) {
        val width = size.width
        val height = size.height
        val barCount = 45
        val hash = idText.hashCode()
        val random = Random(hash.toLong())

        // Simulated Barcode rendering with lines of varying thicknesses
        var curX = 0f
        val spaceRatio = 0.35f
        
        while (curX < width) {
            val isSpace = random.nextFloat() < spaceRatio
            val barWidth = if (random.nextBoolean()) 4.dp.toPx() else 1.5f.dp.toPx()

            if (!isSpace) {
                drawRect(
                    color = Color.Black.copy(alpha = 0.85f),
                    topLeft = Offset(curX, 0f),
                    size = androidx.compose.ui.geometry.Size(barWidth, height)
                )
            }
            curX += barWidth + (if (isSpace) 2.dp.toPx() else 1.dp.toPx())
        }
    }
    Text(
        text = idText,
        style = MaterialTheme.typography.labelSmall.copy(
            color = TextBrown.copy(alpha = 0.5f),
            letterSpacing = 2.sp,
            fontWeight = FontWeight.Bold
        ),
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
    )
}
