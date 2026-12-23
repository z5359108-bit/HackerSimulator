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
    val id: String, val name: String, val host: String, val security: Int,
    val minExploit: String?, val lootMin: Long, val lootMax: Long,
    val heatOnSuccess: Int, val xp: Long, val note: String,
    val services: List<String> = emptyList(),
    val banners: List<String> = emptyList(),
    val os: String = "Bilinmiyor",
    val encrypted: Boolean = false
) {
    val ip: String get() = host
}

data class MissionDef(
    val id: String, val title: String, val brief: String, val kind: String,
    val targetId: String?, val requiredLevel: Int, val reward: Long,
    val xp: Long, val story: Boolean, val chapter: Int
) {
    val desc: String get() = brief
}

data class AchievementDef(
    val id: String, val name: String, val desc: String, val secret: Boolean
)

data class SkillNode(
    val id: String, val tree: String, val name: String, val desc: String, val maxRank: Int
)

object ContentDB {

    val hardware: List<HardwareItem> = listOf(
        HardwareItem("cpu_entry", "Argus One — 4C/8T", "CPU", 400, 2, "Giriş seviyesi iş istasyonu işlemci."),
        HardwareItem("cpu_mid", "Argus Seven — 8C/16T", "CPU", 1200, 4, "Sessiz ve kararlı. Günlük operasyon yeterli."),
        HardwareItem("cpu_high", "Argus Nine — 16C/32T", "CPU", 3200, 7, "Çok çekirdekli; paralel oturumlar için ideal."),
        HardwareItem("cpu_top", "Argus X — 32C/64T", "CPU", 9000, 12, "İş istasyonu sınıfının tepesi. Fiyatı da öyle."),
        HardwareItem("ram_8", "DDR4 8 GB", "RAM", 300, 1, "Minimum gereksinim."),
        HardwareItem("ram_32", "DDR5 32 GB", "RAM", 1100, 3, "Büyük wordlist'ler ve çoklu oturum için."),
        HardwareItem("ram_128", "DDR5 128 GB ECC", "RAM", 4000, 6, "Veri merkezi çıkışlı. Kaynağı sorma."),
        HardwareItem("net_home", "Ev Bağlantısı 50 Mbps", "NET", 0, 1, "Varsayılan hat. İzlenebilirlik yüksek."),
        HardwareItem("net_fiber", "Fiber 1 Gbps", "NET", 900, 3, "Kararlı ve hızlı veri sızdırma."),
        HardwareItem("net_vpn", "OnionMesh VPN Katmanı", "NET", 2600, 6, "Trafik 7 düğümden geçer. Kaynak IP görünmez."),
        HardwareItem("net_sat", "LowProfile Uydu Hattı", "NET", 7500, 10, "Karada iz bırakmayan bağlantı."),
        HardwareItem("gpu_rig4", "HashRig 4x GPU", "GPU", 1500, 4, "Dört kartlı hash kırma düzeneği."),
        HardwareItem("gpu_rig12", "HashRig 12x GPU", "GPU", 5200, 9, "On iki kart. Elektrik faturası ayrı bir sorun."),
        HardwareItem("cool_liquid", "Sıvı Soğutma Devresi", "COOL", 800, 2, "Uzun oturumlarda kararlılık sağlar."),
        HardwareItem("cool_cryo", "Kriyojenik Soğutma", "COOL", 3000, 5, "Aşırı yük altında bile sessiz."),
        HardwareItem("psu_2000", "2000W Çift Hat PSU", "COOL", 1200, 3, "Tüm donanımı besleyen güç altyapısı.")
    )

