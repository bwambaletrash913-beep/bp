package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BpDao {
    // Accounts
    @Query("SELECT * FROM accounts WHERE isActive = 1 LIMIT 1")
    fun observeActiveAccount(): Flow<AccountEntity?>

    @Query("SELECT * FROM accounts WHERE contact = :contact LIMIT 1")
    suspend fun findAccountByContact(contact: String): AccountEntity?

    @Query("UPDATE accounts SET isActive = 0")
    suspend fun deactivateAllAccounts()

    @Query("UPDATE accounts SET isActive = 1 WHERE id = :id")
    suspend fun activateAccount(id: Int)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: AccountEntity): Long

    // Business Profile
    @Query("SELECT * FROM business_profiles WHERE id = 1 LIMIT 1")
    fun observeBusinessProfile(): Flow<BusinessProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveBusinessProfile(profile: BusinessProfileEntity)

    // Bookings
    @Query("SELECT * FROM bookings ORDER BY createdAt DESC")
    fun observeBookings(): Flow<List<BookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: BookingEntity)

    @Update
    suspend fun updateBooking(booking: BookingEntity)

    @Query("DELETE FROM bookings WHERE id = :id")
    suspend fun deleteBookingById(id: Int)

    // Store Products
    @Query("SELECT * FROM products ORDER BY createdAt DESC")
    fun observeProducts(): Flow<List<ProductEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProductById(id: Int)

    // Community Posts
    @Query("SELECT * FROM community_posts ORDER BY createdAt DESC")
    fun observePosts(): Flow<List<CommunityPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: CommunityPostEntity)

    @Update
    suspend fun updatePost(post: CommunityPostEntity)

    @Query("DELETE FROM community_posts WHERE id = :id")
    suspend fun deletePostById(id: Int)

    // Wallet Requests
    @Query("SELECT * FROM wallet_requests ORDER BY createdAt DESC")
    fun observeWalletRequests(): Flow<List<WalletRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWalletRequest(request: WalletRequestEntity)

    @Query("DELETE FROM wallet_requests WHERE id = :id")
    suspend fun deleteWalletRequestById(id: Int)

    // Clear All
    @Query("DELETE FROM accounts")
    suspend fun clearAccounts()

    @Query("DELETE FROM business_profiles")
    suspend fun clearBusinessProfiles()

    @Query("DELETE FROM bookings")
    suspend fun clearBookings()

    @Query("DELETE FROM products")
    suspend fun clearProducts()

    @Query("DELETE FROM community_posts")
    suspend fun clearPosts()

    @Query("DELETE FROM wallet_requests")
    suspend fun clearWalletRequests()
}
