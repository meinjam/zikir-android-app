package com.zikir.app

import com.zikir.app.data.engine.LocationHelper
import com.zikir.app.data.model.District
import org.junit.Assert.assertEquals
import org.junit.Test

class LocationHelperTest {
    private val sampleDistricts = listOf(
        District("dhaka", "ঢাকা", "Dhaka", 23.8103, 90.4125),
        District("chattogram", "চট্টগ্রাম", "Chattogram", 22.3569, 91.7832),
        District("sylhet", "সিলেট", "Sylhet", 24.8949, 91.8687),
        District("rajshahi", "রাজশাহী", "Rajshahi", 24.3745, 88.6042)
    )

    @Test
    fun nearestDistrictMatchesClosestCoordinatesOffline() {
        assertEquals("chattogram", LocationHelper.nearestDistrict(22.36, 91.80, sampleDistricts).id)
        assertEquals("sylhet", LocationHelper.nearestDistrict(24.91, 91.86, sampleDistricts).id)
        assertEquals("dhaka", LocationHelper.nearestDistrict(23.75, 90.39, sampleDistricts).id)
    }
}
