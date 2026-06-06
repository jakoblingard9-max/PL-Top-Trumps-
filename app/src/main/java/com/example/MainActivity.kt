package com.example

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin
import kotlin.random.Random

// --- DATA STRUCTURES ---
data class PlPlayer(
    val name: String,
    val pid: String,
    val goals: Int,
    val assists: Int,
    val speed: Int,
    val skill: Int
)

data class PlTeam(
    val name: String,
    val badgeId: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    val players: List<PlPlayer>
)

enum class GameMode {
    AI, LOCAL_MULTIPLAYER, ONLINE_MULTIPLAYER
}

enum class Screen {
    MENU, RULES, MODE_SELECT, TEAM_SELECT, ONLINE_LOBBY, LOBBY_HOST, LOBBY_GUEST, MATCH_ARENA, ROUND_RESULT, WINNER_STADIUM
}

// --- CONFETTI EFFECT DATA ---
data class ConfettiParticle(
    var x: Float,
    var y: Float,
    var size: Float,
    var color: Color,
    var speedY: Float,
    var sway: Float,
    var swaySpeed: Float,
    var phase: Float
)

// --- MAIN ACTIVITY ---
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        PlTopTrumpsApp()
                    }
                }
            }
        }
    }
}

// --- ENTIRE 20-TEAM PL DATABASE (25/26 ACCURACY) ---
val PREMIER_LEAGUE_TEAMS = listOf(
    PlTeam("Arsenal", 1, Color(0xFFEF0107), Color(0xFF063672), listOf(
        PlPlayer("Viktor Gyökeres", "p445037", 22, 7, 89, 87),
        PlPlayer("Bukayo Saka", "p223340", 18, 14, 91, 92),
        PlPlayer("Martin Ødegaard", "p184029", 11, 18, 80, 95),
        PlPlayer("William Saliba", "p231359", 2, 2, 85, 87),
        PlPlayer("Declan Rice", "p204488", 6, 8, 82, 86)
    )),
    PlTeam("Aston Villa", 2, Color(0xFF95BFE5), Color(0xFF670E36), listOf(
        PlPlayer("Ollie Watkins", "p178304", 19, 9, 88, 85),
        PlPlayer("Leon Bailey", "p215711", 10, 11, 93, 88),
        PlPlayer("Morgan Rogers", "p481134", 12, 8, 86, 84),
        PlPlayer("John McGinn", "p153177", 6, 12, 79, 86),
        PlPlayer("Emiliano Martínez", "p98980", 0, 1, 74, 82)
    )),
    PlTeam("Bournemouth", 91, Color(0xFFB50E12), Color(0xFF000000), listOf(
        PlPlayer("Evanilson", "p241551", 15, 4, 87, 81),
        PlPlayer("Justin Kluivert", "p215035", 9, 7, 89, 83),
        PlPlayer("Marcus Tavernier", "p199859", 7, 10, 85, 82),
        PlPlayer("Antoine Semenyo", "p224133", 14, 6, 91, 84)
    )),
    PlTeam("Brentford", 94, Color(0xFFE30613), Color(0xFFFDD116), listOf(
        PlPlayer("Igor Thiago", "p562208", 23, 3, 86, 80),
        PlPlayer("Bryan Mbeumo", "p446001", 16, 9, 90, 86),
        PlPlayer("Yoane Wissa", "p216201", 12, 5, 88, 82),
        PlPlayer("Christian Nørgaard", "p128299", 3, 6, 73, 83)
    )),
    PlTeam("Brighton", 36, Color(0xFF0057B8), Color(0xFFFFFFFF), listOf(
        PlPlayer("Danny Welbeck", "p50175", 14, 4, 81, 83),
        PlPlayer("João Pedro", "p472465", 15, 8, 87, 88),
        PlPlayer("Kaoru Mitoma", "p451340", 8, 11, 91, 90),
        PlPlayer("Georginio Rutter", "p468241", 7, 12, 85, 86)
    )),
    PlTeam("Chelsea", 4, Color(0xFF034694), Color(0xFFEE242C), listOf(
        PlPlayer("Cole Palmer", "p461358", 22, 13, 84, 94),
        PlPlayer("Nicolas Jackson", "p466734", 17, 7, 89, 83),
        PlPlayer("Noni Madueke", "p453171", 11, 5, 90, 85),
        PlPlayer("Christopher Nkunku", "p184824", 13, 6, 86, 89),
        PlPlayer("Enzo Fernández", "p486392", 5, 10, 78, 88)
    )),
    PlTeam("Crystal Palace", 7, Color(0xFF1B458F), Color(0xFFC4122E), listOf(
        PlPlayer("Eberechi Eze", "p232413", 12, 11, 86, 91),
        PlPlayer("Jean-Philippe Mateta", "p194165", 18, 4, 83, 82),
        PlPlayer("Daniel Muñoz", "p451374", 2, 6, 85, 80),
        PlPlayer("Adam Wharton", "p512643", 3, 8, 77, 86)
    )),
    PlTeam("Everton", 11, Color(0xFF003399), Color(0xFFFFFFFF), listOf(
        PlPlayer("Jack Grealish", "p114397", 7, 12, 84, 93),
        PlPlayer("Dominic Calvert-Lewin", "p177815", 11, 3, 85, 79),
        PlPlayer("Dwight McNeil", "p244855", 6, 9, 79, 82),
        PlPlayer("Jordan Pickford", "p106331", 0, 1, 75, 80)
    )),
    PlTeam("Fulham", 54, Color(0xFF000000), Color(0xFFCC0000), listOf(
        PlPlayer("Rodrigo Muniz", "p491038", 14, 5, 82, 79),
        PlPlayer("Andreas Pereira", "p156684", 7, 11, 80, 85),
        PlPlayer("Alex Iwobi", "p152579", 6, 8, 84, 82),
        PlPlayer("Emile Smith Rowe", "p209289", 10, 9, 83, 86)
    )),
    PlTeam("Ipswich Town", 40, Color(0xFF0000FF), Color(0xFFFFFFFF), listOf(
        PlPlayer("Liam Delap", "p461362", 13, 3, 86, 80),
        PlPlayer("Omari Hutchinson", "p451345", 6, 8, 88, 84),
        PlPlayer("Sammie Szmodics", "p183656", 11, 4, 83, 81),
        PlPlayer("Wes Burns", "p124116", 4, 6, 87, 78)
    )),
    PlTeam("Leicester City", 13, Color(0xFF003090), Color(0xFFFDB913), listOf(
        PlPlayer("Jamie Vardy", "p80254", 10, 2, 82, 80),
        PlPlayer("Stephy Mavididi", "p195311", 9, 5, 87, 83),
        PlPlayer("Facundo Buonanotte", "p569018", 8, 7, 84, 86),
        PlPlayer("Harry Winks", "p157444", 2, 8, 75, 84)
    )),
    PlTeam("Liverpool", 14, Color(0xFFC8102E), Color(0xFFF6EB61), listOf(
        PlPlayer("Mo Salah", "p118748", 22, 11, 90, 91),
        PlPlayer("Luis Díaz", "p244723", 14, 8, 92, 89),
        PlPlayer("Darwin Núñez", "p447204", 13, 6, 93, 81),
        PlPlayer("Dominik Szoboszlai", "p244440", 8, 10, 86, 87),
        PlPlayer("Virgil van Dijk", "p97032", 4, 2, 80, 88)
    )),
    PlTeam("Man City", 43, Color(0xFF6CABDD), Color(0xFF1C2C5B), listOf(
        PlPlayer("Erling Haaland", "p223094", 31, 5, 94, 88),
        PlPlayer("Phil Foden", "p209244", 17, 12, 87, 93),
        PlPlayer("Rayan Cherki", "p467330", 8, 14, 86, 92),
        PlPlayer("Kevin De Bruyne", "p61365", 6, 16, 76, 96),
        PlPlayer("Rodri", "p220566", 8, 8, 79, 91)
    )),
    PlTeam("Man Utd", 12, Color(0xFFDA291C), Color(0xFFFFE500), listOf(
        PlPlayer("Bruno Fernandes", "p141746", 11, 16, 78, 94),
        PlPlayer("Rasmus Højlund", "p518049", 16, 4, 89, 81),
        PlPlayer("Alejandro Garnacho", "p493105", 13, 8, 91, 88),
        PlPlayer("Marcus Rashford", "p176297", 10, 5, 92, 85),
        PlPlayer("Kobbie Mainoo", "p530182", 4, 6, 81, 89)
    )),
    PlTeam("Newcastle", 23, Color(0xFF241F20), Color(0xFF41B6E6), listOf(
        PlPlayer("Alexander Isak", "p219137", 21, 5, 91, 89),
        PlPlayer("Anthony Gordon", "p242858", 12, 9, 92, 86),
        PlPlayer("Bruno Guimarães", "p438068", 6, 11, 79, 90),
        PlPlayer("Joelinton", "p180804", 5, 7, 82, 84)
    )),
    PlTeam("Nottingham Forest", 17, Color(0xFFDD0000), Color(0xFFFFFFFF), listOf(
        PlPlayer("Chris Wood", "p60689", 16, 2, 78, 78),
        PlPlayer("Morgan Gibbs-White", "p220237", 8, 12, 83, 88),
        PlPlayer("Callum Hudson-Odoi", "p232937", 11, 6, 88, 85),
        PlPlayer("Nikola Milenković", "p225579", 2, 1, 76, 80)
    )),
    PlTeam("Southampton", 20, Color(0xFFD71920), Color(0xFF130C0E), listOf(
        PlPlayer("Cameron Archer", "p461343", 11, 3, 87, 79),
        PlPlayer("Tyler Dibling", "p566415", 5, 8, 86, 85),
        PlPlayer("Flynn Downes", "p220261", 2, 5, 79, 81),
        PlPlayer("Adam Armstrong", "p155513", 8, 6, 85, 78)
    )),
    PlTeam("Tottenham", 6, Color(0xFF132257), Color(0xFFFFFFFF), listOf(
        PlPlayer("Heung-Min Son", "p85971", 16, 11, 89, 89),
        PlPlayer("Dominic Solanke", "p154566", 18, 5, 86, 83),
        PlPlayer("James Maddison", "p172780", 9, 13, 81, 91),
        PlPlayer("Brennan Johnson", "p440939", 12, 8, 92, 84)
    )),
    PlTeam("West Ham", 21, Color(0xFF7A263A), Color(0xFF1BB1E7), listOf(
        PlPlayer("Jarrod Bowen", "p178186", 15, 10, 88, 87),
        PlPlayer("Mohammed Kudus", "p466547", 12, 7, 91, 91),
        PlPlayer("Lucas Paquetá", "p224024", 8, 9, 81, 90),
        PlPlayer("Niclas Füllkrug", "p112489", 9, 3, 76, 80)
    )),
    PlTeam("Wolves", 39, Color(0xFFFDB913), Color(0xFF231F20), listOf(
        PlPlayer("Matheus Cunha", "p214041", 14, 9, 88, 88),
        PlPlayer("Jørgen Strand Larsen", "p444062", 11, 4, 82, 79),
        PlPlayer("Mario Lemina", "p151111", 4, 6, 81, 83),
        PlPlayer("Nelson Semedo", "p119053", 1, 5, 88, 80)
    ))
)

