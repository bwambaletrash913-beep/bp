package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "accounts")
data class AccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val businessName: String,
    val contact: String,
    val passwordSalt: String,
    val passwordHash: String,
    val dob: String,
    val country: String,
    val accountType: String,
    val location: String,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "business_profiles")
data class BusinessProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "",
    val category: String = "Beauty & salon",
    val description: String = "",
    val price: String = "",
    val whatsapp: String = "",
    val telegram: String = "",
    val facebook: String = "",
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "bookings")
data class BookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val customer: String,
    val service: String,
    val date: String,
    val time: String,
    val deposit: String,
    val notes: String,
    val status: String = STATUS_PENDING,
    val createdAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val STATUS_PENDING = "Pending"
        const val STATUS_CONFIRMED = "Confirmed"
        const val STATUS_COMPLETED = "Completed"
    }
}

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val price: String,
    val description: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "community_posts")
data class CommunityPostEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val authorName: String,
    val content: String,
    val likesCount: Int = 0,
    val likedByMe: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wallet_requests")
data class WalletRequestEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val kind: String,
    val amount: Double,
    val currency: String,
    val method: String,
    val destination: String,
    val status: String = "DEMO ONLY",
    val createdAt: Long = System.currentTimeMillis()
)
