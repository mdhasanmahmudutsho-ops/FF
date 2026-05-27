package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.RegistrationEntity
import com.example.data.TournamentEntity
import com.example.data.TournamentRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class TournamentViewModel(private val repository: TournamentRepository) : ViewModel() {

    init {
        viewModelScope.launch {
            repository.prepopulateIfEmpty()
        }
    }

    val tournaments: StateFlow<List<TournamentEntity>> = repository.allTournaments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val registrations: StateFlow<List<RegistrationEntity>> = repository.allRegistrations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI Navigation screens: "home", "arena", "register", "leaderboard", "admin"
    private val _currentScreen = MutableStateFlow("home")
    val currentScreen: StateFlow<String> = _currentScreen.asStateFlow()

    private val _selectedTournamentId = MutableStateFlow<Int?>(null)
    val selectedTournamentId: StateFlow<Int?> = _selectedTournamentId.asStateFlow()

    // ADMIN UI Authentication
    private val _isAdminAuthenticated = MutableStateFlow(false)
    val isAdminAuthenticated: StateFlow<Boolean> = _isAdminAuthenticated.asStateFlow()

    private val _adminPasswordInput = MutableStateFlow("")
    val adminPasswordInput: StateFlow<String> = _adminPasswordInput.asStateFlow()

    private val _adminError = MutableStateFlow<String?>(null)
    val adminError: StateFlow<String?> = _adminError.asStateFlow()

    // Registration feedbacks
    private val _registrationMessage = MutableStateFlow<String?>(null)
    val registrationMessage: StateFlow<String?> = _registrationMessage.asStateFlow()

    // USER AUTHENTICATION STATE
    private val _loggedInUser = MutableStateFlow<com.example.data.UserAccountEntity?>(null)
    val loggedInUser: StateFlow<com.example.data.UserAccountEntity?> = _loggedInUser.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authSuccessMessage = MutableStateFlow<String?>(null)
    val authSuccessMessage: StateFlow<String?> = _authSuccessMessage.asStateFlow()

    fun clearAuthMessages() {
        _authError.value = null
        _authSuccessMessage.value = null
    }

    fun loginPlayer(uidOrIgn: String, wordPass: String, onComplete: (Boolean) -> Unit = {}) {
        if (uidOrIgn.isBlank() || wordPass.isBlank()) {
            _authError.value = "Please enter UID/IGN and Password!"
            onComplete(false)
            return
        }
        viewModelScope.launch {
            // Search by UID
            var account = repository.getUserAccountByUid(uidOrIgn)
            if (account == null) {
                // Search by In-Game Name
                account = repository.getUserAccountByIGN(uidOrIgn)
            }

            if (account != null) {
                if (account.passwordKey == wordPass) {
                    _loggedInUser.value = account
                    _authError.value = null
                    _authSuccessMessage.value = "Welcome back, ${account.inGameName}!"
                    onComplete(true)
                } else {
                    _authError.value = "Incorrect password! Please try again."
                    onComplete(false)
                }
            } else {
                _authError.value = "No account found with this UID or In-Game Name!"
                onComplete(false)
            }
        }
    }

    fun registerPlayerAccount(
        uid: String,
        ign: String,
        phone: String,
        pass: String,
        onComplete: (Boolean) -> Unit = {}
    ) {
        if (uid.isBlank() || ign.isBlank() || phone.isBlank() || pass.isBlank()) {
            _authError.value = "Please complete all registration fields!"
            onComplete(false)
            return
        }
        viewModelScope.launch {
            try {
                val existingUid = repository.getUserAccountByUid(uid)
                if (existingUid != null) {
                    _authError.value = "An account with UID $uid already exists!"
                    onComplete(false)
                    return@launch
                }
                val existingIgn = repository.getUserAccountByIGN(ign)
                if (existingIgn != null) {
                    _authError.value = "The In-Game Name '$ign' is already registered!"
                    onComplete(false)
                    return@launch
                }

                val newAccount = com.example.data.UserAccountEntity(
                    playerUid = uid,
                    inGameName = ign,
                    phoneNumber = phone,
                    passwordKey = pass,
                    walletBalance = 500.0, // 500 Taka registration bonus
                    isVerified = false
                )
                repository.insertUserAccount(newAccount)
                
                // Automatically login
                val registeredAccount = repository.getUserAccountByUid(uid)
                _loggedInUser.value = registeredAccount
                _authError.value = null
                _authSuccessMessage.value = "Account created successfully with 500 TK starting balance!"
                onComplete(true)
            } catch (e: Exception) {
                _authError.value = "Failed to register account: ${e.message}"
                onComplete(false)
            }
        }
    }

    fun logoutPlayer() {
        _loggedInUser.value = null
        clearAuthMessages()
    }

    fun deletePlayerAccount(userId: Int, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            try {
                repository.deleteUserAccountById(userId)
                _loggedInUser.value = null
                _authSuccessMessage.value = "Profile deleted permanently."
                onComplete()
            } catch (e: Exception) {
                _authError.value = "Unable to delete account: ${e.message}"
            }
        }
    }

    fun addWalletBalance(amount: Double) {
        val current = _loggedInUser.value ?: return
        viewModelScope.launch {
            val updated = current.copy(walletBalance = current.walletBalance + amount)
            repository.updateUserAccount(updated)
            _loggedInUser.value = updated
        }
    }

    val paymentRequests: StateFlow<List<com.example.data.PaymentRequestEntity>> = repository.allPaymentRequests
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun submitPaymentRequest(amount: Double, method: String, transactionId: String, onComplete: (Boolean, String) -> Unit) {
        val currentUser = _loggedInUser.value
        if (currentUser == null) {
            onComplete(false, "You must be logged in to request money.")
            return
        }
        if (amount <= 0) {
            onComplete(false, "Please enter a valid positive amount.")
            return
        }
        if (transactionId.isBlank()) {
            onComplete(false, "Please enter a transaction ID.")
            return
        }

        viewModelScope.launch {
            try {
                val newRequest = com.example.data.PaymentRequestEntity(
                    playerUid = currentUser.playerUid,
                    inGameName = currentUser.inGameName,
                    amount = amount,
                    method = method,
                    transactionId = transactionId,
                    status = "PENDING"
                )
                repository.insertPaymentRequest(newRequest)
                onComplete(true, "Payment request submitted successfully! Pending approval.")
            } catch (e: Exception) {
                onComplete(false, "Failed to submit request: ${e.message}")
            }
        }
    }

    fun approvePaymentRequest(requestId: Int, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val req = repository.getPaymentRequestById(requestId)
                if (req != null && req.status == "PENDING") {
                    val approvedReq = req.copy(status = "APPROVED")
                    repository.updatePaymentRequest(approvedReq)

                    val user = repository.getUserAccountByUid(req.playerUid)
                    if (user != null) {
                        val newUser = user.copy(walletBalance = user.walletBalance + req.amount)
                        repository.updateUserAccount(newUser)
                        
                        // Update currently logged-in user in memory if they are the one
                        val currentLoggedIn = _loggedInUser.value
                        if (currentLoggedIn != null && currentLoggedIn.playerUid == user.playerUid) {
                            _loggedInUser.value = newUser
                        }
                    }
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }

    fun rejectPaymentRequest(requestId: Int, onComplete: (Boolean) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val req = repository.getPaymentRequestById(requestId)
                if (req != null && req.status == "PENDING") {
                    val rejectedReq = req.copy(status = "REJECTED")
                    repository.updatePaymentRequest(rejectedReq)
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }

    fun setScreen(screenName: String, tournamentId: Int? = null) {
        _currentScreen.value = screenName
        if (tournamentId != null) {
            _selectedTournamentId.value = tournamentId
        }
    }

    fun authenticateAdmin(password: String): Boolean {
        return if (password == "admin123") {
            _isAdminAuthenticated.value = true
            _adminError.value = null
            true
        } else {
            _adminError.value = "Incorrect admin password! (Hint: admin123)"
            false
        }
    }

    fun logoutAdmin() {
        _isAdminAuthenticated.value = false
        _adminPasswordInput.value = ""
    }

    fun clearAdminError() {
        _adminError.value = null
    }

    fun setAdminPasswordInput(p: String) {
        _adminPasswordInput.value = p
    }

    // Register Player
    fun registerPlayer(
        tournamentId: Int,
        ign: String,
        uid: String,
        phone: String,
        txnId: String,
        onSuccess: () -> Unit
    ) {
        if (ign.isBlank() || uid.isBlank() || phone.isBlank() || txnId.isBlank()) {
            _registrationMessage.value = "Please fill in all registration fields!"
            return
        }
        viewModelScope.launch {
            try {
                val registration = RegistrationEntity(
                    tournamentId = tournamentId,
                    inGameName = ign,
                    playerUid = uid,
                    phoneNumber = phone,
                    transactionId = txnId
                )
                repository.insertRegistration(registration)
                _registrationMessage.value = "Successfully registered for tournament! Good luck!"
                onSuccess()
            } catch (e: Exception) {
                _registrationMessage.value = "Registration error: ${e.message}"
            }
        }
    }

    fun clearRegistrationMessage() {
        _registrationMessage.value = null
    }

    // Admin Commands
    fun addTournament(
        title: String,
        status: String,
        entryFee: String,
        prizePool: String,
        mapName: String,
        dateTime: String,
        roomId: String = "",
        roomPassword: String = ""
    ) {
        viewModelScope.launch {
            val tournament = TournamentEntity(
                title = title,
                status = status,
                entryFee = entryFee,
                prizePool = prizePool,
                mapName = mapName,
                dateTime = dateTime,
                roomId = roomId,
                roomPassword = roomPassword,
                maxPlayers = 48,
                registeredCount = 0
            )
            repository.insertTournament(tournament)
        }
    }

    fun updateRoomDetails(tournamentId: Int, roomId: String, roomPass: String) {
        viewModelScope.launch {
            val list = tournaments.value
            val match = list.find { it.id == tournamentId }
            if (match != null) {
                val updated = match.copy(roomId = roomId, roomPassword = roomPass)
                repository.updateTournament(updated)
            }
        }
    }

    fun deleteTournament(id: Int) {
        viewModelScope.launch {
            repository.deleteTournamentById(id)
        }
    }

    fun deleteRegistration(id: Int) {
        viewModelScope.launch {
            repository.deleteRegistrationById(id)
        }
    }

    val dynamicMenus: StateFlow<List<com.example.data.DynamicMenuEntity>> = repository.allDynamicMenus
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun addDynamicMenu(title: String, content: String, iconName: String) {
        viewModelScope.launch {
            if (title.isNotBlank() && content.isNotBlank()) {
                val menu = com.example.data.DynamicMenuEntity(
                    title = title,
                    content = content,
                    iconName = iconName
                )
                repository.insertDynamicMenu(menu)
            }
        }
    }

    fun deleteDynamicMenu(id: Int) {
        viewModelScope.launch {
            repository.deleteDynamicMenuById(id)
        }
    }
}

class TournamentViewModelFactory(private val repository: TournamentRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TournamentViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TournamentViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