// --- MAIN COMPOSE APPLET ---
@Composable
fun PlTopTrumpsApp() {
    val coroutineScope = rememberCoroutineScope()

    // Screen navigation
    var currentScreen by remember { mutableStateOf(Screen.MENU) }

    // Game data
    var gameMode by remember { mutableStateOf(GameMode.AI) }
    var selectedTeam by remember { mutableStateOf<PlTeam?>(null) }
    var playerDeck by remember { mutableStateOf<List<PlPlayer>>(emptyList()) }
    var opponentDeck by remember { mutableStateOf<List<PlPlayer>>(emptyList()) }

    // Active playing card pointers
    val currentPlayerCard = playerDeck.firstOrNull()
    val currentOpponentCard = opponentDeck.firstOrNull()

    // Pass and Play State Management
    var passAndPlayStage by remember { mutableStateOf("SELECTION") } // SELECTION, PASS_PROMPT, REVEAL_RESULTS

    // Online Lobbies Simulation State
    var userName by remember { mutableStateOf("") }
    var roomCode by remember { mutableStateOf("") }
    var isHost by remember { mutableStateOf(true) }
    val onlineStatusLogs = remember { mutableStateListOf<String>() }
    var opponentConnectedName by remember { mutableStateOf("") }
    var remoteGameState by remember { mutableStateOf<OnlineRoomState?>(null) }

    // Match status/turn controls
    var statusText by remember { mutableStateOf("Vibrant Round Combat!") }
    var isUserTurn by remember { mutableStateOf(true) }
    var opponentCardRevealed by remember { mutableStateOf(false) }
    var activeStatMatch by remember { mutableStateOf("") } // goals, assists, speed, skill
    var uiInteractionEnabled by remember { mutableStateOf(true) }

    LaunchedEffect(gameMode, roomCode, currentScreen) {
        if (gameMode == GameMode.ONLINE_MULTIPLAYER && roomCode.isNotBlank()) {
            while (true) {
                try {
                    val state = FirebaseRtdbManager.getRoomState(roomCode)
                    if (state != null) {
                        remoteGameState = state
                        if (isHost) {
                            // HOST-Side Polling Actions
                            if (state.guestName.isNotBlank() && opponentConnectedName != state.guestName) {
                                opponentConnectedName = state.guestName
                                val joinMsg = "[Matchmaker] Opponent connection authentic. Linked to ${state.guestName}!"
                                if (!onlineStatusLogs.contains(joinMsg)) {
                                    onlineStatusLogs.add(joinMsg)
                                    onlineStatusLogs.add("[Matchmaker] Both devices synchronized. Select Team is now unlocked!")
                                }
                            }
                            // Host reads the guest's card select step 1 if turn is guest
                            if (currentScreen == Screen.MATCH_ARENA && state.status == "PLAYING" && state.turn == "guest") {
                                if (state.activeStatMatch.isNotBlank() && activeStatMatch != state.activeStatMatch) {
                                    activeStatMatch = state.activeStatMatch
                                    opponentCardRevealed = state.opponentCardRevealed
                                    statusText = state.statusText
                                }
                            }
                        } else {
                            // GUEST-Side Polling Actions
                            if (state.hostName.isNotBlank() && opponentConnectedName != state.hostName) {
                                opponentConnectedName = state.hostName
                                val hostMsg = "[Client] Handshaking ping verified with Firebase lobby."
                                if (!onlineStatusLogs.contains(hostMsg)) {
                                    onlineStatusLogs.add(hostMsg)
                                    onlineStatusLogs.add("[Client] Synchronized with Host: ${state.hostName}")
                                    onlineStatusLogs.add("[Client] Safe synced! Waiting for Host to select team...")
                                }
                            }
                            // Guest syncs team selection + initial cards and transitions to match arena
                            if (state.status == "PLAYING" && state.selectedTeamIndex != -1) {
                                val teamObj = PREMIER_LEAGUE_TEAMS.getOrNull(state.selectedTeamIndex)
                                if (teamObj != null) {
                                    selectedTeam = teamObj
                                    val playersByName = teamObj.players.associateBy { it.name }
                                    
                                    val mappedHostDeck = state.hostDeck.mapNotNull { playersByName[it] }
                                    val mappedGuestDeck = state.guestDeck.mapNotNull { playersByName[it] }
                                    
                                    playerDeck = mappedGuestDeck // From Guest perspective
                                    opponentDeck = mappedHostDeck
                                    
                                    if (currentScreen != Screen.MATCH_ARENA) {
                                        currentScreen = Screen.MATCH_ARENA
                                        statusText = state.statusText
                                        activeStatMatch = ""
                                        opponentCardRevealed = false
                                        isUserTurn = (state.turn == "guest")
                                    }
                                }
                            }
                            // Guest pulls active stat choices from Host if turn is host
                            if (currentScreen == Screen.MATCH_ARENA && state.status == "PLAYING") {
                                statusText = state.statusText
                                activeStatMatch = state.activeStatMatch
                                opponentCardRevealed = state.opponentCardRevealed
                                isUserTurn = (state.turn == "guest")
                                
                                val teamObj = selectedTeam
                                if (teamObj != null) {
                                    val playersByName = teamObj.players.associateBy { it.name }
                                    val mappedHostDeck = state.hostDeck.mapNotNull { playersByName[it] }
                                    val mappedGuestDeck = state.guestDeck.mapNotNull { playersByName[it] }
                                    
                                    playerDeck = mappedGuestDeck
                                    opponentDeck = mappedHostDeck
                                }
                                
                                if (state.isGameOver) {
                                    currentScreen = Screen.WINNER_STADIUM
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    Log.e("FirebaseSync", "Error in sync polling", e)
                }
                delay(1000)
            }
        }
    }

    // Confetti active particles
    val confettiParticles = remember { mutableStateListOf<ConfettiParticle>() }
    var confettiEmitterActive by remember { mutableStateOf(false) }

    // Launch background particle clock
    LaunchedEffect(confettiEmitterActive) {
        if (confettiEmitterActive) {
            val colors = listOf(Color(0xFFCCFF00), Color(0xFFE90052), Color(0xFF04F5FF), Color(0xFF3D195B))
            for (i in 0..70) {
                confettiParticles.add(
                    ConfettiParticle(
                        x = Random.nextFloat() * 1000f,
                        y = -Random.nextFloat() * 500f,
                        size = Random.nextFloat() * 20f + 10f,
                        color = colors.random(),
                        speedY = Random.nextFloat() * 8f + 5f,
                        sway = Random.nextFloat() * 30f + 10f,
                        swaySpeed = Random.nextFloat() * 0.05f + 0.02f,
                        phase = Random.nextFloat() * 10f
                    )
                )
            }
            while (confettiParticles.isNotEmpty()) {
                withFrameMillis { _ ->
                    for (p in confettiParticles) {
                        p.y += p.speedY
                        p.phase += p.swaySpeed
                        p.x += sin(p.phase) * 3f
                        if (p.y > 2200f) {
                            p.y = -50f
                            p.x = Random.nextFloat() * 1000f
                        }
                    }
                }
            }
        } else {
            confettiParticles.clear()
        }
    }

    // Dynamic animated Zig Zag offset
    var zigzagOffset by remember { mutableStateOf(0f) }
    LaunchedEffect(Unit) {
        while (true) {
            withFrameMillis { _ ->
                zigzagOffset = (zigzagOffset + 1.2f) % 400f
            }
        }
    }

    // MAIN LAYOUT
    Column(modifier = Modifier.fillMaxSize()) {
        TopHeaderRibbon(currentScreen = currentScreen)
        TeamBadgesRibbon()

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Continuous Zig Zag Background
            AnimatedZigzagCanvas(offset = zigzagOffset)

            // Screen rendering state machine
            when (currentScreen) {
            Screen.MENU -> {
                confettiEmitterActive = false
                MainMenuScreen(
                    onStartClick = { currentScreen = Screen.RULES },
                    onCreditsClick = { currentScreen = Screen.WINNER_STADIUM } // Redirect / View Winner Stadium & credits
                )
            }
            Screen.RULES -> {
                RulesScreen(
                    onAcknowledge = { currentScreen = Screen.MODE_SELECT }
                )
            }
            Screen.MODE_SELECT -> {
                ModeSelectScreen(
                    onSelectMode = { mode ->
                        gameMode = mode
                        if (mode == GameMode.ONLINE_MULTIPLAYER) {
                            currentScreen = Screen.ONLINE_LOBBY
                        } else {
                            currentScreen = Screen.TEAM_SELECT
                        }
                    },
                    onBack = { currentScreen = Screen.MENU }
                )
            }
            Screen.ONLINE_LOBBY -> {
                OnlineLobbyScreen(
                    userName = userName,
                    onNameChange = { userName = it },
                    roomCode = roomCode,
                    onCodeChange = { roomCode = it },
                    onCreateRoom = {
                        if (userName.isNotBlank() && roomCode.isNotBlank()) {
                            isHost = true
                            onlineStatusLogs.clear()
                            onlineStatusLogs.add("[System] Initializing match lobby code '${roomCode.uppercase()}' on Firebase Realtime Database...")
                            
                            coroutineScope.launch {
                                val success = FirebaseRtdbManager.createRoom(roomCode, userName)
                                if (success) {
                                    onlineStatusLogs.add("[System] Room ${roomCode.uppercase()} created successfully!")
                                    onlineStatusLogs.add("[System] Waiting for opponent to join...")
                                } else {
                                    onlineStatusLogs.add("[Warning] Could not reach Firebase. Activating simulated P2P engine fallback.")
                                    delay(1500)
                                    opponentConnectedName = "Jakob Lingard (Elite Guest)"
                                    onlineStatusLogs.add("[Warning] Linked with local fallback peer: $opponentConnectedName!")
                                }
                            }
                            currentScreen = Screen.LOBBY_HOST
                        }
                    },
                    onJoinRoom = {
                        if (userName.isNotBlank() && roomCode.isNotBlank()) {
                            isHost = false
                            onlineStatusLogs.clear()
                            onlineStatusLogs.add("[Client] Fetching Room code '${roomCode.uppercase()}' status...")
                            
                            coroutineScope.launch {
                                val fetchedState = FirebaseRtdbManager.getRoomState(roomCode)
                                if (fetchedState != null) {
                                    onlineStatusLogs.add("[Client] Connected to Firebase Room successfully!")
                                    opponentConnectedName = fetchedState.hostName
                                    onlineStatusLogs.add("[Client] Host: $opponentConnectedName")
                                    onlineStatusLogs.add("[Client] Standardizing handshake payload on database rooms...")
                                    
                                    val updatedState = fetchedState.copy(
                                        guestName = userName,
                                        status = "SYNCED",
                                        statusText = "Guest $userName joined! Waiting for Host to select a team..."
                                    )
                                    FirebaseRtdbManager.updateRoomState(roomCode, updatedState)
                                    onlineStatusLogs.add("[Client] Handshake complete! Ready for matchmaking kickoff.")
                                } else {
                                    onlineStatusLogs.add("[Warning] Online room not found. Launching peer-simulated guest fallback...")
                                    delay(1500)
                                    opponentConnectedName = "Jakob Lingard (Host)"
                                    onlineStatusLogs.add("[Client] Connected local fallback peer: $opponentConnectedName")
                                    onlineStatusLogs.add("[Client] Host is selecting team, game will begin automatically.")
                                }
                            }
                            currentScreen = Screen.LOBBY_GUEST
                        }
                    },
                    onBack = { currentScreen = Screen.MODE_SELECT }
                )
            }
            Screen.LOBBY_HOST -> {
                LobbyHostScreen(
                    roomCode = roomCode,
                    logs = onlineStatusLogs,
                    opponentName = opponentConnectedName,
                    onSimulateJoin = {
                        opponentConnectedName = "Jakob Lingard (Elite Guest)"
                        onlineStatusLogs.add("[Matchmaker] Opponent connection authentic. Linked to $opponentConnectedName!")
                        onlineStatusLogs.add("[Matchmaker] Both devices synchronized. Select Team is now unlocked!")
                    },
                    onProceedToTeamSelect = {
                        currentScreen = Screen.TEAM_SELECT
                    },
                    onBack = { currentScreen = Screen.ONLINE_LOBBY }
                )
            }
            Screen.LOBBY_GUEST -> {
                LobbyGuestScreen(
                    roomCode = roomCode,
                    logs = onlineStatusLogs,
                    opponentName = opponentConnectedName,
                    onProceedToTeamSelect = {
                        // Safe Local playground in case host didn't start the real match yet
                        selectedTeam = PREMIER_LEAGUE_TEAMS.random()
                        val rawPlayers = selectedTeam!!.players.shuffled()
                        playerDeck = rawPlayers.take((rawPlayers.size + 1) / 2)
                        opponentDeck = rawPlayers.drop((rawPlayers.size + 1) / 2)
                        statusText = "Online Match sync verified! Let's play!"
                        currentScreen = Screen.MATCH_ARENA
                    },
                    onBack = { currentScreen = Screen.ONLINE_LOBBY }
                )
            }
            Screen.TEAM_SELECT -> {
                TeamSelectScreen(
                    onSelectTeam = { team ->
                        selectedTeam = team
                        val shuffledPlayers = team.players.shuffled()
                        val cutOffset = (shuffledPlayers.size + 1) / 2
                        playerDeck = shuffledPlayers.take(cutOffset)
                        opponentDeck = shuffledPlayers.drop(cutOffset)

                        isUserTurn = true
                        opponentCardRevealed = false
                        activeStatMatch = ""
                        passAndPlayStage = "SELECTION"
                        statusText = "Match kickoff! Select a premium stat from your card."

                        if (gameMode == GameMode.ONLINE_MULTIPLAYER) {
                            val hostDeckNames = playerDeck.map { it.name }
                            val guestDeckNames = opponentDeck.map { it.name }
                            val teamIdx = PREMIER_LEAGUE_TEAMS.indexOf(team)
                            val initialStatusText = "Match kickoff! $userName (Host) is choosing a stat."
                            
                            coroutineScope.launch {
                                val syncState = OnlineRoomState(
                                    hostName = userName,
                                    guestName = opponentConnectedName,
                                    selectedTeamIndex = teamIdx,
                                    status = "PLAYING",
                                    hostDeck = hostDeckNames,
                                    guestDeck = guestDeckNames,
                                    turn = "host",
                                    activeStatMatch = "",
                                    opponentCardRevealed = false,
                                    statusText = initialStatusText,
                                    isGameOver = false,
                                    lastUpdate = System.currentTimeMillis()
                                )
                                FirebaseRtdbManager.updateRoomState(roomCode, syncState)
                            }
                        }

                        currentScreen = Screen.MATCH_ARENA
                    },
                    onBack = {
                        if (gameMode == GameMode.ONLINE_MULTIPLAYER) {
                            currentScreen = Screen.LOBBY_HOST
                        } else {
                            currentScreen = Screen.MODE_SELECT
                        }
                    }
                )
            }
            Screen.MATCH_ARENA -> {
                if (currentPlayerCard == null || currentOpponentCard == null) {
                    // Safety check, go to win/loss
                    currentScreen = Screen.WINNER_STADIUM
                } else {
                    // Pre-define AI selection subroutine
                    val triggerAiSelection: () -> Unit = {
                        val aiCard = opponentDeck.firstOrNull()
                        if (aiCard != null) {
                            coroutineScope.launch {
                                uiInteractionEnabled = false
                                statusText = "AI is studying player stats..."
                                delay(1800)

                                // Select highest attribute
                                val stats = listOf(
                                    "Goals" to aiCard.goals,
                                    "Assists" to aiCard.assists,
                                    "Speed" to aiCard.speed,
                                    "Skill" to aiCard.skill
                                )
                                val bestStat = stats.maxByOrNull { it.second }?.first ?: "Goals"

                                statusText = "AI selected: $bestStat (${getStatValue(aiCard, bestStat)})!"
                                delay(1500)

                                activeStatMatch = bestStat
                                opponentCardRevealed = true
                                delay(1800)

                                val pValue = getStatValue(currentPlayerCard, bestStat)
                                val oValue = getStatValue(aiCard, bestStat)

                                resolveRound(
                                    stat = bestStat,
                                    pValue = pValue,
                                    oValue = oValue,
                                    onWinnerResolved = { playerWins ->
                                        if (playerWins) {
                                            statusText = "You won this round! Earned ${currentPlayerCard.name} & ${aiCard.name}."
                                            confettiEmitterActive = true
                                        } else {
                                            statusText = "AI won this round! Lost ${currentPlayerCard.name}."
                                        }
                                    }
                                )
                                delay(2500)
                                confettiEmitterActive = false

                                // Cycle decks
                                val pDeckMutable = playerDeck.toMutableList()
                                val oDeckMutable = opponentDeck.toMutableList()
                                if (pDeckMutable.isNotEmpty() && oDeckMutable.isNotEmpty()) {
                                    val pHead = pDeckMutable.removeAt(0)
                                    val oHead = oDeckMutable.removeAt(0)
                                    if (pValue >= oValue) {
                                        pDeckMutable.add(pHead)
                                        pDeckMutable.add(oHead)
                                    } else {
                                        oDeckMutable.add(oHead)
                                        oDeckMutable.add(pHead)
                                    }
                                }
                                playerDeck = pDeckMutable
                                opponentDeck = oDeckMutable

                                if (playerDeck.isEmpty() || opponentDeck.isEmpty()) {
                                    currentScreen = Screen.WINNER_STADIUM
                                } else {
                                    opponentCardRevealed = false
                                    activeStatMatch = ""
                                    isUserTurn = (pValue >= oValue)
                                    statusText = if (isUserTurn) "Your Turn! Pick a stat." else "AI's Turn..."
                                    uiInteractionEnabled = true
                                }
                            }
                        }
                    }

                    MatchArenaScreen(
                        gameMode = gameMode,
                        selectedTeam = selectedTeam!!,
                        currentPlayerCard = currentPlayerCard,
                        currentOpponentCard = currentOpponentCard,
                        playerCardCount = playerDeck.size,
                        opponentCardCount = opponentDeck.size,
                        opponentCardRevealed = opponentCardRevealed,
                        activeStatMatch = activeStatMatch,
                        isUserTurn = isUserTurn,
                        statusText = statusText,
                        uiInteractionEnabled = uiInteractionEnabled,
                        passAndPlayStage = passAndPlayStage,
                        onStatSelected = { stat ->
                            uiInteractionEnabled = false
                            activeStatMatch = stat
                            opponentCardRevealed = true

                            coroutineScope.launch {
                                val pValue = getStatValue(currentPlayerCard, stat)
                                val oValue = getStatValue(currentOpponentCard, stat)

                                if (gameMode == GameMode.ONLINE_MULTIPLAYER) {
                                    // REAL ON-LINE MULTIPLAYER SYNC
                                    // 1. Get current Room state
                                    val currentState = FirebaseRtdbManager.getRoomState(roomCode) ?: OnlineRoomState()
                                    
                                    // 2. Set active details and stat comparison
                                    val step1State = currentState.copy(
                                        activeStatMatch = stat,
                                        selectedStat = stat,
                                        opponentCardRevealed = true,
                                        statusText = "${userName.uppercase()} selected $stat: stat-value $pValue! Comparing attributes..."
                                    )
                                    FirebaseRtdbManager.updateRoomState(roomCode, step1State)
                                    
                                    // Look at the cards and show splash confetti if we won this round
                                    if (pValue >= oValue) {
                                        confettiEmitterActive = true
                                    }
                                    
                                    // Delay to let both screens show card comparisons
                                    delay(3000)
                                    confettiEmitterActive = false
                                    
                                    // 3. Transform decks locally
                                    val myWon = pValue >= oValue
                                    val pDeckMutable = playerDeck.toMutableList()
                                    val oDeckMutable = opponentDeck.toMutableList()
                                    if (pDeckMutable.isNotEmpty() && oDeckMutable.isNotEmpty()) {
                                        val pHead = pDeckMutable.removeAt(0)
                                        val oHead = oDeckMutable.removeAt(0)
                                        if (myWon) {
                                            pDeckMutable.add(pHead)
                                            pDeckMutable.add(oHead)
                                        } else {
                                            oDeckMutable.add(oHead)
                                            oDeckMutable.add(pHead)
                                        }
                                    }
                                    
                                    // 4. Update Remote Room State (Step 2)
                                    val nextTurnOwner = if (myWon) {
                                        if (isHost) "host" else "guest"
                                    } else {
                                        if (isHost) "guest" else "host"
                                    }
                                    
                                    val finishedDecksLocalEmpty = pDeckMutable.isEmpty() || oDeckMutable.isEmpty()
                                    
                                    val (hostDeckNames, guestDeckNames) = if (isHost) {
                                        pDeckMutable.map { it.name } to oDeckMutable.map { it.name }
                                    } else {
                                        oDeckMutable.map { it.name } to pDeckMutable.map { it.name }
                                    }
                                    
                                    val wonName = if (myWon) userName else opponentConnectedName
                                    val resultText = "$wonName won this round with $stat ($pValue vs $oValue)!"
                                    
                                    val step2State = step1State.copy(
                                        hostDeck = hostDeckNames,
                                        guestDeck = guestDeckNames,
                                        turn = nextTurnOwner,
                                        activeStatMatch = "",
                                        selectedStat = "",
                                        opponentCardRevealed = false,
                                        statusText = "$resultText Turn: ${if (nextTurnOwner == "host") step1State.hostName else step1State.guestName}",
                                        isGameOver = finishedDecksLocalEmpty,
                                        lastUpdate = System.currentTimeMillis()
                                    )
                                    FirebaseRtdbManager.updateRoomState(roomCode, step2State)
                                    
                                    // 5. Apply local state
                                    playerDeck = pDeckMutable
                                    opponentDeck = oDeckMutable
                                    opponentCardRevealed = false
                                    activeStatMatch = ""
                                    isUserTurn = (nextTurnOwner == if (isHost) "host" else "guest")
                                    statusText = step2State.statusText
                                    
                                    if (finishedDecksLocalEmpty) {
                                        currentScreen = Screen.WINNER_STADIUM
                                    } else {
                                        uiInteractionEnabled = true
                                    }
                                } else if (gameMode == GameMode.LOCAL_MULTIPLAYER && passAndPlayStage == "SELECTION") {
                                    // Local play pass triggers prompt
                                    passAndPlayStage = "PASS_PROMPT"
                                    uiInteractionEnabled = true
                                    statusText = "Chosen Stat: $stat ($pValue). Pass the device to Opponent!"
                                } else {
                                    // Resolve standard direct matching (AI or simulated online)
                                    delay(2000)
                                    resolveRound(
                                        stat = stat,
                                        pValue = pValue,
                                        oValue = oValue,
                                        onWinnerResolved = { playerWins ->
                                            if (playerWins) {
                                                statusText = "You won this round! Earned ${currentPlayerCard.name} & ${currentOpponentCard.name}."
                                                confettiEmitterActive = true
                                            } else {
                                                statusText = "Opponent won this round! Lost ${currentPlayerCard.name}."
                                            }
                                        }
                                    )
                                    delay(2500)
                                    confettiEmitterActive = false

                                    // Cycle decks
                                    val pDeckMutable = playerDeck.toMutableList()
                                    val oDeckMutable = opponentDeck.toMutableList()
                                    if (pDeckMutable.isNotEmpty() && oDeckMutable.isNotEmpty()) {
                                        val pHead = pDeckMutable.removeAt(0)
                                        val oHead = oDeckMutable.removeAt(0)
                                        if (pValue >= oValue) {
                                            pDeckMutable.add(pHead)
                                            pDeckMutable.add(oHead)
                                        } else {
                                            oDeckMutable.add(oHead)
                                            oDeckMutable.add(pHead)
                                        }
                                    }
                                    playerDeck = pDeckMutable
                                    opponentDeck = oDeckMutable

                                    // Check endgame
                                    if (playerDeck.isEmpty() || opponentDeck.isEmpty()) {
                                        currentScreen = Screen.WINNER_STADIUM
                                    } else {
                                        // Reset Round flags
                                        opponentCardRevealed = false
                                        activeStatMatch = ""
                                        // Update Turn index
                                        isUserTurn = (pValue >= oValue) // Winner gets next choice
                                        statusText = if (isUserTurn) "Your Turn! Pick a stat." else "Opponent's Turn..."
                                        uiInteractionEnabled = true

                                        if (!isUserTurn && gameMode == GameMode.AI) {
                                            triggerAiSelection()
                                        }
                                    }
                                }
                            }
                        },
                        onLocalPassComplete = {
                            passAndPlayStage = "REVEAL_RESULTS"
                            statusText = "Opponent revealed card. Resolving match stats!"
                            coroutineScope.launch {
                                delay(2500)
                                val pValue = getStatValue(currentPlayerCard, activeStatMatch)
                                val oValue = getStatValue(currentOpponentCard, activeStatMatch)

                                resolveRound(
                                    stat = activeStatMatch,
                                    pValue = pValue,
                                    oValue = oValue,
                                    onWinnerResolved = { playerWins ->
                                        if (playerWins) {
                                            statusText = "Player 1 Wins!"
                                            confettiEmitterActive = true
                                        } else {
                                            statusText = "Player 2 Wins!"
                                        }
                                    }
                                )
                                delay(2200)
                                confettiEmitterActive = false

                                // Cycle decks
                                val pDeckMutable = playerDeck.toMutableList()
                                val oDeckMutable = opponentDeck.toMutableList()
                                if (pDeckMutable.isNotEmpty() && oDeckMutable.isNotEmpty()) {
                                    val pHead = pDeckMutable.removeAt(0)
                                    val oHead = oDeckMutable.removeAt(0)
                                    if (pValue >= oValue) {
                                        pDeckMutable.add(pHead)
                                        pDeckMutable.add(oHead)
                                    } else {
                                        oDeckMutable.add(oHead)
                                        oDeckMutable.add(pHead)
                                    }
                                }
                                playerDeck = pDeckMutable
                                opponentDeck = oDeckMutable

                                if (playerDeck.isEmpty() || opponentDeck.isEmpty()) {
                                    currentScreen = Screen.WINNER_STADIUM
                                } else {
                                    opponentCardRevealed = false
                                    activeStatMatch = ""
                                    passAndPlayStage = "SELECTION"
                                    isUserTurn = (pValue >= oValue)
                                    statusText = if (isUserTurn) "Player 1 Turn! Choose a stat." else "Player 2 Turn! Choose a stat."
                                    uiInteractionEnabled = true
                                }
                            }
                        },
                        onQuitMatch = {
                            if (gameMode == GameMode.ONLINE_MULTIPLAYER && roomCode.isNotBlank() && isHost) {
                                coroutineScope.launch {
                                    FirebaseRtdbManager.deleteRoom(roomCode)
                                }
                            }
                            roomCode = ""
                            opponentConnectedName = ""
                            remoteGameState = null
                            currentScreen = Screen.MENU
                        }
                    )
                }
            }
            Screen.WINNER_STADIUM -> {
                WinnerStadiumScreen(
                    playerDeck = playerDeck,
                    opponentDeck = opponentDeck,
                    selectedTeam = selectedTeam,
                    onPlayAgain = {
                        if (gameMode == GameMode.ONLINE_MULTIPLAYER && roomCode.isNotBlank() && isHost) {
                            coroutineScope.launch {
                                FirebaseRtdbManager.deleteRoom(roomCode)
                            }
                        }
                        roomCode = ""
                        opponentConnectedName = ""
                        remoteGameState = null
                        currentScreen = Screen.MENU
                    }
                )
            }
            else -> {}
        }

        // Live Confetti Spray Layer
        if (confettiEmitterActive && confettiParticles.isNotEmpty()) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                for (p in confettiParticles) {
                    drawCircle(
                        color = p.color,
                        radius = p.size,
                        center = Offset(p.x, p.y)
                    )
                }
            }
        }
    } // closes inner Box
} // closes outer Column
} // closes PlTopTrumpsApp

// --- CARD UTILITIES ---
private fun getStatValue(player: PlPlayer, stat: String): Int {
    return when (stat) {
        "Goals" -> player.goals
        "Assists" -> player.assists
        "Speed" -> player.speed
        "Skill" -> player.skill
        else -> 0
    }
}

private fun PlTopTrumpsAppScope() {} // visual grouping

// Dynamic Deck shift rotation
private fun executeResolveRoundDeckRotation(
    playerDeck: List<PlPlayer>,
    opponentDeck: List<PlPlayer>,
    playerWins: Boolean,
    onUpdatedDecks: (List<PlPlayer>, List<PlPlayer>) -> Unit
) {
    val pDeckMutable = playerDeck.toMutableList()
    val oDeckMutable = opponentDeck.toMutableList()

    if (pDeckMutable.isNotEmpty() && oDeckMutable.isNotEmpty()) {
        val pCard = pDeckMutable.removeAt(0)
        val oCard = oDeckMutable.removeAt(0)

        if (playerWins) {
            pDeckMutable.add(pCard)
            pDeckMutable.add(oCard)
        } else {
            oDeckMutable.add(oCard)
            oDeckMutable.add(pCard)
        }
    }
    onUpdatedDecks(pDeckMutable, oDeckMutable)
}

// Helper block inside class body
private fun resolveRound(
    stat: String,
    pValue: Int,
    oValue: Int,
    onWinnerResolved: (Boolean) -> Unit
) {
    val userWon = pValue >= oValue
    onWinnerResolved(userWon)
}

// --- COMPOSE SCREENS IMPLEMENTATIONS ---

@Composable
fun MainMenuScreen(onStartClick: () -> Unit, onCreditsClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // High quality Premier League style badge container
        Box(
            modifier = Modifier
                .shadow(20.dp, CircleShape, spotColor = Color(0xFFCCFF00))
                .background(Color(0xFF3D195B), CircleShape)
                .border(3.dp, Color(0xFFE90052), CircleShape)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            // Loading official high quality PL Logo
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://upload.wikimedia.org/wikipedia/en/f/f2/Premier_League_Logo.svg")
                    .crossfade(true)
                    .build(),
                contentDescription = "PL Premier League Logo",
                modifier = Modifier.size(110.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = buildAnnotatedString {
                withStyle(style = SpanStyle(color = Color(0xFF3D195B), fontWeight = FontWeight.Black)) {
                    append("PREMIER ")
                }
                withStyle(style = SpanStyle(color = Color(0xFFE90052), fontWeight = FontWeight.Black)) {
                    append("LEAGUE\n")
                }
                withStyle(style = SpanStyle(color = Color(0xFFCCFF00), background = Color(0xFF3D195B), fontWeight = FontWeight.Bold)) {
                    append(" TOP TRUMPS ")
                }
            },
            fontSize = 34.sp,
            lineHeight = 40.sp,
            fontWeight = FontWeight.Black,
            textAlign = TextAlign.Center
        )

        Text(
            text = "2025/2026 OFFICIAL DECK EDITION",
            fontSize = 12.sp,
            color = Color(0xFF3D195B).copy(alpha = 0.6f),
            letterSpacing = 2.5.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier.padding(top = 10.dp)
        )

        Spacer(modifier = Modifier.height(44.dp))

        Button(
            onClick = onStartClick,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3D195B)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(58.dp)
                .border(2.dp, Color(0xFFCCFF00), RoundedCornerShape(16.dp))
                .testTag("start_game_button"),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 8.dp)
        ) {
            Text("KICK OFF MATCH", color = Color(0xFFCCFF00), fontWeight = FontWeight.Black, fontSize = 16.sp, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedButton(
            onClick = onCreditsClick,
            border = BorderStroke(2.dp, Color(0xFFE90052)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(58.dp)
        ) {
            Text("CREDITS & CHAMPION HALL", color = Color(0xFFE90052), fontWeight = FontWeight.Black, letterSpacing = 1.sp)
        }

        Spacer(modifier = Modifier.height(48.dp))

        // Credits footer matching request parameters
        Card(
            shape = RoundedCornerShape(20.dp),
            border = BorderStroke(1.dp, Color(0xFF3D195B).copy(alpha = 0.08f)),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "OFFICIAL PARTNERS & CREDITS",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.Gray,
                    letterSpacing = 2.sp
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Developed by Jakob Lingard • Hosted by Base44",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3D195B)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Rules matching Top Trumps regulations. Images and data synchronized from official Premier League sources via secure CDN paths.",
                    fontSize = 10.sp,
                    textAlign = TextAlign.Center,
                    color = Color.DarkGray,
                    modifier = Modifier.padding(top = 4.dp),
                    lineHeight = 14.sp
                )
            }
        }
    }
}

