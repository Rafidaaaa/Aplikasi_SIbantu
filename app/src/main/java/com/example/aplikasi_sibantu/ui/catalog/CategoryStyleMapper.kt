package com.example.aplikasi_sibantu.ui.catalog

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.example.aplikasi_sibantu.R
import java.util.Locale

data class CategoryVisualStyle(
    @param:DrawableRes val iconRes: Int,
    @param:ColorRes val backgroundColorRes: Int,
)

object CategoryStyleMapper {

    fun styleFor(categoryName: String?): CategoryVisualStyle {
        val normalized = categoryName.orEmpty().trim().lowercase(Locale.ROOT)
        return when {
            normalized.contains("ac") ->
                CategoryVisualStyle(R.drawable.ic_cat_ac, R.color.sibantu_mint)
            normalized.contains("teknisi") ->
                CategoryVisualStyle(R.drawable.ic_cat_technician, R.color.sibantu_sun)
            normalized.contains("ketik") ->
                CategoryVisualStyle(R.drawable.ic_cat_typing, R.color.sibantu_accent_soft)
            normalized.contains("bangunan") || normalized.contains("perbaikan") ->
                CategoryVisualStyle(R.drawable.ic_cat_home_repair, R.color.sibantu_sky)
            normalized.contains("laundry") ->
                CategoryVisualStyle(R.drawable.ic_cat_laundry, R.color.sibantu_sky)
            normalized.contains("kebersihan") || normalized.contains("bersih") ->
                CategoryVisualStyle(R.drawable.ic_cat_cleaning, R.color.sibantu_mint)
            normalized.contains("rumah tangga") ->
                CategoryVisualStyle(R.drawable.ic_cat_household, R.color.sibantu_sun)
            else ->
                CategoryVisualStyle(R.drawable.ic_cat_other, R.color.sibantu_accent_soft)
        }
    }
}
