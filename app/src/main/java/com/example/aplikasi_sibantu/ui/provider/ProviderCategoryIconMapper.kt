package com.example.aplikasi_sibantu.ui.provider

import androidx.annotation.DrawableRes
import com.example.aplikasi_sibantu.R
import java.util.Locale

data class ProviderCategoryIconStyle(
    @param:DrawableRes val iconRes: Int,
    @param:DrawableRes val backgroundRes: Int,
)

/**
 * Pemetaan ikon & latar lingkaran kategori sesuai docs/desain/22_pilih_kategori.png
 * untuk layar Pilih Kategori (22) dan kartu kategori terpilih pada Tambah Layanan (23).
 * Memetakan berdasarkan kode ikon/slug atau nama kategori dari API, dengan fallback default netral.
 */
object ProviderCategoryIconMapper {

    fun styleFor(categoryName: String?, iconSlug: String? = null): ProviderCategoryIconStyle {
        val slug = iconSlug.orEmpty().trim().lowercase(Locale.ROOT)
        val name = categoryName.orEmpty().trim().lowercase(Locale.ROOT)
        val key = "$slug $name"

        return when {
            key.contains("servis_ac") || key.contains("servis-ac") ||
                key.contains("ac_unit") || name.contains("servis ac") ||
                name == "ac" || name.contains(" ac") ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_servis_ac,
                    backgroundRes = R.drawable.bg_cat_servis_ac,
                )

            key.contains("teknisi") || key.contains("handyman") ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_teknisi,
                    backgroundRes = R.drawable.bg_cat_teknisi,
                )

            key.contains("jasa_ketik") || key.contains("jasa-ketik") ||
                key.contains("ketik") || key.contains("typing") ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_jasa_ketik,
                    backgroundRes = R.drawable.bg_cat_jasa_ketik,
                )

            key.contains("perbaikan_rumah") || key.contains("perbaikan-rumah") ||
                key.contains("perbaikan") || key.contains("bangunan") ||
                key.contains("construction") ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_perbaikan_rumah,
                    backgroundRes = R.drawable.bg_cat_perbaikan_rumah,
                )

            key.contains("rumah_tangga") || key.contains("rumah-tangga") ||
                key.contains("rumah tangga") || key.contains("household") ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_rumah_tangga,
                    backgroundRes = R.drawable.bg_cat_rumah_tangga,
                )

            else ->
                ProviderCategoryIconStyle(
                    iconRes = R.drawable.ic_cat_default,
                    backgroundRes = R.drawable.bg_cat_default,
                )
        }
    }
}
