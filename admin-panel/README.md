# Admin Panel — MCPE / Bedrock Addon (1.26.71.1)

Minecraft Bedrock Edition **1.26.71 (server 1.26.71.1)** için premium admin konsolu.

## Kurulum
1. `AdminPanel.mcaddon` dosyasını indir ve çift tıkla — Minecraft otomatik içe aktarır.
2. Dünya ayarları → Behavior Pack: **Admin Panel**, Resource Pack: **Admin Panel (Doku)** → aktif et.
3. Creative envanterinde **Ekipman / kılıç sekmesinde** "ADMIN KONSOLU" aracını bul.
4. Eline al ve **sağ tıkla** — panel açılır.

## Özet (v1.1)
- 14 bölüm, ~230 aksiyon: oyun modu, zaman, hava, zorluk, can/XP, 26 efekt, 25 toggle + 3 sayısal dünya kuralı, ışınlanma (yüzey tarama dahil), 70 mob summon, 90 bloklu bölge inşaatı (5 dolgu modu + serbest replace), 8 kit, spawn yönetimi, dünya bilgisi, 9 güç paketi.
- Tam Türkçe arayüz (ğ, ş, ı, İ karakterleriyle) ve tek tip premium renk paleti.
- Item ID: `admin:admin`
- Script API: `@minecraft/server 1.19.0` + `@minecraft/server-ui 1.3.0` (stable track, tüm dünya işlemleri komut motoru üzerinden)

## Doğrulama
- `node --check` + JSON semantik kontrolü + mock-API çalışma zamanı test düzeneği: **26/26 PASS**, 38 komut doğru üretildi.
- Zip bütünlüğü: `unzip -t` → hata yok.

## Sürüm Notları
- **v1.1**: Gerçek Türkçe karakterler, harmonize renk paleti (altın ◆ semboller + beyaz isim + gri açıklama), tutarlı ✓Açık/✖Kapalı durum dili, panel başlıkları tek biçime oturtuldu, sürüm 1.1.0.
