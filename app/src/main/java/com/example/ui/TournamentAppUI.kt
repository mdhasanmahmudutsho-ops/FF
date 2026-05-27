package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity

// Dark Theme Color Configuration
val DarkBgStart = Color(0xFF0F131F)
val DarkBgEnd = Color(0xFF06080F)
val CardSurface = Color(0xFF161C2C)
val NeonOrange = Color(0xFFFF5722)
val NeonCoral = Color(0xFFFF4500)
val NeonCyan = Color(0xFF00FFCC)
val MetallicGold = Color(0xFFFFD700)
val TextWhite = Color(0xFFFFFFFF)
val TextGray = Color(0xFF9EACB8)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TournamentAppUI(viewModel: TournamentViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val tournaments by viewModel.tournaments.collectAsState()
    val registrations by viewModel.registrations.collectAsState()
    
    Scaffold(
        bottomBar = {
            TournamentBottomNav(
                currentScreen = currentScreen,
                onTabSelected = { viewModel.setScreen(it) }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(DarkBgStart, DarkBgEnd)))
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = currentScreen,
                transitionSpec = {
                    fadeIn() togetherWith fadeOut()
                },
                label = "ScreenTransition"
            ) { targetScreen ->
                when (targetScreen) {
                    "home" -> HomeScreen(viewModel, tournaments)
                    "arena" -> ArenaScreen(viewModel, tournaments)
                    "register" -> RegisterScreen(viewModel, tournaments)
                    "leaderboard" -> LeaderboardScreen()
                    "profile" -> ProfileScreen(viewModel)
                    "admin" -> AdminScreen(viewModel, tournaments, registrations)
                    else -> HomeScreen(viewModel, tournaments)
                }
            }
        }
    }
}

@Composable
fun TournamentBottomNav(
    currentScreen: String,
    onTabSelected: (String) -> Unit
) {
    NavigationBar(
        containerColor = Color(0xFF0B0E14),
        modifier = Modifier.testTag("bottom_nav_bar"),
        tonalElevation = 8.dp
    ) {
        val items = listOf(
            Triple("home", "Home", Icons.Filled.Home),
            Triple("arena", "Arena", Icons.Filled.PlayArrow),
            Triple("register", "Register", Icons.Filled.Edit),
            Triple("leaderboard", "Standings", Icons.Filled.List),
            Triple("profile", "Profile", Icons.Filled.Person),
            Triple("admin", "Admin", Icons.Filled.Settings)
        )
        
        items.forEach { (route, label, icon) ->
            val isSelected = currentScreen == route
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(route) },
                icon = {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = if (isSelected) NeonCyan else TextGray
                    )
                },
                label = {
                    Text(
                        text = label,
                        color = if (isSelected) TextWhite else TextGray,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF1E2838)
                )
            )
        }
    }
}

// ==================== HOME SCREEN ====================
@Composable
fun HomeScreen(viewModel: TournamentViewModel, tournaments: List<TournamentEntity>) {
    val activeMatches = tournaments.filter { it.status == "ACTIVE" }
    val upcomingMatches = tournaments.filter { it.status == "UPCOMING" }
    val dynamicMenus by viewModel.dynamicMenus.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(12.dp))
        
        // Brand Title
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Filled.Star,
                contentDescription = "Fire Icon",
                tint = NeonOrange,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "BOOYAH ARENA",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.5.sp,
                    fontFamily = FontFamily.Monospace
                ),
                color = TextWhite
            )
        }
        
        Text(
            text = "Professional Free Fire Esports Portal",
            style = MaterialTheme.typography.labelLarge,
            color = NeonCyan,
            modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
        )

        // Custom High Energy Banner Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFFFF3300), Color(0xFFFF9900)),
                    )
                )
                .border(2.dp, NeonCyan, RoundedCornerShape(16.dp))
        ) {
            // Draw background visual pattern
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1.5f),
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "GRAND SEASON 2026",
                            color = NeonCyan,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "CHAMPIONS\nCOULD BE YOU",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.SansSerif,
                            lineHeight = 26.sp
                        ),
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Register, Compete & Win Cash Pools!",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
                
                // Visual Right Element
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Cup",
                        tint = MetallicGold,
                        modifier = Modifier.size(90.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Quick Stats Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            StatCard(modifier = Modifier.weight(1f), count = "${activeMatches.size}", label = "Live Matches", imageVector = Icons.Filled.PlayArrow)
            StatCard(modifier = Modifier.weight(1f), count = "${upcomingMatches.size}", label = "Upcoming", imageVector = Icons.Filled.Refresh)
            StatCard(modifier = Modifier.weight(1f), count = "$500+", label = "Total Pool", imageVector = Icons.Filled.Star)
        }

        Spacer(modifier = Modifier.height(28.dp))

        // CTA Join Arena Button
        Button(
            onClick = { viewModel.setScreen("arena") },
            colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
            contentPadding = PaddingValues(),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("join_now_button")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Brush.horizontalGradient(listOf(NeonCoral, NeonOrange)))
                    .padding(horizontal = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "JOIN PLAYING ARENA",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 16.sp,
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = Icons.Filled.ArrowForward,
                        contentDescription = "Arrow",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Featured Matches Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "FEATURED LOBBIES",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
            TextButton(onClick = { viewModel.setScreen("arena") }) {
                Text(text = "View All", color = NeonCyan)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        if (tournaments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CardSurface, RoundedCornerShape(12.dp))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No tournament lobbies available yet.", color = TextGray)
            }
        } else {
            tournaments.take(2).forEach { tournament ->
                TournamentItemCard(
                    tournament = tournament,
                    onRegisterClick = { viewModel.setScreen("register", tournament.id) },
                    onViewClick = { viewModel.setScreen("arena") }
                )
                Spacer(modifier = Modifier.height(12.dp))
            }
        }

        // Dynamic Custom Menus Section
        if (dynamicMenus.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.List,
                    contentDescription = "info list",
                    tint = NeonCyan,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "OFFICIAL HELPLINE & GUIDES",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.5.sp),
                    color = NeonCyan
                )
            }
            Spacer(modifier = Modifier.height(10.dp))

            dynamicMenus.forEach { menu ->
                val iconVector = when(menu.iconName) {
                    "Star" -> Icons.Filled.Star
                    "Phone" -> Icons.Filled.Phone
                    "Warning" -> Icons.Filled.Warning
                    "Person" -> Icons.Filled.Person
                    "List" -> Icons.Filled.List
                    "Email" -> Icons.Filled.Email
                    "Home" -> Icons.Filled.Home
                    else -> Icons.Filled.Info
                }
                var isExpanded by remember { mutableStateOf(false) }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF25304B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 10.dp)
                        .clickable { isExpanded = !isExpanded }
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = iconVector,
                                    contentDescription = menu.title,
                                    tint = NeonOrange,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = menu.title.uppercase(),
                                    color = TextWhite,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.sp,
                                    letterSpacing = 0.5.sp
                                )
                            }
                            Icon(
                                imageVector = if (isExpanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                                contentDescription = "arrow",
                                tint = TextGray,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Divider(color = Color(0xFF25304B))
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = menu.content,
                                color = TextWhite,
                                fontSize = 11.sp,
                                lineHeight = 16.sp
                            )
                        } else {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = menu.content,
                                color = TextGray,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun StatCard(modifier: Modifier, count: String, label: String, imageVector: androidx.compose.ui.graphics.vector.ImageVector) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF25304B)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = imageVector,
                contentDescription = label,
                tint = NeonCyan,
                modifier = Modifier.size(24.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = count,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
            Text(
                text = label,
                fontSize = 11.sp,
                color = TextGray,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ==================== TOURNAMENT ARENA SCREEN ====================
@Composable
fun ArenaScreen(viewModel: TournamentViewModel, tournaments: List<TournamentEntity>) {
    var selectedTab by remember { mutableStateOf("ALL") }
    
    val filteredTournaments = when (selectedTab) {
        "ACTIVE" -> tournaments.filter { it.status == "ACTIVE" }
        "UPCOMING" -> tournaments.filter { it.status == "UPCOMING" }
        "COMPLETED" -> tournaments.filter { it.status == "COMPLETED" }
        else -> tournaments
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Tournament Arena",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = TextWhite,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Tab Selector Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0F1524), RoundedCornerShape(10.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val tabs = listOf("ALL", "ACTIVE", "UPCOMING", "COMPLETED")
            tabs.forEach { tab ->
                val isActive = selectedTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isActive) NeonOrange else Color.Transparent)
                        .clickable { selectedTab = tab }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color.White else TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (filteredTournaments.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = "Empty Lobby",
                        tint = TextGray.copy(alpha = 0.5f),
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "No tournaments in '$selectedTab' lobby.",
                        color = TextGray,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filteredTournaments) { tournament ->
                    TournamentItemCard(
                        tournament = tournament,
                        onRegisterClick = { viewModel.setScreen("register", tournament.id) },
                        onViewClick = { }
                    )
                }
            }
        }
    }
}

