# App Store listing

Texts for App Store Connect, one folder per App Store locale: `tr`, `en-US`, `ar-SA`,
`fr-FR`, `ru`, `id`, `ms`, `ur-PK`, `bn-BD`. The App Store has no Persian locale, so Persian
speakers see the English listing; the app itself still runs in Persian. Limits: name and subtitle 30 characters,
keywords 100 bytes (Arabic, Urdu, Russian and Bangla letters take 2–3 bytes each), promotional text 170 characters, description 4000 characters.

## App Store Connect answers

| Field | Answer |
|---|---|
| Primary category | Lifestyle (secondary: Reference) |
| Age rating | 4+ (no objectionable content) |
| Price | Free |
| In-app purchases | None in the first release (the donation screen is turned off on iOS; products `support_tea_25`, `support_coffee_50`, `support_feast_100` can be added later) |
| App Privacy | **Data Not Collected** (no tracking, no analytics, no accounts) |
| Encryption | Uses only standard HTTPS (`ITSAppUsesNonExemptEncryption = NO`) |
| Privacy policy URL | the same policy as Android, with the iOS section below added |
| Screenshots | 6.9" iPhone (1320 × 2868), taken by CI on the `ios-screens` branch |

## Privacy policy: iOS section (to add to the published policy)

**TR — iPhone (iOS) sürümü için:** iPhone sürümünde konum adı, Apple'ın cihaz üzerindeki
adres çözümleme hizmetiyle yazılır. Gönüllü destek ödemeleri Apple'ın App Store ödeme
sistemiyle yapılır; ödeme bilgilerinizi biz görmeyiz, işlem Apple'ın gizlilik politikasına
tabidir: https://www.apple.com/legal/privacy/ . Yedek dosyasını nereye kaydedeceğinizi
(iPhone'unuz, iCloud Drive vb.) siz seçersiniz. Bunların dışında iPhone sürümü Android
sürümüyle aynı şekilde çalışır ve aynı hizmetlere bağlanır.

**EN — For the iPhone (iOS) version:** On iPhone, the place name is looked up with Apple's
on-device geocoding service. Voluntary support payments are made through Apple's App Store
payment system; we never see your payment details, and Apple's privacy policy applies:
https://www.apple.com/legal/privacy/ . You choose where the backup file is saved (your
iPhone, iCloud Drive, etc.). Otherwise the iPhone version works the same way as the Android
version and connects to the same services.
