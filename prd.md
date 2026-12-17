

SIBANTU
PRODUCT REQUIREMENTS DOCUMENT (PRD)
Aplikasi Pencarian dan Layanan Jasa Lokal Bengkalis

Dokumen kebutuhan produk untuk pengembangan aplikasi mobile Android, REST API Laravel, dan website admin

Versi 2.0 | 6 Desember 2026

 1. Informasi Proyek
Informasi	Keterangan
Nama proyek	SiBantu
Nama produk	SiBantu — Platform Pencarian dan Layanan Jasa Lokal Bengkalis
Jenis produk	Aplikasi mobile, REST API, dan website admin untuk marketplace jasa lokal
Aplikasi mobile	Android (Kotlin), Android 7.0 (API 24) atau lebih baru
Backend dan API	Laravel (PHP), REST API, autentikasi Laravel Sanctum
Website admin	Laravel (Blade) yang memanggil REST API
Database	MySQL — sibantu_db
Wilayah awal	Bengkalis, Riau
Pengguna	Pencari Jasa (Pelanggan), Penyedia Jasa (Mitra), dan Admin
Tim	Tim SiBantu (3 orang), lihat bagian 23
Versi dokumen	2.1 — 13 Desember 2026 (Audit teknis dan koreksi konsistensi)
1.1 Riwayat Perubahan Dokumen
Versi	Tanggal	Ringkasan Perubahan	Bagian Terdampak
1.0	6 Desember 2026	Dokumen PRD awal SiBantu (Android Kotlin, Laravel REST API, MySQL, Laravel Blade).	Seluruh dokumen
2.0	6 Desember 2026	Revisi selektif: (1) Penyempurnaan formulir pendaftaran penyedia jasa dan penyimpanan privat foto KTP/dokumen identitas; (2) Penghapusan Smart Matching dan penggantian dengan pencarian biasa, filter Ready, serta pengurutan lokasi terdekat (GPS/manual); (3) Penambahan fitur unggah bukti pekerjaan wajib; (4) Penambahan Splash Screen dan 3 halaman Onboarding; (5) Perbaikan alur pemesanan dan pembayaran escrow simulasi (tanpa COD); (6) Perbaikan alur komplain, penahanan dana, keputusan admin (Pengembalian Dana Sebagian/Penolakan), dan mekanisme keberatan 3 × 24 jam; (7) Penambahan fitur Maps pemantauan perjalanan penyedia.	Bab 1–15, 17–18, 20–22
2. Latar Belakang
SiBantu adalah aplikasi mobile yang mempertemukan masyarakat Bengkalis dengan penyedia jasa lokal, seperti tukang, asisten rumah tangga, dan teknisi, dalam satu platform. Pencari jasa dapat mencari layanan, memesan, berkomunikasi lewat chat, membayar dengan skema escrow, dan memberi ulasan. Penyedia jasa mengelola layanan dan pesanan, sedangkan admin mengelola pengguna, kategori, transaksi, dan pengaduan.
Saat ini warga mencari jasa lewat telepon, bertanya langsung, atau dari teman dan saudara. Cara ini membuat harga tidak jelas, ketersediaan penyedia tidak pasti, keahlian penyedia sulit dinilai, dan tidak ada tempat resmi untuk menyampaikan keluhan.
Aplikasi Android dan website admin memakai backend Laravel dan database MySQL yang sama. Pertukaran data dilakukan melalui REST API, sehingga data yang dikirim dari aplikasi Android langsung tersimpan di database dan tampil di halaman admin.
Masalah dan solusi
Masalah	Solusi SiBantu
Pencarian masih manual: lewat telepon, bertanya langsung, atau dari kenalan.	Katalog layanan per kategori serta pencarian biasa dengan filter kategori, harga, status Ready, dan pengurutan lokasi terdekat.
Ketersediaan tidak pasti: penyedia sering sibuk sehingga pengguna menunggu hingga hari berikutnya.	Status ketersediaan Ready atau Tidak Ready yang diatur penyedia dan dapat difilter pada pencarian.
Harga belum jelas sebelum memilih penyedia.	Harga dan satuan harga tampil pada setiap layanan.
Keahlian penyedia kurang diketahui sehingga memicu keraguan.	Profil penyedia, keahlian, area layanan, rating, dan ulasan pengguna lain.
Pengguna harus mencari alternatif dari awal bila penyedia tidak bisa melayani.	Pencarian dengan filter sederhana dan pengurutan lokasi terdekat menampilkan beberapa penyedia aktif yang sesuai.
Risiko pembayaran dan keluhan layanan tidak tertangani.	Pembayaran escrow (simulasi), unggah bukti pekerjaan, dan penanganan komplain beserta mekanisme keberatan yang dikelola admin.
3. Tujuan Produk
•	Memudahkan masyarakat mencari penyedia jasa sesuai kebutuhan.
•	Menyajikan informasi jenis jasa, harga, lokasi, ketersediaan, dan profil penyedia.
•	Menyediakan pencarian jasa berdasarkan kata kunci, kategori, harga, status Ready, dan pengurutan lokasi terdekat.
•	Menyediakan pemesanan, chat, pemantauan perjalanan penyedia pada peta, bukti pekerjaan, dan pembayaran escrow yang aman (simulasi).
•	Menyediakan penilaian, ulasan, dan jalur pengaduan.
•	Menyediakan website admin untuk mengelola pengguna, penyedia, kategori, transaksi, dan pengaduan.
•	Mengintegrasikan aplikasi Android dan website admin melalui REST API Laravel.
Manfaat
Pihak	Manfaat
Pencari Jasa	Mencari jasa lebih cepat; harga dan keahlian lebih jelas.
Penyedia Jasa	Mendapat pelanggan baru lewat satu platform digital.
Admin	Data pengguna dan transaksi terkelola; ada biaya transaksi pada setiap pesanan yang selesai.
Metrik keberhasilan
Angka berikut adalah target usulan untuk demo dan uji coba kelompok; sesuaikan dengan dosen atau pengguna uji.
Metrik	Target usulan	Cara mengukur
Alur utama berjalan tanpa error (daftar, login, cari, pesan, bayar, selesai, ulasan)	100% skenario uji lulus	Skenario uji di Postman dan di aplikasi
Waktu respons API	Maksimal 3 detik pada koneksi normal	Waktu respons di Postman
Pesanan yang melewati seluruh alur sampai Selesai dengan dana Dilepas	Minimal satu contoh lengkap di data demo	Tabel orders dan payments
Pengaduan dengan bukti pendukung yang ditanggapi penyedia, diputuskan admin, dan diselesaikan (termasuk mekanisme tanggapan 3 × 24 jam)	Minimal satu contoh lengkap di data demo	Tabel complaints
Endpoint yang terdokumentasi di Postman	100% endpoint	Koleksi Postman yang diserahkan ke tim
4. Target Pengguna dan Hak Akses
Peran	Hak akses utama
Pencari Jasa (Pelanggan)	Registrasi dan login; melihat beranda dan kategori; mencari jasa dengan filter Ready dan lokasi terdekat; melihat profil dan detail layanan; memesan jasa dan chat; membayar lewat escrow; memantau status pesanan dan perjalanan penyedia pada peta; memeriksa bukti pekerjaan dan mengonfirmasi penyelesaian; memberi penilaian dan ulasan; mengajukan komplain dengan bukti pendukung serta menanggapi keputusan admin (setuju atau keberatan dalam 3 × 24 jam).
Penyedia Jasa (Mitra)	Registrasi dengan data identitas lengkap dan foto KTP (menunggu verifikasi admin); login; mengelola profil, layanan, dan harga; mengatur status ketersediaan Ready/Tidak Ready; menerima atau menolak pesanan beserta alasan; memulai dan mengakhiri pemantauan perjalanan pada peta; mengerjakan pesanan dan memperbarui status; mengunggah foto bukti pekerjaan sebelum menandai selesai; chat dengan pencari; menanggapi pengaduan.
Admin	Login ke website admin; mengelola pengguna, penyedia jasa (termasuk memeriksa foto KTP dan dokumen pendukung secara privat untuk verifikasi), dan kategori; memantau transaksi; memeriksa bukti pekerjaan dan bukti komplain, menetapkan keputusan komplain (pengembalian dana sebagian atau penolakan pengembalian dana) serta pemeriksaan ulang keberatan; memantau aktivitas sistem.
Sistem (aktor internal)	Menjalankan proses transaksi escrow (simulasi), penahanan dana selama komplain/pemeriksaan ulang, penanganan kedaluwarsa pesanan dan batas waktu tanggapan komplain 3 × 24 jam, serta membuat notifikasi otomatis.
Satu akun dapat memakai mode Pencari dan mode Penyedia tanpa daftar ulang. Admin hanya menggunakan website admin, bukan aplikasi Android.
5. Ruang Lingkup dan Fitur
5.1 Akun dan Autentikasi
1.	Splash Screen
2.	Onboarding (3 halaman: Temukan Jasa Terpercaya, Tawarkan Jasa Anda, Satu Aplikasi Dua Peran)
•	Registrasi akun dengan nama lengkap, email, nomor telepon, password, dan pilihan peran (pencari atau penyedia). Pendaftaran penyedia jasa melengkapi data identitas: nama lengkap, nomor telepon, email, jenis kelamin, kecamatan, desa/kelurahan, alamat lengkap, pengalaman kerja (opsional), foto KTP asli untuk verifikasi identitas, dokumen pendukung (opsional), dan persetujuan syarat dan ketentuan. Foto KTP dan dokumen identitas disimpan secara privat dan hanya dapat diperiksa oleh admin.
•	Login dengan email dan password; API mengembalikan token Bearer dan data pengguna.
•	Hanya akun berstatus aktif yang dapat login; logout mencabut token.
•	Ganti mode Pencari dan Penyedia tanpa daftar ulang.
5.2 Beranda dan Katalog
•	Beranda menampilkan kategori dan rekomendasi jasa.
•	Daftar jasa per kategori.
•	Profil penyedia dan detail layanan: harga, satuan harga, ketersediaan, rating, dan ulasan.
5.3 Pencarian dan Filter Jasa
•	Pencarian biasa berdasarkan kata kunci, filter kategori jasa, filter harga, dan filter penyedia berstatus Ready.
•	Pengurutan hasil berdasarkan lokasi terdekat menggunakan koordinat GPS pelanggan dan penyedia apabila izin lokasi diberikan; jika izin lokasi tidak diberikan, tersedia pemilihan kecamatan atau desa secara manual.
•	Hasil pencarian hanya menampilkan penyedia yang telah disetujui admin dan layanan yang aktif (tanpa sistem pencocokan berbobot/Smart Matching).
5.4 Pemesanan
•	Memesan layanan dengan jadwal, alamat layanan, dan catatan.
•	Penyedia menerima pesanan (Dikonfirmasi) atau menolak pesanan (Ditolak) disertai alasan penolakan. Jika ditolak sebelum pembayaran, customer tidak perlu membayar dan tidak memerlukan refund. Jika penyedia tidak merespons hingga batas waktu konfirmasi, pesanan dapat kedaluwarsa (Kedaluwarsa).
•	Status pesanan: Menunggu Konfirmasi Provider, Dikonfirmasi, Ditolak, Kedaluwarsa, Dikerjakan, Menunggu Konfirmasi Customer, Selesai, dan Dibatalkan.
•	Pencari membatalkan pesanan yang masih Menunggu.
5.5 Chat
•	Pencari dan penyedia saling berkirim pesan yang terkait dengan satu pesanan.
•	Pesan tersimpan di database dan dapat dibaca kembali.
5.6 Pembayaran Escrow (simulasi)
•	Pembayaran escrow dilakukan setelah pesanan berstatus Dikonfirmasi. Pencari memilih metode bayar (simulasi) dan mengonfirmasi; jika berhasil, sistem mencatat dana dengan status Ditahan. Pembayaran yang gagal tidak boleh dicatat sebagai dana Ditahan.
•	Penyedia baru dapat mulai mengerjakan jasa setelah pembayaran berhasil (dana Ditahan). Setelah pencari menyetujui hasil pekerjaan, sistem melepas dana ke penyedia dikurangi biaya transaksi (status Dilepas). Dana tidak boleh diteruskan kepada penyedia selama komplain atau pemeriksaan ulang masih berlangsung.
•	Escrow bersifat simulasi: tidak ada uang sungguhan, tidak ada integrasi payment gateway, dan tidak menggunakan metode pembayaran tunai di tempat (COD).
5.7 Penilaian dan Ulasan
•	Pencari memberi rating 1 sampai 5 dan ulasan untuk pesanan yang Selesai, satu ulasan per pesanan.
•	Rating rata-rata dan ulasan tampil di profil penyedia.
5.8 Pengaduan
•	Jika hasil pekerjaan tidak sesuai kesepakatan setelah penyedia mengunggah bukti pekerjaan, pencari dapat mengajukan komplain disertai alasan dan bukti pendukung berupa foto atau video; sistem menahan dana escrow selama komplain berlangsung.
•	Penyedia menanggapi pengaduan.
•	Admin memeriksa komplain berdasarkan kesepakatan awal pesanan, bukti pekerjaan penyedia, bukti customer, serta keterangan kedua pihak, lalu menetapkan keputusan (Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana; tidak mencakup pengembalian dana penuh) beserta alasan dan rincian penyelesaian.
•	Customer diberi waktu maksimal 3 × 24 jam sejak keputusan dikirimkan untuk menyetujui keputusan atau mengajukan keberatan. Jika customer mengajukan keberatan, admin melakukan pemeriksaan ulang dengan dana tetap ditahan hingga keputusan akhir ditetapkan. Jika tidak ada tanggapan selama 3 × 24 jam, keputusan dianggap diterima secara otomatis dan simulasi pencatatan transaksi dijalankan.
5.9 Notifikasi
•	Notifikasi otomatis saat ada pesanan baru, perubahan status pesanan, pembayaran, dan tanggapan pengaduan.
•	Daftar notifikasi, jumlah belum dibaca, tandai dibaca, dan hapus.
5.10 Pengelolaan oleh Penyedia
•	Mengelola profil: nama, keahlian, area layanan, dan kontak.
•	Mengelola layanan jasa (tambah, lihat, ubah, hapus) dan mengatur harga.
•	Mengatur status ketersediaan Ready atau Tidak Ready.
•	Menerima atau menolak pesanan (dengan alasan), memulai dan mengakhiri perjalanan pada peta, mengerjakan pesanan setelah dana Ditahan, mengunggah foto bukti pekerjaan (wajib), dan menandai pekerjaan selesai.
5.11 Website Admin
•	Login admin.
•	Kelola pengguna: lihat, ubah, dan nonaktifkan.
•	Kelola penyedia jasa: memeriksa data identitas dan dokumen privat (foto KTP dan dokumen pendukung), verifikasi (setujui atau tolak), ubah, dan nonaktifkan.
•	Kelola kategori jasa. Kategori awal: Laundry, Servis AC, Kebersihan, Teknisi, Jasa Ketik, Tukang Bangunan, Jasa Rumah Tangga, dan Lainnya.
•	Pantau transaksi escrow (simulasi) dengan status Gagal, Ditahan, Dilepas, Pengembalian Dana Sebagian, atau Pengembalian Dana (pembatalan penyedia).
•	Kelola komplain (memeriksa bukti pekerjaan & bukti customer, menetapkan keputusan, melakukan pemeriksaan ulang atas keberatan) serta pantau ringkasan aktivitas pengguna, pesanan, dan transaksi.
5.12 Splash Screen dan Onboarding
•	Splash Screen ditampilkan sebagai layar awal aplikasi Android sebelum masuk ke halaman Onboarding.
•	Halaman Onboarding terdiri dari 3 halaman berdasarkan referensi onboarding SiBantu: (1) Temukan Jasa Terpercaya — memperkenalkan SiBantu sebagai aplikasi untuk mencari berbagai layanan jasa lokal di Bengkalis; (2) Tawarkan Jasa Anda — memperkenalkan kesempatan bagi pengguna yang memiliki keahlian atau usaha untuk mendaftarkan layanan dan menjangkau pelanggan; (3) Satu Aplikasi Dua Peran — menjelaskan bahwa pengguna dapat menggunakan satu aplikasi untuk mencari jasa maupun menjadi penyedia jasa.
•	Menyediakan navigasi berpindah antarhalaman onboarding, tombol untuk melanjutkan ke halaman berikutnya, dan tombol untuk memulai penggunaan aplikasi pada halaman terakhir menuju halaman autentikasi (atau halaman berikutnya sesuai alur aplikasi).
•	Catatan ruang lingkup: PRD ini hanya menetapkan susunan halaman, informasi utama, dan alur navigasi onboarding tanpa menetapkan detail desain visual (warna, font, ilustrasi, ikon, dekorasi, atau komposisi visual).
5.13 Unggah Bukti Pekerjaan
•	Penyedia wajib mengunggah foto bukti pekerjaan sebelum menandai pekerjaan selesai (beralih ke status Menunggu Konfirmasi Customer).
•	Bukti pekerjaan terhubung dengan pesanan terkait, mencatat waktu unggah serta pengguna yang mengunggah, dapat dilihat oleh customer dan admin (saat pemeriksaan komplain), dan tidak dihapus dari riwayat transaksi.
5.14 Maps Pemantauan Perjalanan Penyedia
•	Setelah pesanan diterima dan pembayaran berhasil (dana Ditahan), penyedia dapat menekan tombol Mulai Perjalanan untuk mengaktifkan pembaruan lokasi GPS menuju lokasi customer.
•	Customer dapat memantau posisi penyedia pada peta selama perjalanan berlangsung. Ketika penyedia menekan tombol Sudah Sampai, sistem menghentikan pembaruan lokasi perjalanan.
•	Pelacakan hanya aktif selama perjalanan untuk pesanan terkait (tidak melacak terus-menerus di luar perjalanan). Jika izin lokasi tidak diberikan atau GPS bermasalah, sistem menampilkan informasi bahwa lokasi tidak dapat diperbarui.
6. Kebutuhan Fungsional
Kode FR-01 sampai FR-30 mengikuti presentasi use case. Prioritas: Wajib untuk demo, Penting bila waktu cukup, Opsional untuk tahap lanjut. Kolom Use case merujuk ke bagian 8.
6.1 Pencari Jasa
Kode	Kebutuhan	Use case	Prioritas
FR-01	Registrasi: pencari membuat akun dengan nama, email, telepon, dan password.	UC-01	Wajib
FR-02	Login dengan email dan password; sistem memberi token.	UC-02	Wajib
FR-03	Melihat beranda: kategori dan rekomendasi jasa.	UC-03	Wajib
FR-04	Melihat kategori jasa dan daftar jasa pada kategori.	UC-04	Wajib
FR-05	Mencari jasa dengan kata kunci, filter kategori, filter harga, filter penyedia berstatus Ready, dan pengurutan lokasi terdekat (GPS atau pilihan kecamatan/desa manual); hanya menampilkan penyedia disetujui dan layanan aktif.	UC-05	Wajib
FR-06	Melihat profil penyedia dan detail layanan: harga, ketersediaan, dan ulasan.	UC-06	Wajib
FR-07	Memesan jasa dengan jadwal dan catatan, dan berkomunikasi lewat chat.	UC-07, UC-30	Wajib
FR-08	Melakukan pembayaran lewat escrow (simulasi) setelah pesanan Dikonfirmasi; pembayaran gagal tidak dicatat sebagai dana Ditahan.	UC-08, UC-31	Wajib
FR-09	Memantau status pesanan.	UC-09	Wajib
FR-10	Memeriksa bukti pekerjaan dari penyedia dan mengonfirmasi penyelesaian pekerjaan sehingga dana dilepas.	UC-10, UC-33	Wajib
FR-11	Memberikan penilaian dan ulasan.	UC-11	Wajib
FR-12	Mengajukan komplain terkait pesanan beserta alasan dan bukti pendukung (foto atau video) apabila hasil pekerjaan tidak sesuai kesepakatan.	UC-12	Wajib
6.2 Penyedia Jasa
Kode	Kebutuhan	Use case	Prioritas
FR-13	Registrasi sebagai penyedia dengan data lengkap (nama, telepon, email, jenis kelamin, kecamatan, desa/kelurahan, alamat lengkap, pengalaman opsional, foto KTP asli privat, dokumen pendukung opsional, persetujuan syarat & ketentuan); profil menunggu verifikasi admin.	UC-01	Wajib
FR-14	Login penyedia.	UC-02	Wajib
FR-15	Mengelola profil: nama, keahlian, area layanan, dan kontak.	UC-13	Wajib
FR-16	Mengelola layanan jasa (tambah, lihat, ubah, hapus).	UC-14	Wajib
FR-17	Mengatur harga layanan.	UC-15	Wajib
FR-18	Mengatur status ketersediaan Ready atau Tidak Ready.	UC-16	Wajib
FR-19	Menerima atau menolak pesanan (disertai alasan penolakan); berkomunikasi lewat chat.	UC-17, UC-30	Wajib
FR-20	Mengerjakan pesanan sesuai jadwal yang disepakati setelah pembayaran berhasil (dana berstatus Ditahan).	UC-18	Wajib
FR-21	Memperbarui status pesanan.	UC-19	Wajib
FR-22	Mengunggah foto bukti pekerjaan (wajib) sebelum menandai pekerjaan selesai dan meminta konfirmasi customer.	UC-20, UC-33	Wajib
FR-23	Menanggapi pengaduan.	UC-21	Wajib
6.3 Admin
Kode	Kebutuhan	Use case	Prioritas
FR-24	Login admin ke website admin.	UC-22	Wajib
FR-25	Mengelola data pengguna.	UC-23	Wajib
FR-26	Mengelola data penyedia jasa, termasuk memeriksa foto KTP dan dokumen pendukung secara privat serta melakukan verifikasi (setujui/tolak).	UC-24	Wajib
FR-27	Mengelola kategori jasa.	UC-25	Wajib
FR-28	Memantau transaksi escrow (simulasi) beserta statusnya (Gagal, Ditahan, Dilepas, Pengembalian Dana Sebagian, Pengembalian Dana pembatalan).	UC-26	Wajib
FR-29	Mengelola komplain berdasarkan kesepakatan pesanan, bukti pekerjaan, bukti customer, dan keterangan kedua pihak; menetapkan keputusan (Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana) serta pemeriksaan ulang keberatan.	UC-27, UC-34	Wajib
FR-30	Memantau aktivitas sistem lewat ringkasan dashboard.	UC-28	Penting
6.4 Kebutuhan tambahan
Kebutuhan berikut belum memiliki use case pada presentasi. Sebaiknya ditambahkan ke daftar use case bila disetujui.
Kode	Kebutuhan	Use case	Prioritas
FR-31	Logout dan pencabutan token.	Belum ada	Penting
FR-32	Pengguna melihat dan mengubah profil akun (nama, telepon, foto).	Belum ada	Wajib
FR-33	Notifikasi otomatis, daftar notifikasi, jumlah belum dibaca, tandai dibaca, dan hapus.	Belum ada	Penting
FR-34	Sistem menghitung rating rata-rata dan jumlah ulasan setiap penyedia.	UC-11	Wajib
FR-35	Sistem menolak perpindahan status pesanan di luar alur dan aksi di luar hak akses.	Semua	Wajib
FR-36	Pengguna berganti mode Pencari dan Penyedia tanpa daftar ulang.	UC-01, UC-13	Wajib
FR-37	Menampilkan Splash Screen dan 3 halaman Onboarding (Temukan Jasa Terpercaya, Tawarkan Jasa Anda, Satu Aplikasi Dua Peran) dengan navigasi antarhalaman, tombol lanjut, dan tombol mulai menuju halaman autentikasi.	UC-32	Wajib
FR-38	Menyimpan foto bukti pekerjaan yang diunggah penyedia (beserta waktu unggah dan pengunggah), menampilkannya kepada customer dan admin, serta mempertahankannya pada riwayat transaksi tanpa dihapus.	UC-33	Wajib
FR-39	Menahan dana escrow secara otomatis selama komplain dan proses pemeriksaan ulang berlangsung agar tidak diteruskan kepada penyedia.	UC-12, UC-31	Wajib
FR-40	Admin mengirimkan keputusan komplain (Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana) beserta alasan dan rincian penyelesaian kepada customer.	UC-27, UC-34	Wajib
FR-41	Customer menanggapi keputusan komplain dalam waktu maksimal 3 × 24 jam (menyetujui keputusan atau mengajukan keberatan untuk pemeriksaan ulang); jika tidak ada tanggapan selama 3 × 24 jam, keputusan dianggap diterima secara otomatis.	UC-34	Wajib
FR-42	Penyedia memulai perjalanan menuju lokasi customer setelah pembayaran berhasil (meminta izin GPS), memperbarui koordinat selama perjalanan, dan menghentikan pelacakan saat menekan Sudah Sampai; customer memantau posisi penyedia pada peta.	UC-35	Wajib
7. Kebutuhan Nonfungsional
Aspek	Persyaratan
Performa	Respons API maksimal 3 detik pada koneksi normal. Daftar layanan, penyedia, pesanan, pesan, dan notifikasi memakai pagination.
Keamanan	Password disimpan dengan hashing (bcrypt) dan tidak pernah dikirim di respons. Autentikasi memakai token Sanctum yang dapat dicabut. Validasi input diterapkan di server. Percobaan login dibatasi. Foto KTP dan dokumen identitas penyedia wajib disimpan di penyimpanan privat (tidak dapat diakses publik secara langsung).
Hak akses	Pencari, penyedia, dan admin hanya dapat memakai fitur sesuai perannya. Identitas dan peran selalu diambil dari token, bukan dari isi permintaan. Semua alamat /api/admin dilindungi middleware peran admin. Hanya admin yang berwenang mengakses dan memeriksa foto KTP serta dokumen identitas penyedia. Pengguna hanya dapat melihat pesanan, pesan, bukti pekerjaan, lokasi perjalanan, pengaduan, dan notifikasinya sendiri. Pelacakan GPS hanya berjalan selama perjalanan pesanan berlangsung.
Usability	Antarmuka konsisten dan berbahasa Indonesia. Pengguna berganti mode Pencari dan Penyedia tanpa daftar ulang.
Kompatibilitas	Aplikasi berjalan di Android 7.0 (API 24) ke atas. Website admin dapat dipakai di desktop, laptop, dan tablet. Backend memakai PHP 8.2 atau lebih baru dan MySQL atau MariaDB 10.4 atau lebih baru.
Reliabilitas	Penanganan error jelas dengan pesan yang dapat dipahami. Data tidak hilang saat gagal simpan: pembuatan pesanan, pembayaran, dan notifikasi dijalankan dalam satu transaksi database.
Integritas data	Relasi tabel memakai foreign key. Data yang sudah memiliki riwayat (pengguna, layanan, kategori) dinonaktifkan, bukan dihapus permanen.
Maintainability	Kode terstruktur mengikuti konvensi Laravel, versi dikelola dengan Git, dan API terdokumentasi di Postman.
Zona waktu	API memakai Asia/Jakarta (WIB). Jadwal dikirim dengan format YYYY-MM-DD HH:MM:SS.
Jaringan dan demo	HTTP hanya untuk pengembangan lokal; penyebaran sungguhan memakai HTTPS. Demo dapat berjalan di satu laptop tanpa internet; emulator Android memanggil http://10.0.2.2:8000/api/.
 