    val software: List<SoftwareItem> = listOf(
        SoftwareItem("sw_portscanner", "PortRecon", "TOOL", 150, 1,
            "Servis ve sürüm tespiti. Taramada tüm portları açığa çıkarır.",
            listOf("ssh", "http", "db", "rdp", "voip", "scada", "iot")),
        SoftwareItem("sw_keylogger", "KeyTrace Agent", "TOOL", 600, 2,
            "Kök erişimi sonrası tuş vuruşu kaydı toplar.", listOf("http", "db")),
        SoftwareItem("sw_packet", "WireSnare", "TOOL", 800, 3,
            "Şifrelenmemiş trafiği yakalar, istihbarat kazandırır.", listOf("http", "voip", "iot")),
        SoftwareItem("sw_worm", "WormLoader", "TOOL", 2400, 5,
            "Kendi kendini kopyalayan yük. Botnet işe alımını hızlandırır.", listOf("http", "iot")),
        SoftwareItem("sw_exploit_basic", "GateCracker v1", "EXPLOIT", 500, 2,
            "Yamalanmamış SSH/HTTP servislerine karşı etkili.", listOf("ssh", "http")),
        SoftwareItem("sw_exploit_adv", "SpectreLeak v3", "EXPLOIT", 2000, 5,
            "Kurumsal savunmaları deler. DB/RDP/SIP kapsar.",
            listOf("ssh", "http", "db", "rdp", "voip")),
        SoftwareItem("sw_exploit_zero", "ZeroDawn 0-day", "EXPLOIT", 8000, 9,
            "Yamalanmamış açıklar. SCADA ve IoT dahil tüm kategoriler.",
            listOf("ssh", "http", "db", "rdp", "voip", "scada", "iot")),
        SoftwareItem("sw_cracker", "HashForge", "CRACK", 700, 3,
            "GPU hızlandırmalı hash kırıcı.", listOf("ssh", "db")),
        SoftwareItem("sw_cracker_rainbow", "RainbowVault", "CRACK", 1800, 5,
            "Önceden hesaplanmış milyarlarca hash tablosu.", listOf("ssh", "db", "rdp")),
        SoftwareItem("sw_botnet_master", "BotnetCore", "TOOL", 3000, 4,
            "Ele geçirilen sistemleri zombi ağına katar; pasif gelir üretir.",
            listOf("http", "iot", "voip")),
        SoftwareItem("sw_stealth_proxy", "ProxyMesh", "STEALTH", 1000, 3,
            "Oturum trafiğini zombi düğümlerinden geçirir; iz hızını düşürür."),
        SoftwareItem("sw_stealth_wipe", "LogShredder", "STEALTH", 1400, 4,
            "Saldırı sonrası log imzalarını sistematik olarak yok eder."),
        SoftwareItem("sw_av", "Aegis Defense", "AV", 900, 4,
            "Geri yönlü saldırılara karşı koruma; heat düşüşünü hızlandırır."),
        SoftwareItem("sw_rootkit", "RootHold", "STEALTH", 3600, 6,
            "Kalıcı çekirdek modülü. Ele geçen hedeflerin iz üretimini azaltır.")
    )

