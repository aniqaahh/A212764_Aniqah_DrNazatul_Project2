package com.example.a212764_aniqah_drnazatul_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "reviews") //nama table
data class ReviewEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val trailId: Int,
    val userName: String,
    val comment: String,
    val rating: Float
)