8. Use Case dan Spesifikasi Use Case
Bagian ini memuat spesifikasi use case SiBantu versi 2.0. Pada revisi versi 2.0, UC-29 (Smart Matching) dihapus karena digantikan pencarian biasa dengan filter; penomoran UC-30 dan UC-31 tetap dipertahankan demi konsistensi, serta ditambahkan UC-32 sampai UC-35 untuk fitur baru.
8.1 Aktor
Aktor	Keterangan
Pencari Jasa (Pelanggan)	Masyarakat yang mencari, memesan, membayar, dan menilai jasa lewat aplikasi Android.
Penyedia Jasa (Mitra)	Pelaku jasa yang mengelola layanan dan mengerjakan pesanan lewat aplikasi Android.
Admin	Pengelola sistem yang memakai website admin Laravel untuk mengelola pengguna, penyedia, kategori, transaksi, dan pengaduan.
Sistem	Aktor internal untuk Proses Transaksi Escrow (UC-31), penanganan kedaluwarsa pesanan, batas waktu tanggapan komplain 3 × 24 jam (UC-34), serta pembuatan notifikasi otomatis.
8.2 Hubungan include dan extend
Use case asal	Relasi	Use case tujuan	Keterangan
UC-07 Memesan Jasa	include	UC-30 Chat	Pencari dan penyedia dapat berkomunikasi saat memesan.
UC-17 Menerima / Menolak Pesanan	include	UC-30 Chat	Penyedia dapat berkomunikasi dengan pencari saat memutuskan.
UC-08 Melakukan Pembayaran (Escrow)	include	UC-31 Proses Transaksi Escrow	Pembayaran selalu menahan dana lewat escrow (simulasi).
UC-12 Mengajukan Pengaduan	extend	UC-21 Menanggapi Pengaduan	Penyedia dapat menanggapi pengaduan yang diajukan pencari.
UC-21 Menanggapi Pengaduan	include	UC-27 Mengelola Pengaduan	Admin mengelola pengaduan beserta tanggapan penyedia.
UC-20 Menyelesaikan Pekerjaan	include	UC-33 Mengunggah Bukti Pekerjaan	Penyedia wajib mengunggah foto bukti pekerjaan sebelum menandai selesai.
UC-27 Mengelola Pengaduan	extend	UC-34 Menanggapi Keputusan Komplain & Pemeriksaan Ulang	Customer dapat menyetujui atau mengajukan keberatan dalam 3 × 24 jam; keberatan memicu pemeriksaan ulang admin.
8.3 Spesifikasi use case
ID	Use case	Aktor	Deskripsi dan alur utama	Alur alternatif dan aturan	Pra-kondisi	Pasca-kondisi
UC-01	Registrasi	Pencari Jasa, Penyedia Jasa	Pengguna membuat akun: isi nama lengkap, email, nomor telepon, password, peran → Daftar. Khusus peran Penyedia, lengkapi jenis kelamin, kecamatan, desa/kelurahan, alamat lengkap, pengalaman kerja (opsional), foto KTP asli, dokumen pendukung (opsional), dan persetujuan syarat & ketentuan → sistem memvalidasi dan menyimpan.	Email sudah terdaftar, foto KTP tidak diunggah (untuk penyedia), syarat & ketentuan belum disetujui, atau isian tidak valid → ditolak. Profil penyedia berstatus menunggu verifikasi; KTP disimpan secara privat.	Belum punya akun	Akun terbuat dan dapat dipakai login
UC-02	Login	Pencari Jasa, Penyedia Jasa	Isi email dan password → Login → sistem memvalidasi dan mengembalikan token → masuk ke beranda sesuai peran.	Email atau password salah → ditolak (401). Akun nonaktif atau diblokir → ditolak (403).	Sudah terdaftar	Pengguna terautentikasi
UC-03	Melihat Beranda	Pencari Jasa	Aplikasi meminta data ke API dan menampilkan kategori serta rekomendasi jasa.	API tidak terjangkau → pesan kesalahan dan opsi muat ulang.	Sudah login	Beranda tampil
UC-04	Melihat Kategori Jasa	Pencari Jasa	Memilih kategori → sistem menampilkan daftar jasa pada kategori itu.	Kategori tanpa layanan → daftar kosong dengan pesan.	Sudah login	Daftar jasa per kategori tampil
UC-05	Mencari Jasa	Pencari Jasa	Isi kata kunci dan/atau pilih filter kategori, harga, status Ready, serta pengurutan lokasi terdekat → sistem memfilter layanan aktif milik penyedia disetujui dan menampilkan daftar hasil.	Jika izin lokasi GPS diberikan, hasil diurutkan berdasarkan koordinat terdekat. Jika izin lokasi tidak diberikan, tersedia pemilihan kecamatan atau desa secara manual. Tidak ada hasil → pesan tidak ditemukan dan saran mengubah filter.	Sudah login	Daftar penyedia sesuai tampil
UC-06	Melihat Profil & Detail Layanan	Pencari Jasa	Memilih penyedia → sistem menampilkan profil, layanan, harga, ketersediaan, dan ulasan.	Penyedia Tidak Ready → tetap tampil dengan penanda, tombol pesan dinonaktifkan.	Ada hasil pencarian	Detail layanan tampil
UC-07	Memesan Jasa	Pencari Jasa, Penyedia Jasa	Pilih layanan → isi jadwal, alamat layanan, dan catatan → kirim pesanan (status Menunggu Konfirmasi Provider) → penyedia memeriksa dan menerima/menolak; keduanya dapat Chat (include).	Penyedia Tidak Ready, layanan nonaktif, atau jadwal sudah lewat → pesanan ditolak. Harga disalin dari layanan saat pesanan dibuat. Penyedia menolak → status Ditolak beserta alasan dan customer belum perlu membayar. Jika melewati batas waktu konfirmasi → status Kedaluwarsa.	Sudah login; penyedia Ready	Pesanan tercatat dengan status terbaru
UC-08	Melakukan Pembayaran (Escrow)	Pencari Jasa	Setelah pesanan Dikonfirmasi, pencari memilih metode bayar (simulasi) → konfirmasi → sistem menahan dana lewat Proses Transaksi Escrow (include, simulasi).	Pembayaran dibatalkan atau gagal → tidak dicatat sebagai dana Ditahan dan penyedia belum boleh mulai mengerjakan pesanan. Tidak menggunakan COD.	Pesanan Dikonfirmasi	Dana berstatus Ditahan
UC-09	Memantau Status Pesanan	Pencari Jasa	Buka daftar pesanan → sistem menampilkan status terkini (Menunggu, Dikerjakan, Selesai).	Belum ada pesanan → daftar kosong. Pencari dapat membatalkan pesanan yang masih Menunggu.	Memiliki pesanan	Status pesanan tampil
UC-10	Mengonfirmasi Penyelesaian	Pencari Jasa	Periksa bukti pekerjaan (UC-33) dan hasil layanan → tekan Konfirmasi Selesai → pesanan Selesai dan dana dilepas ke penyedia dikurangi biaya transaksi.	Hasil tidak sesuai kesepakatan → pencari dapat mengajukan komplain (UC-12) sehingga dana tetap ditahan. Batas waktu konfirmasi otomatis belum ditentukan.	Pekerjaan ditandai selesai	Pesanan Selesai; dana Dilepas
UC-11	Memberikan Penilaian & Ulasan	Pencari Jasa	Pilih pesanan selesai → beri rating dan tulis ulasan → kirim.	Pesanan sudah diulas → ditolak (satu ulasan per pesanan). Rating harus bilangan bulat 1 sampai 5.	Pesanan Selesai	Penilaian tersimpan dan tampil di profil penyedia
UC-12	Mengajukan Pengaduan	Pencari Jasa	Setelah penyedia mengunggah bukti pekerjaan dan hasil tidak sesuai kesepakatan, pencari memilih pesanan → isi alasan komplain dan unggah bukti pendukung (foto/video) → kirim; sistem menahan dana escrow.	Pesanan bukan milik pengguna atau bukti pendukung tidak valid → ditolak. Dana tidak boleh diteruskan kepada penyedia selama komplain atau pemeriksaan ulang berlangsung.	Memiliki pesanan	Pengaduan tercatat
UC-13	Mengelola Profil	Penyedia Jasa	Buka profil → ubah nama, keahlian, area layanan, kontak → simpan.	Isian tidak valid → ditolak dengan pesan kesalahan.	Sudah login	Profil terbaru tersimpan
UC-14	Mengelola Layanan Jasa (CRUD)	Penyedia Jasa	Daftar layanan tampil (Read) → tambah (Create), ubah (Update), hapus (Delete) lewat form → simpan ke API.	Layanan yang sudah dipakai pesanan tidak dihapus permanen, tetapi dinonaktifkan.	Sudah login	Data layanan tersimpan dan tampil di mobile dan admin
UC-15	Mengatur Harga Layanan	Penyedia Jasa	Pilih layanan → isi harga baru → simpan.	Harga kosong, nol, atau bukan angka → ditolak. Pesanan yang sudah dibuat tidak berubah.	Layanan sudah ada	Harga terbaru tampil
UC-16	Mengatur Status Ketersediaan (Ready)	Penyedia Jasa	Ubah status menjadi Ready atau Tidak Ready → simpan.	Penyedia yang belum disetujui admin tetap tidak tampil di katalog walau Ready.	Sudah login	Status ketersediaan terbarui
UC-17	Menerima / Menolak Pesanan	Penyedia Jasa	Buka pesanan masuk (Menunggu Konfirmasi Provider) → pilih Terima (Dikonfirmasi) atau Tolak beserta alasan penolakan (Ditolak); komunikasi lewat Chat (include).	Pesanan sudah tidak berstatus Menunggu Konfirmasi Provider → aksi ditolak. Jika ditolak sebelum pembayaran, customer mendapat notifikasi alasan penolakan dan tidak perlu proses refund.	Ada pesanan masuk	Status Dikonfirmasi atau Ditolak
UC-18	Mengerjakan Pesanan	Penyedia Jasa	Setelah pembayaran berhasil (dana Ditahan), penyedia dapat memulai perjalanan (UC-35) dan mengerjakan jasa sesuai jadwal yang disepakati.	Dana belum berstatus Ditahan → penyedia dilarang memulai pekerjaan (ditolak sistem). Jika penyedia membatalkan setelah bayar → sistem memproses simulasi pengembalian dana sesuai kebijakan pembatalan.	Pesanan Dikonfirmasi; dana Ditahan	Pesanan berstatus Dikerjakan
UC-19	Memperbarui Status Pesanan	Penyedia Jasa	Pilih pesanan → ubah status pengerjaan → simpan.	Perpindahan status di luar alur (bagian 14.2) → ditolak (422).	Pesanan sedang berjalan	Status terbarui dan dapat dipantau pencari
UC-20	Menyelesaikan Pekerjaan	Penyedia Jasa	Unggah foto bukti pekerjaan (include UC-33) → tandai pekerjaan selesai → status berubah menjadi Menunggu Konfirmasi Customer.	Pesanan belum berstatus Dikerjakan atau foto bukti pekerjaan belum diunggah → aksi ditolak.	Pesanan Dikerjakan	Pesanan menunggu konfirmasi pencari
UC-21	Menanggapi Pengaduan	Penyedia Jasa	Buka pengaduan → tulis tanggapan → kirim; admin mengelola pengaduan (include).	Pengaduan bukan untuk pesanan miliknya → ditolak (403).	Ada pengaduan	Tanggapan tersimpan
UC-22	Login Admin	Admin	Isi email dan password admin → sistem memvalidasi → masuk ke halaman admin Laravel.	Akun bukan admin atau password salah → ditolak.	Akun admin tersedia	Admin masuk ke halaman admin
UC-23	Mengelola Data Pengguna	Admin	Lihat daftar pengguna → ubah, nonaktifkan, atau hapus data.	Pengguna yang memiliki riwayat pesanan dinonaktifkan, bukan dihapus permanen.	Sudah login admin	Data pengguna terbarui
UC-24	Mengelola Data Penyedia Jasa	Admin	Lihat daftar penyedia → periksa data identitas, foto KTP, dan dokumen pendukung secara privat → setujui atau tolak verifikasi, ubah, atau nonaktifkan.	Hanya admin yang dapat mengakses foto KTP dan dokumen pendukung. Penyedia belum dapat menampilkan layanan sebelum disetujui admin.	Sudah login admin	Data penyedia terbarui
UC-25	Mengelola Kategori Jasa	Admin	Tambah, ubah, atau hapus kategori jasa lewat form.	Kategori yang masih dipakai layanan tidak dihapus, tetapi dinonaktifkan.	Sudah login admin	Kategori tersimpan dan tampil di aplikasi
UC-26	Memantau Transaksi	Admin	Lihat daftar transaksi escrow simulasi beserta statusnya (Gagal, Ditahan, Dilepas, Pengembalian Dana Sebagian, Pengembalian Dana pembatalan).	Belum ada transaksi → daftar kosong. Dapat difilter menurut status.	Sudah login admin	Data transaksi tampil
UC-27	Mengelola Pengaduan	Admin	Periksa komplain berdasarkan kesepakatan awal pesanan, bukti pekerjaan penyedia, bukti customer, serta keterangan kedua pihak → tetapkan keputusan (Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana) beserta alasan dan rincian penyelesaian → kirim ke customer.	Tidak ada opsi pengembalian dana penuh. Jika customer mengajukan keberatan dalam 3 × 24 jam (UC-34), admin melakukan pemeriksaan ulang dengan dana tetap ditahan hingga keputusan akhir ditetapkan.	Sudah login admin; ada pengaduan	Pengaduan selesai ditangani
UC-28	Memantau Aktivitas Sistem	Admin	Lihat ringkasan aktivitas pengguna, pesanan, dan transaksi.	Ringkasan dapat difilter menurut periode (usulan).	Sudah login admin	Ringkasan aktivitas tampil
UC-30	Chat	Pencari Jasa, Penyedia Jasa	Di-include UC-07 dan UC-17. Mengirim dan menerima pesan antara pencari dan penyedia terkait pesanan.	Hanya dua pihak pada pesanan itu yang dapat mengirim. Pesanan Selesai, Ditolak, atau Dibatalkan → chat hanya dapat dibaca.	Pesanan sudah dibuat	Pesan tersimpan
UC-31	Proses Transaksi Escrow	Sistem	Di-include UC-08. Dana dicatat Ditahan setelah pembayaran berhasil, lalu Dilepas ke penyedia (dikurangi biaya transaksi) setelah konfirmasi selesai, atau dicatat Pengembalian Dana Sebagian/Pengembalian Dana sesuai keputusan komplain/pembatalan. Simulasi.	Pembayaran gagal tidak boleh dicatat Ditahan. Dana tetap ditahan selama komplain dan pemeriksaan ulang. Tidak menggunakan uang sungguhan, payment gateway, maupun COD.	Pembayaran dikonfirmasi	Status dana Ditahan lalu Dilepas
UC-32	Menampilkan Splash Screen dan Onboarding	Pencari Jasa, Penyedia Jasa	Pengguna membuka aplikasi → tampil Splash Screen → masuk ke 3 halaman Onboarding (Temukan Jasa Terpercaya, Tawarkan Jasa Anda, Satu Aplikasi Dua Peran) → navigasi antarhalaman / tekan Lanjut → tekan Mulai pada halaman terakhir → masuk ke halaman autentikasi.	Pengguna yang sudah pernah melewati onboarding atau sudah login dapat langsung diarahkan ke halaman sesuai alur aplikasi. Detail desain visual tidak ditetapkan pada PRD ini.	Aplikasi dibuka pertama kali	Pengguna diarahkan ke halaman autentikasi
UC-33	Mengunggah dan Melihat Bukti Pekerjaan	Penyedia Jasa, Pencari Jasa, Admin	Di-include UC-20. Penyedia mengunggah foto bukti pekerjaan pada pesanan yang sedang dikerjakan → sistem menyimpan foto, waktu unggah, dan pengunggah → customer melihat bukti pekerjaan untuk konfirmasi; admin dapat melihat bukti saat terjadi komplain.	Format file bukan foto atau pesanan belum berstatus Dikerjakan → ditolak. Bukti pekerjaan tidak boleh dihapus dari riwayat transaksi.	Pesanan berstatus Dikerjakan	Foto bukti pekerjaan tersimpan permanen dan terhubung dengan pesanan
UC-34	Menanggapi Keputusan Komplain & Pemeriksaan Ulang	Pencari Jasa, Admin, Sistem	Customer menerima keputusan admin beserta alasan dan rincian penyelesaian → dalam waktu maksimal 3 × 24 jam memilih Setujui Keputusan atau Ajukan Keberatan → jika setuju, sistem menjalankan keputusan; jika keberatan, admin memeriksa ulang dan menetapkan keputusan akhir → notifikasi dikirim ke customer dan provider.	Jika customer tidak memberi tanggapan selama 3 × 24 jam, sistem menandai keputusan sebagai diterima otomatis (auto_accepted) dan menjalankan keputusan. Status persetujuan eksplisit dibedakan dari tanpa tanggapan. Customer yang mengajukan keberatan tidak dianggap menyetujui keputusan; dana tetap ditahan hingga keputusan akhir.	Admin telah mengirimkan keputusan komplain	Keputusan akhir dijalankan (simulasi pencatatan transaksi) dan notifikasi terkirim
UC-35	Memantau Perjalanan Penyedia pada Peta	Penyedia Jasa, Pencari Jasa	Setelah pembayaran berhasil (dana Ditahan), penyedia menekan Mulai Perjalanan → aplikasi meminta izin lokasi GPS → sistem memperbarui koordinat penyedia → customer melihat posisi penyedia pada peta → setelah tiba, penyedia menekan Sudah Sampai → pelacakan berhenti.	Jika izin lokasi ditolak atau GPS bermasalah, sistem menampilkan informasi bahwa lokasi tidak dapat diperbarui. Pelacakan tidak boleh berjalan di luar perjalanan pesanan terkait.	Pesanan Dikonfirmasi dan dana berstatus Ditahan	Lokasi perjalanan berhenti diperbarui saat penyedia tiba
 
