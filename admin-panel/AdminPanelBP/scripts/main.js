// ============================================================
//  ADMIN PANEL v1.1  —  Minecraft Bedrock 1.26.71.1
//  Sağ tıkla açılan premium yönetim konsolu
//  Uyumlu: @minecraft/server 1.19.0 + @minecraft/server-ui 1.3.0
// ============================================================
import { world, system } from "@minecraft/server";
import { ActionFormData, ModalFormData, MessageFormData, FormCancelationReason } from "@minecraft/server-ui";

const ITEM_ID = "admin:admin";
const P = "§8[§b§lADMIN§8]§r ";
const DIV = "§8§m                    §r";

const state = {
  pos1: new Map(),
  pos2: new Map(),
  lastBlock: new Map(),
  lastMobList: { list: null, page: 0 }
};

// ============================ YARDIMCILAR ============================
function send(p, m) { try { p.sendMessage(m); } catch (e) { } }
function ok(p, m) {
  send(p, P + "§a" + m);
  try { p.onScreenDisplay.setActionBar("§a✔ " + m); } catch (e) { }
}
function err(p, m) { send(p, P + "§c✖ " + m); }
function cmd(p, c) {
  try { p.runCommand(c); return true; } catch (e) { err(p, "Komut çalıştırılamadı: " + c); return false; }
}
function showForm(p, form, cb) {
  form.show(p).then(r => {
    if (r.cancelationReason === FormCancelationReason.UserBusy) {
      system.runTimeout(() => showForm(p, form, cb), 10);
      return;
    }
    if (r.cancelationReason === FormCancelationReason.UserClosed) return;
    try { if (cb) cb(r); } catch (e) { err(p, "Panel hatası: " + e); }
  }).catch(() => { });
}
function reopen(fn) { system.runTimeout(() => { try { fn(); } catch (e) { } }, 10); }
function loc(p) { const l = p.location; return { x: Math.floor(l.x), y: Math.floor(l.y), z: Math.floor(l.z) }; }
function fnum(n) { return (Math.round(n * 10) / 10).toString(); }
function fmtCoords(l) { return "§bX §f" + fnum(l.x) + "  §bY §f" + fnum(l.y) + "  §bZ §f" + fnum(l.z); }
function safeId(s) { return /^[a-z0-9_]+(:[a-z0-9_]+)?$/.test(s); }
function normId(s) { return s.indexOf(":") === -1 ? "minecraft:" + s : s; }
function dimName(d) {
  const id = (d && d.id) || "";
  if (id.indexOf("nether") !== -1) return "§cNether";
  if (id.indexOf("the_end") !== -1) return "§dEnd";
  return "§aOverworld";
}
function onOff(v) { return v ? "§a✔ Açık" : "§c✖ Kapalı"; }

// ============================ OYUN KURALLARI ============================
const GR_TOGGLES = [
  ["keepInventory", false, "Ölünce eşyalar korunur"],
  ["doDaylightCycle", true, "Gün-gece döngüsü"],
  ["doWeatherCycle", true, "Hava döngüsü"],
  ["doFireTick", true, "Ateş yayılması"],
  ["doMobSpawning", true, "Yaratık doğuşu"],
  ["doMobLoot", true, "Yaratık ganimeti"],
  ["doTileDrops", true, "Blok ganimeti"],
  ["doEntityDrops", true, "Varlık ganimeti"],
  ["mobGriefing", true, "Yaratık hasarı (creeper vb.)"],
  ["naturalRegeneration", true, "Doğal can yenilenmesi"],
  ["fallDamage", true, "Düşme hasarı"],
  ["fireDamage", true, "Ateş hasarı"],
  ["drowningDamage", true, "Boğulma hasarı"],
  ["freezeDamage", true, "Donma hasarı"],
  ["pvp", true, "Oyuncu savaşı (PvP)"],
  ["doInsomnia", true, "Phantom doğuşu"],
  ["doImmediateRespawn", false, "Anında yeniden doğma"],
  ["showCoordinates", false, "Koordinatları göster"],
  ["showDeathMessages", true, "Ölüm mesajları"],
  ["sendCommandFeedback", true, "Komut geri bildirimi"],
  ["commandBlockOutput", true, "Komut bloğu çıktısı"],
  ["tntExplodes", true, "TNT patlar"],
  ["doLimitedCrafting", false, "Sadece tariflerle üretim"],
  ["respawnBlocksExplode", true, "Yatak/respawn patlaması"],
  ["locatorBar", true, "Konum çubuğu (26.x)"]
];
const GR_DEFAULTS = {};
for (const g of GR_TOGGLES) GR_DEFAULTS[g[0]] = g[1];
const GR_NUMS = [
  ["randomTickSpeed", "1", "Bitki/büyüme hızı"],
  ["spawnRadius", "10", "Doğma yarıçapı"],
  ["maxCommandChainLength", "65536", "Komut zinciri limiti"]
];
for (const g of GR_NUMS) GR_DEFAULTS[g[0]] = g[1];

function grGet(key) {
  try {
    const v = world.getDynamicProperty("agr:" + key);
    if (typeof v === "boolean" || typeof v === "number") return v;
  } catch (e) { }
  return GR_DEFAULTS[key];
}
function grSet(key, val) { try { world.setDynamicProperty("agr:" + key, val); } catch (e) { } }
function grToggle(p, key) {
  const v = !grGet(key);
  if (cmd(p, "gamerule " + key + " " + v)) { grSet(key, v); ok(p, key + " = " + (v ? "§aAçık" : "§cKapalı")); }
}

// ============================ VERİ LİSTELERİ ============================
const BLOCKS = [
  "stone", "cobblestone", "mossy_cobblestone", "stone_bricks", "smooth_stone",
  "dirt", "grass_block", "coarse_dirt", "podzol", "gravel", "clay",
  "sand", "red_sand", "sandstone", "mud", "moss_block",
  "snow_block", "ice", "packed_ice", "blue_ice",
  "obsidian", "crying_obsidian", "deepslate", "cobbled_deepslate",
  "blackstone", "polished_blackstone", "andesite", "granite", "diorite",
  "calcite", "tuff", "netherrack", "soul_sand", "soul_soil",
  "end_stone", "end_stone_bricks", "purpur_block", "quartz_block",
  "glass", "glowstone", "sea_lantern", "bricks", "bookshelf",
  "crafting_table", "furnace", "sponge", "tnt",
  "oak_planks", "spruce_planks", "birch_planks", "jungle_planks",
  "acacia_planks", "dark_oak_planks", "mangrove_planks", "cherry_planks",
  "bamboo_planks", "crimson_planks", "warped_planks",
  "oak_log", "spruce_log", "birch_log",
  "iron_block", "gold_block", "diamond_block", "emerald_block",
  "redstone_block", "coal_block", "lapis_block", "copper_block",
  "amethyst_block", "netherite_block",
  "white_wool", "red_wool", "yellow_wool", "green_wool", "blue_wool", "black_wool",
  "white_concrete", "red_concrete", "yellow_concrete", "green_concrete",
  "blue_concrete", "black_concrete",
  "prismarine", "dark_prismarine", "slime_block", "honey_block",
  "hay_block", "pumpkin", "melon"
];

