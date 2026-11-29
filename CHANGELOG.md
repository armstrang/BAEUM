# Changelog

Format mengikuti [Keep a Changelog](https://keepachangelog.com/) dan versi pre-release `0.x-beta-N`.

## [0.1-beta-5] — 2026-11-29

Perbaikan hasil audit pra-rilis Play Store (`docs/AUDIT_REPORT.md`).

### Fixed
- **Progres pengguna aman saat update**: menghapus `fallbackToDestructiveMigration`; skema Room v1 di-commit; `RoomSchemaGuardTest` memastikan tiap versi skema punya JSON + migrasi.
- **FSRS-5 konsisten**: 19 bobot default FSRS-5, *linear damping* difficulty, *mean reversion* ke D0(Easy), dan stabilitas dihitung dari difficulty sebelum update. Ditambah golden test.
- Pesan "suara Korea belum terpasang" kini dwibahasa dan punya tombol **Pasang suara Korea**.
- Cek izin notifikasi eksplisit sebelum mengirim pengingat (lint `MissingPermission`).
- `!!` yang berisiko crash di layar Kuis, Ujian, Menulis Hangul diganti penanganan aman.

### Changed
- Kata "Autentik/Official/Resmi" pada simulasi diganti "bergaya TOPIK"; ditambah pernyataan tidak berafiliasi dengan NIIED/HRD Korea.
- Band EPS-TOPIK & TOPIK Speaking diberi label *perkiraan* / *est.*
- Aturan backup: hanya database & preferensi (bukan cache/rekaman).
- Package `com.example` → `com.armstrang.baeum`.
- Warna hardcoded di layar dipindah ke token tema; teks Hangul ditandai locale Korea untuk TalkBack; opsi ujian bersemantik radio button.
- File UI/domain besar dipecah menjadi beberapa file (`*PartN.kt`).
- Font tak terpakai (Outfit, Plus Jakarta Sans) dihapus.

### UI/UX — keseimbangan fokus (setelah masukan "terlalu kosong")
- **Beranda**: ritme mingguan & level kembali di dalam kartu Langkah Berikutnya; bagian **Hari ini** terlihat langsung (Frasa harian, Misi harian, kartu silabus ringkas). Hanya Blitz, kosakata harian, dan prakiraan 7 hari yang dilipat di "Latihan lainnya". Tombol klaim misi jadi tombol sekunder.
- **Pusat Ujian**: kartu rekomendasi menampilkan batas lulus + skor terbaik/"Belum ada skor"; ujian lain tampil sebagai kartu ringkas (satu ketukan → panduan, dengan opsi *Latihan saja*); **Percobaan terakhir** (3 terbaru, atau empty state) menggantikan tombol riwayat.
- `ClutterBudgetTest` kini memeriksa aturan: maks 1 tombol utama per layar, maks 4 tombol setara sejajar, plus batas jumlah yang lebih longgar.

### UI/UX — memperkuat yang lemah
- **Beranda tanpa info dobel**: kartu silabus kini "Jalur kamu" (progres jalur + 3 pelajaran *berikutnya*, tidak mengulang pelajaran di kartu utama); misi ketiga jadi "Latih suara" (1 sesi Bicara/Ujian), tidak mengulang target kata harian.
- **Hierarki lebih tenang**: kartu "Hari ini" tanpa glow; misi harian berupa baris rata dengan pemisah tipis (bukan kartu di dalam kartu) dan satu progres bar total.
- **Frasa hari ini** lebih ringkas: jawaban berupa chip berjajar, kartu menyusut setelah dijawab.
- **Label satu bahasa**: Hangul dekoratif dihapus dari label antarmuka (rank, stempel, rekor, laporan skor, tombol ujian); sub-kategori kosakata diterjemahkan (mis. "Suku kata dasar"); catatan panduan ujian kini dwibahasa; "Balas Dendam" → "Perbaiki Kesalahan"; emoji sisa (🔥 🎧 🎙 ⚔️) dihapus.
- **Keterbacaan**: `labelSmall` 11.5→12sp, ukuran font paksa 9–11sp dinaikkan ke 12sp, teks sekunder tidak lagi dipudarkan.
- **Pusat Ujian**: subjudul satu baris; pernyataan tidak berafiliasi pindah ke bawah halaman dan ke dialog panduan; kartu ujian lain cukup "64 soal · 150 mnt".

### UI/UX (pass dengan screenshot tour)
- **Ikon aplikasi baru yang menyatu**: vektor "배" + kilau (adaptive + *themed/monochrome* Android 13+), ikon notifikasi dengan bentuk yang sama. Sebelumnya foreground berupa JPEG berlatar sendiri dan tanpa lapisan monokrom.
- Registri `BaeumIcons`: Kosakata/Kartu/Kuis/Tata Bahasa kini punya ikon berbeda (sebelumnya tiga ikon buku).
- Emoji yang dipakai sebagai ikon (🎧 🧩 ⚡ 💡 👁) diganti ikon vektor; emoji dekoratif di judul/tombol dihapus.
- Onboarding: pilihan tujuan memakai radio ring + semantik radio (bukan panah).
- Beranda: label waktu (Pagi/Siang/Malam) kini sesuai sapaan; chip silabus tidak terpotong lagi.
- Kartu ujian: notasi level seragam (N급 ≥ X); perkiraan diberi label.
- Halaman Progres: tier & saran berikutnya kini berbahasa Indonesia.
- Label TalkBack mengikuti bahasa di aplikasi; `values-in/strings.xml`; `locales_config` untuk bahasa per-aplikasi.
- `ExamSessionController` dipisah dari `BaeumViewModel`.

### Desain premium + optimasi (lanjutan)
- **Ikon "Hanji Line" buatan sendiri** (28 ikon duotone bermotif Korea) menggantikan ikon Material untuk semua fitur; wadah **Dojang Seal** berbentuk squircle dengan kilau tepi.
- **AAB 13,9 → 8,4 MB**: font Pretendard di-subset (6,2 → 1,66 MB), banner ke WebP (2,5 MB → 153 KB).
- Animasi latar & kilau tombol tidak lagi berjalan 60 fps terus-menerus; berhenti saat Hemat Baterai.
- TTS diinisialisasi setelah app terbuka; pencarian kosakata tidak membebani thread utama.
- Splash Android 12+ memakai logo 배; `reportFullyDrawn()`.
- Modul Baseline Profile + Macrobenchmark dan job CI emulator. Lihat `docs/PERF_REPORT.md`.

### Soft Atelier — bentuk rounded & motion berbasis fisika
- **Semua sudut kini lembut**: `SoftShape` dengan *corner smoothing*; 12 radius acak → 5 token (Pill/32/24/18/12) + Seal. 141 sudut dimigrasi.
- **Semua animasi berbasis spring**: 150 `tween` → token Motion (spatial/effects/celebrate); keluar lebih cepat dari masuk.
- Indikator dock meluncur & berubah bentuk; ikon tab memudar ke versi duotone.
- **Container transform**: alat di Beranda & kartu jalur di Belajar "mekar" menjadi layarnya.
- Masuk/kembali halaman memakai shared-axis Z + *predictive back* (Android 14+).
- Jawaban kuis: warna hasil menyebar dari titik jari; jawaban benar sedikit "pop".
- ★★★: cap dojang emas (bentuk M3 Expressive) jatuh dengan pegas + getar konfirmasi.
- Daftar kosakata beranimasi; empty state dengan seal mengambang.
- Compose BOM 2024.09 → 2026.11.01 (Material3 1.5, `MotionScheme.expressive()`), compileSdk 37.
- Reduced motion juga mengikuti pengaturan Android "Hapus animasi". Lihat `docs/MOTION.md`.

### Fokus — "satu langkah berikutnya yang jelas"
- **Beranda**: kartu *Langkah Berikutnya* dengan satu tombol utama (dipilih otomatis: ulas kartu jatuh tempo → pelajaran berikutnya → perbaiki kesalahan → target harian). Elemen yang bisa diklik di layar pertama 12 → 7, blok teks 39 → 14. Silabus, frasa harian, misi, Blitz, dan prakiraan pindah ke "Lainnya hari ini".
- **Belajar**: kartu "Jalur kamu" + satu tombol Lanjutkan; chip jalur duplikat dihapus.
- **Ujian**: ujian yang direkomendasikan sesuai tujuan onboarding tampil pertama; ujian lain di "Ujian lainnya"; ambang nilai dipindah ke dialog briefing.
- **Progres**: ringkasan dulu; detail, grafik, kurikulum, dan stempel dalam bagian yang bisa dibuka.
- Aksesibilitas: tombol utama dibacakan lengkap oleh TalkBack; label tidak terpotong di ukuran huruf 200%.
- `ClutterBudgetTest` menjaga kepadatan tiap tab. Lihat `docs/FOCUS.md`.

### CI
- Menambah `lintDebug`; GitHub Release & AAB bertanda tangan hanya dibuat dari tag `v*` atau jalan manual.

## [0.1-beta-4]
- R8 DEX optimization & native debug symbols.
