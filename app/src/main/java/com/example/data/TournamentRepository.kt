package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class TournamentRepository(private val dao: TournamentDao) {
    val allTournaments: Flow<List<TournamentEntity>> = dao.getAllTournaments()
    val allRegistrations: Flow<List<RegistrationEntity>> = dao.getAllRegistrations()

    fun getRegistrationsForTournament(tournamentId: Int): Flow<List<RegistrationEntity>> =
        dao.getRegistrationsForTournament(tournamentId)

    suspend fun insertTournament(tournament: TournamentEntity) = dao.insertTournament(tournament)

    suspend fun updateTournament(tournament: TournamentEntity) = dao.updateTournament(tournament)

    suspend fun deleteTournament(tournament: TournamentEntity) = dao.deleteTournament(tournament)

    suspend fun deleteTournamentById(id: Int) = dao.deleteTournamentById(id)

    suspend fun insertRegistration(registration: RegistrationEntity) {
        dao.insertRegistration(registration)
        dao.incrementRegisteredCount(registration.tournamentId)
    }

    suspend fun deleteRegistrationById(id: Int) = dao.deleteRegistrationById(id)

    val allUserAccounts: Flow<List<UserAccountEntity>> = dao.getAllUserAccounts()

    suspend fun insertUserAccount(user: UserAccountEntity): Long = dao.insertUserAccount(user)

    suspend fun getUserAccountByUid(playerUid: String): UserAccountEntity? = dao.getUserAccountByUid(playerUid)

    suspend fun getUserAccountByIGN(inGameName: String): UserAccountEntity? = dao.getUserAccountByIGN(inGameName)

    suspend fun updateUserAccount(user: UserAccountEntity) = dao.updateUserAccount(user)

    suspend fun deleteUserAccount(user: UserAccountEntity) = dao.deleteUserAccount(user)

    suspend fun deleteUserAccountById(id: Int) = dao.deleteUserAccountById(id)

    val allPaymentRequests: Flow<List<PaymentRequestEntity>> = dao.getAllPaymentRequests()

    val allDynamicMenus: Flow<List<DynamicMenuEntity>> = dao.getAllDynamicMenus()

    suspend fun insertDynamicMenu(menu: DynamicMenuEntity) = dao.insertDynamicMenu(menu)

    suspend fun deleteDynamicMenuById(id: Int) = dao.deleteDynamicMenuById(id)

    fun getPaymentRequestsByUid(playerUid: String): Flow<List<PaymentRequestEntity>> = 
        dao.getPaymentRequestsByUid(playerUid)

    suspend fun insertPaymentRequest(request: PaymentRequestEntity) = dao.insertPaymentRequest(request)

    suspend fun updatePaymentRequest(request: PaymentRequestEntity) = dao.updatePaymentRequest(request)

    suspend fun getPaymentRequestById(id: Int): PaymentRequestEntity? = dao.getPaymentRequestById(id)

    suspend fun prepopulateIfEmpty() {
        val current = allTournaments.first()
        if (current.isEmpty()) {
            // Prepopulate Dynamic Menus
            dao.insertDynamicMenu(DynamicMenuEntity(
                title = "Community WhatsApp",
                content = "Join our main player community on WhatsApp for daily giveaways, chat, and matching partners: https://chat.whatsapp.com/example-ff\nSupport line: +8801700000000.",
                iconName = "Phone"
            ))
            dao.insertDynamicMenu(DynamicMenuEntity(
                title = "Tournament Rules",
                content = "1. Using active custom scripts, graphics injectors, or modified game APK files will result in a life-long ban.\n2. In-game names must exactly match registration, or you won't be allowed into rooms.\n3. Top-up deposits can take up to 30 minutes to verify. Thank you for your support!",
                iconName = "Warning"
            ))
            
            // Prepopulate Mock User Profiles
            dao.insertUserAccount(UserAccountEntity(
                playerUid = "01893202392",
                inGameName = "Alpha_Slayer",
                phoneNumber = "01893202392",
                passwordKey = "password123",
                walletBalance = 750.0,
                isVerified = true
            ))
            dao.insertUserAccount(UserAccountEntity(
                playerUid = "294380123",
                inGameName = "Viper_Queen",
                phoneNumber = "01788229911",
                passwordKey = "pass777",
                walletBalance = 320.0,
                isVerified = false
            ))

            // Prepopulate Tournaments
            val t1 = TournamentEntity(
                title = "Clash Squad Elite Championship",
                status = "ACTIVE",
                entryFee = "Free",
                prizePool = "$150 USD + 5,000 Diamonds",
                mapName = "Bermuda",
                dateTime = "Today, 8:00 PM (GMT+6)",
                roomId = "1049283",
                roomPassword = "ff777",
                maxPlayers = 48,
                registeredCount = 3
            )
            val t2 = TournamentEntity(
                title = "Bermuda Survival Rush",
                status = "UPCOMING",
                entryFee = "10 Diamonds",
                prizePool = "$300 USD",
                mapName = "Bermuda Remastered",
                dateTime = "Tomorrow, 6:00 PM (GMT+6)",
                roomId = "",
                roomPassword = "",
                maxPlayers = 48,
                registeredCount = 1
            )
            val t3 = TournamentEntity(
                title = "Purgatory Pro Showdown",
                status = "UPCOMING",
                entryFee = "Free",
                prizePool = "2,500 Diamonds",
                mapName = "Purgatory",
                dateTime = "May 30, 9:00 PM (GMT+6)",
                roomId = "",
                roomPassword = "",
                maxPlayers = 48,
                registeredCount = 0
            )
            val t4 = TournamentEntity(
                title = "Alpine Kalahari Duel",
                status = "COMPLETED",
                entryFee = "20 Diamonds",
                prizePool = "$100 USD",
                mapName = "Kalahari",
                dateTime = "Yesterday, 3:00 PM",
                roomId = "948123",
                roomPassword = "expired_pass",
                maxPlayers = 48,
                registeredCount = 48
            )
            
            dao.insertTournament(t1)
            dao.insertTournament(t2)
            dao.insertTournament(t3)
            dao.insertTournament(t4)

            // Let's get the list to fetch auto-assigned IDs
            val list = dao.getAllTournaments().first()
            val id1 = list.find { it.title == "Clash Squad Elite Championship" }?.id ?: 0
            val id2 = list.find { it.title == "Bermuda Survival Rush" }?.id ?: 0

            if (id1 != 0) {
                dao.insertRegistration(RegistrationEntity(tournamentId = id1, inGameName = "Alpha_Slayer", playerUid = "294380123", phoneNumber = "+123456781", transactionId = "TXN-MOCK-1"))
                dao.insertRegistration(RegistrationEntity(tournamentId = id1, inGameName = "Viper_Queen", playerUid = "940213840", phoneNumber = "+123456782", transactionId = "TXN-MOCK-2"))
                dao.insertRegistration(RegistrationEntity(tournamentId = id1, inGameName = "Shadow_Ninja", playerUid = "582910394", phoneNumber = "+123456783", transactionId = "TXN-MOCK-3"))
            }

            if (id2 != 0) {
                dao.insertRegistration(RegistrationEntity(tournamentId = id2, inGameName = "Ghost_Rider", playerUid = "402918451", phoneNumber = "+123456784", transactionId = "TXN-MOCK-4"))
            }
        }
    }
}