const MOBS_HOSTILE = [
  ["zombie", "Zombi"], ["husk", "Husk (çürümuş zombi)"], ["drowned", "Boğulmuş"],
  ["zombie_villager", "Zombi Köylüsü"], ["skeleton", "İskelet"], ["stray", "Stray"],
  ["bogged", "Bogged (zehirli)"], ["wither_skeleton", "Wither İskeleti"],
  ["creeper", "Creeper"], ["spider", "Örümcek"], ["cave_spider", "Mağara Örümceği"],
  ["silverfish", "Gümürdü"], ["enderman", "Enderman"], ["endermite", "Endermite"],
  ["slime", "Slime"], ["magma_cube", "Magma Kübü"], ["phantom", "Phantom"],
  ["blaze", "Blaze"], ["ghast", "Ghast"], ["witch", "Cadı"],
  ["pillager", "Yağmacı"], ["vindicator", "İntikamcı"], ["evoker", "Çağırıcı"], ["vex", "Vex"]
];
const MOBS_BOSS = [
  ["ravager", "Ravager"], ["hoglin", "Hoglin"], ["zoglin", "Zoglin"],
  ["piglin_brute", "Piglin Zorbası"], ["warden", "Warden (karanlık gözcü)"],
  ["wither", "Wither (BOSS)"], ["ender_dragon", "Ejderha (BOSS)"],
  ["shulker", "Shulker"], ["guardian", "Bekçi"], ["elder_guardian", "Yaşlı Bekçi"],
  ["breeze", "Breeze"], ["creaking", "Creaking"]
];
const MOBS_PASSIVE = [
  ["villager", "Köylü"], ["iron_golem", "Demir Golem"], ["snow_golem", "Kardan Golem"],
  ["cow", "İnek"], ["mooshroom", "Mantar İneği"], ["pig", "Domuz"],
  ["sheep", "Koyun"], ["chicken", "Tavuk"], ["rabbit", "Tavşan"],
  ["horse", "At"], ["donkey", "Eşek"], ["llama", "Lama"],
  ["wolf", "Kurt"], ["cat", "Kedi"], ["ocelot", "Oselot"],
  ["fox", "Tilki"], ["panda", "Panda"], ["polar_bear", "Kutup Ayısı"],
  ["bee", "Arı"], ["dolphin", "Yunus"], ["turtle", "Kaplumbağa"],
  ["squid", "Kalamar"], ["glow_squid", "Işıltı Kalamarı"], ["axolotl", "Aksolotl"]
];
const MOBS_PASSIVE2 = [
  ["frog", "Kurbağa"], ["allay", "Allay"], ["camel", "Deve"],
  ["sniffer", "Sniffer"], ["armadillo", "Armadillo"], ["goat", "Keçi"],
  ["parrot", "Papağan"], ["bat", "Yarasa"], ["strider", "Strider"],
  ["happy_ghast", "Mutlu Ghast"]
];

const EFFECTS = [
  ["speed", "Hız"], ["haste", "Aciliyet (hızlı kazma)"], ["strength", "Güç"],
  ["jump_boost", "Zıplama"], ["regeneration", "Yenilenme"], ["resistance", "Direnç"],
  ["fire_resistance", "Ateş Direnci"], ["water_breathing", "Su Nefesi"],
  ["invisibility", "Görünmezlik"], ["night_vision", "Gece Görüşü"],
  ["health_boost", "Can Artışı"], ["absorption", "Absorpsiyon Kalkanı"],
  ["saturation", "Doygunluk"], ["glowing", "Parlama"],
  ["levitation", "Yerçekimsizlik"], ["slow_falling", "Yavaş Düşüş"],
  ["conduit_power", "Güç Kaynağı"], ["dolphins_grace", "Yunus Zarafeti"],
  ["hero_of_the_village", "Köy Kahramanı"], ["wind_charged", "Rüzgar Yüklü"],
  ["weaving", "Dokuma"], ["oozing", "Slime Sızması"], ["infested", "Sineklenme"],
  ["trial_omen", "Deneme Kehaneti"], ["raid_omen", "Baskın Kehaneti"],
  ["bad_omen", "Kötü Kehanet"]
];

const TIME_PRESETS = [
  ["sunrise", "Gün doğumu"], ["day", "Sabah (gün başı)"], ["noon", "Öğle"],
  ["afternoon", "İkindi"], ["sunset", "Gün batımı"], ["night", "Gece"], ["midnight", "Yarı gece"]
];

// ============================ ANA MENÜ ============================
function mainMenu(p) {
  const l = loc(p);
  const f = new ActionFormData()
    .title("§l§bADMIN PANEL")
    .body(DIV + "\n§7Operatör: §f" + p.name + "\n§7Konum: " + fmtCoords(l) + "\n§7Boyut: " + dimName(p.dimension) + "\n" + DIV);
  const items = [
    ["§e◆ §fOyun Modu", "§7mod değiştir"],
    ["§e◆ §fZaman", "§7saat kontrolü"],
    ["§e◆ §fHava", "§7iklim kontrolü"],
    ["§e◆ §fZorluk", "§7seviye"],
    ["§e◆ §fCan & Yemek", "§7can, doygunluk, XP"],
    ["§e◆ §fEtkiler", "§726 iksir gücü"],
    ["§e◆ §fDünya Kuralları", "§728 ayar"],
    ["§e◆ §fIşınlanma", "§7konum sihri"],
    ["§e◆ §fYaratıklar", "§7temizle / doğur"],
    ["§e◆ §fİnşaat", "§7bölge düzenleme"],
    ["§e◆ §fKitler", "§7hazır donanım"],
    ["§e◆ §fSpawn", "§7doğma noktası"],
    ["§e◆ §fBilgi", "§7dünya durumu"],
    ["§e◆ §fEkstra", "§7özel güç paketleri"],
    ["§8✕  Kapat"]
  ];
  for (const it of items) f.button(it[0] + " §8— " + it[1]);
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= 14) return;
    switch (r.selection) {
      case 0: gamemodePanel(p); break;
      case 1: timePanel(p); break;
      case 2: weatherPanel(p); break;
      case 3: difficultyPanel(p); break;
      case 4: healthPanel(p); break;
      case 5: effectsPanel(p, 0); break;
      case 6: gamerulesPanel(p, 0); break;
      case 7: teleportPanel(p); break;
      case 8: mobsPanel(p); break;
      case 9: buildPanel(p); break;
      case 10: kitsPanel(p); break;
      case 11: spawnPanel(p); break;
      case 12: infoPanel(p); break;
      case 13: extraPanel(p); break;
    }
  });
}

