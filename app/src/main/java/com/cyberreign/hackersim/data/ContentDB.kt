package com.cyberreign.hackersim.data

data class HardwareItem(
    val id: String, val name: String, val category: String,
    val price: Long, val power: Int, val desc: String
)

data class SoftwareItem(
    val id: String, val name: String, val kind: String,
    val price: Long, val power: Int, val desc: String,
    val worksOn: List<String> = emptyList()
)

data class TargetDef(
    val id: String, val name: String, val ip: String, val security: Int,
    val minExploit: String?, val lootMin: Long, val lootMax: Long,
    val heatOnSuccess: Int, val xp: Long, val flavor: String,
    val services: List<String> = emptyList(),
    val encrypted: Boolean = false
)

data class MissionDef(
    val id: String, val title: String, val desc: String, val kind: String,
    val targetId: String?, val requiredLevel: Int, val reward: Long,
    val xp: Long, val story: Boolean, val chapter: Int
)

data class AchievementDef(
    val id: String, val name: String, val desc: String, val secret: Boolean
)

data class SkillNode(
    val id: String, val tree: String, val name: String, val desc: String, val maxRank: Int
)

object ContentDB {

    val hardware: List<HardwareItem> = listOf(
        HardwareItem("cpu_neon", "NeonCore i3", "CPU", 400, 2, "Başlangıç seviye işlemci. Fan sesi çok tanıdık."),
        HardwareItem("cpu_vortex", "Vortex R5", "CPU", 1200, 4, "Sessiz, hızlı, güvenilir."),
        HardwareItem("cpu_hydra", "Hydra X9", "CPU", 3200, 7, "Çok çekirdekli canavar. Paralel saldırılar için ideal."),
        HardwareItem("cpu_quantum", "Quantum Q1", "CPU", 9000, 12, "Kuantum mimari. Bu makine düşünmeye başlayacak."),
        HardwareItem("ram_basics", "8 GB DDR4", "RAM", 300, 1, "İşini görür. Zar zor."),
        HardwareItem("ram_pro", "32 GB DDR5", "RAM", 1100, 3, "Büyük wordlist'ler için gerekli."),
        HardwareItem("ram_titan", "128 GB ECC", "RAM", 4000, 6, "Bir veri merkezinden sökülmüş. Kimse sormadı."),
        HardwareItem("net_home", "Ev ADSL", "NET", 0, 1, "Varsayılan bağlantı. Ping yüksek, emniyet düşük."),
        HardwareItem("net_fiber", "Fiber 1G", "NET", 900, 3, "Kararlı ve hızlı veri sızdırma."),
        HardwareItem("net_vpn", "OnionMesh VPN", "NET", 2600, 6, "Trafik 7 düğümden geçer. Takip edilemez."),
        HardwareItem("net_sat", "GhostSat Uplink", "NET", 7500, 10, "Uydu bağlantısı. İz sürülemez."),
        HardwareItem("gpu_rig", "BruteForce Rig", "GPU", 1500, 4, "Hash kırmak için tasarlanmış 4 kartlı düzenek."),
        HardwareItem("gpu_matrix", "MatrixArray 12", "GPU", 5200, 9, "12 kart. Elektrik faturası ayrı bir kabus."),
        HardwareItem("cool_liquid", "Sıvı Soğutma", "COOL", 800, 2, "Rig'i ateşten korur."),
        HardwareItem("cool_cryo", "Kriyo Soğutucu", "COOL", 3000, 5, "Oda sıcaklığı birkaç grup düştü."),
        HardwareItem("psu_goliath", "Goliath 2000W", "COOL", 1200, 3, "Her şeyi besleyen güç kaynağı.")
    )

