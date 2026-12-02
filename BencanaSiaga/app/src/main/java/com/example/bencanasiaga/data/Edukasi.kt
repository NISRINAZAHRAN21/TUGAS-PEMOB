package com.example.bencanasiaga.data

data class Terparah(val tahun: String, val nama: String, val skala: String, val korban: String, val ket: String)
data class Tingkat(val judul: String, val catatan: String, val baris: List<Pair<String, String>>)
data class P3k(val judul: String, val langkah: List<String>)

const val CATATAN_DATA = "Angka korban berupa perkiraan dan bisa berbeda antar sumber (BNPB, USGS, BMKG, literatur sejarah). Cantumkan sumber & verifikasi bila dipakai untuk laporan."

val daftarTerparah = listOf(
    Terparah("1815", "Letusan Gunung Tambora (NTB)", "VEI 7 – terbesar dalam sejarah modern", "± 70.000–90.000 jiwa", "Memicu \"tahun tanpa musim panas\" 1816 di dunia."),
    Terparah("1883", "Letusan Krakatau", "VEI 6", "± 36.000 jiwa", "Sebagian besar korban akibat tsunami di Selat Sunda."),
    Terparah("2004", "Gempa & Tsunami Aceh", "M 9,1–9,3", "> 160.000 jiwa di Indonesia (± 230.000 di seluruh kawasan)", "Bencana tsunami paling mematikan dalam sejarah modern."),
    Terparah("2005", "Gempa Nias", "M 8,6", "± 1.300 jiwa", "Susulan dari gempa Aceh 2004."),
    Terparah("2006", "Gempa Yogyakarta", "M 6,3 (kedalaman dangkal)", "± 5.700 jiwa", "Gempa sedang tetapi sangat merusak karena dangkal dan dekat permukiman."),
    Terparah("2006", "Tsunami Pangandaran", "M 7,7", "± 650 jiwa", "Tsunami dari gempa tanpa guncangan kuat di darat."),
    Terparah("2009", "Gempa Padang", "M 7,6", "± 1.100 jiwa", "Kerusakan luas di Sumatera Barat."),
    Terparah("2010", "Erupsi Merapi", "Status Awas (Level IV)", "± 350 jiwa", "Awan panas dan lahar; ratusan ribu warga mengungsi."),
    Terparah("2018", "Gempa, Tsunami & Likuefaksi Palu–Donggala", "M 7,5", "> 4.000 jiwa (meninggal & hilang)", "Likuefaksi menenggelamkan permukiman di Petobo dan Balaroa."),
    Terparah("2018", "Gempa Lombok", "M 6,9 (puncak 5 Agu)", "± 560 jiwa", "Rangkaian gempa Juli–Agustus 2018."),
    Terparah("2018", "Tsunami Selat Sunda", "Longsor Anak Krakatau", "± 430 jiwa", "Terjadi tanpa gempa pemicu sehingga tanpa peringatan dini."),
    Terparah("2022", "Gempa Cianjur", "M 5,6", "± 600 jiwa", "Gempa dangkal di daerah padat penduduk."),
)

val daftarSkala = listOf(
    Tingkat("Skala Magnitudo (kekuatan sumber gempa)", "Setiap naik 1 magnitudo, energi sekitar 32 kali lipat. Magnitudo bukan dampak; dampak dipengaruhi kedalaman & jarak.", listOf(
        "< 3,0" to "Kecil, umumnya tidak terasa",
        "3,0 – 3,9" to "Sering terasa, jarang merusak",
        "4,0 – 4,9" to "Terasa jelas, kerusakan ringan jarang terjadi",
        "5,0 – 5,9" to "Dapat merusak bangunan yang lemah",
        "6,0 – 6,9" to "Merusak, bisa parah di area padat penduduk",
        "7,0 – 7,9" to "Gempa besar, kerusakan luas, berpotensi tsunami",
        "≥ 8,0" to "Gempa dahsyat, kerusakan sangat luas",
    )),
    Tingkat("Skala Intensitas MMI (dampak di suatu tempat)", "Intensitas berbeda di tiap lokasi untuk satu gempa yang sama.", listOf(
        "I – II" to "Tidak terasa / hanya sebagian kecil orang yang diam",
        "III – IV" to "Terasa di dalam rumah, benda bergoyang, jendela bergetar",
        "V – VI" to "Dirasakan semua orang, barang jatuh, kerusakan ringan",
        "VII – VIII" to "Kerusakan sedang hingga berat pada bangunan lemah",
        "IX – XII" to "Kerusakan berat hingga total, tanah retak/bergeser",
    )),
    Tingkat("Skala VEI (kekuatan letusan gunung api)", "Volcanic Explosivity Index, skala 0–8.", listOf(
        "0 – 1" to "Letusan kecil, efusif/ringan",
        "2 – 3" to "Sedang hingga besar",
        "4" to "Besar, kolom abu tinggi",
        "5" to "Sangat besar (contoh: Mt. St. Helens 1980)",
        "6" to "Kolosal (contoh: Krakatau 1883, Pinatubo 1991)",
        "7" to "Super-kolosal (contoh: Tambora 1815)",
        "8" to "Supervolcano (sangat jarang)",
    )),
)

