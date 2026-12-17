package com.example.aplikasi_sibantu.ui.home

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes

data class CategoryItem(
    val id: Long,
    val name: String,
    val description: String? = null,
    @param:DrawableRes val iconRes: Int,
    @param:ColorRes val backgroundColorRes: Int,
)