    val software: List<SoftwareItem> = listOf(
        SoftwareItem("sw_portscanner", "PortKesici", "TOOL", 150, 1, "Taramada tüm portları ve servisleri açığa çıkarır.", listOf("ssh", "http", "db", "rdp", "voip", "scada", "iot")),
        SoftwareItem("sw_keylogger", "SessizKulak", "TOOL", 600, 2, "Kök erişimi sonrası ekstra istihbarat toplar.", listOf("http", "db")),
        SoftwareItem("sw_packet", "PaketAvcısı", "TOOL", 800, 3, "Şifrelenmemiş trafiği yakalar, intel kazandırır.", listOf("http", "voip", "iot")),
        SoftwareItem("sw_worm", "Solucan Kit", "TOOL", 2400, 5, "Kendini kopyalayan yük. Botnet işe alımını hızlandırır.", listOf("http", "iot")),
        SoftwareItem("sw_exploit_basic", "Kapı Kırıcı v1", "EXPLOIT", 500, 2, "Basit savunmaları aşar. ssh/http servislerinde etkili.", listOf("ssh", "http")),
        SoftwareItem("sw_exploit_adv", "SpectreBreak v3", "EXPLOIT", 2000, 5, "Kurumsal savunmaları deler. db/rdp/voip dahil.", listOf("ssh", "http", "db", "rdp", "voip")),
        SoftwareItem("sw_exploit_zero", "GünBirligi (0-day)", "EXPLOIT", 8000, 9, "Hiç yamalanmamış açıklar. SCADA ve IoT dahil her şey.", listOf("ssh", "http", "db", "rdp", "voip", "scada", "iot")),
        SoftwareItem("sw_cracker", "HashLok", "CRACK", 700, 3, "Şifre hash'lerini kırmak için GPU hızlandırmalı.", listOf("ssh", "db")),
        SoftwareItem("sw_cracker_rainbow", "Gökkuşağı Atlası", "CRACK", 1800, 5, "Milyarlarca önceden hesaplanmış hash.", listOf("ssh", "db", "rdp")),
        SoftwareItem("sw_botnet_master", "BotnetKit", "TOOL", 3000, 4, "Ele geçirdiğin sistemleri zombi ağına katar. Pasif gelir.", listOf("http", "iot", "voip")),
        SoftwareItem("sw_stealth_proxy", "HayaletProxy", "STEALTH", 1000, 3, "Saldırı trafiğini zombilerden geçirir, iz hızını düşürür."),
        SoftwareItem("sw_stealth_wipe", "LogSilici", "STEALTH", 1400, 4, "Saldırı sonrası izleri sistematik yok eder."),
        SoftwareItem("sw_av", "KalkanEder", "AV", 900, 4, "Geri saldırılardan korur, heat düşüşünü hızlandırır."),
        SoftwareItem("sw_rootkit", "DerinKök", "STEALTH", 3600, 6, "Kalıcı arka kapı. Ele geçen hedefler daha az heat üretir.")
    )