9. Struktur Halaman Aplikasi dan Website
9.1 Aplikasi Android — mode Pencari Jasa
1.	Registrasi
2.	Login
3.	Beranda
4.	Kategori Jasa
5.	Pencarian dan Filter Jasa (Kata Kunci, Kategori, Harga, Ready, Lokasi Terdekat)
6.	Profil Penyedia dan Detail Layanan
7.	Form Pemesanan
8.	Daftar Pesanan
9.	Detail Pesanan (status, peta pemantauan perjalanan penyedia, bukti pekerjaan, chat, konfirmasi selesai)
10.	Pembayaran Escrow
11.	Penilaian dan Ulasan
12.	Pengaduan / Komplain (unggah bukti foto/video, status penanganan, tanggapan keputusan admin: setuju atau keberatan)
13.	Notifikasi
14.	Profil Akun dan Ganti Mode
9.2 Aplikasi Android — mode Penyedia Jasa
1.	Dashboard Penyedia
2.	Kelola Profil dan Pendaftaran Penyedia (identitas, dokumen verifikasi, status verifikasi)
3.	Kelola Layanan dan Harga
4.	Pengaturan Ketersediaan
5.	Pesanan Masuk dan Detail Pesanan (terima/tolak dengan alasan, tombol Mulai Perjalanan & Sudah Sampai, unggah foto bukti pekerjaan)
6.	Chat
7.	Tanggapan Pengaduan
9.3 Website Admin
1.	Login Admin
2.	Dashboard (ringkasan aktivitas)
3.	Kelola Pengguna
4.	Kelola Penyedia Jasa (verifikasi dan pemeriksaan privat foto KTP/dokumen pendukung)
5.	Kelola Kategori Jasa
6.	Pantau Transaksi
7.	Kelola Pengaduan / Komplain (pemeriksaan bukti, penetapan keputusan, dan pemeriksaan ulang keberatan)
8.	Pengaturan Akun
10. Alur Kerja Utama
10.1 Pesanan dari pencarian sampai selesai
1.	Pencari login (setelah melewati Splash Screen dan Onboarding bagi pengguna baru), lalu mencari jasa menggunakan kata kunci, filter kategori, harga, status Ready, dan pengurutan lokasi terdekat (GPS atau pilihan kecamatan/desa manual).
2.	Pencari membuka detail layanan, lalu membuat pesanan dengan mengisi jadwal, alamat layanan, dan catatan. Pesanan masuk kepada penyedia dengan status Menunggu Konfirmasi Provider dan penyedia menerima notifikasi.
3.	Penyedia memeriksa pesanan dan memilih Terima (status Dikonfirmasi) atau Tolak beserta alasan penolakan (status Ditolak; customer diberi notifikasi alasan dan belum perlu membayar). Jika tidak ada respons sampai batas waktu konfirmasi, pesanan menjadi Kedaluwarsa. Keduanya dapat berkomunikasi lewat chat.
4.	Setelah pesanan Dikonfirmasi, customer diarahkan melakukan pembayaran melalui mekanisme escrow simulasi. Jika berhasil, dana dicatat dengan status Ditahan (pembayaran gagal tidak dicatat sebagai Ditahan).
5.	Setelah pembayaran berhasil, penyedia dapat menekan Mulai Perjalanan (customer memantau lokasi pada peta hingga penyedia menekan Sudah Sampai) dan mulai mengerjakan jasa sesuai jadwal; status Dikerjakan. Penyedia tidak boleh mulai mengerjakan sebelum pembayaran berhasil.
6.	Setelah pekerjaan selesai, penyedia wajib mengunggah foto bukti pekerjaan, lalu status pesanan berubah menjadi Menunggu Konfirmasi Customer.
7.	Customer memeriksa bukti pekerjaan dan hasil layanan. Jika menyetujui, status pesanan menjadi Selesai dan sistem mencatat pelepasan dana (Dilepas) kepada penyedia dikurangi biaya transaksi. Jika tidak sesuai kesepakatan, customer dapat mengajukan komplain (bagian 10.2).
8.	Pencari memberi rating dan ulasan yang tampil di profil penyedia.
10.2 Pengaduan
1.	Setelah penyedia mengunggah bukti pekerjaan dan hasil tidak sesuai kesepakatan, customer mengajukan komplain melalui aplikasi dengan mengisi alasan dan mengunggah bukti pendukung berupa foto atau video; status Menunggu.
2.	Sistem otomatis menahan dana escrow agar tidak diteruskan kepada penyedia selama komplain berlangsung. Penyedia menerima notifikasi dan dapat menulis tanggapan.
3.	Admin memeriksa komplain berdasarkan kesepakatan awal pesanan, bukti pekerjaan dari provider, bukti dari customer, serta keterangan customer dan provider (status Diproses).
4.	Admin menetapkan keputusan (Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana; tanpa opsi pengembalian dana penuh) lalu mengirimkannya beserta alasan dan rincian penyelesaian kepada customer.
5.	Customer diberikan waktu maksimal 3 × 24 jam sejak pemberitahuan keputusan dikirimkan untuk menyetujui keputusan atau mengajukan keberatan.
6.	Jika customer menyetujui keputusan atau tidak memberikan tanggapan selama 3 × 24 jam (dicatat terpisah sebagai diterima otomatis), sistem menjalankan keputusan (simulasi pencatatan transaksi). Jika customer mengajukan keberatan dalam batas waktu, admin melakukan pemeriksaan ulang dengan dana tetap ditahan hingga keputusan akhir ditetapkan.
7.	Sistem mengirimkan notifikasi hasil penyelesaian akhir kepada customer dan provider.
10.3 Pendaftaran dan verifikasi penyedia
1.	Pengguna mendaftar dengan peran Penyedia dengan mengisi data identitas lengkap (nama lengkap, nomor telepon, email, jenis kelamin, kecamatan, desa/kelurahan, alamat lengkap, pengalaman kerja opsional), mengunggah foto KTP asli dan dokumen pendukung (opsional), serta menyetujui syarat dan ketentuan; profil penyedia dibuat dengan status menunggu verifikasi dan dokumen disimpan secara privat.
2.	Admin (satu-satunya peran yang berwenang) memeriksa data identitas, foto KTP, dan dokumen pendukung secara privat, lalu menyetujui atau menolak verifikasi penyedia.
3.	Bila disetujui, layanan penyedia dapat tampil di katalog.
4.	Penyedia menambahkan layanan, mengatur harga, dan mengatur status Ready.
10.4 Pemantauan Perjalanan Penyedia pada Peta
5.	Penyedia menerima pesanan dan pembayaran customer telah berhasil (dana berstatus Ditahan).
6.	Ketika akan berangkat menuju lokasi customer, penyedia menekan tombol Mulai Perjalanan.
7.	Aplikasi meminta izin akses lokasi GPS; jika diizinkan, sistem mulai memperbarui lokasi penyedia secara berkala dan menghubungkannya dengan pesanan terkait.
8.	Customer dapat melihat posisi penyedia pada peta melalui halaman detail pesanan.
9.	Jika izin lokasi tidak tersedia atau GPS bermasalah, sistem menampilkan informasi bahwa lokasi tidak dapat diperbarui.
10.	Setelah tiba di lokasi customer, penyedia menekan tombol Sudah Sampai dan sistem menghentikan pembaruan lokasi perjalanan.
11. Aturan Bisnis
11.1 Aturan umum
1.	Kode pesanan unik, berawalan SB- diikuti tanggal, waktu pembuatan, dan tiga digit acak, misalnya SB-20261107095140308.
2.	Harga layanan disalin ke pesanan saat dibuat (service_price dan total_price). Perubahan harga kemudian tidak mengubah pesanan lama. Versi 1 belum memiliki kuantitas, sehingga kedua nilai sama.
3.	Syarat memesan: layanan aktif, penyedia disetujui dan Ready, jadwal belum lewat, dan pencari bukan pemilik layanan.
4.	Katalog hanya menampilkan layanan aktif milik penyedia yang akunnya aktif dan profilnya disetujui. Penyedia Tidak Ready tetap tampil dengan penanda tetapi tidak dapat dipesan.
5.	Pembayaran escrow (simulasi, tanpa COD dan tanpa payment gateway) hanya dapat dilakukan setelah pesanan Dikonfirmasi. Pembayaran yang gagal tidak boleh dicatat sebagai dana Ditahan. Penyedia tidak boleh mulai mengerjakan pesanan sebelum pembayaran berhasil (dana Ditahan).
6.	Dana dilepas setelah customer menyetujui hasil pekerjaan (atau setelah keputusan komplain akhir selesai dieksekusi). Dana penyedia = jumlah pembayaran dikurangi biaya transaksi. Dana tidak boleh diteruskan kepada penyedia selama komplain atau pemeriksaan ulang masih berlangsung. Besaran biaya transaksi disimpan sebagai pengaturan dan belum ditentukan (bagian 22).
7.	Pembatalan dan kedaluwarsa: pesanan yang ditolak penyedia sebelum pembayaran tidak memerlukan refund. Jika penyedia tidak merespons hingga batas waktu konfirmasi, pesanan menjadi Kedaluwarsa dan customer diberi notifikasi. Pencari dapat membatalkan saat Menunggu Konfirmasi Provider; pencari atau penyedia dapat membatalkan saat Dikonfirmasi selama dana belum ditahan. Jika penyedia membatalkan pesanan setelah pembayaran berhasil, sistem menangani simulasi pengembalian dana sesuai kebijakan pembatalan.
8.	Ulasan hanya dapat diberikan oleh pencari pemilik pesanan yang berstatus Selesai, satu ulasan per pesanan, dengan rating bilangan bulat 1 sampai 5.
9.	Komplain diajukan oleh customer disertai alasan dan bukti foto/video. Jenis keputusan admin hanya terdiri atas Pengembalian Dana Sebagian (bila ada bagian pekerjaan tidak sesuai) atau Penolakan Pengembalian Dana (bila pekerjaan terbukti sesuai kesepakatan); pengembalian dana penuh tidak termasuk. Customer memiliki waktu maksimal 3 × 24 jam sejak keputusan dikirim untuk menyetujui atau mengajukan keberatan. Sistem wajib membedakan persetujuan eksplisit customer dengan penerimaan otomatis karena tanpa tanggapan 3 × 24 jam; customer yang aktif mengajukan keberatan tidak boleh dianggap menyetujui keputusan. Mekanisme refund adalah simulasi pencatatan transaksi.
10.	Chat hanya dapat dipakai oleh pencari dan penyedia pada pesanan itu. Setelah pesanan Selesai, Ditolak, atau Dibatalkan, chat hanya dapat dibaca.
11.	Akun berstatus nonaktif atau diblokir tidak dapat login dan tokennya tidak lagi berlaku.
12.	Identitas pengguna selalu diambil dari token, bukan dari isi permintaan. provider_id pesanan diambil dari layanan yang dipesan.
13.	Data yang sudah memiliki riwayat (pengguna, layanan, kategori) dinonaktifkan, bukan dihapus permanen.
14.	Notifikasi dibuat otomatis oleh sistem pada kejadian pesanan, pembayaran, dan pengaduan, bukan oleh aplikasi mobile.
15.	Satu akun dapat memakai mode Pencari dan mode Penyedia. Mode Penyedia membutuhkan profil penyedia.
16.	Foto KTP asli dan dokumen pendukung pendaftaran penyedia disimpan secara privat dan hanya dapat diakses oleh admin untuk keperluan verifikasi. Satu akun penyedia tetap memiliki satu profil penyedia, namun dapat memiliki banyak layanan pada beberapa kategori.
17.	Bukti pekerjaan berupa foto wajib diunggah penyedia sebelum menandai pekerjaan selesai, mencatat waktu unggah serta pengunggah, dan tidak boleh dihapus dari riwayat transaksi.
18.	Pelacakan lokasi GPS penyedia hanya aktif selama perjalanan untuk pesanan yang sedang berlangsung (antara tombol Mulai Perjalanan hingga Sudah Sampai) dan tidak boleh berjalan terus-menerus di luar perjalanan pesanan.
11.2 Pencarian, Filter Ready, dan Lokasi Terdekat
SiBantu versi 2.0 menggunakan mekanisme pencarian biasa dan filter sederhana tanpa pembobotan skor (Smart Matching dihapus). Aturan pencarian meliputi:
•	Pencarian mendukung kata kunci (nama/deskripsi layanan), filter kategori jasa, filter rentang harga, filter penyedia berstatus Ready, serta pengurutan berdasarkan lokasi terdekat.
•	Status Ready menandakan penyedia sedang tersedia dan dapat menerima pesanan. Penyedia dapat mengubah status Ready dan Tidak Ready kapan saja.
•	Pengurutan lokasi terdekat menggunakan koordinat lokasi (latitude dan longitude) pelanggan dan penyedia apabila pelanggan memberikan izin lokasi GPS.
•	Apabila pelanggan tidak memberikan izin lokasi, aplikasi menyediakan pemilihan kecamatan atau desa secara manual untuk menyaring lokasi layanan.
•	Hasil pencarian hanya menampilkan penyedia yang telah disetujui admin (verified = approved), akunnya aktif, dan layanannya berstatus aktif.
12. Rancangan Database
Nama database yang digunakan: sibantu_db. Nama tabel dan kolom memakai bahasa Inggris sesuai database yang sudah dibuat, sehingga cocok dengan konvensi Laravel. Tanda (baru) menunjukkan kolom atau tabel yang perlu ditambahkan untuk mendukung chat, escrow, keahlian penyedia, dan tanggapan penyedia pada pengaduan.
Tabel users
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK, auto increment
name	VARCHAR(100)	Nama pengguna
email	VARCHAR(100)	Unik
phone	VARCHAR(20)	Nomor telepon, boleh kosong
password	VARCHAR(255)	Password yang sudah di-hash (bcrypt)
role	ENUM('user','admin')	Bawaan user; admin hanya untuk pengelola
photo	VARCHAR(255)	Boleh kosong
status	ENUM('active','inactive','blocked')	Bawaan active
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
Tabel provider_profiles
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
user_id	BIGINT UNSIGNED	FK ke users, unik (satu profil per pengguna), ON DELETE CASCADE
description	TEXT	Deskripsi penyedia
skills (baru)	VARCHAR(255)	Keahlian penyedia, boleh kosong
service_area (baru)	VARCHAR(255)	Area layanan, boleh kosong
address, village, district	TEXT, VARCHAR(100), VARCHAR(100)	Alamat, desa, dan kecamatan
city	VARCHAR(100)	Bawaan Bengkalis
latitude, longitude	DECIMAL(10,7)	Koordinat, boleh kosong
availability	ENUM('ready','not_ready')	Bawaan not_ready
verified	ENUM('pending','approved','rejected')	Status verifikasi admin, bawaan pending
created_at	TIMESTAMP	Waktu dibuat
gender (baru v2.0)	ENUM('male','female')	Jenis kelamin penyedia
work_experience (baru v2.0)	TEXT	Pengalaman kerja penyedia, opsional (boleh kosong)
ktp_photo (baru v2.0)	VARCHAR(255)	Path file foto KTP asli (disimpan privat, hanya diakses admin untuk verifikasi)
supporting_document (baru v2.0)	VARCHAR(255)	Path file dokumen pendukung (opsional, boleh kosong, disimpan privat)
terms_accepted_at (baru v2.0)	DATETIME	Waktu persetujuan syarat dan ketentuan pendaftaran penyedia
Tabel categories
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
name	VARCHAR(100)	Nama kategori
description	TEXT	Deskripsi kategori
icon	VARCHAR(255)	Boleh kosong
status	ENUM('active','inactive')	Bawaan active
created_at	TIMESTAMP	Waktu dibuat
Tabel services
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
provider_id	BIGINT UNSIGNED	FK ke users (pemilik layanan)
category_id	BIGINT UNSIGNED	FK ke categories
name	VARCHAR(150)	Nama layanan
description	TEXT	Deskripsi layanan
price	DECIMAL(12,2)	Harga
price_unit	VARCHAR(50)	Satuan harga, misalnya Per kg atau Mulai dari
image	VARCHAR(255)	Boleh kosong
status	ENUM('active','inactive')	Bawaan active
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
Tabel orders
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
order_code	VARCHAR(30)	Kode pesanan unik
customer_id	BIGINT UNSIGNED	FK ke users (pencari)
provider_id	BIGINT UNSIGNED	FK ke users (penyedia)
service_id	BIGINT UNSIGNED	FK ke services
service_price, total_price	DECIMAL(12,2)	Harga layanan dan total saat pesanan dibuat
service_address	TEXT	Alamat layanan
notes	TEXT	Catatan, boleh kosong
scheduled_at	DATETIME	Jadwal, boleh kosong
status	ENUM('pending','accepted','rejected','expired','in_progress','awaiting_confirmation','completed','cancelled')	Bawaan pending (Menunggu Konfirmasi Provider). Nilai expired ditambahkan (baru v2.0).
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
rejection_reason (baru v2.0)	TEXT	Alasan penolakan pesanan oleh penyedia, boleh kosong
confirmation_deadline (baru v2.0)	DATETIME	Batas waktu konfirmasi penyedia sebelum pesanan kedaluwarsa, boleh kosong
Tabel payments (baru)
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
order_id	BIGINT UNSIGNED	FK ke orders, unik (satu pembayaran per pesanan)
payer_id	BIGINT UNSIGNED	FK ke users (pencari)
provider_id	BIGINT UNSIGNED	FK ke users (penyedia)
amount	DECIMAL(12,2)	Jumlah yang dibayar pencari
platform_fee	DECIMAL(12,2)	Biaya transaksi
provider_amount	DECIMAL(12,2)	Dana untuk penyedia = amount dikurangi platform_fee
method	VARCHAR(50)	Metode bayar (simulasi)
status	ENUM('failed','held','released','partially_refunded','refunded')	failed = Gagal (tidak ditahan), held = Ditahan, released = Dilepas, partially_refunded = Pengembalian dana sebagian (komplain), refunded = Pengembalian dana pembatalan penyedia (simulasi)
held_at, released_at	DATETIME	Waktu dana ditahan dan dilepas; released_at boleh kosong
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
refund_amount (baru v2.0)	DECIMAL(12,2)	Nominal pengembalian dana simulasi (bawaan 0.00)
refunded_at (baru v2.0)	DATETIME	Waktu pencatatan pengembalian dana simulasi, boleh kosong
Tabel messages (baru)
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
order_id	BIGINT UNSIGNED	FK ke orders
sender_id	BIGINT UNSIGNED	FK ke users (pengirim)
message	TEXT	Isi pesan
is_read	TINYINT(1)	Bawaan 0
created_at	TIMESTAMP	Waktu kirim
Tabel reviews
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
order_id	BIGINT UNSIGNED	FK ke orders, unik (satu ulasan per pesanan)
customer_id	BIGINT UNSIGNED	FK ke users (pemberi ulasan)
provider_id	BIGINT UNSIGNED	FK ke users (penyedia yang dinilai)
rating	TINYINT UNSIGNED	1 sampai 5
comment	TEXT	Ulasan, boleh kosong
created_at	TIMESTAMP	Waktu dibuat
Tabel complaints
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
user_id	BIGINT UNSIGNED	FK ke users (pengadu), ON DELETE CASCADE
order_id	BIGINT UNSIGNED	FK ke orders, boleh kosong, ON DELETE SET NULL
title	VARCHAR(150)	Judul pengaduan
description	TEXT	Isi pengaduan
category	VARCHAR(100)	Kategori pengaduan
status	ENUM('pending','processing','awaiting_customer_response','under_review','resolved','rejected')	Bawaan pending; awaiting_customer_response = menunggu tanggapan customer (3×24 jam); under_review = pemeriksaan ulang atas keberatan
provider_response (baru)	TEXT	Tanggapan penyedia, boleh kosong
provider_responded_at (baru)	DATETIME	Waktu tanggapan penyedia, boleh kosong
admin_response	TEXT	Tanggapan admin, boleh kosong
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
admin_decision (baru v2.0)	ENUM('partial_refund','reject_refund')	Keputusan admin: Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana (tanpa full refund); boleh kosong
refund_amount (baru v2.0)	DECIMAL(12,2)	Nominal pengembalian dana sebagian (simulasi) jika partial_refund, boleh kosong
decision_details (baru v2.0)	TEXT	Alasan dan rincian penyelesaian dari admin, boleh kosong
decision_sent_at (baru v2.0)	DATETIME	Waktu keputusan admin dikirimkan ke customer, boleh kosong
response_deadline (baru v2.0)	DATETIME	Batas waktu tanggapan customer (3 × 24 jam sejak decision_sent_at), boleh kosong
customer_response_status (baru v2.0)	ENUM('pending','accepted_by_customer','objected','auto_accepted')	Membedakan persetujuan eksplisit customer, pengajuan keberatan, dan diterima otomatis (tanpa tanggapan 3×24 jam); boleh kosong
customer_objection_reason (baru v2.0)	TEXT	Alasan keberatan yang diajukan customer, boleh kosong
customer_responded_at (baru v2.0)	DATETIME	Waktu customer menyetujui atau mengajukan keberatan, boleh kosong
is_final_decision (baru v2.0)	TINYINT(1)	Bawaan 0; bernilai 1 jika sudah merupakan keputusan akhir hasil pemeriksaan ulang
Tabel work_proofs (baru v2.0)
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK, auto increment
order_id	BIGINT UNSIGNED	FK ke orders, ON DELETE RESTRICT (tidak dihapus dari riwayat transaksi)
uploaded_by	BIGINT UNSIGNED	FK ke users (penyedia yang mengunggah bukti)
file_path	VARCHAR(255)	Path file foto bukti pekerjaan
notes	TEXT	Catatan tambahan bukti pekerjaan, boleh kosong
uploaded_at	TIMESTAMP	Waktu unggah bukti pekerjaan
Tabel complaint_evidences (baru v2.0)
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK, auto increment
complaint_id	BIGINT UNSIGNED	FK ke complaints, ON DELETE CASCADE
uploaded_by	BIGINT UNSIGNED	FK ke users (customer yang mengunggah bukti komplain)
file_path	VARCHAR(255)	Path file foto atau video bukti pendukung komplain
file_type	ENUM('image','video')	Jenis file bukti pendukung
created_at	TIMESTAMP	Waktu unggah
Tabel order_trip_locations (baru v2.0)
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK, auto increment
order_id	BIGINT UNSIGNED	FK ke orders, unik (satu pelacakan perjalanan per pesanan)
provider_id	BIGINT UNSIGNED	FK ke users (penyedia yang menuju lokasi customer)
trip_status	ENUM('not_started','on_the_way','arrived')	Bawaan not_started; pelacakan GPS hanya aktif saat on_the_way
latitude	DECIMAL(10,7)	Koordinat lintang terkini penyedia, boleh kosong
longitude	DECIMAL(10,7)	Koordinat bujur terkini penyedia, boleh kosong
started_at	DATETIME	Waktu penyedia menekan Mulai Perjalanan, boleh kosong
arrived_at	DATETIME	Waktu penyedia menekan Sudah Sampai, boleh kosong
last_updated_at	TIMESTAMP	Waktu pembaruan koordinat terakhir, boleh kosong
created_at, updated_at	TIMESTAMP	Waktu dibuat dan diperbarui
Tabel notifications
Nama kolom	Tipe data	Keterangan
id	BIGINT UNSIGNED	PK
user_id	BIGINT UNSIGNED	FK ke users (penerima), ON DELETE CASCADE
title	VARCHAR(150)	Judul notifikasi
message	TEXT	Isi notifikasi
type	VARCHAR(50)	Jenis notifikasi
reference_id	BIGINT UNSIGNED	Rujukan, misalnya id pesanan; boleh kosong
is_read	TINYINT(1)	Bawaan 0
created_at	TIMESTAMP	Waktu dibuat
Tabel personal_access_tokens (Laravel Sanctum)
Tabel standar milik Laravel Sanctum, dibuat oleh php artisan install:api. Tabel ini menggantikan tabel user_tokens buatan sendiri pada versi PHP native, sehingga tidak ada dua tabel token.
13. Relasi Antar Tabel
•	users 1 — banyak orders (sebagai customer_id): satu pencari dapat membuat banyak pesanan.
•	users 1 — banyak orders (sebagai provider_id): satu penyedia dapat menerima banyak pesanan.
•	users 1 — 1 provider_profiles: satu pengguna memiliki paling banyak satu profil penyedia.
•	users 1 — banyak services (sebagai provider_id): satu penyedia dapat memiliki banyak layanan.
•	categories 1 — banyak services: satu kategori dapat dipakai banyak layanan.
•	services 1 — banyak orders: satu layanan dapat dipesan berkali-kali.
•	orders 1 — 1 payments: satu pesanan memiliki satu pembayaran escrow.
•	orders 1 — banyak messages: satu pesanan memiliki banyak pesan chat.
•	orders 1 — 1 reviews: satu pesanan memiliki paling banyak satu ulasan.
•	orders 1 — banyak complaints: satu pesanan dapat memiliki beberapa pengaduan (order_id boleh kosong).
•	users 1 — banyak complaints, notifications, messages: satu pengguna dapat memiliki banyak pengaduan, notifikasi, dan pesan.
•	orders 1 — banyak work_proofs: satu pesanan dapat memiliki satu atau lebih foto bukti pekerjaan (wajib minimal satu sebelum selesai; tidak dihapus).
•	complaints 1 — banyak complaint_evidences: satu pengaduan dapat memiliki satu atau lebih bukti pendukung berupa foto atau video.
•	orders 1 — 1 order_trip_locations: satu pesanan memiliki satu catatan pemantauan lokasi perjalanan penyedia.
Catatan implementasi: tentukan kebijakan penghapusan foreign key dengan hati-hati. Riwayat pesanan, transaksi, dan ulasan tidak boleh hilang tanpa sengaja. Untuk data yang sudah dipakai, gunakan penonaktifan (kolom status) daripada penghapusan permanen.
14. Nilai Status
14.1 Status pesanan
Nilai di database	Label di aplikasi	Arti
pending	Menunggu Konfirmasi Provider	Pesanan baru dikirim dan menunggu keputusan Terima atau Tolak dari penyedia.
accepted	Dikonfirmasi	Penyedia menerima pesanan; menunggu pembayaran escrow.
rejected	Ditolak	Penyedia menolak pesanan disertai alasan; customer belum perlu membayar. Status akhir.
in_progress	Dikerjakan	Dana sudah ditahan dan pekerjaan sedang dikerjakan.
awaiting_confirmation	Menunggu Konfirmasi Customer	Penyedia telah mengunggah bukti pekerjaan dan menandai selesai; menunggu konfirmasi atau komplain dari customer.
completed	Selesai	Pencari mengonfirmasi; dana dilepas. Status akhir.
cancelled	Dibatalkan	Pesanan dibatalkan sebelum dana ditahan. Status akhir.
expired	Kedaluwarsa	Penyedia tidak merespons sampai batas waktu konfirmasi; customer diberi notifikasi. Status akhir.
14.2 Perpindahan status pesanan
Perpindahan di luar tabel berikut ditolak API dengan kode 422.
Dari	Ke	Dilakukan oleh	Syarat
pending	accepted	Penyedia pemilik layanan	Tidak ada
pending	rejected	Penyedia pemilik layanan	Tidak ada
pending	cancelled	Pencari	Tidak ada
accepted	in_progress	Penyedia	Pembayaran berstatus held (Ditahan)
accepted	cancelled	Pencari atau penyedia	Belum ada pembayaran
in_progress	awaiting_confirmation	Penyedia	Minimal satu foto bukti pekerjaan telah diunggah
awaiting_confirmation	completed	Pencari	Tidak ada komplain aktif; dana otomatis berubah menjadi released (Dilepas)
pending	expired	Sistem	Melewati batas waktu konfirmasi penyedia
accepted	cancelled	Penyedia	Bila pembayaran sudah held, sistem memproses simulasi pengembalian dana sesuai kebijakan pembatalan
14.3 Status lainnya
Objek	Nilai	Arti
Pembayaran (payments.status)	failed, held, released, partially_refunded, refunded	Gagal (tidak ditahan), Ditahan, Dilepas, Pengembalian Dana Sebagian (komplain), dan Pengembalian Dana pembatalan penyedia (simulasi).
Pengaduan (complaints.status)	pending, processing, awaiting_customer_response, under_review, resolved, rejected	Menunggu, Diproses, Menunggu Tanggapan Customer (3×24 jam), Pemeriksaan Ulang Keberatan, Selesai, dan Ditolak.
Verifikasi penyedia (provider_profiles.verified)	pending, approved, rejected	Menunggu verifikasi, Disetujui, dan Ditolak.
Ketersediaan (provider_profiles.availability)	ready, not_ready	Ready dan Tidak Ready.
Akun (users.status)	active, inactive, blocked	Aktif, Nonaktif, dan Diblokir.
Layanan dan kategori (status)	active, inactive	Aktif dan Nonaktif.
Keputusan komplain (complaints.admin_decision)	partial_refund, reject_refund	Pengembalian Dana Sebagian dan Penolakan Pengembalian Dana (tanpa pengembalian dana penuh).
Tanggapan customer (complaints.customer_response_status)	pending, accepted_by_customer, objected, auto_accepted	Menunggu tanggapan, Disetujui eksplisit oleh customer, Mengajukan keberatan, dan Diterima otomatis (tanpa tanggapan 3×24 jam).
Perjalanan penyedia (order_trip_locations.trip_status)	not_started, on_the_way, arrived	Belum berangkat, Sedang dalam perjalanan (pelacakan GPS aktif), dan Sudah sampai (pelacakan berhenti).
15. Integrasi dan Spesifikasi API
Aplikasi Android dan website admin menggunakan backend Laravel dan database MySQL yang sama. Keduanya berkomunikasi lewat REST API dengan JSON; hanya API yang berhubungan dengan database. Endpoint di bawah adalah rancangan; nama route, autentikasi, dan izin akses diterapkan dan diuji saat implementasi. Unggah foto, bila dipakai, menggunakan multipart/form-data.
15.1 Header dan format respons
•	Accept: application/json pada semua permintaan, supaya kesalahan validasi dikembalikan sebagai JSON.
•	Content-Type: application/json pada permintaan yang membawa isi.
•	Authorization: Bearer <token> pada endpoint yang butuh login.
Respons berhasil:
{ "status": true, "message": "Login berhasil", "data": { "token": "...", "user": { "id": 1, "name": "Nisa Putri", "role": "user" } } }
Respons gagal:
{ "status": false, "message": "Data tidak valid", "errors": { "email": ["Email wajib diisi"] } }
Kode	Arti
200, 201	Berhasil; 201 untuk data baru.
401	Token tidak ada, tidak valid, atau kedaluwarsa.
403	Peran atau hak akses tidak cukup, atau akun tidak aktif.
404	Data tidak ditemukan.
422	Validasi gagal, atau perpindahan status tidak diizinkan.
500	Kesalahan server.
15.2 Daftar endpoint
Kolom Use case merujuk ke bagian 8. Login admin (UC-22) memakai POST /api/login; website admin hanya melanjutkan bila peran akun adalah admin.
Metode	Endpoint	Kegunaan	Akses	Use case
POST	/api/register	Registrasi (multipart/form-data jika penyedia); penyedia melengkapi jenis kelamin, kecamatan, desa, alamat, pengalaman (opsional), foto KTP privat, dokumen pendukung (opsional), persetujuan S&K	Publik	UC-01
POST	/api/login	Login; mengembalikan token dan data pengguna	Publik	UC-02, UC-22
POST	/api/logout	Mencabut token yang dipakai	Login	Tambahan
GET	/api/profile	Mengambil profil sendiri	Login	Tambahan
POST	/api/profile	Mengubah nama, telepon, dan foto	Login	Tambahan
GET	/api/home	Kategori dan rekomendasi jasa untuk beranda	Login	UC-03
GET	/api/categories	Daftar kategori aktif	Publik	UC-04
GET	/api/services	Daftar layanan aktif; filter category_id	Publik	UC-04
GET	/api/services/search	Pencarian biasa & filter; parameter q, category_id, min_price, max_price, ready_only, sort_by=nearest, latitude, longitude, district, village	Login	UC-05
GET	/api/services/{id}	Detail layanan	Publik	UC-06
GET	/api/providers	Daftar penyedia yang disetujui	Publik	UC-06
GET	/api/providers/{id}	Profil penyedia	Publik	UC-06
GET	/api/providers/{id}/rating	Rating rata-rata dan jumlah ulasan	Publik	UC-06, FR-34
GET	/api/providers/{id}/reviews	Ulasan penyedia	Publik	UC-06
PUT	/api/provider/profile	Membuat atau mengubah profil penyedia: keahlian, area layanan, alamat	Login	UC-13
PUT	/api/provider/availability	Mengubah status Ready atau Tidak Ready	Penyedia	UC-16
GET	/api/provider/services	Layanan milik sendiri	Penyedia	UC-14
POST	/api/provider/services	Menambah layanan	Penyedia	UC-14
PUT	/api/provider/services/{id}	Mengubah layanan	Penyedia	UC-14
PATCH	/api/provider/services/{id}/price	Mengubah harga layanan	Penyedia	UC-15
DELETE	/api/provider/services/{id}	Menghapus layanan; bila sudah dipakai pesanan, dinonaktifkan	Penyedia	UC-14
POST	/api/orders	Membuat pesanan; isi: service_id, service_address, scheduled_at, notes	Login	UC-07
GET	/api/orders	Pesanan sendiri; type bernilai customer atau provider	Login	UC-09, UC-17
GET	/api/orders/{id}	Detail pesanan, hanya untuk pihak terkait	Login	UC-09
PUT	/api/orders/{id}/status	Mengubah status: accepted, rejected (wajib rejection_reason), in_progress (syarat dana held), awaiting_confirmation (syarat bukti pekerjaan sudah diunggah)	Penyedia	UC-17 sampai UC-20
POST	/api/orders/{id}/cancel	Pembatalan pesanan sesuai aturan 11.1 nomor 7	Login	Tambahan
POST	/api/orders/{id}/payment	Pembayaran escrow (simulasi, tanpa COD); jika berhasil dana menjadi held, jika gagal status failed dan tidak ditahan	Login	UC-08, UC-31
POST	/api/orders/{id}/confirm	Konfirmasi selesai; pesanan completed, dana released	Login	UC-10, UC-31
POST	/api/orders/{id}/review	Memberi rating dan comment	Login	UC-11
GET	/api/orders/{id}/messages	Membaca pesan chat pesanan	Login	UC-30
POST	/api/orders/{id}/messages	Mengirim pesan chat	Login	UC-30
POST	/api/complaints	Mengajukan komplain (multipart/form-data: alasan & bukti foto/video); otomatis menahan pelepasan dana	Login	UC-12
GET	/api/complaints	Pengaduan milik sendiri beserta tanggapan	Login	UC-12
GET	/api/provider/complaints	Pengaduan pada pesanan milik penyedia	Penyedia	UC-21
POST	/api/complaints/{id}/response	Tanggapan penyedia	Penyedia	UC-21
GET	/api/notifications	Daftar notifikasi	Login	Tambahan
GET	/api/notifications/unread-count	Jumlah belum dibaca	Login	Tambahan
PUT	/api/notifications/{id}/read	Menandai dibaca	Login	Tambahan
DELETE	/api/notifications/{id}	Menghapus notifikasi	Login	Tambahan
GET	/api/admin/dashboard	Ringkasan pengguna, pesanan, transaksi, dan pengaduan	Admin	UC-28
GET	/api/admin/users	Daftar pengguna	Admin	UC-23
PUT	/api/admin/users/{id}	Mengubah data dan status akun	Admin	UC-23
DELETE	/api/admin/users/{id}	Menonaktifkan akun (bukan hapus permanen)	Admin	UC-23
GET	/api/admin/providers	Penyedia beserta status verifikasi	Admin	UC-24
PUT	/api/admin/providers/{id}/verification	Menyetujui atau menolak penyedia	Admin	UC-24
GET, POST	/api/admin/categories	Daftar dan tambah kategori	Admin	UC-25
PUT, DELETE	/api/admin/categories/{id}	Mengubah atau menonaktifkan kategori	Admin	UC-25
GET	/api/admin/orders	Semua pesanan	Admin	UC-28
GET	/api/admin/transactions	Transaksi beserta statusnya (Ditahan, Dilepas)	Admin	UC-26
GET	/api/admin/complaints	Semua pengaduan beserta tanggapan penyedia	Admin	UC-27
PUT	/api/admin/complaints/{id}	Mengubah status dan menulis tanggapan admin	Admin	UC-27
GET	/api/admin/providers/{id}/documents/{type}	Mengunduh/melihat dokumen identitas privat penyedia (ktp atau supporting_document)	Admin	UC-24
POST	/api/orders/{id}/work-proofs	Mengunggah foto bukti pekerjaan (multipart/form-data) sebelum menandai selesai	Penyedia	UC-33
GET	/api/orders/{id}/work-proofs	Melihat daftar foto bukti pekerjaan pada pesanan terkait	Login (Pihak terkait / Admin)	UC-33
PUT	/api/admin/complaints/{id}/decision	Menetapkan keputusan komplain (partial_refund / reject_refund), alasan, rincian penyelesaian; mulai timer 3×24 jam	Admin	UC-27, UC-34
POST	/api/complaints/{id}/decision-response	Customer menyetujui keputusan atau mengajukan keberatan dalam batas 3 × 24 jam	Login (Customer)	UC-34
PUT	/api/admin/complaints/{id}/final-decision	Admin menetapkan keputusan akhir setelah pemeriksaan ulang keberatan customer	Admin	UC-27, UC-34
POST	/api/orders/{id}/trip/start	Penyedia menekan Mulai Perjalanan setelah dana Ditahan; mengaktifkan pelacakan lokasi	Penyedia	UC-35
PUT	/api/orders/{id}/trip/location	Memperbarui koordinat latitude & longitude penyedia selama perjalanan berlangsung	Penyedia	UC-35
POST	/api/orders/{id}/trip/arrive	Penyedia menekan Sudah Sampai; menghentikan pelacakan lokasi perjalanan	Penyedia	UC-35
GET	/api/orders/{id}/trip/location	Melihat posisi terkini dan status perjalanan penyedia pada peta	Login (Customer / Penyedia)	UC-35
Kolom customer_id, user_id, dan provider_id tidak dikirim di isi permintaan; identitas diambil dari token. Notifikasi tidak dibuat lewat endpoint, tetapi oleh sistem.
15.3 Spesifikasi Detail Endpoint Baru dan yang Diubah
Tabel berikut merinci spesifikasi endpoint yang ditambahkan atau disesuaikan pada versi 2.0.
Metode & URL	Aktor / Role	Parameter / Request Body	Respons Utama	Validasi & Aturan Akses
POST /api/register (disesuaikan)	Publik	multipart/form-data: name, email, phone, password, role (customer/provider). Khusus provider: gender, district, village, address, work_experience (opsional), ktp_photo (file gambar), supporting_document (file opsional), terms_accepted (true).	201: token Bearer, data user, dan status profil provider (verified: pending).	Email unik; khusus provider wajib ktp_photo dan terms_accepted=true; file disimpan di storage privat.
GET /api/admin/providers/{id}/documents/{type}	Admin	Path: id (provider_profile_id), type (ktp | supporting_document).	200: stream file gambar/dokumen identitas privat.	Dilindungi middleware admin; akses selain admin ditolak (403); URL publik tidak tersedia.
GET /api/services/search (disesuaikan)	Login	Query: q, category_id, min_price, max_price, ready_only (0/1), sort_by (nearest), latitude, longitude, district, village, page.	200: daftar layanan aktif terpaginasi milik penyedia disetujui (terurut jarak terdekat bila koordinat tersedia).	Hanya tampilkan provider verified=approved & layanan active; tanpa Smart Matching; fallback district/village jika tanpa koordinat.
POST /api/orders/{id}/work-proofs	Penyedia	multipart/form-data: photo (wajib, jpg/png), notes (opsional).	201: data work_proof (id, order_id, file_path, uploaded_by, uploaded_at).	Hanya penyedia pemilik pesanan; pesanan wajib berstatus in_progress; bukti tidak dapat dihapus.
GET /api/orders/{id}/work-proofs	Customer terkait, Penyedia terkait, Admin	Path: id (order_id).	200: daftar bukti pekerjaan beserta waktu unggah dan pengunggah.	Pihak di luar pesanan (selain admin) ditolak (403).
POST /api/complaints (disesuaikan)	Customer	multipart/form-data: order_id, title, description (alasan), category, evidences[] (foto/video pendukung).	201: data komplain (status: pending) beserta daftar bukti; dana pesanan tetap ditahan.	Hanya customer pemilik pesanan; validasi format foto/video; mencegah pelepasan dana selama komplain aktif.
PUT /api/admin/complaints/{id}/decision	Admin	JSON: admin_decision (partial_refund | reject_refund), refund_amount (wajib jika partial_refund), decision_details (alasan & rincian).	200: komplain berstatus awaiting_customer_response, decision_sent_at, response_deadline (+72 jam).	Hanya admin; tidak menerima full refund; mengirim notifikasi keputusan ke customer.
POST /api/complaints/{id}/decision-response	Customer	JSON: action (accept | object), objection_reason (wajib jika object).	200: jika accept → status resolved & simulasi transaksi dijalankan (accepted_by_customer); jika object → status under_review (objected) dan dana tetap ditahan.	Hanya customer pemilik komplain; harus sebelum response_deadline (3×24 jam); jika lewat 3×24 jam tanpa tanggapan, sistem menandai auto_accepted.
PUT /api/admin/complaints/{id}/final-decision	Admin	JSON: admin_decision (partial_refund | reject_refund), refund_amount (jika partial_refund), decision_details.	200: komplain berstatus resolved, is_final_decision=1, simulasi pencatatan transaksi dijalankan, notifikasi ke customer & provider.	Hanya admin; komplain harus berstatus under_review; dana dilepas/dicatat refund sebagian setelah keputusan akhir.
POST /api/orders/{id}/trip/start	Penyedia	JSON: latitude, longitude (koordinat awal perjalanan).	200: trip_status=on_the_way, started_at, koordinat awal.	Hanya penyedia pemilik pesanan; syarat pembayaran berstatus held; menolak jika dana belum ditahan.
PUT /api/orders/{id}/trip/location	Penyedia	JSON: latitude, longitude.	200: koordinat terbarui dan last_updated_at.	Hanya penyedia pemilik pesanan; hanya diterima saat trip_status=on_the_way.
POST /api/orders/{id}/trip/arrive	Penyedia	Body kosong atau koordinat akhir opsional.	200: trip_status=arrived, arrived_at; pembaruan lokasi dihentikan.	Hanya penyedia pemilik pesanan; trip_status harus on_the_way.
GET /api/orders/{id}/trip/location	Customer terkait, Penyedia terkait	Path: id (order_id).	200: trip_status, latitude, longitude, last_updated_at.	Hanya customer atau penyedia pada pesanan terkait (403 untuk pihak lain).
16. Teknologi Pengembangan
Komponen	Teknologi
Aplikasi mobile	Kotlin, Android XML Views (`res/layout`, ViewBinding, ConstraintLayout, Material Components, ViewPager2), Android Studio, Android 7.0 (API 24) atau lebih baru; HTTP client untuk memanggil API (misalnya Retrofit)
Backend	Laravel dan PHP 8.2 atau lebih baru
Website admin	Laravel (Blade), HTML, CSS, JavaScript; UI framework ditentukan tim (misalnya Bootstrap 5)
Database	MySQL atau MariaDB, charset utf8mb4; migration dan seeder Laravel
API	Laravel REST API dengan format JSON
Autentikasi API	Laravel Sanctum (token Bearer)
Pengujian API	Postman
Editor dan alat	Android Studio, Visual Studio Code, XAMPP atau Laragon, Git
17. Pengujian dan Kriteria Penerimaan
Area uji	Kriteria penerimaan
Registrasi	Akun baru tersimpan; email terdaftar ditolak. Pendaftaran penyedia wajib melengkapi data identitas, foto KTP asli, dan persetujuan syarat & ketentuan; pengalaman kerja & dokumen pendukung bersifat opsional; foto KTP tersimpan privat dan tidak dapat diakses publik.
Login	Akun valid mendapat token; kredensial salah ditolak (401); akun nonaktif atau diblokir ditolak (403).
Hak akses	Pengguna biasa tidak dapat memanggil endpoint admin; pengguna tidak dapat melihat atau mengubah data milik pengguna lain meski mengganti id di permintaan.
Beranda dan kategori	Kategori aktif dan rekomendasi jasa tampil; daftar jasa per kategori sesuai.
Pencarian, Filter Ready, dan Lokasi Terdekat	Filter kata kunci, kategori, harga, dan Ready berjalan akurat; pengurutan lokasi terdekat bekerja saat izin GPS diberikan; pencarian manual kecamatan/desa tersedia saat izin GPS tidak diberikan; hanya penyedia disetujui dan layanan aktif yang tampil; tidak ada pembobotan Smart Matching.
Pemesanan	Pesanan tersimpan dengan kode unik, harga disalin, status Menunggu Konfirmasi Provider, dan penyedia menerima notifikasi. Jika penyedia menolak sebelum pembayaran, status Ditolak beserta alasan, customer diberi notifikasi tanpa refund. Jika penyedia menerima, status Dikonfirmasi dan customer diarahkan membayar.
Alur status	Hanya perpindahan pada bagian 14.2 yang diterima; selainnya ditolak dengan 422.
Chat	Pesan tersimpan dan terbaca oleh dua pihak pada pesanan; pihak lain ditolak; chat hanya baca setelah pesanan berakhir.
Escrow	Pembayaran berhasil mengubah dana menjadi Ditahan; pembayaran gagal tidak boleh dicatat sebagai Ditahan; penyedia dilarang mengerjakan sebelum dana Ditahan; konfirmasi selesai melepas dana dikurangi biaya transaksi; dana tetap ditahan saat komplain/pemeriksaan ulang; tidak ada opsi COD.
Ulasan	Hanya pencari pemilik pesanan Selesai; satu ulasan per pesanan; rating di luar 1 sampai 5 ditolak; rating rata-rata penyedia terbarui.
Pengaduan	Customer dapat mengajukan komplain beserta alasan dan bukti foto/video; dana otomatis ditahan; admin dapat memeriksa bukti pekerjaan & bukti komplain lalu menetapkan Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana (tanpa full refund).
Kelola penyedia dan layanan	Penyedia dapat menambah, mengubah, menonaktifkan layanan, mengubah harga, dan mengatur ketersediaan; harga baru tidak mengubah pesanan lama.
Website admin	Admin dapat login, melihat dashboard, memeriksa foto KTP/dokumen identitas secara privat dan memverifikasi penyedia, mengelola pengguna & kategori, memantau transaksi, serta memutus dan memeriksa ulang komplain.
Integrasi Android	Data yang dikirim dari aplikasi tersimpan di database dan tampil di website admin.
Performa	Respons API maksimal 3 detik pada koneksi normal untuk skenario di atas.
Splash Screen & Onboarding	Splash Screen tampil saat aplikasi dibuka, dilanjutkan 3 halaman Onboarding (Temukan Jasa Terpercaya, Tawarkan Jasa Anda, Satu Aplikasi Dua Peran) dengan navigasi antarhalaman, tombol lanjut, dan tombol mulai yang mengarah ke autentikasi.
Upload & Tampilan Bukti Pekerjaan	Penyedia tidak dapat menandai pesanan selesai sebelum mengunggah foto bukti pekerjaan; setelah diunggah, status menjadi Menunggu Konfirmasi Customer; foto, waktu unggah, dan pengunggah tersimpan permanen serta dapat dilihat customer dan admin.
Tanggapan Keputusan Komplain (3 × 24 Jam) & Pemeriksaan Ulang	Customer dapat menyetujui keputusan admin (accepted_by_customer → eksekusi simulasi); customer dapat mengajukan keberatan dalam 3 × 24 jam (objected → dana tetap ditahan & admin melakukan pemeriksaan ulang hingga keputusan akhir); jika customer tidak menanggapi selama 3 × 24 jam, keputusan dianggap diterima otomatis (auto_accepted) dan dibedakan statusnya dari persetujuan eksplisit.
Pemantauan Perjalanan Penyedia pada Peta	Setelah dana Ditahan, penyedia menekan Mulai Perjalanan dan memberi izin GPS → lokasi terbarui dan tampil di peta customer; jika izin GPS ditolak/bermasalah, tampil pesan informasi; saat penyedia menekan Sudah Sampai, pelacakan berhenti dan lokasi tidak dilacak di luar perjalanan pesanan.
18. Batasan Proyek
•	Proyek merupakan prototipe akademik untuk wilayah Bengkalis, bukan layanan komersial.
•	Pembayaran escrow bersifat simulasi: tidak ada uang sungguhan dan tidak ada integrasi payment gateway.
•	Mekanisme komplain dan pengembalian dana (Pengembalian Dana Sebagian pada komplain atau pengembalian dana akibat pembatalan penyedia) berupa simulasi pencatatan transaksi, bukan pengembalian uang sungguhan. Keputusan pengembalian dana penuh pada komplain dan metode pembayaran COD berada di luar ruang lingkup versi 2.0.
•	Aplikasi mobile hanya untuk Android 7.0 (API 24) ke atas.
•	Website admin difokuskan untuk admin; pencari dan penyedia memakai aplikasi Android.
•	Notifikasi push berada di luar ruang lingkup awal. Pemantauan perjalanan pada peta dan pengurutan lokasi terdekat memakai koordinat GPS dengan pembaruan berkala (polling) tanpa WebSocket real-time.
•	Chat memakai pengambilan pesan berkala (polling); komunikasi real-time berada di luar ruang lingkup awal.
•	Unggah foto profil dan foto layanan bersifat opsional.
•	Deployment produksi berada di luar ruang lingkup; demo berjalan di satu laptop.
•	Detail desain visual halaman onboarding (warna, font, ilustrasi, ikon, dekorasi, dan komposisi visual) berada di luar ruang lingkup dokumen PRD ini dan ditetapkan pada tahap desain berikutnya.
19. Rencana Tahapan Pengerjaan
Tahap	Aktivitas	Hasil
1. Analisis	Finalisasi kebutuhan, use case, alur, dan desain database.	PRD dan rancangan database
2. Setup	Membuat proyek Laravel, konfigurasi MySQL, dan Sanctum.	Kerangka backend
3. Database	Migration, model, relasi, dan seeder (kategori, akun admin, akun contoh).	Database siap digunakan
4. API inti	Registrasi, login, katalog, pencarian, pemesanan, dan ulasan.	REST API inti dan koleksi Postman
5. API lanjutan	Chat, escrow, pengaduan, notifikasi, dan endpoint admin.	REST API lengkap
6. Aplikasi Android	Layar mode Pencari dan Penyedia, pemanggilan API, penyimpanan token.	Aplikasi Android
7. Website admin	Dashboard, pengguna, penyedia, kategori, transaksi, dan pengaduan.	Website admin
8. Integrasi dan pengujian	Uji alur 10.1 sampai 10.3 di laptop demo, perbaiki, siapkan data demo dan cadangan database.	Versi prototipe teruji
Peran dalam tim: Backend (Laravel) memegang tahap 2 sampai 5; Frontend Mobile (Kotlin) memegang tahap 6; Dokumentator menyusun dokumen dan bahan presentasi. Pelaksana website admin (tahap 7) perlu ditetapkan (bagian 22). Tanggal tenggat belum diketahui, sehingga tahapan belum bertanggal.
20. Catatan Konvensi Laravel
Database SiBantu memakai nama tabel dan kolom berbahasa Inggris, sehingga sebagian besar sesuai dengan konvensi bawaan Laravel (users, created_at, updated_at) dan model tidak perlu mengatur nama tabel.
•	Beberapa tabel hanya memiliki created_at tanpa updated_at (categories, provider_profiles, reviews, notifications, messages, complaint_evidences), serta work_proofs yang hanya memakai uploaded_at. Sesuaikan const UPDATED_AT = null; pada model terkait.
•	Tabel users memiliki kolom tambahan (phone, role, photo, status) dan tidak memiliki email_verified_at dan remember_token bawaan Laravel. Sesuaikan migration dan $fillable; jangan membuat tabel pengguna kedua.
•	Password wajib disimpan dalam bentuk hash. Hash bcrypt ($2y$) dari versi PHP native kompatibel dengan Laravel.
•	Gunakan Laravel Sanctum: tambahkan HasApiTokens pada model User. Tabel personal_access_tokens menggantikan user_tokens.
•	Kolom ENUM dibuat dengan $table->enum(...) pada migration. Nilai baru pada orders.status dan kolom baru pada provider_profiles dan complaints dibuat lewat migration tambahan atau langsung pada migration tabelnya.
•	Aturan hak akses dibuat sebagai middleware peran admin dan pemeriksaan kepemilikan (policy) pada pesanan, pengaduan, dan pesan.
•	Atur APP_TIMEZONE=Asia/Jakarta dan database sibantu_db pada file .env.
•	Simpan file foto KTP dan dokumen pendukung penyedia pada disk privat Laravel (misalnya storage/app/private), bukan pada folder public, dan sajikan hanya melalui endpoint admin yang dilindungi middleware peran admin.
21. Risiko dan Asumsi
21.1 Risiko
Risiko	Dampak	Penanganan
Cakupan besar (chat, escrow, komplain, peta perjalanan) dengan waktu terbatas	Fitur belum selesai saat demo	Kerjakan prioritas Wajib bertahap: API inti dulu, lalu chat dan escrow sederhana
Format JSON atau nama field berubah di tengah jalan	Aplikasi Android atau website admin rusak	Bekukan format sejak awal; kabari tim sebelum mengubah; Postman menjadi acuan
API belum siap saat klien membutuhkannya	Anggota lain menunggu	Beri contoh respons tiruan; selesaikan login dan katalog lebih dulu
Emulator tidak dapat menjangkau API	Demo gagal	Pakai 10.0.2.2, aktifkan izin HTTP biasa, uji di laptop demo sehari sebelumnya
Pengguna bertindak atas nama orang lain (API PHP native menerima id dari isi permintaan)	Data pengguna dapat dimanipulasi	Ambil identitas dari token; uji dengan token pengguna lain
Perubahan database (status baru, tabel payments dan messages)	Data lama tidak sesuai skema baru	Gunakan migration dan seeder; jalankan php artisan migrate:fresh --seed; cadangkan .sql
Data demo rusak atau kosong	Demo tampak tidak meyakinkan	Seeder dan cadangan .sql
21.2 Asumsi
•	Pembayaran dan pengembalian dana (refund) dilakukan lewat simulasi escrow; tidak ada uang sungguhan, tidak ada payment gateway, dan tidak ada metode pembayaran COD.
•	Satu pesanan berisi satu layanan tanpa kuantitas.
•	Penyedia harus disetujui admin sebelum layanannya tampil di katalog.
•	Akun admin dibuat lewat seeder, bukan lewat pendaftaran di aplikasi.
•	Website admin memanggil API yang sama dengan aplikasi Android.
•	Demo berjalan lokal di satu laptop.
22. Pertanyaan Terbuka
•	Berapa besaran biaya transaksi (persentase atau nominal tetap) pada escrow?
•	Apakah pesanan yang tidak dikonfirmasi pencari dalam batas waktu tertentu diselesaikan otomatis? Bila ya, berapa lama?
•	Metode bayar apa saja yang ditampilkan pada simulasi escrow?
•	Siapa yang mengerjakan website admin, dan apakah dosen mewajibkan website admin sebagai proyek terpisah yang memanggil API?
•	Apakah layanan baru langsung tampil atau menunggu persetujuan admin (selain verifikasi penyedia)?
•	Apakah unggah foto layanan dan foto profil wajib untuk demo?
•	Kapan tenggat dan jadwal demo dari dosen?
•	Apakah FR-31 sampai FR-36 serta use case baru versi 2.0 (UC-32 sampai UC-35) perlu disinkronkan ke diagram presentasi?
•	Berapa batas waktu konfirmasi pesanan oleh penyedia sebelum status pesanan otomatis berubah menjadi Kedaluwarsa (expired)?
•	Bagaimana kebijakan detail pengembalian dana simulasi apabila penyedia membatalkan pesanan setelah pembayaran customer berhasil (dana sudah Ditahan)?
•	Berapa interval waktu (dalam detik) pembaruan koordinat GPS penyedia selama perjalanan berlangsung?
•	Berapa batas maksimal ukuran file dan jumlah unggahan foto bukti pekerjaan serta foto/video bukti pendukung komplain?
•	Apakah pengajuan keberatan customer terhadap keputusan komplain dibatasi maksimal satu kali pemeriksaan ulang sebelum keputusan akhir ditetapkan?
23. Informasi yang Perlu Dilengkapi Tim
Data	Isian
Nama dosen/pembimbing	........................................................
Nama kelompok	Tim SiBantu
Nama anggota 1	Khairunnisa Nayla Zulvita — NIM 6304240008 — Programmer Backend (Laravel)
Nama anggota 2	Rafida Susanti — NIM 6304240002 — Programmer Frontend Mobile (Kotlin)
Nama anggota 3	Dahlia Ayulestari — NIM 6304240021 — Dokumentator
Email tim	........................................................
Instagram tim	........................................................
Program studi / kelas	........................................................

 REVISI FINAL DAN SPESIFIKASI IMPLEMENTASI ANDROID
