// ============================================================
//  ADMIN PANEL v1.0  -  Minecraft Bedrock 1.26.71.1
//  Sag tikla acilir premium yonetim konsolu
//  Uyumlu: @minecraft/server 1.19.0 + @minecraft/server-ui 1.3.0
// ============================================================
import { world, system } from "@minecraft/server";
import { ActionFormData, ModalFormData, MessageFormData, FormCancelationReason } from "@minecraft/server-ui";

const ITEM_ID = "admin:admin";
const P = "§8[§b§lADMIN§8]§r ";
const TAG = "§8§m----------§r";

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
  try { p.runCommand(c); return true; } catch (e) { err(p, "Komut calistirilamadi: " + c); return false; }
}
function showForm(p, form, cb) {
  form.show(p).then(r => {
    if (r.cancelationReason === FormCancelationReason.UserBusy) {
      system.runTimeout(() => showForm(p, form, cb), 10);
      return;
    }
    if (r.cancelationReason === FormCancelationReason.UserClosed) return;
    try { if (cb) cb(r); } catch (e) { err(p, "Panel hatasi: " + e); }
  }).catch(() => { });
}
function reopen(fn) { system.runTimeout(() => { try { fn(); } catch (e) { } }, 10); }
function loc(p) { const l = p.location; return { x: Math.floor(l.x), y: Math.floor(l.y), z: Math.floor(l.z) }; }
function fnum(n) { return (Math.round(n * 10) / 10).toString(); }
function fmtCoords(l) { return "§bX:§f" + fnum(l.x) + " §bY:§f" + fnum(l.y) + " §bZ:§f" + fnum(l.z); }
function safeId(s) { return /^[a-z0-9_]+(:[a-z0-9_]+)?$/.test(s); }
function normId(s) { return s.indexOf(":") === -1 ? "minecraft:" + s : s; }
function dimName(d) {
  const id = (d && d.id) || "";
  if (id.indexOf("nether") !== -1) return "§cNether";
  if (id.indexOf("the_end") !== -1) return "§dEnd";
  return "§aOverworld";
}

// ============================ OYUN KURALLARI ============================
const GR_TOGGLES = [
  ["keepInventory", false, "Olumde esyalar korunur"],
  ["doDaylightCycle", true, "Gun-gece dongusu"],
  ["doWeatherCycle", true, "Hava dongusu"],
  ["doFireTick", true, "Ates yayilmasi"],
  ["doMobSpawning", true, "Yaratik dogusu"],
  ["doMobLoot", true, "Yaratik ganimeti"],
  ["doTileDrops", true, "Blok ganimeti"],
  ["doEntityDrops", true, "Varlik ganimeti"],
  ["mobGriefing", true, "Yaratik hasari (creeper vb.)"],
  ["naturalRegeneration", true, "Dogal can yenilenmesi"],
  ["fallDamage", true, "Dusme hasari"],
  ["fireDamage", true, "Ates hasari"],
  ["drowningDamage", true, "Bogulma hasari"],
  ["freezeDamage", true, "Donma hasari"],
  ["pvp", true, "Oyuncu savasi (PvP)"],
  ["doInsomnia", true, "Phantom dogusu"],
  ["doImmediateRespawn", false, "Aninda yeniden dogma"],
  ["showCoordinates", false, "Koordinatlari goster"],
  ["showDeathMessages", true, "Olum mesajlari"],
  ["sendCommandFeedback", true, "Komut geri bildirimi"],
  ["commandBlockOutput", true, "Komut blogu ciktisi"],
  ["tntExplodes", true, "TNT patlar"],
  ["doLimitedCrafting", false, "Sadece tariflerle uretim"],
  ["respawnBlocksExplode", true, "Yatak/respawn patlamasi"],
  ["locatorBar", true, "Konum cubugu (26.x)"]
];
const GR_DEFAULTS = {};
for (const g of GR_TOGGLES) GR_DEFAULTS[g[0]] = g[1];
const GR_NUMS = [
  ["randomTickSpeed", "1", "Bitki/buyume hizi"],
  ["spawnRadius", "10", "Dogma yaricapi"],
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
  if (cmd(p, "gamerule " + key + " " + v)) { grSet(key, v); ok(p, key + " = " + (v ? "§aACIK" : "§cKAPALI")); }
}

