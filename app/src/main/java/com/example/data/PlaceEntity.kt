package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val ns: Int, // +North / -South (e.g. 4914 = 4914 N)
    val ew: Int, // +East / -West (e.g. -5400 = 5400 W)
    val acronym: String = "", // e.g. GSI, TOT
    val industryHours: String = "Industry Night: Check schedule",
    val timestamp: Long = System.currentTimeMillis()
)
