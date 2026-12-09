package com.example.data.repository

import com.example.data.local.Hd785SeedData
import com.example.data.local.TroubleshootingCodeEntity
import com.example.data.local.TroubleshootingDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

class TroubleshootingRepository(
    private val dao: TroubleshootingDao
) {
    private val seedMutex = Mutex()

    suspend fun ensureSeeded() {
        seedMutex.withLock {
            withContext(Dispatchers.IO) {
                val currentVersion = dao.getSeedVersion(TroubleshootingDao.SEED_VERSION_KEY) ?: 0
                if (currentVersion < CURRENT_SEED_VERSION || dao.getCount() == 0) {
                    dao.synchronizeSeed(Hd785SeedData.codes, CURRENT_SEED_VERSION)
                }
            }
        }
    }

    fun observeTotalCount(): Flow<Int> = dao.observeTotalCount()

    fun searchCodes(
        query: String,
        categoryDbKey: String?,
        severityDbKey: String?
    ): Flow<List<TroubleshootingCodeEntity>> =
        dao.searchCodes(query.trim(), categoryDbKey, severityDbKey)

    fun observeCodeById(id: Int): Flow<TroubleshootingCodeEntity?> = dao.observeCodeById(id)

    fun observeBookmarkedCodes(): Flow<List<TroubleshootingCodeEntity>> =
        dao.observeBookmarkedCodes()

    fun observeRecentlyViewedCodes(): Flow<List<TroubleshootingCodeEntity>> =
        dao.observeRecentlyViewedCodes()

    suspend fun setBookmark(id: Int, isBookmarked: Boolean) {
        dao.updateBookmark(id, isBookmarked)
    }

    suspend fun saveTechNotes(id: Int, notes: String) {
        dao.updateTechNotes(id, notes)
    }

    suspend fun markViewed(id: Int) {
        dao.markViewed(id, System.currentTimeMillis())
    }

    suspend fun clearRecentHistory() {
        dao.clearRecentHistory()
    }

    companion object {
        const val CURRENT_SEED_VERSION = 1
    }
}
