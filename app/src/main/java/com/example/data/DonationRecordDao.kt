package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface DonationRecordDao {
    @Query("SELECT * FROM donations ORDER BY timestamp DESC")
    fun getAllDonations(): Flow<List<DonationRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDonation(donation: DonationRecord): Long

    @Query("SELECT COUNT(*) FROM donations")
    suspend fun getDonationCount(): Int

    @Query("DELETE FROM donations")
    suspend fun clearAllDonations()
}
