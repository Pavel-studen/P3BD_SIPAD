package com.example.sipad

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AddToQueue
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sipad.data.remote.dto.UserDto
import kotlin.math.cos
import kotlin.math.sin

private val SipadBlue = Color(0xFF0878DD)
private val SipadDarkBlue = Color(0xFF4B6685)
private val SipadLightBlue = Color(0xFFEAF4FD)
private val SipadGray = Color(0xFF71849A)
private val SipadIsi = Color(0xFF3F4F63)
private val SipadBungaMuda = Color(0xFF9CCBF4)
private val SipadBorder = Color(0xFF83B9EF)
private val SipadGreen = Color(0xFF308242)
private val SipadAmber = Color(0xFFD97706)

private data class RoleItem(
    val key: String,
    val label: String,
    val icon: ImageVector
)

private val daftarRoleDashboard = listOf(
    RoleItem("UIUX", "UI/UX", Icons.Default.Brush),
    RoleItem("BE", "Backend", Icons.Default.Storage),
    RoleItem("FE", "Frontend", Icons.Default.AddToQueue),
    RoleItem("PM", "Project Manager", Icons.Default.Assessment)
)

@Composable
fun DashboardScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
    profilingViewModel: ProfilingViewModel,
    teamViewModel: TeamViewModel,
    currentUser: UserDto?
) {
    val profilingState by profilingViewModel.uiState.collectAsState()
    val teamState by teamViewModel.uiState.collectAsState()
    var showLogoutDialog by remember { mutableStateOf(false) }

    LaunchedEffect(currentUser?.id) {
        if (currentUser != null) {
            profilingViewModel.loadProfiling(currentUser = currentUser)
            teamViewModel.loadMyTeam()
        }
    }

    val myTeamData = teamState.myTeamData
    val hasTeam = myTeamData?.hasTeam == true
    val team = myTeamData?.team
    val members = team?.members.orEmpty()
    val project = team?.project

    val isProfilingDone = profilingState.role1Id != null ||
        currentUser?.hasProfile == true ||
        myTeamData?.finalRole != null
    val isLocked = profilingState.config?.isLocked == true || currentUser?.isLocked == true

    val profilingStatusLabel = when {
        isProfilingDone && isLocked -> "Sudah Diisi (Terkunci)"
        isProfilingDone -> "Sudah Diisi"
        else -> "Belum Diisi"
    }

    val finalRoleLabel = myTeamData?.finalRole?.let {
        StudentLogicUtils.roleDisplayTag(it.code, it.name)
    } ?: "Belum Tersedia"

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Keluar dari SIPAD?") },
            text = { Text("Sesi akun ${currentUser?.email.orEmpty()} akan diakhiri.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout()
                    }
                ) {
                    Text("Keluar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
    ) {

        // HEADER SIPAD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SipadBlue)
                .padding(horizontal = 20.dp, vertical = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "SIPAD",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Sistem Informasi PAD",
                    color = Color.White.copy(alpha = 0.9f),
                    fontSize = 13.sp
                )
            }

            IconButton(
                onClick = {
                    authViewModel.refreshCurrentUser()
                    profilingViewModel.loadProfiling(currentUser = currentUser, force = true)
                    teamViewModel.loadMyTeam(force = true)
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Muat ulang",
                    tint = Color.White
                )
            }

            IconButton(onClick = { showLogoutDialog = true }) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = "Logout",
                    tint = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 24.dp)
        ) {
            val namaMahasiswa = currentUser?.name?.takeIf { it.isNotBlank() } ?: "Mahasiswa"

            // SAPAAN MAHASISWA
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hai! $namaMahasiswa,",
                        color = SipadDarkBlue,
                        fontSize = 23.sp,
                        lineHeight = 29.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Hari ini mau ngapain?",
                        color = SipadGray,
                        fontSize = 15.sp
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                BungaDashboard(modifier = Modifier.size(52.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (teamState.isLoading && !teamState.hasLoaded) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 36.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = SipadBlue)
                }
            } else {
                if (!teamState.errorMessage.isNullOrBlank() && !teamState.hasLoaded) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = teamState.errorMessage.orEmpty(),
                                color = Color(0xFF991B1B),
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = { teamViewModel.loadMyTeam(force = true) },
                                colors = ButtonDefaults.buttonColors(containerColor = SipadBlue)
                            ) {
                                Text("Muat Ulang")
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // KARTU STATUS KELOMPOK
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SipadLightBlue)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (hasTeam && team != null) {
                                "Kelompok ${team.id}"
                            } else {
                                "Belum Ada Kelompok"
                            },
                            color = SipadBlue,
                            fontSize = 21.sp,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = if (hasTeam) {
                                "Selamat! Teman Kelompok PAD kamu udah ada nih!"
                            } else {
                                "Tim PAD kamu belum ada nih, Tunggu ya! :)"
                            },
                            color = SipadDarkBlue,
                            fontSize = 14.sp,
                            lineHeight = 20.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // RINGKASAN PROFILING & FINAL ROLE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SipadBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Status Profiling",
                                fontSize = 11.sp,
                                color = SipadGray,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = profilingStatusLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isProfilingDone) SipadGreen else SipadAmber
                            )
                        }
                    }

                    Card(
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, SipadBorder)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = "Final Role",
                                fontSize = 11.sp,
                                color = SipadGray,
                                fontWeight = FontWeight.Medium
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = finalRoleLabel,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = SipadBlue,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                val timeline = profilingState.settings?.registrationTimeline
                val releaseDate = profilingState.settings?.teamReleaseDate
                if (!timeline.isNullOrBlank() || !releaseDate.isNullOrBlank()) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FBFF)),
                        border = BorderStroke(1.dp, SipadBorder.copy(alpha = 0.7f))
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            if (!timeline.isNullOrBlank()) {
                                Text(
                                    text = timeline,
                                    fontSize = 12.sp,
                                    color = SipadDarkBlue,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                            if (!releaseDate.isNullOrBlank()) {
                                Text(
                                    text = "Rilis Tim: $releaseDate",
                                    fontSize = 12.sp,
                                    color = SipadGray
                                )
                            }
                        }
                    }
                }

                if (hasTeam && project != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF4F9FF)),
                        border = BorderStroke(1.dp, SipadBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Informasi Proyek",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = SipadGray
                            )
                            Text(
                                text = project.name ?: "Proyek PAD Belum Ditentukan",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF181C1F)
                            )
                            val poName = project.ownerDisplayName ?: project.owner?.name ?: "-"
                            Text(
                                text = "PO: $poName",
                                fontSize = 12.sp,
                                color = SipadDarkBlue
                            )
                            Text(
                                text = "Mitra: ${project.associate ?: "Internal / Program Studi"}",
                                fontSize = 12.sp,
                                color = SipadDarkBlue
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // DAFTAR ROLE + ANGGOTA
                daftarRoleDashboard.forEach { role ->
                    val matchedMembers = if (hasTeam) {
                        members.filter { member ->
                            val roleCode = member.finalRole?.code ?: member.finalRole?.name
                            StudentLogicUtils.normalizeRoleCode(roleCode) == role.key
                        }
                    } else {
                        emptyList()
                    }

                    Text(
                        text = role.label,
                        color = SipadDarkBlue,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    if (matchedMembers.isEmpty()) {
                        KartuRoleDashboard(
                            icon = role.icon,
                            nama = null,
                            nim = null,
                            isSelf = false
                        )
                    } else {
                        matchedMembers.forEachIndexed { index, member ->
                            if (index > 0) Spacer(modifier = Modifier.height(8.dp))
                            val isSelf = member.userId != null && member.userId == currentUser?.id
                            KartuRoleDashboard(
                                icon = role.icon,
                                nama = member.name ?: member.email ?: "-",
                                nim = member.nim ?: "-",
                                isSelf = isSelf
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))
                }

                Spacer(modifier = Modifier.height(6.dp))

                // TOMBOL PILIH PERAN
                Button(
                    onClick = { navController.navigate("profil") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SipadBlue,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isLocked) "Lihat Profil & Skillset" else "Pilih Peran",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                if (hasTeam && team != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedButton(
                        onClick = { navController.navigate("detail_kelompok") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, SipadBlue),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = SipadBlue)
                    ) {
                        Text(
                            text = "Detail Kelompok ${team.id}",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun KartuRoleDashboard(
    icon: ImageVector,
    nama: String?,
    nim: String?,
    isSelf: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = SipadLightBlue)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 68.dp)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (nama != null) SipadBlue else SipadBlue.copy(alpha = 0.55f),
                modifier = Modifier.size(34.dp)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = nama ?: "-",
                        color = if (nama != null) SipadIsi else SipadDarkBlue,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (isSelf) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "(Kamu)",
                            color = SipadBlue,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Text(
                    text = "NIM ${nim ?: "-"}",
                    color = SipadGray,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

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