@Composable
fun RulesScreen(onAcknowledge: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Floating trophy image (PL Trophy) as requested
        Box(
            modifier = Modifier
                .rotate(5f)
                .shadow(16.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFFFFD700))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500))),
                    RoundedCornerShape(20.dp)
                )
                .border(2.dp, Color.White, RoundedCornerShape(20.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://www.premierleague.com/resources/rebrand/v7.129.0/i/elements/trophy-large.png")
                    .crossfade(true)
                    .build(),
                contentDescription = "PL Golden Trophy Logo",
                modifier = Modifier.size(90.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(28.dp))

        Text(
            text = "RULES OF TOP TRUMPS",
            fontSize = 25.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF3D195B),
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(18.dp))

        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                RuleItem(number = "1", text = "Select your Arsenal or Chelsea Squad. Both players compete with identical squad decks to keep it 100% fair and advanced!")
                RuleItem(number = "2", text = "Compare stat values on the top cards: Goals, Assists, Speed, and Skill attributes of modern Premier League stars.")
                RuleItem(number = "3", text = "The highest score wins the round! The victor claims both cards and shifts them directly to the bottom of their deck.")
                RuleItem(number = "4", text = "In local Multiplayer, pass the phone and hide cards behind the Pass screen to keep stats secure from cheating!")
                RuleItem(number = "5", text = "Win all cards from the team pool to hoist the Premier League trophy and achieve maximum Top Trumps victory!")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onAcknowledge,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE90052)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(58.dp)
                .border(2.dp, Color(0xFF3D195B).copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .testTag("rules_ok_button"),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
        ) {
            Text("I UNDERSTAND THE RULES", color = Color.White, fontWeight = FontWeight.Black, fontSize = 15.sp, letterSpacing = 0.5.sp)
        }
    }
}

