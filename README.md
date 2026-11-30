<div align="center">

<img src="store/feature-graphic.png" alt="Gelişiyorum" width="720">

<h3>Her gün bir adım ileri.</h3>

Günlük rutinini hatırlatan, ilerlemeni gösteren, tamamen çevrimdışı çalışan Android uygulaması.

<p>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-2.1-7F52FF?style=flat-square&logo=kotlin&logoColor=white" alt="Kotlin">
  <img src="https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose">
  <img src="https://img.shields.io/badge/s%C3%BCr%C3%BCm-1.3.0-6EE7B7?style=flat-square" alt="Sürüm 1.3.0">
  <img src="https://img.shields.io/badge/%C3%A7evrimd%C4%B1%C5%9F%C4%B1-%C3%A7al%C4%B1%C5%9F%C4%B1r-2C2E32?style=flat-square" alt="Çevrimdışı çalışır">
</p>

</div>

<p align="center"><a href="../../releases/latest"><b>Son sürümü indir (APK)</b></a></p>

---

## Ekran görüntüleri

<table>
  <tr>
    <td align="center"><img src="store/screenshots/01-bugun.png" width="220"><br><sub><b>Bugün</b></sub></td>
    <td align="center"><img src="store/screenshots/02-kendine-not.png" width="220"><br><sub><b>Gelecekteki kendine not</b></sub></td>
    <td align="center"><img src="store/screenshots/03-rutin-kendi-gorev.png" width="220"><br><sub><b>Rutin ve kendi görevin</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="store/screenshots/04-istatistik-isi-haritasi.png" width="220"><br><sub><b>İstatistik ve ısı haritası</b></sub></td>
    <td align="center"><img src="store/screenshots/05-rozetler.png" width="220"><br><sub><b>Rozetler</b></sub></td>
    <td align="center"><img src="store/screenshots/06-tema-secici.png" width="220"><br><sub><b>Tema seçici</b></sub></td>
  </tr>
</table>

## Özellikler

| Özellik | Açıklama |
|---|---|
| **Kişisel kurulum** | Kalkış, yatış ve çalışma saatlerine göre günün rutini otomatik oluşur. |
| **7 kategori + kendi görevin** | Beslenme, rutin hareket, spor, iş (çalışma saati girişi), özel aktivite, kişisel gelişim, kişisel bakım. 24 ikon ve 8 renkle kendi görevlerini ekle. |
| **Akıllı bildirimler** | Tam dakikasında hatırlatma, bildirimden "Yaptım", tek seferlik erteleme, akıllı tekrar hatırlatma, "Bugün sessiz" modu, gün sonu özeti ve pazar akşamı haftalık rapor. |
| **Gelecekteki kendine** | Bir hafta, bir ay ya da bir yıl sonra açılacak notlar yaz. Vakti gelince sabah bildirimiyle karşına çıkar. |
| **İstatistik ve rozetler** | Haftalık özet, seri takibi, aylık ısı haritası, ruh hali ve enerji grafiği, 3 günden 365 güne seri rozetleri. |
| **Widget'lar** | Tek dokunuşla tamamlanan "Bugün" ve işaretlenebilir "Günün listesi" ana ekran widget'ları, Hızlı Ayarlar kutucuğu. |
| **Görünüm** | Grafit, Siyah (AMOLED), Açık ve Sistem temaları, 6 vurgu rengi, Material You. Akıcı geçişler ve açılış animasyonu; "Animasyonları azalt" ayarına uyar. |
| **Gizlilik** | İnternet izni yok, hesap yok, reklam yok. Tüm veriler yalnız cihazda saklanır. |

## Teknik altyapı

- **Dil ve arayüz:** Kotlin, Jetpack Compose, Material 3, Navigation Compose
- **Veri:** Room (açık migration'larla, veri kaybı olmadan sürüm geçişi), DataStore Preferences
- **Zamanlama:** AlarmManager kesin alarmları; yeniden başlatma, saat ve saat dilimi değişiminde yeniden kurulum
- **Widget:** Jetpack Glance · **Hızlı Ayarlar:** TileService
- **Test:** JUnit birim testleri, Paparazzi ekran görüntüsü testleri
- **Hedef:** minSdk 26, targetSdk 36

```
app/src/main/java/com/gunlukgelisim/app/
├── data/     Veritabanı, ayarlar, rutin üretici
├── notify/   Alarmlar ve bildirimler
├── ui/       Ekranlar ve tema
├── widget/   Ana ekran widget'ları
└── tile/     Hızlı Ayarlar kutucuğu
```

## Derleme

Gereksinimler: JDK 17, Android SDK (platform 36).

```powershell
.\gradlew.bat assembleDebug       # APK
.\gradlew.bat testDebugUnitTest   # Testler
.\gradlew.bat lintDebug           # Lint
```

> **Windows notu:** Proje yolunda Türkçe karakter varsa Gradle hata verebilir. Klasörü bir sürücü harfine bağlayıp oradan derleyin: `subst G: "<proje yolu>"`, ardından `G:\` içinde komutları çalıştırın.

## Sürüm geçmişi

Değişiklikler için [Releases](../../releases) sayfasına bakın.

---

<div align="center"><sub>© 2026 Gelişiyorum. Tüm hakları saklıdır.</sub></div>
