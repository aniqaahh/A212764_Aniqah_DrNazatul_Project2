package com.example.a212764_aniqah_drnazatul_lab5.data

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212764_aniqah_drnazatul_lab5.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TrailViewModel(private val repository: TrailRepository) : ViewModel() {

    // List trail Project 1 asal (Kekal aman tanpa error)
    val allTrails = mutableStateListOf<Trail>()
    var selectedTrail = mutableStateOf<Trail?>(null)

    init {
        val initialData = listOf(
            Trail(1, "Gunung Datuk", "Rembau, Negeri Sembilan", "Moderate", "4.6", "4.7km", "586m", "3.5hr", R.drawable.datuk, mapRes = R.drawable.datuk_map),
            Trail(2, "Taman Negeri Rompin", "Kuala Rompin, Pahang", "Hard", "4.8", "31.5km", "1,048m", "10hr", R.drawable.rompin, mapRes = R.drawable.rompin_map),
            Trail(3, "UKM Loop", "Universiti Kebangsaan Malaysia, Bangi", "Moderate", "4.5", "2.9km", "115m", "1-2hr", R.drawable.ukmloop, mapRes = R.drawable.ukm_map),
            Trail(4, "MPKj Sports Complex", "Bandar Baru Bangi, Selangor", "Easy", "5.0", "0.5km", "14m", "<1hr", R.drawable.mpkj, mapRes = R.drawable.mpkj_map)
        )
        allTrails.addAll(initialData)
        selectedTrail.value = allTrails.firstOrNull()
    }

    // Fungsi dapatkan review dari Room secara Live mengikut Trail ID
    fun getReviewsFromRoom(trailId: Int): Flow<List<ReviewEntity>> {
        return repository.getReviewsForTrail(trailId)
    }

    // Fungsi tambah review (Bila user submit, dia masuk Room!)
    fun addReviewToTrail(trailId: Int, user: String, msg: String, rate: Float) {
        viewModelScope.launch {
            val newRoomReview = ReviewEntity(
                trailId = trailId,
                userName = user,
                comment = msg,
                rating = rate
            )
            // 1. Simpan dalam SQLite Room secara kekal!
            repository.insertReview(newRoomReview)

            // 2. (Opsional) Update rating purata pada object UI
            val trail = allTrails.find { it.id == trailId }
            if (trail != null) {
                val newReviewForUI = Review(user, msg, rate)
                trail.reviews.add(0, newReviewForUI)
                val newAvg = trail.reviews.map { it.rating }.average()
                trail.rating = "%.1f".format(newAvg)
            }
        }
    }

    fun toggleSaveTrail(trail: Trail) {
        trail.isSaved.value = !trail.isSaved.value
    }

    fun updateReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.updateReview(review)
        }
    }

    fun deleteReview(review: ReviewEntity) {
        viewModelScope.launch {
            repository.deleteReview(review)
        }
    }

    val totalTrailsCount get() = allTrails.size
    val savedTrailsCount get() = allTrails.count { it.isSaved.value }
}