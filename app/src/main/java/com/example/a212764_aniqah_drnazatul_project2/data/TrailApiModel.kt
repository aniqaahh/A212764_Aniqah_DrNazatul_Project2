package com.example.a212764_aniqah_drnazatul_project2.data
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import com.google.gson.annotations.SerializedName

data class TrailApiModel(
    @SerializedName("id") val id: String,
    @SerializedName("trailName") val trailName: String,
    @SerializedName("locationRegion") val locationRegion: String,
    @SerializedName("totalDistanceKM") val totalDistanceKM: String,
    @SerializedName("elevationGainMeters") val elevationGainMeters: String,
    @SerializedName("difficultyLevel") val difficultyLevel: String,
    @SerializedName("latitude") val latitude: String?,
    @SerializedName("longitude") val longitude: String?
)

// 🌟 TAMBAH INTERFACE NI: Untuk panggil data MockAPI dari internet
interface TrailApiService {
    @GET("trails") // Ikut nama endpoint resource dekat mockapi.io you
    suspend fun getTrailsFromInternet(): List<TrailApiModel>
}

// 🌟 TAMBAH INSTANCE NI: Gantikan URL bawah dengan URL MockAPI project you sendiri!
object TrailRetrofitInstance {
    private const val BASE_URL = "https://660d2bd96ddfafbac237f394.mockapi.io/" // ⚠️ TUKAR URL NI IKUT MOCKAPI YOU OKAY!

    val api: TrailApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TrailApiService::class.java)
    }
}