// ============================ OYUN MODU ============================
function gamemodePanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Oyun Modu")
    .body(DIV + "\n§7Aktif modu seç. §8(Spectator'dan çıkmak için başka mod seç)\n" + DIV)
    .button("§a✔ §fSurvival §8— hayatta kalma")
    .button("§b✔ §fCreative §8— yaratıcı (uçuş)")
    .button("§6✔ §fAdventure §8— macera (blok kırılamaz)")
    .button("§d✔ §fSpectator §8— hayalet (duvarlardan geç)")
    .button("§8«  Geri");
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= 4) { mainMenu(p); return; }
    const modes = ["survival", "creative", "adventure", "spectator"];
    const names = ["Survival", "Creative", "Adventure", "Spectator"];
    if (cmd(p, "gamemode " + modes[r.selection] + " @s")) ok(p, "Oyun modu: " + names[r.selection]);
    reopen(() => gamemodePanel(p));
  });
}

// ============================ ZAMAN ============================
function timePanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Zaman")
    .body(DIV + "\n§7Gün-gece döngüsünü yönet.\n" + DIV);
  for (const t of TIME_PRESETS) f.button("§e◆ §f" + t[1]);
  f.button("§d◆ §fÖzel zaman gir §8— 0 ile 24000 arası")
    .button("§bGün döngüsü: " + onOff(grGet("doDaylightCycle")))
    .button("§gSürekli gündüz aç / kapa")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 10) { mainMenu(p); return; }
    if (s < 7) {
      if (cmd(p, "time set " + TIME_PRESETS[s][0])) ok(p, "Zaman: " + TIME_PRESETS[s][1]);
    } else if (s === 7) {
      timeCustom(p);
    } else if (s === 8) {
      grToggle(p, "doDaylightCycle");
    } else if (s === 9) {
      if (cmd(p, "daylock true")) ok(p, "Sürekli gündüz Açık");
    }
    if (s !== 7) reopen(() => timePanel(p));
  });
}

function timeCustom(p) {
  const f = new ModalFormData().title("Özel Zaman");
  f.textField("Zaman değeri (tick)\n§70 = gün doğumu  •  6000 = öğle  •  12000 = akşam  •  18000 = gece", "6000");
  showForm(p, f, r => {
    if (!r.formValues) { timePanel(p); return; }
    const v = parseInt(String(r.formValues[0]));
    if (isNaN(v) || v < 0 || v > 24000) { err(p, "Geçersiz zaman (0-24000 olmalı)"); timePanel(p); return; }
    if (cmd(p, "time set " + v)) ok(p, "Zaman ayarlandı: " + v);
    reopen(() => timePanel(p));
  });
}

// ============================ HAVA ============================
function weatherPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Hava")
    .body(DIV + "\n§7İklimi yönet. §8(Döngü kapalıyken hava sonsuza kadar sabit kalır)\n" + DIV)
    .button("§e☀ §fAçık Hava §8— güneş")
    .button("§9☂ §fYağmur §8— yağışlı")
    .button("§4⚡ §fFırtına §8— yıldırım + yağmur")
    .button("§bHava döngüsü: " + onOff(grGet("doWeatherCycle")))
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 4) { mainMenu(p); return; }
    if (s === 0) { if (cmd(p, "weather clear")) ok(p, "Hava açıldı"); }
    else if (s === 1) { if (cmd(p, "weather rain")) ok(p, "Yağmur başladı"); }
    else if (s === 2) { if (cmd(p, "weather thunder")) ok(p, "Fırtına başladı"); }
    else if (s === 3) grToggle(p, "doWeatherCycle");
    reopen(() => weatherPanel(p));
  });
}

// ============================ ZORLUK ============================
function difficultyPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Zorluk")
    .body(DIV + "\n§7Dünya zorluk seviyesi.\n" + DIV)
    .button("§a✔ §fPeaceful §8— düşmansız, can yenilenir")
    .button("§e✔ §fEasy §8— kolay")
    .button("§6✔ §fNormal §8— normal")
    .button("§4✔ §fHard §8— zor (açlık öldürür)")
    .button("§8«  Geri");
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= 4) { mainMenu(p); return; }
    const d = ["peaceful", "easy", "normal", "hard"][r.selection];
    if (cmd(p, "difficulty " + d)) ok(p, "Zorluk: " + d.toUpperCase());
    reopen(() => difficultyPanel(p));
  });
}

// ============================ CAN & YEMEK ============================
function healthPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Can & Yemek")
    .body(DIV + "\n§7Can, doygunluk ve XP kontrolü.\n" + DIV)
    .button("§c❤ §fTam Can §8— anında doldur")
    .button("§4❤ §f+10 Ekstra Kalp §8— kalıcı")
    .button("§6❤ §f+5 Ekstra Kalp")
    .button("§b🍗 §fTam Doygunluk §8— açlığı doldur")
    .button("§a✚ §fHızlı Yenilenme Paketi §8— regen + doygunluk")
    .button("§e★ §f+30 Seviye XP")
    .button("§e★ §f+1000 XP Puanı")
    .button("§fDoğal yenilenme: " + onOff(grGet("naturalRegeneration")) + " §8(değiştir)")
    .button("§fÖlümde eşya koruma: " + onOff(grGet("keepInventory")) + " §8(değiştir)")
    .button("§fAnında doğma: " + onOff(grGet("doImmediateRespawn")) + " §8(değiştir)")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 10) { mainMenu(p); return; }
    if (s === 0) { if (cmd(p, "effect @s instant_health 1 20 true")) ok(p, "Can dolduruldu"); }
    else if (s === 1) { if (cmd(p, "effect @s health_boost 999999 4 true")) ok(p, "+10 kalp eklendi"); }
    else if (s === 2) { if (cmd(p, "effect @s health_boost 999999 2 true")) ok(p, "+5 kalp eklendi"); }
    else if (s === 3) { if (cmd(p, "effect @s saturation 1 20 true")) ok(p, "Doygunluk dolduruldu"); }
    else if (s === 4) {
      cmd(p, "effect @s regeneration 30 2 true");
      cmd(p, "effect @s saturation 5 5 true");
      ok(p, "Yenilenme paketi uygulandı");
    }
    else if (s === 5) { if (cmd(p, "xp 30L @s")) ok(p, "+30 seviye"); }
    else if (s === 6) { if (cmd(p, "xp 1000 @s")) ok(p, "+1000 XP"); }
    else if (s === 7) grToggle(p, "naturalRegeneration");
    else if (s === 8) grToggle(p, "keepInventory");
    else if (s === 9) grToggle(p, "doImmediateRespawn");
    reopen(() => healthPanel(p));
  });
}