// ============================ VERI LISTELERI ============================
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
  ["zombie", "Zombi"], ["husk", "Husk (curuye zombi)"], ["drowned", "Bogulmus"],
  ["zombie_villager", "Zombi Koylusu"], ["skeleton", "Iskelet"], ["stray", "Stray"],
  ["bogged", "Bogged (zehirli)"], ["wither_skeleton", "Wither Iskeleti"],
  ["creeper", "Creeper"], ["spider", "Orumcek"], ["cave_spider", "Magara Orumcegi"],
  ["silverfish", "Guvmuru"], ["enderman", "Enderman"], ["endermite", "Endermite"],
  ["slime", "Slime"], ["magma_cube", "Magma Kubu"], ["phantom", "Phantom"],
  ["blaze", "Blaze"], ["ghast", "Ghast"], ["witch", "Cadi"],
  ["pillager", "Yagmaci"], ["vindicator", "Intikamci"], ["evoker", "Cagirci"], ["vex", "Vex"]
];
const MOBS_BOSS = [
  ["ravager", "Ravager"], ["hoglin", "Hoglin"], ["zoglin", "Zoglin"],
  ["piglin_brute", "Piglin Zorbasi"], ["warden", "Warden (karanlik gozcu)"],
  ["wither", "Wither (BOSS)"], ["ender_dragon", "Ejderha (BOSS)"],
  ["shulker", "Shulker"], ["guardian", "Bekci"], ["elder_guardian", "Yasli Bekci"],
  ["breeze", "Breeze"], ["creaking", "Creaking"]
];
const MOBS_PASSIVE = [
  ["villager", "Koylusu"], ["iron_golem", "Demir Golem"], ["snow_golem", "Kardan Golem"],
  ["cow", "Inek"], ["mooshroom", "Mantarinek"], ["pig", "Domuz"],
  ["sheep", "Koyun"], ["chicken", "Tavuk"], ["rabbit", "Tavsan"],
  ["horse", "At"], ["donkey", "Esek"], ["llama", "Lama"],
  ["wolf", "Kurt"], ["cat", "Kedi"], ["ocelot", "Oselot"],
  ["fox", "Tilki"], ["panda", "Panda"], ["polar_bear", "Kutup Ayisi"],
  ["bee", "Ari"], ["dolphin", "Yunus"], ["turtle", "Kaplumbaga"],
  ["squid", "Kalamar"], ["glow_squid", "Isilti Kalamar"], ["axolotl", "Axolotl"]
];
const MOBS_PASSIVE2 = [
  ["frog", "Kurbaga"], ["allay", "Allay"], ["camel", "Deve"],
  ["sniffer", "Sniffer"], ["armadillo", "Armadillo"], ["goat", "Keci"],
  ["parrot", "Papagan"], ["bat", "Yarasa"], ["strider", "Strider"],
  ["happy_ghast", "Mutlu Ghast"]
];

const EFFECTS = [
  ["speed", "Hiz"], ["haste", "Aciliyet (hizli kazma)"], ["strength", "Guç"],
  ["jump_boost", "Ziplama"], ["regeneration", "Yenilenme"], ["resistance", "Direnc"],
  ["fire_resistance", "Ates Direnci"], ["water_breathing", "Su Nefesi"],
  ["invisibility", "Gorunmezlik"], ["night_vision", "Gece Gorusu"],
  ["health_boost", "Can Artisi"], ["absorption", "Absorpsiyon Kalkani"],
  ["saturation", "Doygunluk"], ["glowing", "Parlama"],
  ["levitation", "Yercekimsizlik"], ["slow_falling", "Yavas Dusus"],
  ["conduit_power", "Guç Kaynagi"], ["dolphins_grace", "Yunus Zarafeti"],
  ["hero_of_the_village", "Koy Kahramani"], ["wind_charged", "Ruzgar Sarji"],
  ["weaving", "Dokuma"], ["oozing", "Slime Sizmasi"], ["infested", "Sineklenme"],
  ["trial_omen", "Deneme Kehaneti"], ["raid_omen", "Baskin Kehaneti"],
  ["bad_omen", "Kotu Kehanet"]
];

const TIME_PRESETS = [
  ["sunrise", "Gun dogumu"], ["day", "Sabah (gun basi)"], ["noon", "Ogle"],
  ["afternoon", "Ikindi"], ["sunset", "Gun batimi"], ["night", "Gece"], ["midnight", "Yari gece"]
];

// ============================ ANA MENU ============================
function mainMenu(p) {
  const l = loc(p);
  const f = new ActionFormData()
    .title("§l§bADMIN PANEL")
    .body(TAG + "\n§7Operator: §f" + p.name + "\n§7Konum: " + fmtCoords(l) + "\n§7Boyut: " + dimName(p.dimension) + "\n" + TAG);
  const items = [
    "§l§eOYUN MODU§r §8- mod degistir",
    "§l§eZAMAN§r §8- saat kontolu",
    "§l§eHAVA§r §8- iklim kontolu",
    "§l§eZORLUK§r §8- seviye",
    "§l§cCAN & YEMEK§r §8- can/stok/XP",
    "§l§dETKILER§r §8- iksir gucleri",
    "§l§6DUNYA KURALLARI§r §8- 28 ayar",
    "§l§bISINLANMA§r §8- konum magiikasi",
    "§l§4YARATIKLAR§r §8- temizle/dogur",
    "§l§aINSAA§r §8- bolge duzenleme",
    "§l§fKITLER§r §8- hazir donanim",
    "§l§3SPAWN§r §8- dogma noktasi",
    "§l§7BILGI§r §8- dunya durumu",
    "§l§9EKSTRA§r §8- ozel paketler",
    "§8Kapat"
  ];
  for (const it of items) f.button(it);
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
  const f = new ActionFormData().title("§lOyun Modu")
    .body("§7Aktif modu sec. §8(Spectator modundan cikmak icin baska mod sec)")
    .button("§aSURVIVAL §8- hayatta kalma")
    .button("§bCREATIVE §8- yaratici (ucus)")
    .button("§6ADVENTURE §8- macera (blok kirilamaz)")
    .button("§dSPECTATOR §8- hayalet (duvarlardan gec)")
    .button("§8« Geri");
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
  const f = new ActionFormData().title("§lZaman Kontolu")
    .body("§7Gun-gece dongusunu yonet.");
  for (const t of TIME_PRESETS) f.button("§e" + t[1]);
  f.button("§dOzgun zaman gir (0-24000)")
    .button("§bGun dongusu: §f" + (grGet("doDaylightCycle") ? "§aACIK §8(durdurmak icin tikla)" : "§cKAPALI §8(baslatmak icin tikla)"))
    .button("§gSurekli gunduz ac/kapa")
    .button("§8« Geri");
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
      if (cmd(p, "daylock true")) ok(p, "Surekli gunduz ACIK");
    }
    if (s !== 7) reopen(() => timePanel(p));
  });
}

