package com.example.a212764_aniqah_drnazatul_project2.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

class LocationHelper(private val context: Context) {

    // FusedLocationProviderClient is the main Google API used to interact with the device's GPS hardware
    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission") // We handle permissions in the UI layer safely
    fun getCurrentLocation(onLocationFetched: (lat: Double, lon: Double) -> Unit, onFailure: () -> Unit) {

        // Request the single most accurate current location from the GPS hardware
        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            CancellationTokenSource().token
        ).addOnSuccessListener { location: Location? ->
            if (location != null) {
                // Pass the coordinates back to our UI through a callback function
                onLocationFetched(location.latitude, location.longitude)
            } else {
                onFailure()
            }
        }.addOnFailureListener {
            onFailure()
        }
    }
}