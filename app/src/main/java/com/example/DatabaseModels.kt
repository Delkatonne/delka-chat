package com.example

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val contactIdentifier: String, // email or phone number
    val name: String,
    val profilePhotoUrl: String = "",
    val statusText: String = "Disponible",
    val rsaPublicKey: String,
    val rsaPrivateKey: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_rooms")
data class ChatRoom(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val description: String = "",
    val isPrivate: Boolean = true,
    val passCode: String = "", // Optional password to join
    val sharedAesKey: String,   // Symmetric E2EE Key of the Room
    val creatorId: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val roomId: Long,
    val senderId: String,
    val senderName: String,
    val cipherText: String,     // E2EE encrypted content stored in SQLite
    val initVector: String,     // Initialization Vector used for AES CBC decryption
    val messageType: String,    // "TEXT", "IMAGE", "VIDEO", "AUDIO"
    val mediaUri: String? = null, // Path to local recorded audio/photos or base64 data
    val timestamp: Long = System.currentTimeMillis()
)