function timeCustom(p) {
  const f = new ModalFormData().title("Ozgun Zaman");
  f.textField("Zaman degeri (tick)\n§80 = gun dogumu, 6000 = ogle, 12000 = aksam, 18000 = gece", "6000");
  showForm(p, f, r => {
    if (!r.formValues) { timePanel(p); return; }
    const v = parseInt(String(r.formValues[0]));
    if (isNaN(v) || v < 0 || v > 24000) { err(p, "Gecersiz zaman (0-24000 olmali)"); timePanel(p); return; }
    if (cmd(p, "time set " + v)) ok(p, "Zaman ayarlandi: " + v);
    reopen(() => timePanel(p));
  });
}

// ============================ HAVA ============================
function weatherPanel(p) {
  const f = new ActionFormData().title("§lHava Kontolu")
    .body("§7Iklimi yonet. §8(Dongu kapaliyken hava sonsuza kadar sabit kalir)")
    .button("§eACIK HAVA §8- gunes")
    .button("§9YAGMUR §8- yagisli")
    .button("§4FIRTINA §8- yildirim + yagmur")
    .button("§bHava dongusu: §f" + (grGet("doWeatherCycle") ? "§aACIK §8(durdurmak icin tikla)" : "§cKAPALI §8(baslatmak icin tikla)"))
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 4) { mainMenu(p); return; }
    if (s === 0) { if (cmd(p, "weather clear")) ok(p, "Hava acildi"); }
    else if (s === 1) { if (cmd(p, "weather rain")) ok(p, "Yagmur basladi"); }
    else if (s === 2) { if (cmd(p, "weather thunder")) ok(p, "Firtina basladi"); }
    else if (s === 3) grToggle(p, "doWeatherCycle");
    reopen(() => weatherPanel(p));
  });
}

// ============================ ZORLUK ============================
function difficultyPanel(p) {
  const f = new ActionFormData().title("§lZorluk")
    .body("§7Dunya zorluk seviyesi.")
    .button("§aPEACEFUL §8- dusmansiz, can yenilenir")
    .button("§eEASY §8- kolay")
    .button("§6NORMAL §8- normal")
    .button("§4HARD §8- zor (aclik oldurur)")
    .button("§8« Geri");
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= 4) { mainMenu(p); return; }
    const d = ["peaceful", "easy", "normal", "hard"][r.selection];
    if (cmd(p, "difficulty " + d)) ok(p, "Zorluk: " + d.toUpperCase());
    reopen(() => difficultyPanel(p));
  });
}

// ============================ CAN & YEMEK ============================
function healthPanel(p) {
  const f = new ActionFormData().title("§lCan & Yemek")
    .body("§7Can, doygunluk ve XP kontrolu.")
    .button("§cTAM CAN §8- aninda doldur")
    .button("§4+10 EKSTRA KALP §8- (mavi kalpler kalicI)")
    .button("§6+5 EKSTRA KALP")
    .button("§bTAM DOYGUNLUK §8- aclik doldur")
    .button("§aHIZLI YENILEME PAKETI §8- regen + doygunluk")
    .button("§e+30 SEVIYE XP")
    .button("§e+1000 XP PUANI")
    .button("§fDogal yenilenme: §f" + (grGet("naturalRegeneration") ? "§aACIK" : "§cKAPALI") + " §8(degistir)")
    .button("§fOlumde esya koruma: §f" + (grGet("keepInventory") ? "§aACIK" : "§cKAPALI") + " §8(degistir)")
    .button("§fAninda dogma: §f" + (grGet("doImmediateRespawn") ? "§aACIK" : "§cKAPALI") + " §8(degistir)")
    .button("§8« Geri");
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
      ok(p, "Yenilenme paketi uygulandi");
    }
    else if (s === 5) { if (cmd(p, "xp 30L @s")) ok(p, "+30 seviye"); }
    else if (s === 6) { if (cmd(p, "xp 1000 @s")) ok(p, "+1000 XP"); }
    else if (s === 7) grToggle(p, "naturalRegeneration");
    else if (s === 8) grToggle(p, "keepInventory");
    else if (s === 9) grToggle(p, "doImmediateRespawn");
    reopen(() => healthPanel(p));
  });
}