    val targets: List<TargetDef> = listOf(
        TargetDef(
            "t_transit", "MetroTrans — Biletleme Sunucusu", "fare-gw.metrot.tr", 1, null,
            100, 300, 4, 40,
            "Bakımsız eski biletleme düğümü. Yamanmamış servisler.",
            listOf("http", "ssh"),
            listOf("22/tcp   ssh   OpenSSH 7.6p1", "80/tcp   http   Apache 2.4.29"),
            "Ubuntu 18.04.5 LTS (kernel 4.15)"
        ),
        TargetDef(
            "t_library", "Kayaşehir Belediyesi — Kütüphane Otomasyonu", "kutuphane.kayasehir.bel.tr", 1, null,
            120, 350, 4, 45,
            "Kamu altyapısı. Zayıf parola politikası bildirimi var.",
            listOf("http", "ssh"),
            listOf("22/tcp   ssh   OpenSSH 8.2p1", "443/tcp  https  nginx 1.18.0"),
            "Ubuntu 20.04.6 LTS"
        ),
        TargetDef(
            "t_school", "Anadolu Koleji — Öğrenci Bilgi Sistemi", "obs.anadolukoleji.k12.tr", 2, null,
            200, 500, 6, 70,
            "Web uygulaması eski; kimlik doğrulama modülü 2019 sürümü.",
            listOf("http", "ssh"),
            listOf("22/tcp   ssh   OpenSSH 8.2p1", "443/tcp  https  Apache 2.4.41"),
            "Ubuntu 20.04 LTS"
        ),
        TargetDef(
            "t_cctv", "Vadi Sitesi — CCTV NVR Düğümü", "nvr.vadi-sitesi.local", 2, null,
            150, 420, 6, 60,
            "Fabrika varsayılan parolasıyla çalışan kayıt cihazı.",
            listOf("iot"),
            listOf("554/tcp  rtsp   HikVision RTSP 1.0", "8000/tcp sdk    DeviceSDK v2.6"),
            "Embedded Linux 3.10 (ARM)"
        ),
        TargetDef(
            "t_pos", "Efe Market Zinciri — POS Toplayıcı", "pos-hq.efemarket.com.tr", 2, "sw_exploit_basic",
            300, 700, 8, 90,
            "Şubelerden işlem toplayan merkezi kasa sunucusu.",
            listOf("http", "db"),
            listOf("443/tcp  https  Tomcat 9.0.41", "1433/tcp mssql  MSSQL 2017"),
            "Windows Server 2016 Standard"
        ),
        TargetDef(
            "t_prescription", "MediSağlık — E-Reçete Veritabanı", "db.medisaglik.com.tr", 3, "sw_exploit_basic",
            500, 1100, 10, 130,
            "Reçete ve hasta envanteri. Şifreli disk bölümü mevcut.",
            listOf("http", "db"),
            listOf("443/tcp  https  nginx 1.20.1", "3306/tcp mysql  MySQL 8.0.31"),
            "RHEL 8.6", encrypted = true
        ),
        TargetDef(
            "t_voip", "VoxTel — Çağrı Merkezi SIP Kümesi", "sip.voxtel.com.tr", 3, "sw_exploit_basic",
            450, 900, 9, 110,
            "SIP trafiği kısmen şifresiz. Dahili uzantı haritası sızdırılabilir.",
            listOf("voip", "http"),
            listOf("5060/tcp sip    Asterisk 16.2", "443/tcp  https  nginx 1.18.0"),
            "Debian 11 (bullseye)"
        ),
        TargetDef(
            "t_logistics", "Pusula Kargo — Rota Optimizasyonu", "routing.pusulakargo.com", 4, "sw_exploit_basic",
            800, 1600, 12, 170,
            "Filo rotaları ve teslim verisi. Üçüncü parti entegrasyonu zayıf.",
            listOf("http", "db"),
            listOf("443/tcp  https  HAProxy 2.2", "5432/tcp pgsql  PostgreSQL 13.4"),
            "Debian 10 (buster)"
        ),
        TargetDef(
            "t_archive", "Nova Yayıncılık — Yayın Arşivi", "arsiv.novamedia.tr", 4, "sw_exploit_adv",
            1000, 2000, 14, 200,
            "Sansürlü yayın kayıtları ve kurgu ham materyali.",
            listOf("http", "ssh"),
            listOf("22/tcp   ssh   OpenSSH 8.4p1", "443/tcp  https  nginx 1.21.3"),
            "Ubuntu 22.04 LTS"
        ),
        TargetDef(
            "t_parking", "KentPark — Otopark Ödeme Ağı", "pay.kentpark.local", 4, "sw_exploit_basic",
            700, 1500, 12, 150,
            "Kartsız ödeme altyapısı. Mutabakat servisi zayıf doğruluyor.",
            listOf("db", "http"),
            listOf("443/tcp  https  Tomcat 8.5.72", "1433/tcp mssql  MSSQL 2019"),
            "Windows Server 2019 Datacenter"
        ),
        TargetDef(
            "t_insurance", "Atlas Sigorta — Poliçe Yönetimi", "policer.atlassigorta.tr", 5, "sw_exploit_adv",
            1200, 2400, 16, 240,
            "Poliçe ve hasar kayıtları. RDP erişimi dahili ağa açık.",
            listOf("db", "rdp"),
            listOf("1433/tcp mssql  MSSQL 2019", "3389/tcp rdp    MS Terminal Services"),
            "Windows Server 2019"
        ),
        TargetDef(
            "t_hospital", "Meram Eğitim Hastanesi — HIS", "his.meram-saglik.gov.tr", 6, "sw_exploit_adv",
            1500, 3200, 20, 300,
            "Hasta bilgi sistemi. Etik sınırın dibinde; idari şema hedeflenebilir.",
            listOf("http", "db", "rdp"),
            listOf("443/tcp  https  nginx 1.20.2", "3306/tcp mysql  MySQL 8.0.28", "3389/tcp rdp    MS Terminal Services"),
            "RHEL 8.4", encrypted = true
        ),
        TargetDef(
            "t_gitlab", "Kodra Teknoloji — Kurumsal Git Sunucusu", "git.kodratech.com", 6, "sw_exploit_adv",
            1600, 3400, 18, 320,
            "Kaynak kod ve CI sırları. Rakiplere iyi para eder.",
            listOf("ssh", "http", "db"),
            listOf("22/tcp   ssh   OpenSSH 8.9p1", "443/tcp  https  GitLab 15.4", "5432/tcp pgsql  PostgreSQL 13.5"),
            "Ubuntu 22.04 LTS"
        ),
        TargetDef(
            "t_bank_branch", "Vega Bank — Şube Ağ Geçidi", "branch-gw.vegabank.tr", 7, "sw_exploit_adv",
            2200, 4600, 24, 380,
            "Şube ağını çekirdek bankacılık sistemine bağlayan geçit.",
            listOf("ssh", "db", "rdp"),
            listOf("22/tcp   ssh   OpenSSH 8.7p1", "1521/tcp oracle Oracle 19c", "3389/tcp rdp    MS Terminal Services"),
            "Oracle Linux 8.6", encrypted = true
        ),
        TargetDef(
            "t_social", "Connecta — Sosyal Ağ Veri Ambarı", "warehouse.connecta.app", 7, "sw_exploit_adv",
            2400, 5000, 22, 400,
            "Milyonlarca profil kaydı tek depoda. Erişim günlüğü sıkı.",
            listOf("http", "db"),
            listOf("443/tcp  https  Envoy 1.24", "5432/tcp pgsql  PostgreSQL 14.4"),
            "Ubuntu 22.04 LTS", encrypted = true
        ),
        TargetDef(
            "t_scada", "Helios Enerji — SCADA Anahtarı", "scada.heliosenerji.local", 8, "sw_exploit_zero",
            4000, 8000, 30, 560,
            "Dağıtım otomasyonu. Yanlış komut şehir ölçeğinde kesinti üretir.",
            listOf("scada", "ssh"),
            listOf("20000/tcp scada  Modbus/TCP", "22/tcp    ssh    OpenSSH 8.2p1"),
            "Debian 9 (stretch) — eski", encrypted = true
        ),
        TargetDef(
            "t_trading", "Vega Bank — Alım-Satım Motoru", "trading.vegabank.tr", 8, "sw_exploit_adv",
            3000, 6400, 28, 460,
            "Emir yönlendirme altyapısı. 3 saniyelik öngörü büyük para demek.",
            listOf("db", "rdp"),
            listOf("1521/tcp oracle Oracle 19c", "3389/tcp rdp    MS Terminal Services"),
            "Oracle Linux 8.6", encrypted = true
        ),
        TargetDef(
            "t_defense", "ASLAN Projesi — Savunma Lojistik Ağı", "log.aslan.mil.local", 9, "sw_exploit_zero",
            5000, 10000, 36, 700,
            "Konvoy planlama ağı. Trafik şifreli; kırılmaz değil ama pahalı.",
            listOf("ssh", "scada", "db"),
            listOf("22/tcp    ssh    OpenSSH 9.0p1", "20000/tcp scada  Modbus/TCP", "5432/tcp  pgsql  PostgreSQL 14"),
            "RHEL 9.0", encrypted = true
        ),
        TargetDef(
            "t_exchange", "KriptoX — Borsa Çekirdeği", "core.kriptox.exchange", 9, "sw_exploit_zero",
            5500, 11000, 34, 720,
            "Eşleştirme motoru ve soğuk cüzdan köprüsü.",
            listOf("db", "http", "rdp"),
            listOf("443/tcp  https  nginx 1.23.1", "5432/tcp pgsql  PostgreSQL 14.4", "3389/tcp rdp    MS Terminal Services"),
            "Windows Server 2022", encrypted = true
        ),
        TargetDef(
            "t_national", "Ulusal Siber Operasyon Merkezi — Ağ Geçidi", "ops-gw.usom.gov.local", 10, "sw_exploit_zero",
            6000, 12000, 40, 800,
            "Devlet seviyesi savunma. Bu kapıyı açmak geri dönüşsüz bir sinyaldir.",
            listOf("ssh", "db", "scada"),
            listOf("22/tcp    ssh    OpenSSH 9.2p1", "5432/tcp  pgsql  PostgreSQL 15", "20000/tcp scada  Modbus/TCP"),
            "RHEL 9.2 (hardened)", encrypted = true
        )
    )

