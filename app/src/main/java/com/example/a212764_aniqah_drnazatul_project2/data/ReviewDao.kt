package com.example.a212764_aniqah_drnazatul_project2.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewDao {
    @Insert
    suspend fun insertReview(review: ReviewEntity)

    // Ambil review untuk trail tertentu sahaja secara Live (Flow)
    @Query("SELECT * FROM reviews WHERE trailId = :trailId ORDER BY id DESC")
    fun getReviewsForTrail(trailId: Int): Flow<List<ReviewEntity>>

    @Update
    suspend fun updateReview(review: ReviewEntity)

    @Delete
    suspend fun deleteReview(review: ReviewEntity)
}