package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.ShyamSevaViewModel
import kotlinx.coroutines.delay

@Composable
fun DarshanScreen(
    viewModel: ShyamSevaViewModel,
    modifier: Modifier = Modifier
) {
    val selectedCamera by viewModel.selectedCamera.collectAsState()
    val devoteeCount by viewModel.simulatedDevoteeCount.collectAsState()
    val isPlayingBhajan by viewModel.isPlaying.collectAsState()

    var isBellRinging by remember { mutableStateOf(false) }
    val bellRotation by animateFloatAsState(
        targetValue = if (isBellRinging) 15f else 0f,
        animationSpec = repeatable(
            iterations = 4,
            animation = tween(150, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        finishedListener = { isBellRinging = false }
    )

    var activeTickerMsg by remember { mutableStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(5000)
            activeTickerMsg = (activeTickerMsg + 1) % viewModel.simulatedAnnouncements.size
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. SPIRITUAL HEADER & TICKER ---
        item {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageOf = Icons.Filled.Campaign,
                        contentDescription = "Announcement",
                        tint = SaffronPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = viewModel.simulatedAnnouncements[activeTickerMsg],
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = TextBrown,
                            fontWeight = FontWeight.Medium
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1.0f)
                    )
                }
            }
        }

        // --- 2. LIVE VIDEO STREAM STREAM CONTAINER ---
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, SpiritualGold, RoundedCornerShape(24.dp))
                    .background(Color.Black)
            ) {
                // Top header of stream frame
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(SaffronDark, Color.Black)
                            )
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color.Red)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIVE • $selectedCamera",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Red.copy(alpha = 0.8f),
                            modifier = Modifier.padding(2.dp)
                        ) {
                            Text(
                                text = "लाइव दर्शन",
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }

                // Main visual "video feed" container with Custom Painted Altar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFFFF9800).copy(alpha = 0.6f),
                                    Color(0xFF210D04)
                                )
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    // Custom peacock feather and temple halo decoration
                    LiveDarshanCanvas()

                    // Glowing floating text
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 20.dp)
                    ) {
                        Text(
                            text = "ॐ श्री खाटू श्याम देवाय नमः",
                            style = MaterialTheme.typography.titleMedium.copy(
                                color = SpiritualGold,
                                fontWeight = FontWeight.Bold,
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black,
                                    offset = Offset(2f, 2f),
                                    blurRadius = 8f
                                )
                            ),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "|| हारे का सहारा बाबा श्याम हमारा ||",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = TextLight,
                                fontWeight = FontWeight.Light,
                                shadow = androidx.compose.ui.graphics.Shadow(
                                    color = Color.Black,
                                    offset = Offset(1f, 1f),
                                    blurRadius = 4f
                                )
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Simulated devotee count label
                    Surface(
                        color = Color.Black.copy(alpha = 0.6f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageOf = Icons.Filled.Visibility,
                                contentDescription = "Viewers",
                                tint = Color.Green,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "$devoteeCount श्रद्धालु",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }

                // Controls: Bottom bar of video frame
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF150B04))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "आरती समय: सायं ७:०० बजे",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = TextLight.copy(alpha = 0.8f)
                        )
                    )

                    // Bell trigger to ring
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .testTag("bell_button")
                            .clickable { isBellRinging = true }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageOf = Icons.Filled.NotificationsActive,
                            contentDescription = "Bell Prayer",
                            tint = SpiritualGold,
                            modifier = Modifier
                                .size(24.dp)
                                .rotate(bellRotation)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "घंटी बजाएं (Pranaam)",
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = SpiritualGold,
                                fontWeight = FontWeight.Bold
                            )
                        )
                    }
                }
            }
        }

        // --- 3. CAMERA SWITCH SELECTIONS ---
        item {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "कैमरा एंगल बदलें (Change Camera View)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = TextBrown,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    viewModel.darshanCameras.forEach { camera ->
                        val isSelected = selectedCamera == camera
                        val displayName = camera.substringBefore(" ")

                        Button(
                            onClick = { viewModel.selectedCamera.value = camera },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isSelected) SaffronPrimary else MaterialTheme.colorScheme.surface,
                                contentColor = if (isSelected) Color.White else TextBrown
                            ),
                            shape = RoundedCornerShape(12.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
                            modifier = Modifier
                                .weight(1.0f)
                                .testTag("camera_${displayName.lowercase()}_button"),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = displayName,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        // --- 4. DEVOTIONAL SERVICES (DONATION & VOLUNTEERING GRID) ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(2.dp, RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(
                        text = "श्री श्याम सेवा समिति मुख्य कार्य",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = TextBrown,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SevaQuickCard(
                            title = "पंजीकरण",
                            subtitle = "आईडी कार्ड डाउनलोड",
                            icon = Icons.Filled.CardMembership,
                            color = SaffronPrimary,
                            modifier = Modifier
                                .weight(1.0f)
                                .clickable { viewModel.activeTab.value = 2 }
                        )

                        SevaQuickCard(
                            title = "ऑनलाइन दान",
                            subtitle = "समिति सहयोग",
                            icon = Icons.Filled.VolunteerActivism,
                            color = MarigoldYellow,
                            modifier = Modifier
                                .weight(1.0f)
                                .clickable { viewModel.activeTab.value = 3 }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun LiveDarshanCanvas() {
    val infiniteTransition = rememberInfiniteTransition(label = "halo")
    val glowingRadius by infiniteTransition.animateFloat(
        initialValue = 70.dp.value,
        targetValue = 90.dp.value,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "halo_pulsing"
    )

    Canvas(
        modifier = Modifier
            .size(240.dp)
            .padding(16.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2 - 10)

        // Draw Golden Divine Halo Arc
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    Color(0xFFFFF176).copy(alpha = 0.4f),
                    Color(0xFFFFB300).copy(alpha = 0.1f),
                    Color.Transparent
                )
            ),
            radius = glowingRadius * 1.5f,
            center = center
        )

        // Draw Aureole ring
        drawCircle(
            color = SpiritualGold,
            radius = glowingRadius,
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )

        // Draw peacock feather (मोरपंख) inside center
        // Core stem
        val stemStart = Offset(center.x, center.y + 40)
        val stemEnd = Offset(center.x + 30, center.y + 110)
        drawLine(
            color = Color(0xFF4CAF50),
            start = stemStart,
            end = stemEnd,
            strokeWidth = 3.dp.toPx(),
            cap = StrokeCap.Round
        )

        // Outer green feather zone
        drawOval(
            color = Color(0xFF2E7D32),
            topLeft = Offset(center.x - 35, center.y - 50),
            size = Size(70f, 100f)
        )

        // Middle gold layer
        drawOval(
            color = SpiritualGold,
            topLeft = Offset(center.x - 22, center.y - 42),
            size = Size(44f, 75f)
        )

        // Inner blue eye
        drawOval(
            color = Color(0xFF1565C0),
            topLeft = Offset(center.x - 14, center.y - 34),
            size = Size(28f, 55f)
        )

        // Core bright purple/cyan spot
        drawCircle(
            color = Color(0xFF00E5FF),
            radius = 10f,
            center = Offset(center.x, center.y - 10)
        )
    }
}

@Composable
fun SevaQuickCard(
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = color.copy(alpha = 0.12f),
        modifier = modifier
            .border(1.dp, color.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(color),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = TextBrown,
                    fontWeight = FontWeight.Bold
                ),
                maxLines = 1
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = TextBrown.copy(alpha = 0.7f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Basic polyfill wrapper for the lack of dynamic custom helper
@Composable
fun Icon(
    imageOf: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current
) {
    Icon(
        imageVector = imageOf,
        contentDescription = contentDescription,
        modifier = modifier,
        tint = tint
    )
}