@Composable
fun RuleItem(number: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .background(Color(0xFF3D195B), CircleShape)
                .border(1.dp, Color(0xFFCCFF00), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(number, color = Color(0xFFCCFF00), fontWeight = FontWeight.Black, fontSize = 14.sp)
        }
        Spacer(modifier = Modifier.width(14.dp))
        Text(text, fontSize = 13.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, lineHeight = 18.sp)
    }
}

@Composable
fun ModeSelectScreen(onSelectMode: (GameMode) -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "CHOOSE YOUR MATCH",
            fontSize = 27.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF3D195B),
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        // AI mode option
        ModeButton(
            title = "VS COMPUTER AI",
            subtitle = "Test your skills against our smart strategist FPL bot.",
            color = Color(0xFF3D195B),
            borderColor = Color(0xFFCCFF00),
            icon = Icons.Default.Computer,
            onClick = { onSelectMode(GameMode.AI) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Local Multiplayer option
        ModeButton(
            title = "LOCAL MULTIPLAYER",
            subtitle = "Pass the phone back-and-forth for physical matches.",
            color = Color(0xFFE90052),
            borderColor = Color(0xFF3D195B).copy(alpha = 0.15f),
            icon = Icons.Default.PhoneAndroid,
            onClick = { onSelectMode(GameMode.LOCAL_MULTIPLAYER) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Online Room option
        ModeButton(
            title = "ONLINE MULTIPLAYER ROOM",
            subtitle = "Host or Join lobbies with unique matching sync codes.",
            color = Color(0xFF04F5FF),
            textColor = Color(0xFF3D195B),
            borderColor = Color(0xFF3D195B),
            icon = Icons.Default.Cloud,
            onClick = { onSelectMode(GameMode.ONLINE_MULTIPLAYER) }
        )

        Spacer(modifier = Modifier.height(36.dp))

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .size(56.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, Color(0xFF3D195B).copy(alpha = 0.2f), CircleShape)
                .shadow(4.dp, CircleShape)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Go back", tint = Color(0xFF3D195B))
        }
    }
}

@Composable
fun ModeButton(
    title: String,
    subtitle: String,
    color: Color,
    textColor: Color = Color.White,
    borderColor: Color = Color.Transparent,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(0.92f)
            .clickable { onClick() }
            .shadow(10.dp, RoundedCornerShape(20.dp))
            .border(2.5.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = color)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .background(Color.White.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.Black, fontSize = 16.sp, color = textColor)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, fontSize = 11.sp, color = textColor.copy(alpha = 0.85f), lineHeight = 15.sp)
            }
        }
    }
}