// ============================ ETKİLER ============================
function effectsPanel(p, page) {
  const perPage = 13;
  const pages = Math.ceil(EFFECTS.length / perPage);
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Etkiler (" + (page + 1) + "/" + pages + ")")
    .body(DIV + "\n§7Efekt seç §8→ §7seviye ve süre ayarla.\n" + DIV);
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, EFFECTS.length); i++) {
    f.button("§d✦ §f" + EFFECTS[i][1]);
  }
  f.button("§c✖ TÜM ETKİLERİ TEMİZLE");
  if (page + 1 < pages) f.button("§8»  Sonraki sayfa");
  f.button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    const n = Math.min(start + perPage, EFFECTS.length) - start;
    if (s === undefined || s >= n + 2) { mainMenu(p); return; }
    if (s === n) { if (cmd(p, "effect @s clear")) ok(p, "Tüm etkiler temizlendi"); reopen(() => effectsPanel(p, page)); return; }
    if (s === n + 1) { if (page + 1 < pages) effectsPanel(p, page + 1); else mainMenu(p); return; }
    effectConfig(p, EFFECTS[start + s]);
  });
}

function effectConfig(p, eff) {
  const f = new ModalFormData().title("Etki: " + eff[1]);
  f.dropdown("Seviye", ["I (normal)", "II (x2)", "III (x3)", "IV (x4)", "V (x5)"], 0);
  f.dropdown("Süre", ["30 saniye", "2 dakika", "10 dakika", "30 dakika", "5 saat (uzun)"], 2);
  f.toggle("Parçacıkları gizle", true);
  showForm(p, f, r => {
    if (!r.formValues) { effectsPanel(p, 0); return; }
    const amp = Number(r.formValues[0]) || 0;
    const durs = [30, 120, 600, 1800, 18000];
    const dur = durs[Number(r.formValues[1])] || 600;
    const hide = r.formValues[2] === true;
    if (cmd(p, "effect @s " + eff[0] + " " + dur + " " + amp + " " + hide)) {
      ok(p, eff[1] + " uygulandı (" + dur + " sn, seviye " + (amp + 1) + ")");
    }
    reopen(() => effectsPanel(p, 0));
  });
}

// ============================ DÜNYA KURALLARI ============================
function gamerulesPanel(p, page) {
  const perPage = 13;
  const pages = Math.ceil(GR_TOGGLES.length / perPage);
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Kurallar (" + (page + 1) + "/" + pages + ")")
    .body(DIV + "\n§7Tıkla §8→ §7değiştir. Durum başlıkta görünür.\n" + DIV);
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, GR_TOGGLES.length); i++) {
    const g = GR_TOGGLES[i];
    f.button("§f" + g[0] + "  " + onOff(grGet(g[0])) + "\n§8" + g[2]);
  }
  f.button("§6⚙ SAYISAL AYARLAR §8(randomTickSpeed vb.)");
  if (page + 1 < pages) f.button("§8»  Sonraki sayfa");
  else f.button("§c✖ TÜM KURALLARI SIFIRLA");
  f.button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    const n = Math.min(start + perPage, GR_TOGGLES.length) - start;
    if (s === undefined || s >= n + 3) { mainMenu(p); return; }
    if (s < n) { grToggle(p, GR_TOGGLES[start + s][0]); gamerulesPanel(p, page); return; }
    if (s === n) { grNumericMenu(p); return; }
    if (s === n + 1) { if (page + 1 < pages) gamerulesPanel(p, page + 1); else grResetConfirm(p); return; }
    mainMenu(p);
  });
}

function grNumericMenu(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Sayısal Kurallar")
    .body(DIV + "\n§7Sayısal değer gerektiren kurallar.\n" + DIV)
    .button("§e⚙ Bitki hızı §7randomTickSpeed §8= §f" + grGet("randomTickSpeed"))
    .button("§e⚙ Doğma yarıçapı §7spawnRadius §8= §f" + grGet("spawnRadius"))
    .button("§e⚙ Komut limiti §7maxCommandChainLength §8= §f" + grGet("maxCommandChainLength"))
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 3) { gamerulesPanel(p, 0); return; }
    grNumericInput(p, GR_NUMS[s]);
  });
}

function grNumericInput(p, rule) {
  const f = new ModalFormData().title(rule[0]);
  f.textField(rule[2] + "\n§7Yeni değer:", String(rule[1]));
  showForm(p, f, r => {
    if (!r.formValues) { grNumericMenu(p); return; }
    const v = parseInt(String(r.formValues[0]));
    if (isNaN(v) || v < 0) { err(p, "Geçersiz sayı"); grNumericMenu(p); return; }
    if (cmd(p, "gamerule " + rule[0] + " " + v)) { grSet(rule[0], v); ok(p, rule[0] + " = " + v); }
    reopen(() => grNumericMenu(p));
  });
}

function grResetConfirm(p) {
  const f = new MessageFormData()
    .title("§c§lTÜM KURALLAR SIFIRLANIYOR")
    .body("§fBütün oyun kuralları vanilla varsayılanlarına döndürülecek.\n§7Emin misin?")
    .button1("§7Vazgeç")
    .button2("§a✔ Evet, sıfırla");
  showForm(p, f, r => {
    if (r.selection !== 1) { mainMenu(p); return; }
    let n = 0;
    for (const g of GR_TOGGLES) { if (cmd(p, "gamerule " + g[0] + " " + g[1])) { grSet(g[0], g[1]); n++; } }
    for (const g of GR_NUMS) { if (cmd(p, "gamerule " + g[0] + " " + g[1])) { grSet(g[0], g[1]); n++; } }
    ok(p, n + " kural varsayılana döndürüldü");
  });
}