    val missions: List<MissionDef> = listOf(
        MissionDef("m_s1", "Sıcak Açık",
            "İş kodu: OP-001. Broker 'Fenn' ilk testi gönderdi: MetroTrans biletleme sunucusuna sız, kayıt modülünü ele geçir. Başarı = güven. Başarısızlık = liste dışı.", "BREACH", "t_transit", 1, 350, 80, true, 1),
        MissionDef("m_s2", "Sessiz Kopya",
            "İş kodu: OP-002. Müşteri kimliği maskeli. Anadolu Koleji OBS kayıtlarının tam dökümü isteniyor. Teslim: veri arşivi. İz bırakma.", "DOWNLOAD", "t_school", 1, 600, 120, true, 2),
        MissionDef("m_s3", "POS Muhabbeti",
            "İş kodu: OP-003. Fenn'in kurumsal müşterisi rakip zincirin işlem hacmini bilmek istiyor. Efe Market POS toplayıcı oturumuna sız.", "BREACH", "t_pos", 2, 950, 170, true, 3),
        MissionDef("m_s4", "Reçete Hattı",
            "İş kodu: OP-004. MediSağlık e-reçete veritabanının şema dökümü isteniyor. DB şifreli; kırıcı olmadan gidemezsin. LogShredder önerilir.", "DOWNLOAD", "t_prescription", 3, 1500, 260, true, 4),
        MissionDef("m_s5", "Rota Haritası",
            "İş kodu: OP-005. Pusula Kargo rota optimizasyon sunucusundan filo planını çıkar. Müşteri lojistik sektöründen; ödeme anında.", "BREACH", "t_logistics", 4, 2300, 380, true, 5),
        MissionDef("m_s6", "Arşiv Isırığı",
            "İş kodu: OP-006. Nova Yayıncılık arşivinde duran iki kayıt satın alınmak isteniyor. Sadece indeks değil; ham materyal.", "DOWNLOAD", "t_archive", 5, 3200, 520, true, 6),
        MissionDef("m_s7", "Beyaz Oda",
            "İş kodu: OP-007. Hastane HIS'inin idari şeması isteniyor — hasta kayıtlarına dokunma, kural bu. Şifreli DB; escalate gerekir.", "BREACH", "t_hospital", 6, 4500, 700, true, 7),
        MissionDef("m_s8", "Çekirdek Erişimi",
            "İş kodu: OP-008. Fenn'in son teklifi: Vega Bank şube ağ geçidi. Bu iş bitince ağdaki sıralaman değişir — ikisi birden.", "BREACH", "t_bank_branch", 7, 7000, 1000, true, 8),
        MissionDef("m_c1", "Frilans OP-F01 — Hash Kurtarma",
            "Müşteri kurumsal arşiv parolasını kaybetti. HashForge veya RainbowVault gerekli. Teslim: düz metin parola.", "CRACK", null, 1, 250, 60, false, 0),
        MissionDef("m_c2", "Frilans OP-F02 — Dış Yüzey Taraması",
            "Bir firma kendi dış yüzeyini bilmiyor. Tarama raporu teslim et: açık portlar + servis sürümleri.", "SCAN", null, 1, 220, 55, false, 0),
        MissionDef("m_c3", "Frilans OP-F03 — Kimlik Toplama",
            "Sosyal mühendislik kampanyası tasarlanacak. Hedef kitleden kimlik bilgisi toplanacak. Materyal müşteriye teslim edilir.", "SOCIAL", null, 2, 700, 130, false, 0),
        MissionDef("m_c4", "Frilans OP-F04 — Commit Geçmişi",
            "Kodra Teknoloji Git sunucusundan özel depo geçmişi çekilecek. Depo listesi ekte.", "DOWNLOAD", "t_gitlab", 5, 2600, 430, false, 0),
        MissionDef("m_c5", "Frilans OP-F05 — Ödeme Mutabakatı",
            "KentPark ödeme ağının mutabakat kayıtları isteniyor. Zayıf doğrulama bildirimi mevcut.", "DOWNLOAD", "t_parking", 3, 1400, 250, false, 0),
        MissionDef("m_c6", "Frilans OP-F06 — Dahili Hat",
            "VoxTel çağrı merkezinde belirli bir dahili numaranın konuşma kayıtları isteniyor. SIP kümeye sız.", "BREACH", "t_voip", 3, 1600, 280, false, 0),
        MissionDef("m_c7", "Frilans OP-F07 — Emir Kuyruğu",
            "KriptoX borsa çekirdeğinin emir kuyruğuna erişim isteniyor. Şifreli; yüksek risk, yüksek ödeme.", "BREACH", "t_exchange", 8, 6500, 950, false, 0),
        MissionDef("m_c8", "Frilans OP-F08 — Pazar Görüşmesi",
            "Karanlık ağ pazar yerinde elindeki istihbaratı değerlendir. Teslim: satış geliri.", "SOCIAL", null, 4, 1800, 300, false, 0)
    )

