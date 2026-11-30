# Google Play Console — Veri Güvenliği (Data Safety) Formu Yanıtları

Bu belge, Google Play Console üzerindeki **Uygulama içeriği > Veri güvenliği** bölümünü doldururken kullanılacak yanıtları özetler.

## Genel Sorular

| Play Console Sorusu | Yanıt | Açıklama |
| --- | --- | --- |
| Uygulamanız gerekli kullanıcı veri türlerinden herhangi birini topluyor veya paylaşıyor mu? (Does your app collect or share any of the required user data types?) | **Hayır (No)** | Uygulama tamamen çevrimdışıdır; `INTERNET` izni yoktur, harici sunucu veya üçüncü taraf SDK kullanmaz. |
| Toplanan kullanıcı verilerinin tümü aktarım sırasında şifreleniyor mu? (Is all of the user data collected by your app encrypted in transit?) | **Uygulanamaz (N/A)** | Hiçbir kullanıcı verisi toplanmadığı ve ağ üzerinden aktarılmadığı için bu soru açılmaz / N/A olarak kalır. |
| Kullanıcıların verilerinin silinmesini talep edebilmesi için bir yol sağlıyor musunuz? (Do you provide a way for users to request that their data is deleted?) | **Uygulanamaz (N/A)** | Sunucuda tutulan kullanıcı verisi yoktur; tüm kayıtlar yalnızca cihazda saklanır ve uygulama silindiğinde veya verileri temizlendiğinde kaldırılır. |

## Veri Türleri ve Paylaşım Özeti
- **Konum, Kişisel bilgiler, Sağlık ve fitness, Mesajlar, Fotoğraflar/videolar, Dosyalar, Takvim, Kişiler, Uygulama etkinliği, Uygulama bilgileri ve performans, Cihaz veya diğer kimlikler:** Hiçbiri toplanmaz, hiçbiri paylaşılmaz.
- **Üçüncü taraf SDK'lar:** Yok (yalnızca AndroidX / Jetpack yerel kütüphaneleri kullanılır).
- **Ağ izinleri:** `android.permission.INTERNET` ve `android.permission.ACCESS_NETWORK_STATE` manifestte yer almaz.

## Gizlilik Politikası Bağlantısı
Play Console'daki **Gizlilik politikası** alanına, `store/privacy-policy.md` içeriğinin herkese açık bir web sayfasında yayınlanmış URL'si (ör. GitHub Pages veya proje sitesi) girilmelidir.
