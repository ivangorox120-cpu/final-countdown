package com.finalcountdown.app.data

import com.finalcountdown.app.model.BiologicalSex
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class WhoLifeTableAnchor(
    val countryIso3: String,
    val sex: BiologicalSex,
    val anchorAge: Double,
    val remainingExYears: Double,
    val year: Int
)

/**
 * Queries the free, open, keyless WHO Global Health Observatory (GHO) OData API:
 * Indicator LIFE_0000000035 = expectation of life at age x (e_x).
 * Falls back silently to built-in calibrated tables if offline.
 */
object WhoDemographicsClient {

    private const val BASE_URL = "https://ghoapi.azureedge.net/api/LIFE_0000000035"

    suspend fun fetchLatestAnchor(
        countryIso3: String,
        sex: BiologicalSex,
        currentAgeYears: Int
    ): WhoLifeTableAnchor? = withContext(Dispatchers.IO) {
        try {
            val ageBand = when {
                currentAgeYears >= 80 -> "AGEGROUP_AGE80-84"
                currentAgeYears >= 75 -> "AGEGROUP_AGE75-79"
                currentAgeYears >= 70 -> "AGEGROUP_AGE70-74"
                currentAgeYears >= 65 -> "AGEGROUP_AGE65-69"
                else -> "AGEGROUP_AGE60-64"
            }
            val anchorAge = when (ageBand) {
                "AGEGROUP_AGE80-84" -> 80.0
                "AGEGROUP_AGE75-79" -> 75.0
                "AGEGROUP_AGE70-74" -> 70.0
                "AGEGROUP_AGE65-69" -> 65.0
                else -> 60.0
            }

            val filter = "SpatialDim eq '$countryIso3' and Dim1 eq '${sex.whoCode}' and Dim2 eq '$ageBand'"
            val encodedFilter = URLEncoder.encode(filter, "UTF-8")
            val requestUrl = "$BASE_URL?\$filter=$encodedFilter"

            val conn = (URL(requestUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 6000
                readTimeout = 6000
                setRequestProperty("Accept", "application/json")
            }

            if (conn.responseCode != HttpURLConnection.HTTP_OK) {
                conn.disconnect()
                return@withContext null
            }

            val body = conn.inputStream.bufferedReader().use { it.readText() }
            conn.disconnect()

            val array = JSONObject(body).optJSONArray("value") ?: return@withContext null
            var bestYear = -1
            var bestVal: Double? = null

            for (i in 0 until array.length()) {
                val item = array.optJSONObject(i) ?: continue
                val year = item.optInt("TimeDim", -1)
                val numeric = item.optDouble("NumericValue", Double.NaN)
                if (year > bestYear && !numeric.isNaN() && numeric > 0.5) {
                    bestYear = year
                    bestVal = numeric
                }
            }

            if (bestVal != null && bestYear > 0) {
                WhoLifeTableAnchor(
                    countryIso3 = countryIso3,
                    sex = sex,
                    anchorAge = anchorAge,
                    remainingExYears = bestVal,
                    year = bestYear
                )
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }
}
