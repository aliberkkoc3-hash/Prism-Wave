# 🎵 Prism Wave (`v1.0.0`)

**Prism Wave**, modern Android cihazlar için **Jetpack Compose** ve **Media3 (ExoPlayer)** altyapısıyla sıfırdan geliştirilmiş; yerel müzik oynatıcıyı gerçek zamanlı ses frekansı analiziyle çalışan yerleşik bir **4 şeritli ritim oyunuyla (VSRG)** birleştiren hibrit bir ses deneyimidir.

> **Powered By Prism Crew**

---

## ✨ Öne Çıkan Özellikler

### 🎧 Gelişmiş Yerel Müzik Çalar
* **Otomatik Medya Tarama (`MediaStore`):** Cihazdaki tüm `.mp3` ve `.m4a` parçalarını saniyeler içinde tarar, sanatçı ve süre bilgileriyle listeler.
* **Arka Plan & Kilit Ekranı Kontrolleri (`MediaSessionService`):** Uygulama alta atıldığında veya ekran kilitlendiğinde bildirim panelinden kesintisiz oynatma ve duraklatma desteği sunar.
* **Kalıcı Favoriler (`SharedPreferences`):** Favorilere eklenen parçalar yerel JSON depolama ile saklanır; uygulama kapatılıp açılsa bile korunur.
* **Doğrudan Dosya Yönetimi:** Android Scoped Storage (`createDeleteRequest`) uyumlu güvenli parça silme ve anlık arama filtrelemesi.

### 🎮 Canlı Frekans Senkronizasyonlu Ritim Oyunu
* **%100 Offline & Dinamik Chart (`AudioBeatEngine`):** Hazır harita dosyalarına ihtiyaç duymaz. Çalan şarkının gerçek zamanlı FFT ses spektrumunu (Sub-Bass, Kick, Vokal, Tiz) analiz ederek notaları anlık üretir.
* **Akıllı BPM Ölçer (`BPMController`):** Şarkının vuruş aralıklarını (IOI) ölçerek canlı tempo (`BPM`) hesaplar; hem geri sayım (`3 - 2 - 1 - BAŞLA!`) hem de nota düşüş hızını şarkının temposuna otomatik senkronize eder.
* **Dinamik Event & Modchart Motoru (`RhythmEventEngine`):**
  * **Bas Patlaması (Camera Bop):** Sert bas vuruşlarında sahnenin ritimle zıplaması.
  * **Glitch / Corrupted Modu:** Parça başlığında *Pibby, Apocalypse, Glitch* geçen parçalarda hedef notaların dijital olarak titreyip sıçraması.
  * **NoteSplashes:** Mükemmel vuruşlarda hedef halka üzerinde patlayan 8 yönlü neon kıvılcım ve şok dalgası efektleri.
* **Performans Sonuç Ekranı:** Şarkı tamamlandığında isabet oranı, maksimum kombo ve harf notu (`S / A / B / C`) özeti sunar.

### 🎨 PrismObsidian Tasarım Dili
* Hareketli sonsuz kare grid arka planı (`PrismAmbientBackground`).
* Neon Mor (`#9D4EDD`) ve Elektrik Mavisi (`#3A86FF`) akustik şeritlerle güçlendirilmiş mat obsidyen kartlar (`Modifier.prismSurface`).

---

## 🏗️ Proje Mimarisi

```text
me.prismWave/
├── backend/
│   └── engine/
│       ├── BPMController.kt         # Canlı tempo ve dinamik hız hesaplayıcı
│       └── RhythmEventEngine.kt     # Bas patlaması ve Glitch modchart yöneticisi
├── data/
│   ├── FavoritesStorage.kt          # Kalıcı favori depolama (SharedPreferences)
│   ├── LocalAudioScanner.kt         # Cihaz ses tarayıcı ve silme yöneticisi
│   └── TrackDownloader.kt           # Medya indirme yardımcısı
├── model/
│   └── Track.kt                     # Parça veri modeli
├── service/
│   └── PlaybackService.kt           # Arka plan Media3 oynatma servisi
└── ui/
    ├── PrismStyle.kt                # PrismObsidian tema ve hareketli grid
    └── states/
        ├── LoadingState.kt          # Açılış ve izin kontrol ekranı
        ├── MainMenuState.kt         # Ana menü ve mini oynatıcı yönetimi
        └── components/
            ├── loading/             # Animasyonlu kristal prizma logosu
            ├── mainmenu/            # Parça kartları, mini oynatıcı ve bakım ekranı
            └── rhythm/              # Ritim oyunu motoru, canvas, kontrol pedi ve sonuç ekranı
```

---

## 🛠️ Kullanılan Teknolojiler
* **Dil:** Kotlin
* **Arayüz:** Jetpack Compose, Material 3, Custom Canvas Animations
* **Ses & Medya:** AndroidX Media3 (`ExoPlayer`, `MediaSession`), Android `Visualizer` (FFT Audio Analysis), `ToneGenerator`
* **Derleme:** Gradle Kotlin DSL, R8 / ProGuard Optimizasyonu

---

## 🚀 Kurulum ve Derleme

1. Depoyu klonlayın:
   ```bash
   git clone https://github.com
   ```
2. Android Studio veya komut satırı üzerinden derleyin:
   ```bash
   ./gradlew assembleDebug
   ```
3. Release imzalama için kök dizindeki `local.properties` dosyasına anahtar bilgilerinizi ekleyin:
   ```properties
   PRISM_STORE_FILE=path/to/keystore.jks
   PRISM_STORE_PASSWORD=your_store_password
   PRISM_KEY_ALIAS=your_key_alias
   PRISM_KEY_PASSWORD=your_key_password
   ```

---

## 📄 Lisans
Bu proje **Prism Crew** tarafından geliştirilmiştir.