SI BANTU — PRODUCT REQUIREMENTS DOCUMENT
Dokumen dasar: PRD SiBantu Versi 2.0 | Revisi: 13 Desember 2026
Dokumen ini merupakan revisi langsung atas PRD versi 2.0. Seluruh bab, tabel, spesifikasi, dan diagram yang masih relevan dari dokumen asli dipertahankan. Bagian revisi di bawah menjadi ketentuan terbaru dan mengikat apabila terdapat perbedaan dengan uraian lama. Dokumen ini memfokuskan pekerjaan tahap sekarang pada aplikasi Android untuk Pencari Jasa dan Penyedia Jasa; backend, database, REST API, serta website admin yang telah dipersiapkan tim tidak dibangun ulang.
Penanda kepastian: “TERCANTUM DI PRD” berarti telah dituliskan pada dokumen sumber, bukan bukti bahwa endpoint atau struktur tersebut sudah aktif di server. “PERLU VERIFIKASI BACKEND” berarti harus dicocokkan dengan migration, model, route:list, controller, Postman, dan database aktual. “USULAN” berarti rancangan tambahan yang belum boleh dianggap tersedia.
Daftar Isi
Daftar isi otomatis dapat diperbarui di Microsoft Word melalui References → Update Table. Struktur heading dokumen telah menggunakan Heading 1–3.