// ============================ ETKILER ============================
function effectsPanel(p, page) {
  const perPage = 13;
  const pages = Math.ceil(EFFECTS.length / perPage);
  const f = new ActionFormData().title("§lEtkiler §7(" + (page + 1) + "/" + pages + ")")
    .body("§7Efekt sec -> seviye ve sure ayarla.");
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, EFFECTS.length); i++) {
    f.button("§d" + EFFECTS[i][1]);
  }
  f.button("§cTUM ETKILERI TEMIZLE");
  if (page + 1 < pages) f.button("§8» Sonraki sayfa");
  f.button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    const n = Math.min(start + perPage, EFFECTS.length) - start;
    if (s === undefined || s >= n + 2) { mainMenu(p); return; }
    if (s === n) { if (cmd(p, "effect @s clear")) ok(p, "Tum etkiler temizlendi"); reopen(() => effectsPanel(p, page)); return; }
    if (s === n + 1) { if (page + 1 < pages) effectsPanel(p, page + 1); else mainMenu(p); return; }
    effectConfig(p, EFFECTS[start + s]);
  });
}

function effectConfig(p, eff) {
  const f = new ModalFormData().title("Etki: " + eff[1]);
  f.dropdown("Seviye", ["I (normal)", "II (x2)", "III (x3)", "IV (x4)", "V (x5)"], 0);
  f.dropdown("Sure", ["30 saniye", "2 dakika", "10 dakika", "30 dakika", "5 saat (uzun)"], 2);
  f.toggle("Parcaciklari gizle", true);
  showForm(p, f, r => {
    if (!r.formValues) { effectsPanel(p, 0); return; }
    const amp = Number(r.formValues[0]) || 0;
    const durs = [30, 120, 600, 1800, 18000];
    const dur = durs[Number(r.formValues[1])] || 600;
    const hide = r.formValues[2] === true;
    if (cmd(p, "effect @s " + eff[0] + " " + dur + " " + amp + " " + hide)) {
      ok(p, eff[1] + " uygulandi (" + dur + "s, seviye " + (amp + 1) + ")");
    }
    reopen(() => effectsPanel(p, 0));
  });
}

// ============================ DUNYA KURALLARI ============================
function gamerulesPanel(p, page) {
  const perPage = 13;
  const pages = Math.ceil(GR_TOGGLES.length / perPage);
  const f = new ActionFormData().title("§lDunya Kurallari §7(" + (page + 1) + "/" + pages + ")")
    .body("§7Tikla -> degistir. Durum baslikta gorunur.");
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, GR_TOGGLES.length); i++) {
    const g = GR_TOGGLES[i];
    const v = grGet(g[0]);
    f.button("§f" + g[0] + " §8[" + (v ? "§aACIK" : "§cKAPALI") + "§8]\n§7" + g[2]);
  }
  f.button("§6SAYISAL AYARLAR §8(randomTickSpeed vb.)");
  if (page + 1 < pages) f.button("§8» Sonraki sayfa");
  else f.button("§cTUM KURALLARI SIFIRLA");
  f.button("§8« Geri");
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
  const f = new ActionFormData().title("§lSayisal Kurallar")
    .body("§7Sayisal deger gerektiren kurallar.")
    .button("§ebitkiHizi randomTickSpeed §8= §f" + grGet("randomTickSpeed"))
    .button("§edogmaYaricapi spawnRadius §8= §f" + grGet("spawnRadius"))
    .button("§ekomutLimiti maxCommandChainLength §8= §f" + grGet("maxCommandChainLength"))
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 3) { gamerulesPanel(p, 0); return; }
    grNumericInput(p, GR_NUMS[s]);
  });
}

function grNumericInput(p, rule) {
  const f = new ModalFormData().title(rule[0]);
  f.textField(rule[2] + "\n§7Yeni deger:", String(rule[1]));
  showForm(p, f, r => {
    if (!r.formValues) { grNumericMenu(p); return; }
    const v = parseInt(String(r.formValues[0]));
    if (isNaN(v) || v < 0) { err(p, "Gecersiz sayi"); grNumericMenu(p); return; }
    if (cmd(p, "gamerule " + rule[0] + " " + v)) { grSet(rule[0], v); ok(p, rule[0] + " = " + v); }
    reopen(() => grNumericMenu(p));
  });
}

function grResetConfirm(p) {
  const f = new MessageFormData()
    .title("§c§lTUM KURALLAR SIFIRLANIYOR")
    .body("§fButun oyun kurallari vanilla varsayilanlarina dondurulecek.\n§7Emin misin?")
    .button1("§7Vazgec")
    .button2("§aEvet, sifirla");
  showForm(p, f, r => {
    if (r.selection !== 1) { mainMenu(p); return; }
    let n = 0;
    for (const g of GR_TOGGLES) { if (cmd(p, "gamerule " + g[0] + " " + g[1])) { grSet(g[0], g[1]); n++; } }
    for (const g of GR_NUMS) { if (cmd(p, "gamerule " + g[0] + " " + g[1])) { grSet(g[0], g[1]); n++; } }
    ok(p, n + " kural varsayilana donduruldu");
  });
}

