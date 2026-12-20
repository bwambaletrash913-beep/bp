package com.example.data

import android.util.Base64
import kotlinx.coroutines.flow.Flow
import org.json.JSONArray
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class BpRepository(private val dao: BpDao) {

    val activeAccount: Flow<AccountEntity?> = dao.observeActiveAccount()
    val businessProfile: Flow<BusinessProfileEntity?> = dao.observeBusinessProfile()
    val bookings: Flow<List<BookingEntity>> = dao.observeBookings()
    val products: Flow<List<ProductEntity>> = dao.observeProducts()
    val posts: Flow<List<CommunityPostEntity>> = dao.observePosts()
    val walletRequests: Flow<List<WalletRequestEntity>> = dao.observeWalletRequests()

    suspend fun registerAccount(
        name: String,
        businessName: String,
        contact: String,
        password: String,
        dob: String,
        country: String,
        accountType: String,
        location: String
    ): Result<Unit> {
        val cleanContact = contact.trim()
        val existing = dao.findAccountByContact(cleanContact)
        if (existing != null) {
            return Result.failure(IllegalArgumentException("An account with this email or phone already exists on this device."))
        }
        val salt = generateSalt()
        val hash = hashPassword(password, salt)
        dao.deactivateAllAccounts()
        dao.insertAccount(
            AccountEntity(
                name = name.trim(),
                businessName = businessName.trim(),
                contact = cleanContact,
                passwordSalt = salt,
                passwordHash = hash,
                dob = dob.trim(),
                country = country.trim(),
                accountType = accountType.trim(),
                location = location.trim(),
                isActive = true
            )
        )
        return Result.success(Unit)
    }

    suspend fun signInLocal(contact: String, password: String): Result<AccountEntity> {
        val account = dao.findAccountByContact(contact.trim())
            ?: return Result.failure(IllegalArgumentException("No local account found for that email or phone."))
        val candidateHash = hashPassword(password, account.passwordSalt)
        if (!MessageDigest.isEqual(candidateHash.toByteArray(), account.passwordHash.toByteArray())) {
            return Result.failure(IllegalArgumentException("Incorrect password for this local account."))
        }
        dao.deactivateAllAccounts()
        dao.activateAccount(account.id)
        return Result.success(account.copy(isActive = true))
    }

    suspend fun signOut() {
        dao.deactivateAllAccounts()
    }

    suspend fun saveBusinessProfile(profile: BusinessProfileEntity) {
        dao.saveBusinessProfile(profile.copy(id = 1, updatedAt = System.currentTimeMillis()))
    }

    suspend fun addBooking(
        customer: String,
        service: String,
        date: String,
        time: String,
        deposit: String,
        notes: String
    ) {
        dao.insertBooking(
            BookingEntity(
                customer = customer.trim(),
                service = service.trim(),
                date = date.trim(),
                time = time.trim(),
                deposit = deposit.trim(),
                notes = notes.trim()
            )
        )
    }

    suspend fun cycleBookingStatus(booking: BookingEntity) {
        val nextStatus = when (booking.status) {
            BookingEntity.STATUS_PENDING -> BookingEntity.STATUS_CONFIRMED
            BookingEntity.STATUS_CONFIRMED -> BookingEntity.STATUS_COMPLETED
            else -> BookingEntity.STATUS_PENDING
        }
        dao.updateBooking(booking.copy(status = nextStatus))
    }

    suspend fun deleteBooking(id: Int) {
        dao.deleteBookingById(id)
    }

    suspend fun addProduct(name: String, price: String, description: String) {
        dao.insertProduct(
            ProductEntity(
                name = name.trim(),
                price = price.trim(),
                description = description.trim()
            )
        )
    }

    suspend fun deleteProduct(id: Int) {
        dao.deleteProductById(id)
    }

    suspend fun addPost(authorName: String, content: String) {
        dao.insertPost(
            CommunityPostEntity(
                authorName = authorName.ifBlank { "BP Member" },
                content = content.trim()
            )
        )
    }

    suspend fun togglePostLike(post: CommunityPostEntity) {
        val nowLiked = !post.likedByMe
        val count = if (nowLiked) post.likesCount + 1 else (post.likesCount - 1).coerceAtLeast(0)
        dao.updatePost(post.copy(likedByMe = nowLiked, likesCount = count))
    }

    suspend fun deletePost(id: Int) {
        dao.deletePostById(id)
    }

    suspend fun addWalletRequest(
        kind: String,
        amount: Double,
        currency: String,
        method: String,
        destination: String
    ) {
        dao.insertWalletRequest(
            WalletRequestEntity(
                kind = kind,
                amount = amount,
                currency = currency,
                method = method,
                destination = destination.trim()
            )
        )
    }

    suspend fun deleteWalletRequest(id: Int) {
        dao.deleteWalletRequestById(id)
    }

    suspend fun clearAllDemoData() {
        dao.clearAccounts()
        dao.clearBusinessProfiles()
        dao.clearBookings()
        dao.clearProducts()
        dao.clearPosts()
        dao.clearWalletRequests()
    }

    fun buildBusinessShareText(profile: BusinessProfileEntity): String {
        return buildString {
            appendLine(profile.name.ifBlank { "BP Business" })
            if (profile.category.isNotBlank()) appendLine(profile.category)
            if (profile.description.isNotBlank()) appendLine(profile.description)
            appendLine("Price: ${profile.price.ifBlank { "Contact for price" }}")
            if (profile.whatsapp.isNotBlank()) appendLine("WhatsApp: ${profile.whatsapp}")
            if (profile.telegram.isNotBlank()) appendLine("Telegram: ${profile.telegram}")
            if (profile.facebook.isNotBlank()) appendLine("Facebook: ${profile.facebook}")
        }.trim()
    }

    fun buildExportJson(
        account: AccountEntity?,
        business: BusinessProfileEntity?,
        bookings: List<BookingEntity>,
        products: List<ProductEntity>,
        posts: List<CommunityPostEntity>,
        walletRequests: List<WalletRequestEntity>
    ): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        val root = JSONObject()
        root.put("app", "BP v5")
        root.put("exportedAt", dateFormat.format(Date()))
        root.put("note", "Local demo export (passwords omitted for security)")

        account?.let { acc ->
            root.put(
                "account",
                JSONObject()
                    .put("name", acc.name)
                    .put("businessName", acc.businessName)
                    .put("contact", acc.contact)
                    .put("dob", acc.dob)
                    .put("country", acc.country)
                    .put("accountType", acc.accountType)
                    .put("location", acc.location)
            )
        }

        business?.let { b ->
            root.put(
                "business",
                JSONObject()
                    .put("name", b.name)
                    .put("category", b.category)
                    .put("description", b.description)
                    .put("price", b.price)
                    .put("whatsapp", b.whatsapp)
                    .put("telegram", b.telegram)
                    .put("facebook", b.facebook)
            )
        }

        val bookingArr = JSONArray()
        bookings.forEach { b ->
            bookingArr.put(
                JSONObject()
                    .put("customer", b.customer)
                    .put("service", b.service)
                    .put("date", b.date)
                    .put("time", b.time)
                    .put("deposit", b.deposit)
                    .put("notes", b.notes)
                    .put("status", b.status)
            )
        }
        root.put("bookings", bookingArr)

        val productArr = JSONArray()
        products.forEach { p ->
            productArr.put(
                JSONObject()
                    .put("name", p.name)
                    .put("price", p.price)
                    .put("description", p.description)
            )
        }
        root.put("products", productArr)

        val postArr = JSONArray()
        posts.forEach { p ->
            postArr.put(
                JSONObject()
                    .put("author", p.authorName)
                    .put("content", p.content)
                    .put("likes", p.likesCount)
                    .put("createdAt", dateFormat.format(Date(p.createdAt)))
            )
        }
        root.put("communityPosts", postArr)

        val walletArr = JSONArray()
        walletRequests.forEach { w ->
            walletArr.put(
                JSONObject()
                    .put("kind", w.kind)
                    .put("amount", w.amount)
                    .put("currency", w.currency)
                    .put("method", w.method)
                    .put("destination", w.destination)
                    .put("status", w.status)
                    .put("createdAt", dateFormat.format(Date(w.createdAt)))
            )
        }
        root.put("walletRequests", walletArr)

        return root.toString(2)
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(Base64.decode(salt, Base64.NO_WRAP))
        val hashed = digest.digest(password.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hashed, Base64.NO_WRAP)
    }
}