1. Ketentuan Revisi dan Batas Proyek
1.1 Keputusan produk terbaru
•	Nama produk tetap Si Bantu. Tujuan utamanya tetap mempertemukan masyarakat dengan penyedia jasa lokal.
•	Fokus pengembangan pada tahap ini adalah aplikasi Android Kotlin untuk dua mode: Pencari Jasa dan Penyedia Jasa.
•	Backend Laravel, database MySQL/MariaDB, REST API, dan website admin merupakan sistem yang telah dipersiapkan tim. Android wajib mengintegrasikan sistem tersebut dan tidak mengakses database secara langsung.
•	Website admin tetap digunakan admin untuk verifikasi penyedia, pengelolaan pengguna/kategori, pemantauan transaksi, dan penanganan komplain. Pembuatan ulang website admin bukan ruang lingkup Android.
•	Teknologi yang disebutkan pada dokumen asli dipertahankan sepanjang sesuai implementasi aktual: Kotlin, Android Studio, Laravel/PHP 8.2 (perlu verifikasi versi server), MySQL/MariaDB, Sanctum, dan Laravel Blade.
•	Desain Figma dan screenshot yang diberikan tim menjadi acuan utama UI. PRD ini menjelaskan fungsi dan perilaku; ukuran, warna, font, ikon, jarak, dan komposisi visual mengikuti Figma, bukan dibuat ulang berdasarkan selera pengembang.
1.2 Pemisahan fakta, kebutuhan, dan rekomendasi
Kategori	Makna dalam dokumen ini	Tindakan tim Android
Kebutuhan produk ditetapkan	Fitur/perilaku yang wajib tersedia menurut keputusan terbaru.	Implementasikan pada UI dan integrasikan ke API yang sesuai.
Tercantum di PRD sumber	Tabel, kolom, endpoint, atau teknologi yang sudah dituliskan di PRD 2.0.	Jangan menganggapnya otomatis aktif; cocokkan dengan sistem aktual.
Perlu verifikasi backend	Detail implementasi belum dapat dibuktikan hanya dari PRD.	Minta konfirmasi backend sebelum mengunci model/API Android.
Usulan / belum terverifikasi	Rancangan untuk menutup kebutuhan yang belum didukung dokumentasi.	Jangan panggil sebagai endpoint aktif sebelum disetujui dan dibuat backend.

1.3 Wilayah operasional
Wilayah awal adalah Kecamatan Bengkalis dan Kecamatan Bantan, Kabupaten Bengkalis, Provinsi Riau. Pencarian lokasi dapat dipersempit ke desa/kelurahan. Pengembangan wilayah lain dilakukan bertahap dan tidak boleh diasumsikan tersedia pada rilis awal.
2. Kategori dan Data Layanan
Si Bantu memiliki tepat lima kategori utama. Beranda menampilkan empat kategori terlebih dahulu dan tombol “Lihat Semua” membuka kelima kategori. Daftar berikut merupakan master kategori produk; ejaan label tampilan harus konsisten pada aplikasi dan data kategori backend.
No	Nama kategori resmi	Catatan
1	Service AC	Gunakan ejaan ini secara konsisten.
2	Teknisi	Layanan teknisi umum sesuai data penyedia.
3	Jasa Ketik	Contoh satuan dapat per halaman/dokumen, bukan aturan wajib.
4	Perbaikan Rumah	Contoh pekerjaan perbaikan rumah.
5	Jasa Rumah Tangga	Contoh jasa rumah tangga.

2.1 Satuan harga fleksibel
Satuan harga tidak dikunci berdasarkan kategori. Penyedia menentukan sendiri nama layanan, deskripsi, harga, dan satuan harga. Contoh “per unit”, “per kunjungan”, “per pekerjaan”, “per halaman”, “per dokumen”, “per jam”, atau “per pakaian” hanya contoh, bukan daftar pilihan tertutup. Nilai satuan disimpan sebagai atribut layanan (kolom price_unit telah tercantum pada tabel services di PRD sumber) dan ditampilkan pada daftar serta detail layanan.
Validasi minimal: harga harus numerik dan lebih besar dari nol; satuan harga wajib diisi sebagai teks yang jelas; perubahan harga setelah pesanan dibuat tidak mengubah snapshot harga pesanan yang sudah tersimpan.
3. Alur Aplikasi, Guest, dan Autentikasi
3.1 Splash Screen dan onboarding
19.	Aplikasi dibuka → Splash Screen Si Bantu.
20.	Onboarding terdiri dari tiga halaman: Temukan Jasa Terpercaya; Tawarkan Jasa Anda; Satu Aplikasi Dua Peran.
21.	Pengguna dapat berpindah halaman, menekan Lanjut, dan pada halaman terakhir menekan Mulai untuk menuju autentikasi.
22.	Onboarding cukup ditampilkan pada penggunaan pertama atau sesuai status onboarding lokal. Pengguna yang sudah login diarahkan ke halaman sesuai sesi.
3.2 Akses pengguna tamu
Tanpa login, pengguna tetap dapat membuka Beranda, kategori, rekomendasi, daftar layanan, serta informasi/profil penyedia. Aksi pribadi memerlukan autentikasi: Pesan Jasa dan Profil mengarahkan ke Login/Daftar; Chat dan Pesanan dapat menampilkan keadaan kosong beserta arahan login. Jangan memaksa login hanya untuk melihat katalog publik.
3.3 Satu akun dua peran
Satu akun dapat menggunakan mode Pencari Jasa dan Penyedia Jasa tanpa mendaftar ulang. Akun pencari dapat mengajukan pendaftaran penyedia melalui Profil. Setelah profil penyedia disetujui admin, menu beralih ke mode Penyedia dapat digunakan. Status belum diverifikasi tidak boleh ditampilkan seolah-olah telah disetujui.
3.4 Registrasi dan pengajuan penyedia
Kelompok data	Kolom	Kewajiban
Akun	Nama lengkap, email, nomor telepon, password, konfirmasi password	Wajib sesuai validasi backend.
Data pribadi penyedia	Jenis kelamin, kecamatan, desa/kelurahan, alamat lengkap	Wajib pada pengajuan penyedia.
Pengalaman	Pengalaman kerja	Opsional.
Dokumen	Foto KTP asli	Wajib; disimpan privat, hanya admin berwenang yang dapat memeriksa.
Dokumen	Dokumen pendukung, misalnya CV	Opsional; disimpan privat jika diunggah.
Persetujuan	Persetujuan syarat dan ketentuan	Wajib dan waktu persetujuan dicatat.

Setelah diajukan, status menjadi Menunggu Verifikasi. Admin memeriksa dokumen melalui website admin. Jika disetujui, aplikasi menampilkan notifikasi dan membuka mode Penyedia. Aplikasi Android tidak boleh menyediakan URL publik foto KTP atau dokumen privat.
4. Spesifikasi Fitur Pencari Jasa
4.1 Beranda dan navigasi bawah
Beranda menampilkan sapaan sesuai nama akun bila login, kolom pencarian, empat kategori utama dan tombol Lihat Semua, banner sesuai desain Figma, rekomendasi layanan, serta navigasi bawah: Beranda, Chat, Pesanan, Profil. Pada guest, sapaan dapat bersifat umum dan fitur yang membutuhkan akun diberi arahan login.
4.2 Pencarian dan filter
Filter / perilaku	Aturan
Kata kunci	Mencari nama atau deskripsi layanan sesuai dukungan backend.
Kategori	Satu kategori atau pilihan yang didukung UI/API. Master kategori hanya lima kategori resmi.
Ready	Filter hanya penyedia yang availability=ready bila filter diaktifkan.
Lokasi GPS	Jika izin lokasi diberikan, gunakan koordinat pencari dan penyedia untuk urutan jarak terdekat.
Lokasi manual	Jika GPS tidak diberikan/bermasalah, pilih kecamatan lalu desa/kelurahan. Wilayah awal Bengkalis dan Bantan.
Kelayakan hasil	Hanya layanan aktif milik akun aktif dengan profil penyedia verified=approved.
Smart Matching	Tidak digunakan. Tidak ada skor berbobot atau rekomendasi hasil pencocokan tersembunyi.

4.3 Detail penyedia dan layanan
Tampilkan foto profil jika tersedia, nama penyedia, status Ready/Tidak Ready, profil/keahlian, kategori, area layanan, daftar layanan, deskripsi, harga, satuan harga, rating rata-rata, dan ulasan. Sediakan aksi Chat dan Pesan Jasa. Nilai rating dan jumlah ulasan harus berasal dari data API, bukan dihitung dari data contoh di aplikasi.
4.4 Chat sebelum pemesanan
Pencari dapat memulai percakapan dengan penyedia sebelum membuat pesanan untuk menanyakan informasi layanan. Chat tidak mengubah harga atau katalog. Jika pekerjaan yang diminta belum terdaftar, penyedia harus mendaftarkan layanan terlebih dahulu agar layanan tersebut dapat dipesan.
PENTING — ketidaksesuaian skema: tabel messages pada PRD sumber memiliki order_id sebagai FK wajib dan hanya mendukung chat terkait pesanan. Kebutuhan chat pra-pemesanan tidak dapat dipenuhi secara benar dengan skema itu tanpa relasi percakapan mandiri. Backend harus mengonfirmasi apakah telah tersedia tabel conversations/threads atau order_id nullable dengan aturan relasi yang aman. Sampai dikonfirmasi, jangan membuat model Android yang menganggap endpoint chat pra-pemesanan telah tersedia.
4.5 Form pemesanan
Form berisi layanan yang dipilih, harga dan satuan (read-only dari layanan), tanggal, waktu, kecamatan, desa/kelurahan, alamat lengkap, titik peta bila didukung, dan catatan tambahan. Customer hanya dapat memesan layanan yang sudah terdaftar, aktif, milik penyedia terverifikasi, dan penyedia berstatus Ready. Simpan snapshot harga ke pesanan agar perubahan harga berikutnya tidak mengubah transaksi lama.
5. Spesifikasi Fitur Penyedia Jasa
5.1 Dashboard
Dashboard mengikuti Figma dan menampilkan sapaan, ringkasan saldo simulasi bila datanya tersedia, pesanan terbaru/baru/sedang dikerjakan/selesai, rating, area layanan, ajakan menambahkan layanan bila katalog kosong, serta navigasi Beranda, Chat, Pesanan, Profil. Jangan menampilkan saldo sebagai uang sungguhan karena escrow masih simulasi.
5.2 CRUD layanan
Penyedia dapat menambah, melihat, mengubah, dan menonaktifkan/menghapus layanan sesuai dukungan backend. Setiap layanan berisi kategori, nama, deskripsi, harga, satuan harga, dan foto opsional. Jika layanan sudah digunakan pada riwayat pesanan, backend sebaiknya menonaktifkan (soft delete/status inactive), bukan menghapus permanen. Penyedia dapat memiliki layanan pada beberapa kategori.
5.3 Ready/Tidak Ready berlaku global
Status availability adalah milik profil penyedia, bukan status masing-masing layanan. Ready berarti semua layanan yang aktif dapat menerima pesanan baru; Tidak Ready berarti seluruh layanan penyedia tidak tersedia untuk pemesanan baru. Layanan yang dinonaktifkan tetap tidak dapat dipesan meskipun penyedia Ready. Jangan membuat toggle Ready per layanan.
5.4 Area layanan
Penyedia memilih kecamatan lalu desa/kelurahan pada wilayah awal Bengkalis dan Bantan. Area layanan tampil pada profil dan dipakai untuk pencarian. Struktur master wilayah dan endpoint daftar wilayah perlu dikonfirmasi ke backend; jangan membuat daftar desa yang tidak disediakan sumber data resmi tim.
5.5 Satu pesanan aktif per penyedia
Penyedia hanya boleh menangani satu pesanan aktif pada satu waktu. Pesanan tetap dihitung aktif saat status Dikonfirmasi, Dikerjakan, maupun Menunggu Konfirmasi Customer. Penyedia baru boleh menerima pesanan berikutnya setelah pesanan sebelumnya benar-benar ditutup. Backend wajib menjadi penjaga aturan ini; UI Android hanya menampilkan status dan menonaktifkan aksi menerima pesanan baru berdasarkan respons server.
6. Pembayaran Simulasi dan Status
6.1 Aturan pembayaran
23.	Pembayaran dilakukan setelah penyedia menerima pesanan (status Dikonfirmasi).
24.	Pembayaran hanya simulasi; tidak ada uang sungguhan, payment gateway, maupun COD.
25.	Jika simulasi berhasil, pembayaran menjadi held (Ditahan). Jika gagal, status failed (Gagal) dan tidak boleh dianggap dana ditahan.
26.	Penyedia hanya dapat memulai pekerjaan setelah pembayaran berstatus held.
27.	Jika customer mengonfirmasi pekerjaan selesai, sistem menjalankan pelepasan dana simulasi sesuai aturan biaya transaksi.
28.	Jika komplain aktif atau pemeriksaan ulang berlangsung, dana tetap ditahan.
29.	Metode seperti BCA, BRI, dan QRIS pada PRD lama hanya boleh ditampilkan sebagai pilihan simulasi apabila backend memang mendukungnya. Keberadaan metode dan alur unggah bukti bayar harus dikonfirmasi; jangan membuat alur pembayaran riil.
6.2 Status pesanan dan pemetaan
Nilai database yang tercantum	Label UI yang disarankan	Makna / kondisi
pending	Menunggu	Menunggu keputusan penyedia.
accepted	Dikonfirmasi	Penyedia menerima; menunggu pembayaran simulasi.
rejected	Ditolak	Penyedia menolak; alasan wajib; tidak perlu refund jika belum dibayar.
expired	Kedaluwarsa	Batas waktu respons penyedia terlewati.
in_progress	Dikerjakan	Pembayaran held; pekerjaan sedang berjalan.
awaiting_confirmation	Menunggu Konfirmasi	Bukti pekerjaan telah diunggah; menunggu customer.
completed	Selesai	Customer mengonfirmasi; status akhir.
cancelled	Dibatalkan	Dibatalkan sesuai aturan; status akhir.

6.3 Transisi status pesanan
Dari	Ke	Aktor	Syarat / aksi sistem
pending	accepted	Penyedia pemilik pesanan	Pesanan masih pending; satu pesanan aktif per penyedia harus dicek atomik di backend. Kirim notifikasi customer.
pending	rejected	Penyedia pemilik pesanan	Alasan penolakan wajib; belum ada pembayaran, sehingga tidak ada refund. Kirim notifikasi.
pending	cancelled	Customer	Hanya sebelum diterima; validasi kepemilikan.
pending	expired	Sistem	Melewati confirmation_deadline; kirim notifikasi customer dan penyedia.
accepted	in_progress	Penyedia	Pembayaran harus held; penyedia boleh memulai perjalanan setelah izin lokasi bila fitur peta digunakan.
accepted	cancelled	Customer/Penyedia sesuai kebijakan	Jika belum dibayar tidak ada refund. Jika sudah held, gunakan kebijakan pembatalan dan catat refund simulasi.
in_progress	awaiting_confirmation	Penyedia	Minimal satu foto bukti pekerjaan tersimpan; pesanan tetap aktif untuk penyedia.
awaiting_confirmation	completed	Customer	Tidak ada komplain aktif; eksekusi transaksi sesuai mekanisme escrow.
awaiting_confirmation	complaint process	Customer	Buat complaint dan tahan dana; status pesanan final/lanjutan harus dikonfirmasi backend.

Setiap perubahan status harus divalidasi di backend. Android tidak boleh mengirim user_id, customer_id, provider_id, payer_id, atau identitas aktor sebagai sumber otoritatif; identitas diambil dari token dan relasi pesanan/layanan.
7. Bukti Pekerjaan
•	Penyedia mengunggah minimal satu foto bukti pekerjaan sebelum status berpindah dari Dikerjakan menjadi Menunggu Konfirmasi Customer.
•	Bukti terkait dengan order, mencatat file_path, uploaded_by, dan uploaded_at, serta dapat dilihat customer terkait dan admin saat pemeriksaan.
•	Bukti tidak dihapus dari riwayat transaksi. Batas ukuran, jumlah foto, resolusi, dan retensi harus dikonfirmasi ke backend.
•	Setelah upload berhasil, customer menerima notifikasi dan dapat memeriksa bukti pada Detail Pesanan.
•	Penyedia tetap memiliki pesanan aktif selama menunggu konfirmasi customer.
8. Dua Alur Pengaduan yang Terpisah
8.1 Komplain customer atas hasil pekerjaan
30.	Penyedia mengunggah bukti pekerjaan; customer menilai hasil tidak sesuai kesepakatan.
31.	Customer mengirim alasan dan bukti pendukung berupa foto/video.
32.	Sistem menahan dana escrow simulasi dan memberi notifikasi kepada penyedia.
33.	Penyedia memberi tanggapan serta bukti pendukung.
34.	Admin memeriksa kesepakatan awal, bukti pekerjaan, bukti customer, dan keterangan kedua pihak.
35.	Admin menetapkan Pengembalian Dana Sebagian atau Penolakan Pengembalian Dana, disertai alasan dan rincian. Tidak ada pengembalian dana penuh pada jenis keputusan komplain ini.
36.	Customer menerima keputusan dan memiliki waktu maksimal 3 × 24 jam sejak keputusan dikirim untuk menyetujui atau mengajukan keberatan.
37.	Jika customer menyetujui, sistem mengeksekusi keputusan simulasi. Jika tidak ada tanggapan sampai batas 3 × 24 jam, status dicatat auto_accepted dan keputusan dieksekusi otomatis.
38.	Jika customer keberatan, dana tetap ditahan; admin melakukan pemeriksaan ulang dan menetapkan keputusan akhir.
39.	Catat hasil akhir dan kirim notifikasi kepada customer serta penyedia.
8.2 Pengaduan penyedia karena customer tidak mengonfirmasi
40.	Penyedia menyelesaikan pekerjaan, mengunggah bukti, dan status menjadi Menunggu Konfirmasi.
41.	Customer menerima notifikasi untuk memeriksa dan mengonfirmasi.
42.	Jika customer tidak merespons, penyedia dapat mengajukan pengaduan kepada admin karena tidak ada konfirmasi.
43.	Admin mengirim pemberitahuan kepada customer untuk meminta konfirmasi atau tanggapan.
44.	Jika customer tetap tidak merespons dalam dua hari sejak pemberitahuan admin dikirim, admin dapat mempertimbangkan pelepasan dana simulasi setelah memeriksa bukti pekerjaan dan memastikan upaya menghubungi customer dilakukan.
45.	Jika customer mengajukan keberatan, dana tetap ditahan; admin memeriksa bukti dan keterangan kedua pihak lalu menetapkan keputusan akhir.
46.	Penyelesaian dicatat dan notifikasi dikirim kepada kedua pihak.
BATAS WAKTU TIDAK BOLEH TERTUKAR: 3 × 24 jam hanya untuk customer menanggapi keputusan komplain customer; dua hari hanya untuk pengaduan penyedia karena customer tidak mengonfirmasi setelah pemberitahuan admin. Dua alur ini memerlukan jenis/kategori pengaduan dan status waktu yang dapat dibedakan pada backend.
8.3 Diagram alur tekstual
Alur komplain customer	Alur pengaduan penyedia
Bukti pekerjaan → Komplain customer + bukti → Dana ditahan → Tanggapan penyedia → Pemeriksaan admin → Keputusan (refund sebagian / tolak refund) → Timer 72 jam → [Setuju / auto-accepted] eksekusi; [Keberatan] pemeriksaan ulang → Keputusan akhir → Notifikasi.	Bukti pekerjaan → Menunggu konfirmasi → Customer tidak merespons → Penyedia mengadu ke admin → Admin menghubungi customer → Timer 2 hari → [Tidak merespons] admin menilai bukti dan dapat melepas dana simulasi; [Keberatan] dana tetap ditahan → Pemeriksaan admin → Keputusan akhir → Notifikasi.

