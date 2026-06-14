package com.example.a212764_aniqah_drnazatul_project2.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "weather_logs")
data class WeatherLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val cityName: String,      // Kita akan masukkan Nama Trail (e.g., "UKM Loop")
    val temperature: Double,   // Suhu semasa tamat mendaki
    val condition: String,     // Keadaan cuaca semasa (e.g., "Clear Sky")
    val latitude: Double,      // Kedudukan GPS terakhir user
    val longitude: Double,     // Kedudukan GPS terakhir user
    val timestamp: Long,       // Waktu tamat mendaki
    val hikeDistance: Double = 4.2 // 🌟 TAMBAH INI: Jarak hiking sebenar dari GPS!
)