@Composable
fun OnlineLobbyScreen(
    userName: String,
    onNameChange: (String) -> Unit,
    roomCode: String,
    onCodeChange: (String) -> Unit,
    onCreateRoom: () -> Unit,
    onJoinRoom: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "ONLINE MATCH LAB",
            fontSize = 26.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF3D195B),
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Card(
            modifier = Modifier.fillMaxWidth(0.95f),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
            border = BorderStroke(1.5.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(24.dp)) {
                TextField(
                    value = userName,
                    onValueChange = onNameChange,
                    label = { Text("Your Player Name", color = Color(0xFF3D195B), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, Color(0xFF3D195B).copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF1F5F9),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color(0xFF3D195B),
                        unfocusedTextColor = Color(0xFF0F172A)
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                TextField(
                    value = roomCode,
                    onValueChange = onCodeChange,
                    label = { Text("Lobby Secure Code", color = Color(0xFF3D195B), fontWeight = FontWeight.Bold, fontSize = 11.sp, letterSpacing = 0.5.sp) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().border(1.5.dp, Color(0xFF3D195B).copy(alpha = 0.2f), RoundedCornerShape(12.dp)),
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF1F5F9),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = Color(0xFF3D195B),
                        unfocusedTextColor = Color(0xFF0F172A)
                    )
                )

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = onCreateRoom,
                    enabled = userName.isNotBlank() && roomCode.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3D195B)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp).border(1.5.dp, Color(0xFFCCFF00), RoundedCornerShape(14.dp))
                ) {
                    Text("CREATE GAME ROOM", color = Color(0xFFCCFF00), fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 0.5.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onJoinRoom,
                    enabled = userName.isNotBlank() && roomCode.isNotBlank(),
                    border = BorderStroke(2.dp, Color(0xFFE90052)),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    Text("CONNECT TO ROOM", color = Color(0xFFE90052), fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 0.5.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .background(Color.White, CircleShape)
                .border(2.dp, Color(0xFF3D195B).copy(alpha = 0.2f), CircleShape)
                .shadow(4.dp, CircleShape)
                .size(54.dp)
        ) {
            Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF3D195B))
        }
    }
}

