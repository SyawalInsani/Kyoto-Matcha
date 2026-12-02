package com.example.kyotomatcha.data.repository

import com.example.kyotomatcha.R
import com.example.kyotomatcha.data.model.OnboardingPage

class OnboardingRepository {
    fun getPages(): List<OnboardingPage> {
        return listOf(
            OnboardingPage(
                step = "01 / 03",
                title = "Absensi per lokasi",
                description = "Catat kehadiran di Kyoto-Matcha dengan verifikasi lokasi.",
                imageRes = R.drawable.slide1
            ),
            OnboardingPage(
                step = "02 / 03",
                title = "Catat pesanan & pembayaran QRIS",
                description = "Catat sekitar 30 pesanan per hari dan pembayaran QRIS dalam satu aplikasi.",
                imageRes = R.drawable.slide2
            ),
            OnboardingPage(
                step = "03 / 03",
                title = "Pantau stok & laporan",
                description = "Pantau persediaan bahan dan laporan harian untuk satu cabang dan tiga karyawan.",
                imageRes = R.drawable.slide3
            )
        )
    }
}
