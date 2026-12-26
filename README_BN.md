# Amar Puzzle — Android APK ও Google Play Store গাইড

এই ZIP ফাইলের ভেতরে আপনার গেমটির সম্পূর্ণ রেডি Android প্রজেক্ট আছে (**Package ID:** `com.amarpuzzle.game`, **Target SDK:** 35, **Start.io SDK:** 5.5.2 (App ID: 211501446))।

## পদ্ধতি ১: Android Studio ছাড়াই ফ্রি APK ও AAB বানান (GitHub Actions)

1. [github.com](https://github.com) এ একটি নতুন ফ্রি repository তৈরি করুন।
2. এই ZIP ফাইলটি আনজিপ করে ভেতরের সব ফাইল (বিশেষ করে `.github/workflows/build-apk.yml` ফাইলটি সহ) ওই repository তে আপলোড করুন।
3. Repository এর **Actions** ট্যাবে যান এবং **Build Android APK & Play Store AAB** রান করুন।
4. ৩–৪ মিনিট পর **Artifacts** থেকে সরাসরি ডাউনলোড করতে পারবেন:
   - **debug-apk** (সরাসরি ফোনে ইনস্টল করে টেস্ট করার জন্য)
   - **release-apk**
   - **playstore-aab** (Google Play Console এ আপলোড করার জন্য)

### Play Store-এ আপলোড করার জন্য Signed AAB তৈরি (Keystore)
Google Play Store শুধুমাত্র **signed `.aab`** ফাইল গ্রহণ করে।
আপনার কম্পিউটারে `keytool` দিয়ে একটি Upload Keystore তৈরি করুন:
```bash
keytool -genkey -v -keystore release.jks -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
তারপর GitHub Repository → **Settings → Secrets and variables → Actions** এ এই ৪টি Secret যোগ করুন:
- `KEYSTORE_BASE64` (`base64 -w 0 release.jks` এর আউটপুট)
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS` (`upload`)
- `KEY_PASSWORD`

এবার Actions পুনরায় রান করলেই **signed `.aab`** তৈরি হয়ে যাবে!

## পদ্ধতি ২: Android Studio দিয়ে অফলাইন বিল্ড
1. Android Studio চালু করে **Open** এ ক্লিক করে এই ফোল্ডারটি সিলেক্ট করুন।
2. Gradle Sync শেষ হলে **Build → Generate Signed Bundle / APK → Android App Bundle (AAB)** নির্বাচন করুন।
3. নতুন Keystore বানিয়ে Build শেষ করলেই Play Store-এর জন্য রেডি `.aab` পেয়ে যাবেন।

## Play Store-এ আপলোড করার আগে আবশ্যক ফাইলসমূহ (`play-store-assets/`)
- `icon-512x512.png` — Play Store অ্যাপ আইকন
- `feature-graphic-1024x500.png` — Play Store ফিচার গ্রাফিক
- `privacy-policy.html` — এটি যেকোনো ফ্রি হোস্টিং (GitHub Pages / Netlify / Google Sites) এ আপলোড করে তার লিংক Play Console এ দিন।
- `app-ads.txt` — Start.io ভেরিফিকেশনের জন্য আপনার ডোমেইনের রুট ফোল্ডারে রাখুন (Publisher ID: `199579480`)।

## Data Safety তথ্য (Play Console)
Start.io বিজ্ঞাপন চালু থাকলে Play Console-এর **Data safety** ফর্মে উল্লেখ করুন:
- Approximate location (Ads)
- Device or other IDs (Advertising ID — Ads & Fraud Prevention)
- App interactions (Analytics / Ads)
