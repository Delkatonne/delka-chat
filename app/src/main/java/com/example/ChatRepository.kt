package com.example

import android.content.Context
import androidx.room.Room
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import java.io.File
import java.io.FileOutputStream

class ChatRepository(private val context: Context) {

    private val database: AppDatabase = Room.databaseBuilder(
        context.applicationContext,
        AppDatabase::class.java,
        "secure_chat_db"
    )
    .fallbackToDestructiveMigration()
    .build()

    private val accountDao = database.accountDao()
    private val chatRoomDao = database.chatRoomDao()
    private val messageDao = database.messageDao()

    // Tracking the currently logged in Account
    private val _currentAccount = MutableStateFlow<Account?>(null)
    val currentAccount: StateFlow<Account?> = _currentAccount.asStateFlow()

    // List of all registered accounts (to enable easy user switching to test conversational E2EE)
    val allAccounts: Flow<List<Account>> = accountDao.getAllAccountsFlow()

    // Realtime flow of all available chat rooms (salons)
    val chatRooms: Flow<List<ChatRoom>> = chatRoomDao.getAllRoomsFlow()

    init {
        // We will seed some initial data on first initialization so the app doesn't start completely blank if preferred,
        // but let's let the user register naturally first, and we can pre-create a default room/companion as well.
    }

    // Register a new user with email or phone
    suspend fun registerAccount(contactId: String, name: String, statusText: String = "Sécurisé avec E2EE"): Boolean {
        // Generate RSA user-owned e2ee Identity Keys
        val keyPair = CryptoEngine.generateRSAKeyPair()
        val pubKeyStr = CryptoEngine.rsaPublicKeyToString(keyPair)
        val privKeyStr = CryptoEngine.rsaPrivateKeyToString(keyPair)

        val newAccount = Account(
            contactIdentifier = contactId.trim(),
            name = name.trim(),
            statusText = statusText,
            rsaPublicKey = pubKeyStr,
            rsaPrivateKey = privKeyStr
        )
        accountDao.insertAccount(newAccount)
        _currentAccount.value = newAccount
        return true
    }

    // Switch active user session or login
    suspend fun loginToAccount(contactId: String): Boolean {
        val account = accountDao.getAccountById(contactId.trim())
        return if (account != null) {
            _currentAccount.value = account
            true
        } else {
            false
        }
    }

    // Logout
    fun logout() {
        _currentAccount.value = null
    }

    // Update active user profile
    suspend fun updateProfile(name: String, statusText: String, profilePhotoUrl: String) {
        val current = _currentAccount.value ?: return
        val updated = current.copy(
            name = name,
            statusText = statusText,
            profilePhotoUrl = profilePhotoUrl
        )
        accountDao.insertAccount(updated)
        _currentAccount.value = updated
    }

    // Create a new Salon (Private Chat Room) with its unique symmetric AES encryption key
    suspend fun createChatRoom(name: String, description: String, isPrivate: Boolean, passCode: String = ""): Long {
        val currentUser = _currentAccount.value ?: return -1
        
        // Generate a cryptographically strong unique AES room key for absolute E2EE
        val roomAesKey = CryptoEngine.generateAESKey()

        val room = ChatRoom(
            name = name,
            description = description,
            isPrivate = isPrivate,
            passCode = passCode,
            sharedAesKey = roomAesKey,
            creatorId = currentUser.contactIdentifier
        )
        
        val roomId = chatRoomDao.insertRoom(room)

        // Seed an initial systems welcome info message
        val welcomePair = CryptoEngine.encryptAES(
            plainText = "🔑 Salon sécurisé créé. Chiffrement de bout en bout activé pour tous les participants.",
            aesKeyStr = roomAesKey
        )
        val systemMessage = Message(
            roomId = roomId,
            senderId = "SYSTEM",
            senderName = "Sécurité",
            cipherText = welcomePair.first,
            initVector = welcomePair.second,
            messageType = "TEXT"
        )
        messageDao.insertMessage(systemMessage)

        return roomId
    }

    // Join a room (if it exists, we can double check)
    suspend fun joinChatRoom(roomId: Long): ChatRoom? {
        return chatRoomDao.getRoomById(roomId)
    }

    // Get live messages for a specific room
    fun getMessagesFlow(roomId: Long): Flow<List<Message>> {
        return messageDao.getMessagesForRoomFlow(roomId)
    }

    // Encrypt and send a regular Text or Media message to a Chat Room
    suspend fun sendMessage(
        roomId: Long,
        plainTextContent: String,
        messageType: String = "TEXT",
        mediaUri: String? = null
    ): Boolean {
        val currentUser = _currentAccount.value ?: return false
        val room = chatRoomDao.getRoomById(roomId) ?: return false

        // 1. Perform client side E2EE encryption using the Room's symmetric AES standard key
        val encryptedPair = CryptoEngine.encryptAES(plainTextContent, room.sharedAesKey)
        
        val message = Message(
            roomId = roomId,
            senderId = currentUser.contactIdentifier,
            senderName = currentUser.name,
            cipherText = encryptedPair.first,
            initVector = encryptedPair.second,
            messageType = messageType,
            mediaUri = mediaUri,
            timestamp = System.currentTimeMillis()
        )

        messageDao.insertMessage(message)

        // 2. Trigger automated companion response simulator to emulate a highly active real-time messaging server
        triggerSimulatedReply(roomId, room, currentUser)

        return true
    }

