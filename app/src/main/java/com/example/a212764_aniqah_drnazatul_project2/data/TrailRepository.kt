package com.example.a212764_aniqah_drnazatul_project2.data

import kotlinx.coroutines.flow.Flow

class TrailRepository(private val reviewDao: ReviewDao) {

    fun getReviewsForTrail(trailId: Int): Flow<List<ReviewEntity>> {
        return reviewDao.getReviewsForTrail(trailId)
    }

    suspend fun insertReview(review: ReviewEntity) {
        reviewDao.insertReview(review)
    }

    suspend fun updateReview(review: ReviewEntity) = reviewDao.updateReview(review)

    suspend fun deleteReview(review: ReviewEntity) = reviewDao.deleteReview(review)
}