// ============================ IŞINLANMA ============================
function teleportPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Işınlanma")
    .body(DIV + "\n§7Mevcut konum: " + fmtCoords(loc(p)) + "\n" + DIV)
    .button("§a⌂ §fDünya Spawn'ına Git")
    .button("§e▲ §fYüzeye Çık §8— üstündeki en yakın zemin")
    .button("§b▲ §f+64 Yukarı")
    .button("§b▲ §f+16 Yukarı")
    .button("§9▼ §f-64 Aşağı")
    .button("§9▼ §f-16 Aşağı")
    .button("§d➤ §fÖnüme 100 Blok")
    .button("§d➤ §fÖnüme 1000 Blok")
    .button("§f⌨ Koordinat Gir")
    .button("§c➤ §fEn Yakın Oyuncuya Git")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 10) { mainMenu(p); return; }
    const l = p.location;
    const base = { x: Math.floor(l.x), y: Math.floor(l.y), z: Math.floor(l.z) };
    if (s === 0) {
      let ws = null;
      try { ws = world.getDefaultSpawnLocation(); } catch (e) { }
      if (ws && typeof ws.x === "number") {
        if (cmd(p, "tp @s " + Math.floor(ws.x) + " " + Math.floor(ws.y) + " " + Math.floor(ws.z))) ok(p, "Dünya spawn'ına ışınlandın");
      } else err(p, "Spawn konumu okunamadı");
    } else if (s === 1) {
      surfaceTeleport(p);
    } else if (s === 2) { if (cmd(p, "tp @s " + base.x + " " + (base.y + 64) + " " + base.z)) ok(p, "+64 yukarı"); }
    else if (s === 3) { if (cmd(p, "tp @s " + base.x + " " + (base.y + 16) + " " + base.z)) ok(p, "+16 yukarı"); }
    else if (s === 4) { if (cmd(p, "tp @s " + base.x + " " + (base.y - 64) + " " + base.z)) ok(p, "-64 aşağı"); }
    else if (s === 5) { if (cmd(p, "tp @s " + base.x + " " + (base.y - 16) + " " + base.z)) ok(p, "-16 aşağı"); }
    else if (s === 6 || s === 7) {
      const dist = s === 6 ? 100 : 1000;
      let d = { x: 0, y: 0, z: 1 };
      try { d = p.getViewDirection(); } catch (e) { }
      const tx = Math.floor(l.x + d.x * dist);
      const tz = Math.floor(l.z + d.z * dist);
      if (cmd(p, "tp @s " + tx + " " + Math.floor(l.y) + " " + tz)) ok(p, dist + " blok önüne ışınlandın");
    } else if (s === 8) {
      tpCoordInput(p);
    } else if (s === 9) {
      let best = null, bd = Infinity;
      try {
        for (const o of p.dimension.getPlayers()) {
          if (o.id === p.id) continue;
          const dd = (o.location.x - l.x) ** 2 + (o.location.y - l.y) ** 2 + (o.location.z - l.z) ** 2;
          if (dd < bd) { bd = dd; best = o; }
        }
      } catch (e) { }
      if (best) { if (cmd(p, "tp @s " + Math.floor(best.location.x) + " " + Math.floor(best.location.y) + " " + Math.floor(best.location.z))) ok(p, best.name + " yanına ışınlandın"); }
      else err(p, "Başka oyuncu yok");
    }
    if (s !== 8) reopen(() => teleportPanel(p));
  });
}

function tpCoordInput(p) {
  const l = loc(p);
  const f = new ModalFormData().title("Koordinata Işınlan");
  f.textField("§bX", String(l.x));
  f.textField("§bY", String(l.y));
  f.textField("§bZ", String(l.z));
  showForm(p, f, r => {
    if (!r.formValues) { teleportPanel(p); return; }
    const x = parseFloat(String(r.formValues[0]));
    const y = parseFloat(String(r.formValues[1]));
    const z = parseFloat(String(r.formValues[2]));
    if (isNaN(x) || isNaN(y) || isNaN(z)) { err(p, "Geçersiz koordinat"); teleportPanel(p); return; }
    if (Math.abs(x) > 30000000 || Math.abs(z) > 30000000 || y < -512 || y > 1024) { err(p, "Koordinat sınırların dışında"); teleportPanel(p); return; }
    if (cmd(p, "tp @s " + x + " " + y + " " + z)) ok(p, "Işınlandın: " + x + " " + y + " " + z);
    reopen(() => teleportPanel(p));
  });
}

function surfaceTeleport(p) {
  const l = p.location;
  const dim = p.dimension;
  let top = 320;
  try { const hr = dim.heightRange; if (hr && typeof hr.max === "number") top = hr.max - 1; } catch (e) { }
  const x = Math.floor(l.x), z = Math.floor(l.z);
  let found = -1;
  for (let y = top; y >= -64; y--) {
    let b = null;
    try { b = dim.getBlock({ x: x, y: y, z: z }); } catch (e) { }
    if (b && !b.isAir && !b.isLiquid) { found = y; break; }
  }
  if (found < 0) { err(p, "Zemin bulunamadı"); return; }
  if (cmd(p, "tp @s " + x + " " + (found + 1) + " " + z)) ok(p, "Yüzeye çıktın: Y=" + (found + 1));
}

// ============================ YARATIKLAR ============================
function mobsPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Yaratıklar")
    .body(DIV + "\n§7Temizlik ve canlandırma merkezi.\n" + DIV)
    .button("§c✖ TEMİZLİK ARAÇLARI")
    .button("§4⚔ Düşman Canlandır §8— 24 tür")
    .button("§d☠ Boss & Özel §8— 12 tür")
    .button("§a♥ Pasif Canlandır §8— 34 tür")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 4) { mainMenu(p); return; }
    if (s === 0) mobCleanPanel(p);
    else if (s === 1) mobSpawnList(p, MOBS_HOSTILE, 0);
    else if (s === 2) mobSpawnList(p, MOBS_BOSS, 0);
    else if (s === 3) mobSpawnList(p, MOBS_PASSIVE.concat(MOBS_PASSIVE2), 0);
  });
}

function mobCleanPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Temizlik")
    .body(DIV + "\n§cDikkat: §7silinenler geri gelmez!\n" + DIV)
    .button("§4⚔ Bütün Düşmanları Öldür")
    .button("§c⚔ Çevremdeki Düşmanları Öldür §8(r=32)")
    .button("§e◈ Yere Saçılan Eşyaları Temizle")
    .button("§e✦ XP Kürelerini Temizle")
    .button("§e➤ Ok ve Mermileri Temizle")
    .button("§4♥ Pasif Canlıları Öldür §8(!!)")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 6) { mobsPanel(p); return; }
    if (s === 0) { if (cmd(p, "kill @e[family=monster]")) ok(p, "Tüm düşmanlar temizlendi"); }
    else if (s === 1) { if (cmd(p, "kill @e[family=monster,r=32]")) ok(p, "Çevrendeki düşmanlar temizlendi"); }
    else if (s === 2) { if (cmd(p, "kill @e[type=item]")) ok(p, "Yerdeki eşyalar temizlendi"); }
    else if (s === 3) { if (cmd(p, "kill @e[type=xp_orb]")) ok(p, "XP küreleri temizlendi"); }
    else if (s === 4) { if (cmd(p, "kill @e[type=arrow]")) ok(p, "Mermiler temizlendi"); }
    else if (s === 5) {
      const c = new MessageFormData()
        .title("§c§lPASİF CANLILAR SİLİNİYOR")
        .body("§fHayvanlar (inek, koyun, köpek vb.) tamamen temizlenecek. Emin misin?")
        .button1("§7Vazgeç").button2("§c✖ Evet, temizle");
      showForm(p, c, rr => {
        if (rr.selection !== 1) { mobCleanPanel(p); return; }
        if (cmd(p, "kill @e[family=mob,family=!monster,family=!player]")) ok(p, "Pasif canlılar temizlendi");
        reopen(() => mobCleanPanel(p));
      });
    }
    if (s !== 5) reopen(() => mobCleanPanel(p));
  });
}

