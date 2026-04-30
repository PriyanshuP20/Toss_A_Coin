package com.littlebridge.tossacoin.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.RoomDatabase

@Entity(tableName = "tossHistory")
data class TossEntity  (
    @PrimaryKey(autoGenerate = true) val id:Int =0,
    val formattedTimeStamp : String,
    val result : String,
)