    val achievements: List<AchievementDef> = listOf(
        AchievementDef("a_first_hack", "İlk Sızma", "İlk başarılı sızmanı tamamla.", false),
        AchievementDef("a_ten_hacks", "Operatör", "10 başarılı sızma tamamla.", false),
        AchievementDef("a_rich", "Nakit Akışı", "Toplam 50.000 ₵ kazan.", false),
        AchievementDef("a_ghost", "Gölge Protokol", "Heat 0 iken 10 sızma tamamla.", false),
        AchievementDef("a_cracker", "Kırıcı", "10 parola kır.", false),
        AchievementDef("a_gamer", "Otomasyon Ustası", "5 mini operasyon kazan.", false),
        AchievementDef("a_trader", "Piyasa Okuru", "Bitcoin al-sat ile 5.000 ₵ kâr et.", false),
        AchievementDef("a_story", "Ağ İçinde", "Hikâyenin 4. bölümünü bitir.", false),
        AchievementDef("a_legend", "Miras", "Hikâyenin sonuna kadar git.", true),
        AchievementDef("a_max_skill", "Uzmanlık", "Bir yetenek ağacında son rütbeye ulaş.", false),
        AchievementDef("a_survivor", "Sıkışmadan Çık", "Heat 90'dan kurtul.", true),
        AchievementDef("a_collector", "Tam Teşhir", "Tüm donanımı satın al.", false),
        AchievementDef("a_deep", "Temiz Operasyon", "Bir oturumda kök + tam ganimet + minimal izle çık.", false),
        AchievementDef("a_botnet", "Ağ Yöneticisi", "5 düğümlük botnet kur.", false),
        AchievementDef("a_agent", "Kırmızı Bant", "Ulusal Siber Operasyon Merkezi geçidini ele geçir.", true)
    )

