package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.viewmodel.Bhajan
import com.example.viewmodel.ShyamSevaViewModel

@Composable
fun BhajanScreen(
    viewModel: ShyamSevaViewModel,
    modifier: Modifier = Modifier
) {
    val currentBhajanIndex by viewModel.currentBhajanIndex.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val playbackProgress by viewModel.playbackProgress.collectAsState()

    val currentBhajan = viewModel.bhajans[currentBhajanIndex]

    // Spinning animation for the Spiritual Lotus Mandala
    val infiniteTransition = rememberInfiniteTransition(label = "spinner")
    val spinAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val activeSpinAngle = if (isPlaying) spinAngle else 0f

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 90.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- 1. PLAYER COMPONENT CARD ---
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(24.dp))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "श्याम संकीर्तन रसगंगा",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = SaffronPrimary,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )

                    // Rotating Lotus/Sudarshan Chakra Wheel representation
                    Box(
                        modifier = Modifier
                            .size(160.dp)
                            .shadow(8.dp, CircleShape)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(MaterialTheme.colorScheme.primaryContainer, Color.White)
                                )
                            )
                            .border(3.dp, SpiritualGold, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        RotatingMandalaCanvas(angle = activeSpinAngle)

                        // Center glowing feather of shyam
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(SaffronPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageOf = Icons.Filled.MusicNote,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Track Info
                    Text(
                        text = currentBhajan.title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Bold,
                            color = TextBrown
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "स्वर: ${currentBhajan.singer}",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = SaffronDark,
                            fontWeight = FontWeight.Medium
                        ),
                        modifier = Modifier.padding(top = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Seekbar Slider Simulation
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = calculateTimeText(playbackProgress, 280),
                            style = MaterialTheme.typography.labelSmall.copy(color = TextBrown)
                        )

                        Slider(
                            value = playbackProgress,
                            onValueChange = { viewModel.playbackProgress.value = it },
                            modifier = Modifier
                                .weight(1.0f)
                                .padding(horizontal = 8.dp)
                                .testTag("bhajan_seekbar"),
                            colors = SliderDefaults.colors(
                                thumbColor = SaffronPrimary,
                                activeTrackColor = SaffronPrimary,
                                inactiveTrackColor = SaffronSecondary.copy(alpha = 0.24f)
                            )
                        )

                        Text(
                            text = currentBhajan.durationText,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextBrown)
                        )
                    }

                    // Audio Playback Controls
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.prevBhajan() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("prev_bhajan_button")
                        ) {
                            Icon(
                                imageOf = Icons.Filled.SkipPrevious,
                                contentDescription = "Previous Track",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        FloatingActionButton(
                            onClick = { viewModel.togglePlayPause() },
                            shape = CircleShape,
                            containerColor = SaffronPrimary,
                            contentColor = Color.White,
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(2.dp, CircleShape)
                                .testTag("play_pause_button")
                        ) {
                            Icon(
                                imageOf = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                contentDescription = "Play or Pause",
                                tint = Color.White,
                                modifier = Modifier.size(36.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(16.dp))

                        IconButton(
                            onClick = { viewModel.nextBhajan() },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("next_bhajan_button")
                        ) {
                            Icon(
                                imageOf = Icons.Filled.SkipNext,
                                contentDescription = "Next Track",
                                tint = SaffronPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                }
            }
        }

        // --- 2. BHAJAN TRACK PLAYLIST ---
        item {
            Text(
                text = "ऑनलाइन भजनों की सूची (Bhajan Playlist)",
                style = MaterialTheme.typography.titleMedium.copy(
                    color = TextBrown,
                    fontWeight = FontWeight.Bold
                ),
                modifier = Modifier.padding(bottom = 4.dp)
            )
        }

        itemsIndexed(viewModel.bhajans) { index, bhajan ->
            val isCurrent = currentBhajanIndex == index

            Surface(
                onClick = { viewModel.playBhajan(index) },
                shape = RoundedCornerShape(16.dp),
                color = if (isCurrent) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("bhajan_item_$index")
                    .border(
                        width = 1.dp,
                        color = if (isCurrent) SaffronPrimary else MaterialTheme.colorScheme.outline.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(16.dp)
                    )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(
                                if (isCurrent) SaffronPrimary else SaffronSecondary.copy(alpha = 0.15f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageOf = if (isCurrent && isPlaying) Icons.Filled.VolumeUp else Icons.Filled.PlayArrow,
                            contentDescription = null,
                            tint = if (isCurrent) Color.White else SaffronPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column(
                        modifier = Modifier.weight(1.0f)
                    ) {
                        Text(
                            text = bhajan.title,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isCurrent) SaffronPrimary else TextBrown
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = bhajan.singer,
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = TextBrown.copy(alpha = 0.7f)
                            )
                        )
                    }

                    Text(
                        text = bhajan.durationText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = TextBrown,
                            fontWeight = FontWeight.Medium
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun RotatingMandalaCanvas(angle: Float) {
    Canvas(
        modifier = Modifier
            .fillMaxSize()
            .rotate(angle)
            .padding(12.dp)
    ) {
        val center = Offset(size.width / 2, size.height / 2)
        val outerRadius = size.width / 2

        // Draw concentric circular ripples
        drawCircle(
            color = SaffronPrimary.copy(alpha = 0.15f),
            radius = outerRadius,
            center = center,
            style = Stroke(width = 1.dp.toPx())
        )
        drawCircle(
            color = SaffronSecondary.copy(alpha = 0.25f),
            radius = outerRadius - 15.dp.toPx(),
            center = center,
            style = Stroke(width = 1.5.dp.toPx())
        )

        // Draw elegant radiating lotus petals/rays
        val petalCount = 8
        for (i in 0 until petalCount) {
            val rotAngle = i * (360f / petalCount)
            val radAngle = Math.toRadians(rotAngle.toDouble())
            
            val outerPointX = center.x + (outerRadius - 10.dp.toPx()) * Math.cos(radAngle).toFloat()
            val outerPointY = center.y + (outerRadius - 10.dp.toPx()) * Math.sin(radAngle).toFloat()

            // Draw a beautiful golden petal ring loop
            drawCircle(
                color = MarigoldYellow.copy(alpha = 0.6f),
                radius = 12.dp.toPx(),
                center = Offset(outerPointX, outerPointY),
                style = Stroke(width = 2.dp.toPx())
            )

            // Draw inner connected guide lines
            drawLine(
                color = SpiritualGold.copy(alpha = 0.5f),
                start = center,
                end = Offset(outerPointX, outerPointY),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}

private fun calculateTimeText(progress: Float, totalSeconds: Int): String {
    val elapsed = (progress * totalSeconds).toInt().coerceIn(0, totalSeconds)
    val minutes = elapsed / 60
    val seconds = elapsed % 60
    return String.format("%02d:%02d", minutes, seconds)
}