function mobSpawnList(p, list, page) {
  state.lastMobList.list = list;
  state.lastMobList.page = page;
  const perPage = 12;
  const pages = Math.ceil(list.length / perPage);
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Canlandır (" + (page + 1) + "/" + pages + ")")
    .body(DIV + "\n§7Tür seç §8→ §7adet ayarla.\n" + DIV);
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, list.length); i++) f.button("§a● §f" + list[i][1]);
  if (page + 1 < pages) f.button("§8»  Sonraki sayfa");
  f.button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    const n = Math.min(start + perPage, list.length) - start;
    if (s === undefined || s >= n + 2) { mobsPanel(p); return; }
    if (s === n) { if (page + 1 < pages) mobSpawnList(p, list, page + 1); else mobsPanel(p); return; }
    if (s === n + 1) { mobsPanel(p); return; }
    mobSpawnCount(p, list[start + s]);
  });
}

function mobSpawnCount(p, mob) {
  const f = new ModalFormData().title(mob[1]);
  f.dropdown("Adet", ["1", "3", "5", "10", "20"], 0);
  showForm(p, f, r => {
    if (!r.formValues) { mobSpawnList(p, state.lastMobList.list || MOBS_HOSTILE, state.lastMobList.page); return; }
    const counts = [1, 3, 5, 10, 20];
    const c = counts[Number(r.formValues[0])] || 1;
    const l = p.location;
    let done = 0;
    for (let i = 0; i < c; i++) {
      const dx = ((i % 4) - 1.5) * 2.0;
      const dz = (Math.floor(i / 4) - 1.5) * 2.0;
      if (cmd(p, "summon minecraft:" + mob[0] + " " + fnum(l.x + dx) + " " + fnum(l.y) + " " + fnum(l.z + dz))) done++;
    }
    ok(p, done + "x " + mob[1] + " doğuruldu");
    reopen(() => mobSpawnList(p, state.lastMobList.list || MOBS_HOSTILE, state.lastMobList.page));
  });
}

// ============================ İNŞAAT (BÖLGE) ============================
function buildPanel(p) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  const info = a && b ? "§a✔ Hazır §8(Bölge: " + regionVol(a, b) + " blok)" : "§c✖ Pos1/Pos2 seçilmedi";
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7İnşaat")
    .body(DIV + "\n§7Önce iki köşe işaretle, sonra işlem seç.\n§7Durum: " + info + "\n" + DIV)
    .button("§a① POS1: Bulunduğum Yer")
    .button("§a② POS2: Bulunduğum Yer")
    .button("§e①② İki Köşeyi de Buraya §8(1x1 mini bölge)")
    .button("§6▣ BÖLGEYİ DOLDUR §8— blok seç")
    .button("§6▢ İçi Boş Doldur (hollow) §8— kutu")
    .button("§6◯ Kabuk (outline) §8— sadece yüzey")
    .button("§6◔ Sadece Boşlukları Doldur (keep)")
    .button("§4⚠ Yıkarak Doldur (destroy)")
    .button("§c✖ Bölgeyi Temizle §8— hava yap")
    .button("§b≈ Sıvıları Temizle §8— su/lava sil")
    .button("§d⇄ Serbest Değiş-tirim §8— blok A → blok B")
    .button("§7ℹ Bölge Bilgisi")
    .button("§7✖ Pos'ları Temizle")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 13) { mainMenu(p); return; }
    if (s === 0) { state.pos1.set(p.id, loc(p)); ok(p, "POS1 = " + fmtCoords(loc(p))); buildPanel(p); }
    else if (s === 1) { state.pos2.set(p.id, loc(p)); ok(p, "POS2 = " + fmtCoords(loc(p))); buildPanel(p); }
    else if (s === 2) { state.pos1.set(p.id, loc(p)); const l = loc(p); state.pos2.set(p.id, { x: l.x, y: l.y + 1, z: l.z }); ok(p, "Mini bölge işaretlendi"); buildPanel(p); }
    else if (s >= 3 && s <= 7) {
      const modes = ["fill", "hollow", "outline", "keep", "destroy"];
      const mode = modes[s - 3];
      regionCheck(p, () => paletteMenu(p, block => regionFill(p, mode, block)));
    }
    else if (s === 8) { regionCheck(p, () => regionFill(p, "clear", "air")); }
    else if (s === 9) { regionCheck(p, () => regionClearLiquids(p)); }
    else if (s === 10) { regionReplaceFree(p); }
    else if (s === 11) { regionInfo(p); }
    else if (s === 12) { state.pos1.delete(p.id); state.pos2.delete(p.id); ok(p, "İşaretler temizlendi"); buildPanel(p); }
  });
}

function regionCheck(p, cb) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  if (!a || !b) { err(p, "Önce POS1 ve POS2 işaretle!"); buildPanel(p); return; }
  const v = regionVol(a, b);
  if (v > 32768) { err(p, "Bölge çok büyük: " + v + " blok (limit 32768)"); buildPanel(p); return; }
  cb({ a: a, b: b });
}

function regionVol(a, b) {
  return (Math.abs(a.x - b.x) + 1) * (Math.abs(a.y - b.y) + 1) * (Math.abs(a.z - b.z) + 1);
}

function regionCmd(p, mode, block) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  if (!a || !b) return;
  const x1 = Math.min(a.x, b.x), y1 = Math.min(a.y, b.y), z1 = Math.min(a.z, b.z);
  const x2 = Math.max(a.x, b.x), y2 = Math.max(a.y, b.y), z2 = Math.max(a.z, b.z);
  const vol = (x2 - x1 + 1) * (y2 - y1 + 1) * (z2 - z1 + 1);
  if (vol > 32768) { err(p, "Bölge çok büyük: " + vol + " blok (limit 32768)"); return; }
  const coords = x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2;
  let c = "fill " + coords + " " + block;
  if (mode === "hollow" || mode === "outline" || mode === "keep" || mode === "destroy") c += " " + mode;
  if (cmd(p, c)) ok(p, "Bölge işlendi: " + vol + " blok → " + block.replace("minecraft:", ""));
}

