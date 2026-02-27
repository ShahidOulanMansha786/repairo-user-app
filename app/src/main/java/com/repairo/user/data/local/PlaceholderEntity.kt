package com.repairo.user.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

// Placeholder entity — Module 2 mein replace hogi real tables se
@Entity(tableName = "placeholder")
data class PlaceholderEntity(
    @PrimaryKey val id: Int = 0
)
