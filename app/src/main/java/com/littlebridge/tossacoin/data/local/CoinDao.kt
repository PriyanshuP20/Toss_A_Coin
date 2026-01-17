package com.littlebridge.tossacoin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy.Companion.REPLACE
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CoinDao {

    @Insert(onConflict = REPLACE)
    suspend fun insertTossResult( tossResult: TossEntity)

    @Query("SELECT * FROM tossHistory ORDER BY id DESC")
    fun getAllResults(): Flow<List<TossEntity>>

    @Query("DELETE FROM tossHistory")
    suspend fun deleteAll()
}