function regionFill(p, mode, block) {
  regionCmd(p, mode, block);
  buildPanel(p);
}

function regionClearLiquids(p) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  const x1 = Math.min(a.x, b.x), y1 = Math.min(a.y, b.y), z1 = Math.min(a.z, b.z);
  const x2 = Math.max(a.x, b.x), y2 = Math.max(a.y, b.y), z2 = Math.max(a.z, b.z);
  const coords = x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2;
  cmd(p, "fill " + coords + " air replace water");
  cmd(p, "fill " + coords + " air replace lava");
  cmd(p, "fill " + coords + " air replace flowing_water");
  cmd(p, "fill " + coords + " air replace flowing_lava");
  ok(p, "Sıvılar temizlendi");
  buildPanel(p);
}

function regionReplaceFree(p) {
  const f = new ModalFormData().title("Serbest Değiştirme");
  f.textField("§cESKİ§f blok §7(bunu değiştir):", "minecraft:stone");
  f.textField("§aYENİ§f blok §7(bununla doldur):", "minecraft:air");
  showForm(p, f, r => {
    if (!r.formValues) { buildPanel(p); return; }
    const from = normId(String(r.formValues[0]).trim().toLowerCase());
    const to = normId(String(r.formValues[1]).trim().toLowerCase());
    if (!safeId(from) || !safeId(to)) { err(p, "Geçersiz blok adı (a-z, 0-9, _ kullan)"); buildPanel(p); return; }
    const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
    if (!a || !b) { err(p, "Önce POS1 ve POS2 işaretle!"); buildPanel(p); return; }
    if (regionVol(a, b) > 32768) { err(p, "Bölge çok büyük (limit 32768)"); buildPanel(p); return; }
    const x1 = Math.min(a.x, b.x), y1 = Math.min(a.y, b.y), z1 = Math.min(a.z, b.z);
    const x2 = Math.max(a.x, b.x), y2 = Math.max(a.y, b.y), z2 = Math.max(a.z, b.z);
    if (cmd(p, "fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + to + " replace " + from)) {
      ok(p, from.replace("minecraft:", "") + " → " + to.replace("minecraft:", ""));
    }
    buildPanel(p);
  });
}

function regionInfo(p) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  if (!a || !b) { err(p, "Önce POS1 ve POS2 işaretle!"); buildPanel(p); return; }
  const dx = Math.abs(a.x - b.x) + 1, dy = Math.abs(a.y - b.y) + 1, dz = Math.abs(a.z - b.z) + 1;
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Bölge Bilgisi")
    .body(DIV + "\n§a① POS1: " + fmtCoords(a) + "\n§a② POS2: " + fmtCoords(b) + "\n" + DIV +
      "\n§7Genişlik X: §f" + dx + "\n§7Yükseklik Y: §f" + dy + "\n§7Derinlik Z: §f" + dz +
      "\n§bToplam: §f" + (dx * dy * dz) + " blok\n" + DIV)
    .button("§8«  Geri");
  showForm(p, f, () => buildPanel(p));
}

function paletteMenu(p, cb) {
  const last = state.lastBlock.get(p.id) || "stone";
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Blok Paleti (" + BLOCKS.length + ")")
    .body(DIV + "\n§7Son kullanılan: §f" + last.replace("minecraft:", "") + "\n" + DIV);
  for (const bl of BLOCKS) f.button("§f" + bl);
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= BLOCKS.length) { buildPanel(p); return; }
    const bl = BLOCKS[r.selection];
    state.lastBlock.set(p.id, bl);
    cb(normId(bl));
  });
}

// ============================ KİTLER ============================
function kitsPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Kitler")
    .body(DIV + "\n§7Hazır donanım paketleri — envanterine eklenir.\n" + DIV)
    .button("§b⚔ Elmas Seti §8— tam zırh + aletler")
    .button("§8⚔ Netherit Seti §8— en iyi donanım")
    .button("§e➤ Okçu Seti §8— yay + tatarcı + 128 ok")
    .button("§d★ Uçuş Seti §8— elytra + 64 roket")
    .button("§7⚙ Başlangıç Seti §8— demir + erzak")
    .button("§6✦ Kutsal Set §8— totem + altın elmalar")
    .button("§4⚔ Avcı Seti §8— savaş erzağı")
    .button("§a★ XP Paketi §8— 30 seviye + 1000 XP")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 8) { mainMenu(p); return; }
    if (s === 0) {
      for (const it of ["diamond_sword", "diamond_pickaxe", "diamond_axe", "diamond_shovel", "diamond_helmet", "diamond_chestplate", "diamond_leggings", "diamond_boots"]) cmd(p, "give @s " + it);
      ok(p, "Elmas seti verildi");
    } else if (s === 1) {
      for (const it of ["netherite_sword", "netherite_pickaxe", "netherite_axe", "netherite_shovel", "netherite_helmet", "netherite_chestplate", "netherite_leggings", "netherite_boots"]) cmd(p, "give @s " + it);
      ok(p, "Netherit seti verildi");
    } else if (s === 2) {
      cmd(p, "give @s bow"); cmd(p, "give @s crossbow"); cmd(p, "give @s arrow 128"); cmd(p, "give @s shield");
      ok(p, "Okçu seti verildi");
    } else if (s === 3) {
      cmd(p, "give @s elytra"); cmd(p, "give @s firework_rocket 64");
      ok(p, "Uçuş seti verildi");
    } else if (s === 4) {
      for (const it of ["iron_sword", "iron_pickaxe", "iron_axe", "iron_shovel", "iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots"]) cmd(p, "give @s " + it);
      cmd(p, "give @s bread 32"); cmd(p, "give @s torch 64"); cmd(p, "give @s oak_log 32");
      ok(p, "Başlangıç seti verildi");
    } else if (s === 5) {
      cmd(p, "give @s totem_of_undying 2"); cmd(p, "give @s golden_apple 16"); cmd(p, "give @s enchanted_golden_apple 3");
      ok(p, "Kutsal set verildi");
    } else if (s === 6) {
      cmd(p, "give @s diamond_sword"); cmd(p, "give @s bow"); cmd(p, "give @s arrow 64");
      cmd(p, "give @s cooked_beef 32"); cmd(p, "give @s golden_carrot 16");
      ok(p, "Avcı seti verildi");
    } else if (s === 7) {
      cmd(p, "xp 30L @s"); cmd(p, "xp 1000 @s");
      ok(p, "XP paketi verildi");
    }
    reopen(() => kitsPanel(p));
  });
}