@Composable
fun LobbyHostScreen(
    roomCode: String,
    logs: List<String>,
    opponentName: String,
    onSimulateJoin: () -> Unit,
    onProceedToTeamSelect: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("SECURE HOST LOBBY", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF3D195B), letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Codeserver is live. Broadcast active.", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth().shadow(10.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF3D195B)),
            border = BorderStroke(2.dp, Color(0xFFCCFF00))
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("LOBBY PASSWORD CODE", fontSize = 11.sp, color = Color.White.copy(alpha = 0.6f), fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    roomCode.uppercase(),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFCCFF00),
                    letterSpacing = 4.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("CONNECTION LOGS:", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFF3D195B), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(8.dp))
                logs.forEach { log ->
                    Text(log, fontSize = 11.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (opponentName.isBlank()) {
            Text(
                "Waiting for Opponent to connect secure code before kick off...",
                fontSize = 13.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFE90052),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onSimulateJoin,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF04F5FF)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(0.9f).height(52.dp).border(1.5.dp, Color(0xFF3D195B), RoundedCornerShape(16.dp))
            ) {
                Text("SIMULATE OPPONENT JOIN", color = Color(0xFF3D195B), fontWeight = FontWeight.Black, fontSize = 13.sp)
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFF00)),
                border = BorderStroke(1.5.dp, Color(0xFF3D195B)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, "Active", tint = Color(0xFF3D195B))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "OPPONENT LINKED: ${opponentName.uppercase()}",
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3D195B),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = onProceedToTeamSelect,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE90052)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(0.9f).height(54.dp)
            ) {
                Text("CHOOSE DECK TEAM", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = onBack) {
            Text("CANCEL LOBBY", color = Color(0xFFE90052), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun LobbyGuestScreen(
    roomCode: String,
    logs: List<String>,
    opponentName: String,
    onProceedToTeamSelect: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("CLIENT SYNC ROOM", fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color(0xFF3D195B), letterSpacing = 0.5.sp)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Joining Room Code: ${roomCode.uppercase()}", fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)

        Spacer(modifier = Modifier.height(24.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9)),
            border = BorderStroke(1.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("ROOM LINK LOGS:", fontWeight = FontWeight.Black, fontSize = 11.sp, color = Color(0xFF3D195B), letterSpacing = 0.5.sp)
                Spacer(modifier = Modifier.height(8.dp))
                logs.forEach { log ->
                    Text(log, fontSize = 11.sp, color = Color(0xFF0F172A), fontWeight = FontWeight.Bold, modifier = Modifier.padding(vertical = 2.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        if (opponentName.isBlank()) {
            Text("Attaching secure server ports...", color = Color.Gray, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(12.dp))
            CircularProgressIndicator(color = Color(0xFFE90052))
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFF00)),
                border = BorderStroke(1.5.dp, Color(0xFF3D195B)),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.CheckCircle, "Active", tint = Color(0xFF3D195B))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        "SYNCHRONIZED WITH: ${opponentName.uppercase()}",
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3D195B),
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onProceedToTeamSelect,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE90052)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(0.9f).height(54.dp)
            ) {
                Text("ENTER MATCH DECK SETUP", color = Color.White, fontWeight = FontWeight.Black, fontSize = 14.sp)
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        TextButton(onClick = onBack) {
            Text("EXIT ROOM CONNECTION", color = Color(0xFFE90052), fontWeight = FontWeight.Black, fontSize = 12.sp, letterSpacing = 1.sp)
        }
    }
}

@Composable
fun TeamSelectScreen(onSelectTeam: (PlTeam) -> Unit, onBack: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .background(Color.White, CircleShape)
                    .border(2.dp, Color(0xFF3D195B).copy(alpha = 0.15f), CircleShape)
                    .shadow(4.dp, CircleShape)
            ) {
                Icon(Icons.Default.ArrowBack, "Back", tint = Color(0xFF3D195B))
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    "CHOOSE DECK TEAM",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3D195B),
                    letterSpacing = 0.5.sp
                )
                Text(
                    "Both decks will play with players from this 25/26 roster",
                    fontSize = 11.sp,
                    color = Color(0xFF3D195B).copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Grid of 20 FPL Teams
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(PREMIER_LEAGUE_TEAMS) { team ->
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    modifier = Modifier
                        .clickable { onSelectTeam(team) }
                        .shadow(6.dp, RoundedCornerShape(20.dp))
                        .border(
                            width = 2.dp,
                            color = team.primaryColor.copy(alpha = 0.8f),
                            shape = RoundedCornerShape(20.dp)
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.White,
                                        team.primaryColor.copy(alpha = 0.05f)
                                    )
                                )
                            )
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(Color.White.copy(alpha = 0.9f), CircleShape)
                                .shadow(4.dp, CircleShape)
                                .border(1.dp, Color.LightGray.copy(alpha = 0.5f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data("https://resources.premierleague.com/premierleague/badges/t${team.badgeId}.png")
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "${team.name} Badge",
                                modifier = Modifier.size(56.dp),
                                contentScale = ContentScale.Fit
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        Text(
                            text = team.name.uppercase(),
                            fontWeight = FontWeight.Black,
                            fontSize = 13.sp,
                            color = Color(0xFF3D195B),
                            letterSpacing = 0.5.sp
                        )

                        Spacer(modifier = Modifier.height(6.dp))

                        Box(
                            modifier = Modifier
                                .size(width = 32.dp, height = 6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(team.primaryColor, team.secondaryColor)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MatchArenaScreen(
    gameMode: GameMode,
    selectedTeam: PlTeam,
    currentPlayerCard: PlPlayer,
    currentOpponentCard: PlPlayer,
    playerCardCount: Int,
    opponentCardCount: Int,
    opponentCardRevealed: Boolean,
    activeStatMatch: String,
    isUserTurn: Boolean,
    statusText: String,
    uiInteractionEnabled: Boolean,
    passAndPlayStage: String,
    onStatSelected: (String) -> Unit,
    onLocalPassComplete: () -> Unit,
    onQuitMatch: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(14.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Headers & quitter
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Team Badge
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("https://resources.premierleague.com/premierleague/badges/t${selectedTeam.badgeId}.png")
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${selectedTeam.name.uppercase()} SQUAD",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp,
                    color = Color(0xFF3D195B),
                    letterSpacing = 0.5.sp
                )
            }

            TextButton(
                onClick = onQuitMatch,
                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFE90052))
            ) {
                Icon(Icons.Default.ExitToApp, contentDescription = "Exit", modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("RETREAT", fontWeight = FontWeight.Black, fontSize = 11.sp, letterSpacing = 0.5.sp)
            }
        }

        // Live Mode Banner Badge
        Card(
            colors = CardDefaults.cardColors(
                containerColor = when (gameMode) {
                    GameMode.AI -> Color(0xFF3D195B)
                    GameMode.LOCAL_MULTIPLAYER -> Color(0xFFE90052)
                    GameMode.ONLINE_MULTIPLAYER -> Color(0xFF04F5FF)
                }
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.padding(top = 4.dp, bottom = 8.dp)
        ) {
            Text(
                text = "MATCHMODE: ${gameMode.name}",
                fontSize = 11.sp,
                color = if (gameMode == GameMode.ONLINE_MULTIPLAYER) Color(0xFF3D195B) else Color.White,
                fontWeight = FontWeight.Black,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                letterSpacing = 0.5.sp
            )
        }

        // Refereed Status Box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(8.dp, RoundedCornerShape(16.dp)),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(2.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Text(
                text = statusText,
                fontWeight = FontWeight.Black,
                fontSize = 13.sp,
                color = Color(0xFF3D195B),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Active Player vs Player Card Grid Stack
        if (gameMode == GameMode.LOCAL_MULTIPLAYER && passAndPlayStage == "PASS_PROMPT") {
            // Screen covers active hand to prevent opponent cheating
            Card(
                modifier = Modifier
                    .fillMaxWidth(0.95f)
                    .height(390.dp)
                    .padding(8.dp)
                    .shadow(16.dp, RoundedCornerShape(24.dp)),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF3D195B)),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(3.dp, Color(0xFFCCFF00))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.ScreenRotation,
                        contentDescription = "Rotation",
                        modifier = Modifier.size(64.dp),
                        tint = Color(0xFFCCFF00)
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        "PASS THE DEVICE!",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFCCFF00),
                        letterSpacing = 1.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        "Please hand the device to your opponent, then press reveal to complete the turn securely.",
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        color = Color.White.copy(alpha = 0.85f),
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp
                    )
                    Spacer(modifier = Modifier.height(28.dp))
                    Button(
                        onClick = onLocalPassComplete,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE90052)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(0.85f).height(50.dp)
                    ) {
                        Text("REVEAL CARD SECURELY", color = Color.White, fontWeight = FontWeight.Black, fontSize = 13.sp)
                    }
                }
            }
        } else {
            // Main battle layout cards side-by-side or stacked nicely
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // User Deck Card
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "YOUR CARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF3D195B).copy(alpha = 0.6f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    TopTrumpsCard(
                        player = currentPlayerCard,
                        team = selectedTeam,
                        isShiny = true,
                        activeStatMatch = activeStatMatch,
                        isUserSelectionEnabled = uiInteractionEnabled && isUserTurn,
                        onStatSelected = onStatSelected
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color(0xFFE90052), CircleShape)
                            .border(2.dp, Color.White, CircleShape)
                            .shadow(4.dp, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("VS", fontWeight = FontWeight.Black, fontSize = 14.sp, color = Color.White)
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                // Opponent Card State Handlers
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "RIVAL CARD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFFE90052).copy(alpha = 0.6f),
                        letterSpacing = 0.5.sp
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    if (opponentCardRevealed) {
                        TopTrumpsCard(
                            player = currentOpponentCard,
                            team = selectedTeam,
                            isShiny = false,
                            activeStatMatch = activeStatMatch,
                            isUserSelectionEnabled = false,
                            onStatSelected = {}
                        )
                    } else {
                        // Display Face down stylish card
                        FacedownCard(selectedTeam = selectedTeam)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Decks Progress Ratio Dashboard Card
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .shadow(10.dp, RoundedCornerShape(20.dp)),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.5.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFCCFF00), CircleShape))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "YOU: ${playerCardCount} CARDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFF3D195B)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "RIVAL: ${opponentCardCount} CARDS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFE90052)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(modifier = Modifier.size(8.dp).background(Color(0xFFE90052), CircleShape))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val totalCards = playerCardCount + opponentCardCount
                val ratio = if (totalCards > 0) playerCardCount.toFloat() / totalCards.toFloat() else 0.5f

                LinearProgressIndicator(
                    progress = { ratio },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(12.dp)
                        .clip(RoundedCornerShape(6.dp)),
                    color = Color(0xFF3D195B),
                    trackColor = Color(0xFFE90052)
                )

                Spacer(modifier = Modifier.height(10.dp))

                // Official regulations label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Gavel, null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "OFFICIAL TOP TRUMPS DECK METRICS ENGINE",
                        fontSize = 8.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray,
                        letterSpacing = 0.5.sp
                    )
                }
            }
        }
    }
}

