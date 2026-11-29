# Müslümanın Bir Günü — Gizlilik Politikası

**Son güncelleme:** 28 Kasım 2026
**Geliştirici:** CodingHubTR · **E-posta:** mhmtkckkc@gmail.com

Müslümanın Bir Günü; namaz vakitleri, günlük ibadet hatırlatmaları, Kur'an-ı Kerim, zikir ve kıble için hazırlanmış ücretsiz bir uygulamadır. Kısacası: **reklam yok, abonelik yok, hesap yok, takip yok.** Kişisel verileriniz telefonunuzda kalır; biz hiçbir sunucuda sizinle ilgili kayıt tutmayız.

## 1. Ne toplamıyoruz

- Hesap, isim, e-posta, telefon numarası veya fotoğraf istemiyoruz. Uygulamada oturum açma yoktur.
- Reklam göstermiyoruz ve **Reklam Kimliği (Advertising ID) kullanmıyoruz.**
- Analiz, istatistik veya çökme raporu hizmeti (Google Analytics, Firebase, Crashlytics vb.) kullanmıyoruz.
- Kişisel verilerinizi kimseye satmıyor, kiralamıyor veya paylaşmıyoruz.

## 2. Telefonunuzda kalan bilgiler

Aşağıdakiler yalnızca cihazınızda, uygulamanın kendi alanında saklanır ve bize gönderilmez:

- Seçtiğiniz konum adı ve koordinatı, hesap yöntemi, mezhep, cinsiyet ve diğer ayarlar
- İşaretlediğiniz ibadetler, namaz ve oruç takibi, kaza sayıları, hatim ilerlemesi, zikir sayıları, favoriler
- Son okunan sure veya sayfa

Uygulamayı silmeniz ya da telefon ayarlarından uygulamanın verilerini temizlemeniz bu bilgilerin hepsini kalıcı olarak siler.

## 3. Konum

- **Neden:** Namaz vakitlerini hesaplamak, kıble yönünü bulmak ve yakındaki camileri göstermek için.
- **Nasıl:** Konum yalnızca uygulama açıkken alınır; arka planda konum takibi yapılmaz. Konumunuz telefonda işlenir ve hiçbir yerde saklanmaz.
- **Dışarıya ne gider:** Namaz vakitleri için yalnızca yaklaşık 1 km'ye yuvarlanmış konum gönderilir (bkz. 5. madde). Cami aramasında yaklaşık 100 m'ye yuvarlanmış bir arama merkezi ve 5 km'lik arama alanı gönderilir. Konum adının yazılması için telefonun kendi (Android) adres çözümleme hizmeti kullanılır.
- Konum izni vermezseniz konumunuzu elle seçebilirsiniz.

## 4. Bildirimler ve alarmlar

Ezan ve hatırlatma bildirimleri telefonunuzda zamanlanır ve oluşturulur. Bunun için hiçbir sunucuya bilgi gönderilmez. Bildirimleri Ayarlar'dan istediğiniz zaman kapatabilirsiniz.

## 5. İnternete ne zaman bağlanıyoruz

Uygulama yalnızca aşağıdaki içerikleri indirmek için internete bağlanır. Bu isteklerde kimliğinizi belirten bir bilgi gönderilmez; ancak her internet bağlantısında olduğu gibi, bağlanılan sunucu cihazınızın IP adresini görebilir. Bu hizmetler kendi gizlilik politikalarına tabidir.

| Hizmet | Ne için | Ne gönderilir |
| --- | --- | --- |
| api.aladhan.com | Namaz vakitleri | Yaklaşık 1 km'ye yuvarlanmış konum, ay, hesap yöntemi |
| ezanvakti.emushaf.net | Türkiye için Diyanet vakitleri (Diyanet yöntemi seçiliyse) | Yalnızca il / ilçe numarası |
| OpenStreetMap sunucuları (nominatim.openstreetmap.org, overpass-api.de, overpass.kumi.systems, overpass.private.coffee, maps.mail.ru) | Yakındaki camiler | Yaklaşık 100 m'ye yuvarlanmış arama merkezi ve arama alanı |
| api.alquran.cloud, everyayah.com | Kur'an metni, meali ve sesli okuma | Sure ve âyet numarası |
| cdn.jsdelivr.net | Günün hadisi | Hadis numarası ve dil |
| upload.wikimedia.org | Ezan sesleri | Seçilen ezan sesi |

## 6. Gönüllü destek (bağış)

Uygulama tamamen ücretsizdir. Destek olmak isterseniz bağış **Google Play** ödeme sistemiyle yapılır. Ödeme bilgilerinizi (kart vb.) biz görmeyiz ve saklamayız; işlemi Google yürütür ve Google'ın gizlilik politikası geçerlidir: https://policies.google.com/privacy

## 7. Yedekleme

Ayarlar'daki "Yedekle" seçeneği verilerinizi tek bir dosyaya kaydeder. Dosyanın nereye kaydedileceğini siz seçersiniz (telefonunuz, kendi bulut hesabınız vb.). Uygulama bu dosyayı hiçbir yere yüklemez. "Yedekten geri yükle" yalnızca sizin seçtiğiniz dosyayı okur.

## 8. İzinler