    val skillTrees: List<SkillNode> = listOf(
        SkillNode("sk_c1", "Kriptografi", "Hash Analizi", "Kırma şansını %6 artırır.", 5),
        SkillNode("sk_c2", "Kriptografi", "Tuz Optimizasyonu", "HashForge etkisini %10 artırır.", 5),
        SkillNode("sk_c3", "Kriptografi", "İleri Matematik", "Tüm kırma işlemlerine bonus verir.", 5),
        SkillNode("sk_n1", "Ağ", "Hızlı Tarama", "Tarama süresini %20 kısaltır.", 5),
        SkillNode("sk_n2", "Ağ", "Sızma Teknikleri", "Sızma şansını %5 artırır.", 5),
        SkillNode("sk_n3", "Ağ", "Veri Uzmanlığı", "Ganimetin %8'i ekstra gelir.", 5),
        SkillNode("sk_s1", "Gizlilik", "Sessiz Operasyon", "Heat artışını %8 azaltır.", 5),
        SkillNode("sk_s2", "Gizlilik", "Log Hijyeni", "Heat düşüşü %15 hızlanır.", 5),
        SkillNode("sk_s3", "Gizlilik", "Kaynak Maskeleme", "Baskın şansını %20 azaltır.", 5),
        SkillNode("sk_o1", "Sosyal", "Müşteri Yönetimi", "Frilans ödüllerini %10 artırır.", 5),
        SkillNode("sk_o2", "Sosyal", "İkna", "Kimlik toplama başarısını artırır.", 5),
        SkillNode("sk_o3", "Sosyal", "Şebeke", "Görev XP'sini %10 artırır.", 5)
    )

    fun skill(id: String): SkillNode? = skillTrees.firstOrNull { it.id == id }
    fun target(id: String): TargetDef? = targets.firstOrNull { it.id == id }
    fun mission(id: String): MissionDef? = missions.firstOrNull { it.id == id }
    fun hardware(id: String): HardwareItem? = hardware.firstOrNull { it.id == id }
    fun software(id: String): SoftwareItem? = software.firstOrNull { it.id == id }
}
