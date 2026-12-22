# Derleme Ortami Notlari

Bu klasor, sandbox/repo bagimsiz olarak derlemenin bastan kurulabilmesi icin tutulur.

## Araclar
| Arac | Surum | Kaynak |
|---|---|---|
| JDK | 17 (Temurin 17.0.21) | api.adoptium.net |
| Gradle | 8.7 | services.gradle.org |
| AGP | 8.5.2 | google() |
| Kotlin | 1.9.24 | gradlePluginPortal() |
| Android SDK | platform 34 + build-tools 34.0.0 | dl.google.com (elle kurulum) |

## Hizli kurulum (sifirlanmis sandbox icin)
```bash
source dev/bootstrap.sh
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # app/build/outputs/apk/release/app-release.apk (debug imzali)
```
`bootstrap.sh` JDK + SDK + Gradle'i indirir, sandbox proxy'si icin Java relay'i kurar ve
truststore'u olusturur. Her adim idempotent (zaten varsa atlar).

## Bilinen tuzaklar (hepsi yasandi)
1. **sdkmanager authenticated proxy ile calismaz** - SDK zip'leri elle inip dogru dizine tasinmali
   (build-tools zip'inin ici `android-14` diye acilir -> `build-tools/34.0.0` yeniden adlandir).
2. **Sandbox proxy'si auth'suz CONNECT'e 403 doner** - Java once auth'suz dener, bu yuzden
   `127.0.0.1:8888` relay'i Proxy-Authorization'i kendi ekler (loopback-only).
3. **Proxy CA truststore'a tek tek import edilmeli** - `keytool -importcert` bundle'dan sadece
   ilk sertifikayi alir; csplit ile 149 sertifika teker teker eklenir.
4. **`remote.origin.fetch`** - bos repo klonlaninca bu refspec ayarlanmamis olur; fetch/push
   sorunlarinda `git config remote.origin.fetch "+refs/heads/*:refs/remotes/origin/*"` ekle.
5. **.gitignore'da `build/`** - `/build` yazarsan `app/build` haric kalir, 652 artifact commit'e girer.

## Derleme yapisinin denetim durumu (2026-12-22)
- versionCode=1, versionName=1.0.0 (aapt2 badging ile dogrulandi)
- debug: applicationIdSuffix `.debug` (release ile yan yana kurulabilir)
- release: debug anahtariyla imzali -> kurulabilir APK cikar
- lint: abortOnError=false, checkReleaseBuilds=false (lintVital derlemeyi kirmaz)
- CI: .github/workflows/android-build.yml (debug+release, APK artifact)
- Imza dogrulama: `apksigner verify --print-certs app/build/outputs/apk/*/*.apk`