@Composable
fun TournamentItemCard(
    tournament: TournamentEntity,
    onRegisterClick: () -> Unit,
    onViewClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(
            1.dp, 
            when (tournament.status) {
                "ACTIVE" -> NeonCyan
                "UPCOMING" -> NeonOrange
                else -> Color(0xFF2A344E)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            // Status Header Badges
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Status Badge
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(
                                when (tournament.status) {
                                    "ACTIVE" -> Color.Green
                                    "UPCOMING" -> NeonOrange
                                    else -> TextGray
                                }
                            )
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tournament.status,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (tournament.status) {
                            "ACTIVE" -> Color.Green
                            "UPCOMING" -> NeonOrange
                            else -> TextGray
                        }
                    )
                }

                // Map badge
                Box(
                    modifier = Modifier
                        .background(Color(0xFF25304B), RoundedCornerShape(4.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Map: ${tournament.mapName}",
                        fontSize = 11.sp,
                        color = TextWhite,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Title
            Text(
                text = tournament.title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = TextWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Date
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Filled.Info,
                    contentDescription = "Time",
                    tint = TextGray,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = tournament.dateTime,
                    fontSize = 12.sp,
                    color = TextGray
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Fees information
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("PRIZE POOL", fontSize = 9.sp, color = TextGray)
                    Text(
                        text = tournament.prizePool,
                        color = MetallicGold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("ENTRY FEE", fontSize = 9.sp, color = TextGray)
                    Text(
                        text = tournament.entryFee,
                        color = if (tournament.entryFee.lowercase() == "free") Color.Green else NeonCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }

            // Slots Progression
            Spacer(modifier = Modifier.height(14.dp))
            val percent = if (tournament.status == "COMPLETED") 1f else (tournament.registeredCount.toFloat() / tournament.maxPlayers.toFloat()).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Registrations: ${tournament.registeredCount}/${tournament.maxPlayers}",
                    fontSize = 11.sp,
                    color = TextGray
                )
                Text(
                    text = "${(percent * 100).toInt()}% Slots Filled",
                    fontSize = 11.sp,
                    color = NeonCyan
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = { percent },
                color = NeonCyan,
                trackColor = Color(0xFF1B2234),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
            )

            // IF ACTIVE MATCH -> Room details area
            if (tournament.status == "ACTIVE") {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF1E283C), RoundedCornerShape(8.dp))
                        .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Keys",
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LOBBY REVEALED",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        if (tournament.roomId.isNotBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Room ID: ${tournament.roomId}", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text("Password: ${tournament.roomPassword}", color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        } else {
                            Text(
                                text = "Room details are generated 15 mins prior to the schedule match.",
                                fontSize = 11.sp,
                                color = TextGray
                            )
                        }
                    }
                }
            }

            // CTAs
            Spacer(modifier = Modifier.height(14.dp))
            if (tournament.status != "COMPLETED") {
                Button(
                    onClick = onRegisterClick,
                    colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = "REGISTER NOW",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF25304B), RoundedCornerShape(8.dp))
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "MATCH CONCLUDED",
                        color = TextGray,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

// ==================== PLAYER REGISTRATION SCREEN ====================
@Composable
fun RegisterScreen(viewModel: TournamentViewModel, tournaments: List<TournamentEntity>) {
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    
    var inGameName by remember { mutableStateOf(loggedInUser?.inGameName ?: "") }
    var playerUid by remember { mutableStateOf(loggedInUser?.playerUid ?: "") }
    var phoneNumber by remember { mutableStateOf(loggedInUser?.phoneNumber ?: "") }
    var transactionId by remember { mutableStateOf("") }

    LaunchedEffect(loggedInUser) {
        loggedInUser?.let {
            if (inGameName.isEmpty()) inGameName = it.inGameName
            if (playerUid.isEmpty()) playerUid = it.playerUid
            if (phoneNumber.isEmpty()) phoneNumber = it.phoneNumber
        }
    }

    val activeAndUpcoming = tournaments.filter { it.status != "COMPLETED" }
    val selectedId by viewModel.selectedTournamentId.collectAsState()
    
    // Choose selected tournament
    var selectedTournament by remember(selectedId) {
        mutableStateOf(activeAndUpcoming.find { it.id == selectedId } ?: activeAndUpcoming.firstOrNull())
    }

    val feedbackMsg by viewModel.registrationMessage.collectAsState()
    var isExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text(
            text = "Warrior Registration",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = TextWhite,
            modifier = Modifier.padding(bottom = 4.dp)
        )
        Text(
            text = "Fill in details exactly to authenticate entry.",
            color = TextGray,
            fontSize = 13.sp,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Dropdown Selector for Tournaments
        Text("SELECT LOBBY MATCH", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(CardSurface, RoundedCornerShape(10.dp))
                .border(1.dp, Color(0xFF25304B), RoundedCornerShape(10.dp))
                .clickable { isExpanded = !isExpanded }
                .padding(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = selectedTournament?.title ?: "Select Tournament Match",
                    color = if (selectedTournament != null) TextWhite else TextGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = Icons.Filled.ArrowDropDown,
                    contentDescription = "DropdownArrow",
                    tint = TextWhite
                )
            }
        }

        if (isExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp)
                    .background(Color(0xFF101524), RoundedCornerShape(10.dp))
                    .border(1.dp, Color(0xFF25304B), RoundedCornerShape(10.dp))
                    .padding(4.dp)
            ) {
                if (activeAndUpcoming.isEmpty()) {
                    Text(
                        "No tournaments currently open.",
                        color = TextGray,
                        modifier = Modifier.padding(12.dp)
                    )
                } else {
                    activeAndUpcoming.forEach { tournament ->
                        Text(
                            text = tournament.title,
                            color = TextWhite,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedTournament = tournament
                                    isExpanded = false
                                }
                                .padding(12.dp),
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // MOBILE WALLET PAYMENT INSTRUCTIONS
        val clipboardManager = androidx.compose.ui.platform.LocalClipboardManager.current
        var numberCopied by remember { mutableStateOf(false) }

        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1B2336)),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.2.dp, NeonOrange.copy(alpha = 0.8f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 20.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Payment Protocol",
                        tint = MetallicGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "MOBILE PAYMENT POLICY",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "To confirm your registration slots, complete the entry fee payment using bKash, Nagad, or Rocket mobile wallets.",
                    fontSize = 12.sp,
                    color = TextGray,
                    lineHeight = 17.sp
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Payment System Badges Row
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // bKash badge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFE2125B), RoundedCornerShape(6.dp))
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("bKash", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    // Nagad badge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFFF15A22), RoundedCornerShape(6.dp))
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Nagad", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                    // Rocket badge
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(Color(0xFF8C3494), RoundedCornerShape(6.dp))
                            .padding(vertical = 6.dp, horizontal = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Rocket", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Transaction requirements box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF101522), RoundedCornerShape(8.dp))
                        .padding(12.dp)
                ) {
                    Column {
                        Text(
                            text = "1. CHOOSE TRANSACTION METHOD",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Text(
                            text = "Please perform a \"Send Money\" operation.",
                            fontSize = 11.sp,
                            color = TextGray,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )

                        Text(
                            text = "2. SEND MONEY TO",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .padding(vertical = 4.dp)
                                .fillMaxWidth()
                        ) {
                            Text(
                                text = "01893202392",
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                color = TextWhite,
                                modifier = Modifier.weight(1f)
                            )
                            
                            Button(
                                onClick = {
                                    val annotatedString = androidx.compose.ui.text.buildAnnotatedString { append("01893202392") }
                                    clipboardManager.setText(annotatedString)
                                    numberCopied = true
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (numberCopied) Color.Green else NeonOrange
                                ),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(28.dp)
                            ) {
                                Text(
                                    text = if (numberCopied) "Copied" else "Copy",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (numberCopied) Color.Black else Color.White
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "3. SUBMIT TRANSACTION ID",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                        Text(
                            text = "Paste the resulting Transaction ID in the \"TRANSACTION ID\" field below as proof.",
                            fontSize = 11.sp,
                            color = TextGray
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // IN-GAME NAME (IGN)
        Text("IN-GAME NAME (IGN)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = inGameName,
            onValueChange = { inGameName = it },
            placeholder = { Text("e.g. ALPHA_SLAYER_YT", color = TextGray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonOrange,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // PLAYER UID
        Text("FREE FIRE PLAYER UID", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = playerUid,
            onValueChange = { if (it.all { char -> char.isDigit() }) playerUid = it },
            placeholder = { Text("e.g. 194820491", color = TextGray) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonOrange,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // PHONE NUMBER
        Text("WHATSAPP / PHONE NUMBER", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = phoneNumber,
            onValueChange = { phoneNumber = it },
            placeholder = { Text("For coordinator contact", color = TextGray) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonOrange,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(16.dp))

        // TRANSACTION ID
        Text("TRANSACTION ID / PAYSLIP REF", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = transactionId,
            onValueChange = { transactionId = it },
            placeholder = { 
                val text = if (selectedTournament?.entryFee?.lowercase() == "free") "Enter 'FREE'" else "Trx receipt ref number "
                Text(text, color = TextGray) 
            },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonOrange,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(28.dp))

        // Register Button
        Button(
            onClick = {
                val match = selectedTournament
                if (match != null) {
                    viewModel.registerPlayer(
                        tournamentId = match.id,
                        ign = inGameName,
                        uid = playerUid,
                        phone = phoneNumber,
                        txnId = transactionId,
                        onSuccess = {
                            inGameName = ""
                            playerUid = ""
                            phoneNumber = ""
                            transactionId = ""
                        }
                    )
                }
            },
            enabled = selectedTournament != null,
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("submit_registration_button")
        ) {
            Text(
                text = "SUBMIT REGISTRATION",
                color = Color.Black,
                fontWeight = FontWeight.Black,
                fontSize = 15.sp
            )
        }

        // Show result feedback popups/banners
        if (feedbackMsg != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E283F), RoundedCornerShape(10.dp))
                    .border(1.dp, NeonCyan, RoundedCornerShape(10.dp))
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = feedbackMsg ?: "",
                        color = TextWhite,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = { viewModel.clearRegistrationMessage() }) {
                        Icon(imageVector = Icons.Filled.Close, contentDescription = "Close", tint = TextWhite)
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(30.dp))
    }
}

// ==================== STANDINGS & RULES SCREEN ====================
@Composable
fun LeaderboardScreen() {
    var selectedSubTab by remember { mutableStateOf("RULES") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Standings & Rules",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Mini Headers Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF131722), RoundedCornerShape(8.dp))
                .padding(4.dp)
        ) {
            listOf("RULES", "LEADERBOARD").forEach { tab ->
                val isSel = selectedSubTab == tab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (isSel) Color(0xFF1E2638) else Color.Transparent)
                        .clickable { selectedSubTab = tab }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSel) NeonCyan else TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (selectedSubTab == "RULES") {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    RuleSection(
                        title = "1. Gameplay Integrity",
                        description = "Strictly zero emulators allowed. You must play exclusively on mobile devices. Any trace of hack, script, cheats, or aimbot tools results in immediate ban."
                    )
                }
                item {
                    RuleSection(
                        title = "2. Match Lobby Access",
                        description = "Matchroom IDs and custom passwords will reveal automatically to registered players on this app (under active matches panel) exactly 15 minutes prior to scheduled timeline. Do not distribute access."
                    )
                }
                item {
                    RuleSection(
                        title = "3. Verification",
                        description = "Taking a screenshot of the final match results leaderboard is mandatory. The champion guild lead must upload screenshots via WhatsApp/Phone details within 15 minutes of conclusion to authorize prizes."
                    )
                }
                item {
                    RuleSection(
                        title = "4. Code of Conduct",
                        description = "Teaming up with opponent squads or toxic voice comms inside lobby leads to tournament blacklists. Let's maintain a healthy gaming ecosystem."
                    )
                }
            }
        } else {
            // MOCK Leaderboard of pro players
            val leaders = listOf(
                Triple("TRX_Buster_01", "Kills: 148 | Matches: 24", "#1"),
                Triple("Deadshot_Sama", "Kills: 122 | Matches: 19", "#2"),
                Triple("Viper_Boss_FF", "Kills: 110 | Matches: 21", "#3"),
                Triple("Hydra_Slayer_YT", "Kills: 98 | Matches: 16", "#4"),
                Triple("Sigma_Wolfie", "Kills: 89 | Matches: 15", "#5"),
                Triple("Ghost_Gamer", "Kills: 77 | Matches: 12", "#6")
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(leaders) { leader ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .background(
                                            when (leader.third) {
                                                "#1" -> MetallicGold
                                                "#2" -> Color(0xFFC0C0C0)
                                                "#3" -> Color(0xFFCD7F32)
                                                else -> Color(0xFF25304B)
                                            },
                                            CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = leader.third,
                                        color = if (leader.third in listOf("#1", "#2", "#3")) Color.Black else TextWhite,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 12.sp
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = leader.first,
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = leader.second,
                                        color = TextGray,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                            
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "badge",
                                tint = when (leader.third) {
                                    "#1" -> MetallicGold
                                    else -> TextGray.copy(alpha = 0.5f)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RuleSection(title: String, description: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, Color(0xFF25304B)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = description,
                color = TextGray,
                fontSize = 12.sp,
                lineHeight = 18.sp
            )
        }
    }
}

// ==================== SECRET ADMIN PANEL SCREEN ====================
@Composable
fun AdminScreen(
    viewModel: TournamentViewModel,
    tournaments: List<TournamentEntity>,
    registrations: List<RegistrationEntity>
) {
    val isAuthenticated by viewModel.isAdminAuthenticated.collectAsState()
    val passwordInput by viewModel.adminPasswordInput.collectAsState()
    val errorText by viewModel.adminError.collectAsState()

    if (!isAuthenticated) {
        // Unlock panel screen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, NeonOrange),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "locked",
                        tint = NeonOrange,
                        modifier = Modifier.size(56.dp)
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Admin Access Control",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Black),
                        color = TextWhite
                    )
                    Text(
                        text = "Input secure password token to manage tournaments",
                        color = TextGray,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 4.dp, bottom = 20.dp)
                    )

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { viewModel.setAdminPasswordInput(it) },
                        visualTransformation = PasswordVisualTransformation(),
                        placeholder = { Text("Enter Password", color = TextGray) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = NeonOrange,
                            unfocusedBorderColor = Color(0xFF25304B),
                            focusedContainerColor = Color(0xFF101420),
                            unfocusedContainerColor = Color(0xFF101420)
                        )
                    )

                    if (errorText != null) {
                        Text(
                            text = errorText ?: "",
                            color = Color.Red,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    Button(
                        onClick = { viewModel.authenticateAdmin(passwordInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonOrange),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("admin_unlock_button")
                    ) {
                        Text("UNLOCK CONSOLE", color = Color.White, fontWeight = FontWeight.Bold)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = "Footnote hint: admin123",
                        color = TextGray.copy(alpha = 0.5f),
                        fontSize = 11.sp
                    )
                }
            }
        }
    } else {
        // Authenticated Operations Dashboard
        AdminConsoleDashboard(
            viewModel = viewModel,
            tournaments = tournaments,
            registrations = registrations
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdminConsoleDashboard(
    viewModel: TournamentViewModel,
    tournaments: List<TournamentEntity>,
    registrations: List<RegistrationEntity>
) {
    var adminTab by remember { mutableStateOf("CREATE") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Admin Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Admin Console",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite
                )
                Text(
                    text = "Local Storage Database Panel",
                    color = NeonCyan,
                    fontSize = 11.sp
                )
            }
            
            IconButton(
                onClick = { viewModel.logoutAdmin() },
                modifier = Modifier.background(Color(0xFF25304B), CircleShape)
            ) {
                Icon(imageVector = Icons.Filled.ExitToApp, contentDescription = "logout", tint = NeonOrange)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation Tabs Console
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0C101A), RoundedCornerShape(8.dp))
                .padding(2.dp)
        ) {
            val tabs = listOf(
                "CREATE" to "New Lobby",
                "MANAGE" to "Lobbies",
                "PLAYERS" to "Registered",
                "PAYMENTS" to "Deposits",
                "MENUS" to "Menus"
            )
            tabs.forEach { (route, label) ->
                val active = adminTab == route
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(6.dp))
                        .background(if (active) Color(0xFF1F293F) else Color.Transparent)
                        .clickable { adminTab = route }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = label,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (active) NeonCyan else TextGray
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.weight(1f)
        ) {
            when (adminTab) {
                "CREATE" -> AdminCreateLobby(viewModel)
                "MANAGE" -> AdminManageLobbies(viewModel, tournaments)
                "PLAYERS" -> AdminPlayersList(viewModel, registrations, tournaments)
                "PAYMENTS" -> AdminPaymentRequests(viewModel)
                "MENUS" -> AdminCustomMenus(viewModel)
            }
        }
    }
}

@Composable
fun AdminCreateLobby(viewModel: TournamentViewModel) {
    var title by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("UPCOMING") } // ACTIVE, UPCOMING, COMPLETED
    var prize by remember { mutableStateOf("") }
    var entry by remember { mutableStateOf("Free") }
    var mapName by remember { mutableStateOf("Bermuda") }
    var dateTime by remember { mutableStateOf("") }
    var roomId by remember { mutableStateOf("") }
    var roomPass by remember { mutableStateOf("") }

    val statusOptions = listOf("ACTIVE", "UPCOMING", "COMPLETED")
    val mapOptions = listOf("Bermuda", "Bermuda Remastered", "Purgatory", "Kalahari", "Alpine")
    
    var isStatusExpanded by remember { mutableStateOf(false) }
    var isMapExpanded by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text("CREATE NEW LOBBY", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = TextWhite)
        Spacer(modifier = Modifier.height(12.dp))

        // Match Title
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Tournament Title", color = TextGray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Status Dropdown
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = status,
                onValueChange = {},
                readOnly = true,
                label = { Text("Match Status", color = TextGray) },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, "down", tint = TextWhite) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isStatusExpanded = !isStatusExpanded },
                enabled = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )
            // Mock dynamic overlay clickable area over complete view to guarantee clickable triggers
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { isStatusExpanded = !isStatusExpanded }
            )
        }

        if (isStatusExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101524), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF25304B), RoundedCornerShape(8.dp))
            ) {
                statusOptions.forEach { opt ->
                    Text(
                        text = opt,
                        color = TextWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                status = opt
                                isStatusExpanded = false
                            }
                            .padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Map Choices Selector
        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = mapName,
                onValueChange = {},
                readOnly = true,
                label = { Text("Game Arena Map", color = TextGray) },
                trailingIcon = { Icon(Icons.Filled.ArrowDropDown, "down", tint = TextWhite) },
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isMapExpanded = !isMapExpanded },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { isMapExpanded = !isMapExpanded }
            )
        }

        if (isMapExpanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF101524), RoundedCornerShape(8.dp))
                    .border(1.dp, Color(0xFF25304B), RoundedCornerShape(8.dp))
            ) {
                mapOptions.forEach { opt ->
                    Text(
                        text = opt,
                        color = TextWhite,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                mapName = opt
                                isMapExpanded = false
                            }
                            .padding(12.dp),
                        fontSize = 13.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Prize and Fee
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = prize,
                onValueChange = { prize = it },
                label = { Text("Prize Pool", color = TextGray) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )

            OutlinedTextField(
                value = entry,
                onValueChange = { entry = it },
                label = { Text("Entry Fee", color = TextGray) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Schedule
        OutlinedTextField(
            value = dateTime,
            onValueChange = { dateTime = it },
            label = { Text("Date & Time Schedule", color = TextGray) },
            placeholder = { Text("e.g. May 30, 8:00 PM (GMT+6)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Room details (Optional)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = roomId,
                onValueChange = { roomId = it },
                label = { Text("Room ID (Optional)", color = TextGray) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )

            OutlinedTextField(
                value = roomPass,
                onValueChange = { roomPass = it },
                label = { Text("Password (Optional)", color = TextGray) },
                singleLine = true,
                modifier = Modifier.weight(1f),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextWhite,
                    unfocusedTextColor = TextWhite,
                    focusedBorderColor = NeonCyan,
                    unfocusedBorderColor = Color(0xFF25304B),
                    focusedContainerColor = CardSurface,
                    unfocusedContainerColor = CardSurface
                )
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                if (title.isNotBlank() && dateTime.isNotBlank() && prize.isNotBlank()) {
                    viewModel.addTournament(
                        title = title,
                        status = status,
                        entryFee = entry,
                        prizePool = prize,
                        mapName = mapName,
                        dateTime = dateTime,
                        roomId = roomId,
                        roomPassword = roomPass
                    )
                    // Reset fields
                    title = ""
                    prize = ""
                    entry = "Free"
                    dateTime = ""
                    roomId = ""
                    roomPass = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("CREATE TOURNAMENT", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(30.dp))
    }
}

@Composable
fun AdminManageLobbies(viewModel: TournamentViewModel, tournaments: List<TournamentEntity>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(tournaments) { lobby ->
            var editRoomId by remember(lobby.roomId) { mutableStateOf(lobby.roomId) }
            var editRoomPass by remember(lobby.roomPassword) { mutableStateOf(lobby.roomPassword) }

            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF25304B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = lobby.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(text = "${lobby.status} | Fee: ${lobby.entryFee}", fontSize = 11.sp, color = TextGray)
                        }
                        
                        IconButton(onClick = { viewModel.deleteTournament(lobby.id) }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = "delete", tint = NeonOrange)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Fields to update Room ID / password
                    Text("UPDATE ROOM CREDENTIALS", fontSize = 10.sp, color = NeonCyan, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                     Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = editRoomId,
                            onValueChange = { editRoomId = it },
                            placeholder = { Text("Room ID", color = TextGray, fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        OutlinedTextField(
                            value = editRoomPass,
                            onValueChange = { editRoomPass = it },
                            placeholder = { Text("Room Pass", color = TextGray, fontSize = 11.sp) },
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Button(
                            onClick = {
                                viewModel.updateRoomDetails(lobby.id, editRoomId, editRoomPass)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text("SAVE", color = Color.Black, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPlayersList(
    viewModel: TournamentViewModel,
    registrations: List<RegistrationEntity>,
    tournaments: List<TournamentEntity>
) {
    if (registrations.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No registered users inside storage.", color = TextGray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(registrations) { reg ->
                val associatedMatch = tournaments.find { it.id == reg.tournamentId }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF25304B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reg.inGameName,
                                    color = TextWhite,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "UID: ${reg.playerUid}",
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }

                            IconButton(
                                onClick = { viewModel.deleteRegistration(reg.id) },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(imageVector = Icons.Filled.Delete, contentDescription = "delete reg", tint = NeonOrange)
                            }
                        }

                        Divider(color = Color(0xFF25304B), modifier = Modifier.padding(vertical = 8.dp))

                        Text(
                            text = "Lobby: ${associatedMatch?.title ?: "Unknown Match (ID: ${reg.tournamentId})"}",
                            color = TextGray,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = "Phone: ${reg.phoneNumber}", color = TextGray, fontSize = 11.sp)
                            Text(text = "TXN Ref: ${reg.transactionId}", color = TextGray, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminCustomMenus(viewModel: TournamentViewModel) {
    var title by remember { mutableStateOf("") }
    var content by remember { mutableStateOf("") }
    var selectedIcon by remember { mutableStateOf("Info") }

    val menus by viewModel.dynamicMenus.collectAsState()
    val availableIcons = listOf("Info", "Star", "Phone", "Warning", "Person", "List", "Email", "Home")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "CREATE CUSTOM MENU / NOTICE",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextWhite
        )
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "Create new public pages or menu cards that are immediately visible to all players on the home screen. Excellent for rules, WhatsApp communities, news updates, or helpline contacts.",
            color = TextGray,
            fontSize = 11.sp,
            lineHeight = 15.sp
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Title Input
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Menu Title", color = TextGray) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Content Input
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Menu Content Details / URL Links / Rules", color = TextGray) },
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = TextWhite,
                unfocusedTextColor = TextWhite,
                focusedBorderColor = NeonCyan,
                unfocusedBorderColor = Color(0xFF25304B),
                focusedContainerColor = CardSurface,
                unfocusedContainerColor = CardSurface
            )
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Icon Selector Row
        Text("SELECT REPRESENTATIVE ICON", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableIcons.take(4).forEach { iconName ->
                val isSelected = selectedIcon == iconName
                val iconVector = when(iconName) {
                    "Star" -> Icons.Filled.Star
                    "Phone" -> Icons.Filled.Phone
                    "Warning" -> Icons.Filled.Warning
                    else -> Icons.Filled.Info
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) NeonCyan.copy(alpha = 0.15f) else Color(0xFF101420),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) NeonCyan else Color(0xFF25304B),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedIcon = iconName }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = iconVector, contentDescription = iconName, tint = if (isSelected) NeonCyan else TextGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = iconName, color = if (isSelected) TextWhite else TextGray, fontSize = 9.sp)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            availableIcons.drop(4).forEach { iconName ->
                val isSelected = selectedIcon == iconName
                val iconVector = when(iconName) {
                    "Person" -> Icons.Filled.Person
                    "List" -> Icons.Filled.List
                    "Email" -> Icons.Filled.Email
                    else -> Icons.Filled.Home
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (isSelected) NeonCyan.copy(alpha = 0.15f) else Color(0xFF101420),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .border(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) NeonCyan else Color(0xFF25304B),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .clickable { selectedIcon = iconName }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(imageVector = iconVector, contentDescription = iconName, tint = if (isSelected) NeonCyan else TextGray, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = iconName, color = if (isSelected) TextWhite else TextGray, fontSize = 9.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        Button(
            onClick = {
                if (title.isNotBlank() && content.isNotBlank()) {
                    viewModel.addDynamicMenu(title, content, selectedIcon)
                    title = ""
                    content = ""
                }
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("CREATE MENU ITEM", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "LIVE ACTIVE MENUS (${menus.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NeonOrange
        )
        Spacer(modifier = Modifier.height(8.dp))

        if (menus.isEmpty()) {
            Text("No custom menus inside database.", color = TextGray, fontSize = 11.sp)
        } else {
            menus.forEach { menu ->
                val iconVector = when(menu.iconName) {
                    "Star" -> Icons.Filled.Star
                    "Phone" -> Icons.Filled.Phone
                    "Warning" -> Icons.Filled.Warning
                    "Person" -> Icons.Filled.Person
                    "List" -> Icons.Filled.List
                    "Email" -> Icons.Filled.Email
                    "Home" -> Icons.Filled.Home
                    else -> Icons.Filled.Info
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF25304B)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .padding(12.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(NeonCyan.copy(alpha = 0.1f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = iconVector, contentDescription = menu.title, tint = NeonCyan, modifier = Modifier.size(18.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(text = menu.title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                Text(
                                    text = menu.content,
                                    color = TextGray,
                                    fontSize = 11.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            }
                        }

                        IconButton(onClick = { viewModel.deleteDynamicMenu(menu.id) }) {
                            Icon(imageVector = Icons.Filled.Delete, contentDescription = "delete", tint = NeonOrange)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
fun AdminPaymentRequests(viewModel: TournamentViewModel) {
    val requests by viewModel.paymentRequests.collectAsState()

    val pendingRequests = requests.filter { it.status == "PENDING" }
    val actionedRequests = requests.filter { it.status != "PENDING" }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Text(
            text = "INCOMING TOP-UP REQUESTS",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = TextWhite
        )
        Spacer(modifier = Modifier.height(12.dp))

        if (pendingRequests.isEmpty() && actionedRequests.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No payment requests inside database.", color = TextGray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (pendingRequests.isNotEmpty()) {
                    item {
                        Text(
                            text = "PENDING CONFIRMATION (${pendingRequests.size})",
                            color = NeonOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(pendingRequests) { req ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E2638)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.2.dp, NeonOrange),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = req.inGameName,
                                            color = TextWhite,
                                            fontWeight = FontWeight.Black,
                                            fontSize = 15.sp
                                        )
                                        Text(
                                            text = "UID: ${req.playerUid}",
                                            color = TextGray,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Box(
                                        modifier = Modifier
                                            .background(NeonCyan.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .border(1.dp, NeonCyan, RoundedCornerShape(6.dp))
                                            .padding(horizontal = 10.dp, vertical = 6.dp)
                                    ) {
                                        Text(
                                            text = "${req.amount.toInt()} BDT",
                                            color = NeonCyan,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Divider(color = Color(0xFF2E3A52))
                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "Gateway: ${req.method}",
                                            color = TextWhite,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "Txn ID: ${req.transactionId}",
                                            color = TextGray,
                                            fontSize = 11.sp
                                        )
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Button(
                                            onClick = { viewModel.approvePaymentRequest(req.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("CONFIRM", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }

                                        Button(
                                            onClick = { viewModel.rejectPaymentRequest(req.id) },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF3E3E)),
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                                            shape = RoundedCornerShape(6.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text("CANCEL", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (actionedRequests.isNotEmpty()) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "COMPLETED LOG (${actionedRequests.size})",
                            color = TextGray,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(actionedRequests) { req ->
                        val isApproved = req.status == "APPROVED"
                        val statusColor = if (isApproved) Color(0xFF16A34A) else Color(0xFFDC2626)

                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSurface),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(0.8.dp, Color(0xFF25304B)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(12.dp)
                                    .fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${req.inGameName} (${req.amount.toInt()} BDT)",
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "UID: ${req.playerUid} | Method: ${req.method} | TXN: ${req.transactionId}",
                                        color = TextGray,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                                        .border(0.5.dp, statusColor, RoundedCornerShape(4.dp))
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = req.status,
                                        color = statusColor,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 9.sp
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

@Composable
fun ProfileScreen(viewModel: TournamentViewModel) {
    val loggedInUser by viewModel.loggedInUser.collectAsState()
    val authError by viewModel.authError.collectAsState()
    val authSuccess by viewModel.authSuccessMessage.collectAsState()
    val registrations by viewModel.registrations.collectAsState()
    val tournaments by viewModel.tournaments.collectAsState()

    var isRegistering by remember { mutableStateOf(false) }

    // Deposits and Top-Up state variables
    var depositAmount by remember { mutableStateOf("") }
    var depositTxnId by remember { mutableStateOf("") }
    var selectedMethod by remember { mutableStateOf("bKash") }
    var topUpMessage by remember { mutableStateOf<String?>(null) }
    var isTopUpSuccess by remember { mutableStateOf(false) }

    val myPaymentRequests by viewModel.paymentRequests.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (loggedInUser == null) {
            // SHOW LOGIN OR REGISTRATION
            if (isRegistering) {
                // REGISTRATION INTERFACE
                Text(
                    text = "CREATE PLAYER ACCOUNT",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextWhite,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Register to save progress and unlock secure login credentials.",
                    color = TextGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                var regUid by remember { mutableStateOf("") }
                var regIgn by remember { mutableStateOf("") }
                var regPhone by remember { mutableStateOf("") }
                var regPass by remember { mutableStateOf("") }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF25304B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("FREE FIRE UID", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = regUid,
                            onValueChange = { if (it.all { c -> c.isDigit() }) regUid = it },
                            placeholder = { Text("e.g. 194827401", color = TextGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("IN-GAME NAME (IGN)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = regIgn,
                            onValueChange = { regIgn = it },
                            placeholder = { Text("e.g. ALPHA_SLAYER_YT", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("PHONE / WHATSAPP NUMBER", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = regPhone,
                            onValueChange = { regPhone = it },
                            placeholder = { Text("e.g. 018XXXXXXXX", color = TextGray) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("SECRET PASSWORD", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = regPass,
                            onValueChange = { regPass = it },
                            placeholder = { Text("Enter account password", color = TextGray) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Status banners
                        authError?.let {
                            Text(
                                text = "⚠️ $it",
                                color = NeonOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        authSuccess?.let {
                            Text(
                                text = "✅ $it",
                                color = Color.Green,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.registerPlayerAccount(regUid, regIgn, regPhone, regPass) { success ->
                                    if (success) {
                                        regUid = ""
                                        regIgn = ""
                                        regPhone = ""
                                        regPass = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("CREATE ACCOUNT", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = {
                    viewModel.clearAuthMessages()
                    isRegistering = false
                }) {
                    Text("Already have a player account? Log In", color = NeonCyan, fontSize = 12.sp)
                }

            } else {
                // LOGIN INTERFACE
                Text(
                    text = "PLAYER LOGIN",
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.ExtraBold),
                    color = TextWhite,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
                Text(
                    text = "Verify your account credentials to view and manage your profile.",
                    color = TextGray,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 20.dp)
                )

                var logIdOrIgn by remember { mutableStateOf("") }
                var logPass by remember { mutableStateOf("") }

                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.2.dp, Color(0xFF25304B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("UID OR IN-GAME NAME (IGN)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = logIdOrIgn,
                            onValueChange = { logIdOrIgn = it },
                            placeholder = { Text("Enter register UID or IGN...", color = TextGray) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Text("PASSWORD", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        OutlinedTextField(
                            value = logPass,
                            onValueChange = { logPass = it },
                            placeholder = { Text("Enter account password...", color = TextGray) },
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextWhite,
                                unfocusedTextColor = TextWhite,
                                focusedBorderColor = NeonOrange,
                                unfocusedBorderColor = Color(0xFF25304B),
                                focusedContainerColor = Color(0xFF101420),
                                unfocusedContainerColor = Color(0xFF101420)
                            )
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // Status banners
                        authError?.let {
                            Text(
                                text = "❌ $it",
                                color = NeonOrange,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        authSuccess?.let {
                            Text(
                                text = "✅ $it",
                                color = Color.Green,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )
                        }

                        Button(
                            onClick = {
                                viewModel.loginPlayer(logIdOrIgn, logPass) { success ->
                                    if (success) {
                                        logIdOrIgn = ""
                                        logPass = ""
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("SECURE LOG IN", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = {
                    viewModel.clearAuthMessages()
                    isRegistering = true
                }) {
                    Text("Don't have a player account? Click here to Register", color = NeonCyan, fontSize = 12.sp)
                }
            }
        } else {
            // USER LOGGED IN - SHOW GAMER PROFILE DASHBOARD
            val user = loggedInUser!!
            
            // Check if player has registered in ANY tournament
            val myRegistrations = registrations.filter { 
                it.playerUid == user.playerUid || it.inGameName.lowercase() == user.inGameName.lowercase()
            }
            val hasRegistrationInDatabase = myRegistrations.isNotEmpty()
            val totalGamesCount = myRegistrations.size

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1A2133)),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.5.dp, if (hasRegistrationInDatabase || user.isVerified) MetallicGold else Color(0xFF25304B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    // Header avatar + Username info row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = NeonOrange.copy(alpha = 0.2f),
                            border = BorderStroke(1.5.dp, NeonOrange),
                            modifier = Modifier.size(54.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Person,
                                    contentDescription = "User Avatar",
                                    tint = NeonOrange,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = user.inGameName,
                                    color = TextWhite,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                
                                // Dynamic verification badge!
                                if (hasRegistrationInDatabase || user.isVerified) {
                                    Icon(
                                        imageVector = Icons.Filled.Star,
                                        contentDescription = "VERIFIED PLAYER",
                                        tint = MetallicGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "VERIFIED",
                                        color = MetallicGold,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.5.sp
                                    )
                                }
                            }

                            Text(
                                text = "UID ID: ${user.playerUid}",
                                color = TextGray,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                    HorizontalDivider(color = Color(0xFF25304B))
                    Spacer(modifier = Modifier.height(14.dp))

                    // Pocket balance, game stats Grid
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // WALLET CARD
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1422)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("MY WALLET", color = NeonCyan, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${user.walletBalance.toInt()} BDT", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("In-Game Cash", color = TextGray, fontSize = 9.sp)
                            }
                        }

                        // MATCHES PLAYED CARD
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F1422)),
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("GAMES PLAYED", color = NeonOrange, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("$totalGamesCount Matches", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Black)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("Active Entries", color = TextGray, fontSize = 9.sp)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    // Buttons/Actions Row: Logout only
                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Button(
                            onClick = { viewModel.logoutPlayer() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF3E3E)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("SIGN OUT PLAYER ACCOUNT", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // SECURE TOP-UP SYSTEM (bKash, Nagad, Rocket)
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.2.dp, Color(0xFF25304B)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Safe Deposit",
                            tint = NeonCyan,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "SECURE WALLET TOP-UP",
                            color = NeonCyan,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 0.5.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "To load funds, send money to +8801712345678 (Personal) via bKash/Nagad/Rocket and submit the payment details below. Balance will be added automatically upon admin confirmation.",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // METHOD SELECTION CHIPS
                    Text("SELECT PAYMENT PLATFORM", color = TextWhite, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("bKash", "Nagad", "Rocket").forEach { method ->
                            val isSelected = selectedMethod == method
                            val methodColor = when(method) {
                                "bKash" -> Color(0xFFE2125D)
                                "Nagad" -> Color(0xFFF26822)
                                "Rocket" -> Color(0xFF8C3494)
                                else -> NeonCyan
                            }
                            
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (isSelected) methodColor.copy(alpha = 0.15f) else Color(0xFF101420),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .border(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) methodColor else Color(0xFF25304B),
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    .clickable { selectedMethod = method }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = method,
                                    color = if (isSelected) TextWhite else TextGray,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // AMOUNT INPUT
                    Text("DEPOSIT AMOUNT (BDT)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = depositAmount,
                        onValueChange = { if (it.all { c -> c.isDigit() }) depositAmount = it },
                        placeholder = { Text("e.g. 500 BDT", color = TextGray) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = NeonOrange,
                            unfocusedBorderColor = Color(0xFF25304B),
                            focusedContainerColor = Color(0xFF101420),
                            unfocusedContainerColor = Color(0xFF101420)
                        )
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // TRANSACTION ID INPUT
                    Text("TRANSACTION ID (TXNID)", color = NeonCyan, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = depositTxnId,
                        onValueChange = { depositTxnId = it },
                        placeholder = { Text("Enter sender Transaction ID", color = TextGray) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = NeonOrange,
                            unfocusedBorderColor = Color(0xFF25304B),
                            focusedContainerColor = Color(0xFF101420),
                            unfocusedContainerColor = Color(0xFF101420)
                        )
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Success/error banners
                    topUpMessage?.let { msg ->
                        Text(
                            text = if (isTopUpSuccess) "✅ $msg" else "⚠️ $msg",
                            color = if (isTopUpSuccess) Color.Green else NeonOrange,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                    }

                    Button(
                        onClick = {
                            val amt = depositAmount.toDoubleOrNull() ?: 0.0
                            viewModel.submitPaymentRequest(amt, selectedMethod, depositTxnId) { success, msg ->
                                isTopUpSuccess = success
                                topUpMessage = msg
                                if (success) {
                                    depositAmount = ""
                                    depositTxnId = ""
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonCyan),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp)
                    ) {
                        Text("SUBMIT DEPOSIT DETAILS", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // USER'S DEPOSIT HISTORY
            Text(
                text = "MY TOP-UP REQUESTS",
                fontSize = 14.sp,
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            val myFilteredRequests = myPaymentRequests.filter { it.playerUid == user.playerUid }

            if (myFilteredRequests.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF25304B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "You haven't requested any wallet load transactions yet.",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                myFilteredRequests.forEach { req ->
                    val statusColor = when (req.status) {
                        "APPROVED" -> Color(0xFF16A34A)
                        "REJECTED" -> Color(0xFFDC2626)
                        else -> Color(0xFFD97706)
                    }
                    val methodColor = when(req.method) {
                        "bKash" -> Color(0xFFE2125D)
                        "Nagad" -> Color(0xFFF26822)
                        "Rocket" -> Color(0xFF8C3494)
                        else -> NeonCyan
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF25304B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .padding(12.dp)
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "${req.amount.toInt()} BDT",
                                        color = TextWhite,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(
                                        modifier = Modifier
                                            .background(methodColor.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .border(0.5.dp, methodColor, RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text(text = req.method, color = methodColor, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Text(
                                    text = "TXN: ${req.transactionId}",
                                    color = TextGray,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .background(statusColor.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                    .border(1.dp, statusColor, RoundedCornerShape(6.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = req.status,
                                    color = statusColor,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // USER'S INDIVIDUAL REGISTERED TOURNAMENTS
            Text(
                text = "MY TOURNAMENT TICKETS",
                fontSize = 14.sp,
                color = NeonCyan,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.Start)
            )
            Spacer(modifier = Modifier.height(8.dp))

            if (!hasRegistrationInDatabase) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSurface),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, Color(0xFF25304B)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier.padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "You are not registered in any Free Fire lobbies yet!\nGo to the Registrations tab to enter matches.",
                            color = TextGray,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                myRegistrations.forEach { reg ->
                    val matchDetails = tournaments.find { it.id == reg.tournamentId }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFF25304B)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = matchDetails?.title ?: "Match Room ID: ${reg.tournamentId}",
                                        color = TextWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = "Maps: ${matchDetails?.mapName ?: "Bermuda"} | Date: ${matchDetails?.dateTime ?: "Immediate"}",
                                        color = TextGray,
                                        fontSize = 10.sp,
                                        modifier = Modifier.padding(top = 2.dp)
                                    )
                                }
                                
                                // Action to cancel/delete booking
                                IconButton(
                                    onClick = { viewModel.deleteRegistration(reg.id) },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = "Delete or cancel registration",
                                        tint = NeonOrange
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))
                            HorizontalDivider(color = Color(0xFF1E2638))
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = "Trans ID: ${reg.transactionId}", color = NeonCyan, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(text = "Contact: ${reg.phoneNumber}", color = TextGray, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // DANGER ZONE - SYSTEM ACCOUNT SELF DELETION
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF33161C), RoundedCornerShape(12.dp))
                    .border(1.2.dp, Color(0xFFCF3E3E), RoundedCornerShape(12.dp))
                    .padding(16.dp)
            ) {
                var confirmDelete by remember { mutableStateOf(false) }
                
                Column {
                    Text(
                        text = "DANGER ZONE",
                        color = Color(0xFFCF3E3E),
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "You can permanently delete your player account profile. All records will be erased instantly.",
                        color = TextGray,
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    if (!confirmDelete) {
                        Button(
                            onClick = { confirmDelete = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF3E3E)),
                            shape = RoundedCornerShape(6.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("DELETE PROFILE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    viewModel.deletePlayerAccount(user.id) {
                                        confirmDelete = false
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFCF3E3E)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("CONFIRM DELETE", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { confirmDelete = false },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4B5563)),
                                shape = RoundedCornerShape(6.dp),
                                modifier = Modifier.height(36.dp)
                            ) {
                                Text("CANCEL", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
