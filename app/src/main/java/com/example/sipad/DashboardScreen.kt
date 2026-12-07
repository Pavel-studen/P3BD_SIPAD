package com.example.sipad

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sipad.data.remote.dto.UserDto
import kotlinx.coroutines.flow.first
import kotlin.math.cos
import kotlin.math.sin

private val SipadBlue = Color(0xFF0878DD)
private val SipadDarkBlue = Color(0xFF4B6685)
private val SipadLightBlue = Color(0xFFEAF4FD)
private val SipadGray = Color(0xFF71849A)
private val SipadIsi = Color(0xFF3F4F63)
private val SipadBungaMuda = Color(0xFF9CCBF4)

private data class RoleItem(
    val key: String,
    val label: String,
    val icon: ImageVector
)

// Urutan role seperti pada desain dashboard.
private val daftarRoleDashboard = listOf(
    RoleItem("UIUX", "UI/UX", Icons.Default.Brush),
    RoleItem("BE", "Backend", Icons.Default.Storage),
    RoleItem("FE", "Frontend", Icons.Default.AddToQueue),
    RoleItem("PM", "Project Manager", Icons.Default.Assessment)
)

/** Menyeragamkan nama role (PM, Project Manager, UI/UX Designer, dst.). */
private fun kunciRole(role: String): String {
    val r = role.trim().lowercase()
    return when {
        r == "pm" || "project" in r || "manager" in r -> "PM"
        "ui" in r || "ux" in r -> "UIUX"
        r == "fe" || "front" in r -> "FE"
        r == "be" || "back" in r -> "BE"
        else -> r.uppercase()
    }
}

