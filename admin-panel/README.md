# Admin Panel — MCPE / Bedrock Addon (1.26.71.1)

Minecraft Bedrock Edition **1.26.71 (server 1.26.71.1)** icin premium admin konsolu.

## Kurulum
1. `AdminPanel.mcaddon` dosyasini indir ve cift tikla — Minecraft otomatik import eder.
2. Dunya ayarlari → Behavior Pack: **Admin Panel**, Resource Pack: **Admin Panel (Texture)** → aktif et.
3. Creative envanterinde **Ekipman / kilic sekmesinde** "§bADMIN KONSOLU" aracini bul.
4. Eline al ve **sag tikla** — panel acilir.

## Ozet
- 14 bolum, ~230 aksiyon: oyun modu, zaman, hava, zorluk, can/XP, 26 efekt, 25 toggle + 3 sayisal dunya kurali, isinlanma (yuzey tarama dahil), 70 mob summon, 90 bloklu bolge insaasi (5 dolgu modu + replace), 8 kit, spawn yonetimi, dunya bilgisi, 9 guc paketi.
- Item ID: `admin:admin`
- Script API: `@minecraft/server 1.19.0` + `@minecraft/server-ui 1.3.0` (stable track, tum dunya islemleri komut motoru uzerinden)

## Dogrulama
- `node --check` + JSON semantik kontrolu + mock-API calisma zamani test duzeneği: **26/26 PASS**, 38 komut dogru uretildi.
