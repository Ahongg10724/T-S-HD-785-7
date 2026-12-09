package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface TroubleshootingDao {

    @Query("SELECT COUNT(*) FROM troubleshooting_codes")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM troubleshooting_codes")
    fun observeTotalCount(): Flow<Int>

    @Query(
        """
        SELECT * FROM troubleshooting_codes
        WHERE (:category IS NULL OR systemCategory = :category)
          AND (:severity IS NULL OR severity = :severity)
          AND (
              :query = ''
              OR UPPER(code) LIKE '%' || UPPER(:query) || '%'
              OR UPPER(actionCode) LIKE '%' || UPPER(:query) || '%'
              OR LOWER(title) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(titleId) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(controllerName) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(description) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(symptoms) LIKE '%' || LOWER(:query) || '%'
              OR LOWER(probableCauses) LIKE '%' || LOWER(:query) || '%'
          )
        ORDER BY
            CASE
                WHEN :query != '' AND UPPER(code) = UPPER(:query) THEN 0
                WHEN :query != '' AND UPPER(code) LIKE UPPER(:query) || '%' THEN 1
                WHEN :query != '' AND UPPER(actionCode) = UPPER(:query) THEN 2
                ELSE 3
            END ASC,
            CASE severity
                WHEN 'CRITICAL' THEN 0
                WHEN 'WARNING' THEN 1
                WHEN 'CAUTION' THEN 2
                ELSE 3
            END ASC,
            code ASC
        """
    )
    fun searchCodes(
        query: String,
        category: String?,
        severity: String?
    ): Flow<List<TroubleshootingCodeEntity>>

    @Query("SELECT * FROM troubleshooting_codes WHERE id = :id")
    fun observeCodeById(id: Int): Flow<TroubleshootingCodeEntity?>

    @Query("SELECT * FROM troubleshooting_codes WHERE code = :code LIMIT 1")
    suspend fun getCodeByCode(code: String): TroubleshootingCodeEntity?

    @Query(
        """
        SELECT * FROM troubleshooting_codes
        WHERE isBookmarked = 1
        ORDER BY code ASC
        """
    )
    fun observeBookmarkedCodes(): Flow<List<TroubleshootingCodeEntity>>

    @Query(
        """
        SELECT * FROM troubleshooting_codes
        WHERE lastViewedAt > 0
        ORDER BY lastViewedAt DESC
        LIMIT 25
        """
    )
    fun observeRecentlyViewedCodes(): Flow<List<TroubleshootingCodeEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(codes: List<TroubleshootingCodeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrReplace(code: TroubleshootingCodeEntity)

    @Query("SELECT version FROM seed_metadata WHERE `key` = :key LIMIT 1")
    suspend fun getSeedVersion(key: String): Int?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putSeedMetadata(metadata: SeedMetadataEntity)

    /**
     * Reconciles only seed-owned fields. User-owned fields and local primary keys
     * are copied from the existing row before replacement. Missing seed entries
     * are inserted; local entries absent from the seed are deliberately retained.
     */
    @Transaction
    suspend fun synchronizeSeed(codes: List<TroubleshootingCodeEntity>, version: Int) {
        codes.forEach { seed ->
            val existing = getCodeByCode(seed.code)
            insertOrReplace(
                seed.copy(
                    id = existing?.id ?: 0,
                    isBookmarked = existing?.isBookmarked ?: false,
                    techNotes = existing?.techNotes ?: "",
                    lastViewedAt = existing?.lastViewedAt ?: 0L
                )
            )
        }
        putSeedMetadata(SeedMetadataEntity(key = SEED_VERSION_KEY, version = version))
    }

    @Query("UPDATE troubleshooting_codes SET isBookmarked = :isBookmarked WHERE id = :id")
    suspend fun updateBookmark(id: Int, isBookmarked: Boolean)

    @Query("UPDATE troubleshooting_codes SET techNotes = :notes WHERE id = :id")
    suspend fun updateTechNotes(id: Int, notes: String)

    @Query("UPDATE troubleshooting_codes SET lastViewedAt = :timestamp WHERE id = :id")
    suspend fun markViewed(id: Int, timestamp: Long)

    @Query("UPDATE troubleshooting_codes SET lastViewedAt = 0")
    suspend fun clearRecentHistory()

    companion object {
        const val SEED_VERSION_KEY = "hd785_seed"
    }
}