@Composable
fun DashboardScreen(
    navController: NavController,
    mahasiswaViewModel: MahasiswaViewModel,
    currentUser: UserDto?,
    teamViewModel: TeamViewModel? = null
) {
    // Mengambil NIM dari profil pengguna Laravel.
    val nimMahasiswa = currentUser?.studentProfile?.nim.orEmpty()

    // Mengamati data mahasiswa dari database Room.
    val mahasiswaFlow = remember(mahasiswaViewModel, nimMahasiswa) {
        mahasiswaViewModel.getMahasiswaByNim(nimMahasiswa)
    }

    val mahasiswa by mahasiswaFlow.collectAsState(initial = null)

    // Membuat data Room jika mahasiswa belum tersedia.
    LaunchedEffect(nimMahasiswa, currentUser?.name) {
        if (nimMahasiswa.isBlank()) {
            return@LaunchedEffect
        }

        val dataAwal = mahasiswaViewModel
            .getMahasiswaByNim(nimMahasiswa)
            .first()

        if (dataAwal == null) {
            mahasiswaViewModel.insertMahasiswa(
                MahasiswaEntity(
                    nim = nimMahasiswa,
                    nama = currentUser?.name ?: "Mahasiswa"
                )
            )
        }
    }

    // Sudah submit = profiling peran DAN skillset sudah tersimpan.
    val sudahSubmit = mahasiswa?.let {
        it.hasSubmitted ||
                (it.roleUtama.isNotBlank() && it.skillset.isNotBlank())
    } ?: false

    // Data tim dari server (hanya dimuat jika sudah submit).
    val teamState = teamViewModel?.uiState?.collectAsState()?.value

    LaunchedEffect(sudahSubmit) {
        if (sudahSubmit) {
            teamViewModel?.loadMyTeam()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER SIPAD
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(SipadBlue)
                .padding(
                    horizontal = 22.dp,
                    vertical = 20.dp
                )
        ) {
            Text(
                text = "SIPAD",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal
            )

            Text(
                text = "Sistem Informasi PAD",
                color = Color.White,
                fontSize = 14.sp
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 22.dp,
                    vertical = 30.dp
                )
        ) {

            if (nimMahasiswa.isBlank()) {

                Text(
                    text = "Profil mahasiswa belum tersedia.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 15.sp
                )

            } else if (mahasiswa == null) {

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 48.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(
                        color = SipadBlue
                    )
                }

            } else {

                val data = mahasiswa!!
                val namaMahasiswa =
                    currentUser?.name ?: data.nama

                // SAPAAN MAHASISWA
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "Hai! $namaMahasiswa,",
                            color = SipadDarkBlue,
                            fontSize = 24.sp,
                            lineHeight = 30.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = "Hari ini mau ngapain?",
                            color = SipadGray,
                            fontSize = 16.sp
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    BungaDashboard(modifier = Modifier.size(56.dp))
                }

                Spacer(modifier = Modifier.height(28.dp))

                // KARTU STATUS KELOMPOK
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = SipadLightBlue
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                horizontal = 20.dp,
                                vertical = 25.dp
                            ),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (sudahSubmit) {
                                "Kelompok 5"
                            } else {
                                "Yuk, Pilih Peran!"
                            },
                            color = SipadBlue,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = if (sudahSubmit) {
                                "Selamat! Teman Kelompok PAD kamu udah ada nih!"
                            } else {
                                "Lengkapi profil, pilih role, dan isi skillset supaya Teman Kelompok PAD kamu muncul di sini."
                            },
                            color = SipadGray,
                            fontSize = 16.sp,
                            lineHeight = 24.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(28.dp))

                // DAFTAR ROLE + ANGGOTA
                daftarRoleDashboard.forEach { role ->

                    val anggota: List<Pair<String, String>> = when {
                        !sudahSubmit -> emptyList()

                        teamState?.team != null ->
                            teamState.team.members
                                .filter { kunciRole(it.officialRole) == role.key }
                                .map { it.name to it.nim }

                        // Data tim belum tersedia: tampilkan diri sendiri di role pilihannya.
                        kunciRole(data.roleUtama) == role.key ->
                            listOf(namaMahasiswa to nimMahasiswa)

                        else -> emptyList()
                    }

                    Text(
                        text = role.label,
                        color = SipadDarkBlue,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (anggota.isEmpty()) {
                        KartuRoleDashboard(icon = role.icon, nama = null, nim = null)
                    } else {
                        anggota.forEachIndexed { index, (nama, nim) ->
                            if (index > 0) Spacer(modifier = Modifier.height(10.dp))
                            KartuRoleDashboard(icon = role.icon, nama = nama, nim = nim)
                        }
                    }

                    Spacer(modifier = Modifier.height(18.dp))
                }

                Spacer(modifier = Modifier.height(6.dp))

                // TOMBOL PILIH PERAN
                Button(
                    onClick = {
                        navController.navigate("profil")
                    },
                    enabled = !data.hasSubmitted,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SipadBlue,
                        contentColor = Color.White,
                        disabledContainerColor = Color(0xFFB9CDE0)
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = if (data.hasSubmitted) {
                            "Pilihan Sudah Dikirim"
                        } else {
                            "Pilih Peran"
                        },
                        fontSize = 22.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

/** Kartu satu anggota pada sebuah role. Nama & NIM kosong jika belum ada. */
@Composable
private fun KartuRoleDashboard(
    icon: ImageVector,
    nama: String?,
    nim: String?
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = SipadLightBlue
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 76.dp)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = SipadBlue,
                modifier = Modifier.size(40.dp)
            )

            Spacer(modifier = Modifier.width(18.dp))

            if (nama != null && nim != null) {
                Column {
                    Text(
                        text = nama,
                        color = SipadIsi,
                        fontSize = 17.sp
                    )

                    Text(
                        text = "NIM $nim",
                        color = SipadGray,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

/** Bunga dekoratif di samping sapaan (digambar dengan Canvas). */
@Composable
private fun BungaDashboard(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension

        for (i in 0 until 5) {
            val ang = Math.toRadians(i * 72.0 - 90.0)
            drawCircle(
                color = SipadBungaMuda,
                radius = r * 0.22f,
                center = Offset(
                    c.x + (cos(ang) * r * 0.27f).toFloat(),
                    c.y + (sin(ang) * r * 0.27f).toFloat()
                )
            )
        }

        drawCircle(color = SipadBungaMuda, radius = r * 0.28f, center = c)
        drawCircle(color = SipadBlue, radius = r * 0.16f, center = c)
    }
}