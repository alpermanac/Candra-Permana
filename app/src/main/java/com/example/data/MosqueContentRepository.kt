package com.example.data

import com.example.model.AnnouncementCategory
import com.example.model.CityPreset
import com.example.model.DzikirPreset
import com.example.model.InfaqProgram
import com.example.model.MosqueAnnouncement

object MosqueContentRepository {

    val indonesianCities: List<CityPreset> = listOf(
        CityPreset("jakarta_selatan", "Jakarta Selatan", "DKI Jakarta", -6.2615, 106.8106, 7.0),
        CityPreset("jakarta_pusat", "Jakarta Pusat", "DKI Jakarta", -6.1862, 106.8341, 7.0),
        CityPreset("bogor", "Kota Bogor", "Jawa Barat", -6.5971, 106.8060, 7.0),
        CityPreset("depok", "Kota Depok", "Jawa Barat", -6.4025, 106.7942, 7.0),
        CityPreset("tangerang", "Tangerang Selatan", "Banten", -6.2886, 106.7179, 7.0),
        CityPreset("bekasi", "Kota Bekasi", "Jawa Barat", -6.2383, 106.9756, 7.0),
        CityPreset("bandung", "Kota Bandung", "Jawa Barat", -6.9175, 107.6191, 7.0),
        CityPreset("yogyakarta", "DI Yogyakarta", "DIY", -7.7956, 110.3695, 7.0),
        CityPreset("semarang", "Kota Semarang", "Jawa Tengah", -6.9932, 110.4203, 7.0),
        CityPreset("surabaya", "Kota Surabaya", "Jawa Timur", -7.2575, 112.7521, 7.0),
        CityPreset("medan", "Kota Medan", "Sumatera Utara", 3.5952, 98.6722, 7.0),
        CityPreset("aceh", "Banda Aceh", "Aceh", 5.5483, 95.3238, 7.0),
        CityPreset("makassar", "Kota Makassar", "Sulawesi Selatan", -5.1477, 119.4327, 8.0),
        CityPreset("balikpapan", "Kota Balikpapan", "Kalimantan Timur", -1.2379, 116.8529, 8.0),
        CityPreset("jayapura", "Kota Jayapura", "Papua", -2.5916, 140.6690, 9.0)
    )

