package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import kotlinx.coroutines.delay
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.ui.layout.*
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.entity.BuildQueueItem
import com.example.data.local.entity.FarmTarget
import com.example.data.local.entity.LogEvent
import com.example.ui.theme.*
import com.example.ui.viewmodel.TWViewModel
import java.text.SimpleDateFormat
import java.util.*
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.layout.ContentScale
import com.example.R

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TWMainScreen(
    viewModel: TWViewModel,
    modifier: Modifier = Modifier
) {
    // Collect states with lifecycle-awareness
    val targets by viewModel.allTargets.collectAsStateWithLifecycle()
    val queue by viewModel.buildQueue.collectAsStateWithLifecycle()
    val logs by viewModel.recentLogs.collectAsStateWithLifecycle()

    val villageName by viewModel.villageName.collectAsStateWithLifecycle()
    val wood by viewModel.wood.collectAsStateWithLifecycle()
    val clay by viewModel.clay.collectAsStateWithLifecycle()
    val iron by viewModel.iron.collectAsStateWithLifecycle()

    val woodProd by viewModel.woodProd.collectAsStateWithLifecycle()
    val clayProd by viewModel.clayProd.collectAsStateWithLifecycle()
    val ironProd by viewModel.ironProd.collectAsStateWithLifecycle()

    val spears by viewModel.spears.collectAsStateWithLifecycle()
    val swords by viewModel.swords.collectAsStateWithLifecycle()
    val lightCav by viewModel.lightCav.collectAsStateWithLifecycle()

    val isFarmActive by viewModel.isFarmBotActive.collectAsStateWithLifecycle()
    val isBuildActive by viewModel.isBuildBotActive.collectAsStateWithLifecycle()
    val isRecruitActive by viewModel.isRecruitBotActive.collectAsStateWithLifecycle()

    val simSpeed by viewModel.simSpeed.collectAsStateWithLifecycle()

    val autoBuildStrategy by viewModel.autoBuildStrategy.collectAsStateWithLifecycle()
    val autoBuildInfinite by viewModel.autoBuildInfinite.collectAsStateWithLifecycle()

    val totalFarms by viewModel.totalFarmsSent.collectAsStateWithLifecycle()
    val totalLootWood by viewModel.totalLootedWood.collectAsStateWithLifecycle()
    val totalLootClay by viewModel.totalLootedClay.collectAsStateWithLifecycle()
    val totalLootIron by viewModel.totalLootedIron.collectAsStateWithLifecycle()

    val loggedInUser by viewModel.loggedInUser.collectAsStateWithLifecycle()
    val loggedInWorld by viewModel.loggedInWorld.collectAsStateWithLifecycle()

    var activeTab by remember { mutableIntStateOf(0) }
    var showEditNameDialog by remember { mutableStateOf(false) }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFFEF7FF))
            .statusBarsPadding(),
        topBar = {}
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Elegant Header Section from the Clean Minimalism Design
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Tribal Master",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif,
                        color = Color(0xFF1D1B20),
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = "${loggedInUser ?: "Membro"} • ${loggedInWorld ?: "Mundo"}",
                        fontSize = 13.sp,
                        color = Color(0xFF6750A4),
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = { viewModel.addManualResources() },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("emergency_resources_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Adicionar Recursos Emergenciais",
                            tint = Color(0xFF6750A4),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    IconButton(
                        onClick = { viewModel.logout() },
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("logout_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Sair da Conta",
                            tint = Color(0xFFB3261E),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(50))
                            .background(Color(0xFFEADDFF)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🛡️", fontSize = 18.sp)
                    }
                }
            }

            // Custom high-quality Tribal Wars banner image
            Card(
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(95.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_tw_banner_1781482849343),
                        contentDescription = "Tribal Wars de fundo",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.35f))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Aldeia Fortificada",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp
                            )
                            Text(
                                text = "Acelerador, saques e obras em tempo real.",
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            )
                        }
                        Text("🏰", fontSize = 28.sp)
                    }
                }
            }

            // Visually gorgeous Status Card matching design HTML
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFE8DEF8)),
                shape = RoundedCornerShape(28.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Current Village",
                            color = Color(0xFF1D192B),
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color(0xFF1D1B20))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isFarmActive || isBuildActive || isRecruitActive) "RUNNING" else "STANDBY",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = villageName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 24.sp,
                                fontFamily = FontFamily.SansSerif,
                                color = Color(0xFF1D192B)
                            )
                            Text(
                                text = "(452|561) K45 • Status Operativo",
                                color = Color(0xFF49454F).copy(alpha = 0.8f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                        IconButton(
                            onClick = { showEditNameDialog = true },
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("edit_village_name_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Editar Nome",
                                modifier = Modifier.size(18.dp),
                                tint = Color(0xFF1D192B)
                            )
                        }
                    }

                    // Resource display cards (Grid representation inside status card)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ResourceItem(
                            label = "WOOD",
                            amount = wood.toInt(),
                            prodRate = woodProd,
                            labelColor = Color(0xFF49454F),
                            modifier = Modifier.weight(1f)
                        )
                        ResourceItem(
                            label = "CLAY",
                            amount = clay.toInt(),
                            prodRate = clayProd,
                            labelColor = Color(0xFF49454F),
                            modifier = Modifier.weight(1f)
                        )
                        ResourceItem(
                            label = "IRON",
                            amount = iron.toInt(),
                            prodRate = ironProd,
                            labelColor = Color(0xFF49454F),
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Troops counter box inside status card
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Color.White.copy(alpha = 0.4f),
                                RoundedCornerShape(12.dp)
                            )
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TroopCounter(icon = "⚔️", label = "Lanceiros", count = spears)
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color(0xFF1D192B).copy(alpha = 0.15f))
                                .align(Alignment.CenterVertically)
                        )
                        TroopCounter(icon = "🛡️", label = "Espadas", count = swords)
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(24.dp)
                                .background(Color(0xFF1D192B).copy(alpha = 0.15f))
                                .align(Alignment.CenterVertically)
                        )
                        TroopCounter(icon = "🐎", label = "Cav. Leve", count = lightCav)
                    }
                }
            }

            // Global Bot Automation Switches in Column
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "ACTIVE MODULES",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF49454F),
                    letterSpacing = 1.sp,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                )

                BotSwitch(
                    title = "Farm / Saques",
                    isActive = isFarmActive,
                    testTag = "farm_bot_switch",
                    onToggle = { viewModel.toggleFarmBot(it) }
                )
                BotSwitch(
                    title = "Construções",
                    isActive = isBuildActive,
                    testTag = "build_bot_switch",
                    onToggle = { viewModel.toggleBuildBot(it) }
                )
                BotSwitch(
                    title = "Tropas Auto",
                    isActive = isRecruitActive,
                    testTag = "recruit_bot_switch",
                    onToggle = { viewModel.toggleRecruitBot(it) }
                )
            }

            // Speed selector matching the clean minimalist theme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Sim. Speed:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF49454F)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(1, 5, 25, 100).forEach { speed ->
                        Button(
                            onClick = { viewModel.setSimSpeed(speed) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (simSpeed == speed) Color(0xFF6750A4) else Color(0xFFE7E0EC),
                                contentColor = if (simSpeed == speed) Color.White else Color(0xFF49454F)
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 2.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .height(28.dp)
                                .testTag("speed_btn_$speed")
                        ) {
                            Text(text = "${speed}x", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Subsection Tabs Selection with clean minimalist styling
            TabRow(
                selectedTabIndex = activeTab,
                containerColor = Color(0xFFF3EDF7),
                contentColor = Color(0xFF1D1B20),
                indicator = {}, // Hide default line indicator to favor custom active pill backgrounds
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .border(1.dp, Color(0xFFCAC4D0), RoundedCornerShape(16.dp))
            ) {
                listOf(
                    Triple(0, "Logs", Icons.Default.Info),
                    Triple(1, "Alvos", Icons.Default.PlayArrow),
                    Triple(2, "Obras", Icons.Default.Build),
                    Triple(3, "Coord.", Icons.Default.Notifications)
                ).forEach { (index, title, icon) ->
                    val isSelected = activeTab == index
                    Tab(
                        selected = isSelected,
                        onClick = { activeTab = index },
                        modifier = Modifier.testTag(
                            when(index) {
                                0 -> "tab_logs"
                                1 -> "tab_farm"
                                2 -> "tab_build"
                                else -> "tab_agenda"
                            }
                        ),
                        text = {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(vertical = 4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(if (isSelected) Color(0xFFE8DEF8) else Color.Transparent)
                                        .padding(horizontal = 14.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = title,
                                        modifier = Modifier.size(16.dp),
                                        tint = if (isSelected) Color(0xFF21005D) else Color(0xFF1D1B20).copy(alpha = 0.6f)
                                    )
                                }
                                Text(
                                    text = title,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color(0xFF1D1B20) else Color(0xFF1D1B20).copy(alpha = 0.6f)
                                )
                            }
                        }
                    )
                }
            }

            // Tab Content Box
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (activeTab) {
                    0 -> LogTabContent(
                        logs = logs,
                        onClearLogs = { viewModel.clearAllLogs() },
                        totalFarms = totalFarms,
                        tWood = totalLootWood,
                        tClay = totalLootClay,
                        tIron = totalLootIron
                    )
                    1 -> FarmTabContent(
                        targets = targets,
                        onAddTarget = { name, x, y, temp -> viewModel.addFarmTarget(name, x, y, temp) },
                        onToggle = { id, enabled -> viewModel.toggleTarget(id, enabled) },
                        onDelete = { id -> viewModel.deleteTarget(id) }
                    )
                    2 -> BuildTabContent(
                        queue = queue,
                        onAddBuild = { type, level -> viewModel.addBuildingToQueue(type, level) },
                        onDelete = { id -> viewModel.deleteQueueItem(id) },
                        autoBuildStrategy = autoBuildStrategy,
                        autoBuildInfinite = autoBuildInfinite,
                        onStrategyChange = { viewModel.setAutoBuildStrategy(it) },
                        onInfiniteChange = { viewModel.setAutoBuildInfinite(it) },
                        isBuildActive = isBuildActive,
                        onToggleBuildBot = { viewModel.toggleBuildBot(it) }
                    )
                    3 -> CoordinatorTabContent()
                }
            }
        }
    }

    // Edit Name Dialog
    if (showEditNameDialog) {
        var tempName by remember { mutableStateOf(villageName) }
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Nome da Aldeia", fontFamily = FontFamily.Serif, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = tempName,
                    onValueChange = { tempName = it },
                    label = { Text("Nome e Coordenadas") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("village_name_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.setVillageName(tempName)
                        showEditNameDialog = false
                    },
                    modifier = Modifier.testTag("save_village_name_btn")
                ) {
                    Text("Salvar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}

// Subcomponents helper methods

@Composable
fun ResourceItem(
    label: String,
    amount: Int,
    prodRate: Double,
    labelColor: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(Color.White.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(10.dp)
    ) {
        Column {
            Text(
                text = label,
                fontSize = 10.sp,
                color = labelColor,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )
            Text(
                text = String.format("%,d", amount),
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF1D1B20)
            )
            Text(
                text = "+${prodRate.toInt()}/s",
                fontSize = 9.sp,
                color = Color(0xFF6750A4),
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TroopCounter(
    icon: String,
    label: String,
    count: Int
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(Color.White.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Text(text = icon, fontSize = 14.sp)
        }
        Column {
            Text(
                text = String.format("%,d", count),
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1D192B)
            )
            Text(
                text = label,
                fontSize = 9.sp,
                fontWeight = FontWeight.Medium,
                color = Color(0xFF49454F).copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun BotSwitch(
    title: String,
    isActive: Boolean,
    testTag: String,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val emoji = when {
        title.contains("Farm") -> "🚜"
        title.contains("Constru") -> "🏰"
        else -> "🏹"
    }

    val bg = if (isActive) Color(0xFFF3EDF7) else Color(0xFFFFFFFF)

    Box(
        modifier = modifier
            .border(
                width = 1.dp,
                color = Color(0xFFCAC4D0),
                shape = RoundedCornerShape(16.dp)
            )
            .clip(RoundedCornerShape(16.dp))
            .background(bg)
            .clickable { onToggle(!isActive) }
            .padding(14.dp)
            .testTag(testTag)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isActive) Color(0xFFD0BCFF) else Color(0xFFE7E0EC)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = emoji, fontSize = 20.sp)
                }
                Column {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF1D1B20)
                    )
                    Text(
                        text = if (isActive) "Running" else "Idle • Standby",
                        fontSize = 10.sp,
                        color = Color(0xFF49454F),
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Minimalist Switch pill representation from HTML
            Box(
                modifier = Modifier
                    .width(42.dp)
                    .height(22.dp)
                    .clip(RoundedCornerShape(50))
                    .background(if (isActive) Color(0xFF6750A4) else Color(0xFF938F99)),
                contentAlignment = if (isActive) Alignment.CenterEnd else Alignment.CenterStart
            ) {
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .size(14.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White)
                )
            }
        }
    }
}

// TAB 1: Live Terminal log with Statistics
@Composable
fun LogTabContent(
    logs: List<LogEvent>,
    onClearLogs: () -> Unit,
    totalFarms: Int,
    tWood: Int,
    tClay: Int,
    tIron: Int
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Statistics overview card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Atividade Geral", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text("Total Farms: $totalFarms saques simulados", fontSize = 12.sp, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Saqueado", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    Text("🪵 $tWood | 🧱 $tClay | 🪨 $tIron", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // scrolling logs terminal console look
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.onBackground.copy(alpha = 0.05f))
                .border(1.dp, MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .padding(8.dp)
        ) {
            if (logs.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        text = "Nenhum log operacional ainda.\nAtive os bots acima para iniciar a simulação.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                        lineHeight = 18.sp,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = false
                ) {
                    items(logs) { log ->
                        val timeStr = remember(log.timestamp) {
                            SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(log.timestamp))
                        }
                        val tagColor = when (log.tag) {
                            "FarmBot" -> TwSecondary
                            "BuildBot" -> TwPrimary
                            "RecruitBot" -> TwSuccess
                            else -> TwIron
                        }
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "[$timeStr]",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                                )
                                Text(
                                    text = "[${log.tag}]",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = tagColor
                                )
                                Text(
                                    text = log.message,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                            }
                            if (log.detail.isNotBlank()) {
                                Text(
                                    text = "   └── ${log.detail}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                                    modifier = Modifier.padding(start = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(
            onClick = onClearLogs,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(8.dp),
            contentPadding = PaddingValues(vertical = 8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("clear_logs_btn")
        ) {
            Text("Limpar Terminal", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}

// TAB 2: Farm Config (targets database)
@Composable
fun FarmTabContent(
    targets: List<FarmTarget>,
    onAddTarget: (String, Int, Int, String) -> Unit,
    onToggle: (Int, Boolean) -> Unit,
    onDelete: (Int) -> Unit
) {
    var nameField by remember { mutableStateOf("") }
    var xField by remember { mutableStateOf("") }
    var yField by remember { mutableStateOf("") }
    var selectedTemplate by remember { mutableStateOf("A") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Quick input builder
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(8.dp)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Adicionar Novo Alvo de Saque (Coordenada)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = nameField,
                        onValueChange = { nameField = it },
                        placeholder = { Text("Aldeia Bárbara", fontSize = 12.sp) },
                        label = { Text("Nome", fontSize = 10.sp) },
                        modifier = Modifier
                            .weight(2f)
                            .height(52.dp)
                            .testTag("farm_name_input"),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = xField,
                        onValueChange = { if (it.length <= 3) xField = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("X", fontSize = 12.sp) },
                        label = { Text("X", fontSize = 10.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("farm_x_input"),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )

                    OutlinedTextField(
                        value = yField,
                        onValueChange = { if (it.length <= 3) yField = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        placeholder = { Text("Y", fontSize = 12.sp) },
                        label = { Text("Y", fontSize = 10.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("farm_y_input"),
                        textStyle = TextStyle(fontSize = 12.sp)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Template:", fontSize = 11.sp, fontWeight = FontWeight.Medium)
                        listOf("A", "B").forEach { t ->
                            FilterChip(
                                selected = selectedTemplate == t,
                                onClick = { selectedTemplate = t },
                                label = { Text(t, fontSize = 10.sp) },
                                modifier = Modifier.height(28.dp)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val x = xField.toIntOrNull() ?: 500
                            val y = yField.toIntOrNull() ?: 500
                            onAddTarget(nameField, x, y, selectedTemplate)
                            nameField = ""
                            xField = ""
                            yField = ""
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(6.dp),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 2.dp),
                        modifier = Modifier
                            .height(30.dp)
                            .testTag("add_target_btn")
                    ) {
                        Text("Salvar Alvo", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Targets list
        if (targets.isEmpty()) {
            Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text("Nenhum alvo configurado. Adicione acima!", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(targets) { target ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1.5f)) {
                                Text(
                                    text = target.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onBackground
                                )
                                Text(
                                    text = "Coordenadas: (${target.x}|${target.y}) • Distância: ${target.distance} campos",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "Enviados: ${target.lootsCount} • Último saque: 🪵 ${target.lastLootWood} 🧱 ${target.lastLootClay}",
                                    fontSize = 10.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                )
                            }

                            Row(
                                modifier = Modifier.weight(1f),
                                horizontalArrangement = Arrangement.End,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                FilterChip(
                                    selected = target.isEnabled,
                                    onClick = { onToggle(target.id, !target.isEnabled) },
                                    label = { Text(if (target.isEnabled) "Simulando" else "Pausado", fontSize = 9.sp) },
                                    modifier = Modifier.height(26.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { onDelete(target.id) },
                                    modifier = Modifier.size(28.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Deletar",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(16.dp)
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

// TAB 3: Build Queue (Headquarters automatic optimizer)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BuildTabContent(
    queue: List<BuildQueueItem>,
    onAddBuild: (String, Int) -> Unit,
    onDelete: (Int) -> Unit,
    autoBuildStrategy: String,
    autoBuildInfinite: Boolean,
    onStrategyChange: (String) -> Unit,
    onInfiniteChange: (Boolean) -> Unit,
    isBuildActive: Boolean,
    onToggleBuildBot: (Boolean) -> Unit
) {
    var selectedType by remember { mutableStateOf("wood") }
    var levelField by remember { mutableStateOf("10") }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Item 1: Auto Builder Command Center Card
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.6f), RoundedCornerShape(20.dp))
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("🤖", fontSize = 24.sp)
                            Column {
                                Text(
                                    text = "Construtor Automático",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                                Text(
                                    text = "Construção inteligente de edifícios",
                                    fontSize = 11.sp,
                                    color = Color(0xFF49454F)
                                )
                            }
                        }
                        Switch(
                            checked = isBuildActive,
                            onCheckedChange = { onToggleBuildBot(it) },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF6750A4),
                                uncheckedThumbColor = Color(0xFF49454F),
                                uncheckedTrackColor = Color(0xFFE7E0EC)
                            ),
                            modifier = Modifier.testTag("auto_build_master_switch")
                        )
                    }

                    HorizontalDivider(color = Color(0xFFCAC4D0).copy(alpha = 0.4f))

                    // Infinite queue auto pre-fill toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onInfiniteChange(!autoBuildInfinite) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Checkbox(
                                checked = autoBuildInfinite,
                                onCheckedChange = { onInfiniteChange(it) },
                                colors = CheckboxDefaults.colors(checkedColor = Color(0xFF6750A4)),
                                modifier = Modifier.testTag("checkbox_infinite_fill")
                            )
                            Column {
                                Text(
                                    text = "Fila Automática Infinita",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF1D1B20)
                                )
                                Text(
                                    text = "Auto-preenche a fila quando vazia usando a estratégia escolhida",
                                    fontSize = 10.sp,
                                    color = Color(0xFF49454F)
                                )
                            }
                        }
                    }

                    // Strategy Selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "ESTRATÉGIA DO CONSTRUTOR:",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF6750A4),
                            letterSpacing = 0.5.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val strategies = listOf(
                                Triple("balanced", "Equilibrado", "⚖️"),
                                Triple("resources", "Recursos", "🪵"),
                                Triple("military", "Muralha", "⚔️")
                            )
                            strategies.forEach { (type, label, icon) ->
                                val isSelected = autoBuildStrategy == type
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (isSelected) Color(0xFFE8DEF8) else Color(0xFFFEF7FF)
                                    ),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .clickable { onStrategyChange(type) }
                                        .border(
                                            width = if (isSelected) 2.dp else 1.dp,
                                            color = if (isSelected) Color(0xFF6750A4) else Color(0xFFCAC4D0).copy(alpha = 0.5f),
                                            shape = RoundedCornerShape(12.dp)
                                        )
                                        .testTag("strategy_chip_$type")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(8.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(icon, fontSize = 16.sp)
                                        Text(
                                            text = label,
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) Color(0xFF21005D) else Color(0xFF49454F)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Item 2: Add Manual Task Banner
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF7FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFCAC4D0).copy(alpha = 0.5f), RoundedCornerShape(16.dp))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Planejar Nova Obra Manual",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1D1B20)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = levelField,
                            onValueChange = { levelField = it },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            label = { Text("Nível", fontSize = 11.sp) },
                            modifier = Modifier
                                .width(70.dp)
                                .height(56.dp)
                                .testTag("build_level_input")
                        )

                        Button(
                            onClick = {
                                val lvl = levelField.toIntOrNull() ?: 5
                                onAddBuild(selectedType, lvl)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6750A4)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("enqueue_build_btn")
                        ) {
                            Text("Adicionar à Fila", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    // Horizontal selection for Building Type
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        val buildTypes = listOf(
                            "wood" to "Madeira",
                            "clay" to "Argila",
                            "iron" to "Ferro",
                            "barracks" to "Quartel",
                            "wall" to "Muralha",
                            "hq" to "Principal"
                        )
                        buildTypes.forEach { (type, label) ->
                            val isSel = selectedType == type
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSel) Color(0xFFE8DEF8) else Color(0xFFF3EDF7))
                                    .clickable { selectedType = type }
                                    .padding(vertical = 6.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 10.sp,
                                    fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSel) Color(0xFF21005D) else Color(0xFF49454F)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section Title for Queue list
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "FILA DE CONSTRUÇÃO ATIVA (${queue.size} itens)",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF49454F),
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Active list queue items
        if (queue.isEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF3EDF7).copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Fila de obras vazia. O Construtor Automático irá preencher as tarefas infinitamente.",
                            fontSize = 12.sp,
                            color = Color(0xFF49454F),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(queue) { item ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = when (item.status) {
                            1 -> Color(0xFFE8DEF8) // active upgrading
                            2 -> Color(0xFFE8F5E9) // completed success
                            else -> Color(0xFFF3EDF7) // pending
                        }
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = when (item.status) {
                                1 -> Color(0xFF6750A4)
                                2 -> Color(0xFF2E7D32)
                                else -> Color(0xFFCAC4D0).copy(alpha = 0.4f)
                            },
                            shape = RoundedCornerShape(14.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.buildingName} • Nível ${item.targetLevel}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF1D1B20)
                                )
                                Text(
                                    text = "Custo: 🪵 ${item.woodCost} | 🧱 ${item.clayCost} | 🪨 ${item.ironCost}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF49454F)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                val statusText = when (item.status) {
                                    1 -> "Construindo..."
                                    2 -> "Concluído"
                                    else -> "Na Fila"
                                }
                                val statusColor = when (item.status) {
                                    1 -> Color(0xFF6750A4)
                                    2 -> Color(0xFF2E7D32)
                                    else -> Color(0xFF49454F)
                                }
                                Text(
                                    text = statusText,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = statusColor,
                                    modifier = Modifier.padding(end = 8.dp)
                                )

                                if (item.status != 2) {
                                    IconButton(
                                        onClick = { onDelete(item.id) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Remover",
                                            tint = Color(0xFFB3261E),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (item.status == 1) {
                            Spacer(modifier = Modifier.height(8.dp))
                            LinearProgressIndicator(
                                progress = item.progress,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(3.dp)),
                                color = Color(0xFF6750A4),
                                trackColor = Color(0xFFCAC4D0).copy(alpha = 0.3f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// TAB 4: Attack & Fake Precision Launch Coordinator
@Composable
fun CoordinatorTabContent() {
    var destX by remember { mutableStateOf("505") }
    var destY by remember { mutableStateOf("505") }
    var selectedTroopType by remember { mutableStateOf("Ram") } // Noble, Ram, LC, Spear
    var resultCalculated by remember { mutableStateOf(false) }
    var travelSeconds by remember { mutableIntStateOf(0) }
    var launchTimeLeft by remember { mutableIntStateOf(0) }

    val startX = 500
    val startY = 500

    // Simulate Launch Countdown timer
    LaunchedEffect(resultCalculated, launchTimeLeft) {
        if (resultCalculated && launchTimeLeft > 0) {
            delay(1000)
            launchTimeLeft--
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "🎯 Planejador de Sincronização de Ataques (Precision)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "Calcule o tempo de viagem ideal para coordenar ataques múltiplos que cheguem no mesmo segundo (Ideal para fakes e NTs).",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = destX,
                        onValueChange = { destX = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("X Alvo", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("agenda_x_input"),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                    OutlinedTextField(
                        value = destY,
                        onValueChange = { destY = it },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Y Alvo", fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("agenda_y_input"),
                        textStyle = TextStyle(fontSize = 11.sp)
                    )
                }

                Text("Velocidade da unidade de referência:", fontSize = 11.sp, fontWeight = FontWeight.Bold)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    listOf("Noble", "Ram", "LC", "Spear").forEach { troop ->
                        FilterChip(
                            selected = selectedTroopType == troop,
                            onClick = { selectedTroopType = troop },
                            label = {
                                Text(
                                    text = when (troop) {
                                        "Noble" -> "👑 Nobre (35m/c)"
                                        "Ram" -> "🐏 Ariete (30m/c)"
                                        "LC" -> "🐎 Cav Leve (10m/c)"
                                        else -> "🗡️ Infante (18m/c)"
                                    },
                                    fontSize = 10.sp
                                )
                            },
                            modifier = Modifier.height(28.dp)
                        )
                    }
                }

                Button(
                    onClick = {
                        val dx = destX.toIntOrNull() ?: 500
                        val dy = destY.toIntOrNull() ?: 500
                        val distance = kotlin.math.hypot((dx - startX).toDouble(), (dy - startY).toDouble())

                        val speedPerFieldMinutes = when (selectedTroopType) {
                            "Noble" -> 35
                            "Ram" -> 30
                            "LC" -> 10
                            else -> 18
                        }
                        travelSeconds = (distance * speedPerFieldMinutes * 60).toInt()
                        launchTimeLeft = (distance * 15).toInt() // simulated launch countdown window in seconds for fun!
                        resultCalculated = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("calculate_launch_btn")
                ) {
                    Text("Calcular Disparo Perfeito", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        AnimatedVisibility(
            visible = resultCalculated,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut()
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = TwPrimary.copy(alpha = 0.08f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, TwPrimary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "🚀 CRONÔMETRO DE ENTRADA DO BOT",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TwPrimary,
                        letterSpacing = 0.8.sp
                    )

                    val travelH = travelSeconds / 3600
                    val travelM = (travelSeconds % 3600) / 60
                    val travelS = travelSeconds % 60

                    Text(
                        text = "Tempo de Percurso Estimado: ${String.format("%02d:%02d:%02d", travelH, travelM, travelS)}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = TwSecondary, modifier = Modifier.size(20.dp))
                        Text(
                            text = if (launchTimeLeft > 0) "Auto-disparador em: ${launchTimeLeft}s" else "Ataque enviado automaticamente para simulação!",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp,
                            color = if (launchTimeLeft > 0) TwSecondary else TwSuccess
                        )
                    }

                    LinearProgressIndicator(
                        progress = if (launchTimeLeft > 0) (launchTimeLeft.toFloat() / 100f).coerceIn(0f, 1f) else 1f,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        color = if (launchTimeLeft > 0) TwSecondary else TwSuccess
                    )

                    Text(
                        text = "Dica: Mantenha o Bot de Farm ativo para que coordenadores de disparo funcionem de forma síncrona.",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }
}