// ============================ ISINLANMA ============================
function teleportPanel(p) {
  const f = new ActionFormData().title("§lIsinlanma")
    .body("§7Mevcut konum: " + fmtCoords(loc(p)))
    .button("§aDUNYA SPAWN'INA GIT")
    .button("§eYUZEYE CIK §8- ustumdeki en yakin zemin")
    .button("§b+64 YUKARI")
    .button("§b+16 YUKARI")
    .button("§9-64 ASAGI")
    .button("§9-16 ASAGI")
    .button("§dONUME 100 BLOK")
    .button("§dONUME 1000 BLOK")
    .button("§fKOORDINAT GIR")
    .button("§cEN YAKIN OYUNCUYA GIT")
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 10) { mainMenu(p); return; }
    const l = p.location;
    const base = { x: Math.floor(l.x), y: Math.floor(l.y), z: Math.floor(l.z) };
    if (s === 0) {
      let ws = null;
      try { ws = world.getDefaultSpawnLocation(); } catch (e) { }
      if (ws && typeof ws.x === "number") {
        if (cmd(p, "tp @s " + Math.floor(ws.x) + " " + Math.floor(ws.y) + " " + Math.floor(ws.z))) ok(p, "Dunya spawn'ina isinlandin");
      } else err(p, "Spawn konumu okunamadi");
    } else if (s === 1) {
      surfaceTeleport(p);
    } else if (s === 2) { if (cmd(p, "tp @s " + base.x + " " + (base.y + 64) + " " + base.z)) ok(p, "+64 yukari"); }
    else if (s === 3) { if (cmd(p, "tp @s " + base.x + " " + (base.y + 16) + " " + base.z)) ok(p, "+16 yukari"); }
    else if (s === 4) { if (cmd(p, "tp @s " + base.x + " " + (base.y - 64) + " " + base.z)) ok(p, "-64 asagi"); }
    else if (s === 5) { if (cmd(p, "tp @s " + base.x + " " + (base.y - 16) + " " + base.z)) ok(p, "-16 asagi"); }
    else if (s === 6 || s === 7) {
      const dist = s === 6 ? 100 : 1000;
      let d = { x: 0, y: 0, z: 1 };
      try { d = p.getViewDirection(); } catch (e) { }
      const tx = Math.floor(l.x + d.x * dist);
      const tz = Math.floor(l.z + d.z * dist);
      if (cmd(p, "tp @s " + tx + " " + Math.floor(l.y) + " " + tz)) ok(p, dist + " blok onune isinlandin");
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
      if (best) { if (cmd(p, "tp @s " + Math.floor(best.location.x) + " " + Math.floor(best.location.y) + " " + Math.floor(best.location.z))) ok(p, best.name + " yanina isinlandin"); }
      else err(p, "Baska oyuncu yok");
    }
    if (s !== 8) reopen(() => teleportPanel(p));
  });
}