9. Maps dan Pelacakan Perjalanan
•	Pelacakan hanya dapat dimulai setelah pembayaran berhasil dan berstatus held.
•	Penyedia menekan Mulai Perjalanan; aplikasi meminta izin lokasi saat dibutuhkan.
•	Selama trip_status=on_the_way, aplikasi mengirim koordinat sesuai interval yang disepakati backend.
•	Customer dapat melihat posisi penyedia pada peta di detail pesanan.
•	Penyedia menekan Sudah Sampai; status menjadi arrived dan pembaruan lokasi dihentikan.
•	Pelacakan tidak berjalan di luar perjalanan pesanan terkait. Jika izin ditolak atau GPS bermasalah, tampilkan pesan yang jelas dan jangan mengarang lokasi.
•	Provider lokasi tidak boleh diambil diam-diam atau terus-menerus di background di luar trip.
PRD sumber mencantumkan endpoint trip start/location/arrive dan tabel order_trip_locations, tetapi penyedia peta, SDK, interval polling, izin Android, dan kontrak payload harus dikonfirmasi. Jangan memilih Google Maps/Mapbox atau membuat endpoint baru tanpa persetujuan tim.
10. Profil, Notifikasi, dan Halaman
10.1 Profil Pencari
Ubah Profil; Beralih ke Akun Penyedia jika telah terverifikasi; Pusat Bantuan; Syarat dan Ketentuan; Tentang Si Bantu; Keluar.
10.2 Profil Penyedia
Informasi Usaha; Area Layanan; Beralih ke Akun Pengguna/Pencari; Pengaduan dan Komplain; Syarat dan Ketentuan; Kebijakan Privasi; Tentang Si Bantu; Keluar.
10.3 Notifikasi
Notifikasi mencakup pesanan baru/diterima/ditolak/perubahan status, pembayaran, bukti pekerjaan diunggah, konfirmasi pekerjaan, verifikasi penyedia, pengaduan/tanggapan, dan keputusan admin. Push notification berada di luar ruang lingkup jika belum disediakan; daftar notifikasi dalam aplikasi tetap mengikuti endpoint dan dukungan backend.
10.4 Daftar halaman Android — Pencari
47.	Splash Screen
48.	Onboarding (3 halaman)
49.	Registrasi
50.	Login
51.	Beranda
52.	Daftar Kategori
53.	Daftar Layanan
54.	Pencarian dan Filter
55.	Detail Penyedia
56.	Detail Layanan
57.	Chat
58.	Form Pemesanan
59.	Daftar Pesanan
60.	Detail Pesanan
61.	Pembayaran Simulasi
62.	Peta Perjalanan (jika integrasi tersedia)
63.	Bukti Pekerjaan
64.	Konfirmasi Penyelesaian
65.	Rating dan Ulasan
66.	Pengaduan
67.	Tanggapan Keputusan Komplain
68.	Notifikasi
69.	Profil
70.	Ubah Profil
71.	Pendaftaran Penyedia
10.5 Daftar halaman Android — Penyedia
72.	Dashboard
73.	Informasi Usaha
74.	Pengelolaan Layanan
75.	Tambah Layanan
76.	Ubah Layanan
77.	Pengaturan Ready/Tidak Ready
78.	Area Layanan
79.	Pesanan Masuk
80.	Detail Pesanan
81.	Pesanan Dikerjakan
82.	Peta Perjalanan (jika integrasi tersedia)
83.	Unggah Bukti Pekerjaan
84.	Riwayat Pesanan
85.	Chat
86.	Pengaduan dan Komplain
87.	Notifikasi
88.	Profil
11. Database, ERD, dan Kesesuaian Skema
Bagian database pada PRD sumber dipertahankan. Tabel yang tercantum adalah users, provider_profiles, categories, services, orders, payments, messages, reviews, complaints, work_proofs, complaint_evidences, order_trip_locations, notifications, serta personal_access_tokens dari Laravel Sanctum. Daftar dan kolom pada bagian 12 sumber adalah rancangan yang tercantum dalam PRD; dokumen ini tidak memiliki dump schema/migration aktual sehingga tidak dapat mengesahkan bahwa database yang berjalan identik.
11.1 Ringkasan entitas dan relasi
Tabel	PK	FK / relasi yang tercantum	Fungsi
users	id	—	Akun pencari, penyedia, admin.
provider_profiles	id	user_id → users.id (unik)	Data profil, verifikasi, availability, lokasi dan dokumen privat.
categories	id	—	Master kategori jasa.
services	id	provider_id → users.id; category_id → categories.id	Layanan, harga, satuan, status.
orders	id	customer_id/provider_id → users.id; service_id → services.id	Pemesanan dan snapshot harga.
payments	id	order_id → orders.id (unik); payer_id/provider_id → users.id	Pembayaran escrow simulasi.
messages	id	order_id → orders.id; sender_id → users.id	Pesan chat; skema saat ini hanya chat terkait order.
reviews	id	order_id → orders.id (unik); customer_id/provider_id → users.id	Rating dan ulasan.
complaints	id	user_id → users.id; order_id → orders.id (nullable)	Pengaduan dan keputusan.
work_proofs	id	order_id → orders.id; uploaded_by → users.id	Bukti pekerjaan.
complaint_evidences	id	complaint_id → complaints.id; uploaded_by → users.id	Bukti foto/video komplain.
order_trip_locations	id	order_id → orders.id (unik); provider_id → users.id	Koordinat perjalanan.
notifications	id	user_id → users.id	Notifikasi pengguna.
personal_access_tokens	id	relasi polymorphic Sanctum	Token akses API; detail mengikuti migration Sanctum.

11.2 Catatan ERD dan kardinalitas
•	users 1—0..1 provider_profiles; satu akun paling banyak memiliki satu profil penyedia.
•	users 1—N services melalui services.provider_id; categories 1—N services.
•	users 1—N orders sebagai customer dan users 1—N orders sebagai provider; services 1—N orders.
•	orders 1—0..1 payments (PRD menyatakan order_id unik); orders 1—0..1 reviews (order_id unik).
•	orders 1—N work_proofs; complaints 1—N complaint_evidences; orders 1—N complaints sesuai rancangan yang tercantum.
•	orders 1—0..1 order_trip_locations (order_id unik); users 1—N notifications.
•	Chat pra-pemesanan memerlukan conversation/thread independen. Hubungan messages langsung ke orders tidak cukup untuk kebutuhan tersebut.
11.3 Ketidaksesuaian yang wajib dikonfirmasi
Temuan	Dampak	Tindakan / keputusan
messages.order_id pada PRD wajib FK dan chat hanya terkait pesanan	Tidak mendukung chat sebelum pemesanan.	Backend konfirmasi tabel conversations/participants atau migrasi nullable order_id beserta aturan akses. Jangan anggap tersedia.
services.provider_id disebut FK ke users, sementara provider_profiles juga menyimpan user_id	Relasi provider melalui user langsung; perlu konsistensi kepemilikan profil.	Pastikan seluruh query memverifikasi provider_profiles.verified=approved dan users.status=active.
users.role pada rancangan hanya ENUM user/admin	Tidak jelas bagaimana mode pencari dan penyedia dipetakan untuk satu akun.	Konfirmasi apakah role user berarti kedua mode, atau ada provider flag/profile. Jangan menambah role baru tanpa persetujuan.
Tabel complaints mencampur komplain customer dan pengaduan penyedia	Aturan 72 jam dan 2 hari perlu dibedakan.	Konfirmasi kolom type/category, status, deadline, actor dan keputusan pada backend.
Kolom service_area berupa VARCHAR sementara kebutuhan area kecamatan/desa terstruktur	Filter wilayah dapat tidak konsisten.	Konfirmasi master wilayah/kolom district-village atau tabel pivot area layanan.
orders hanya memiliki service_address dan scheduled_at pada skema yang ditulis	Kebutuhan kecamatan/desa, titik koordinat dan waktu terpisah belum terlihat.	Konfirmasi field aktual; jangan kirim field yang tidak diterima API.
payments method disebut BCA/BRI/QRIS sebagai contoh simulasi	Tidak jelas apakah metode hanya label atau ada bukti bayar.	Backend menetapkan opsi simulasi, alur gagal/berhasil dan kontrak respons.
Kebijakan satu pesanan aktif per penyedia belum tampak sebagai constraint tabel	Race condition dapat membuat dua pesanan diterima bersamaan.	Backend harus memvalidasi transaksi/locking; UI bukan penjaga tunggal.

11.4 Aturan integritas dan privasi
•	Gunakan FK sesuai kolom yang benar-benar ada; order_id pada payments unik jika satu pembayaran per pesanan memang menjadi keputusan final.
•	Jangan menghapus permanen data historis pesanan, pembayaran, ulasan, bukti pekerjaan, dan bukti komplain. Gunakan status nonaktif/soft delete sesuai kebijakan backend.
•	Foto KTP dan dokumen identitas disimpan pada disk privat, bukan public storage. Akses hanya melalui endpoint terautentikasi khusus admin.
•	Identitas aktor harus berasal dari token; server memeriksa kepemilikan order/service/complaint sebelum mengizinkan akses.
•	Koordinat GPS hanya diperbarui selama perjalanan aktif dan harus dihentikan saat arrived.
11.5 ERD ringkas (konseptual, bukan bukti migration)
users ──< provider_profiles (0..1); users ──< services; categories ──< services; users ──< orders (customer dan provider); services ──< orders; orders ── payments (0..1), reviews (0..1), work_proofs (1..N), complaints (0..N), order_trip_locations (0..1), messages (hanya skema chat order saat ini); complaints ──< complaint_evidences; users ──< notifications. Untuk chat pra-pesanan, tambahkan entitas conversations dan conversation_participants sebagai USULAN bila backend menyetujuinya.
12. Dokumentasi REST API dan Integrasi Android
Semua URL pada tabel endpoint sumber adalah endpoint yang TERCANTUM DI PRD versi 2.0, bukan verifikasi route aktif. Tim Android harus meminta koleksi Postman/route:list dan contoh respons aktual dari backend. Endpoint admin tetap milik website admin dan bukan modul UI Android.
12.1 Kontrak umum
Aspek	Ketentuan integrasi
Base URL	Belum dicantumkan sebagai alamat lingkungan final. Minta BASE_URL dev/staging dari tim backend; jangan hardcode alamat localhost produksi.
Transport	HTTPS pada lingkungan deployment; HTTP lokal hanya untuk pengembangan sesuai konfigurasi Android.
Header umum	Accept: application/json. Content-Type: application/json untuk JSON; multipart/form-data untuk upload.
Autentikasi	Bearer token Sanctum pada endpoint privat: Authorization: Bearer <token>. Endpoint publik tidak memerlukan token.
Identitas	Jangan mengirim user_id/customer_id/provider_id sebagai identitas tepercaya; backend mengambil aktor dari token.
JSON	Gunakan struktur respons yang disepakati backend. PRD memberi contoh {status, message, data} dan {status, message, errors}; verifikasi aktual.
Upload	multipart/form-data; field, MIME, ukuran maksimal, jumlah file, dan respons path harus dikonfirmasi per endpoint.
Pagination	PRD menyebut pagination untuk daftar layanan, penyedia, pesanan, pesan, dan notifikasi; parameter/format metadata belum terverifikasi.
Token kedaluwarsa	401 → hapus sesi/token lokal, arahkan login, cegah retry loop. 403 berarti akses ditolak, jangan otomatis logout kecuali backend menyatakan akun diblokir.
Status umum	200 sukses; 201 dibuat; 401 autentikasi; 403 otorisasi; 404 tidak ditemukan; 422 validasi/transisi; 500 kesalahan server — sebagaimana tabel status PRD.
Error	Tampilkan pesan yang aman dan mudah dipahami; jangan tampilkan stack trace atau data sensitif.

12.2 Endpoint yang tercantum dalam PRD — status perlu verifikasi
Method	Endpoint	Akses/role	Fungsi	Request ringkas	Relasi data	Validasi/kontrak
POST	/api/register	Publik	Registrasi pencari/penyedia; multipart untuk dokumen penyedia.	name,email,phone,password,role; data penyedia dan file sesuai kontrak	users, provider_profiles	Validasi email unik; dokumen privat; terms accepted.
POST	/api/login	Publik	Login dan token.	email,password	users, personal_access_tokens	Kredensial valid; akun aktif.
POST	/api/logout	Login	Cabut token aktif.	—	personal_access_tokens	Token harus valid.
GET	/api/profile	Login	Profil akun sendiri.	—	users	Identitas dari token.
POST	/api/profile	Login	Ubah nama/telepon/foto sesuai PRD.	name,phone,photo?	users	Konfirmasi apakah method POST atau PUT/PATCH aktual.
GET	/api/home	Login pada daftar sumber	Kategori dan rekomendasi.	—	categories,services,provider_profiles	Konflik dengan guest access; backend perlu mengizinkan public atau sediakan endpoint guest.
GET	/api/categories	Publik	Kategori aktif.	—	categories	Hanya lima kategori utama pada produk.
GET	/api/services	Publik	Daftar layanan aktif.	category_id?; page?	services,categories,users,provider_profiles	Hanya provider approved dan active.
GET	/api/services/search	Login pada daftar sumber	Pencarian, filter, nearest.	q,category_id,min_price,max_price,ready_only,sort_by,latitude,longitude,district,village,page	services,provider_profiles,categories	Smart Matching tidak digunakan; guest policy perlu selaras.
GET	/api/services/{id}	Publik	Detail layanan.	id path	services,categories,users	Layanan harus aktif dan penyedia lolos verifikasi.
GET	/api/providers	Publik	Daftar penyedia approved.	filter/pagination?	users,provider_profiles	Konfirmasi parameter aktual.
GET	/api/providers/{id}	Publik	Profil penyedia.	id path	users,provider_profiles,services	Hanya informasi publik; jangan sertakan dokumen privat.
GET	/api/providers/{id}/rating	Publik	Rating rata-rata/jumlah ulasan.	id path	reviews	Konfirmasi bentuk response.
GET	/api/providers/{id}/reviews	Publik	Ulasan penyedia.	id path,page?	reviews,orders,users	Pagination perlu diverifikasi.
PUT	/api/provider/profile	Login/Penyedia	Buat/ubah profil usaha.	skills,service_area,address,district,village?	provider_profiles	Hanya pemilik profil; status verifikasi dijaga backend.
PUT	/api/provider/availability	Penyedia	Ubah availability global.	availability: ready|not_ready	provider_profiles	Berlaku ke seluruh layanan.
GET	/api/provider/services	Penyedia	Layanan milik sendiri.	page?	services	Kepemilikan dari token.
POST	/api/provider/services	Penyedia	Tambah layanan.	category_id,name,description,price,price_unit,image?	services,categories	Harga >0; kategori aktif; satuan fleksibel.
PUT	/api/provider/services/{id}	Penyedia	Ubah layanan.	field layanan yang diubah	services	Hanya pemilik; snapshot order lama tidak berubah.
PATCH	/api/provider/services/{id}/price	Penyedia	Ubah harga.	price	services	Harga numerik >0.
DELETE	/api/provider/services/{id}	Penyedia	Hapus/nonaktifkan layanan.	id path	services,orders	Jika ada riwayat, nonaktifkan bukan hapus permanen.
POST	/api/orders	Login/Pencari	Buat pesanan.	service_id,service_address,scheduled_at,notes; field lokasi tambahan perlu konfirmasi	orders,services,users	Layanan aktif; provider approved+ready; satu pesanan aktif; snapshot harga.
GET	/api/orders	Login	Daftar pesanan sendiri.	type=customer|provider,page?	orders	Server batasi berdasarkan token.
GET	/api/orders/{id}	Login pihak terkait	Detail pesanan.	id path	orders,services,payments,work_proofs	Hanya customer/provider terkait atau admin.
PUT	/api/orders/{id}/status	Penyedia	Ubah status pesanan.	status,rejection_reason?	orders,payments,work_proofs	Transisi sah; held untuk mulai; bukti wajib sebelum awaiting_confirmation.
POST	/api/orders/{id}/cancel	Login pihak terkait	Batalkan pesanan.	reason? perlu konfirmasi	orders,payments	Kebijakan refund bila dana held harus jelas.
POST	/api/orders/{id}/payment	Login/Pencari	Pembayaran simulasi.	method dan hasil simulasi sesuai kontrak	payments,orders	Hanya accepted; failed bukan held; bukan COD.
POST	/api/orders/{id}/confirm	Login/Pencari	Konfirmasi selesai.	—	orders,payments	Customer pemilik; tidak ada komplain aktif.
POST	/api/orders/{id}/review	Login/Pencari	Rating/ulasan.	rating,comment	reviews,orders	Order completed; rating 1–5; satu per order.
GET	/api/orders/{id}/messages	Login pihak terkait	Baca chat pesanan.	id path,page?	messages,orders	Tidak memenuhi chat pra-order.
POST	/api/orders/{id}/messages	Login pihak terkait	Kirim chat pesanan.	message	messages,orders	Tidak memenuhi chat pra-order.
POST	/api/complaints	Login/Pencari	Buat komplain dengan bukti.	order_id,title,description,category,evidences[]	complaints,complaint_evidences,payments	Dana tetap held; jenis complaint perlu dibedakan.
GET	/api/complaints	Login	Daftar komplain milik sendiri.	page?	complaints	Kepemilikan dari token.
GET	/api/provider/complaints	Penyedia	Komplain atas pesanan provider.	page?	complaints,orders	Penyedia hanya melihat miliknya.
POST	/api/complaints/{id}/response	Penyedia	Tanggapan penyedia.	response/bukti? perlu kontrak	complaints	Hanya provider terkait.
GET	/api/notifications	Login	Daftar notifikasi.	page?	notifications	Hanya milik token.
GET	/api/notifications/unread-count	Login	Jumlah belum dibaca.	—	notifications	Hanya milik token.
PUT	/api/notifications/{id}/read	Login	Tandai dibaca.	id path	notifications	Hanya pemilik.
DELETE	/api/notifications/{id}	Login	Hapus notifikasi.	id path	notifications	Hanya pemilik.
GET	/api/admin/dashboard	Admin / website admin	Ringkasan dashboard.	periode?	users,orders,payments,complaints	Bukan kebutuhan layar Android.
GET	/api/admin/users	Admin / website admin	Daftar pengguna.	filter/page?	users	Bukan Android.
PUT	/api/admin/users/{id}	Admin / website admin	Ubah pengguna/status.	field yang diizinkan	users	Bukan Android.
DELETE	/api/admin/users/{id}	Admin / website admin	Nonaktifkan pengguna.	id path	users	Nonaktifkan, bukan hard delete.
GET	/api/admin/providers	Admin / website admin	Daftar penyedia/verifikasi.	filter/page?	provider_profiles,users	Bukan Android.
PUT	/api/admin/providers/{id}/verification	Admin / website admin	Setujui/tolak penyedia.	verified,reason?	provider_profiles	Bukan Android.
GET,POST	/api/admin/categories	Admin / website admin	Daftar/tambah kategori.	field kategori untuk POST	categories	Master kategori lima item.
PUT,DELETE	/api/admin/categories/{id}	Admin / website admin	Ubah/nonaktifkan kategori.	field kategori/status	categories,services	Bukan Android.
GET	/api/admin/orders	Admin / website admin	Semua pesanan.	filter/page?	orders	Bukan Android.
GET	/api/admin/transactions	Admin / website admin	Pantau transaksi.	status/page?	payments,orders	Bukan Android.
GET	/api/admin/complaints	Admin / website admin	Daftar komplain.	filter/page?	complaints	Bukan Android.
PUT	/api/admin/complaints/{id}	Admin / website admin	Update status/tanggapan.	status,response	complaints	Bukan Android.
GET	/api/admin/providers/{id}/documents/{type}	Admin / website admin	Akses privat dokumen verifikasi.	type=ktp|supporting_document	provider_profiles	Admin saja; jangan expose ke Android customer/provider.
POST	/api/orders/{id}/work-proofs	Penyedia	Upload foto bukti pekerjaan.	photo,notes? multipart	work_proofs,orders	Hanya provider terkait; status in_progress.
GET	/api/orders/{id}/work-proofs	Pihak terkait/Admin	Daftar bukti pekerjaan.	id path	work_proofs,orders	Customer/provider terkait; admin.
PUT	/api/admin/complaints/{id}/decision	Admin / website admin	Keputusan awal komplain.	admin_decision,refund_amount?,decision_details	complaints,payments	Mulai timer 72 jam untuk customer.
POST	/api/complaints/{id}/decision-response	Customer	Setuju/keberatan keputusan.	action,objection_reason?	complaints,payments	Dalam 72 jam; objected menahan dana.
PUT	/api/admin/complaints/{id}/final-decision	Admin / website admin	Keputusan akhir setelah keberatan.	admin_decision,refund_amount?,decision_details	complaints,payments	Hanya status under_review.
POST	/api/orders/{id}/trip/start	Penyedia	Mulai perjalanan.	latitude,longitude	order_trip_locations,orders,payments	Pembayaran held; izin GPS.
PUT	/api/orders/{id}/trip/location	Penyedia	Update koordinat.	latitude,longitude	order_trip_locations	Hanya trip on_the_way.
POST	/api/orders/{id}/trip/arrive	Penyedia	Hentikan perjalanan.	opsional koordinat akhir	order_trip_locations	Hanya trip on_the_way; set arrived.
GET	/api/orders/{id}/trip/location	Customer/provider terkait	Lihat posisi.	id path	order_trip_locations	Hanya pihak pada pesanan.

Catatan: Daftar di atas merangkum endpoint yang tertulis pada tabel API PRD sumber. Request/validasi yang tidak dijelaskan lengkap diberi tanda perlu konfirmasi. Respons JSON aktual tidak dapat dipastikan dari PRD; contoh respons umum pada bagian 15.1 sumber hanyalah contoh format.
12.3 Endpoint yang dibutuhkan tetapi belum dibuktikan
Kebutuhan	Rancangan yang dapat dipertimbangkan	Status
Chat pra-pemesanan	USULAN: POST /api/conversations; GET /api/conversations; GET/POST /api/conversations/{id}/messages. Skema conversations + participants; order_id opsional hanya jika relasi memang mendukung.	Belum terverifikasi; perlu keputusan backend.
Daftar kecamatan/desa	USULAN: GET /api/regions/districts dan GET /api/regions/districts/{id}/villages atau kontrak wilayah yang disediakan backend.	Belum terverifikasi.
Pengaduan penyedia karena tidak dikonfirmasi	USULAN: POST /api/orders/{id}/provider-complaints atau perluasan complaints dengan type=provider_no_confirmation dan deadline dua hari.	Belum terverifikasi; wajib dipisah dari komplain customer.
Guest home	USULAN: GET /api/home tanpa login atau GET /api/public/home.	Belum terverifikasi; endpoint /api/home pada tabel lama ditandai login, bertentangan dengan guest.
Pengecekan ketersediaan satu pesanan aktif	Dapat menjadi validasi pada POST/PUT status order; tidak harus endpoint terpisah.	Backend wajib menjamin secara atomik.
Dashboard ringkasan penyedia	USULAN: endpoint ringkasan provider bila belum tersedia dari GET /api/orders dan profil.	Belum terverifikasi.

