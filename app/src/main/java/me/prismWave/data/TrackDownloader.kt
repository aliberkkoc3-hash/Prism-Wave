package me.prismWave.data

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import android.widget.Toast
import me.prismWave.model.Track

object TrackDownloader {
    fun downloadTrack(context: Context, track: Track) {
        try {
            val safeFileName = "${track.title} - ${track.artist}"
                .replace(Regex("[^a-zA-Z0-9ğüşıöçĞÜŞİÖÇ ._-]"), "_") + ".mp3"

            val request = DownloadManager.Request(Uri.parse(track.streamUrl))
                .setTitle(track.title)
                .setDescription("${track.artist} • PrismWave İndirmesi")
                .setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                .setDestinationInExternalPublicDir(
                    Environment.DIRECTORY_MUSIC,
                    "PrismWave/$safeFileName"
                )
                .setAllowedOverMetered(true)
                .setAllowedOverRoaming(true)

            val dm = context.getSystemService(Context.DOWNLOAD_SERVICE) as DownloadManager
            dm.enqueue(request)
            Toast.makeText(context, "İndirme başlatıldı: ${track.title}", Toast.LENGTH_SHORT).show()
        } catch (e: Exception) {
            Toast.makeText(context, "İndirme hatası: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