// ============================ SPAWN ============================
function spawnPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Spawn")
    .body(DIV + "\n§7Doğma noktalarını yönet.\n" + DIV)
    .button("§a⌂ Dünya Spawn'ını Buraya Al §8— herkes için")
    .button("§b⌂ Benim Spawn'ımı Buraya Al §8— sadece sen")
    .button("§e➤ Dünya Spawn'ına Git")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 3) { mainMenu(p); return; }
    const l = loc(p);
    if (s === 0) { if (cmd(p, "setworldspawn " + l.x + " " + l.y + " " + l.z)) ok(p, "Dünya spawn'ı: " + fmtCoords(l)); }
    else if (s === 1) { if (cmd(p, "spawnpoint @s " + l.x + " " + l.y + " " + l.z)) ok(p, "Senin spawn'ın: " + fmtCoords(l)); }
    else if (s === 2) {
      let ws = null;
      try { ws = world.getDefaultSpawnLocation(); } catch (e) { }
      if (ws && typeof ws.x === "number") { if (cmd(p, "tp @s " + Math.floor(ws.x) + " " + Math.floor(ws.y) + " " + Math.floor(ws.z))) ok(p, "Spawn'a ışınlandın"); }
      else err(p, "Spawn okunamadı");
    }
    reopen(() => spawnPanel(p));
  });
}

// ============================ BİLGİ ============================
function infoPanel(p) {
  const l = p.location;
  let tod = -1;
  try { tod = world.getTimeOfDay(); } catch (e) { }
  let items = 0, ents = 0, players = 0;
  try { items = p.dimension.getEntities({ type: "minecraft:item" }).length; } catch (e) { }
  try { ents = p.dimension.getEntities({ excludeTypes: ["minecraft:player"] }).length; } catch (e) { }
  try { players = p.dimension.getPlayers().length; } catch (e) { }
  let clock = "§8bilinmiyor";
  if (tod >= 0) {
    const h = Math.floor(((tod + 6000) % 24000) / 1000);
    const m = Math.floor((((tod + 6000) % 1000) / 1000) * 60);
    clock = "§f" + (h < 10 ? "0" : "") + h + ":" + (m < 10 ? "0" : "") + m + " §8(" + tod + " tick)";
  }
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  const body = DIV +
    "\n§7Operatör: §f" + p.name +
    "\n§7Konum: " + fmtCoords(l) +
    "\n§7Boyut: " + dimName(p.dimension) +
    "\n§7Saat: " + clock +
    "\n" + DIV +
    "\n§7Oyuncu: §f" + players + "   §7Yer/eşya: §f" + items + "   §7Diğer varlık: §f" + ents +
    "\n" + DIV +
    "\n§7keepInventory: " + onOff(grGet("keepInventory")) +
    " §7doMobSpawning: " + onOff(grGet("doMobSpawning")) +
    "\n§7doDaylightCycle: " + onOff(grGet("doDaylightCycle")) +
    " §7pvp: " + onOff(grGet("pvp")) +
    "\n" + DIV +
    "\n§7Bölge: " + (a && b ? "§a✔ (" + regionVol(a, b) + " blok işaretli)" : "§8işaretlenmedi");
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Dünya Durumu")
    .body(body)
    .button("§8«  Geri");
  showForm(p, f, () => mainMenu(p));
}

// ============================ EKSTRA ============================
function extraPanel(p) {
  const f = new ActionFormData().title("§l§bAdmin Panel §8• §7Ekstra")
    .body(DIV + "\n§7Tek tıkla hazır güçler.\n" + DIV)
    .button("§9◉ Gece Görüşü §8(5 dk)")
    .button("§a▲ Süper Zıplama §8(5 dk, Seviye V)")
    .button("§b▼ Yavaş Düşüş §8(5 dk)")
    .button("§e⛏ Madenci Paketi §8— aciliyet + gece görüşü")
    .button("§c➤ Kaçış Paketi §8— hız + yavaş düşüş")
    .button("§4❤ Titan Paketi §8— can + kalkan + direnç")
    .button("§3≈ Sualtı Paketi §8— su nefesi + güç kaynağı")
    .button("§6✦ Ateş Koruması §8(10 dk)")
    .button("§c✖ Tüm Etkileri Temizle")
    .button("§8«  Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 9) { mainMenu(p); return; }
    if (s === 0) { if (cmd(p, "effect @s night_vision 300 0 true")) ok(p, "Gece görüşü: 5 dk"); }
    else if (s === 1) { if (cmd(p, "effect @s jump_boost 300 4 true")) ok(p, "Süper zıplama: 5 dk"); }
    else if (s === 2) { if (cmd(p, "effect @s slow_falling 300 0 true")) ok(p, "Yavaş düşüş: 5 dk"); }
    else if (s === 3) {
      cmd(p, "effect @s haste 600 2 true"); cmd(p, "effect @s night_vision 600 0 true");
      ok(p, "Madenci paketi uygulandı");
    } else if (s === 4) {
      cmd(p, "effect @s speed 600 2 true"); cmd(p, "effect @s slow_falling 600 0 true");
      ok(p, "Kaçış paketi uygulandı");
    } else if (s === 5) {
      cmd(p, "effect @s health_boost 600 3 true"); cmd(p, "effect @s absorption 600 3 true");
      cmd(p, "effect @s resistance 600 2 true");
      ok(p, "Titan paketi uygulandı");
    } else if (s === 6) {
      cmd(p, "effect @s water_breathing 600 0 true"); cmd(p, "effect @s conduit_power 600 0 true");
      ok(p, "Sualtı paketi uygulandı");
    } else if (s === 7) { if (cmd(p, "effect @s fire_resistance 600 0 true")) ok(p, "Ateş koruması: 10 dk"); }
    else if (s === 8) { if (cmd(p, "effect @s clear")) ok(p, "Tüm etkiler temizlendi"); }
    reopen(() => extraPanel(p));
  });
}

// ============================ OLAYLAR ============================
world.afterEvents.itemUse.subscribe(ev => {
  try {
    if (!ev.itemStack || ev.itemStack.typeId !== ITEM_ID) return;
    const p = ev.source;
    if (!p || p.typeId !== "minecraft:player") return;
    mainMenu(p);
  } catch (e) { }
});

world.afterEvents.playerSpawn.subscribe(ev => {
  if (!ev.initialSpawn) return;
  try {
    send(ev.player, P + "§7Hoş geldin! Creative envanterinin §bEkipman§7 sekmesindeki §b§lADMIN KONSOLU§r§7 aracını eline al ve §fSAĞ TIKLA§7.");
  } catch (e) { }
});

console.warn("[AdminPanel] v1.1 yüklendi - MCPE 1.26.71.1");