| İzin | Neden |
| --- | --- |
| Konum (yaklaşık / kesin) | Namaz vakitleri, kıble ve yakındaki camiler |
| İnternet | 5. maddedeki içeriklerin indirilmesi |
| Bildirim gönderme | Ezan ve günlük hatırlatmalar |
| Tam zamanlı alarm, açılışta çalışma, uyanık tutma, titreşim | Ezan ve hatırlatmaların tam vaktinde çalması; telefon yeniden başladığında yeniden kurulması |
| Ön plan hizmeti (medya oynatma) | Kur'an sesli okumasının ekran kapalıyken de sürmesi |
| Google Play ödeme | Gönüllü bağış |

## 9. Çocuklar

Uygulama genel kitleye yöneliktir ve herkes tarafından kullanılabilir. Kimseden, çocuklar dahil, kişisel bilgi toplamaz.

## 10. Verilerinizin silinmesi

Sunucularımızda sizinle ilgili hiçbir veri bulunmadığı için silme talebinde bulunmanıza gerek yoktur. Telefonunuzdaki verileri silmek için uygulamayı kaldırmanız veya Android Ayarları > Uygulamalar > Müslümanın Bir Günü > Depolama > Verileri temizle yolunu izlemeniz yeterlidir.

## 11. Değişiklikler

Bu politikayı güncellersek değişiklikleri bu sayfada yayınlar ve yukarıdaki tarihi değiştiririz.

## 12. İletişim

Sorularınız için: **mhmtkckkc@gmail.com** (CodingHubTR)

---

# A Muslim's Day — Privacy Policy

**Last updated:** 28 November 2026
**Developer:** CodingHubTR · **Email:** mhmtkckkc@gmail.com

A Muslim's Day ("Müslümanın Bir Günü") is a free app for prayer times, daily worship reminders, the Qur'an, dhikr and the qibla. In short: **no ads, no subscriptions, no account, no tracking.** Your personal data stays on your phone; we keep no records about you on any server.

## 1. What we do not collect

- We do not ask for an account, name, email, phone number or photo. There is no sign-in.
- We show no ads and **do not use the Advertising ID.**
- We use no analytics, statistics or crash-reporting service (Google Analytics, Firebase, Crashlytics, etc.).
- We do not sell, rent or share your personal data with anyone.

## 2. What stays on your phone

The following is stored only on your device, in the app's own storage, and is never sent to us:

- Your chosen place name and coordinates, calculation method, school of thought, gender and other settings
- Acts of worship you tick off, prayer and fasting trackers, missed-prayer counts, khatm progress, dhikr counts, favourites
- The last surah or page you read

Uninstalling the app, or clearing its data in your phone's settings, permanently deletes all of it.

## 3. Location

- **Why:** to calculate prayer times, find the qibla direction and show nearby mosques.
- **How:** location is taken only while the app is open; there is no background location tracking. It is processed on your phone and not stored anywhere.
- **What leaves the phone:** for prayer times, only a location rounded to about 1 km (see section 5). For the mosque search, a search centre rounded to about 100 m and the 5 km search area. Place names are written using your phone's own (Android) address lookup.
- If you do not grant location permission, you can choose your place by hand.

## 4. Notifications and alarms

Adhan and reminder notifications are scheduled and created on your phone. No information is sent to any server for this. You can turn notifications off in Settings at any time.

## 5. When the app goes online

The app connects to the internet only to download the content below. No information that identifies you is sent; as with any internet connection, the server you connect to can see your device's IP address. These services have their own privacy policies.

| Service | Purpose | What is sent |
| --- | --- | --- |
| api.aladhan.com | Prayer times | Location rounded to about 1 km, month, calculation method |
| ezanvakti.emushaf.net | Diyanet times for Turkey (when the Diyanet method is chosen) | Only the province / district number |
| OpenStreetMap servers (nominatim.openstreetmap.org, overpass-api.de, overpass.kumi.systems, overpass.private.coffee, maps.mail.ru) | Nearby mosques | Search centre rounded to about 100 m and the search area |
| api.alquran.cloud, everyayah.com | Qur'an text, translation and recitation | Surah and verse number |
| cdn.jsdelivr.net | Hadith of the day | Hadith number and language |
| upload.wikimedia.org | Adhan sounds | The adhan sound chosen |

## 6. Voluntary support (donations)

The app is completely free. If you choose to support it, the donation is made through **Google Play** billing. We never see or store your payment details (card, etc.); Google processes the payment under its own privacy policy: https://policies.google.com/privacy

## 7. Backup

"Back up" in Settings saves your data to a single file. You choose where the file is saved (your phone, your own cloud account, etc.). The app never uploads it anywhere. "Restore from backup" reads only the file you pick.

## 8. Permissions

| Permission | Why |
| --- | --- |
| Location (approximate / precise) | Prayer times, qibla and nearby mosques |
| Internet | Downloading the content in section 5 |
| Post notifications | Adhan and daily reminders |
| Exact alarms, run at startup, wake lock, vibration | Adhan and reminders on time; set again after the phone restarts |
| Foreground service (media playback) | Qur'an recitation keeps playing with the screen off |
| Google Play billing | Voluntary donations |

## 9. Children

The app is meant for a general audience and can be used by anyone. It collects no personal information from anyone, including children.

## 10. Deleting your data

We hold no data about you on any server, so there is nothing to request. To delete the data on your phone, uninstall the app or go to Android Settings > Apps > Müslümanın Bir Günü > Storage > Clear data.

## 11. Changes

If we update this policy, we will publish the changes on this page and update the date above.

## 12. Contact

Questions: **mhmtkckkc@gmail.com** (CodingHubTR)
