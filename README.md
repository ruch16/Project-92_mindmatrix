# Kaushalya-Karnataka 🛠️

> A government-aligned initiative to digitize blue-collar worker portfolios — empowering local artisans with a professional digital identity and AI-driven tools.

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.x-7F52FF?logo=kotlin)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-BOM%202024.x-4285F4?logo=android)
![JVM](https://img.shields.io/badge/JVM-21-007396?logo=openjdk)
![Material 3](https://img.shields.io/badge/Material%203-Design-6750A4)
![Local First](https://img.shields.io/badge/Data-Local--First-green)

---

## ✨ Features

| Feature | Description |
|---|---|
| 🔐 **Dual Entry** | Separate login flows for Workers and Customers |
| 🌓 **Dark / Light Mode** | System-aware with manual toggle |
| 🇮🇳 **Kannada / English Toggle** | Full bilingual UI support |
| 🗄️ **Room Database** | Local-first persistence (no Firebase) |
| 🤖 **Gemini AI** | Cleans voice-to-text, generates service descriptions & pricing |
| 📸 **10-Photo Portfolio Grid** | Scrollable image gallery from local URIs |
| 🎙️ **Kannada Voice Input** | Android SpeechRecognizer for Kannada audio |
| 📱 **QR Code Engine** | Auto-generates per-worker QR; internal scanner opens local profile |
| 💾 **Backup & Export** | Exports Room `.db` + images → ZIP for manual Google Drive backup |
| 🃏 **Editable Service Cards** | Workers add services with AI-assisted descriptions |
| ⭐ **Reviews System** | Customer reviews stored locally per worker |

---

## 🏗️ Architecture

```
app/src/main/java/com/kaushalya/karnataka/
├── data/
│   ├── db/
│   │   ├── AppDatabase.kt          # Room database singleton
│   │   ├── Converters.kt           # TypeConverters for lists/dates
│   │   ├── entity/
│   │   │   ├── Worker.kt
│   │   │   ├── ServiceCard.kt
│   │   │   └── Review.kt
│   │   └── dao/
│   │       ├── WorkerDao.kt
│   │       ├── ServiceCardDao.kt
│   │       └── ReviewDao.kt
│   └── repository/
│       └── WorkerRepository.kt
├── ai/
│   ├── GeminiService.kt            # Retrofit/Ktor Gemini API client
│   └── GeminiViewModel.kt          # StateFlow-driven AI ViewModel
├── util/
│   ├── QrCodeEngine.kt             # ZXing QR generation & scanning
│   ├── BackupManager.kt            # ZIP export of DB + images
│   └── VoiceInputManager.kt        # SpeechRecognizer wrapper
├── ui/
│   ├── theme/
│   │   ├── Theme.kt
│   │   ├── Color.kt
│   │   └── Type.kt
│   ├── screen/
│   │   ├── LandingScreen.kt        # Dual-entry + language/theme toggle
│   │   ├── WorkerProfileScreen.kt  # Portfolio grid + service cards
│   │   └── AddServiceScreen.kt     # Voice input + AI assist
│   └── component/
│       ├── ServiceCardItem.kt
│       ├── PhotoGridSection.kt
│       └── QrBottomSheet.kt
└── MainActivity.kt
```

---

## 🚀 Setup & Build

### Prerequisites
- Android Studio Hedgehog (2023.1.1) or later
- JDK 21
- Android SDK 34+
- A **Gemini API Key** from [Google AI Studio](https://aistudio.google.com/)

### Clone & Configure

```bash
git clone https://github.com/your-org/kaushalya-karnataka.git
cd kaushalya-karnataka
```

Create `local.properties` in the project root (never commit this file):

```properties
sdk.dir=/path/to/your/Android/Sdk
GEMINI_API_KEY=your_gemini_api_key_here
```

### Build

```bash
./gradlew assembleDebug
```

---

## 🔑 Permissions Required

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
<uses-permission android:name="android.permission.CAMERA" />
<uses-permission android:name="android.permission.READ_MEDIA_IMAGES" />
<uses-permission android:name="android.permission.WRITE_EXTERNAL_STORAGE"
    android:maxSdkVersion="29" />
<uses-permission android:name="android.permission.INTERNET" />
```

---

## 📦 Key Dependencies

| Library | Purpose |
|---|---|
| `room` 2.6.x | Local-first database |
| `compose-bom` 2024.x | All Compose UI |
| `material3` | M3 theming |
| `zxing-android-embedded` | QR generation & scanning |
| `generativeai` (Google) | Gemini API integration |
| `coil-compose` | Async image loading |
| `hilt-android` | Dependency injection |
| `kotlinx-coroutines` | Async flows |

---

## 🗺️ Roadmap

- [ ] Customer-facing discovery map (worker search by trade + location)
- [ ] OTP-based phone auth (no Firebase — custom SMS gateway)
- [ ] Offline-first sync with government portal API
- [ ] Aadhaar-linked worker verification badge
- [ ] PDF portfolio export

---

## 📄 License

Apache 2.0 — see [LICENSE](LICENSE)
