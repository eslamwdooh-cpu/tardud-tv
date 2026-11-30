# تردد — Tardud TV

تطبيق تلفزيون (Android TV) مبنية native بالكامل بـ Java على إطارات أندرويد نفسها، بدون WebView، ونسخة كمبيوتر من نفس كود الواجهة.

**نسخة تجريبية 0.1:** البيانات تجريبية، مفيش اتصال بسيرفر اشتراك ولا تشغيل فيديو حقيقي.

## الكود

الكود كامل في `Tardud-TV-source.zip` المرفق في صفحة الإصدارات. فك الضغط واقرا `README.md` اللي جواه للبناء والتشغيل.

```
tardud-tv/
├── src/com/tardud/tv/     كود التطبيق المشترك (Data, Nav, Ui, Renderer, AndroidRenderer, MainActivity)
├── pc/com/tardud/tv/      نسخة الكمبيوتر (Swing) من نفس الـ Ui
├── res/                   الموارد (strings, styles)
├── assets/                بيانات تجريبية + 42 بوستر + خط IBM Plex Sans Arabic
├── tools/                 سكربتات تجهيز البيانات والأيقونة
├── build.sh               بناء APK بـ aapt2 → javac → d8 → zipalign → apksigner
└── AndroidManifest.xml
```

## التحميل

من صفحة الإصدارات: https://github.com/eslamwdooh-cpu/tardud-tv/releases

- `Tardud-TV-v0.1.apk` — تطبيق التلفزيون (يتنزّل بـ Downloader أو يتسطّب من فلاشة)
- `tardud-pc.jar` — نسخة الكمبيوتر (محتاجة Java 17+)
- `tardud-pc-win64.zip` — نفسها مع Java مدمج لويندوز

## البناء

المطلوب: JDK 17، Android SDK build-tools 34.0.0، platform android-34.

```bash
./build.sh    # الناتج: build/tardud-tv.apk
```

## الخط

التطبيق بيستخدم **IBM Plex Sans Arabic** (Regular + SemiBold) — نفس خط النموذج الأصلي — مرفق في `assets/fonts/` ومحمّل من الأصول على أندرويد ومن الـ jar على الكمبيوتر. مفيش اعتماد على خط النظام.