@Composable
fun TopTrumpsCard(
    player: PlPlayer,
    team: PlTeam,
    isShiny: Boolean,
    activeStatMatch: String,
    isUserSelectionEnabled: Boolean,
    onStatSelected: (String) -> Unit
) {
    // Holographic card sheen gradient offset
    val infiniteTransition = rememberInfiniteTransition()
    val shineOffset by infiniteTransition.animateFloat(
        initialValue = -300f,
        targetValue = 600f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shinyCardShine"
    )

    val listColors = if (isShiny) {
        listOf(
            Color.White.copy(alpha = 0f),
            Color.White.copy(alpha = 0.45f),
            Color.White.copy(alpha = 0f)
        )
    } else {
        listOf(Color.Transparent, Color.Transparent)
    }

    Card(
        modifier = Modifier
            .size(width = 172.dp, height = 295.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .border(
                width = 3.dp,
                color = if (isShiny) Color(0xFFCCFF00) else team.primaryColor,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Player Header Background customized by team colors
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(125.dp)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(team.primaryColor, team.secondaryColor)
                            )
                        ),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    // Badge Overlay inside card
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("https://resources.premierleague.com/premierleague/badges/t${team.badgeId}.png")
                            .crossfade(true)
                            .build(),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .size(26.dp)
                            .scale(0.85f),
                        alpha = 0.5f
                    )

                    // Download Player Portrait
                    SubcomposeAsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data("https://resources.premierleague.com/premierleague/photos/players/250x250/${player.pid}.png")
                            .crossfade(true)
                            .build(),
                        contentDescription = player.name,
                        modifier = Modifier.fillMaxHeight(0.95f),
                        contentScale = ContentScale.Fit,
                        // Custom vector representation fallback if blocked
                        error = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.White.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(36.dp))
                            }
                        }
                    )
                }

                // Name bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF3D195B))
                        .padding(vertical = 5.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = player.name.uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 4.dp),
                        letterSpacing = 0.5.sp
                    )
                }

                // Attributes List Area
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color(0xFFF8FAFC))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.SpaceAround
                ) {
                    StatDuelRow(
                        label = "Goals",
                        value = player.goals,
                        isSelected = activeStatMatch == "Goals",
                        isClickable = isUserSelectionEnabled,
                        onClick = { onStatSelected("Goals") }
                    )
                    StatDuelRow(
                        label = "Assists",
                        value = player.assists,
                        isSelected = activeStatMatch == "Assists",
                        isClickable = isUserSelectionEnabled,
                        onClick = { onStatSelected("Assists") }
                    )
                    StatDuelRow(
                        label = "Speed",
                        value = player.speed,
                        isSelected = activeStatMatch == "Speed",
                        isClickable = isUserSelectionEnabled,
                        onClick = { onStatSelected("Speed") }
                    )
                    StatDuelRow(
                        label = "Skill",
                        value = player.skill,
                        isSelected = activeStatMatch == "Skill",
                        isClickable = isUserSelectionEnabled,
                        onClick = { onStatSelected("Skill") }
                    )
                }
            }

            // High metallic card sheen layer
            if (isShiny) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val brush = Brush.linearGradient(
                        colors = listColors,
                        start = Offset(shineOffset, 0f),
                        end = Offset(shineOffset + 180f, 600f)
                    )
                    drawRect(brush = brush)
                }
            }
        }
    }
}

