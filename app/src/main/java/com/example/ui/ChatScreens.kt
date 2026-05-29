package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.Account
import com.example.ChatRoom
import com.example.ChatViewModel
import com.example.CryptoEngine
import com.example.Message
import kotlinx.coroutines.launch

// Beautiful color palettes matching our "Secure Cryptographic Dark" vibe
val DarkSlateBg = Color(0xFF0F172A)     // Slate 900
val CardSlateBg = Color(0xFF1E293B)     // Slate 800
val BorderSlate = Color(0xFF334155)     // Slate 700
val SecureEmerald = Color(0xFF10B981)   // Emerald 500
val SecureEmeraldDark = Color(0xFF047857) // Emerald 700
val TechCyan = Color(0xFF06B6D4)        // Cyan 500
val AmberLock = Color(0xFFF59E0B)       // Gold 500
val CipherTextRed = Color(0xFFEF4444)   // Red 500


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    viewModel: ChatViewModel,
    onAuthSuccess: () -> Unit
) {
    val accounts by viewModel.allAccounts.collectAsStateWithLifecycle()
    
    var isRegisterMode by remember { mutableStateOf(false) }
    var inputId by remember { mutableStateOf("") }
    var inputName by remember { mutableStateOf("") }
    var inputStatus by remember { mutableStateOf("🔒 Chiffré en temps réel") }
    var errorMessage by remember { mutableStateOf("") }
    var isGeneratingKeys by remember { mutableStateOf(false) }

    val coroutineScope = rememberCoroutineScope()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Draw elegant cryptographic grid pattern in the background
        Canvas(modifier = Modifier.fillMaxSize()) {
            val columns = 10
            val rows = 18
            val colWidth = size.width / columns
            val rowHeight = size.height / rows
            for (i in 0..columns) {
                drawLine(
                    color = BorderSlate.copy(alpha = 0.15f),
                    start = Offset(i * colWidth, 0f),
                    end = Offset(i * colWidth, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            for (j in 0..rows) {
                drawLine(
                    color = BorderSlate.copy(alpha = 0.15f),
                    start = Offset(0f, j * rowHeight),
                    end = Offset(size.width, j * rowHeight),
                    strokeWidth = 1.dp.toPx()
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // App Icon Graphic
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .background(
                        Brush.linearGradient(listOf(SecureEmerald, TechCyan)),
                        shape = RoundedCornerShape(22.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = "Chiffrement Icône",
                    tint = Color.White,
                    modifier = Modifier.size(45.dp)
                )
                Icon(
                    imageVector = Icons.Default.Lock,
                    contentDescription = "Sécurisé",
                    tint = DarkSlateBg,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.BottomEnd)
                        .offset(x = (-4).dp, y = (-4).dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Delka Chat",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                letterSpacing = 1.sp
            )

            Text(
                text = "Messagerie privée avec chiffrement de bout en bout",
                fontSize = 14.sp,
                color = Color.White.copy(alpha = 0.6f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            if (isGeneratingKeys) {
                // Key generation simulation UI
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                    border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SecureEmerald, TechCyan))),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(color = SecureEmerald, strokeWidth = 3.dp)
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = "Génération de clés cryptographiques...",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = "Génération d'une paire de clés RSA 2048 bits autonome sur l'appareil...",
                            color = SecureEmerald,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("auth_panel"),
                    colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = if (isRegisterMode) "Créer un compte" else "Rejoindre l'application",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        if (errorMessage.isNotEmpty()) {
                            Text(
                                text = errorMessage,
                                color = Color.Red,
                                fontSize = 13.sp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        // Identifier field
                        OutlinedTextField(
                            value = inputId,
                            onValueChange = {
                                inputId = it
                                errorMessage = ""
                            },
                            label = { Text("Email ou Numéro de téléphone") },
                            placeholder = { Text("utilisateur@mail.fr ou +33612...") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SecureEmerald,
                                unfocusedBorderColor = BorderSlate,
                                focusedLabelColor = SecureEmerald,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("contact_input")
                        )

                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = inputName,
                                onValueChange = { inputName = it },
                                label = { Text("Nom complet") },
                                placeholder = { Text("Ex: Alexandre Dupuis") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = SecureEmerald,
                                    unfocusedBorderColor = BorderSlate,
                                    focusedLabelColor = SecureEmerald,
                                    unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = inputStatus,
                                onValueChange = { inputStatus = it },
                                label = { Text("Message de statut") },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = SecureEmerald,
                                    unfocusedBorderColor = BorderSlate,
                                    focusedLabelColor = SecureEmerald,
                                    unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        Button(
                            onClick = {
                                if (inputId.trim().isEmpty()) {
                                    errorMessage = "Merci d'entrer un email ou un téléphone."
                                    return@Button
                                }
                                if (isRegisterMode) {
                                    if (inputName.trim().isEmpty()) {
                                        errorMessage = "Merci d'entrer votre nom."
                                        return@Button
                                    }
                                    isGeneratingKeys = true
                                    coroutineScope.launch {
                                        // Simulate background keygen processing securely
                                        kotlinx.coroutines.delay(1800)
                                        viewModel.register(inputId, inputName, inputStatus) {
                                            isGeneratingKeys = false
                                            onAuthSuccess()
                                        }
                                    }
                                } else {
                                    // Try Logging in
                                    coroutineScope.launch {
                                        viewModel.login(inputId) {
                                            onAuthSuccess()
                                        } ?: run {
                                            errorMessage = "Utilisateur inconnu. Essayez Créer un compte !"
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SecureEmerald),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("auth_submit_btn")
                        ) {
                            Text(
                                text = if (isRegisterMode) "Générer les clés & Rejoindre" else "Se connecter",
                                color = DarkSlateBg,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }

                        // Mode switcher
                        Text(
                            text = if (isRegisterMode) "Déjà un compte ? Connectez-vous" else "Nouveau ? Créer un compte & Paire de clés",
                            color = TechCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    isRegisterMode = !isRegisterMode
                                    errorMessage = ""
                                }
                                .padding(vertical = 4.dp)
                        )
                    }
                }

                // Or quick swap list for demo testing
                if (accounts.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(
                        text = "Tester avec des comptes enregistrés :",
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 130.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(accounts) { acc ->
                            ListItem(
                                headlineContent = { Text(acc.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp) },
                                supportingContent = { Text(acc.contactIdentifier, color = Color.LightGray.copy(alpha = 0.7f), fontSize = 12.sp, fontFamily = FontFamily.Monospace) },
                                leadingContent = {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .background(SecureEmerald, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.Person, contentDescription = "User", tint = DarkSlateBg, modifier = Modifier.size(18.dp))
                                    }
                                },
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(CardSlateBg.copy(alpha = 0.6f))
                                    .clickable {
                                        viewModel.login(acc.contactIdentifier) {
                                            onAuthSuccess()
                                        }
                                    },
                                colors = ListItemDefaults.colors(containerColor = Color.Transparent)
                            )
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivateSalonsScreen(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onLogout: () -> Unit
) {
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    val rooms by viewModel.chatRooms.collectAsStateWithLifecycle()

    var showCreateDialog by remember { mutableStateOf(false) }
    var newRoomName by remember { mutableStateOf("") }
    var newRoomDesc by remember { mutableStateOf("") }
    var isPrivate by remember { mutableStateOf(true) }
    var passCode by remember { mutableStateOf("") }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Secure Salons", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                        currentAccount?.let {
                            Text("Actif: ${it.name}", fontSize = 12.sp, color = SecureEmerald, fontWeight = FontWeight.Medium)
                        }
                    }
                },
                actions = {
                    IconButton(onClick = onNavigateToProfile) {
                        Icon(imageVector = Icons.Default.Settings, contentDescription = "Profil", tint = Color.White)
                    }
                    IconButton(onClick = { viewModel.logout(onLogout) }) {
                        Icon(imageVector = Icons.Default.Logout, contentDescription = "Déconnexion", tint = Color.Red)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg,
                    titleContentColor = Color.White
                )
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showCreateDialog = true },
                containerColor = SecureEmerald,
                contentColor = DarkSlateBg,
                icon = { Icon(Icons.Default.Add, "Nouveau") },
                text = { Text("Nouveau Salon", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("create_salon_fab")
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkSlateBg)
        ) {
            if (rooms.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Default.Forum,
                        contentDescription = "Vide",
                        tint = BorderSlate,
                        modifier = Modifier.size(72.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Aucun salon de chat trouvé",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "Créez un salon privé cryptographique avec le bouton ci-dessous pour démarrer vos messages sécurisés en temps réel !",
                        color = Color.White.copy(alpha = 0.5f),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlateBg.copy(alpha = 0.5f)),
                            border = CardDefaults.outlinedCardBorder().copy(brush = Brush.linearGradient(listOf(SecureEmerald.copy(alpha = 0.4f), BorderSlate))),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Info, "Infos", tint = TechCyan, modifier = Modifier.size(24.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text("Cryptographie de bout en bout", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text("Chaque salon possède sa propre clé AES-256 générée localement. Vos messages n'existent en base sous SQLite qu'en tant que ciphertext illisible.", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                                }
                            }
                        }
                    }

                    items(rooms) { room ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.selectRoom(room.id)
                                    onNavigateToChat()
                                }
                                .testTag("salon_item_${room.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(46.dp)
                                        .background(
                                            Brush.sweepGradient(listOf(SecureEmerald, TechCyan, SecureEmerald)),
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Lock, "Lock", tint = DarkSlateBg, modifier = Modifier.size(20.dp))
                                }

                                Spacer(modifier = Modifier.width(16.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = room.name,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (room.description.isEmpty()) "Salon de discussion sécurisé" else room.description,
                                        color = Color.White.copy(alpha = 0.6f),
                                        fontSize = 13.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Column(
                                    horizontalAlignment = Alignment.End,
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .background(SecureEmerald.copy(alpha = 0.2f), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    ) {
                                        Text("AES-256", color = SecureEmerald, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                    }
                                    if (room.isPrivate) {
                                        Icon(Icons.Default.AdminPanelSettings, "Privé", tint = TechCyan, modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Custom room creation dialog
        if (showCreateDialog) {
            AlertDialog(
                onDismissRequest = { showCreateDialog = false },
                title = { Text("Nouveau Salon Privé", color = Color.White, fontWeight = FontWeight.Bold) },
                containerColor = CardSlateBg,
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        OutlinedTextField(
                            value = newRoomName,
                            onValueChange = { newRoomName = it },
                            label = { Text("Nom du salon") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SecureEmerald,
                                unfocusedBorderColor = BorderSlate,
                                focusedLabelColor = SecureEmerald,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = newRoomDesc,
                            onValueChange = { newRoomDesc = it },
                            label = { Text("Description") },
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = SecureEmerald,
                                unfocusedBorderColor = BorderSlate,
                                focusedLabelColor = SecureEmerald,
                                unfocusedLabelColor = Color.White.copy(alpha = 0.5f)
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Checkbox(
                                checked = isPrivate,
                                onCheckedChange = { isPrivate = it },
                                colors = CheckboxDefaults.colors(checkedColor = SecureEmerald)
                            )
                            Column {
                                Text("Sécuriser avec clé privée", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                Text("Génère une clé AES unique sur l'appareil", color = Color.White.copy(alpha = 0.5f), fontSize = 12.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newRoomName.trim().isEmpty()) return@Button
                            viewModel.createRoom(
                                name = newRoomName,
                                description = newRoomDesc,
                                isPrivate = isPrivate,
                                code = passCode
                            ) {
                                showCreateDialog = false
                                newRoomName = ""
                                newRoomDesc = ""
                                isPrivate = true
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecureEmerald)
                    ) {
                        Text("Créer", color = DarkSlateBg, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showCreateDialog = false }) {
                        Text("Annuler", color = Color.White.copy(alpha = 0.7f))
                    }
                }
            )
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveChatScreen(
    viewModel: ChatViewModel,
    onNavigateBack: () -> Unit
) {
    val currentRoom by viewModel.currentRoom.collectAsStateWithLifecycle()
    val messages by viewModel.activeMessages.collectAsStateWithLifecycle()
    val showCipherText by viewModel.showCipherText.collectAsStateWithLifecycle()
    val isRecordingAudio by viewModel.isRecordingAudio.collectAsStateWithLifecycle()
    val recordingDuration by viewModel.recordingDuration.collectAsStateWithLifecycle()
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    val isCameraActive by viewModel.isCameraActive.collectAsStateWithLifecycle()
    val playingAudioId by viewModel.playingAudioMessageId.collectAsStateWithLifecycle()

    var textInput by remember { mutableStateOf("") }
    val lazyListState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    // Scroll to bottom whenever new messages arrive
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg),
        topBar = {
            TopAppBar(
                title = {
                    currentRoom?.let { room ->
                        Column {
                            Text(
                                text = room.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = Color.White
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.EnhancedEncryption, "e2ee", tint = SecureEmerald, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "AES-256 E2E • Clé active",
                                    fontSize = 11.sp,
                                    color = SecureEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                actions = {
                    currentRoom?.let { room ->
                        // Simulate an incoming call so the user can easily test the answer flow
                        IconButton(onClick = { viewModel.simulateIncomingCall(room.id, isVideo = false) }) {
                            Icon(
                                imageVector = Icons.Default.Phone,
                                contentDescription = "Simuler appel vocal entrant d'Alexandre",
                                tint = AmberLock
                            )
                        }

                        // Start secure outgoing voice call
                        IconButton(onClick = { viewModel.startCall(room.id, isVideo = false) }) {
                            Icon(
                                imageVector = Icons.Default.Call,
                                contentDescription = "Appel Vocal",
                                tint = SecureEmerald
                            )
                        }

                        // Start secure outgoing video call
                        IconButton(onClick = { viewModel.startCall(room.id, isVideo = true) }) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Appel Vidéo",
                                tint = TechCyan
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // Custom action button to toggle RAW CIPHERTEXT vs Decrypted text dynamic preview on the screen!
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(if (showCipherText) CipherTextRed.copy(alpha = 0.2f) else SecureEmerald.copy(alpha = 0.15f))
                            .clickable { viewModel.toggleCipherTextMode() }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = if (showCipherText) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = "Inspecteur",
                            tint = if (showCipherText) CipherTextRed else SecureEmerald,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (showCipherText) "Ciphertext" else "Plaintext",
                            color = if (showCipherText) CipherTextRed else SecureEmerald,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkSlateBg)
        ) {
            
            // Channel Banner stating secure keys status
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(vertical = 6.dp, horizontal = 12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.VerifiedUser, "Certifié", tint = SecureEmerald, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Données locales chiffrées. Clé secrète de salon: ${currentRoom?.sharedAesKey?.take(22)}...",
                        color = Color.LightGray.copy(alpha = 0.8f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // Message Scroll area
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    val isMine = currentAccount?.contactIdentifier == msg.senderId
                    
                    if (msg.senderId == "SYSTEM") {
                        // System Lock Message banner
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                modifier = Modifier
                                    .background(Color(0xFF1E293B).copy(alpha = 0.8f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Default.Lock, "Lock", tint = AmberLock, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (showCipherText) msg.cipherText.take(24) + "..." else CryptoEngine.decryptAES(msg.cipherText, currentRoom?.sharedAesKey ?: "", msg.initVector),
                                    fontSize = 11.sp,
                                    color = AmberLock,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    } else {
                        // Standard chat message bubble
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = if (isMine) Alignment.End else Alignment.Start
                        ) {
                            if (!isMine) {
                                Text(
                                    text = msg.senderName,
                                    color = SecureEmerald,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                                )
                            }

                            val bubbleBgColor = if (isMine) SecureEmeraldDark else CardSlateBg
                            val contentTextColor = if (isMine) Color.White else Color.White

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Card(
                                    shape = RoundedCornerShape(
                                        topStart = 16.dp,
                                        topEnd = 16.dp,
                                        bottomStart = if (isMine) 16.dp else 0.dp,
                                        bottomEnd = if (isMine) 0.dp else 16.dp
                                    ),
                                    colors = CardDefaults.cardColors(containerColor = bubbleBgColor),
                                    modifier = Modifier
                                        .weight(1f, fill = false)
                                        .widthIn(max = 280.dp)
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        // Decrypt text on-the-fly dynamically depending on E2EE Inspector state
                                        val outputText = remember(msg.cipherText, showCipherText, currentRoom?.sharedAesKey) {
                                            if (showCipherText) {
                                                msg.cipherText
                                            } else {
                                                CryptoEngine.decryptAES(msg.cipherText, currentRoom?.sharedAesKey ?: "", msg.initVector)
                                            }
                                        }

                                        // Render special media attachments
                                        when (msg.messageType) {
                                            "AUDIO" -> {
                                                val isPlaying = playingAudioId == msg.id
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(vertical = 4.dp)
                                                ) {
                                                    IconButton(
                                                        onClick = { viewModel.toggleAudioPlayback(msg.id) },
                                                        colors = IconButtonDefaults.iconButtonColors(containerColor = if (isMine) SecureEmerald else BorderSlate)
                                                    ) {
                                                        Icon(
                                                            imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                            contentDescription = "Vocal",
                                                            tint = if (isMine) DarkSlateBg else Color.White
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = if (showCipherText) "IV: ${msg.initVector.take(8)}" else "Note vocale de bout en bout",
                                                            fontSize = 13.sp,
                                                            color = contentTextColor,
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        // Simple live waveform canvas simulation
                                                        WaveformGraphic(isPlaying = isPlaying)
                                                    }
                                                    Text(
                                                        text = msg.mediaUri ?: "0:04",
                                                        fontSize = 11.sp,
                                                        color = Color.White.copy(alpha = 0.6f),
                                                        modifier = Modifier.padding(start = 6.dp)
                                                    )
                                                }
                                            }
                                            "IMAGE" -> {
                                                // Draws actual high quality cyber art visual representation
                                                CyberArtPhoto(photoKey = msg.mediaUri ?: "sec_lock")
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = outputText,
                                                    fontSize = 14.sp,
                                                    color = contentTextColor
                                                )
                                            }
                                            "VIDEO" -> {
                                                // Beautiful media element styled inside card
                                                Box(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .height(140.dp)
                                                        .clip(RoundedCornerShape(8.dp))
                                                        .background(Color.Black),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(Icons.Default.PlayCircle, "Video", tint = TechCyan, modifier = Modifier.size(48.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .align(Alignment.BottomEnd)
                                                            .padding(8.dp)
                                                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                                    ) {
                                                        Text("VIDÉO [E2EE] • ${msg.mediaUri ?: "0:15"}", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                                Spacer(modifier = Modifier.height(6.dp))
                                                Text(
                                                    text = outputText,
                                                    fontSize = 14.sp,
                                                    color = contentTextColor
                                                )
                                            }
                                            else -> {
                                                // Standard Text Message
                                                Text(
                                                    text = outputText,
                                                    fontSize = 14.sp,
                                                    color = contentTextColor,
                                                    fontFamily = if (showCipherText) FontFamily.Monospace else FontFamily.Default,
                                                    lineHeight = 20.sp
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(2.dp))
                                        
                                        // Message lock/delivery status indicator
                                        Row(
                                            horizontalArrangement = Arrangement.End,
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.align(Alignment.End)
                                        ) {
                                            Text(
                                                text = formatTime(msg.timestamp),
                                                fontSize = 9.sp,
                                                color = Color.White.copy(alpha = 0.5f)
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = "Chiffré",
                                                tint = SecureEmerald,
                                                modifier = Modifier.size(11.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stylized Camera simulator drawer pane
            AnimatedVisibility(
                visible = isCameraActive,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                CameraMockPane(
                    onTakePhoto = { viewModel.capturePhotoAndSend(it) },
                    onTakeVideo = { viewModel.captureVideoAndSend() },
                    onClose = { viewModel.toggleCamera(false) }
                )
            }

            // Bottom Audio recording active lock drawer
            if (isRecordingAudio) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Mic, "Micro", tint = CipherTextRed, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Enregistrement de l'audio sécurisé...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .background(CipherTextRed, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = formatSeconds(recordingDuration),
                                    color = CipherTextRed,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        IconButton(
                            onClick = { viewModel.stopAndSendAudio() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = SecureEmerald)
                        ) {
                            Icon(Icons.Default.Check, "Envoyer", tint = DarkSlateBg)
                        }
                    }
                }
            } else if (!isCameraActive) {
                // Regular input bar
                Surface(
                    color = DarkSlateBg,
                    border = androidx.compose.foundation.BorderStroke(1.dp, BorderSlate)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        // Camera Toggle
                        IconButton(onClick = { viewModel.toggleCamera(true) }) {
                            Icon(Icons.Default.CameraAlt, "Photo", tint = TechCyan)
                        }

                        // Mic Toggle
                        IconButton(onClick = { viewModel.startAudioRecording() }) {
                            Icon(Icons.Default.Mic, "Vocal", tint = TechCyan)
                        }

                        // Text Field
                        TextField(
                            value = textInput,
                            onValueChange = { textInput = it },
                            placeholder = { Text("Écrire un message chiffré...", fontSize = 14.sp, color = Color.White.copy(alpha = 0.5f)) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("message_input_box")
                        )

                        // Send Button
                        IconButton(
                            onClick = {
                                if (textInput.trim().isNotEmpty()) {
                                    viewModel.sendTextMessage(textInput)
                                    textInput = ""
                                }
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (textInput.trim().isNotEmpty()) SecureEmerald else Color.Transparent
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Send,
                                contentDescription = "Envoyer",
                                tint = if (textInput.trim().isNotEmpty()) DarkSlateBg else Color.White.copy(alpha = 0.4f)
                            )
                        }
                    }
                }
            }
        }
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: ChatViewModel,
    onNavigateBack: () -> Unit
) {
    val currentAccount by viewModel.currentAccount.collectAsStateWithLifecycle()
    var isEditingName by remember { mutableStateOf(false) }
    var inputName by remember { mutableStateOf("") }
    var inputStatus by remember { mutableStateOf("") }

    LaunchedEffect(currentAccount) {
        currentAccount?.let {
            inputName = it.name
            inputStatus = it.statusText
        }
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg),
        topBar = {
            TopAppBar(
                title = { Text("Configuration Profil E2EE", fontWeight = FontWeight.Bold, color = Color.White) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkSlateBg,
                    titleContentColor = Color.White
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(DarkSlateBg)
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            
            // Large Shield Avatar Icon
            Box(
                modifier = Modifier
                    .size(100.dp)
                    .background(CardSlateBg, CircleShape)
                    .drawBehind {
                        drawCircle(
                            color = SecureEmerald,
                            radius = size.minDimension / 2f + 4.dp.toPx(),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Https,
                    contentDescription = "Avatar",
                    tint = SecureEmerald,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // User Info Inputs
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("Informations personnelles", color = SecureEmerald, fontWeight = FontWeight.Bold, fontSize = 13.sp)

                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Nom d'utilisateur") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SecureEmerald,
                            unfocusedBorderColor = BorderSlate,
                            focusedLabelColor = SecureEmerald
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = inputStatus,
                        onValueChange = { inputStatus = it },
                        label = { Text("Statut") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White,
                            focusedBorderColor = SecureEmerald,
                            unfocusedBorderColor = BorderSlate,
                            focusedLabelColor = SecureEmerald
                        ),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            viewModel.updateProfile(inputName, inputStatus, "")
                            isEditingName = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = SecureEmerald),
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("Enregistrer les modifs", color = DarkSlateBg, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Cryptographic RSA Keys details. Shows real cryptographic credentials in readable formats!
            Card(
                colors = CardDefaults.cardColors(containerColor = CardSlateBg),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Key, "Clé", tint = TechCyan, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Identité Cryptographique (RSA-2048)", color = TechCyan, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Text(
                        text = "Votre clé publique certifie de manière unique vos messages. Personne d'autre ne possède votre clé privée.",
                        color = Color.LightGray.copy(alpha = 0.7f),
                        fontSize = 11.sp
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("CLÉ PUBLIQUE (RSA BASE-64)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = currentAccount?.rsaPublicKey ?: "Non générée",
                            color = SecureEmerald,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text("CLÉ PRIVÉE (STOCKAGE MATÉRIEL SÉCURISÉ)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
                            .padding(8.dp)
                    ) {
                        Text(
                            text = currentAccount?.rsaPrivateKey ?: "Non générée",
                            color = CipherTextRed,
                            fontSize = 9.sp,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}


// Dynamic helper rendering a cute moving line sound graph
@Composable
fun WaveformGraphic(isPlaying: Boolean) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(24.dp)
    ) {
        val bars = 30
        val space = size.width / bars
        val random = java.util.Random(42)
        for (i in 0 until bars) {
            val hFactor = if (isPlaying) {
                // Adds simulated sine wave motion on playback
                Math.sin(System.currentTimeMillis().toDouble() / 150.0 + i).toFloat() * 0.4f + 0.6f
            } else {
                random.nextFloat() * 0.7f + 0.3f
            }
            val valH = size.height * hFactor * 0.8f
            val topY = (size.height - valH) / 2f
            drawLine(
                color = if (isPlaying) InfoSecureIndicator() else Color.White.copy(alpha = 0.4f),
                start = Offset(i * space + space / 2, topY),
                end = Offset(i * space + space / 2, topY + valH),
                strokeWidth = 2.dp.toPx()
            )
        }
    }
}

private fun InfoSecureIndicator() = SecureEmerald


// Dynamic drawing helper for shared E2E photos
@Composable
fun CyberArtPhoto(photoKey: String) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(130.dp)
            .clip(RoundedCornerShape(8.dp))
    ) {
        // Linear colored gradient background
        val brush = Brush.linearGradient(
            colors = listOf(CardSlateBg, Color(0xFF0F172A))
        )
        drawRect(brush = brush)

        // Draw modern security pattern
        val color = SecureEmerald.copy(alpha = 0.2f)
        for (i in 0..size.width.toInt() step 50) {
            drawLine(
                color = color,
                start = Offset(i.toFloat(), 0f),
                end = Offset(i.toFloat(), size.height),
                strokeWidth = 1f
            )
        }
        for (j in 0..size.height.toInt() step 50) {
            drawLine(
                color = color,
                start = Offset(0f, j.toFloat()),
                end = Offset(size.width, j.toFloat()),
                strokeWidth = 1f
            )
        }

        // Draw dynamic shield & security symbol inside the mocked photo
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(
            color = TechCyan.copy(alpha = 0.15f),
            radius = 35.dp.toPx(),
            center = center,
            style = Stroke(width = 2.dp.toPx())
        )

        // Lock design path
        val path = Path().apply {
            moveTo(center.x, center.y - 12.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y - 6.dp.toPx())
            lineTo(center.x + 10.dp.toPx(), center.y + 12.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y + 12.dp.toPx())
            lineTo(center.x - 10.dp.toPx(), center.y - 6.dp.toPx())
            close()
        }
        drawPath(path, color = TechCyan.copy(alpha = 0.6f))
        
        drawCircle(
            color = TechCyan,
            radius = 4.dp.toPx(),
            center = center
        )
    }
}


// Interactive Camera Viewport Simulator Pane inside chat keyboard area
@Composable
fun CameraMockPane(
    onTakePhoto: (String) -> Unit,
    onTakeVideo: () -> Unit,
    onClose: () -> Unit
) {
    var selectedPresetIndex by remember { mutableStateOf(0) }
    val presets = listOf("sec_lock" to "🔒 Cryptogramme", "graph_cyber" to "📊 Trace Réseau", "matrix_code" to "💻 Code Cipher")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SIMULATEUR APPAREIL CAMERA SÉCURISÉ", color = SecureEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
            IconButton(onClick = onClose) {
                Icon(Icons.Default.Close, "Fermer", tint = Color.White)
            }
        }

        // Dynamic simulated raw visualizer representing the lens capture activity
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(CardSlateBg)
                .drawBehind {
                    // Draw custom graphic patterns
                    val gridColor = SecureEmerald.copy(alpha = 0.2f)
                    val width = size.width
                    val height = size.height
                    
                    drawLine(gridColor, Offset(width/2, 0f), Offset(width/2, height), strokeWidth = 2f)
                    drawLine(gridColor, Offset(0f, height/2), Offset(width, height/2), strokeWidth = 2f)
                    drawCircle(gridColor, radius = 50.dp.toPx(), center = Offset(width/2, height/2), style = Stroke(width = 1.dp.toPx()))
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.VideoCameraFront, "Lens", tint = SecureEmerald, modifier = Modifier.size(32.dp))
                Text(
                    text = "LENS ACTIVE: " + presets[selectedPresetIndex].second.uppercase(),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Preset switcher to simulate different secure snapshots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            presets.forEachIndexed { idx, pair ->
                val active = selectedPresetIndex == idx
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(if (active) SecureEmerald else BorderSlate, RoundedCornerShape(8.dp))
                        .clickable { selectedPresetIndex = idx }
                        .padding(vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(pair.second, color = if (active) DarkSlateBg else Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Action Capture triggers
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Photo capture button
            Button(
                onClick = { onTakePhoto(presets[selectedPresetIndex].first) },
                colors = ButtonDefaults.buttonColors(containerColor = SecureEmerald)
            ) {
                Icon(Icons.Default.PhotoCamera, "Snap", tint = DarkSlateBg)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Capturer Photo", color = DarkSlateBg, fontWeight = FontWeight.Bold)
            }

            // Video capture button
            Button(
                onClick = onTakeVideo,
                colors = ButtonDefaults.buttonColors(containerColor = TechCyan)
            ) {
                Icon(Icons.Default.Videocam, "Record", tint = DarkSlateBg)
                Spacer(modifier = Modifier.width(6.dp))
                Text("Prendre Vidéo (15s)", color = DarkSlateBg, fontWeight = FontWeight.Bold)
            }
        }
    }
}


@Composable
fun E2EECallScreen(
    viewModel: ChatViewModel,
    session: com.example.CallSession
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkSlateBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // If it's a Connected Video call, show rich dynamic background feed simulator
        if (session.callType == com.example.CallType.VIDEO && session.status == com.example.CallStatus.CONNECTED) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                // Animated circular feed lines representing video encryption & live stream
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val drawTime = System.currentTimeMillis()
                    val linesCount = 8
                    for (i in 0 until linesCount) {
                        val xOffset = Math.sin(drawTime.toDouble() / 1200.0 + i) * 20.dp.toPx()
                        val yOffset = Math.cos(drawTime.toDouble() / 1200.0 + i) * 20.dp.toPx()
                        drawCircle(
                            color = TechCyan.copy(alpha = 0.06f),
                            radius = (80 + i * 40).dp.toPx(),
                            center = Offset(size.width / 2f + xOffset.toFloat(), size.height / 2f + yOffset.toFloat()),
                            style = Stroke(width = 2.dp.toPx())
                        )
                    }

                    // Tech grid lines
                    val step = 100f
                    for (x in 0..size.width.toInt() step step.toInt()) {
                        drawLine(
                            color = TechCyan.copy(alpha = 0.04f),
                            start = Offset(x.toFloat(), 0f),
                            end = Offset(x.toFloat(), size.height),
                            strokeWidth = 1f
                        )
                    }
                }
                
                // Centered video peer overlay
                Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .background(CardSlateBg.copy(alpha = 0.6f), CircleShape)
                            .drawBehind {
                                drawCircle(
                                    color = TechCyan,
                                    radius = size.minDimension / 2f + 4.dp.toPx(),
                                    style = Stroke(width = 3.dp.toPx())
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = session.partnerName.take(1).uppercase(),
                            color = Color.White,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = session.partnerName,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "FLUX VIDÉO CHIFFRÉ E2EE",
                        color = SecureEmerald,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            // Floating Local Camera Preview Corner
            if (session.isVideoEnabled) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 40.dp, end = 20.dp)
                        .size(width = 90.dp, height = 130.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.Black)
                        .border(1.5.dp, SecureEmerald, RoundedCornerShape(12.dp))
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawRect(color = Color(0xFF0F172A))
                        val p = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(size.width, size.height)
                            moveTo(size.width, 0f)
                            lineTo(0f, size.height)
                        }
                        drawPath(p, color = SecureEmerald.copy(alpha = 0.12f), style = Stroke(width = 1.dp.toPx()))
                        
                        // Live horizontal sweep indicator
                        val sweepY = (System.currentTimeMillis() % 2500) / 2500f * size.height
                        drawLine(
                            color = SecureEmerald.copy(alpha = 0.35f),
                            start = Offset(0f, sweepY),
                            end = Offset(size.width, sweepY),
                            strokeWidth = 2.dp.toPx()
                        )
                    }
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(4.dp)
                            .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text("Vous (E2EE)", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            // Audio Call or connecting state: elegant centered user profile
            Column(
                modifier = Modifier
                    .align(Alignment.Center)
                    .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Pulsing calling bubble
                val pulseScale = if (session.status == com.example.CallStatus.CONNECTED) 1.05f else 1f
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(CardSlateBg, CircleShape)
                        .drawBehind {
                            drawCircle(
                                color = if (session.status == com.example.CallStatus.INCOMING) AmberLock else SecureEmerald,
                                radius = (size.minDimension / 2f + 6.dp.toPx()) * pulseScale,
                                style = Stroke(width = 3.dp.toPx())
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (session.callType == com.example.CallType.VIDEO) Icons.Default.Videocam else Icons.Default.Call,
                        contentDescription = "Portrait",
                        tint = if (session.status == com.example.CallStatus.INCOMING) AmberLock else SecureEmerald,
                        modifier = Modifier.size(50.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = session.partnerName,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 24.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Beautiful call status subtitle
                Text(
                    text = when (session.status) {
                        com.example.CallStatus.INCOMING -> "Appel ${if (session.callType == com.example.CallType.VIDEO) "vidéo" else "vocal"} sécurisé entrant..."
                        com.example.CallStatus.OUTGOING -> {
                            if (session.durationSeconds == -1) "Sonnerie..." else "Chiffrement de la liaison..."
                        }
                        com.example.CallStatus.CONNECTED -> "Appel de bout en bout en cours..."
                        com.example.CallStatus.ENDED -> "Appel terminé"
                        else -> ""
                    },
                    color = if (session.status == com.example.CallStatus.INCOMING) AmberLock else SecureEmerald,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )

                // Render E2EE active wave line when active calling
                if (session.status == com.example.CallStatus.CONNECTED) {
                    Spacer(modifier = Modifier.height(30.dp))
                    Box(modifier = Modifier.width(180.dp)) {
                        WaveformGraphic(isPlaying = !session.isMuted)
                    }
                }
            }
        }

        // Standard Top status bar showing security details
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.VerifiedUser, null, tint = SecureEmerald, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "DELKA E2EE CALL PROTOCOL • SECURE",
                color = SecureEmerald,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace
            )
        }

        // Overlay actions at the bottom of dialing/connected and incoming screens
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(bottom = 36.dp, start = 24.dp, end = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {

            // Display security fingerprint validator during connected calls
            if (session.status == com.example.CallStatus.CONNECTED) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.Black.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, SecureEmerald.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Shield, null, tint = SecureEmerald, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                "SIGNATURE CRYPTO DU SALON",
                                color = SecureEmerald,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Vérifiez l'intégrité de la liaison Delka Crypt en confirmant ces blocs.",
                            color = Color.LightGray.copy(alpha = 0.7f),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Consistent pseudorandom sha block
                        val finger = remember(session.aesKey) {
                            val hex = "ABCDEF0123456789"
                            val rand = java.util.Random(session.aesKey.hashCode().toLong())
                            val p1 = "" + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)]
                            val p2 = "" + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)]
                            val p3 = "" + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)] + hex[rand.nextInt(16)]
                            "$p1  -  $p2  -  $p3"
                        }
                        Text(
                            text = finger,
                            color = TechCyan,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 1.sp
                        )
                    }
                }
            }

            // Connected Timer displaying MM:SS
            if (session.status == com.example.CallStatus.CONNECTED) {
                Text(
                    text = formatSeconds(session.durationSeconds),
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }

            // Primary Dial Controls (decline / accept or audio options)
            if (session.status == com.example.CallStatus.INCOMING) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Decline Incoming Box
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { viewModel.endCall() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = CipherTextRed),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(Icons.Default.CallEnd, "Rejeter", tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Décliner", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    // Accept Incoming Box
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { viewModel.answerCall() },
                            colors = IconButtonDefaults.iconButtonColors(containerColor = SecureEmerald),
                            modifier = Modifier.size(60.dp)
                        ) {
                            Icon(Icons.Default.Call, "Répondre", tint = DarkSlateBg, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Répondre", color = Color.White.copy(alpha = 0.8f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Outgoing Dialing or Connected controls
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Mute Toggle Icon
                    IconButton(
                        onClick = { viewModel.toggleMute() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (session.isMuted) CipherTextRed else CardSlateBg
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (session.isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                            contentDescription = "MUTE",
                            tint = Color.White
                        )
                    }

                    // End/Cancel Button
                    IconButton(
                        onClick = { viewModel.endCall() },
                        colors = IconButtonDefaults.iconButtonColors(containerColor = CipherTextRed),
                        modifier = Modifier.size(60.dp)
                    ) {
                        Icon(Icons.Default.CallEnd, "Raccrocher", tint = Color.White, modifier = Modifier.size(28.dp))
                    }

                    // Speaker Speakerphone toggle
                    IconButton(
                        onClick = { viewModel.toggleSpeaker() },
                        colors = IconButtonDefaults.iconButtonColors(
                            containerColor = if (session.isSpeakerOn) SecureEmerald else CardSlateBg
                        ),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Icon(
                            imageVector = if (session.isSpeakerOn) Icons.Default.VolumeUp else Icons.Default.VolumeMute,
                            contentDescription = "SPEAKER",
                            tint = if (session.isSpeakerOn) DarkSlateBg else Color.White
                        )
                    }

                    // Camera/Video feed disable toggle
                    if (session.callType == com.example.CallType.VIDEO && session.status == com.example.CallStatus.CONNECTED) {
                        IconButton(
                            onClick = { viewModel.toggleVideoEnabled() },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = if (session.isVideoEnabled) SecureEmerald else CardSlateBg
                            ),
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (session.isVideoEnabled) Icons.Default.Videocam else Icons.Default.VideocamOff,
                                contentDescription = "VIDEO_FEED",
                                tint = if (session.isVideoEnabled) DarkSlateBg else Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}


// Formatting helpers
private fun formatTime(millis: Long): String {
    val date = java.util.Date(millis)
    val sdf = java.text.SimpleDateFormat("HH:mm", java.util.Locale.FRANCE)
    return sdf.format(date)
}

private fun formatSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}
