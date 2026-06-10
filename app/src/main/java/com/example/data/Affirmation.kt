package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "affirmations")
data class Affirmation(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String,
    val isEnabled: Boolean = true,
    val isPreset: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
