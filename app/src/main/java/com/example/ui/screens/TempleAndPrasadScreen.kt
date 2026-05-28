package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.PrasadOption
import com.example.viewmodel.ShyamSevaViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TempleAndPrasadScreen(
    viewModel: ShyamSevaViewModel,
    modifier: Modifier = Modifier
) {
    val activeSubTab by viewModel.activePrasadSubTab.collectAsState()
    val focusManager = LocalFocusManager.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(SpiritualIvory)
    ) {
        // --- 1. SEGMENTED TABS CONTROLLER ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color.White)
                .border(1.dp, PeachBorder, RoundedCornerShape(12.dp)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val subTabs = listOf(
                Triple(0, "मंदिर सूचना", Icons.Filled.Info),
                Triple(1, "प्रसाद बुकिंग", Icons.Filled.Storefront),
                Triple(2, "ऑर्डर इतिहास", Icons.Filled.ReceiptLong)
            )

            subTabs.forEach { (index, title, icon) ->
                val isSelected = activeSubTab == index
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .clickable {
                            focusManager.clearFocus()
                            viewModel.activePrasadSubTab.value = index
                        }
                        .background(
                            if (isSelected) {
                                Brush.verticalGradient(listOf(SaffronPrimary, SaffronPrimary.copy(alpha = 0.85f)))
                            } else {
                                Brush.verticalGradient(listOf(Color.White, Color.White))
                            }
                        )
                        .padding(vertical = 12.dp)
                        .testTag("prasad_subtab_$index"),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (isSelected) Color.White else TextBrown.copy(alpha = 0.7f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 11.sp
                            ),
                            color = if (isSelected) Color.White else TextBrown
                        )
                    }
                }
            }
        }

        // --- 2. SWITCH SUBCONTENT SCREENS ---
        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1.0f)
        ) {
            when (activeSubTab) {
                0 -> TempleInfoView()
                1 -> PrasadBookingView(viewModel)
                2 -> BookingsHistoryView(viewModel)
            }
        }
    }
}

// ======================= VIEW 1: TEMPLE INFO VIEW =======================
@Composable
fun TempleInfoView() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // History Hero Banner Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
                    .border(1.dp, PeachBorder, RoundedCornerShape(20.dp))
            ) {
                Column {
                    // Decorative colored header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(SaffronDark, TextBrown)))
                            .padding(horizontal = 16.dp, vertical = 14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "🕉️",
                                fontSize = 20.sp,
                                modifier = Modifier.padding(end = 8.dp)
                            )
                            Text(
                                text = "श्री खाटू श्याम मंदिर का इतिहास",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }

                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "खाटू श्याम जी का संबंध महाभारत काल से है। वे महाबली भीम के प्रतापी पौत्र और घटोत्कच के वीर पुत्र 'बर्बरीक' थे। बर्बरीक बचपन से ही अद्भुत धनुर्धर और अत्यंत साहसी थे।",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextBrown,
                                lineHeight = 20.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "बलिदान और वरदान:",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SaffronPrimary)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "कुरुक्षेत्र युद्ध के दौरान, बर्बरीक ने भगवान श्री कृष्ण को अपना 'शीश' दान में दे दिया था। इस महादान से अभिभूत होकर श्री कृष्ण ने उन्हें वरदान दिया कि वे कलयुग में स्वयं श्री कृष्ण के पावन 'श्याम' नाम से जग में पूजे जाएंगे और भक्तों के सारे कष्टों को हरेंगे।",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = TextBrown,
                                lineHeight = 20.sp
                            )
                        )
                    }
                }
            }
        }

        // Daily Puja & Aarti Timings Table Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
                    .border(1.dp, PeachBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccessTime,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "दैनिक पूजा और महाआरती के समय",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Divider(color = PeachBorder, thickness = 1.dp)
                    Spacer(modifier = Modifier.height(8.dp))

                    val timingList = listOf(
                        Pair("मंगला आरती", "प्रातः 04:30 और 05:00 बजे (ऋतु अनुसार)"),
                        Pair("श्रृंगार आरती", "प्रातः 08:30 बजे (आज का दर्शन संकीर्तन)"),
                        Pair("भोग आरती", "दोपहर 12:30 बजे (महाभोग प्रसाद)"),
                        Pair("संध्या आरती", "सायं 07:00 बजे (विशेष फूलों की सजावट)"),
                        Pair("शयन आरती", "रात्रि 09:00 बजे (भगवान का विश्राम समय)")
                    )

                    timingList.forEach { (aarti, time) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(SaffronPrimary)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = aarti,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextBrown
                                )
                            }
                            Text(
                                text = time,
                                style = MaterialTheme.typography.bodySmall,
                                color = SaffronDark,
                                textAlign = TextAlign.End
                            )
                        }
                        Divider(color = SaffronSecondary.copy(alpha = 0.15f), thickness = 0.5.dp)
                    }
                }
            }
        }

        // Festivals and Celebrations Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(3.dp, RoundedCornerShape(20.dp))
                    .border(1.dp, PeachBorder, RoundedCornerShape(20.dp))
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Festival,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "विशेष मेला एवं पावन उत्सव",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = TextBrown,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }

                    Text(
                        text = "★ वार्षिक फाल्गुन लक्खी मेला:",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SaffronPrimary)
                    )
                    Text(
                        text = "फाल्गुन महीने की शुक्ल पक्ष अष्टमी से द्वादशी तक आयोजित होने वाला यह मेला संपूर्ण विश्व में विख्यात है। लाखों श्याम भक्त हाथों में पावन लाल-निशान (ध्वज) लेकर रींगस से खाटू धाम तक पैदल यात्रा करते हैं।",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextBrown, lineHeight = 18.sp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = "★ पावन शुक्ल पक्ष एकादशी:",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = SaffronPrimary)
                    )
                    Text(
                        text = "प्रत्येक मास की शुक्ल पक्ष की एकादशी को मंदिर परिसर में विशाल सुंदर भजन उत्सव आयोजित होता है। इस दिन खाटू श्याम जी का अलौकिक शृंगार कर उन्हें सवामणी पेड़ा और माखन मिश्री अर्पित की जाती है।",
                        style = MaterialTheme.typography.bodySmall.copy(color = TextBrown, lineHeight = 18.sp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    )
                }
            }
        }
    }
}