    val targets: List<TargetDef> = listOf(
        TargetDef("t_kasaba", "Kasaba Kütüphanesi", "10.0.4.12", 1, null, 100, 300, 4, 40,
            "Geç kalan kitap cezaları digital çağda da var.", listOf("http", "ssh")),
        TargetDef("t_okul", "Vefa Lisesi Öğrenci Sistemi", "10.1.7.30", 2, null, 200, 500, 6, 70,
            "Notları değiştirmek yasal değil... bizim oyunumuzda bile.", listOf("http", "ssh")),
        TargetDef("t_kafe", "Wi-Fi Kafe Kasası", "10.2.3.44", 2, "sw_exploit_basic", 300, 700, 8, 90,
            "Ücretsiz çay kuponları sonsuz.", listOf("http", "iot")),
        TargetDef("t_akilli_ev", "Akıllı Ev Hub'ı", "10.2.8.71", 2, null, 150, 400, 6, 60,
            "Birinin termostatı senin botnet adayın.", listOf("iot")),
        TargetDef("t_eczane", "Eczane Envanter DB", "10.3.9.8", 3, "sw_exploit_basic", 500, 1100, 10, 130,
            "Reçete verileri karaborsada değerli.", listOf("http", "db"), encrypted = true),
        TargetDef("t_voip", "Çağrı Merkezi VOIP", "10.3.4.61", 3, "sw_exploit_basic", 450, 900, 9, 110,
            "Sohbetler dinlenmeye açık. Sadece dikkatli dinle.", listOf("voip", "http")),
        TargetDef("t_lojistik", "Lojistik Takip Sunucusu", "10.4.2.19", 4, "sw_exploit_basic", 800, 1600, 12, 170,
            "Kamyonların nerede olduğunu bilmek güçtür.", listOf("http", "db")),
        TargetDef("t_media", "Yerel TV Arşivi", "10.5.6.1", 4, "sw_exploit_adv", 1000, 2000, 14, 200,
            "Arşivde kirli çamaşırlar var.", listOf("http", "ssh")),
        TargetDef("t_otopark", "Şehir Otopark Ödemeleri", "10.5.2.40", 4, "sw_exploit_basic", 700, 1500, 12, 150,
            "Kartsız kalan her araç küçük bir gelir.", listOf("db", "http")),
        TargetDef("t_doviz_ofisi", "Döviz Ofisi Terminali", "10.6.5.12", 5, "sw_exploit_adv", 1200, 2400, 16, 240,
            "Kur farkı oyunları kimseye görünmez.", listOf("db", "rdp")),
        TargetDef("t_hastane", "Devlet Hastanesi Ağı", "10.6.1.100", 6, "sw_exploit_adv", 1500, 3200, 20, 300,
            "Etik sınırın dibinde duruyorsun.", listOf("http", "db", "rdp"), encrypted = true),
        TargetDef("t_yazilim", "Yazılım Şirketi Git Sunucusu", "10.12.2.31", 6, "sw_exploit_adv", 1600, 3400, 18, 320,
            "Kaynak kodları rakiplere iyi para eder.", listOf("ssh", "http", "db")),
        TargetDef("t_bank_sub", "Merkez Bankası Şube", "10.7.4.55", 7, "sw_exploit_adv", 2200, 4600, 24, 380,
            "Şube ağı kurumsal çekirdeğe köprü.", listOf("ssh", "db", "rdp"), encrypted = true),
        TargetDef("t_sosyal", "Sosyal Ağ Veri Merkezi", "10.14.3.88", 7, "sw_exploit_adv", 2400, 5000, 22, 400,
            "Milyonlarca profil tek sunucuda.", listOf("http", "db"), encrypted = true),
        TargetDef("t_enerji", "Enerji Dağıtım SCADA", "10.13.7.5", 8, "sw_exploit_zero", 4000, 8000, 30, 560,
            "Bir şehrin ışıklarını söndürebilirsin.", listOf("scada", "ssh"), encrypted = true),
        TargetDef("t_doviz", "Döviz Alım Sunucusu", "10.8.3.2", 8, "sw_exploit_adv", 3000, 6400, 28, 460,
            "Piyasa emirlerini 3 saniye önceden görmek...", listOf("db", "rdp"), encrypted = true),
        TargetDef("t_askeri", "Askeri Lojistik Ağı", "10.10.1.4", 9, "sw_exploit_zero", 5000, 10000, 36, 700,
            "Konvoy rotaları şifreli ama kırılmaz değil.", listOf("ssh", "scada", "db"), encrypted = true),
        TargetDef("t_kripto", "Kripto Borsa Çekirdeği", "10.11.4.77", 9, "sw_exploit_zero", 5500, 11000, 34, 720,
            "Soğuk cüzdanlar sıcak para demek.", listOf("db", "http", "rdp"), encrypted = true),
        TargetDef("t_guvenlik", "Ulusal Güvenlik Ajansı", "10.9.9.9", 10, "sw_exploit_zero", 6000, 12000, 40, 800,
            "Bu kapıyı açarsan geri dönüş yok.", listOf("ssh", "db", "scada"), encrypted = true)
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("m_s1", "İlk Kırılım", "Kasaba kütüphanesine sızs ve kayıt sunucusunu ele geçir. Bu senin işe alım sınavın.", "BREACH", "t_kasaba", 1, 350, 80, true, 1),
        MissionDef("m_s2", "Not Defteri", "Bir lise sistemindeki akademik kayıtları indir. Müşteri bir 'eğitim danışmanı'.", "DOWNLOAD", "t_okul", 1, 600, 120, true, 2),
        MissionDef("m_s3", "Caydırıcı", "Wi-Fi kafedeki kasa sistemine sız, müşteri rakip kafe sahibi.", "BREACH", "t_kafe", 2, 950, 170, true, 3),
        MissionDef("m_s4", "Reçete Kaçakları", "Eczane envanter verilerini çıkar. Veritabanı şifreli, kırıcı lazım.", "DOWNLOAD", "t_eczane", 3, 1500, 260, true, 4),
        MissionDef("m_s5", "Hayalet Konvoy", "Lojistik sunucusundaki rota verilerini sızdır.", "BREACH", "t_lojistik", 4, 2300, 380, true, 5),
        MissionDef("m_s6", "Arşiv Canavarı", "TV arşivinden sansürlü kayıtları çıkar.", "DOWNLOAD", "t_media", 5, 3200, 520, true, 6),
        MissionDef("m_s7", "Beyaz Önlük", "Hastane ağına sız, idari şemayı ele geçir. Şifreli db, dikkat.", "BREACH", "t_hastane", 6, 4500, 700, true, 7),
        MissionDef("m_s8", "Çekirdek Deliği", "Banka şube ağından çekirdek köprüyü ele geçir. Bu iş seni efsane yapar.", "BREACH", "t_bank_sub", 7, 7000, 1000, true, 8),
        MissionDef("m_c1", "Frilans: Şifre Kır", "Bir müşteri eski dosyasının şifresini unutmuş. HashLok lazım.", "CRACK", null, 1, 250, 60, false, 0),
        MissionDef("m_c2", "Frilans: Port Taraması", "Bir şirket kendi açık portlarını bilmiyor. Sen bul.", "SCAN", null, 1, 220, 55, false, 0),
        MissionDef("m_c3", "Frilans: Kimlik Avı", "Sosyal mühendislik e-postası hazırla ve kimlik bilgilerini topla.", "SOCIAL", null, 2, 700, 130, false, 0),
        MissionDef("m_c4", "Frilans: Veri Sızıntısı", "Yazılım şirketinin Git sunucusundan commit geçmişini çek.", "DOWNLOAD", "t_yazilim", 5, 2600, 430, false, 0),
        MissionDef("m_c5", "Frilans: Otopark Sızıntısı", "Şehir otoparkının ödeme kayıtlarını istiyorlar.", "DOWNLOAD", "t_otopark", 3, 1400, 250, false, 0),
        MissionDef("m_c6", "Frilans: VOIP Dinleme", "Çağrı merkezinde bir 'iç ses' arıyorlar.", "BREACH", "t_voip", 3, 1600, 280, false, 0),
        MissionDef("m_c7", "Frilans: Borsa Kuyruğu", "Kripto borsanın emir kuyruğuna göz at. Şifreli, zor iş.", "BREACH", "t_kripto", 8, 6500, 950, false, 0),
        MissionDef("m_c8", "Frilans: Kara Borsa", "Karanlık ağ pazar yerinde bilgini sat.", "SOCIAL", null, 4, 1800, 300, false, 0)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("a_first_hack", "Merhaba Dünya", "İlk başarılı sızmanı tamamla.", false),
        AchievementDef("a_ten_hacks", "Alışkanlık", "10 başarılı sızma yap.", false),
        AchievementDef("a_rich", "Para Basan Klavye", "Toplam 50.000 ₵ kazan.", false),
        AchievementDef("a_ghost", "Hayalet", "Heat 0 iken 10 sızma yap.", false),
        AchievementDef("a_cracker", "Hash Katili", "10 şifre kır.", false),
        AchievementDef("a_gamer", "Mini Oyun Ustası", "5 mini oyun kazan.", false),
        AchievementDef("a_trader", "Borsa Balmumu", "Bitcoin al-sat ile 5.000 ₵ kâr et.", false),
        AchievementDef("a_story", "Hikâye Takipçisi", "Hikâyenin 4. bölümünü bitir.", false),
        AchievementDef("a_legend", "Efsane", "Hikâyenin sonuna kadar git.", true),
        AchievementDef("a_max_skill", "Zirve", "Bir yetenek ağacında son rütbeleş.", false),
        AchievementDef("a_survivor", "Kurt Hayatta Kalır", "Heat 90'dan kurtul.", true),
        AchievementDef("a_collector", "Koleksiyoner", "Tüm donanımı satın al.", false),
        AchievementDef("a_deep", "Derin Sızma", "Bir oturumda kök erişimi + tam ganimet + temiz çıkış yap.", false),
        AchievementDef("a_botnet", "Ağın Efendisi", "5 zombilik botnet kur.", false),
        AchievementDef("a_agent", "Ajan Sıfır", "Ulusal Güvenlik Ajansı'nı ele geçir.", true)
    )

