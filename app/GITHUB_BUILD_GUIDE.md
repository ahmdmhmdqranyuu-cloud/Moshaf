# دليل بناء APK وAAB عبر GitHub Actions

تم تجهيز ملف سير العمل في `.github/workflows/android-build.yml` لبناء تطبيق **الشيخ الذكي** تلقائياً عند كل `push` أو `pull_request` أو تشغيل يدوي (`workflow_dispatch`).

## المخرجات (Artifacts)

- **smart-sheikh-debug-apk**: نسخة Debug APK جاهزة للاختبار السريع مباشرة.
- **unit-test-reports**: تقارير الاختبارات قبل البناء.
- **smart-sheikh-release-apk-signed**: نسخة Release APK موقّعة (عند ضبط الأسرار).
- **smart-sheikh-release-aab-signed**: حزمة Release AAB موقّعة وجاهزة للرفع إلى Google Play (عند ضبط الأسرار).

> **تنبيه مهم:** أي نسخة غير موقّعة ليست جاهزة للنشر على Google Play، لذلك يتخطى سير العمل بناء Release APK/AAB ويصدر تحذيراً صريحاً عند غياب أسرار التوقيع.

## 1. إنشاء مفتاح التوقيع (Upload Keystore)

تستخدم إعدادات `app/build.gradle.kts` الاسم المستعار **`upload`** (`keyAlias = "upload"`). أنشئ المفتاح على جهازك المحلي بالأمر التالي:

```bash
keytool -genkey -v \
  -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias upload
```

> لا ترفع ملف `my-upload-key.jks` أو كلمات المرور إلى مستودع GitHub أبداً.

## 2. تحويل المفتاح إلى Base64

- **Linux / macOS:**
  ```bash
  base64 -w 0 my-upload-key.jks > keystore.b64
  ```
- **Windows (PowerShell):**
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content keystore.b64
  ```

## 3. إضافة أسرار GitHub Secrets

من داخل المستودع انتقل إلى **Settings → Secrets and variables → Actions → New repository secret** وأضف الأسرار الثلاثة التالية بالضبط:

| اسم السر | القيمة |
| :--- | :--- |
| `KEYSTORE_BASE64` | محتوى ملف `keystore.b64` بالكامل (سطر واحد) |
| `STORE_PASSWORD` | كلمة مرور ملف Keystore |
| `KEY_PASSWORD` | كلمة مرور المفتاح (`upload`) |

## 4. التشغيل وتنزيل الملفات

1. ادفع التغييرات إلى فرع `main` أو افتح تبويب **Actions** وشغّل **Android Build (APK & AAB)** يدوياً.
2. بعد نجاح الخطوات، نزّل ملفات APK وAAB من قسم **Artifacts** أسفل صفحة التشغيل.
3. يُحذف ملف المفتاح المؤقت تلقائياً من خادم البناء في خطوة التنظيف النهائية.
