package me.prismWave.data

import android.content.Context
import me.prismWave.model.Track
import org.json.JSONArray
import org.json.JSONObject

object FavoritesStorage {
    private const val PREF_NAME = "prism_wave_prefs"
    private const val KEY_FAVORITES = "saved_tracks_json"

    fun saveFavorites(context: Context, tracks: List<Track>) {
        val jsonArray = JSONArray()
        tracks.forEach { track ->
            val obj = JSONObject().apply {
                put("id", track.id)
                put("title", track.title)
                put("artist", track.artist)
                put("duration", track.duration)
                put("streamUrl", track.streamUrl)
            }
            jsonArray.put(obj)
        }
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(KEY_FAVORITES, jsonArray.toString())
            .apply()
    }

    fun loadFavorites(context: Context): List<Track> {
        val rawJson = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FAVORITES, null) ?: return emptyList()

        return try {
            val jsonArray = JSONArray(rawJson)
            val result = mutableListOf<Track>()
            for (i in 0 until jsonArray.length()) {
                val obj = jsonArray.getJSONObject(i)
                result.add(
                    Track(
                        id = obj.optString("id", ""),
                        title = obj.optString("title", "Bilinmeyen Parça"),
                        artist = obj.optString("artist", "Bilinmeyen Sanatçı"),
                        duration = obj.optString("duration", "00:00"),
                        streamUrl = obj.optString("streamUrl", "")
                    )
                )
            }
            result
        } catch (_: Exception) {
            emptyList()
        }
    }
}
