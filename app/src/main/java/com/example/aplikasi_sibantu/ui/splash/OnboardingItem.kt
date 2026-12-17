package com.example.aplikasi_sibantu.ui.splash

import androidx.annotation.DrawableRes

data class OnboardingItem(
    val titleDark: String,
    val titlePrimary: String,
    val description: String,
    @param:DrawableRes val illustrationRes: Int,
)