12.4 Contoh kontrak JSON ilustratif
Contoh berikut hanya format ilustratif untuk menyamakan diskusi, bukan respons aktual server. Field final harus mengikuti Postman/backend.
// Contoh login — ilustratif
{
  "status": true,
  "message": "Login berhasil",
  "data": {
    "token": "<bearer-token>",
    "user": { "id": 12, "name": "Nama Pengguna", "role": "user" }
  }
}
// Contoh validasi — ilustratif
{
  "status": false,
  "message": "Data tidak valid",
  "errors": { "email": ["Email wajib diisi"] }
}
// Contoh pembuatan layanan — ilustratif
{
  "status": true,
  "message": "Layanan berhasil disimpan",
  "data": {
    "id": 31,
    "category_id": 2,
    "name": "Perbaikan keran",
    "price": "75000.00",
    "price_unit": "Per pekerjaan",
    "status": "active"
  }
}
13. Use Case Android dan Hak Akses
Aktor	Hak utama	Batasan
Pencari Jasa	Browse katalog; cari/filter; chat; pesan; bayar simulasi; pantau status/perjalanan; lihat bukti; konfirmasi; rating/ulasan; komplain; profil.	Hanya data pesanan/komplain milik sendiri; guest hanya katalog publik.
Penyedia Jasa	Ajukan verifikasi; kelola profil, layanan, harga, area, availability; terima/tolak pesanan; chat; perjalanan; bukti kerja; riwayat; pengaduan.	Tidak boleh mengakses dokumen KTP pihak lain; satu pesanan aktif; hanya layanan milik sendiri.
Admin	Verifikasi penyedia, pengguna, kategori, transaksi, bukti, komplain, keputusan.	Menggunakan website admin yang telah tersedia; bukan target layar Android tahap ini.

13.1 Daftar use case Android yang wajib dicakup
Kode	Use case	Aktor	Alur ringkas	Prasyarat / aturan
UC-A01	Melihat aplikasi sebagai tamu	Guest	Buka beranda, kategori, daftar layanan, detail publik.	Login tidak wajib untuk katalog.
UC-A02	Registrasi dan login	Pencari/Penyedia	Isi form → validasi → API → simpan token aman.	Akun nonaktif/blocked ditolak.
UC-A03	Mencari dan memfilter jasa	Pencari/Guest	Kata kunci, kategori, Ready, lokasi GPS/manual → tampil hasil.	Hanya provider approved dan layanan aktif.
UC-A04	Melihat detail penyedia/layanan	Pencari/Guest	Buka profil → lihat harga, satuan, rating, area.	Data privat tidak ditampilkan.
UC-A05	Memulai chat sebelum pesanan	Pencari/Penyedia	Pilih penyedia → mulai percakapan → kirim pesan.	Menunggu kontrak backend conversations.
UC-A06	Membuat pesanan	Pencari	Pilih layanan → jadwal/alamat/catatan → kirim.	Layanan terdaftar, provider Ready, satu pesanan aktif.
UC-A07	Menerima/menolak pesanan	Penyedia	Lihat pesanan → terima atau tolak dengan alasan.	Satu pesanan aktif; pending saja.
UC-A08	Membayar simulasi	Pencari	Pesanan accepted → pilih metode simulasi → hasil held/failed.	Tidak ada COD/payment gateway.
UC-A09	Melakukan pekerjaan	Penyedia	Dana held → mulai kerja dan perbarui status.	Dana harus held.
UC-A10	Melacak perjalanan	Penyedia/Pencari	Mulai trip → GPS update → peta customer → arrived.	Hanya selama trip; integrasi peta perlu konfirmasi.
UC-A11	Mengunggah bukti pekerjaan	Penyedia	Upload foto → simpan metadata → awaiting_confirmation.	Minimal satu foto; order in_progress.
UC-A12	Konfirmasi pekerjaan	Pencari	Periksa bukti → konfirmasi → completed.	Tidak ada komplain aktif.
UC-A13	Memberi rating dan ulasan	Pencari	Isi rating 1–5 dan komentar.	Order completed; satu ulasan.
UC-A14	Komplain customer	Pencari/Penyedia/Admin	Bukti → tanggapan → keputusan admin → timer 72 jam → keberatan/eksekusi.	Dana tetap held selama proses.
UC-A15	Pengaduan penyedia tidak dikonfirmasi	Penyedia/Admin/Pencari	Penyedia lapor → admin hubungi customer → timer dua hari → penilaian.	Beda alur dari komplain customer.
UC-A16	Kelola layanan dan profil	Penyedia	CRUD layanan; atur harga/satuan; Ready global; area.	Kepemilikan diverifikasi backend.
UC-A17	Kelola profil dan mode	Pencari/Penyedia	Ubah profil, ajukan provider, beralih mode jika approved.	Satu akun dua mode.

14. Kebutuhan Fungsional dan Kriteria Penerimaan
Kode FR-01 sampai FR-42 pada PRD sumber tetap dipertahankan sebagai referensi. Daftar berikut menormalkan kebutuhan utama untuk implementasi Android. Nomor/kode lama tidak dihapus; pemetaan ini memudahkan penelusuran tanpa menyatakan bahwa backend telah selesai.
Kode	Nama fitur	Aktor	Deskripsi / proses	Kriteria penerimaan
FR-AUTH-001	Splash dan onboarding	Guest	Tampilkan splash dan tiga halaman onboarding.	Onboarding hanya selesai setelah aksi Mulai/skip yang disetujui desain.
FR-AUTH-002	Registrasi	Guest	Kirim data akun dan validasi konfirmasi password.	Email unik; kesalahan field ditampilkan.
FR-AUTH-003	Login/logout	Semua akun	Login email/password, simpan token, logout revoke token.	Token tidak dicatat di log; 401 arahkan login.
FR-AUTH-004	Satu akun dua mode	Pencari/Penyedia	Mode provider tersedia setelah verifikasi approved.	Tidak perlu daftar ulang.
FR-CUST-001	Guest browse	Guest	Akses beranda/kategori/layanan/profil publik.	Aksi pribadi mengarahkan autentikasi.
FR-CUST-002	Beranda	Pencari/Guest	Empat kategori, Lihat Semua, banner, rekomendasi.	Kategori total tepat lima.
FR-CUST-003	Pencarian dan filter	Pencari/Guest	Kata kunci, kategori, Ready, lokasi GPS/manual.	Tanpa Smart Matching; hasil approved+active.
FR-CUST-004	Detail layanan	Pencari/Guest	Tampilkan harga, satuan, deskripsi, penyedia, rating.	Satuan berasal dari layanan.
FR-CUST-005	Chat pra-pesanan	Pencari/Penyedia	Mulai chat tanpa order.	Butuh kontrak conversations backend.
FR-ORDER-001	Pemesanan	Pencari	Buat pesanan dari layanan terdaftar.	Satu pesanan aktif per penyedia.
FR-ORDER-002	Keputusan pesanan	Penyedia	Terima/tolak dan wajib alasan saat tolak.	Hanya pending.
FR-ORDER-003	Daftar/detail pesanan	Pencari/Penyedia	Tampilkan status dan rincian milik pengguna.	Otorisasi kepemilikan server.
FR-PAY-001	Pembayaran simulasi	Pencari	Lakukan simulasi setelah accepted.	failed bukan held; tanpa COD.
FR-ORDER-004	Status pekerjaan	Penyedia	Mulai kerja setelah held.	Transisi tervalidasi server.
FR-MAP-001	Peta perjalanan	Penyedia/Pencari	GPS hanya selama trip.	Berhenti pada arrived; izin ditolak ditangani.
FR-PROV-001	Pengajuan penyedia	Pencari	Isi data pribadi, KTP privat, dokumen opsional, S&K.	Status pending; admin verifikasi.
FR-PROV-002	Kelola layanan	Penyedia	CRUD layanan, harga, satuan, kategori, foto opsional.	Layanan historis dinonaktifkan.
FR-PROV-003	Availability global	Penyedia	Atur Ready/Tidak Ready untuk semua layanan.	Bukan per layanan.
FR-PROV-004	Area layanan	Penyedia	Pilih kecamatan/desa.	Wilayah awal Bengkalis/Bantan.
FR-WORK-001	Bukti pekerjaan	Penyedia	Upload foto sebelum awaiting_confirmation.	Minimal satu foto; metadata tersimpan; tidak dihapus.
FR-WORK-002	Konfirmasi pekerjaan	Pencari	Lihat bukti dan konfirmasi selesai.	Penyedia tetap sibuk sebelum ditutup.
FR-REVIEW-001	Rating/ulasan	Pencari	Rating 1–5 dan komentar.	Satu per pesanan completed.
FR-COMP-001	Komplain customer	Pencari	Alasan dan bukti foto/video.	Dana ditahan.
FR-COMP-002	Tanggapan provider	Penyedia	Berikan tanggapan atas komplain terkait.	Hanya pesanan miliknya.
FR-COMP-003	Keputusan 72 jam	Pencari/Admin	Setuju atau keberatan atas keputusan admin.	72 jam; keberatan menahan dana.
FR-COMP-004	Pengaduan provider	Penyedia/Admin	Lapor customer tidak konfirmasi.	Timer dua hari sejak admin menghubungi customer.
FR-NOTIF-001	Notifikasi	Pencari/Penyedia	Daftar, unread count, read, delete.	Notifikasi hanya milik token.
FR-PROFILE-001	Profil akun	Pencari/Penyedia	Lihat/ubah profil dan beralih mode.	Mode provider hanya jika approved.

15. Kebutuhan Nonfungsional
Kode	Aspek	Persyaratan
NFR-SEC-001	Keamanan autentikasi	Password di-hash di server; token Sanctum dicabut saat logout; token disimpan aman pada Android; jangan log token.
NFR-SEC-002	Otorisasi	Server memvalidasi role, kepemilikan data, status akun dan transisi; jangan mengandalkan hide/show UI.
NFR-SEC-003	Privasi dokumen	KTP/dokumen pendukung privat; akses admin saja; jangan cache/share ke publik.
NFR-SEC-004	Validasi	Validasi input klien untuk UX dan server sebagai otoritas; upload cek MIME/ukuran.
NFR-PERF-001	Kinerja	Target respons API maksimal 3 detik pada koneksi normal sesuai target PRD; daftar memakai pagination.
NFR-USE-001	Kemudahan penggunaan	Pesan error jelas, loading/empty/error state untuk semua layar data.
NFR-COMP-001	Kompatibilitas	Android 7.0 (API 24) atau lebih baru sesuai PRD sumber; uji perangkat/emulator target.
NFR-REL-001	Keandalan	Kegagalan jaringan tidak menggandakan pesanan/pembayaran; gunakan loading lock/idempotency bila backend mendukung.
NFR-MAINT-001	Pemeliharaan	Pisahkan UI, state, repository/API, model; base URL dan konfigurasi environment tidak hardcode di banyak tempat.
NFR-PRIV-001	Lokasi	Minta izin saat fitur perjalanan/pencarian memerlukan; jangan tracking di luar perjalanan.
NFR-AVAIL-001	Ketersediaan	Tampilkan kondisi offline/timeout dan sediakan retry aman; jangan menampilkan data palsu sebagai data aktual.

16. UI/UX, Figma, dan Integrasi Android
•	Figma/screenshot tim adalah sumber utama visual. Implementasi harus mencocokkan warna, typography, ikon, spacing, ukuran, komponen, urutan, dan navigasi.
•	Jika halaman belum memiliki desain, buat layar pendukung yang konsisten dengan komponen dan gaya Si Bantu; tandai sebagai usulan untuk disetujui sebelum final.
•	Semua tombol harus mempunyai aksi nyata: navigasi, pemanggilan API, validasi, atau perubahan state. Hindari tombol dekoratif.
•	Semua layar data harus memiliki loading, empty, error, dan success state.
•	CRUD harus benar-benar tersimpan melalui API. Setelah operasi, refresh/optimistic update hanya jika konsisten dengan respons server.
•	Gunakan model request/response sesuai kontrak aktual backend. Jangan menebak nama field, enum, method, atau status.
•	Perubahan mode tidak membuat akun baru dan tidak menghapus state pesanan.
•	Admin tidak menjadi bagian navigasi aplikasi Android.
17. Risiko, Pertanyaan Terbuka, dan Checklist Konfirmasi
Prioritas	Hal yang harus dikonfirmasi	Pemilik
P0	Kontrak chat pra-pesanan dan struktur conversations/participants.	Backend
P0	Daftar route aktif, method, middleware, request, response, enum, Postman collection.	Backend
P0	Schema/migration aktual untuk semua tabel, FK, nullable, unique index, storage privat.	Backend
P0	Aturan satu pesanan aktif per penyedia dan penanganan race condition.	Backend
P0	Model dua peran: users.role user/admin atau mekanisme lain; status provider profile.	Backend
P0	Pemisahan komplain customer dan pengaduan provider serta timer 72 jam/2 hari.	Backend + Admin
P1	Base URL dev/staging/prod dan konfigurasi CORS/cleartext Android lokal.	Backend
P1	Guest access untuk /api/home dan /api/services/search; PRD saat ini menyatakan login untuk keduanya.	Backend
P1	Master kecamatan/desa dan field area layanan.	Backend
P1	Metode pembayaran simulasi, hasil gagal/berhasil, biaya transaksi, refund pembatalan.	Backend + Product
P1	Peta/SDK, interval GPS, izin background/foreground, format koordinat.	Tim
P1	Batas ukuran/jumlah file dan kebijakan retensi bukti pekerjaan/komplain.	Backend
P2	Saldo dashboard penyedia dan endpoint ringkasan.	Backend
P2	Kebijakan pesanan yang tidak dikonfirmasi customer selain pengaduan provider.	Product + Admin

17.1 Checklist validasi konsistensi
•	☐ Lima kategori resmi: Service AC, Teknisi, Jasa Ketik, Perbaikan Rumah, Jasa Rumah Tangga.
•	☐ Beranda menampilkan empat kategori dan Lihat Semua menampilkan lima.
•	☐ Satuan harga fleksibel, ditentukan penyedia, tidak terkunci kategori.
•	☐ Ready/Tidak Ready berlaku untuk seluruh layanan penyedia.
•	☐ Chat sebelum pemesanan dijelaskan dan ketidaksesuaian database ditandai.
•	☐ Satu akun dapat memakai dua mode tanpa daftar ulang.
•	☐ Guest dapat melihat katalog; aksi pribadi memerlukan login.
•	☐ Penyedia hanya memiliki satu pesanan aktif, termasuk saat menunggu konfirmasi.
•	☐ Escrow simulasi dibedakan dari uang sungguhan; tidak ada COD/payment gateway.
•	☐ Status pembayaran dan status pesanan dipisahkan.
•	☐ Bukti foto wajib sebelum menunggu konfirmasi dan tersimpan di riwayat.
•	☐ Komplain customer dan pengaduan provider memiliki alur terpisah.
•	☐ Timer 3 × 24 jam dan dua hari tidak tercampur.
•	☐ KTP dan dokumen pendukung privat, hanya admin.
•	☐ Android hanya memakai REST API dan tidak mengakses DB langsung.
•	☐ Website admin yang ada tidak dibangun ulang oleh pekerjaan Android.
•	☐ Endpoint/field/schema yang belum dibuktikan diberi label perlu verifikasi/usulan.
•	☐ Desain Figma menjadi acuan utama UI.
18. Rencana Implementasi Android
Tahap	Pekerjaan Android	Kriteria selesai
1. Konfirmasi kontrak	Terima BASE_URL, Postman, schema/enum, autentikasi, file upload, guest access.	Tidak ada field/endpoint inti yang ditebak.
2. Fondasi aplikasi	Project Kotlin, navigation, theme sesuai Figma, secure token/session, API client.	Login/logout dan error handling teruji.
3. Guest dan katalog	Splash/onboarding, home, kategori, daftar/detail layanan, pencarian/filter.	Guest browse berfungsi; lima kategori benar.
4. Akun dan mode	Registrasi, login, profil, pengajuan provider, status verifikasi, switch mode.	Satu akun dua mode; KTP privat.
5. Layanan penyedia	Dashboard, CRUD layanan, harga/satuan, Ready global, area.	Data tersimpan ke API.
6. Pemesanan	Form, daftar/detail, accept/reject, satu pesanan aktif.	Transisi dan validasi server berjalan.
7. Chat dan pembayaran	Chat pra-order setelah backend siap; escrow simulasi.	Tidak ada transaksi uang sungguhan.
8. Pekerjaan dan peta	Status kerja, trip GPS, bukti foto, konfirmasi.	Tracking hanya selama trip; bukti wajib.
9. Ulasan dan komplain	Rating, komplain customer, pengaduan provider, notifikasi.	Timer 72 jam dan 2 hari dibedakan.
10. Uji integrasi	Uji semua role, ownership, error, offline, upload, perangkat API 24+.	Kriteria penerimaan dan demo terpenuhi.

19. Riwayat Revisi
Versi	Tanggal	Ringkasan
2.0	6 Desember 2026	Dokumen PRD awal yang direvisi selektif: registrasi provider, dokumen privat, pencarian biasa, bukti pekerjaan, onboarding, escrow simulasi, komplain, dan maps.
Final Revisi	13 Desember 2026	Penegasan fokus Android; guest browsing; dua mode satu akun; lima kategori; satuan fleksibel; chat pra-order; Ready global; satu pesanan aktif; dua alur pengaduan; audit ketidaksesuaian database/API; Figma sebagai acuan; pemisahan kebutuhan dan endpoint yang belum terverifikasi.

Akhir dokumen revisi. Bagian-bagian sumber yang tidak bertentangan tetap berlaku dan dipertahankan untuk menjaga riwayat rancangan serta detail teknis yang sudah disusun.

 21. HASIL AUDIT TEKNIS DAN KOREKSI KONSISTENSI
Versi dokumen: 2.1 | Tanggal audit: 13 Desember 2026
Audit dilakukan terhadap seluruh isi PRD_SI_BANTU_FINAL_REVISI.docx, termasuk tabel rancangan database, daftar relasi, daftar endpoint, spesifikasi endpoint, alur bisnis, dan tambahan kebutuhan terbaru. Audit ini merupakan pemeriksaan dokumentasi, bukan verifikasi langsung terhadap server, migration, database aktif, route:list, atau koleksi Postman. Karena artefak backend aktual tidak disertakan, tidak ada struktur/endpoint yang dinyatakan telah berjalan hanya berdasarkan PRD.
21.1 Kesimpulan audit
Dokumen sudah memuat sebagian besar kebutuhan produk terbaru, tetapi masih terdapat ketidaksesuaian penting antara kebutuhan dan rancangan teknis. Koreksi utama pada bab ini menjadi ketentuan pengendali apabila terdapat pernyataan lama yang berbeda. Status “tercantum di PRD” berarti terdokumentasi pada dokumen sumber, bukan terbukti tersedia di backend.
Area audit	Hasil	Keputusan koreksi
ERD, PK/FK, kardinalitas	Perlu konfirmasi skema aktual; relasi konseptual sebagian sudah tertulis.	Gunakan matriks relasi pada 21.2. Jangan menganggap diagram konseptual sebagai bukti migration.
Chat sebelum pesanan	Tidak didukung oleh skema messages.order_id yang wajib terisi.	Chat pra-pesanan berstatus kebutuhan produk; tabel conversations/participants adalah USULAN, belum terverifikasi.
Satu pesanan aktif/provider	Aturan bisnis sudah diminta, tetapi belum ada constraint/locking yang dibuktikan.	Backend wajib menegakkan secara atomik saat menerima pesanan; UI tidak cukup.
Pengaduan penyedia	Alur dua hari belum mempunyai model data dan endpoint yang terbukti.	Pisahkan jenis pengaduan; perluasan tabel/endpoint ditandai USULAN.
Guest mode	Kebutuhan guest bertentangan dengan akses login pada /api/home dan /api/services/search di daftar sumber.	Akses publik atau endpoint publik alternatif harus diputuskan backend; jangan mengirim request tanpa token sebelum dikonfirmasi.
API dan JSON	Endpoint tercantum, tetapi route aktif dan response aktual belum dibuktikan.	Semua daftar API adalah inventaris PRD; contoh JSON hanya ilustrasi. Verifikasi dengan route:list/Postman.
Pembayaran dan komplain	Status payment dan order telah dipisahkan, tetapi aturan pembagian dana setelah keputusan komplain perlu diperjelas.	Gunakan aturan 21.5 dan konfirmasi perhitungan partial refund/biaya transaksi kepada product/backend.
Teknologi dan ruang lingkup	Backend, database, dan website admin sudah disiapkan; pekerjaan saat ini fokus Android.	Android mengakses REST API saja. Tidak membangun ulang backend/database/admin.

21.2 Matriks entitas, primary key, foreign key, dan kardinalitas
Matriks berikut merangkum kolom kunci yang memang disebutkan dalam rancangan tabel pada dokumen. Tipe kolom dan keberadaan constraint tetap harus dicocokkan dengan migration/schema aktual.
Tabel	Primary key	Foreign key/keunikan yang tercantum	Kardinalitas dan catatan
users	id	Tidak ada FK keluar yang disebutkan.	Entitas induk untuk akun, customer, provider, admin.
provider_profiles	id	user_id → users.id; UNIQUE(user_id).	users 1 : 0..1 provider_profiles. Profil hanya satu per akun.
categories	id	Tidak ada FK keluar yang disebutkan.	categories 1 : N services.
services	id	provider_id → users.id; category_id → categories.id.	users(provider) 1 : N services; categories 1 : N services. Perlu konsistensi bahwa provider_id adalah users.id, bukan provider_profiles.id.
orders	id	customer_id → users.id; provider_id → users.id; service_id → services.id; order_code UNIQUE.	users(customer) 1 : N orders; users(provider) 1 : N orders; services 1 : N orders.
payments	id	order_id → orders.id UNIQUE; payer_id → users.id; provider_id → users.id.	orders 1 : 0..1 payments. UNIQUE order_id diperlukan jika benar-benar satu record pembayaran per pesanan.
messages	id	order_id → orders.id; sender_id → users.id.	orders 1 : N messages pada model chat terkait pesanan saat ini. Tidak memenuhi chat pra-pemesanan.
reviews	id	order_id → orders.id UNIQUE; customer_id → users.id; provider_id → users.id.	orders 1 : 0..1 reviews.
complaints	id	user_id → users.id; order_id → orders.id nullable.	users 1 : N complaints; orders 1 : 0..N complaints sesuai rancangan. Jenis pengaduan belum dimodelkan secara tegas.
work_proofs	id	order_id → orders.id; uploaded_by → users.id.	orders 1 : 0..N work_proofs; minimal satu bukti sebelum awaiting_confirmation.
complaint_evidences	id	complaint_id → complaints.id; uploaded_by → users.id.	complaints 1 : 0..N complaint_evidences.
order_trip_locations	id	order_id → orders.id UNIQUE; provider_id → users.id.	orders 1 : 0..1 order_trip_locations.
notifications	id	user_id → users.id.	users 1 : N notifications.
personal_access_tokens	id	Relasi polymorphic Sanctum (tokenable_type, tokenable_id).	Relasi mengikuti migration Laravel Sanctum; jangan membuat user_tokens kedua.

Penting: notasi 0..1/0..N menunjukkan kardinalitas konseptual. Pastikan UNIQUE index, nullable, tipe unsigned, dan constraint FK benar-benar ada di migration. Untuk tabel dengan FK ke users, pastikan semua relasi memakai users.id sesuai rancangan, bukan ID provider_profiles.
21.3 Temuan ERD dan integritas data
ID	Temuan audit	Dampak	Perbaikan/keputusan
DB-01	messages.order_id diwajibkan, sedangkan kebutuhan terbaru mengizinkan chat sebelum pesanan.	Chat pra-pesanan tidak dapat direpresentasikan.	USULAN: conversations dan conversation_participants; messages mengacu ke conversation_id. order_id boleh nullable hanya bila backend memilih desain satu thread yang dapat dihubungkan ke order. Belum terverifikasi.
DB-02	Tabel complaints memuat komplain customer, tetapi alur pengaduan provider karena tidak dikonfirmasi belum dibedakan pada skema.	Timer 72 jam dan 2 hari berisiko tertukar.	USULAN: complaint_type/source yang membedakan customer_work_dispute dan provider_no_customer_confirmation, serta field deadline/actor yang disetujui backend. Jangan menambah kolom ke database aktual tanpa persetujuan.
DB-03	provider_profiles.service_area berupa VARCHAR, sementara filter kecamatan/desa perlu data terstruktur.	Pencarian wilayah rawan tidak konsisten.	Konfirmasi apakah district/village di profil cukup atau perlu tabel master wilayah/pivot area. Tabel wilayah tambahan hanya USULAN.
DB-04	orders hanya menyebut service_address dan scheduled_at; formulir baru meminta kecamatan, desa, waktu, dan titik peta.	Kontrak request bisa mengirim field yang tidak dikenal backend.	Konfirmasi kolom aktual. Jangan mengarang order_district/order_village/latitude/longitude sebagai kolom tersedia.
DB-05	Aturan satu pesanan aktif tidak memiliki constraint yang terlihat pada rancangan tabel.	Dua request bersamaan dapat membuat provider menerima dua order.	Backend harus memakai transaksi/locking atau mekanisme atomik setara saat menerima order. Kriteria aktif harus disepakati: accepted/in_progress/awaiting_confirmation.
DB-06	payments.order_id unik membatasi satu pembayaran record per order.	Percobaan ulang setelah failed dapat memerlukan update record yang sama atau desain payment attempts.	Tentukan apakah satu row di-update atau beberapa payment attempt diperbolehkan. Jangan menghapus UNIQUE atau menambah tabel payment_attempts tanpa keputusan.
DB-07	provider_profiles.user_id unik, sedangkan services.provider_id mengacu langsung ke users.id.	Potensi dua jalur identitas provider.	Pertahankan relasi yang tertulis, tetapi backend wajib memastikan provider memiliki provider_profiles yang approved sebelum layanan tampil/diterima.
DB-08	orders.provider_id dan services.provider_id sama-sama disimpan.	Nilai bisa tidak cocok bila request memanipulasi provider_id.	provider_id order harus diturunkan server dari services.provider_id; jangan menerima provider_id dari klien.
DB-09	Tidak semua aturan ON DELETE konsisten di seluruh tabel.	Penghapusan akun dapat menghapus histori atau menghasilkan FK gagal.	Tetapkan RESTRICT/soft delete untuk histori order, payment, review, work_proofs dan complaint_evidences; keputusan final harus mengikuti migration dan retensi data.

