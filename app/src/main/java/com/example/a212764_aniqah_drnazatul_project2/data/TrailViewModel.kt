package com.example.a212764_aniqah_drnazatul_project2.data

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a212764_aniqah_drnazatul_project2.R
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class TrailViewModel(private val repository: TrailRepository) : ViewModel() {

    val allTrails = mutableStateListOf<Trail>()
    var selectedTrail = mutableStateOf<Trail?>(null)

    // State tambahan untuk pantau loading internet data dekat UI
    var isLoadingTrails = mutableStateOf(false)

    init {
        // Panggil fungsi internet secara auto semasa startup app
        fetchTrailsFromInternet()
    }

    fun fetchTrailsFromInternet() {
        isLoadingTrails.value = true
        viewModelScope.launch {
            try {
                // 1. Sedut data direct dari MockAPI Cloud Server!
                val apiDataList = TrailRetrofitInstance.api.getTrailsFromInternet()

                // Clear data lama sebelum isi yang baru dari internet
                allTrails.clear()

                // 2. Map & tukar TrailApiModel (Internet) menjadi Model Object UI (Trail.kt)
                apiDataList.forEach { apiModel ->
                    val mappedId = apiModel.id.toIntOrNull() ?: 1

                    // 📐 Auto-Mapping Drawable Resources mengikut nama Trail dari internet
                    // 📐 Auto-Mapping Drawable Resources mengikut nama Trail dari internet
                    val (img, map) = when (apiModel.trailName) {
                        "Gunung Datuk" -> Pair(R.drawable.datuk, R.drawable.datuk_map)
                        "Taman Negeri Rompin" -> Pair(R.drawable.rompin, R.drawable.rompin_map)
                        "UKM Loop" -> Pair(R.drawable.ukmloop, R.drawable.ukm_map)
                        "MPKj Sports Complex" -> Pair(R.drawable.mpkj, R.drawable.mpkj_map)
                        else -> Pair(R.drawable.ukmloop, R.drawable.ukm_map) // 👈 Hati-hati! Pastikan default fallback resource ni wujud dalam folder res/drawable you!
                    }

                    val newTrail = Trail(
                        id = mappedId,
                        title = apiModel.trailName,
                        location = apiModel.locationRegion,
                        level = apiModel.difficultyLevel,
                        rating = "4.5", // Set rating permulaan
                        length = apiModel.totalDistanceKM,
                        elevation = apiModel.elevationGainMeters,
                        time = "1-2hr", // Fallback info masa
                        imageRes = img,
                        mapRes = map,
                        latitude = apiModel.latitude ?: "2.9289",
                        longitude = apiModel.longitude ?: "101.7801"
                    )
                    allTrails.add(newTrail)
                }

                if (allTrails.isNotEmpty()) {
                    selectedTrail.value = allTrails.first()
                }
                isLoadingTrails.value = false
            } catch (e: Exception) {
                isLoadingTrails.value = false
                Log.e("TrailViewModel", "Gagal tarik data MockAPI: ${e.localizedMessage}")

                // 🔄 SECURE FALLBACK LOGIC: Kalau internet mati/error, apps auto-load data asal supaya Dr. Nazatul tak nampak screen kosong!
                if (allTrails.isEmpty()) {
                    val fallbackData = listOf(
                        Trail(1, "Gunung Datuk", "Rembau, Negeri Sembilan", "Moderate", "4.6", "4.7km", "586m", "3.5hr", R.drawable.datuk, mapRes = R.drawable.datuk_map),
                        Trail(2, "Taman Negeri Rompin", "Kuala Rompin, Pahang", "Hard", "4.8", "31.5km", "1,048m", "10hr", R.drawable.rompin, mapRes = R.drawable.rompin_map),
                        Trail(3, "UKM Loop", "Universiti Kebangsaan Malaysia, Bangi", "Moderate", "4.5", "2.9km", "115m", "1-2hr", R.drawable.ukmloop, mapRes = R.drawable.ukm_map),
                        Trail(4, "MPKj Sports Complex", "Bandar Baru Bangi, Selangor", "Easy", "5.0", "0.5km", "14m", "<1hr", R.drawable.mpkj, mapRes = R.drawable.mpkj_map)
                    )
                    allTrails.addAll(fallbackData)
                    selectedTrail.value = allTrails.firstOrNull()
                }
            }
        }
    }

    fun getReviewsFromRoom(trailId: Int): Flow<List<ReviewEntity>> {
        return repository.getReviewsForTrail(trailId)
    }

    fun addReviewToTrail(trailId: Int, user: String, msg: String, rate: Float) {
        viewModelScope.launch {
            val newRoomReview = ReviewEntity(
                trailId = trailId,
                userName = user,
                comment = msg,
                rating = rate
            )
            repository.insertReview(newRoomReview)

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