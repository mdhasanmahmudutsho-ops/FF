package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tournaments")
data class TournamentEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val status: String, // ACTIVE, UPCOMING, COMPLETED
    val entryFee: String,
    val prizePool: String,
    val mapName: String,
    val dateTime: String,
    val roomId: String = "",
    val roomPassword: String = "",
    val maxPlayers: Int = 48,
    val registeredCount: Int = 0
)

@Entity(tableName = "registrations")
data class RegistrationEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val tournamentId: Int,
    val inGameName: String,
    val playerUid: String,
    val phoneNumber: String,
    val transactionId: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_accounts")
data class UserAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerUid: String,
    val inGameName: String,
    val phoneNumber: String,
    val passwordKey: String,
    val walletBalance: Double = 500.0, // Default 500 Taka
    val isVerified: Boolean = false
)

@Entity(tableName = "payment_requests")
data class PaymentRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerUid: String,
    val inGameName: String,
    val amount: Double,
    val method: String, // bKash, Nagad, Rocket
    val transactionId: String,
    val status: String = "PENDING", // PENDING, APPROVED, REJECTED
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "dynamic_menus")
data class DynamicMenuEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val iconName: String = "Info" // Info, Star, Edit, List, Person, Warning, Phone, Help
)

