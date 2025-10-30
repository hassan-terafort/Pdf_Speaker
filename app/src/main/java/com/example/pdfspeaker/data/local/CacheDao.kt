package com.example.pdfspeaker.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.pdfspeaker.data.models.Voice
import kotlinx.coroutines.flow.Flow

@Dao
interface CacheDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCache(voices: List<Voice>)

    @Query("SELECT * FROM voice")
    fun getCache(): Flow<List<Voice>>

    @Query("DELETE FROM voice")
    suspend fun clearCache()

}