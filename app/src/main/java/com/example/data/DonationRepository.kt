package com.example.data

import kotlinx.coroutines.flow.Flow

class DonationRepository(private val donationDao: DonationRecordDao) {
    val allDonations: Flow<List<DonationRecord>> = donationDao.getAllDonations()

    suspend fun insertDonation(donation: DonationRecord): Long = donationDao.insertDonation(donation)

    suspend fun getDonationCount(): Int = donationDao.getDonationCount()

    suspend fun clearAllDonations() = donationDao.clearAllDonations()
}