    val announcements: List<MosqueAnnouncement> = listOf(
        MosqueAnnouncement(
            id = "jumat_pekan_ini",
            title = "Jadwal Khutbah & Imam Sholat Jum'at",
            summary = "Khutbah pekan ini bertema 'Menjaga Hati dengan Tazkiyatun Nafs di Era Digital'.",
            body = "Assalamu'alaikum warahmatullahi wabarakatuh.\n\nMengundang seluruh jamaah Masjid Daarut Tazkia untuk menghadiri Sholat Jum'at berjamaah.\n\n• Khatib: Ust. Dr. H. Ahmad Fauzan, Lc., M.A.\n• Imam: Ust. Muhammad Ridwan Al-Hafidz\n• Muadzin: Sdr. Hasan Basri\n\nDimohon jamaah hadir lebih awal, membawa alas sholat pribadi bila diperlukan, serta menjaga ketertiban parkir di halaman masjid. Tersedia layanan penitipan sandal gratis di serambi utama.",
            category = AnnouncementCategory.JUMAT,
            dateLabel = "Jum'at Pekan Ini",
            timeLabel = "11:45 WIB - Selesai",
            location = "Ruang Utama Masjid Daarut Tazkia",
            speaker = "Ust. Dr. H. Ahmad Fauzan, Lc., M.A.",
            isPinned = true
        ),
        MosqueAnnouncement(
            id = "kajian_subuh_ahad",
            title = "Kajian Subuh Ahad: Kitab Riyadhus Shalihin",
            summary = "Pembahasan Bab Ikhlas & Niat bersama sarapan pagi bersama jamaah.",
            body = "DKM Masjid Daarut Tazkia menyelenggarakan Kajian Subuh Ahad rutin setiap pekan. Pekan ini membahas hadits ke-1 hingga ke-5 tentang keutamaan niat yang lurus dan adab penuntut ilmu.\n\n• Pemateri: KH. Abdullah Munir\n• Waktu: Ba'da Subuh berjamaah s.d. 06:30 WIB\n• Fasilitas: Tersedia hidangan sarapan hangat dan kopi/teh di serambi timur masjid.\n\nTerbuka untuk umum (ikhwan & akhwat).",
            category = AnnouncementCategory.KAJIAN,
            dateLabel = "Setiap Ahad Pagi",
            timeLabel = "05:00 - 06:30 WIB",
            location = "Aula Utama Masjid Daarut Tazkia",
            speaker = "KH. Abdullah Munir",
            isPinned = true
        ),
        MosqueAnnouncement(
            id = "tahsin_alquran",
            title = "Pendaftaran Kelas Tahsin & Tahfidz Al-Qur'an",
            summary = "Program perbaikan bacaan Al-Qur'an untuk dewasa dan anak-anak angkatan baru.",
            body = "Masjid Daarut Tazkia membuka pendaftaran kelas Tahsin dan Tahfidz Al-Qur'an:\n\n1. Kelas Anak (TPA/TPQ): Senin - Kamis pukul 16:00 - 17:30 WIB.\n2. Kelas Dewasa (Ikhwan & Akhwat terpisah): Sabtu pukul 08:00 - 09:30 WIB.\n\nSilakan mendaftar langsung melalui Sekretariat DKM di lantai dasar setelah sholat Maghrib atau Isya. Tidak dipungut biaya wajib (infaq seikhlasnya).",
            category = AnnouncementCategory.PENGUMUMAN,
            dateLabel = "Buka Pendaftaran",
            timeLabel = "Setiap Hari (Ba'da Maghrib)",
            location = "Sekretariat DKM & Ruang Kelas Lantai 2",
            speaker = "Tim Pengajar Rumah Qur'an Daarut Tazkia"
        ),
        MosqueAnnouncement(
            id = "kajian_rabu_malam",
            title = "Kajian Tafsir Tematik Malam Rabu",
            summary = "Mendalami hikmah Surah Al-Kahfi sebagai benteng fitnah akhir zaman.",
            body = "Mari merapat ke majelis ilmu ba'da Maghrib berjamaah. Kajian kali ini mengupas kisah Ashabul Kahfi dan relevansinya bagi keteguhan iman generasi muda.\n\n• Pemateri: Ust. Salman Al-Farisi, M.Ud.\n• Catatan: Disiarkan pula melalui pengeras suara serambi sehingga jamaah yang membawa keluarga dapat mengikuti dengan nyaman.",
            category = AnnouncementCategory.KAJIAN,
            dateLabel = "Selasa Malam (Malam Rabu)",
            timeLabel = "Ba'da Maghrib - Isya",
            location = "Ruang Utama Masjid Daarut Tazkia",
            speaker = "Ust. Salman Al-Farisi, M.Ud."
        ),
        MosqueAnnouncement(
            id = "jumat_berkah_dhuafa",
            title = "Program Jum'at Berkah & Santunan Yatim Dhuafa",
            summary = "Penyaluran 250 paket makanan siap santap dan santunan rutin bulanan.",
            body = "Alhamdulillah, program Jum'at Berkah Masjid Daarut Tazkia kembali menyalurkan 250 porsi makan siang bergizi ba'da Sholat Jum'at untuk jamaah, pekerja harian, dan warga sekitar.\n\nBagi jamaah yang ingin berpartisipasi menyumbangkan nasi kotak atau donasi dana, dapat menghubungi panitia sosial DKM atau melalui rekening Infaq Sosial Masjid di tab Masjid.",
            category = AnnouncementCategory.SOSIAL,
            dateLabel = "Setiap Jum'at",
            timeLabel = "12:45 WIB - Selesai",
            location = "Halaman Depan Masjid Daarut Tazkia",
            speaker = "Bidang Sosial & LAZ Daarut Tazkia"
        ),
        MosqueAnnouncement(
            id = "kerja_bakti_masjid",
            title = "Gerakan Bersih Masjid & Pembersihan Karpet",
            summary = "Gotong royong jamaah membersihkan ruang sholat, tempat wudhu, dan taman.",
            body = "Dalam rangka menjaga kenyamanan dan kekhusyukan ibadah, DKM mengajak seluruh pengurus, remaja masjid, dan jamaah untuk bergotong royong membersihkan area masjid, mencuci mukena/sarung inventaris, serta merapikan perpustakaan masjid.",
            category = AnnouncementCategory.PENGUMUMAN,
            dateLabel = "Sabtu Pekan Pertama",
            timeLabel = "07:00 - 09:00 WIB",
            location = "Seluruh Area Masjid Daarut Tazkia"
        )
    )

