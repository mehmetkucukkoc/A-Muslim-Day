# A Muslim's Day — iPhone app

The iPhone version of the Android app in this repository. The Android code is not changed by
anything in this folder.

## What is shared with Android

| Shared | How |
|---|---|
| All texts in 10 languages | `Scripts/sync_strings.py` reads `app/src/main/res/values*/` at every build. "Google Play" becomes "App Store" and the Android backup sentence becomes the iCloud one. |
| Qur'an text and Turkish meaning | `app/src/main/assets/quran_*.json` are bundled directly. |
| Arabic font | `app/src/main/res/font/amiri.ttf` |
| Du'as, 99 Names, hadiths, Cevşen, ilmihal, surah names, topics | `Scripts/gen_content.py` exports the Kotlin catalogs to `AMuslimsDay/Resources/Content/*.json`. Run it again after changing a catalog on Android. |
| Prayer-time rules, Today list, Hijri calendar, trackers | Ported line by line to Swift (`AMuslimsDay/Core`). |

## Build

The project file is generated with [XcodeGen](https://github.com/yonaskolb/XcodeGen):

```sh
brew install xcodegen
cd ios && xcodegen generate
open AMuslimsDay.xcodeproj
```

Without a Mac, GitHub Actions builds it on every push to the `ios` branch
(`.github/workflows/ios.yml`) and publishes simulator screenshots to the `ios-screens` branch.

## Content export

```sh
python3 ios/Scripts/gen_content.py . ios/AMuslimsDay/Resources/Content
```
