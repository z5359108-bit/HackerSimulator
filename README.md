# CyberReign: Hacker Simulator

Android için kurgusal hacker simülasyon oyunu. **Kotlin** ile yazılmıştır, tamamen çevrimdışı çalışır.

> Bu oyun tamamen kurgusaldır; hiçbir gerçek sistem, ağ veya cihazla bağlantısı yoktur.

## Özellikler

- **Terminal konsolu**: 30+ komutla gerçek hissiyatlı komut satırı (`scan`, `probe`, `hack`, `download`, `btc`, `shop`, `upgrade`...)
- **Ağ tarayıcı**: 15 farklı güvenlik seviyesinde hedef (kütüphaneden ulusal güvenlik ajansına)
- **Hack motoru**: donanım + yazılım + yeteneklere dayalı başarı şansı, ganimet, heat (iz sürülme) sistemi
- **Heat & baskın**: iz bıraktıkça aranma seviyesi artar, 100'e ulaşırsa polis baskını
- **Hikâye kampanyası**: 8 bölümlük "Koleksiyoncu" hikâyesi + frilans kontratları
- **Ekonomi**: banka, kredi/faiz, meşru işler, gerçek zamanlı BTC fiyat simülasyonu ve grafik
- **Mağaza**: 16 donanım + 12 yazılım (exploit'ler hedef gereksinimlerini belirler)
- **Yetenek ağacı**: 4 dal × 3 düğüm, her biri 5 rütbe (Kriptografi, Ağ, Gizlilik, Sosyal)
- **Mini oyunlar**: HashLok brute-force (mastermind tarzı) ve güvenlik duvarı delme (hafıza dizisi)
- **Başarımlar**: 12 başarım (2'si gizli)
- **Oyun içi olaylar**: rastgele darknet kârları, ihbarcilar, piyasa şokları
- **Kayıt sistemi**: otomatik JSON kayıt + dışa aktar/içe aktar

## Teknik

| | |
|---|---|
| Dil | Kotlin 1.9.24 |
| Min SDK | 24 (Android 7.0) |
| Target/Compile SDK | 34 |
| UI | View tabanlı (Material 3), dikey mod kilitli |
| Derleme | Gradle 8.7, AGP 8.5.2 |
| Bağımlılık | AndroidX + Material (ağ erişimi gerektirmez) |

## Derleme

```bash
./gradlew assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

## Yapı

```
app/src/main/java/com/cyberreign/hackersim/
├── data/          # oyun durumu, kayıt, içerik veritabanı
├── game/          # hack motoru, ekonomi, heat, görevler, yetenekler, tick
├── terminal/      # komut parser'ı ve komutlar
├── ui/            # fragment'lar, adaptörler, BTC grafiği
├── minigames/     # HashLok ve güvenlik duvarı mini oyunları
└── util/          # formatlama ve olay günlüğü
```

## Lisans

Kişisel kullanım için serbesttir.