function tpCoordInput(p) {
  const l = loc(p);
  const f = new ModalFormData().title("Koordinata Isinlan");
  f.textField("X", String(l.x));
  f.textField("Y", String(l.y));
  f.textField("Z", String(l.z));
  showForm(p, f, r => {
    if (!r.formValues) { teleportPanel(p); return; }
    const x = parseFloat(String(r.formValues[0]));
    const y = parseFloat(String(r.formValues[1]));
    const z = parseFloat(String(r.formValues[2]));
    if (isNaN(x) || isNaN(y) || isNaN(z)) { err(p, "Gecersiz koordinat"); teleportPanel(p); return; }
    if (Math.abs(x) > 30000000 || Math.abs(z) > 30000000 || y < -512 || y > 1024) { err(p, "Koordinat sinirlarin disinda"); teleportPanel(p); return; }
    if (cmd(p, "tp @s " + x + " " + y + " " + z)) ok(p, "Isinlanildi: " + x + " " + y + " " + z);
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
  if (found < 0) { err(p, "Zemin bulunamadi"); return; }
  if (cmd(p, "tp @s " + x + " " + (found + 1) + " " + z)) ok(p, "Yuzeye ciktin: Y=" + (found + 1));
}

// ============================ YARATIKLAR ============================
function mobsPanel(p) {
  const f = new ActionFormData().title("§lYaratiklar")
    .body("§7Temizlik ve canlandirma merkezi.")
    .button("§cTEMIZLIK ARACLARI")
    .button("§4DUSMAN CANLANDIR §8(24 tur)")
    .button("§dBOSS & OZEL §8(12 tur)")
    .button("§aPASIF CANLANDIR §8(34 tur)")
    .button("§8« Geri");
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
  const f = new ActionFormData().title("§cTemizlik")
    .body("§7Dikkat: silinenler geri gelmez!")
    .button("§4BUTUN DUSMANLARI OLDUR")
    .button("§cCEVREMDEKI DUSMANLARI OLDUR §8(r=32)")
    .button("§eYERE SACILAN ESYALARI TEMIZLE")
    .button("§eXP KURELERINI TEMIZLE")
    .button("§eOK VE PROJEKTILLERI TEMIZLE")
    .button("§4PASIF CANLILARI OLDUR §8(!!)")
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 6) { mobsPanel(p); return; }
    if (s === 0) { if (cmd(p, "kill @e[family=monster]")) ok(p, "Tum dusmanlar temizlendi"); }
    else if (s === 1) { if (cmd(p, "kill @e[family=monster,r=32]")) ok(p, "Cevrendeki dusmanlar temizlendi"); }
    else if (s === 2) { if (cmd(p, "kill @e[type=item]")) ok(p, "Yerdeki esyalar temizlendi"); }
    else if (s === 3) { if (cmd(p, "kill @e[type=xp_orb]")) ok(p, "XP kureleri temizlendi"); }
    else if (s === 4) { if (cmd(p, "kill @e[type=arrow]")) ok(p, "Projektiler temizlendi"); }
    else if (s === 5) {
      const c = new MessageFormData()
        .title("§c§lPASIF CANLILAR SILINIYOR")
        .body("§fHayvanlar (inek, koyun, kopek vb.) tamamen temizlenecek. Emin misin?")
        .button1("§7Vazgec").button2("§cEvet, temizle");
      showForm(p, c, rr => {
        if (rr.selection !== 1) { mobCleanPanel(p); return; }
        if (cmd(p, "kill @e[family=mob,family=!monster,family=!player]")) ok(p, "Pasif canlilar temizlendi");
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
  const f = new ActionFormData().title("§lCanlandir §7(" + (page + 1) + "/" + pages + ")")
    .body("§7Tur sec -> adet ayarla.");
  const start = page * perPage;
  for (let i = start; i < Math.min(start + perPage, list.length); i++) f.button("§a" + list[i][1]);
  if (page + 1 < pages) f.button("§8» Sonraki sayfa");
  f.button("§8« Geri");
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
    if (!r.formValues) { mobSpawnList(p, MOBS_HOSTILE, 0); return; }
    const counts = [1, 3, 5, 10, 20];
    const c = counts[Number(r.formValues[0])] || 1;
    const l = p.location;
    let done = 0;
    for (let i = 0; i < c; i++) {
      const dx = ((i % 4) - 1.5) * 2.0;
      const dz = (Math.floor(i / 4) - 1.5) * 2.0;
      if (cmd(p, "summon minecraft:" + mob[0] + " " + fnum(l.x + dx) + " " + fnum(l.y) + " " + fnum(l.z + dz))) done++;
    }
    ok(p, done + "x " + mob[1] + " doguruldu");
    reopen(() => mobSpawnList(p, state.lastMobList.list || MOBS_HOSTILE, state.lastMobList.page));
  });
}

// ============================ INSAAT (BOLGE) ============================
function buildPanel(p) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  const info = a && b ? "§aHazir (Bolge: " + regionVol(a, b) + " blok)" : "§cPos1/Pos2 secilmedi";
  const f = new ActionFormData().title("§lInsaa - Bolge")
    .body("§7Once iki kose isaretle, sonra islem sec.\n§7Durum: " + info)
    .button("§aPOS1: BULUNDUGUM YER")
    .button("§aPOS2: BULUNDUGUM YER")
    .button("§eIKI KOSAYI DE BURAYA §8(1x1 mini bolge)")
    .button("§l§6BOLGEYI DOLDUR §8- blok sec")
    .button("§6ICI BOS DOLDUR (hollow) §8- kutu")
    .button("§6KABUK (outline) §8- sadece yuzey")
    .button("§6SADECE BOSLUKLARI DOLDUR (keep)")
    .button("§4YIKARAK DOLDUR (destroy)")
    .button("§cBOLGEYI TEMIZLE §8- hava yap")
    .button("§bSIVILARI TEMIZLE §8- su/lava sil")
    .button("§dSERBEST DEGIS-TIRIM §8- blok A -> blok B")
    .button("§7BOLGE BILGISI")
    .button("§7POS'LARI TEMIZLE")
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 13) { mainMenu(p); return; }
    if (s === 0) { state.pos1.set(p.id, loc(p)); ok(p, "POS1 = " + fmtCoords(loc(p))); buildPanel(p); }
    else if (s === 1) { state.pos2.set(p.id, loc(p)); ok(p, "POS2 = " + fmtCoords(loc(p))); buildPanel(p); }
    else if (s === 2) { state.pos1.set(p.id, loc(p)); const l = loc(p); state.pos2.set(p.id, { x: l.x, y: l.y + 1, z: l.z }); ok(p, "Mini bolge isaretlendi"); buildPanel(p); }
    else if (s >= 3 && s <= 7) {
      const modes = ["fill", "hollow", "outline", "keep", "destroy"];
      const mode = modes[s - 3];
      regionCheck(p, () => paletteMenu(p, block => regionFill(p, mode, block)));
    }
    else if (s === 8) { regionCheck(p, () => regionFill(p, "clear", "air")); }
    else if (s === 9) { regionCheck(p, () => regionClearLiquids(p)); }
    else if (s === 10) { regionReplaceFree(p); }
    else if (s === 11) { regionInfo(p); }
    else if (s === 12) { state.pos1.delete(p.id); state.pos2.delete(p.id); ok(p, "Isaretler temizlendi"); buildPanel(p); }
  });
}

function regionCheck(p, cb) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  if (!a || !b) { err(p, "Once POS1 ve POS2 isaretle!"); buildPanel(p); return; }
  const v = regionVol(a, b);
  if (v > 32768) { err(p, "Bolge cok buyuk: " + v + " blok (limit 32768)"); buildPanel(p); return; }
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
  if (vol > 32768) { err(p, "Bolge cok buyuk: " + vol + " blok (limit 32768)"); return; }
  const coords = x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2;
  let c = "fill " + coords + " " + block;
  if (mode === "hollow" || mode === "outline" || mode === "keep" || mode === "destroy") c += " " + mode;
  if (cmd(p, c)) ok(p, "Bolge islendi: " + vol + " blok -> " + block.replace("minecraft:", ""));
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
  ok(p, "Sivilar temizlendi");
  buildPanel(p);
}

