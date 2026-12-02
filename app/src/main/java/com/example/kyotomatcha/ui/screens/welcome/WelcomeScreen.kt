package com.example.kyotomatcha.ui.screens.welcome

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kyotomatcha.R
import com.example.kyotomatcha.data.local.SessionManager
import com.example.kyotomatcha.ui.components.OmochaLogo
import com.example.kyotomatcha.ui.theme.BackgroundCream
import com.example.kyotomatcha.ui.theme.CardBackground
import com.example.kyotomatcha.ui.theme.MatchaGreen
import com.example.kyotomatcha.ui.theme.PrimaryDarkGreen
import com.example.kyotomatcha.ui.theme.White

data class LanguageConfig(
    val code: String,
    val flag: String,
    val name: String,
    val subtitle: String,
    val tagline: String,
    val cardTitle: String,
    val cardDesc: String,
    val btnCreate: String,
    val btnLogin: String
)

val availableLanguages = listOf(
    LanguageConfig(
        code = "id",
        flag = "🇮🇩",
        name = "Indonesia",
        subtitle = "Kyoto-Matcha POS",
        tagline = "Bantu Majukan Kedai Matcha",
        cardTitle = "Kyoto-Matcha POS & Operasional",
        cardDesc = "Absensi, Pesanan QRIS, & Stok Terpusat",
        btnCreate = "Buat Akun",
        btnLogin = "Masuk"
    ),
    LanguageConfig(
        code = "en",
        flag = "🇬🇧",
        name = "English",
        subtitle = "Kyoto-Matcha POS",
        tagline = "Empowering Your Matcha Shop",
        cardTitle = "Kyoto-Matcha POS & Operations",
        cardDesc = "Attendance, QRIS Orders, & Centralized Stock",
        btnCreate = "Create Account",
        btnLogin = "Log In"
    ),
    LanguageConfig(
        code = "ms",
        flag = "🇲🇾",
        name = "Malaysia",
        subtitle = "Kyoto-Matcha POS",
        tagline = "Membantu Memajukan Kedai Matcha",
        cardTitle = "Kyoto-Matcha POS & Operasi",
        cardDesc = "Kehadiran, Pesanan QRIS, & Stok Terpusat",
        btnCreate = "Cipta Akaun",
        btnLogin = "Log Masuk"
    ),
    LanguageConfig(
        code = "ja",
        flag = "🇯🇵",
        name = "日本語 (Japan)",
        subtitle = "Kyoto-Matcha POS",
        tagline = "抹茶ショップの発展をサポート",
        cardTitle = "Kyoto-Matcha POS & 運営",
        cardDesc = "勤怠管理・QRIS注文・在庫一元管理",
        btnCreate = "アカウント作成",
        btnLogin = "ログイン"
    ),
    LanguageConfig(
        code = "ko",
        flag = "🇰🇷",
        name = "한국어 (South Korea)",
        subtitle = "Kyoto-Matcha POS",
        tagline = "말차 매장 성장을 지원합니다",
        cardTitle = "Kyoto-Matcha POS & 운영",
        cardDesc = "근태 관리, QRIS 주문, 재고 통합 관리",
        btnCreate = "계정 만들기",
        btnLogin = "로그인"
    )
)

@Composable
fun WelcomeScreen(
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit,
    viewModel: WelcomeViewModel = viewModel()
) {
    val context = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    var selectedLangCode by remember { mutableStateOf(sessionManager.getSelectedLanguage()) }
    var showLanguageDialog by remember { mutableStateOf(false) }

    val currentLang = availableLanguages.find { it.code == selectedLangCode } ?: availableLanguages.first()

    // Gradasi vertikal khas Kyoto Matcha pekat ke krem elegant
    val vibrantMatchaCreamGradient = Brush.verticalGradient(
        colors = listOf(
            PrimaryDarkGreen,
            MatchaGreen,
            BackgroundCream,
            BackgroundCream
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(vibrantMatchaCreamGradient)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top Bar with Logo & Language indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OmochaLogo(size = 32.dp)
                    Text(
                        text = "Kyoto-Matcha",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }

                // Interactive Language Indicator Button
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { showLanguageDialog = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(text = currentLang.flag, fontSize = 20.sp)
                    }
                }
            }

            // Header Title
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                Text(
                    text = currentLang.subtitle,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = White,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = currentLang.tagline,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = BackgroundCream.copy(alpha = 0.9f),
                    textAlign = TextAlign.Center
                )
            }

            // Center Illustration Container with welcome.png
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp),
                shape = RoundedCornerShape(28.dp),
                color = White,
                shadowElevation = 6.dp
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.welcome),
                        contentDescription = currentLang.cardTitle,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            // Bottom Buttons: Buat Akun & Masuk
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = onCreateAccount,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryDarkGreen)
                ) {
                    Text(
                        text = currentLang.btnCreate,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = White
                    )
                }

                OutlinedButton(
                    onClick = onLogin,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(26.dp),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, PrimaryDarkGreen),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryDarkGreen)
                ) {
                    Text(
                        text = currentLang.btnLogin,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkGreen
                    )
                }
            }
        }

        // Language Selection Dialog
        if (showLanguageDialog) {
            AlertDialog(
                onDismissRequest = { showLanguageDialog = false },
                title = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Pilih Bahasa / Language",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryDarkGreen
                        )
                        IconButton(onClick = { showLanguageDialog = false }) {
                            Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = PrimaryDarkGreen)
                        }
                    }
                },
                text = {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        availableLanguages.forEach { lang ->
                            val isSelected = lang.code == currentLang.code
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isSelected) PrimaryDarkGreen else CardBackground,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selectedLangCode = lang.code
                                        sessionManager.setSelectedLanguage(lang.code)
                                        showLanguageDialog = false
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(text = lang.flag, fontSize = 22.sp)
                                        Text(
                                            text = lang.name,
                                            fontSize = 14.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) White else PrimaryDarkGreen
                                        )
                                    }

                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Filled.Check,
                                            contentDescription = null,
                                            tint = White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {},
                containerColor = White
            )
        }
    }
}
