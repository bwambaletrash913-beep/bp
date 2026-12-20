package com.example.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class BpUiState(
    val activeAccount: AccountEntity? = null,
    val businessProfile: BusinessProfileEntity = BusinessProfileEntity(),
    val bookings: List<BookingEntity> = emptyList(),
    val products: List<ProductEntity> = emptyList(),
    val posts: List<CommunityPostEntity> = emptyList(),
    val walletRequests: List<WalletRequestEntity> = emptyList(),
    val darkTheme: Boolean = true
)

sealed interface BpUiEvent {
    data class ShowMessage(val message: String) : BpUiEvent
    data class ShareText(val title: String, val text: String) : BpUiEvent
    data object NavigateHome : BpUiEvent
}

class BpViewModel(private val repository: BpRepository) : ViewModel() {

    private val darkThemeFlow = MutableStateFlow(true)
    private val _events = MutableSharedFlow<BpUiEvent>()
    val events = _events.asSharedFlow()

    val uiState: StateFlow<BpUiState> = combine(
        repository.activeAccount,
        repository.businessProfile,
        repository.bookings,
        repository.products,
        repository.posts
    ) { account, business, bookings, products, posts ->
        BpUiState(
            activeAccount = account,
            businessProfile = business ?: BusinessProfileEntity(),
            bookings = bookings,
            products = products,
            posts = posts
        )
    }.combine(repository.walletRequests) { state, walletRequests ->
        state.copy(walletRequests = walletRequests)
    }.combine(darkThemeFlow) { state, darkTheme ->
        state.copy(darkTheme = darkTheme)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = BpUiState()
    )

    fun toggleTheme() {
        darkThemeFlow.value = !darkThemeFlow.value
    }

    fun registerAccount(
        name: String,
        businessName: String,
        contact: String,
        password: String,
        dob: String,
        country: String,
        accountType: String,
        location: String
    ) {
        if (name.isBlank() || contact.isBlank()) {
            emitMessage("Please enter your full name and email or phone number.")
            return
        }
        if (password.length < 6) {
            emitMessage("Password must be at least 6 characters.")
            return
        }
        viewModelScope.launch {
            repository.registerAccount(
                name = name,
                businessName = businessName,
                contact = contact,
                password = password,
                dob = dob,
                country = country,
                accountType = accountType,
                location = location
            ).onSuccess {
                _events.emit(BpUiEvent.ShowMessage("BP demo account created on this device."))
                _events.emit(BpUiEvent.NavigateHome)
            }.onFailure { err ->
                emitMessage(err.message ?: "Could not create account.")
            }
        }
    }

    fun signInLocal(contact: String, password: String) {
        if (contact.isBlank() || password.isBlank()) {
            emitMessage("Enter your email or phone and password.")
            return
        }
        viewModelScope.launch {
            repository.signInLocal(contact, password)
                .onSuccess { account ->
                    _events.emit(BpUiEvent.ShowMessage("Signed in locally as ${account.name}."))
                    _events.emit(BpUiEvent.NavigateHome)
                }
                .onFailure { err ->
                    emitMessage(err.message ?: "Sign-in failed.")
                }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            repository.signOut()
            emitMessage("Signed out of local demo account.")
        }
    }

    fun saveBusinessProfile(profile: BusinessProfileEntity) {
        viewModelScope.launch {
            repository.saveBusinessProfile(profile)
            emitMessage("Business profile saved on this device.")
        }
    }

    fun shareBusinessProfile(profile: BusinessProfileEntity) {
        val text = repository.buildBusinessShareText(profile)
        viewModelScope.launch {
            _events.emit(BpUiEvent.ShareText("BP Business Profile", text))
        }
    }

    fun getBusinessShareText(profile: BusinessProfileEntity): String {
        return repository.buildBusinessShareText(profile)
    }

    fun addBooking(
        customer: String,
        service: String,
        date: String,
        time: String,
        deposit: String,
        notes: String
    ) {
        if (customer.isBlank() || service.isBlank() || date.isBlank() || time.isBlank()) {
            emitMessage("Fill in customer, service, date, and time.")
            return
        }
        viewModelScope.launch {
            repository.addBooking(customer, service, date, time, deposit, notes)
            emitMessage("Booking request saved locally.")
        }
    }

    fun cycleBookingStatus(booking: BookingEntity) {
        viewModelScope.launch {
            repository.cycleBookingStatus(booking)
        }
    }

    fun deleteBooking(id: Int) {
        viewModelScope.launch {
            repository.deleteBooking(id)
            emitMessage("Booking deleted.")
        }
    }

    fun addProduct(name: String, price: String, description: String) {
        if (name.isBlank() || price.isBlank()) {
            emitMessage("Enter product name and price.")
            return
        }
        viewModelScope.launch {
            repository.addProduct(name, price, description)
            emitMessage("Store item added.")
        }
    }

    fun deleteProduct(id: Int) {
        viewModelScope.launch {
            repository.deleteProduct(id)
            emitMessage("Store item removed.")
        }
    }

    fun publishPost(content: String) {
        if (content.isBlank()) {
            emitMessage("Write something before publishing.")
            return
        }
        val author = uiState.value.activeAccount?.name
            ?.takeIf { it.isNotBlank() }
            ?: uiState.value.businessProfile.name.takeIf { it.isNotBlank() }
            ?: "BP Member"
        viewModelScope.launch {
            repository.addPost(author, content)
            emitMessage("Post published to local board.")
        }
    }

    fun togglePostLike(post: CommunityPostEntity) {
        viewModelScope.launch {
            repository.togglePostLike(post)
        }
    }

    fun deletePost(id: Int) {
        viewModelScope.launch {
            repository.deletePost(id)
            emitMessage("Post removed.")
        }
    }

    fun submitWalletRequest(
        kind: String,
        amountText: String,
        currency: String,
        method: String,
        destination: String
    ) {
        val amount = amountText.trim().toDoubleOrNull()
        if (amount == null || amount <= 0.0) {
            emitMessage("Enter a valid positive amount.")
            return
        }
        viewModelScope.launch {
            repository.addWalletRequest(
                kind = kind,
                amount = amount,
                currency = currency,
                method = method,
                destination = destination
            )
            emitMessage("Demo $kind request recorded. No real money moved.")
        }
    }

    fun deleteWalletRequest(id: Int) {
        viewModelScope.launch {
            repository.deleteWalletRequest(id)
            emitMessage("Request entry removed.")
        }
    }

    fun exportAllData() {
        val state = uiState.value
        val json = repository.buildExportJson(
            account = state.activeAccount,
            business = state.businessProfile,
            bookings = state.bookings,
            products = state.products,
            posts = state.posts,
            walletRequests = state.walletRequests
        )
        viewModelScope.launch {
            _events.emit(BpUiEvent.ShareText("bp-v5-demo-data.json", json))
        }
    }

    fun clearAllDemoData() {
        viewModelScope.launch {
            repository.clearAllDemoData()
            emitMessage("All local BP v5 demo data cleared.")
            _events.emit(BpUiEvent.NavigateHome)
        }
    }

    private fun emitMessage(message: String) {
        viewModelScope.launch {
            _events.emit(BpUiEvent.ShowMessage(message))
        }
    }
}

class BpViewModelFactory(private val repository: BpRepository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BpViewModel::class.java)) {
            return BpViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