function regionReplaceFree(p) {
  const f = new ModalFormData().title("Serbest Degistirme");
  f.textField("ESKI blok (bunu degistir):", "minecraft:stone");
  f.textField("YENI blok (bununla doldur):", "minecraft:air");
  showForm(p, f, r => {
    if (!r.formValues) { buildPanel(p); return; }
    const from = normId(String(r.formValues[0]).trim().toLowerCase());
    const to = normId(String(r.formValues[1]).trim().toLowerCase());
    if (!safeId(from) || !safeId(to)) { err(p, "Gecersiz blok adi (a-z, 0-9, _ kullan)"); buildPanel(p); return; }
    const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
    if (!a || !b) { err(p, "Once POS1 ve POS2 isaretle!"); buildPanel(p); return; }
    if (regionVol(a, b) > 32768) { err(p, "Bolge cok buyuk (limit 32768)"); buildPanel(p); return; }
    const x1 = Math.min(a.x, b.x), y1 = Math.min(a.y, b.y), z1 = Math.min(a.z, b.z);
    const x2 = Math.max(a.x, b.x), y2 = Math.max(a.y, b.y), z2 = Math.max(a.z, b.z);
    if (cmd(p, "fill " + x1 + " " + y1 + " " + z1 + " " + x2 + " " + y2 + " " + z2 + " " + to + " replace " + from)) {
      ok(p, from.replace("minecraft:", "") + " -> " + to.replace("minecraft:", ""));
    }
    buildPanel(p);
  });
}

function regionInfo(p) {
  const a = state.pos1.get(p.id), b = state.pos2.get(p.id);
  if (!a || !b) { err(p, "Once POS1 ve POS2 isaretle!"); buildPanel(p); return; }
  const dx = Math.abs(a.x - b.x) + 1, dy = Math.abs(a.y - b.y) + 1, dz = Math.abs(a.z - b.z) + 1;
  const f = new ActionFormData().title("§lBolge Bilgisi")
    .body(TAG + "\n§aPOS1: " + fmtCoords(a) + "\n§aPOS2: " + fmtCoords(b) + "\n" + TAG +
      "\n§7Genislik X: §f" + dx + "\n§7Yukseklik Y: §f" + dy + "\n§7Derinlik Z: §f" + dz +
      "\n§bToplam: §f" + (dx * dy * dz) + " blok\n" + TAG)
    .button("§8« Geri");
  showForm(p, f, () => buildPanel(p));
}

function paletteMenu(p, cb) {
  const last = state.lastBlock.get(p.id) || "stone";
  const f = new ActionFormData().title("§lBlok Paleti §7(" + BLOCKS.length + " blok)")
    .body("§7Son kullanilan: §f" + last.replace("minecraft:", ""));
  for (const bl of BLOCKS) f.button("§f" + bl);
  showForm(p, f, r => {
    if (r.selection === undefined || r.selection >= BLOCKS.length) { buildPanel(p); return; }
    const bl = BLOCKS[r.selection];
    state.lastBlock.set(p.id, bl);
    cb(normId(bl));
  });
}

// ============================ KITLER ============================
function kitsPanel(p) {
  const f = new ActionFormData().title("§lKitler")
    .body("§7Hazir donanim paketleri - envanterine eklenir.")
    .button("§bELMAS SETI §8- tam zirh + aletler")
    .button("§8NETHERIT SETI §8- en iyi donanim")
    .button("§eOKCU SETI §8- yay + tatarci + 128 ok")
    .button("§dUCUS SETI §8- elytra + 64 roket")
    .button("§7BASLANGIC SETI §8- demir + erzak")
    .button("§6KUTSAL SET §8- totem + altin elmalar")
    .button("§4AVCI SETI §8- savas erzagi")
    .button("§aXP PAKETI §8- 30 seviye + 1000 XP")
    .button("§8« Geri");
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
      ok(p, "Okcu seti verildi");
    } else if (s === 3) {
      cmd(p, "give @s elytra"); cmd(p, "give @s firework_rocket 64");
      ok(p, "Ucus seti verildi");
    } else if (s === 4) {
      for (const it of ["iron_sword", "iron_pickaxe", "iron_axe", "iron_shovel", "iron_helmet", "iron_chestplate", "iron_leggings", "iron_boots"]) cmd(p, "give @s " + it);
      cmd(p, "give @s bread 32"); cmd(p, "give @s torch 64"); cmd(p, "give @s oak_log 32");
      ok(p, "Baslangic seti verildi");
    } else if (s === 5) {
      cmd(p, "give @s totem_of_undying 2"); cmd(p, "give @s golden_apple 16"); cmd(p, "give @s enchanted_golden_apple 3");
      ok(p, "Kutsal set verildi");
    } else if (s === 6) {
      cmd(p, "give @s diamond_sword"); cmd(p, "give @s bow"); cmd(p, "give @s arrow 64");
      cmd(p, "give @s cooked_beef 32"); cmd(p, "give @s golden_carrot 16");
      ok(p, "Avci seti verildi");
    } else if (s === 7) {
      cmd(p, "xp 30L @s"); cmd(p, "xp 1000 @s");
      ok(p, "XP paketi verildi");
    }
    reopen(() => kitsPanel(p));
  });
}