    val skillTrees: List<SkillNode> = listOf(
        SkillNode("sk_c1", "Kriptografi", "HashGözü", "Kırma şansını %6 artırır.", 5),
        SkillNode("sk_c2", "Kriptografi", "Tuz Uzmanı", "HashLok etkisini %10 artırır.", 5),
        SkillNode("sk_c3", "Kriptografi", "Kuantum Zihni", "Tüm kırma işlemlerine bonus verir.", 5),
        SkillNode("sk_n1", "Ağ", "PortFırtınası", "Tarama süresini %20 kısaltır.", 5),
        SkillNode("sk_n2", "Ağ", "Sızma Ustası", "Sızma şansını %5 artırır.", 5),
        SkillNode("sk_n3", "Ağ", "Kök Erişimi", "Ganimetin %8'i ekstra gelir.", 5),
        SkillNode("sk_s1", "Gizlilik", "Sessiz Adım", "Heat artışını %8 azaltır.", 5),
        SkillNode("sk_s2", "Gizlilik", "Log Fısıltısı", "Heat düşüşü %15 hızlanır.", 5),
        SkillNode("sk_s3", "Gizlilik", "Kayıp Kişi", "Baskın şansını %20 azaltır.", 5),
        SkillNode("sk_o1", "Sosyal", "Güler Yüz", "Frilans ödüllerini %10 artırır.", 5),
        SkillNode("sk_o2", "Sosyal", "Bal Küpü", "Kimlik avı başarısını artırır.", 5),
        SkillNode("sk_o3", "Sosyal", "Şebeke", "Görev XP'sini %10 artırır.", 5)
    )

    fun skill(id: String): SkillNode? = skillTrees.firstOrNull { it.id == id }
    fun target(id: String): TargetDef? = targets.firstOrNull { it.id == id }
    fun mission(id: String): MissionDef? = missions.firstOrNull { it.id == id }
    fun hardware(id: String): HardwareItem? = hardware.firstOrNull { it.id == id }
    fun software(id: String): SoftwareItem? = software.firstOrNull { it.id == id }
}
