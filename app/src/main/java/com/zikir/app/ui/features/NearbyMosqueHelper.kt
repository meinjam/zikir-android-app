package com.zikir.app.ui.features

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri

object NearbyMosqueHelper {
    private const val GOOGLE_MAPS_PACKAGE = "com.google.android.apps.maps"

    fun openNearbyMosques(context: Context, lat: Double?, lng: Double?): Boolean {
        val geoUri = if (lat != null && lng != null) {
            Uri.parse("geo:$lat,$lng?q=nearby+mosque")
        } else {
            Uri.parse("geo:0,0?q=nearby+mosque")
        }

        val webUri = if (lat != null && lng != null) {
            Uri.parse("https://www.google.com/maps/search/nearby+mosque/@$lat,$lng,15z")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=nearby+mosque")
        }

        val candidates = listOf(
            Intent(Intent.ACTION_VIEW, geoUri).apply { setPackage(GOOGLE_MAPS_PACKAGE) },
            Intent(Intent.ACTION_VIEW, geoUri),
            Intent(Intent.ACTION_VIEW, webUri)
        )

        for (intent in candidates) {
            if (context !is Activity) {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val launched = runCatching {
                context.startActivity(intent)
                true
            }.getOrDefault(false)
            if (launched) return true
        }
        return false
    }
}
