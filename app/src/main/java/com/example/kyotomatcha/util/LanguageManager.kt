package com.example.kyotomatcha.util

object LanguageManager {

    fun getString(key: String, langCode: String): String {
        return when (langCode) {
            "en" -> englishStrings[key]
            "ms" -> malayStrings[key]
            "ja" -> japaneseStrings[key]
            "ko" -> koreanStrings[key]
            else -> indonesianStrings[key]
        } ?: indonesianStrings[key] ?: key
    }

    fun navBeranda(lang: String) = getString("nav_beranda", lang)
    fun navAbsen(lang: String) = getString("nav_absen", lang)
    fun navPesanan(lang: String) = getString("nav_pesanan", lang)
    fun navInventaris(lang: String) = getString("nav_inventaris", lang)
    fun navProfil(lang: String) = getString("nav_profil", lang)

    private val indonesianStrings = mapOf(
        "nav_beranda" to "Beranda",
        "nav_absen" to "Absen",
        "nav_pesanan" to "Pesanan",
        "nav_inventaris" to "Inventaris",
        "nav_profil" to "Profil",
        "login_title" to "Masuk ke Akun",
        "login_sub" to "Kelola kedai Kyoto-Matcha Anda",
        "register_title" to "Buat Akun Baru",
        "absensi_title" to "Absensi Karyawan",
        "order_title" to "Catat Pesanan",
        "inventory_title" to "Inventaris Stok",
        "expense_title" to "Catatan Pengeluaran",
        "profile_title" to "Profil Pengguna"
    )

    private val englishStrings = mapOf(
        "nav_beranda" to "Home",
        "nav_absen" to "Attendance",
        "nav_pesanan" to "Orders",
        "nav_inventaris" to "Inventory",
        "nav_profil" to "Profile",
        "login_title" to "Sign In",
        "login_sub" to "Manage your Kyoto-Matcha shop",
        "register_title" to "Create Account",
        "absensi_title" to "Employee Attendance",
        "order_title" to "New Order",
        "inventory_title" to "Stock Inventory",
        "expense_title" to "Expense Log",
        "profile_title" to "User Profile"
    )

    private val malayStrings = mapOf(
        "nav_beranda" to "Laman Utama",
        "nav_absen" to "Kehadiran",
        "nav_pesanan" to "Pesanan",
        "nav_inventaris" to "Inventori",
        "nav_profil" to "Profil",
        "login_title" to "Log Masuk",
        "login_sub" to "Urus kedai Kyoto-Matcha anda",
        "register_title" to "Cipta Akaun",
        "absensi_title" to "Kehadiran Pekerja",
        "order_title" to "Catat Pesanan",
        "inventory_title" to "Inventori Stok",
        "expense_title" to "Catatan Perbelanjaan",
        "profile_title" to "Profil Pengguna"
    )

    private val japaneseStrings = mapOf(
        "nav_beranda" to "ホーム",
        "nav_absen" to "勤怠",
        "nav_pesanan" to "注文",
        "nav_inventaris" to "在庫",
        "nav_profil" to "マイページ",
        "login_title" to "ログイン",
        "login_sub" to "Kyoto-Matcha店舗管理",
        "register_title" to "新規登録",
        "absensi_title" to "従業員勤怠管理",
        "order_title" to "新規注文",
        "inventory_title" to "在庫管理",
        "expense_title" to "経費記録",
        "profile_title" to "ユーザープロフィール"
    )

    private val koreanStrings = mapOf(
        "nav_beranda" to "홈",
        "nav_absen" to "근태",
        "nav_pesanan" to "주문",
        "nav_inventaris" to "재고",
        "nav_profil" to "프로필",
        "login_title" to "로그인",
        "login_sub" to "Kyoto-Matcha 매장 관리",
        "register_title" to "회원가입",
        "absensi_title" to "직원 근태 관리",
        "order_title" to "주문 작성",
        "inventory_title" to "재고 관리",
        "expense_title" to "지출 기록",
        "profile_title" to "사용자 프로필"
    )
}