21.4 ERD konseptual yang menjadi acuan pembacaan
Relasi inti: users → provider_profiles (0..1); users → services; categories → services; users → orders dalam dua peran (customer/provider); services → orders; orders → payments (0..1), reviews (0..1), work_proofs (0..N), complaints (0..N), order_trip_locations (0..1), dan messages (0..N untuk chat terkait order); complaints → complaint_evidences; users → notifications; users → personal_access_tokens melalui relasi polymorphic Sanctum.
Chat pra-pemesanan belum dapat digambarkan sebagai relasi aktual. Jika rancangan conversations disetujui, hubungan konseptual yang diusulkan adalah users ↔ conversation_participants ↔ conversations → messages, dengan relasi ke order bersifat opsional/ditautkan setelah order dibuat. Seluruh entitas/relasi tambahan ini berstatus USULAN, bukan skema aktual.
21.5 Audit status pesanan dan pembayaran simulasi
Status teknis orders.status	Label aplikasi	Aktor/peristiwa yang sah	Syarat dan efek
pending	Menunggu Konfirmasi Provider	Sistem saat pesanan dibuat.	Menunggu penyedia; belum ada pembayaran.
accepted	Dikonfirmasi	Penyedia menerima.	Customer dapat melakukan pembayaran simulasi.
rejected	Ditolak	Penyedia menolak.	Wajib rejection_reason; jika belum dibayar tidak ada refund.
expired	Kedaluwarsa	Sistem melewati confirmation_deadline.	Belum dibayar; notifikasi dikirim.
in_progress	Dikerjakan	Penyedia memulai pekerjaan.	Pembayaran harus held; satu pesanan aktif provider tetap terpakai.
awaiting_confirmation	Menunggu Konfirmasi Customer	Penyedia mengunggah minimal satu work_proof dan meminta konfirmasi.	Provider masih dianggap memiliki pesanan aktif; dana tetap held.
completed	Selesai	Customer mengonfirmasi pekerjaan.	Tidak boleh ada komplain aktif; payment dapat menjadi released sesuai aturan.
cancelled	Dibatalkan	Customer/provider sesuai aturan pembatalan.	Jika payment belum held, tidak ada refund. Jika sudah held dan provider membatalkan, payment dapat refunded secara simulasi sesuai kebijakan.

Transisi tambahan dari keputusan komplain tidak boleh mengubah status order secara sembarang. Order yang sedang ditangani komplain tetap tidak boleh melepas dana sebelum proses keputusan/keberatan selesai. Istilah UI ‘Menunggu Konfirmasi’ harus dipetakan ke enum teknis awaiting_confirmation; ‘Selesai’ dipetakan ke completed.
payments.status	Makna	Aturan konsistensi
failed	Pembayaran simulasi gagal.	Dana tidak pernah dianggap held; provider tidak boleh mulai bekerja.
held	Dana simulasi ditahan.	Satu-satunya status yang mengizinkan pekerjaan dimulai dan perjalanan dimulai.
released	Dana simulasi dilepas.	Setelah customer konfirmasi selesai atau setelah penyelesaian komplain final yang menghasilkan pelepasan dana.
partially_refunded	Pengembalian dana sebagian simulasi.	Refund amount harus > 0 dan < amount; tentukan secara eksplisit sisa dana untuk provider dan perlakuan platform_fee.
refunded	Pengembalian dana simulasi akibat pembatalan provider.	Gunakan hanya sesuai kebijakan pembatalan setelah dana held; bukan keputusan komplain customer karena full refund komplain dikecualikan.

Pembayaran dan pesanan adalah dua state machine berbeda. Jangan menyamakan completed dengan released secara otomatis tanpa memastikan tidak ada komplain aktif. Untuk keputusan reject_refund, dana pada prinsipnya dapat dilepas setelah keputusan diterima/otomatis diterima atau final; untuk partial_refund, backend harus mencatat nominal refund dan jumlah bersih yang dilepas. Formula platform_fee/provider_amount pada skema awal belum cukup menjelaskan pembagian setelah refund sebagian sehingga perlu keputusan product/backend.
21.6 Audit dua alur pengaduan
Aspek	Komplain pencari atas hasil pekerjaan	Pengaduan penyedia karena tidak ada konfirmasi
Pemicu	Hasil pekerjaan dianggap tidak sesuai kesepakatan.	Penyedia telah mengunggah bukti, tetapi customer tidak mengonfirmasi.
Pengaju	Customer/pencari pemilik order.	Provider pemilik order.
Bukti	Alasan dan foto/video customer; bukti pekerjaan provider diperiksa.	Bukti pekerjaan provider dan bukti upaya admin menghubungi customer.
Respons pihak lain	Provider memberi tanggapan.	Admin menghubungi customer; customer dapat memberi tanggapan/keberatan.
Batas waktu	Customer menanggapi keputusan admin maksimal 3 × 24 jam sejak keputusan dikirim.	Dua hari sejak pemberitahuan admin kepada customer untuk memberi konfirmasi/tanggapan.
Keputusan	Admin: partial_refund atau reject_refund; tidak ada full refund komplain.	Admin mempertimbangkan pelepasan dana simulasi setelah pemeriksaan bukti dan upaya kontak; jika customer keberatan, dana tetap ditahan.
Status data	Menggunakan status komplain yang tercantum pada PRD; perlu penanda eksplisit jenis komplain.	Model status/jenis khusus belum dibuktikan; perlu rancangan dan konfirmasi backend.
API	Endpoint komplain customer dan decision-response tercantum dalam PRD.	Endpoint pengaduan provider tidak tercantum secara khusus; rancangan pada 21.8 berstatus USULAN.

Batas 3 × 24 jam dan dua hari adalah dua timer yang berbeda dan tidak boleh saling menggantikan. Pengaduan provider tidak boleh diproses melalui endpoint customer tanpa penanda jenis dan pemeriksaan hak akses yang jelas.
21.7 Audit autentikasi, role, dan akses
Area	Aturan pengendali
Token	PRD mencantumkan Laravel Sanctum Bearer token dan personal_access_tokens. Token aktual, expiry, ability, serta revocation perlu diverifikasi di backend.
Role akun	Skema users.role yang tercantum hanya ENUM('user','admin'). Model satu akun dua mode belum terwakili oleh role customer/provider; provider dikenali melalui provider_profiles.verified. Jangan menambah enum tanpa persetujuan.
Pencari/Penyedia	Akun user dapat berperan sebagai pencari; mode penyedia hanya aktif bila profil penyedia disetujui. Server mengambil identitas dari token.
Admin	Admin memakai website admin yang sudah tersedia. Semua /api/admin harus middleware admin; endpoint dokumen privat hanya admin.
Kepemilikan	Server memeriksa kepemilikan order, service, complaint, message, notification dan dokumen. Mengganti ID pada URL tidak boleh membuka data pihak lain.
Guest	Guest boleh melihat katalog menurut kebutuhan produk, tetapi /api/home dan /api/services/search pada daftar endpoint sumber ditandai Login. Ini konflik yang belum terselesaikan; perlu keputusan backend.
Android	Android tidak mengakses MySQL secara langsung dan tidak memakai endpoint admin untuk menggantikan website admin.

21.8 Inventaris API dan hasil audit method HTTP
Seluruh endpoint pada tabel API sumber diklasifikasikan sebagai ‘tercantum di PRD — belum diverifikasi route aktif’. Method di bawah mengikuti tabel sumber, bukan hasil pengujian server. Endpoint usulan dipisahkan pada 21.9.
Modul	Endpoint/method yang tercantum	Hasil audit
Authentication	POST /api/register; POST /api/login; POST /api/logout	Konsisten secara fungsi. Registrasi provider multipart bila ada dokumen. Token/revoke perlu verifikasi.
User profile	GET /api/profile; POST /api/profile	POST untuk update profil bukan salah secara mutlak, tetapi konvensi update lebih tepat PUT/PATCH. Jangan ubah method klien sampai route backend dikonfirmasi.
Home/catalog	GET /api/home; GET /api/categories; GET /api/services; GET /api/services/{id}	GET sesuai fungsi baca. /api/home dan search guest/login bertentangan dengan kebutuhan guest.
Provider	GET /api/providers; GET /api/providers/{id}; GET /api/providers/{id}/rating; GET /api/providers/{id}/reviews; PUT /api/provider/profile; PUT /api/provider/availability	Method secara umum sesuai. Pastikan rating/reviews hanya publik dan profil/dokumen privat tidak bocor.
Services	GET/POST /api/provider/services; PUT /api/provider/services/{id}; PATCH /api/provider/services/{id}/price; DELETE /api/provider/services/{id}	CRUD konsisten. DELETE harus soft-disable bila sudah dipakai order.
Orders	POST /api/orders; GET /api/orders; GET /api/orders/{id}; PUT /api/orders/{id}/status; POST /api/orders/{id}/cancel	Method sesuai pola sumber; semua perubahan status harus server-side state transition dan authorization.
Payments	POST /api/orders/{id}/payment; POST /api/orders/{id}/confirm	POST sesuai aksi transaksi/konfirmasi. Kontrak hasil simulasi harus idempotent dan tidak menerima status pembayaran arbitrer dari klien.
Chat order	GET/POST /api/orders/{id}/messages	GET untuk baca dan POST untuk kirim sesuai. Hanya mencakup chat terkait order; tidak memenuhi chat pra-order.
Reviews	POST /api/orders/{id}/review	POST sesuai pembuatan ulasan; validasi completed, pemilik order, rating 1–5, satu ulasan/order.
Complaints	POST /api/complaints; GET /api/complaints; GET /api/provider/complaints; POST /api/complaints/{id}/response	Method sesuai fungsi dasar; belum cukup untuk pengaduan provider tanpa konfirmasi.
Notifications	GET /api/notifications; GET /api/notifications/unread-count; PUT /api/notifications/{id}/read; DELETE /api/notifications/{id}	Method sesuai fungsi; akses wajib dibatasi ke user pemilik.
Admin website	GET /api/admin/dashboard; GET/PUT/DELETE /api/admin/users; GET/PUT /api/admin/providers; GET/POST /api/admin/categories; PUT/DELETE /api/admin/categories/{id}; GET /api/admin/orders; GET /api/admin/transactions; GET/PUT /api/admin/complaints; GET /api/admin/providers/{id}/documents/{type}	Endpoint admin tercantum dalam PRD dan bukan cakupan layar Android. DELETE pengguna/kategori harus menonaktifkan bila ada histori.
Work proofs	POST/GET /api/orders/{id}/work-proofs	POST multipart untuk upload dan GET untuk daftar sesuai. Bukti minimal satu sebelum awaiting_confirmation.
Complaint decision	PUT /api/admin/complaints/{id}/decision; POST /api/complaints/{id}/decision-response; PUT /api/admin/complaints/{id}/final-decision	Method sesuai aksi update/response; otorisasi, deadline 72 jam, dan status final harus divalidasi server.
Trip	POST /api/orders/{id}/trip/start; PUT /api/orders/{id}/trip/location; POST /api/orders/{id}/trip/arrive; GET /api/orders/{id}/trip/location	Method sesuai aksi. GPS hanya selama trip aktif dan order/payment harus memenuhi syarat.

Kelengkapan: daftar PRD mencakup authentication, profile, provider, categories, services/search, availability, chat order, orders, payments, work proofs, trip, reviews, complaints, notifications, dashboard/admin. Namun kebutuhan chat pra-order, pengaduan provider akibat tidak dikonfirmasi, guest home/search, master wilayah, dan ringkasan dashboard penyedia belum memiliki endpoint yang terbukti.
21.9 Endpoint dan struktur yang belum terverifikasi — USULAN
Kebutuhan	Rancangan yang dapat dipertimbangkan	Status
Chat pra-pemesanan	USULAN: POST/GET /api/conversations; GET/POST /api/conversations/{id}/messages; tabel conversations dan conversation_participants.	Belum terverifikasi; butuh persetujuan backend.
Pengaduan provider tanpa konfirmasi	USULAN: POST /api/orders/{id}/provider-complaints atau perluasan complaints dengan complaint_type=provider_no_customer_confirmation dan status/timer tersendiri.	Belum terverifikasi; jangan dianggap endpoint aktif.
Guest home	USULAN: jadikan GET /api/home publik atau GET /api/public/home.	Belum terverifikasi; pilih satu setelah keputusan backend.
Guest search	USULAN: ubah GET /api/services/search menjadi publik atau sediakan endpoint pencarian publik.	Belum terverifikasi; daftar sumber saat ini menyatakan Login.
Master wilayah	USULAN: GET /api/regions/districts dan GET /api/regions/districts/{id}/villages atau endpoint wilayah yang telah dimiliki backend.	Belum terverifikasi.
Dashboard provider	USULAN: GET /api/provider/dashboard-summary jika data tidak dapat diringkas dari endpoint yang sudah ada.	Belum terverifikasi.
Satu pesanan aktif	Tidak wajib endpoint baru; validasi atomik pada proses menerima pesanan (mis. PUT /api/orders/{id}/status).	Kebutuhan backend wajib; implementasi belum dibuktikan.

21.10 Request, response JSON, header, dan error handling
Kontrak umum yang tercantum: Accept: application/json; Content-Type: application/json untuk body JSON; Authorization: Bearer <token> untuk endpoint terproteksi. Upload file memakai multipart/form-data. Ini adalah pedoman PRD, bukan hasil capture request aktual.
Contoh JSON pada bagian 15.1 dan 12.4 bersifat ilustratif. Field role=user, bentuk errors, struktur data, status code, pagination, format tanggal, dan nama field harus dicocokkan dengan response aktual backend sebelum dipakai Android.
HTTP status	Makna yang dicantumkan	Catatan audit
200	Berhasil membaca/memperbarui/aksi.	Gunakan sesuai kontrak route.
201	Data berhasil dibuat.	Untuk register, order, service, upload bukti bila backend memakai konvensi ini.
401	Token tidak ada/tidak valid/kedaluwarsa.	Android perlu menghapus sesi lokal dan meminta login ulang bila token tidak berlaku.
403	Role/hak akses tidak cukup atau akun tidak aktif.	Jangan tampilkan data yang bukan milik pengguna.
404	Data tidak ditemukan.	Tidak boleh membocorkan keberadaan data privat.
422	Validasi gagal atau transisi status tidak diizinkan.	Tampilkan error per field dan jangan mengubah state lokal seolah berhasil.
500	Kesalahan server.	Tampilkan pesan umum; detail stack trace tidak dikirim ke pengguna.

Belum ada bukti kontrak pagination baku, format timestamp, idempotency key, batas upload, maupun response aktual tiap endpoint. Semua harus diminta dari backend/Postman. Jangan membuat field request/response baru hanya berdasarkan contoh ilustratif.
21.11 Aturan satu pesanan aktif per penyedia
Satu provider hanya boleh mempunyai satu order aktif pada satu waktu. Definisi aktif yang disarankan untuk disetujui adalah status accepted, in_progress, atau awaiting_confirmation; status pending yang belum diterima perlu diputuskan apakah memblokir penerimaan order lain. Setelah bukti pekerjaan diunggah dan status awaiting_confirmation, provider tetap terkunci sampai order ditutup melalui completed atau penyelesaian/cancellation final yang sah.
Pemeriksaan harus dilakukan di backend dalam transaksi atomik ketika provider menerima order. Dua request bersamaan tidak boleh sama-sama berhasil. Frontend Android hanya menampilkan hasil keputusan server dan tidak boleh menjadi satu-satunya penjaga aturan.
21.12 Kesesuaian kebutuhan Android dengan backend yang disiapkan
Kebutuhan Android terbaru	Dukungan yang terlihat di PRD sumber	Status integrasi
Guest melihat beranda/kategori/layanan/provider	Categories/services/provider public; home dan search ditandai login.	Sebagian; guest home/search perlu konfirmasi.
Lima kategori resmi, empat di beranda + Lihat Semua	Daftar kategori lama pada bab 5.11 memuat kategori berbeda; kebutuhan terbaru menetapkan lima kategori.	Kebutuhan produk terbaru mengendalikan; master categories backend perlu diperbarui/seed sesuai keputusan.
Satuan harga bebas per layanan	services.price_unit tercantum.	Tercantum pada skema; validasi/panjang field perlu backend.
Satu akun dua mode	users.role hanya user/admin; provider_profiles terpisah.	Konsep dapat didukung melalui profil provider, tetapi cara switching dan approval perlu dikonfirmasi.
Chat pra-order	messages.order_id wajib.	Belum didukung oleh skema yang tertulis; usulan conversation diperlukan.
Pendaftaran provider dan dokumen privat	provider_profiles memuat gender, district, village, KTP, dokumen, terms_accepted_at.	Tercantum dalam rancangan; storage privat dan endpoint admin perlu diverifikasi.
Ready global untuk seluruh layanan	provider_profiles.availability.	Tercantum dan sesuai; jangan menambah availability per service.
Area layanan kecamatan/desa	provider_profiles memiliki district/village dan service_area string.	Sebagian; model area layanan perlu dikonfirmasi.
Pemesanan dengan lokasi dan waktu	orders memiliki service_address dan scheduled_at.	Sebagian; district/village/map point dan aturan scheduled_at perlu konfirmasi.
Satu order aktif/provider	Belum ada constraint eksplisit.	Aturan bisnis wajib; enforcement backend belum terbukti.
Escrow simulasi tanpa COD/gateway	payments dan endpoint payment tercantum.	Tercantum sebagai rancangan; bukan transaksi nyata; kontrak simulasi perlu verifikasi.
Bukti pekerjaan wajib	work_proofs dan endpoint tercantum.	Tercantum sebagai rancangan; validasi status dan retensi perlu diuji.
Komplain customer dan pengaduan provider	Komplain customer terinci; alur provider tambahan belum didukung model endpoint.	Sebagian; pengaduan provider adalah kebutuhan baru yang belum terverifikasi.
Maps perjalanan	order_trip_locations dan endpoint trip tercantum.	Tercantum sebagai rancangan; SDK peta, izin, interval, dan payload belum ditetapkan.
Admin memakai website yang sudah ada	Endpoint admin tercantum dalam PRD.	Bukan ruang lingkup Android; jangan membangun ulang website admin.

21.13 Konsistensi perubahan kebutuhan terbaru di seluruh dokumen
Pemeriksaan lintas bab menemukan bahwa beberapa materi lama masih muncul pada bagian asli dokumen (misalnya kategori lama, guest yang bertentangan dengan proteksi login, chat hanya terkait order, dan daftar FR/use case lama). Untuk mencegah salah implementasi, ketentuan di bawah menjadi prioritas terbaru dan mengesampingkan uraian lama yang bertentangan.
Ketentuan terbaru yang mengendalikan	Bagian lama yang perlu dianggap superseded bila berbeda
Fokus pengembangan adalah Android untuk Pencari dan Penyedia; backend, database, REST API dan website admin telah disiapkan.	Rencana tahapan lama yang menyatakan membangun ulang backend/database/admin.
Wilayah awal Kecamatan Bengkalis dan Kecamatan Bantan.	Pernyataan wilayah yang hanya menyebut Bengkalis tanpa Bantan.
Tepat lima kategori: Service AC, Teknisi, Jasa Ketik, Perbaikan Rumah, Jasa Rumah Tangga; empat tampil di Beranda dan Lihat Semua membuka lima.	Kategori lama pada bagian katalog/admin yang memuat Laundry, Kebersihan, Tukang Bangunan, dan Lainnya.
Satuan harga ditentukan penyedia per layanan; tidak dikunci kategori.	Contoh satuan kategori hanya ilustrasi, bukan enum/kebijakan.
Guest boleh melihat katalog dan informasi penyedia; aksi pribadi memerlukan login.	Akses Login pada endpoint home/search belum boleh dianggap selesai; perlu perubahan/konfirmasi backend.
Chat dapat dimulai sebelum order dibuat.	Aturan lama bahwa chat hanya tersedia pada pesanan.
Ready/Tidak Ready berlaku global per provider, bukan per layanan.	Setiap status Ready per layanan bila muncul pada implementasi lama.
Satu provider hanya satu order aktif, termasuk awaiting_confirmation.	Aturan lama yang membolehkan provider menerima order lain setelah upload bukti.
Pengaduan customer 3×24 jam; pengaduan provider karena customer tidak mengonfirmasi memiliki jangka dua hari sejak pemberitahuan admin.	Setiap bagian yang mencampur dua timer atau dua jenis pengaduan.
Pembayaran simulasi; tidak ada uang nyata, payment gateway, atau COD.	Metode BCA/BRI/QRIS hanya label simulasi bila tetap ditampilkan; bukan bukti integrasi pembayaran.
UI harus mengikuti Figma/screenshot; halaman tanpa desain dibuat konsisten dan ditandai usulan.	Desain visual bebas yang tidak mengikuti referensi.

21.14 Daftar konfirmasi wajib sebelum implementasi Android
Prioritas	Konfirmasi/deliverable	Penanggung jawab
P0	Migration/schema aktual seluruh tabel, FK, unique index, nullable, enum, tipe ID, dan aturan ON DELETE.	Backend
P0	Daftar route aktif (route:list), method, middleware, policy, request validation, response JSON, dan Postman collection.	Backend
P0	Desain chat pra-order dan relasi conversation/message.	Backend + Product
P0	Model pengaduan provider, pemisahan jenis pengaduan, deadline dua hari, dan hasil akhir transaksi.	Backend + Product + Admin
P0	Aturan atomik satu order aktif/provider termasuk definisi status aktif dan penanganan dua request bersamaan.	Backend
P0	Pemetaan satu akun dua mode dengan users.role=user/admin dan provider_profiles.verified.	Backend
P1	Guest access untuk home, kategori, pencarian, detail layanan/provider.	Backend
P1	Field alamat, kecamatan/desa, titik koordinat, jadwal, dan zona waktu pada order.	Backend + Product
P1	Metode hasil pembayaran simulasi, kegagalan, retry, partial refund, refund pembatalan, dan biaya platform.	Backend + Product
P1	Penyimpanan privat dokumen KTP, batas ukuran/format file, serta endpoint admin.	Backend
P1	Penyedia peta/SDK, interval polling GPS, lifecycle izin lokasi Android, dan kebijakan privasi.	Tim
P1	Master wilayah Bengkalis/Bantan dan daftar desa/kelurahan yang valid.	Backend + Product

21.15 Putusan audit
Dokumen dapat digunakan sebagai baseline kebutuhan produk dan pedoman diskusi teknis setelah bab audit ini dibaca bersama bab sebelumnya. Dokumen belum dapat diperlakukan sebagai kontrak backend final sampai konfirmasi P0/P1 diselesaikan dan dibuktikan melalui migration, route:list, Postman, serta pengujian integrasi. Semua rancangan tambahan yang belum dibuktikan tetap berstatus USULAN/BELUM TERVERIFIKASI.
Perubahan dokumen ini tidak membangun ulang backend, database, atau website admin dan tidak menyatakan bahwa endpoint, tabel, kolom, relasi, atau integrasi yang belum dibuktikan telah tersedia. Aplikasi Android wajib mengikuti kontrak backend aktual setelah dikonfirmasi.
22. Riwayat Revisi Dokumen
Versi	Tanggal	Ringkasan
2.0	6 Desember 2026	PRD sumber versi 2.0.
2.1	13 Desember 2026	Audit teknis menyeluruh terhadap konsistensi ERD, PK/FK, kardinalitas, rancangan tabel, endpoint, method HTTP, JSON, autentikasi, status order/payment, dua alur pengaduan, aturan satu order aktif, dan integrasi Android. Ditambahkan penanda USULAN/BELUM TERVERIFIKASI serta daftar konfirmasi backend.

