package com.example.a212764_aniqah_drnazatul_lab5.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews")
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trailId: Int, // Untuk linkkan dengan ID Trail
    val userName: String,
    val comment: String,
    val rating: Float
)