    // Simulates an end-to-end encrypted real-time responder companion inside the private salon
    private suspend fun triggerSimulatedReply(roomId: Long, room: ChatRoom, currentUser: Account) {
        val companionName = when {
            room.name.contains("IA", ignoreCase = true) -> "Chiffobot (🔐 Agent Sécurisé)"
            else -> "Alexandre (🔒 Ami E2EE)"
        }
        val companionId = "alexandre_companion_id"

        // Ensure companion account exists locally so we can reference it
        if (accountDao.getAccountById(companionId) == null) {
            val companionKeyPair = CryptoEngine.generateRSAKeyPair()
            val companionPub = CryptoEngine.rsaPublicKeyToString(companionKeyPair)
            val companionPriv = CryptoEngine.rsaPrivateKeyToString(companionKeyPair)
            accountDao.insertAccount(
                Account(
                    contactIdentifier = companionId,
                    name = companionName,
                    statusText = "Seulement en ligne via chiffrement de bout en bout",
                    rsaPublicKey = companionPub,
                    rsaPrivateKey = companionPriv
                )
            )
        }

        // We run a small non-blocking delay to simulate network latency, then respond
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launchDelayed(1500) {
            val lastUserMessage = messageDao.getMessagesForRoom(roomId).lastOrNull { it.senderId == currentUser.contactIdentifier }
            val decryptedUserText = lastUserMessage?.let {
                CryptoEngine.decryptAES(it.cipherText, room.sharedAesKey, it.initVector)
            } ?: ""

            // Decide on a beautiful interactive automatic response based on message content
            val responseText = when {
                lastUserMessage?.messageType == "AUDIO" -> {
                    "🎤 J'ai bien reçu ton message audio de bout en bout ! Le son est parfaitement net, c'est super fluide de communiquer ainsi en sécurité."
                }
                lastUserMessage?.messageType == "IMAGE" -> {
                    "📷 La photo que tu as partagée s'est transmise instantanément et reste indéchiffrable par quiconque en dehors de nous !"
                }
                lastUserMessage?.messageType == "VIDEO" -> {
                    "🎬 Bien reçu ta vidéo ! Notre canal d'échange est ultra rapide et cryptographiquement fiable."
                }
                decryptedUserText.contains("salut", ignoreCase = true) || decryptedUserText.contains("bonjour", ignoreCase = true) -> {
                    "Bonjour ${currentUser.name} ! Bienvenue sur cette messagerie E2EE d'échange en temps réel."
                }
                decryptedUserText.contains("comment", ignoreCase = true) && decryptedUserText.contains("va", ignoreCase = true) -> {
                    "Tout fonctionne à merveille ici ! Sentez-vous libre d'échanger des secrets : nos communications sont entièrement protégées."
                }
                decryptedUserText.contains("clef", ignoreCase = true) || decryptedUserText.contains("cle", ignoreCase = true) || decryptedUserText.contains("crypto", ignoreCase = true) -> {
                    "🔑 Absolument ! Mon identité est certifiée par ma clé RSA publique. Toutes les données transitent sous ciphertext AES-256."
                }
                else -> {
                    "🔒 Message sécurisé reçu de bout en bout ! N'hésite pas à essayer d'allumer le mode 'Détails Cryptographiques' en haut du salon pour inspecter les métadonnées de notre clé AES commune !"
                }
            }

            // Encrypt and post companion response
            val encryptedResponse = CryptoEngine.encryptAES(responseText, room.sharedAesKey)
            val replyMessage = Message(
                roomId = roomId,
                senderId = companionId,
                senderName = companionName,
                cipherText = encryptedResponse.first,
                initVector = encryptedResponse.second,
                messageType = "TEXT",
                mediaUri = null,
                timestamp = System.currentTimeMillis()
            )
            messageDao.insertMessage(replyMessage)
        }
    }

    // Seeding default initial demonstration user scenarios and messaging channels
    suspend fun seedMockDataIfEmpty() {
        val accounts = accountDao.getAllAccounts()
        if (accounts.isEmpty()) {
            // Register a default primary test profile so application opens instantly to a smooth screen
            registerAccount("user@test.io", "Thomas Anderson")
            
            // Create a general channel
            val personalRoomId = createChatRoom(
                name = "🔒 Salon Confidentiel",
                description = "Un canal à chiffrement asymétrique pour des communications ultra-sécurisées",
                isPrivate = true,
                passCode = ""
            )

            // Seed a welcome companion greeting
            val room = chatRoomDao.getRoomById(personalRoomId)!!
            val initialPayload = "Bonjour Thomas ! Je suis ravi de te retrouver dans notre salon privé. Sache que nos clés partagées AES sont générées localement."
            val cipher = CryptoEngine.encryptAES(initialPayload, room.sharedAesKey)
            val welcomeMsg = Message(
                roomId = personalRoomId,
                senderId = "alexandre_companion_id",
                senderName = "Alexandre (🔒 Ami E2EE)",
                cipherText = cipher.first,
                initVector = cipher.second,
                messageType = "TEXT"
            )
            messageDao.insertMessage(welcomeMsg)
        }
    }

    // Scope extension helper for dispatch delay
    private fun kotlinx.coroutines.CoroutineScope.launchDelayed(
        timeMillis: Long,
        block: suspend kotlinx.coroutines.CoroutineScope.() -> Unit
    ) {
        this.launch(kotlinx.coroutines.Dispatchers.IO) {
            kotlinx.coroutines.delay(timeMillis)
            block()
        }
    }
}
