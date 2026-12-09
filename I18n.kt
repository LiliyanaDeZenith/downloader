package id.netleszetsu.app

/**
 * Teks aplikasi, 4 bahasa. Format per baris: kunci | Indonesia (gaul) | English | Jawa | Sunda
 * Tambah bahasa baru = tambah satu kolom di tiap baris + satu kode di `langs`.
 * JANGAN pake tanda dolar atau karakter pipa di dalam teks.
 */
object I18n {
    val langs = listOf("id", "en", "jv", "su")
    val names = listOf("Bahasa Indonesia (gaul)", "English", "Basa Jawa", "Basa Sunda")

    private val map: Map<String, List<String>> = TABLE.lines().filter { it.contains("|") }.associate { l ->
        val p = l.split("|").map { it.trim() }
        p[0] to p.drop(1)
    }

    fun get(lang: String, key: String): String {
        val v = map[key] ?: return key
        val i = langs.indexOf(lang).coerceAtLeast(0)
        return v.getOrNull(i)?.takeIf { it.isNotEmpty() } ?: v[0]
    }

    private const val TABLE = """
welcome | Selamat datang di apk Netleszetsu | Welcome to the Netleszetsu app | Sugeng rawuh ing apk Netleszetsu | Wilujeng sumping di apk Netleszetsu
welcome_sub | Download TikTok tanpa ribet, tanpa watermark, tanpa drama | TikTok downloads without the hassle, the watermark or the drama | Download TikTok gampang, tanpa watermark, tanpa drama | Ngunduh TikTok gampil, tanpa watermark, tanpa drama
start | Gas masuk | Let's go | Ayo mlebu | Hayu lebet
auth_sub | Login dulu biar makin asik, bro | Log in first to unlock the fun | Mlebu disik ben tambah seru | Lebet heula supaya leuwih seru
login | Masuk | Log in | Mlebu | Lebet
register | Daftar | Sign up | Daftar | Daptar
username | Username lo | Your username | Username panjenengan | Username anjeun
password | Password | Password | Sandi | Kecap sandi
e_user | Username minimal 3 huruf ya | Username needs at least 3 characters | Username minimal 3 huruf | Username sahenteuna 3 hurup
e_pass | Password minimal 6 karakter, bro | Password needs at least 6 characters | Sandi minimal 6 karakter | Kecap sandi sahenteuna 6 karakter
e_wrong | Username atau password salah, coba lagi | Wrong username or password, try again | Username utawa sandi salah, coba maneh | Username atawa kecap sandi salah, cobian deui
e_exists | Username udah dipake orang, cari yang lain | That username is taken, pick another | Username wis dienggo wong, golek liyane | Username geus dipaké, pilih nu sanés
e_link | Link TikTok-nya kurang valid nih | That doesn't look like a TikTok link | Link TikTok-e kurang bener iki | Link TikTok-na kurang bener
e_limit | Server lagi rame, tunggu bentar terus coba lagi | Server is busy, wait a sec and retry | Server lagi rame, enteni sedhela terus coba maneh | Server keur rame, antosan sakedap terus cobian deui
e_net | Koneksi lagi ngambek, cek internet lo | Connection hiccup, check your internet | Koneksi lagi ngambek, cek internet | Koneksi keur ngambek, pariksa internét
hello | Halo | Hi | Halo | Halo
home_hint | Tempel link TikTok lo di sini | Paste your TikTok link here | Tempel link TikTok ing kene | Tempelkeun link TikTok di dieu
check | Cek link | Check link | Cek link | Cek link
checking | Lagi ngecek... | Checking... | Lagi ngecek... | Keur ngecek...
video | Video | Video | Video | Video
audio | Audio | Audio | Audio | Audio
dl_video | Download video tanpa watermark | Download video, no watermark | Download video tanpa watermark | Unduh video tanpa watermark
dl_hd | Download versi HD | Download HD version | Download versi HD | Unduh versi HD
dl_audio | Download audio MP3 | Download MP3 audio | Download audio MP3 | Unduh audio MP3
saving | Lagi nyimpen | Saving | Lagi nyimpen | Keur nyimpen
saved | Mantap! Udah kesimpen di galeri lo | Nice! Saved to your gallery | Mantap! Wis kesimpen ing galeri | Mantap! Geus kasimpen di galeri
song | Lagu di video ini | Song in this video | Lagu ing video iki | Lagu dina video ieu
song_unknown | TikTok nggak nyantumin judul lagu | TikTok did not list a song title | TikTok ora nyantumake judul lagu | TikTok teu nyantumkeun judul lagu
recognize | Kenali lagu pake AudD | Identify the song with AudD | Kenali lagu nganggo AudD | Pikenal lagu maké AudD
song_none | Lagunya nggak ketemu, coba lagi | Could not find the song, try again | Lagune ora ketemu, coba maneh | Lagu na teu kapanggih, cobian deui
song_token | Isi token AudD dulu di menu Privasi | Add your AudD token in Privacy first | Isi token AudD disik ing menu Privasi | Eusian token AudD heula di menu Privasi
comments | Baca komentar | Read comments | Woco komentar | Baca komentar
no_comments | Belum ada komentar | No comments yet | Durung ana komentar | Acan aya komentar
more | Muat lagi | Load more | Muat maneh | Muat deui
nav_home | Beranda | Home | Ngarep | Imah
nav_history | Riwayat | History | Riwayat | Riwayat
nav_settings | Setelan | Settings | Setelan | Setélan
profile | Profil | Profile | Profil | Profil
notif | Notifikasi | Notifications | Notifikasi | Notifikasi
privacy | Privasi | Privacy | Privasi | Privasi
history | Riwayat | History | Riwayat | Riwayat
license | License | License | License | License
language | Bahasa | Language | Basa | Basa
announce | Pemberitahuan | Announcements | Pemberitahuan | Béwara
about | Tentang | About | Babagan | Ngeunaan
effects | Efek | Effects | Efek | Éfék
effects_sub | Animasi dan efek visual biar makin hidup | Animations and visual effects | Animasi lan efek visual | Animasi jeung éfék visual
theme | Tema | Theme | Tema | Téma
mode | Mode tampilan | Display mode | Mode tampilan | Mode tampilan
mode_system | Ikut sistem | System | Manut sistem | Nurutkeun sistem
mode_light | Terang | Light | Padhang | Caang
mode_dark | Gelap | Dark | Peteng | Poék
theme_claude | Claude | Claude | Claude | Claude
theme_ios | iOS | iOS | iOS | iOS
theme_android | Android | Android | Android | Android
theme_pc | PC | PC | PC | PC
logout | Keluar | Log out | Metu | Kaluar
logout_ask | Yakin mau keluar dari akun? | Sure you want to log out? | Yakin arep metu saka akun? | Yakin rék kaluar tina akun?
yes | Iya | Yes | Iya | Muhun
no | Batal | Cancel | Batal | Bolay
profile_name | Nama tampilan | Display name | Jeneng tampilan | Ngaran tampilan
profile_bio | Bio | Bio | Bio | Bio
change_avatar | Ganti foto | Change photo | Ganti foto | Ganti poto
change_banner | Ganti banner | Change banner | Ganti banner | Ganti banner
save | Simpen | Save | Simpen | Simpen
profile_saved | Profil udah kesimpen | Profile saved | Profil wis kesimpen | Profil geus kasimpen
n_done | Notif kalo download kelar | Notify when a download finishes | Kabari yen download rampung | Béré nyaho lamun unduh anggeus
n_vib | Getar pas download kelar | Vibrate when done | Gumeter yen rampung | Geter lamun anggeus
n_test | Tes notifikasi | Test notification | Tes notifikasi | Tés notifikasi
n_title | Download kelar! | Download done! | Download rampung! | Unduh anggeus!
n_body | File lo udah masuk galeri | Your file is in the gallery | File-mu wis mlebu galeri | File anjeun geus asup galeri
p_hist | Simpen riwayat download | Keep download history | Simpen riwayat download | Simpen riwayat unduh
p_clear | Hapus semua riwayat | Clear all history | Busak kabeh riwayat | Hapus sakabéh riwayat
p_token | Token AudD (opsional, buat kenali lagu) | AudD token (optional, for song ID) | Token AudD (opsional, kanggo kenali lagu) | Token AudD (opsional, pikeun kenal lagu)
p_note | Data akun, setelan, dan riwayat lo cuma disimpen di HP ini. Pas ngecek link, link-nya dikirim ke server downloader pihak ketiga. | Your account, settings and history stay on this phone. When you check a link, it is sent to a third-party downloader server. | Data akun, setelan, lan riwayat mung disimpen ing HP iki. Nalika ngecek link, link-e dikirim menyang server downloader pihak ketiga. | Data akun, setélan, jeung riwayat ngan disimpen di HP ieu. Basa ngecek link, link-na dikirim ka server downloader pihak katilu.
p_delete | Hapus akun gue | Delete my account | Busak akunku | Hapus akun kuring
p_delete_ask | Akun dan semua datanya bakal kehapus permanen. Lanjut? | Your account and all its data will be deleted for good. Continue? | Akun lan kabeh datane bakal kebusak permanen. Terusake? | Akun jeung sakabéh datana bakal kahapus permanén. Teraskeun?
h_empty | Belum ada riwayat, yuk download dulu | No history yet, go download something | Durung ana riwayat, ayo download disik | Acan aya riwayat, hayu unduh heula
h_open | Buka file | Open file | Buka file | Buka file
h_again | Cek lagi | Check again | Cek maneh | Cek deui
h_noapp | Nggak ada aplikasi buat buka file ini | No app can open this file | Ora ana aplikasi kanggo mbukak file iki | Teu aya aplikasi pikeun muka file ieu
delete | Hapus | Delete | Busak | Hapus
l_status | Status license lo | Your license status | Status license | Status license
l_free | Free | Free | Free | Free
l_pro | Pro | Pro | Pro | Pro
l_key | Kode license | License code | Kode license | Kode license
l_activate | Aktifin | Activate | Aktifake | Aktifkeun
l_ok | License aktif, makasih bro! | License active, thanks! | License aktif, matur nuwun! | License aktif, hatur nuhun!
l_bad | Kode license nggak valid | Invalid license code | Kode license ora valid | Kode license teu valid
l_oss | Lisensi open source | Open source licenses | Lisensi open source | Lisénsi open source
l_terms | Apk ini gratis buat dipake pribadi. Download cuma buat konten milik lo atau yang udah dapet izin dari kreatornya ya. | Free for personal use. Only download content you own or have permission to save. | Apk iki gratis kanggo pribadi. Download mung kanggo konten darbekmu utawa sing wis oleh idin saka kreatore. | Apk ieu gratis pikeun pribadi. Unduh ngan pikeun eusi milik anjeun atawa nu geus diidinan ku kreatorna.
ann1_t | Selamat datang! | Welcome! | Sugeng rawuh! | Wilujeng sumping!
ann1_b | Netleszetsu udah siap dipake. Tempel link, cek, terus gas download. | Netleszetsu is ready. Paste a link, check it, then download. | Netleszetsu wis siap dienggo. Tempel link, cek, terus download. | Netleszetsu geus siap dipaké. Tempelkeun link, cek, terus unduh.
ann2_t | Tips: share langsung dari TikTok | Tip: share straight from TikTok | Tips: share langsung saka TikTok | Tips: bagikeun langsung ti TikTok
ann2_b | Di TikTok pencet Bagikan, pilih Netleszetsu, linknya langsung kebaca. | In TikTok tap Share, pick Netleszetsu, and the link loads by itself. | Ing TikTok pencet Bagikan, pilih Netleszetsu, linke langsung kebaca. | Di TikTok pencét Bagikeun, pilih Netleszetsu, linkna langsung kabaca.
ann3_t | Ganti tema sesuka lo | Switch themes your way | Ganti tema sakarepmu | Ganti téma sakahayang
ann3_b | Ada tema ala Claude, iOS, Android, sama PC. Cek di Setelan. | Claude, iOS, Android and PC themes live in Settings. | Ana tema ala Claude, iOS, Android, lan PC. Cek ing Setelan. | Aya téma ala Claude, iOS, Android, jeung PC. Cek di Setélan.
about_body | Netleszetsu: apk downloader TikTok yang simpel, lengkap, dan nggak bikin pusing. | Netleszetsu: a simple, full-featured TikTok downloader. | Netleszetsu: apk downloader TikTok sing prasaja lan lengkap. | Netleszetsu: apk downloader TikTok nu basajan jeung lengkep.
about_credit | Data video dari API publik tikwm. Kalo servernya lagi bermasalah, download bisa gagal. | Video data comes from the public tikwm API. If it is down, downloads can fail. | Data video saka API publik tikwm. Yen servere ana masalah, download bisa gagal. | Data video tina API publik tikwm. Upami servérna ngagaduhan masalah, unduh tiasa gagal.
version | Versi | Version | Versi | Versi
"""
}
