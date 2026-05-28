package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.theme.*
import com.example.viewmodel.ShyamSevaViewModel
import com.example.ui.screens.DarshanScreen
import com.example.ui.screens.BhajanScreen
import com.example.ui.screens.MemberScreen
import com.example.ui.screens.DonationScreen
import com.example.ui.screens.TempleAndPrasadScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                val viewModel: ShyamSevaViewModel = viewModel()
                MainDashboardScreen(viewModel)
            }
        }
    }
}

@Composable
fun MainDashboardScreen(viewModel: ShyamSevaViewModel) {
    val activeTab by viewModel.activeTab.collectAsState()
    val isPlaying by viewModel.isPlaying.collectAsState()
    val currentBhajanIndex by viewModel.currentBhajanIndex.collectAsState()
    val currentBhajan = viewModel.bhajans[currentBhajanIndex]

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            Column {
                // --- PERSISTENT FLOATING MINI PLAYER ---
                // Only visible when playing a Bhajans track and NOT currently on the Bhajan track list tab itself
                AnimatedVisibility(
                    visible = activeTab != 1,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Surface(
                        onClick = { viewModel.activeTab.value = 1 }, // Navigate back to list on click
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(8.dp, RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .border(1.dp, SaffronPrimary.copy(alpha = 0.15f), RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                            .testTag("persistent_mini_player"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1.0f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                // Music Disk indicator
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(SaffronPrimary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.MusicNote,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentBhajan.title,
                                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                        color = TextBrown,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "स्वर: ${currentBhajan.singer}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                        color = SaffronDark
                                    )
                                }
                            }

                            // Small Play/Pause actions
                            IconButton(
                                onClick = { viewModel.togglePlayPause() },
                                modifier = Modifier.testTag("mini_play_pause_button")
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Filled.PauseCircleFilled else Icons.Filled.PlayCircleFilled,
                                    contentDescription = "Play/Pause",
                                    tint = SaffronPrimary,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                    }
                }

                // --- MODERN M3 BOTTOM NAVIGATION BAR ---
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp,
                    modifier = Modifier.windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBarItem(
                        selected = activeTab == 0,
                        onClick = { viewModel.activeTab.value = 0 },
                        icon = { Icon(Icons.Filled.Visibility, contentDescription = "Live Darshan") },
                        label = { Text("लाइव दर्शन", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SaffronPrimary,
                            selectedTextColor = SaffronPrimary,
                            indicatorColor = SaffronPrimary.copy(alpha = 0.15f),
                            unselectedTextColor = TextBrown.copy(alpha = 0.7f),
                            unselectedIconColor = TextBrown.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("tab_darshan")
                    )

                    NavigationBarItem(
                        selected = activeTab == 1,
                        onClick = { viewModel.activeTab.value = 1 },
                        icon = { Icon(Icons.Filled.MusicNote, contentDescription = "Online Bhajans") },
                        label = { Text("भजन रस", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SaffronPrimary,
                            selectedTextColor = SaffronPrimary,
                            indicatorColor = SaffronPrimary.copy(alpha = 0.15f),
                            unselectedTextColor = TextBrown.copy(alpha = 0.7f),
                            unselectedIconColor = TextBrown.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("tab_bhajan")
                    )

                    NavigationBarItem(
                        selected = activeTab == 4,
                        onClick = { viewModel.activeTab.value = 4 },
                        icon = { Icon(Icons.Filled.Storefront, contentDescription = "Temple and Prasad") },
                        label = { Text("मंदिर व प्रसाद", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SaffronPrimary,
                            selectedTextColor = SaffronPrimary,
                            indicatorColor = SaffronPrimary.copy(alpha = 0.15f),
                            unselectedTextColor = TextBrown.copy(alpha = 0.7f),
                            unselectedIconColor = TextBrown.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("tab_temple_prasad")
                    )

                    NavigationBarItem(
                        selected = activeTab == 2,
                        onClick = { viewModel.activeTab.value = 2 },
                        icon = { Icon(Icons.Filled.Badge, contentDescription = "Membership") },
                        label = { Text("सदस्यता", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SaffronPrimary,
                            selectedTextColor = SaffronPrimary,
                            indicatorColor = SaffronPrimary.copy(alpha = 0.15f),
                            unselectedTextColor = TextBrown.copy(alpha = 0.7f),
                            unselectedIconColor = TextBrown.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("tab_member")
                    )

                    NavigationBarItem(
                        selected = activeTab == 3,
                        onClick = { viewModel.activeTab.value = 3 },
                        icon = { Icon(Icons.Filled.VolunteerActivism, contentDescription = "Donation") },
                        label = { Text("दान सेवा", style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = SaffronPrimary,
                            selectedTextColor = SaffronPrimary,
                            indicatorColor = SaffronPrimary.copy(alpha = 0.15f),
                            unselectedTextColor = TextBrown.copy(alpha = 0.7f),
                            unselectedIconColor = TextBrown.copy(alpha = 0.7f)
                        ),
                        modifier = Modifier.testTag("tab_donation")
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            // --- TOP SEVA SAMITI SPIRITUAL HEADER ---
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(4.dp, RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(SaffronPrimary, SaffronPrimary.copy(alpha = 0.9f))
                        ),
                        RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "बाबा श्याम सेवा समिति",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                letterSpacing = 0.5.sp
                            )
                        )
                        Text(
                            text = "हारे के सहारे बाबा श्याम हमारे",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.9f),
                                fontWeight = FontWeight.Medium
                            )
                        )
                    }
                }

                // Profile status indicator matching the "👤" round avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Person,
                        contentDescription = "Profile",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            // --- ANIMATED SCREEN CONTENTS ---
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding()) // adjust bottom manually to not overlap BottomNav
            ) {
                when (activeTab) {
                    0 -> DarshanScreen(viewModel = viewModel)
                    1 -> BhajanScreen(viewModel = viewModel)
                    2 -> MemberScreen(viewModel = viewModel)
                    3 -> DonationScreen(viewModel = viewModel)
                    4 -> TempleAndPrasadScreen(viewModel = viewModel)
                }
            }
        }
    }
}