// ============================ SPAWN ============================
function spawnPanel(p) {
  const f = new ActionFormData().title("§lSpawn")
    .body("§7Dogma noktalarini yonet.")
    .button("§aDUNYA SPAWN'INI BURAYA AL §8- herkes icin")
    .button("§bBENIM SPAWN'IMI BURAYA AL §8- sadece sen")
    .button("§eDUNYA SPAWN'INA GIT")
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 3) { mainMenu(p); return; }
    const l = loc(p);
    if (s === 0) { if (cmd(p, "setworldspawn " + l.x + " " + l.y + " " + l.z)) ok(p, "Dunya spawn'i: " + fmtCoords(l)); }
    else if (s === 1) { if (cmd(p, "spawnpoint @s " + l.x + " " + l.y + " " + l.z)) ok(p, "Senin spawn'in: " + fmtCoords(l)); }
    else if (s === 2) {
      let ws = null;
      try { ws = world.getDefaultSpawnLocation(); } catch (e) { }
      if (ws && typeof ws.x === "number") { if (cmd(p, "tp @s " + Math.floor(ws.x) + " " + Math.floor(ws.y) + " " + Math.floor(ws.z))) ok(p, "Spawn'a isinlandin"); }
      else err(p, "Spawn okunamadi");
    }
    reopen(() => spawnPanel(p));
  });
}

// ============================ BILGI ============================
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
  let body = TAG +
    "\n§7Operator: §f" + p.name +
    "\n§7Konum: " + fmtCoords(l) +
    "\n§7Boyut: " + dimName(p.dimension) +
    "\n§7Saat: " + clock +
    "\n" + TAG +
    "\n§7Oyuncu: §f" + players + "   §7Yer/esya: §f" + items + "   §7Diger varlik: §f" + ents +
    "\n" + TAG +
    "\n§7keepInventory: " + (grGet("keepInventory") ? "§aACIK" : "§cKAPALI") +
    " §7doMobSpawning: " + (grGet("doMobSpawning") ? "§aACIK" : "§cKAPALI") +
    "\n§7doDaylightCycle: " + (grGet("doDaylightCycle") ? "§aACIK" : "§cKAPALI") +
    " §7pvp: " + (grGet("pvp") ? "§aACIK" : "§cKAPALI") +
    "\n" + TAG +
    "\n§7Bolge: " + (a && b ? "§a(" + regionVol(a, b) + " blok isaretli)" : "§8isaretlenmedi");
  const f = new ActionFormData().title("§lDunya Durumu")
    .body(body)
    .button("§8« Geri");
  showForm(p, f, () => mainMenu(p));
}

// ============================ EKSTRA ============================
function extraPanel(p) {
  const f = new ActionFormData().title("§lEkstra Paketler")
    .body("§7Tek tikla hazir gucler.")
    .button("§9GECE GORUSU §8(5 dk)")
    .button("§aSUPER ZIPLAMA §8(5 dk, Seviye V)")
    .button("§bYAVAS DUSUS §8(5 dk)")
    .button("§eMADENCI PAKETI §8- haste + gece gorusu")
    .button("§cKACIS PAKETI §8- hiz + yavas dusus")
    .button("§4TITAN PAKETI §8- can + kalkan + direnc")
    .button("§3SUALTI PAKETI §8- su nefesi + guç kaynagi")
    .button("§6ATES KORUMASI §8(10 dk)")
    .button("§cTUM ETKILERI TEMIZLE")
    .button("§8« Geri");
  showForm(p, f, r => {
    const s = r.selection;
    if (s === undefined || s >= 9) { mainMenu(p); return; }
    if (s === 0) { if (cmd(p, "effect @s night_vision 300 0 true")) ok(p, "Gece gorusu: 5 dk"); }
    else if (s === 1) { if (cmd(p, "effect @s jump_boost 300 4 true")) ok(p, "Super ziplama: 5 dk"); }
    else if (s === 2) { if (cmd(p, "effect @s slow_falling 300 0 true")) ok(p, "Yavas dusus: 5 dk"); }
    else if (s === 3) {
      cmd(p, "effect @s haste 600 2 true"); cmd(p, "effect @s night_vision 600 0 true");
      ok(p, "Madenci paketi uygulandi");
    } else if (s === 4) {
      cmd(p, "effect @s speed 600 2 true"); cmd(p, "effect @s slow_falling 600 0 true");
      ok(p, "Kacis paketi uygulandi");
    } else if (s === 5) {
      cmd(p, "effect @s health_boost 600 3 true"); cmd(p, "effect @s absorption 600 3 true");
      cmd(p, "effect @s resistance 600 2 true");
      ok(p, "Titan paketi uygulandi");
    } else if (s === 6) {
      cmd(p, "effect @s water_breathing 600 0 true"); cmd(p, "effect @s conduit_power 600 0 true");
      ok(p, "Sualti paketi uygulandi");
    } else if (s === 7) { if (cmd(p, "effect @s fire_resistance 600 0 true")) ok(p, "Ates korumasi: 10 dk"); }
    else if (s === 8) { if (cmd(p, "effect @s clear")) ok(p, "Tum etkiler temizlendi"); }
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
    send(ev.player, P + "§7Hos geldin! Creative envanterinin §bEkipman§7 sekmesindeki §b§lADMIN KONSOLU§r§7 aracini eline al ve §fSAG TIKLA§7.");
  } catch (e) { }
});

console.warn("[AdminPanel] v1.0 yuklendi - MCPE 1.26.71.1");
