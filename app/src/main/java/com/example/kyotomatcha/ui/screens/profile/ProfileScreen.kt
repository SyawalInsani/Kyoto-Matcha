package com.example.kyotomatcha.ui.screens.profile

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DateRange
import com.example.kyotomatcha.data.local.SessionManager
import com.example.kyotomatcha.ui.screens.welcome.availableLanguages
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.kyotomatcha.ui.components.BottomNavItem
import com.example.kyotomatcha.ui.components.OmochaLogo
import com.example.kyotomatcha.ui.theme.BackgroundCream
import com.example.kyotomatcha.ui.theme.CardBackground
import com.example.kyotomatcha.ui.theme.PrimaryDarkGreen
import com.example.kyotomatcha.ui.theme.TextMuted
import com.example.kyotomatcha.ui.theme.White

@Composable
fun ProfileScreen(
    onNavigateHome: () -> Unit,
    onNavigateToAbsen: () -> Unit,
    onNavigateToOrder: () -> Unit,
    onNavigateToEditProfile: () -> Unit,
    onNavigateToChangePassword: () -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateToPrivacy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToLeave: () -> Unit,
    onNavigateToApprovals: () -> Unit,
    onLogout: () -> Unit,
    onInventoryClick: () -> Unit,
    viewModel: ProfileViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    var selectedLangCode by remember { mutableStateOf(sessionManager.getSelectedLanguage()) }
    var showLanguageDialog by remember { mutableStateOf(false) }
    val currentLang = availableLanguages.find { it.code == selectedLangCode } ?: availableLanguages.first()

    val name by viewModel.name.collectAsState()
    val email by viewModel.email.collectAsState()
    val role by viewModel.role.collectAsState()
    val profileImageUri by viewModel.profileImageUri.collectAsState()
    LaunchedEffect(Unit) { viewModel.refresh() }
    val scrollState = rememberScrollState()
    var showLogoutDialog by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    var reportText by remember { mutableStateOf("") }
    var reportStatus by remember { mutableStateOf("") }
    var reportOk by remember { mutableStateOf(false) }
    var reportSending by remember { mutableStateOf(false) }

    Scaffold(
        bottomBar = {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                color = White,
                shadowElevation = 12.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomNavItem(label = "Beranda", icon = Icons.Filled.Home, selected = false, onClick = onNavigateHome)
                    BottomNavItem(label = "Absen", icon = Icons.Filled.DateRange, selected = false, onClick = onNavigateToAbsen)
                    BottomNavItem(label = "Pesanan", icon = Icons.Filled.ShoppingBag, selected = false, onClick = onNavigateToOrder)
                    BottomNavItem(label = "Inventaris", icon = Icons.Filled.Inventory2, selected = false, onClick = onInventoryClick)
                    BottomNavItem(label = "Profil", icon = Icons.Filled.Person, selected = true)
                }
            }
        },
        containerColor = BackgroundCream
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.Start
        ) {
            // Top App Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OmochaLogo(size = 32.dp)
                    Text(
                        text = "Profil",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryDarkGreen
                    )
                }

                IconButton(onClick = { onNavigateToEditProfile() }) {
                    Icon(
                        imageVector = Icons.Filled.Settings,
                        contentDescription = "Pengaturan",
                        modifier = Modifier.size(20.dp),
                        tint = PrimaryDarkGreen
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // User Info Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = White,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        UserAvatarView(
                            profileImageUri = profileImageUri,
                            size = 64.dp,
                            onClick = { onNavigateToEditProfile() }
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = name,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryDarkGreen
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = email,
                                fontSize = 12.sp,
                                color = TextMuted
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFE6F4EA)
                            ) {
                                Text(
                                    text = role,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Color(0xFF137333)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = Color(0xFFF0EFEA))
                    Spacer(modifier = Modifier.height(16.dp))

                    ProfileInfoRow(label = "ID karyawan", value = com.example.kyotomatcha.data.local.SessionManager(androidx.compose.ui.platform.LocalContext.current).getEmployeeCode())
                    Spacer(modifier = Modifier.height(10.dp))
                    ProfileInfoRow(label = "Cabang", value = "Kyoto-Matcha")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Menu Options Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = White,
                shadowElevation = 1.dp
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 8.dp)
                ) {
                    // Izin tidak hadir: kasir/karyawan mengajukan, pemilik menyetujui.
                    if (role.equals("Pemilik", ignoreCase = true)) {
                        ProfileMenuRow(title = "Persetujuan izin & pendaftar", onClick = onNavigateToApprovals)
                    } else {
                        ProfileMenuRow(title = "Ajukan izin tidak hadir", onClick = onNavigateToLeave)
                    }
                    ProfileMenuRow(title = "Ubah profil", onClick = onNavigateToEditProfile)
                    ProfileMenuRow(title = "Bahasa / Language (${currentLang.flag} ${currentLang.name})", onClick = { showLanguageDialog = true })
                    ProfileMenuRow(title = "Ubah kata sandi", onClick = onNavigateToChangePassword)
                    ProfileMenuRow(title = "Pengaturan notifikasi", onClick = onNavigateToNotifications)
                    ProfileMenuRow(title = "Laporkan masalah", onClick = { reportOk = false; reportStatus = ""; showReportDialog = true })
                    ProfileMenuRow(title = "Tentang Aplikasi", onClick = onNavigateToAbout)
                    ProfileMenuRow(title = "Kebijakan Privasi", onClick = onNavigateToPrivacy)
                    ProfileMenuRow(title = "Syarat & Ketentuan", onClick = onNavigateToTerms)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Logout Button
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showLogoutDialog = true },
                shape = RoundedCornerShape(20.dp),
                color = White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFE2DDD0))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Logout,
                        contentDescription = "Keluar",
                        modifier = Modifier.size(18.dp),
                        tint = Color(0xFFC53030)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Keluar",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFC53030)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Kyoto-Matcha • Versi 1.0.0",
                    fontSize = 12.sp,
                    color = TextMuted
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }

        // Laporkan masalah
        if (showReportDialog) {
            AlertDialog(
                onDismissRequest = { if (!reportSending) showReportDialog = false },
                title = { Text(text = "Laporkan masalah", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen) },
                text = {
                    Column {
                        Text(
                            text = "Ceritakan apa yang terjadi: di layar mana dan apa yang Anda tekan.",
                            fontSize = 13.sp,
                            color = TextMuted
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = reportText,
                            onValueChange = { reportText = it.take(1000); reportStatus = "" },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (reportStatus.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = reportStatus,
                                fontSize = 12.sp,
                                color = if (reportOk) Color(0xFF137333) else Color(0xFFC53030)
                            )
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !reportSending && !reportOk,
                        onClick = {
                            reportSending = true
                            viewModel.sendReport(reportText) { ok, msg ->
                                reportSending = false
                                reportOk = ok
                                reportStatus = msg
                                if (ok) reportText = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryDarkGreen)
                    ) {
                        Text(text = if (reportSending) "Mengirim..." else "Kirim", color = White)
                    }
                },
                dismissButton = {
                    OutlinedButton(onClick = { showReportDialog = false }) {
                        Text(text = if (reportOk) "Tutup" else "Batal", color = PrimaryDarkGreen)
                    }
                }
            )
        }

        // Logout Confirmation Dialog
        if (showLogoutDialog) {
            AlertDialog(
                onDismissRequest = { showLogoutDialog = false },
                title = {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFFDE8E8),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.Logout,
                                    contentDescription = "Keluar",
                                    modifier = Modifier.size(16.dp),
                                    tint = Color(0xFFC53030)
                                )
                            }
                        }
                        Text(text = "Yakin ingin keluar?", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryDarkGreen)
                    }
                },
                text = {
                    Text(
                        text = "Anda perlu masuk kembali untuk mengakses akun Kyoto-Matcha.",
                        fontSize = 13.sp,
                        color = TextMuted
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            showLogoutDialog = false
                            viewModel.logout()
                            onLogout()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFC53030)),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = "Keluar", color = White)
                    }
                },
                dismissButton = {
                    OutlinedButton(
                        onClick = { showLogoutDialog = false },
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(text = "Batal", color = PrimaryDarkGreen)
                    }
                },
                containerColor = White
            )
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

@Composable
fun ProfileInfoRow(label: String, value: String, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = TextMuted)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryDarkGreen)
    }
}

@Composable
fun ProfileMenuRow(title: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.Medium, color = PrimaryDarkGreen)
        Text(text = "›", fontSize = 18.sp, color = TextMuted)
    }
}