// ======================= VIEW 2: PRASAD BOOKING VIEW =======================
@Composable
fun PrasadBookingView(viewModel: ShyamSevaViewModel) {
    val selectedPrasadId by viewModel.selectedPrasadId.collectAsState()
    val prasadQuantity by viewModel.prasadQuantity.collectAsState()
    val receiverName by viewModel.prasadDeliveryName.collectAsState()
    val receiverPhone by viewModel.prasadDeliveryPhone.collectAsState()
    val deliveryAddress by viewModel.prasadDeliveryAddress.collectAsState()
    val pinCode by viewModel.prasadDeliveryPinCode.collectAsState()

    val isProcessing by viewModel.isPrasadProcessing.collectAsState()
    val isSuccess by viewModel.isPrasadSuccess.collectAsState()

    val activeOption = viewModel.prasadOptions.firstOrNull { it.id == selectedPrasadId } ?: viewModel.prasadOptions[0]
    val totalPrice = activeOption.price * prasadQuantity

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!isSuccess) {
            // Prasad Selection Menu Header
            item {
                Text(
                    text = "मन्दिर पवित्र भोग महाप्रसाद चुनें",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextBrown,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }

            // Options List Grid-like cards
            items(viewModel.prasadOptions) { option ->
                val isSelected = selectedPrasadId == option.id
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) SaffronSecondary.copy(alpha = 0.12f) else Color.White
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { viewModel.selectedPrasadId.value = option.id }
                        .border(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) SaffronPrimary else PeachBorder,
                            shape = RoundedCornerShape(16.dp)
                        )
                        .shadow(if (isSelected) 3.dp else 1.dp, RoundedCornerShape(16.dp))
                        .testTag("prasad_option_${option.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Large Avatar Emoji
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(if (isSelected) SaffronPrimary.copy(alpha = 0.2f) else MutedIvory),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = option.iconEmoji, fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1.0f)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = option.name,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                    color = TextBrown,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "₹${option.price}",
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = SaffronPrimary
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = option.description,
                                style = MaterialTheme.typography.labelSmall,
                                color = TextBrown.copy(alpha = 0.7f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MutedIvory,
                                modifier = Modifier.border(0.5.dp, BorderDashedColor, RoundedCornerShape(6.dp))
                            ) {
                                Text(
                                    text = "मात्रा पैकेट: ${option.quantityMultiplier}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextBrown,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                }
            }

            // Quantity Selector
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(16.dp))
                        .border(1.dp, PeachBorder, RoundedCornerShape(16.dp))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "प्रसाद की संख्या (Quantity)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextBrown
                            )
                            Text(
                                text = "कुल भुगतान: ₹$totalPrice",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = SaffronPrimary
                                )
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            IconButton(
                                onClick = {
                                    if (prasadQuantity > 1) {
                                        viewModel.prasadQuantity.value = prasadQuantity - 1
                                    }
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MutedIvory, CircleShape)
                                    .testTag("prasad_qty_decrement")
                            ) {
                                Icon(Icons.Filled.Remove, contentDescription = "Minus", tint = TextBrown)
                            }

                            Text(
                                text = "$prasadQuantity",
                                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold, color = TextBrown, fontSize = 18.sp),
                                modifier = Modifier
                                    .width(32.dp)
                                    .testTag("prasad_qty_text"),
                                textAlign = TextAlign.Center
                            )

                            IconButton(
                                onClick = {
                                    viewModel.prasadQuantity.value = prasadQuantity + 1
                                },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MutedIvory, CircleShape)
                                    .testTag("prasad_qty_increment")
                            ) {
                                Icon(Icons.Filled.Add, contentDescription = "Plus", tint = TextBrown)
                            }
                        }
                    }
                }
            }

            // Recipient & Address Delivery Form
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(2.dp, RoundedCornerShape(20.dp))
                        .border(1.dp, PeachBorder, RoundedCornerShape(20.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.LocalShipping,
                                contentDescription = null,
                                tint = SaffronPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "प्राप्तकर्ता और वितरण पता (Delivery Details)",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = TextBrown,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Divider(color = SaffronSecondary.copy(alpha = 0.15f), thickness = 1.dp)

                        // Input 1: Name
                        OutlinedTextField(
                            value = receiverName,
                            onValueChange = { viewModel.prasadDeliveryName.value = it },
                            label = { Text("श्रद्धालु का नाम (Recipient Name)") },
                            singleLine = true,
                            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = SaffronPrimary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = PeachBorder,
                                focusedLabelColor = SaffronPrimary,
                                unfocusedLabelColor = TextBrown.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prasad_receiver_name_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Input 2: Mobile Number
                        OutlinedTextField(
                            value = receiverPhone,
                            onValueChange = { if (it.length <= 10) viewModel.prasadDeliveryPhone.value = it },
                            label = { Text("मोबाइल नंबर (Mobile Number)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Filled.Phone, contentDescription = null, tint = SaffronPrimary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = PeachBorder,
                                focusedLabelColor = SaffronPrimary,
                                unfocusedLabelColor = TextBrown.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prasad_receiver_phone_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Input 3: Delivery Address
                        OutlinedTextField(
                            value = deliveryAddress,
                            onValueChange = { viewModel.prasadDeliveryAddress.value = it },
                            label = { Text("पूर्ण कूरियर पता (Mailing Address)") },
                            leadingIcon = { Icon(Icons.Filled.Home, contentDescription = null, tint = SaffronPrimary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = PeachBorder,
                                focusedLabelColor = SaffronPrimary,
                                unfocusedLabelColor = TextBrown.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prasad_receiver_address_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Input 4: Pin Code
                        OutlinedTextField(
                            value = pinCode,
                            onValueChange = { if (it.length <= 6) viewModel.prasadDeliveryPinCode.value = it },
                            label = { Text("पिनकोड (Pin Code)") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            leadingIcon = { Icon(Icons.Filled.Pin, contentDescription = null, tint = SaffronPrimary) },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = SaffronPrimary,
                                unfocusedBorderColor = PeachBorder,
                                focusedLabelColor = SaffronPrimary,
                                unfocusedLabelColor = TextBrown.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("prasad_receiver_pincode_input"),
                            shape = RoundedCornerShape(12.dp)
                        )

                        // Payment Lock & safety badge
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = SaffronSecondary,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "सुरक्षित पेमेंट गेटवे द्वारा १००% अभिमंत्रित शुद्धता",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                color = SaffronDark
                            )
                        }

                        // Submit Purchase Button
                        val isValid = receiverName.isNotBlank() && receiverPhone.isNotBlank() && deliveryAddress.isNotBlank() && pinCode.isNotBlank()

                        Button(
                            onClick = {
                                viewModel.bookPrasad {}
                            },
                            enabled = isValid && !isProcessing,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SaffronPrimary,
                                contentColor = Color.White,
                                disabledContainerColor = PeachBorder,
                                disabledContentColor = TextBrown.copy(alpha = 0.6f)
                            ),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("prasad_booking_pay_button")
                        ) {
                            if (isProcessing) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "पेमेंट प्रोसेसिंग प्रक्रिया जारी है...",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            } else {
                                Text(
                                    text = "ऑर्डर सुरक्षित करें • ₹$totalPrice",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // SUCCESS CONFIRMATION RECEIPT
            item {
                val invoiceId by viewModel.lastPrasadInvoiceId.collectAsState()
                val orderDate by viewModel.lastPrasadDate.collectAsState()

                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(4.dp, RoundedCornerShape(24.dp))
                        .border(1.dp, PeachBorder, RoundedCornerShape(24.dp))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        // Success Tick ring
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE8F5E9)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = "Success",
                                tint = Color(0xFF2E7D32),
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        Text(
                            text = "प्रसाद बुकिंग भुगतान सफल!",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2E7D32)
                            )
                        )
                        Text(
                            text = "बाबा श्याम आपके मनोरथ पूर्ण करें!",
                            style = MaterialTheme.typography.bodySmall,
                            color = SaffronDark,
                            modifier = Modifier.padding(top = 4.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // Receipt Details Table block
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MutedIvory,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, BorderDashedColor, RoundedCornerShape(12.dp))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReceiptRow(label = "ऑर्डर आईडी:", value = invoiceId)
                                ReceiptRow(label = "दिनांक/समय:", value = orderDate)
                                ReceiptRow(label = "प्रसाद श्रेणी:", value = activeOption.name)
                                ReceiptRow(label = "मात्रा (कुल):", value = "$prasadQuantity पैकेट")
                                ReceiptRow(label = "कुल राशि:", value = "₹$totalPrice")
                                ReceiptRow(label = "पहुंचने का पता:", value = "$deliveryAddress, पिन: $pinCode")
                                ReceiptRow(label = "प्राप्तकर्ता:", value = "$receiverName ($receiverPhone)")
                                ReceiptRow(
                                    label = "स्थिति (Status):",
                                    value = "बुक किया गया • कूरियर डिलीवरी प्रेषित",
                                    valueColor = Color(0xFF2E7D32)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Return or Order Again Actions bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    viewModel.resetPrasadBooking()
                                    viewModel.activePrasadSubTab.value = 2 // Go to history
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = SaffronPrimary
                                ),
                                border = borderStroke(1.dp, SaffronPrimary),
                                modifier = Modifier
                                    .weight(1.0f)
                                    .height(44.dp)
                                    .testTag("prasad_receipt_history_btn")
                            ) {
                                Text(
                                    text = "इतिहास देखें",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.resetPrasadBooking()
                                },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SaffronPrimary,
                                    contentColor = Color.White
                                ),
                                modifier = Modifier
                                    .weight(1.2f)
                                    .height(44.dp)
                                    .testTag("prasad_receipt_again_btn")
                            ) {
                                Text(
                                    text = "नया बुकिंग करें",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

// ======================= VIEW 3: PAST ORDERS HISTORY =======================
@Composable
fun BookingsHistoryView(viewModel: ShyamSevaViewModel) {
    val history by viewModel.bookmarkedPrasadOrders.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 8.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (history.isEmpty()) {
            item {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 80.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SaffronSecondary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = SaffronPrimary,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "कोई बुकिंग रिकॉर्ड उपलब्ध नहीं है",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = TextBrown
                    )
                    Text(
                        text = "आपके द्वारा बुक किया गया प्रसाद यहाँ प्रदर्शित होगा।",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextBrown.copy(alpha = 0.6f),
                        modifier = Modifier.padding(top = 4.dp),
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            item {
                Text(
                    text = "आपके प्रसाद बुकिंग रसीदें (Placed Orders)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextBrown,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            items(history) { record ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow(1.dp, RoundedCornerShape(16.dp))
                        .border(1.dp, PeachBorder, RoundedCornerShape(16.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = record.prasadName,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextBrown,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1.0f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFE8F5E9)
                            ) {
                                Text(
                                    text = "भुगतान सफल",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF2E7D32)
                                    ),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        Divider(color = SaffronSecondary.copy(alpha = 0.1f), thickness = 0.5.dp)
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = "आईडी: ${record.id}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextBrown.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "कुल भुगतान: ₹${record.totalAmount} (${record.quantity} पैकेट)",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                                    color = SaffronPrimary,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = record.date,
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.sp),
                                    color = TextBrown.copy(alpha = 0.5f)
                                )
                                Text(
                                    text = "वितरण: कूरियर डाक",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold),
                                    color = SaffronDark,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        // Delivery address expand block
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MutedIvory,
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(0.5.dp, BorderDashedColor, RoundedCornerShape(8.dp))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.LocalShipping,
                                    contentDescription = null,
                                    tint = SaffronPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "भेजा गया: ${record.receiverName} - ${record.deliveryAddress}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = TextBrown.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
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
    valueColor: Color = TextBrown
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = TextBrown.copy(alpha = 0.7f),
            modifier = Modifier.width(90.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            modifier = Modifier.weight(1.0f),
            textAlign = TextAlign.End
        )
    }
}

// Polyfill styling functions to match modern density and spacing
@Composable
fun borderStroke(width: androidx.compose.ui.unit.Dp, color: Color) =
    androidx.compose.foundation.BorderStroke(width, color)
