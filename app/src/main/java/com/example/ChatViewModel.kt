package com.example

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ChatViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = ChatRepository(application)

    // Current active logged in account
    val currentAccount: StateFlow<Account?> = repository.currentAccount

    // All available local accounts
    val allAccounts: StateFlow<List<Account>> = repository.allAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All available general/private chat rooms
    val chatRooms: StateFlow<List<ChatRoom>> = repository.chatRooms
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Selected room id
    private val _selectedRoomId = MutableStateFlow<Long?>(null)
    val selectedRoomId: StateFlow<Long?> = _selectedRoomId.asStateFlow()

    // Current selected chat room object
    private val _currentRoom = MutableStateFlow<ChatRoom?>(null)
    val currentRoom: StateFlow<ChatRoom?> = _currentRoom.asStateFlow()

    // Flag to see if we show raw SQLite ciphertext or decrypted clean text. Shows E2EE visibly!
    private val _showCipherText = MutableStateFlow(false)
    val showCipherText: StateFlow<Boolean> = _showCipherText.asStateFlow()

    // Flow of messages for the selected room
    val activeMessages: StateFlow<List<Message>> = _selectedRoomId
        .flatMapLatest { id ->
            if (id != null) {
                repository.getMessagesFlow(id)
            } else {
                flowOf(emptyList())
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state for audio recording
    private val _isRecordingAudio = MutableStateFlow(false)
    val isRecordingAudio: StateFlow<Boolean> = _isRecordingAudio.asStateFlow()

    private val _recordingDuration = MutableStateFlow(0)
    val recordingDuration: StateFlow<Int> = _recordingDuration.asStateFlow()

    // UI state for mock camera views
    private val _isCameraActive = MutableStateFlow(false)
    val isCameraActive: StateFlow<Boolean> = _isCameraActive.asStateFlow()

    // Currently playing audio message ID
    private val _playingAudioMessageId = MutableStateFlow<Long?>(null)
    val playingAudioMessageId: StateFlow<Long?> = _playingAudioMessageId.asStateFlow()

    init {
        viewModelScope.launch {
            // Seed default mock data if database is empty on fresh startup
            repository.seedMockDataIfEmpty()
            
            // Auto login to first available or seed profile
            val profiles = repository.allAccounts.stateIn(this).value
            if (profiles.isNotEmpty()) {
                repository.loginToAccount(profiles.first().contactIdentifier)
            }
        }
    }

    // Login/switch account
    fun login(contactId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val ok = repository.loginToAccount(contactId)
            if (ok) {
                // Clear active room selection when we switch profiles.
                _selectedRoomId.value = null
                _currentRoom.value = null
                onSuccess()
            }
        }
    }

    // Create a new Account
    fun register(contactId: String, name: String, statusText: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val ok = repository.registerAccount(contactId, name, statusText)
            if (ok) {
                onSuccess()
            }
        }
    }

    // Logout
    fun logout(onSuccess: () -> Unit) {
        repository.logout()
        _selectedRoomId.value = null
        _currentRoom.value = null
        onSuccess()
    }

    // Update current user profile
    fun updateProfile(name: String, statusText: String, profilePhotoUrl: String) {
        viewModelScope.launch {
            repository.updateProfile(name, statusText, profilePhotoUrl)
        }
    }

    // Create a new salon
    fun createRoom(name: String, description: String, isPrivate: Boolean, code: String, onCreated: (Long) -> Unit) {
        viewModelScope.launch {
            val id = repository.createChatRoom(name, description, isPrivate, code)
            if (id != -1L) {
                onCreated(id)
            }
        }
    }

    // Select active room
    fun selectRoom(roomId: Long) {
        viewModelScope.launch {
            val room = repository.joinChatRoom(roomId)
            if (room != null) {
                _selectedRoomId.value = roomId
                _currentRoom.value = room
            }
        }
    }

    // Toggle E2EE inspect mode
    fun toggleCipherTextMode() {
        _showCipherText.value = !_showCipherText.value
    }

    // Send text message in active room
    fun sendTextMessage(content: String) {
        val rId = _selectedRoomId.value ?: return
        if (content.trim().isEmpty()) return
        viewModelScope.launch {
            repository.sendMessage(roomId = rId, plainTextContent = content.trim(), messageType = "TEXT")
        }
    }

    // Simulate sending audio message
    fun startAudioRecording() {
        _isRecordingAudio.value = true
        _recordingDuration.value = 0
        viewModelScope.launch {
            while (_isRecordingAudio.value) {
                kotlinx.coroutines.delay(1000)
                _recordingDuration.value += 1
            }
        }
    }

    fun stopAndSendAudio() {
        if (!_isRecordingAudio.value) return
        val duration = _recordingDuration.value
        _isRecordingAudio.value = false
        val rId = _selectedRoomId.value ?: return
        
        viewModelScope.launch {
            val mockAudioDurationLabel = if (duration > 0) {
                val secStr = (duration % 60).toString().padStart(2, '0')
                "${duration / 60}:$secStr"
            } else "0:04"
            
            repository.sendMessage(
                roomId = rId,
                plainTextContent = "Note vocale ($mockAudioDurationLabel)",
                messageType = "AUDIO",
                mediaUri = mockAudioDurationLabel
            )
        }
    }

    // Simulate camera viewport
    fun toggleCamera(active: Boolean) {
        _isCameraActive.value = active
    }

    fun capturePhotoAndSend(mockPhotoName: String) {
        val rId = _selectedRoomId.value ?: return
        _isCameraActive.value = false
        viewModelScope.launch {
            repository.sendMessage(
                roomId = rId,
                plainTextContent = "Photo partagée sécurisée",
                messageType = "IMAGE",
                mediaUri = mockPhotoName // E.g. "shield_key", "cyber_neon" to draw stylized graphic placeholders
            )
        }
    }

    fun captureVideoAndSend() {
        val rId = _selectedRoomId.value ?: return
        _isCameraActive.value = false
        viewModelScope.launch {
            repository.sendMessage(
                roomId = rId,
                plainTextContent = "Vidéo partagée sécurisée",
                messageType = "VIDEO",
                mediaUri = "0:15" // Video length
            )
        }
    }

    // Plays the audio note inside a bubble with animated progression
    fun toggleAudioPlayback(messageId: Long) {
        if (_playingAudioMessageId.value == messageId) {
            _playingAudioMessageId.value = null
        } else {
            _playingAudioMessageId.value = messageId
            // Simulates auto stopping/pausing after a few seconds
            viewModelScope.launch {
                kotlinx.coroutines.delay(5000)
                if (_playingAudioMessageId.value == messageId) {
                    _playingAudioMessageId.value = null
                }
            }
        }
    }

    // --- IMMERSIVE CRYPTOGRAPHIC E2EE CALLING MODULE ---

    // Active calling session state
    private val _callSession = MutableStateFlow<CallSession?>(null)
    val callSession: StateFlow<CallSession?> = _callSession.asStateFlow()

    fun startCall(roomId: Long, isVideo: Boolean) {
        val room = chatRooms.value.find { it.id == roomId } ?: return
        val partnerName = if (room.name.contains("IA", ignoreCase = true)) {
            "Chiffobot (🔐 Agent Sécurisé)"
        } else {
            "Alexandre (🔒 Ami E2EE)"
        }
        val callType = if (isVideo) CallType.VIDEO else CallType.VOICE
        val newSession = CallSession(
            roomId = roomId,
            partnerName = partnerName,
            callType = callType,
            status = CallStatus.OUTGOING,
            aesKey = CryptoEngine.generateAESKey()
        )
        _callSession.value = newSession

        // Simulate connection, E2EE key handshake, and companion answering
        viewModelScope.launch {
            kotlinx.coroutines.delay(1000) // Connecting...
            val sessionConnecting = _callSession.value
            if (sessionConnecting != null && sessionConnecting.status == CallStatus.OUTGOING) {
                // Ringing...
                _callSession.value = sessionConnecting.copy(durationSeconds = -1) // -1 indicates Ringing state in UI
                kotlinx.coroutines.delay(2000)
                val sessionRinging = _callSession.value
                if (sessionRinging != null && sessionRinging.status == CallStatus.OUTGOING) {
                    // Answered, activate call
                    _callSession.value = sessionRinging.copy(status = CallStatus.CONNECTED, durationSeconds = 0)
                    
                    // Call duration ticker
                    while (_callSession.value?.status == CallStatus.CONNECTED) {
                        kotlinx.coroutines.delay(1000)
                        val s = _callSession.value
                        if (s != null && s.status == CallStatus.CONNECTED) {
                            _callSession.value = s.copy(durationSeconds = s.durationSeconds + 1)
                        }
                    }
                }
            }
        }
    }

    fun answerCall() {
        val session = _callSession.value ?: return
        _callSession.value = session.copy(status = CallStatus.CONNECTED, durationSeconds = 0)
        viewModelScope.launch {
            while (_callSession.value?.status == CallStatus.CONNECTED) {
                kotlinx.coroutines.delay(1000)
                val s = _callSession.value
                if (s != null && s.status == CallStatus.CONNECTED) {
                    _callSession.value = s.copy(durationSeconds = s.durationSeconds + 1)
                }
            }
        }
    }

    fun endCall() {
        val session = _callSession.value ?: return
        _callSession.value = session.copy(status = CallStatus.ENDED)
        viewModelScope.launch {
            kotlinx.coroutines.delay(1200)
            if (_callSession.value?.status == CallStatus.ENDED) {
                _callSession.value = null
            }
        }
    }

    fun toggleMute() {
        val s = _callSession.value ?: return
        _callSession.value = s.copy(isMuted = !s.isMuted)
    }

    fun toggleSpeaker() {
        val s = _callSession.value ?: return
        _callSession.value = s.copy(isSpeakerOn = !s.isSpeakerOn)
    }

    fun toggleVideoEnabled() {
        val s = _callSession.value ?: return
        _callSession.value = s.copy(isVideoEnabled = !s.isVideoEnabled)
    }

    fun simulateIncomingCall(roomId: Long, isVideo: Boolean) {
        val room = chatRooms.value.find { it.id == roomId } ?: return
        val partnerName = if (room.name.contains("IA", ignoreCase = true)) {
            "Chiffobot (🔐 Agent Sécurisé)"
        } else {
            "Alexandre (🔒 Ami E2EE)"
        }
        val callType = if (isVideo) CallType.VIDEO else CallType.VOICE
        _callSession.value = CallSession(
            roomId = roomId,
            partnerName = partnerName,
            callType = callType,
            status = CallStatus.INCOMING,
            aesKey = CryptoEngine.generateAESKey()
        )
    }
}

enum class CallType { VOICE, VIDEO }
enum class CallStatus { IDLE, OUTGOING, INCOMING, CONNECTED, ENDED }

data class CallSession(
    val roomId: Long,
    val partnerName: String,
    val callType: CallType,
    val status: CallStatus,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isVideoEnabled: Boolean = true,
    val aesKey: String = ""
)
