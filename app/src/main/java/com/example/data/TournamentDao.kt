package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface TournamentDao {
    @Query("SELECT * FROM tournaments ORDER BY id DESC")
    fun getAllTournaments(): Flow<List<TournamentEntity>>

    @Query("SELECT * FROM tournaments WHERE id = :id LIMIT 1")
    suspend fun getTournamentById(id: Int): TournamentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTournament(tournament: TournamentEntity)

    @Update
    suspend fun updateTournament(tournament: TournamentEntity)

    @Delete
    suspend fun deleteTournament(tournament: TournamentEntity)

    @Query("DELETE FROM tournaments WHERE id = :id")
    suspend fun deleteTournamentById(id: Int)

    @Query("SELECT * FROM registrations ORDER BY id DESC")
    fun getAllRegistrations(): Flow<List<RegistrationEntity>>

    @Query("SELECT * FROM registrations WHERE tournamentId = :tournamentId ORDER BY id DESC")
    fun getRegistrationsForTournament(tournamentId: Int): Flow<List<RegistrationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRegistration(registration: RegistrationEntity)

    @Query("DELETE FROM registrations WHERE id = :id")
    suspend fun deleteRegistrationById(id: Int)

    @Query("UPDATE tournaments SET registeredCount = registeredCount + 1 WHERE id = :tournamentId")
    suspend fun incrementRegisteredCount(tournamentId: Int)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUserAccount(user: UserAccountEntity): Long

    @Query("SELECT * FROM user_accounts WHERE playerUid = :playerUid LIMIT 1")
    suspend fun getUserAccountByUid(playerUid: String): UserAccountEntity?

    @Query("SELECT * FROM user_accounts WHERE inGameName = :inGameName LIMIT 1")
    suspend fun getUserAccountByIGN(inGameName: String): UserAccountEntity?

    @Update
    suspend fun updateUserAccount(user: UserAccountEntity)

    @Delete
    suspend fun deleteUserAccount(user: UserAccountEntity)

    @Query("DELETE FROM user_accounts WHERE id = :id")
    suspend fun deleteUserAccountById(id: Int)

    @Query("SELECT * FROM user_accounts ORDER BY id DESC")
    fun getAllUserAccounts(): Flow<List<UserAccountEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentRequest(request: PaymentRequestEntity)

    @Update
    suspend fun updatePaymentRequest(request: PaymentRequestEntity)

    @Query("SELECT * FROM payment_requests ORDER BY id DESC")
    fun getAllPaymentRequests(): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE playerUid = :playerUid ORDER BY id DESC")
    fun getPaymentRequestsByUid(playerUid: String): Flow<List<PaymentRequestEntity>>

    @Query("SELECT * FROM payment_requests WHERE id = :id LIMIT 1")
    suspend fun getPaymentRequestById(id: Int): PaymentRequestEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDynamicMenu(menu: DynamicMenuEntity)

    @Query("DELETE FROM dynamic_menus WHERE id = :id")
    suspend fun deleteDynamicMenuById(id: Int)

    @Query("SELECT * FROM dynamic_menus ORDER BY id ASC")
    fun getAllDynamicMenus(): Flow<List<DynamicMenuEntity>>
}
