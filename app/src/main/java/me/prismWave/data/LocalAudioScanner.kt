package me.prismWave.data

import android.app.PendingIntent
import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.prismWave.model.Track
import java.util.Locale

object LocalAudioScanner {

    suspend fun scanDeviceAudio(context: Context): List<Track> = withContext(Dispatchers.IO) {
        val audioList = mutableListOf<Track>()

        val collection = MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0 AND ${MediaStore.Audio.Media.DURATION} >= 15000"
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC"

        context.contentResolver.query(
            collection,
            projection,
            selection,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
            val titleCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
            val artistCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
            val durationCol = cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)

            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                val title = cursor.getString(titleCol) ?: "Bilinmeyen Parça"
                val rawArtist = cursor.getString(artistCol)
                val artist = if (rawArtist.isNullOrBlank() || rawArtist == "<unknown>") "Bilinmeyen Sanatçı" else rawArtist
                val durationMs = cursor.getLong(durationCol)

                val totalSec = durationMs / 1000
                val durationFormatted = String.format(Locale.US, "%02d:%02d", totalSec / 60, totalSec % 60)
                val contentUri = ContentUris.withAppendedId(collection, id).toString()

                audioList.add(
                    Track(
                        id = id.toString(),
                        title = title,
                        artist = artist,
                        duration = durationFormatted,
                        streamUrl = contentUri
                    )
                )
            }
        }
        audioList
    }

    // Android 11+ için sistem silme onay penceresi oluşturur; eski sürümlerde doğrudan siler
    fun createDeleteIntent(context: Context, track: Track): PendingIntent? {
        val uri = Uri.parse(track.streamUrl)
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            MediaStore.createDeleteRequest(context.contentResolver, listOf(uri))
        } else {
            try {
                context.contentResolver.delete(uri, null, null)
            } catch (_: Exception) { }
            null
        }
    }
}
