---
name: "SiBantu — Design System"
description: "Sistem desain aplikasi mobile jasa lokal Bengkalis yang segar, ramah, dan terpercaya dengan palet teal-oranye dari logo SiBantu."
Overview
SiBantu adalah aplikasi mobile jasa lokal untuk wilayah Bengkalis, Riau, yang mempertemukan pencari jasa dan penyedia jasa terverifikasi dalam satu aplikasi dengan dua peran. Antarmuka dirancang agar terasa segar, hidup, ramah, modern, dan tidak kaku, memadukan kejelasan tata letak modern dengan kehangatan layanan lokal.
Target audiens mencakup warga Bengkalis yang mencari jasa harian (servis AC, kebersihan, laundry, tukang) serta pekerja jasa lokal yang mengelola pesanan dan saldo. Bahasa antarmuka seluruhnya menggunakan Bahasa Indonesia dengan format mata uang `Rp 75.000`.
Colors
Palet warna diambil langsung dari logo SiBantu (rumah beratap teal yang memudar ke biru-hitam gelap dengan dua orang bersalaman di dalamnya, satu berpeci oranye) dan disesuaikan untuk kontras teks yang aman.
Primary (`#0E8573`) & Primary Deep (`#123F45`): Dipakai untuk tombol utama, tab aktif, tautan, ikon aktif, dan gradient header (`#17A590` → `#0E8573` → `#123F45`). Teks di atas header gradient selalu putih penuh (`#FFFFFF`).
Accent (`#F07F2D`): Aksen oranye hangat untuk tombol di banner promo, badge notifikasi, titik penanda belum dibaca, dan elemen sorotan. Teks di atas latar oranye memakai `ink` (`#14262E`).
Surface & Background: Latar layar utama menggunakan `#F4FAF8` yang sejuk, sedangkan layar Onboarding (`02–04`) memakai latar putih bersih `#FFFFFF` agar menyatu dengan ilustrasi, dihiasi lengkungan sudut `mint-soft` (`#E5F8F4`) dan garis kontur `mint-contour` (`#B5DAD4`). Kartu, bottom sheet, dan input berwarna putih bersih (`#FFFFFF`) serta garis pemisah tipis `#D5E8E3`. Dynamic Color (Material You) selalu dimatikan agar warna merek SiBantu tidak berubah mengikuti warna perangkat.
Category Tints: Lingkaran kategori berukuran `64px` memakai warna lembut bergantian (`mint` `#D9F4EE`, `accent-soft` `#FDE8D6`, `sky` `#DCEBFA`, `sun` `#FFF0C7`).
Status Badges: Status pesanan dan verifikasi selalu memakai pasangan warna lembut dan teks kontrasnya (`success`, `error`, `info`, `accent-soft`, `neutral-soft`).
```yaml
colors:
  primary: "#0E8573"
  on-primary: "#FFFFFF"
  teal-bright: "#2BB59E"
  teal-gradient-start: "#17A590"
  primary-deep: "#123F45"
  ink: "#14262E"
  accent: "#F07F2D"
  accent-soft: "#FDE8D6"
  accent-text: "#B24A1A"
  mint: "#D9F4EE"
  mint-soft: "#E5F8F4"
  mint-pill: "#E0F5F0"
  mint-contour: "#B5DAD4"
  sky: "#DCEBFA"
  sun: "#FFF0C7"
  sun-icon: "#8A6100"
  background: "#F4FAF8"
  onboarding-background: "#FFFFFF"
  surface: "#FFFFFF"
  on-surface: "#14262E"
  border: "#D5E8E3"
  text-secondary: "#5A7077"
  disabled: "#C9D2CF"
  rating: "#F5B301"
  success: "#1B7A51"
  success-soft: "#DDF3E8"
  error: "#CC2A1E"
  error-soft: "#FCE8E6"
  info: "#2563A8"
  info-soft: "#E3EEF9"
  neutral-soft: "#ECEFEE"
```
Typography
Seluruh teks memakai keluarga font Plus Jakarta Sans dengan hirarki yang jelas, angka harga dan metrik menggunakan `tabular-nums`, serta tanpa penggunaan emoji di seluruh antarmuka. Ikon memakai Material Symbols Outlined tebal membulat ukuran `24px`.
```yaml
typography:
  display:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 28px
    fontWeight: 800
    lineHeight: 34px
    letterSpacing: -0.5px
  h1:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 22px
    fontWeight: 700
    lineHeight: 28px
    letterSpacing: -0.25px
  h2:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 18px
    fontWeight: 700
    lineHeight: 24px
    letterSpacing: 0px
  title:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 16px
    fontWeight: 600
    lineHeight: 22px
    letterSpacing: 0px
  body:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 14px
    fontWeight: 400
    lineHeight: 20px
    letterSpacing: 0px
  caption:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 12px
    fontWeight: 500
    lineHeight: 16px
    letterSpacing: 0px
  button:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 16px
    fontWeight: 700
    lineHeight: 20px
    letterSpacing: 0px
  price:
    fontFamily: "Plus Jakarta Sans"
    fontSize: 16px
    fontWeight: 800
    lineHeight: 22px
    letterSpacing: 0px
```
Layout & Spacing
Tata letak mobile-first dirancang untuk frame 360 x 800 (dan responsif hingga `390px`) menggunakan sistem Fluid Grid dengan kelipatan dasar 4px.
Margin layar: `16px` di kiri dan kanan.
Jarak antar bagian: `24px`.
Jarak antar kartu: `12px`.
Area sentuh minimal: `48px x 48px`. Tombol utama dan input memiliki tinggi `52px`.
Bottom navigation melayang: Tinggi `72px` dengan margin `8px` dari tepi, sudut membulat besar, dan tab aktif berada di dalam pil `mint` (`#D9F4EE`).
```yaml
spacing:
  xs: 4px
  sm: 8px
  md: 12px
  base: 16px
  lg: 24px
  xl: 32px
  page-margin: 16px
  section: 24px
  card-gap: 12px
```
Elevation & Depth
Hierarki visual dibentuk melalui bayangan lembut bernuansa kehijauan (`rgba(18, 63, 69, 0.08)` hingga `0.14`) tanpa garis tepi tebal. Kartu dan kolom pencarian mengambang ringan di atas latar `#F4FAF8`. Header berwarna gradient teal (`#17A590` → `#0E8573` → `#123F45`) memiliki lengkungan bawah besar (`32px`) dengan hiasan lingkaran putih transparan 10%, garis kontur tipis, dan siluet atap rumah samar dari logo.
Shapes
Bahasa bentuk membulat lembut dan ramah untuk menghilangkan kesan kaku:
Kartu: `24px` (`card`)
Bottom sheet: `28px` pada sudut atas (`sheet`)
Header bawah melengkung: `32px` (`header`)
Input & foto kartu: `16px` (`input`)
Chip filter: `14px` (`chip`)
Tombol utama & lencana status: Pil penuh (`9999px`)
```yaml
rounded:
  sm: 4px
  DEFAULT: 12px
  chip: 14px
  input: 16px
  card: 24px
  sheet: 28px
  header: 32px
  full: 9999px
```
Motion & Micro-interaction
Gerakan terasa cepat, ringan, dan responsif untuk memberi umpan balik sentuhan yang jelas pada perangkat mobile tanpa memperlambat alur pemesanan.
```yaml
motion:
  state-change:
    duration: 120ms
    delay: 0ms
    timingFunction: ease-out
  surface-enter:
    duration: 240ms
    delay: 0ms
    timingFunction: cubic-bezier(0.2, 0, 0, 1)
  surface-exit:
    duration: 160ms
    delay: 0ms
    timingFunction: cubic-bezier(0.3, 0, 1, 1)
```
Voice & Content Strategy
Nada suara: Ramah, jelas, dan langsung pada tujuan ("Cari jasa apa hari ini?", "Pesan Sekarang", "Penyedia terverifikasi, pembayaran aman lewat escrow").
Bahasa & Kapitalisasi: Seluruhnya dalam Bahasa Indonesia dengan sentence case untuk deskripsi dan title case untuk judul layar/bagian.
Format Angka & Wilayah: Harga selalu ditulis dengan pemisah titik dan spasi setelah `Rp`, misalnya `Rp 75.000`. Jarak memakai koma (`1,2 km`), wilayah memakai format lokal Bengkalis, Riau (`Kec. Bengkalis`, `Kel. Bengkalis Kota`).
Tanpa Emoji: Jangan gunakan emoji di mana pun dalam antarmuka; gunakan ikon Material Symbols Outlined atau lencana status berwarna.
Components
Implementasi UI aplikasi Android menggunakan **Android XML Views** (`app/src/main/res/layout/`, `res/drawable/`, `res/values/themes.xml`, `ViewBinding`, `ConstraintLayout`, `Material Components`, dan `ViewPager2`) yang mengikuti seluruh token warna, font lokal `Plus Jakarta Sans` (`res/font/`), jarak, dan bentuk pada dokumen ini serta gambar desain di `docs/desain/`.
(Referensi awal HTML di `components/` tidak digunakan karena seluruh komponen langsung dibangun sebagai XML Views + drawable/style Android.)
Badge → pil status & lencana angka (`bg_badge_mint_pill`, `bg_badge_info_pill`)
Button → `Widget.SiBantu.Button.Primary`, `Widget.SiBantu.Button.Outlined`, tombol bulat ikon kembali
Card → `MaterialCardView` radius `24dp`, bayangan lembut, tanpa garis tepi tebal
Searchbar → input radius `16dp`, tinggi `52dp`
Typography → `Plus Jakarta Sans` lokal (`res/font/plus_jakarta_sans_*.ttf`)