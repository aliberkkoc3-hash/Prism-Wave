package me.prismWave.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.prismWave.model.Track
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

object JamendoService {
    private val BASE_URL = listOf("https://", "api.", "jamendo.", "com/v3.0/tracks/").joinToString("")
    private const val CLIENT_ID = "cadd6c6f"

    suspend fun searchTracks(query: String): List<Track> = withContext(Dispatchers.IO) {
        val endpoint = if (query.isBlank()) {
            // Açılışta en popüler tam sürüm parçaları getirir
            "$BASE_URL?client_id=$CLIENT_ID&format=json&limit=30&order=popularity_total&audioformat=mp32"
        } else {
            val encoded = URLEncoder.encode(query, "UTF-8")
            "$BASE_URL?client_id=$CLIENT_ID&format=json&limit=30&namesearch=$encoded&audioformat=mp32"
        }

        val conn = URL(endpoint).openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.setRequestProperty("User-Agent", "Mozilla/5.0 (Android; PrismWave/1.0)")
        conn.connectTimeout = 8000
        conn.readTimeout = 8000

        val responseText = conn.inputStream.bufferedReader().use { it.readText() }
        val results = JSONObject(responseText).getJSONArray("results")

        val resultList = mutableListOf<Track>()
        for (i in 0 until results.length()) {
            val item = results.getJSONObject(i)
            val id = item.optString("id", "")
            val title = item.optString("name", "Bilinmeyen Parça")
            val artist = item.optString("artist_name", "Bilinmeyen Sanatçı")
            val durationSec = item.optInt("duration", 0)
            // Doğrudan tam sürüm MP3 indirme/oynatma bağlantısı
            val audioUrl = item.optString("audiodownload", "").ifBlank {
                item.optString("audio", "")
            }

            if (id.isBlank() || audioUrl.isBlank()) continue

            val durationFormatted = String.format(Locale.US, "%02d:%02d", durationSec / 60, durationSec % 60)

            resultList.add(
                Track(
                    id = id,
                    title = title,
                    artist = artist,
                    duration = durationFormatted,
                    streamUrl = audioUrl
                )
            )
        }
        resultList
    }
}