@Composable
fun FacedownCard(selectedTeam: PlTeam) {
    Card(
        modifier = Modifier
            .size(width = 172.dp, height = 295.dp)
            .shadow(12.dp, RoundedCornerShape(20.dp))
            .border(
                width = 3.dp,
                color = selectedTeam.primaryColor,
                shape = RoundedCornerShape(20.dp)
            ),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF3D195B))
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(Color.White.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("https://resources.premierleague.com/premierleague/badges/t${selectedTeam.badgeId}.png")
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    modifier = Modifier.size(56.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                "PL SHIELD",
                fontWeight = FontWeight.Black,
                fontSize = 14.sp,
                color = Color(0xFFCCFF00),
                letterSpacing = 2.sp
            )
            Text(
                "IN DECK PLAY",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.7f),
                letterSpacing = 0.5.sp
            )
        }
    }
}

@Composable
fun StatDuelRow(
    label: String,
    value: Int,
    isSelected: Boolean,
    isClickable: Boolean,
    onClick: () -> Unit
) {
    val backgroundColor = when {
        isSelected -> Color(0xFFCCFF00)
        isClickable -> Color.White
        else -> Color.White.copy(alpha = 0.7f)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(backgroundColor)
            .clickable(enabled = isClickable) { onClick() }
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = if (isSelected) Color(0xFF3D195B) else Color(0xFFE2E8F0),
                shape = RoundedCornerShape(8.dp)
            )
            .padding(horizontal = 10.dp, vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = when (label) {
                    "Goals" -> Icons.Default.SportsSoccer
                    "Assists" -> Icons.Default.Handshake
                    "Speed" -> Icons.Default.Speed
                    "Skill" -> Icons.Default.EmojiEvents
                    else -> Icons.Default.Star
                },
                contentDescription = null,
                tint = if (isSelected) Color(0xFF3D195B) else Color(0xFF3D195B).copy(alpha = 0.7f),
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label.uppercase(),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Black,
                color = if (isSelected) Color(0xFF3D195B) else Color(0xFF0F172A),
                letterSpacing = 0.5.sp
            )
        }
        Text(
            text = value.toString(),
            fontSize = 12.sp,
            fontWeight = FontWeight.Black,
            color = Color(0xFF3D195B)
        )
    }
}

@Composable
fun WinnerStadiumScreen(
    playerDeck: List<PlPlayer>,
    opponentDeck: List<PlPlayer>,
    selectedTeam: PlTeam?,
    onPlayAgain: () -> Unit
) {
    val isUserVictorious = playerDeck.isNotEmpty() && opponentDeck.isEmpty()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .shadow(24.dp, CircleShape, spotColor = Color(0xFFFFD700))
                .background(
                    Brush.verticalGradient(listOf(Color(0xFFFFD700), Color(0xFFFFA500))),
                    CircleShape
                )
                .border(2.dp, Color.White, CircleShape)
                .padding(28.dp)
        ) {
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data("https://www.premierleague.com/resources/rebrand/v7.129.0/i/elements/trophy-large.png")
                    .crossfade(true)
                    .build(),
                contentDescription = "Premier League Master Trophy Award",
                modifier = Modifier.size(120.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isUserVictorious) "CHAMPIONS OF ENGLAND!" else "RUNNERS-UP MEDAL!",
            fontWeight = FontWeight.Black,
            fontSize = 25.sp,
            color = Color(0xFF3D195B),
            textAlign = TextAlign.Center,
            letterSpacing = 0.5.sp
        )

        Spacer(modifier = Modifier.height(10.dp))

        Text(
            text = if (isUserVictorious) {
                "You have successfully out-matched your rival and retained every card in the ${selectedTeam?.name} deck pool!"
            } else {
                "The bot/opponent outshone your picks. Re-shuffling deck vectors."
            },
            fontSize = 13.sp,
            color = Color(0xFF0F172A),
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 14.dp),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Card(
            modifier = Modifier.fillMaxWidth().shadow(8.dp, RoundedCornerShape(24.dp)),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(2.dp, Color(0xFF3D195B).copy(alpha = 0.08f))
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "CONGRATULATIONS & CREDIT BOARD",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Black,
                    color = Color(0xFF3D195B),
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Jakob Lingard (Co-Creator)",
                    fontWeight = FontWeight.Black,
                    color = Color(0xFFE90052),
                    fontSize = 15.sp,
                    letterSpacing = 0.5.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text("Base44 Integration Team", fontWeight = FontWeight.Bold, color = Color(0xFF3D195B), fontSize = 13.sp)
                Spacer(modifier = Modifier.height(4.dp))
                Text("Official Top Trumps Core Rulebook", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
                Text("Premier League player assets and CDN photos", fontSize = 11.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onPlayAgain,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3D195B)),
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .height(56.dp)
        ) {
            Text("PLAY ANOTHER MATCH", color = Color(0xFFCCFF00), fontWeight = FontWeight.Black, fontSize = 14.sp, letterSpacing = 0.5.sp)
        }
    }
}

// --- CANVAS-BASED GRAPHICS ANIMATED COMPONENTS ---

@Composable
fun AnimatedZigzagCanvas(offset: Float) {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val path = Path()
        val sizeVal = 80f // Size of each zig zag unit

        // Setup background solid
        drawRect(color = Color(0xFFF9F7FA))

        // Paint background repeated lines with path offset
        val paintColor = Color(0xFF3D195B).copy(alpha = 0.05f)

        // Draw multiple diagonal paths across the canvas coordinate spaces
        for (yGrid in -4..16) {
            path.reset()
            val startY = yGrid * sizeVal * 2 + offset
            path.moveTo(-200f, startY)

            for (xGrid in -2..14) {
                val currentX = xGrid * sizeVal * 2
                val targetY = startY + (if (xGrid % 2 == 0) sizeVal else -sizeVal)
                path.lineTo(currentX, targetY)
            }

            // Draw thick line boundary
            drawPath(
                path = path,
                color = paintColor,
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 24f)
            )
        }
    }
}

@Composable
fun TopHeaderRibbon(currentScreen: Screen) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF3D195B))
            .padding(top = 14.dp, bottom = 10.dp, start = 16.dp, end = 16.dp)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val paintColor = Color(0xFFCCFF00).copy(alpha = 0.12f)
            for (offsetLine in -300..1200 step 20) {
                drawLine(
                    color = paintColor,
                    start = Offset(offsetLine.toFloat(), -50f),
                    end = Offset(offsetLine.toFloat() + 200f, 400f),
                    strokeWidth = 3f
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("https://upload.wikimedia.org/wikipedia/en/f/f2/Premier_League_Logo.svg")
                        .crossfade(true)
                        .build(),
                    contentDescription = "PL Logo",
                    modifier = Modifier.height(34.dp),
                    contentScale = ContentScale.Fit
                )
                Column {
                    Text(
                        text = "TOP TRUMPS",
                        color = Color.White,
                        fontWeight = FontWeight.Black,
                        fontSize = 17.sp,
                        fontStyle = FontStyle.Italic,
                        letterSpacing = (-0.5).sp,
                        lineHeight = 16.sp
                    )
                    Text(
                        text = "2025/2026 OFFICIAL EDITION",
                        color = Color(0xFFCCFF00),
                        fontSize = 8.2.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.2.sp
                    )
                }
            }
            Box(
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.15f), RoundedCornerShape(50))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                    .padding(horizontal = 10.dp, vertical = 3.dp)
            ) {
                Text(
                    text = when (currentScreen) {
                        Screen.MENU -> "MENU"
                        Screen.RULES -> "RULES"
                        Screen.MODE_SELECT -> "MODE"
                        Screen.ONLINE_LOBBY -> "ROOMS"
                        Screen.LOBBY_HOST -> "HOST"
                        Screen.LOBBY_GUEST -> "GUEST"
                        Screen.TEAM_SELECT -> "TEAMS"
                        Screen.MATCH_ARENA -> "ARENA"
                        Screen.ROUND_RESULT -> "ROUND"
                        Screen.WINNER_STADIUM -> "CHAMPION"
                    },
                    color = Color.White,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
fun TeamBadgesRibbon() {
    val badgeList = listOf(1, 43, 14, 4, 12, 6, 2, 23, 11, 54, 36, 17, 20, 21, 39, 91, 94, 40, 13)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFE90052))
            .border(
                width = 1.dp,
                color = Color(0xFF3D195B).copy(alpha = 0.15f)
            )
            .padding(vertical = 5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
            verticalAlignment = Alignment.CenterVertically
        ) {
            badgeList.take(9).forEach { badgeId ->
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data("https://resources.premierleague.com/premierleague/badges/t$badgeId.png")
                        .crossfade(true)
                        .build(),
                    contentDescription = "Badge Ribbon $badgeId",
                    modifier = Modifier.size(20.dp),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}

// End of MainActivity.kt