    val infaqPrograms: List<InfaqProgram> = listOf(
        InfaqProgram(
            id = "infaq_operasional",
            title = "Infaq Operasional & Kemakmuran Masjid",
            bankName = "Bank Syariah Indonesia (BSI)",
            accountNumber = "7123456789",
            accountHolder = "DKM Masjid Daarut Tazkia",
            description = "Mendukung biaya listrik, air wudhu, kebersihan, honor marbot, dan kegiatan kajian harian.",
            badge = "Operasional"
        ),
        InfaqProgram(
            id = "wakaf_pembangunan",
            title = "Wakaf Renovasi & Rumah Qur'an",
            bankName = "Bank Muamalat Indonesia",
            accountNumber = "3010098765",
            accountHolder = "Yayasan Masjid Daarut Tazkia",
            description = "Pengembangan ruang belajar TPA/Tahfidz dan perluasan area wudhu ramah lansia.",
            badge = "Wakaf"
        ),
        InfaqProgram(
            id = "infaq_sosial",
            title = "Zakat, Infaq Sosial & Santunan Yatim",
            bankName = "Bank Syariah Indonesia (BSI)",
            accountNumber = "7198765432",
            accountHolder = "UPZ Masjid Daarut Tazkia",
            description = "Penyaluran program Jum'at Berkah, beasiswa santri dhuafa, dan tanggap darurat warga.",
            badge = "Sosial"
        )
    )

    val dzikirPresets: List<DzikirPreset> = listOf(
        DzikirPreset(
            id = "subhanallah",
            arabic = "سُبْحَانَ اللَّهِ",
            latin = "Subhanallah",
            meaning = "Maha Suci Allah",
            defaultTarget = 33
        ),
        DzikirPreset(
            id = "alhamdulillah",
            arabic = "الْحَمْدُ لِلَّهِ",
            latin = "Alhamdulillah",
            meaning = "Segala Puji Bagi Allah",
            defaultTarget = 33
        ),
        DzikirPreset(
            id = "allahu_akbar",
            arabic = "اللَّهُ أَكْبَرُ",
            latin = "Allahu Akbar",
            meaning = "Allah Maha Besar",
            defaultTarget = 33
        ),
        DzikirPreset(
            id = "istighfar",
            arabic = "أَسْتَغْفِرُ اللَّهَ الْعَظِيمَ",
            latin = "Astaghfirullahal 'Azhim",
            meaning = "Aku memohon ampun kepada Allah Yang Maha Agung",
            defaultTarget = 100
        ),
        DzikirPreset(
            id = "shalawat",
            arabic = "اللَّهُمَّ صَلِّ عَلَى مُحَمَّدٍ",
            latin = "Allahumma Shalli 'ala Muhammad",
            meaning = "Ya Allah, limpahkanlah shalawat kepada Nabi Muhammad",
            defaultTarget = 100
        )
    )

    val mosqueFacilities: List<String> = listOf(
        "Ruang Sholat Utama Ber-AC (Kapasitas 800 Jamaah)",
        "Tempat Wudhu & Toilet Terpisah Ramah Lansia",
        "Perpustakaan Islam & Ruang Baca Tenang",
        "Area Parkir Luas & Penitipan Alas Kaki",
        "Rumah Qur'an & Kelas TPA/Tahfidz Anak",
        "Layanan Konsultasi Zakat & Bantuan Sosial"
    )
}
