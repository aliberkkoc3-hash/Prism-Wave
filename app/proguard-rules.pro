# Prism Wave Veri Modelleri (Favoriler & Şarkı Listesi)
-keep class me.prismWave.model.** { *; }

# Arka Plan Medya Servisi (Bildirim & Kilit Ekranı Kontrolleri)
-keep class me.prismWave.service.** { *; }

# Media3 ExoPlayer & MediaSession Sınıfları
-keep class androidx.media3.** { *; }
-dontwarn androidx.media3.**

# Kotlin Coroutines & JSON Uyarılarını Sustur
-dontwarn kotlinx.coroutines.**
-dontwarn org.json.**

# Hata ayıklama satır numaralarını koru
-keepattributes SourceFile,LineNumberTable