val daftarSiaga = listOf(
    Tingkat("Status Gunung Api (PVMBG/Badan Geologi)",
        "Penting: tidak ada \"Siaga 1\" atau \"Siaga 2\" pada gunung api. Yang resmi adalah Level I–IV, dan Siaga = Level III.",
        listOf(
            "Level I – Normal" to "Aktivitas dasar, belum ada kelainan berarti. Tetap ikuti informasi.",
            "Level II – Waspada" to "Aktivitas naik di atas normal. Tingkatkan kesiapsiagaan, patuhi batas radius dari kawah.",
            "Level III – Siaga" to "Peningkatan makin nyata dan dapat berlanjut ke erupsi. Siapkan evakuasi, ikuti rekomendasi PVMBG.",
            "Level IV – Awas" to "Tertinggi. Erupsi sedang/akan segera terjadi. Evakuasi segera dari zona bahaya.",
        )),
    Tingkat("Siaga Banjir (pintu air / tinggi muka air)",
        "Contoh sistem di pintu air Jakarta; di sini angka kecil = lebih bahaya. Ketentuan bisa berbeda tiap daerah.",
        listOf(
            "Siaga 4" to "Normal",
            "Siaga 3" to "Waspada: air mulai naik, pantau terus",
            "Siaga 2" to "Siaga: bersiap, kemas barang penting, siap mengungsi",
            "Siaga 1" to "Awas: tertinggi, banjir segera/sedang terjadi, evakuasi",
        )),
    Tingkat("Peringatan Tsunami (BMKG)",
        "Berdasarkan perkiraan tinggi gelombang di pantai.",
        listOf(
            "Waspada" to "< 0,5 m: jauhi pantai dan muara sungai",
            "Siaga" to "0,5 – 3 m: evakuasi ke tempat tinggi",
            "Awas" to "> 3 m: evakuasi segera ke tempat tinggi/jauh dari pantai",
        )),
    Tingkat("Peringatan Dini Cuaca (BMKG, berbasis dampak)",
        "Cek peringatan aktif di tab Cuaca.",
        listOf(
            "Hijau" to "Tidak ada potensi dampak berarti",
            "Kuning – Waspada" to "Cuaca berpotensi berdampak, tetap waspada",
            "Oranye – Siaga" to "Dampak signifikan mungkin terjadi, bersiap",
            "Merah – Awas" to "Dampak sangat berat, ikuti arahan otoritas",
        )),
    Tingkat("Status Keadaan Darurat Bencana (BNPB/BPBD)",
        "Ditetapkan pemerintah (kepala daerah/pusat).",
        listOf(
            "Siaga Darurat" to "Ada ancaman, bencana belum/akan terjadi; persiapan sumber daya",
            "Tanggap Darurat" to "Bencana sudah terjadi; penyelamatan, evakuasi, pemenuhan kebutuhan dasar",
            "Transisi Darurat ke Pemulihan" to "Peralihan menuju rehabilitasi dan rekonstruksi",
        )),
)

val daftarP3k = listOf(
    P3k("Perdarahan", listOf("Pastikan area aman, gunakan sarung tangan/plastik bila ada", "Tekan langsung luka dengan kain bersih dan pertahankan tekanan", "Jika kain basah darah, tambah lapisan, jangan dilepas", "Tinggikan bagian yang luka bila tidak diduga patah", "Hubungi 118/112 bila perdarahan hebat")),
    P3k("Patah tulang", listOf("Jangan memaksa meluruskan tulang", "Imobilisasi dengan bidai sederhana (kayu/kardus) yang melewati sendi atas dan bawah", "Jangan menggerakkan korban dengan dugaan cedera leher/tulang belakang", "Segera bawa ke fasilitas kesehatan")),
    P3k("Luka bakar", listOf("Dinginkan dengan air mengalir bersuhu normal 10–20 menit", "Jangan oleskan pasta gigi, mentega, atau es", "Tutup longgar dengan kain bersih", "Segera ke RS bila luas, di wajah/tangan, atau melepuh besar")),
    P3k("Tenggelam / terseret banjir", listOf("Utamakan keselamatan penolong; gunakan tali/benda apung", "Panggil bantuan 112/115", "Bila tidak sadar dan tidak bernapas: mulai CPR (kompresi dada 100–120/menit)", "Hangatkan korban dan bawa ke RS meski tampak pulih")),
    P3k("Tertimbun reruntuhan", listOf("Jangan menarik paksa korban", "Hubungi Basarnas 115 dan beri tahu lokasi pasti", "Jaga komunikasi, tenangkan korban, beri tahu bila aman beri air", "Hentikan perdarahan yang terlihat")),
    P3k("Menghirup abu vulkanik / asap", listOf("Pindah ke area dengan udara bersih", "Pakai masker N95 atau kain basah", "Bilas mata dengan air bersih, jangan digosok", "Ke fasilitas kesehatan bila sesak, batuk berat, atau nyeri dada")),
    P3k("Syok / kedinginan", listOf("Baringkan korban, kaki sedikit lebih tinggi bila tidak ada cedera kepala/tulang belakang", "Selimuti dan hangatkan perlahan", "Beri minum hangat hanya bila sadar penuh", "Pantau napas dan kesadaran sampai bantuan tiba")),
)
const val CATATAN_P3K = "Panduan umum, bukan pengganti pelatihan P3K atau nasihat tenaga medis."
