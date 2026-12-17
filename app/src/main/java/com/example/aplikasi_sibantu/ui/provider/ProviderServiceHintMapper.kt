package com.example.aplikasi_sibantu.ui.provider

import java.util.Locale

data class ServiceFieldHints(
    val nameHint: String,
    val descriptionHint: String,
    val priceHint: String,
    val unitHint: String,
)

/**
 * Hint (placeholder bayangan) kolom formulir Tambah/Ubah Layanan sesuai kategori terpilih di API.
 * Hanya berupa petunjuk pengetikan, tidak pernah terisi sebagai teks tetap.
 */
object ProviderServiceHintMapper {

    fun hintsFor(categoryName: String?): ServiceFieldHints {
        val name = categoryName.orEmpty().trim().lowercase(Locale.ROOT)
        return when {
            name.contains("servis ac") || name == "ac" || name.contains(" ac") -> ServiceFieldHints(
                nameHint = "Contoh: Cuci AC 1 PK",
                descriptionHint = "Contoh: Pembersihan unit indoor, outdoor, filter udara, dan cek saluran pembuangan",
                priceHint = "75.000",
                unitHint = "unit",
            )
            name.contains("teknisi") -> ServiceFieldHints(
                nameHint = "Contoh: Perbaikan Mesin Cuci 2 Tabung",
                descriptionHint = "Contoh: Pengecekan dinamo, ganti komponen rusak, dan uji fungsi di lokasi",
                priceHint = "100.000",
                unitHint = "unit",
            )
            name.contains("ketik") -> ServiceFieldHints(
                nameHint = "Contoh: Ketik dokumen skripsi",
                descriptionHint = "Contoh: Pengetikan dokumen, perapian margin, daftar isi otomatis, dan format rapi",
                priceHint = "5.000",
                unitHint = "halaman",
            )
            name.contains("perbaikan") || name.contains("bangunan") -> ServiceFieldHints(
                nameHint = "Contoh: Perbaikan Keran Air Bocor",
                descriptionHint = "Contoh: Bongkar pasang keran, ganti seal, dan uji kebocoran saluran air",
                priceHint = "85.000",
                unitHint = "titik",
            )
            name.contains("rumah tangga") -> ServiceFieldHints(
                nameHint = "Contoh: Setrika Pakaian Panggilan",
                descriptionHint = "Contoh: Setrika rapi dan lipat pakaian langsung di rumah pelanggan",
                priceHint = "50.000",
                unitHint = "jam",
            )
            name.contains("laundry") -> ServiceFieldHints(
                nameHint = "Contoh: Cuci Setrika Reguler",
                descriptionHint = "Contoh: Cuci bersih, pengeringan, setrika wangi, dan lipat rapi siap pakai",
                priceHint = "8.000",
                unitHint = "kg",
            )
            name.contains("kebersihan") || name.contains("bersih") -> ServiceFieldHints(
                nameHint = "Contoh: Bersih-Bersih Rumah Harian",
                descriptionHint = "Contoh: Sapu, pel lantai, lap kaca, serta perapian ruang tamu dan kamar",
                priceHint = "75.000",
                unitHint = "sesi",
            )
            else -> ServiceFieldHints(
                nameHint = "Contoh: Nama layanan yang ditawarkan",
                descriptionHint = "Contoh: Jelaskan ruang lingkup pekerjaan dan hasil yang diterima pelanggan",
                priceHint = "50.000",
                unitHint = "layanan",
            )
        }
    }
}
