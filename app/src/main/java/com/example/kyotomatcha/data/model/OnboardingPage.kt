package com.example.kyotomatcha.data.model

import androidx.annotation.DrawableRes

data class OnboardingPage(
    val step: String,
    val title: String,
    val description: String,
    @DrawableRes val imageRes: Int
)
