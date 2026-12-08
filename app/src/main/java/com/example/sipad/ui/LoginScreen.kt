package com.example.sipad.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sipad.BuildConfig
import com.example.sipad.R
import com.example.sipad.data.remote.dto.DevUserDto

private val LoginBiru = Color(0xFF0675DD)
private val LoginJudul = Color(0xFF46608C)
private val LoginTeks = Color(0xFF71849A)
private val DevSandboxBg = Color(0xFFF4F9FF)

private data class DevPreset(
    val email: String,
    val label: String,
    val hint: String,
    val badge: String
)

private val studentDevPresets = listOf(
    DevPreset(
        email = "mhs.uiux1@mail.ugm.ac.id",
        label = "Mahasiswa (Sudah Ada Tim)",
        hint = "Dashboard Tim, Kartu Role, & Pengaduan",
        badge = "Tim PAD"
    ),
    DevPreset(
        email = "mhs.baru@mail.ugm.ac.id",
        label = "Mahasiswa Baru (Belum Ada Tim)",
        hint = "Dashboard Belum Ada Tim, Profil, & Skillset",
        badge = "Fresh"
    ),
    DevPreset(
        email = "mhs.bypass@mail.ugm.ac.id",
        label = "Mahasiswa Bypass (GEMASTIK)",
        hint = "Cabang \"Gabisa ambil role kedua :(\"",
        badge = "Bypass"
    )
)

@Composable
fun LoginScreen(
    onGoogleLoginClick: () -> Unit,
    isLoading: Boolean = false,
    errorMessage: String? = null,
    devUsers: List<DevUserDto> = emptyList(),
    isDevLoading: Boolean = false,
    onLoadDevUsers: () -> Unit = {},
    onDevLoginClick: (String) -> Unit = {}
) {
    var devDrawerOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 30.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.Start,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "SIPAD \u2014 Proyek Aplikasi Dasar SV UGM",
            color = LoginBiru,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Selamat Datang!",
            color = LoginJudul,
            fontSize = 40.sp,
            lineHeight = 46.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Platform ini memfasilitasi pembentukan kelompok mahasiswa KRS PAD " +
                    "dengan skill-based matching serta kotak pengaduan tim yang transparan.",
            color = LoginTeks,
            fontSize = 16.sp,
            lineHeight = 25.sp
        )

        Spacer(modifier = Modifier.height(28.dp))

        OutlinedButton(
            onClick = onGoogleLoginClick,
            enabled = !isLoading && !isDevLoading,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(
                1.dp,
                if (isLoading) LoginBiru.copy(alpha = 0.3f) else LoginBiru
            ),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = LoginJudul
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    strokeWidth = 2.dp,
                    color = LoginBiru
                )
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(R.drawable.ic_google_g),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )

                    Spacer(modifier = Modifier.width(14.dp))

                    Text(
                        text = "Continue with Google",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Medium,
                        color = LoginJudul
                    )
                }
            }
        }

        if (!errorMessage.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = errorMessage,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp
            )
        }

        if (BuildConfig.DEBUG) {
            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier
                    .clickable {
                        devDrawerOpen = !devDrawerOpen
                        if (devDrawerOpen && devUsers.isEmpty()) {
                            onLoadDevUsers()
                        }
                    }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Mode Uji Lokal (Dev Sandbox)",
                    color = LoginBiru,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = if (devDrawerOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = LoginBiru,
                    modifier = Modifier.size(18.dp)
                )
            }

            if (devDrawerOpen) {
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = DevSandboxBg),
                    border = BorderStroke(1.dp, Color(0xFF83B9EF))
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Simulasi Akun Mahasiswa (SIPAD_FE)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = LoginJudul
                        )

                        if (isDevLoading) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = LoginBiru
                                )
                                Text("Masuk ke akun uji...", fontSize = 12.sp, color = LoginTeks)
                            }
                        }

                        studentDevPresets.forEach { preset ->
                            DevAccountCard(
                                title = preset.label,
                                subtitle = preset.hint,
                                badge = preset.badge,
                                enabled = !isDevLoading && !isLoading,
                                onClick = { onDevLoginClick(preset.email) }
                            )
                        }

                        val extraStudents = devUsers.filter { user ->
                            studentDevPresets.none { it.email.equals(user.email, ignoreCase = true) }
                        }.take(5)

                        if (extraStudents.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Mahasiswa Lain di Database Lokal:",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = LoginTeks
                            )
                            extraStudents.forEach { student ->
                                DevAccountCard(
                                    title = student.name ?: student.email,
                                    subtitle = student.email,
                                    badge = "Student",
                                    enabled = !isDevLoading && !isLoading,
                                    onClick = { onDevLoginClick(student.email) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DevAccountCard(
    title: String,
    subtitle: String,
    badge: String,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFF83B9EF))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = LoginJudul
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = LoginTeks
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = badge,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF045DDA),
                modifier = Modifier
                    .background(Color(0xFFC0DDF9), RoundedCornerShape(4.dp))
                    .padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
    }
}
