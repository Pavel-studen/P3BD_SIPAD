package com.example.sipad

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import kotlin.math.cos
import kotlin.math.sin
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.sipad.ui.theme.SIPADTheme

// Warna mengikuti desain "Hasil Role & Tim".
private val HasilBiru = Color(0xFF0675DD)
private val HasilTeks = Color(0xFF46608C)
private val HasilBungaMuda = Color(0xFFA5CFFA)
private val HasilBungaTua = Color(0xFF0657D6)

/** Memilih kartu role berdasarkan Role Utama (pilihan 1). */
@DrawableRes
private fun kartuRole(roleUtama: String): Int {
    val r = roleUtama.trim().lowercase()
    return when {
        r == "pm" || "project" in r || "manager" in r -> R.drawable.kartu_pm
        "ui" in r || "ux" in r -> R.drawable.kartu_ui_ux
        r == "fe" || "front" in r -> R.drawable.kartu_fe
        r == "be" || "back" in r -> R.drawable.kartu_be
        else -> R.drawable.kartu_misteri
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HasilTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Hasil Role & Tim",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Normal
            )
        },
        navigationIcon = {
            IconButton(onClick = onBackClick) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Color.White
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = HasilBiru)
    )
}

/** Bunga dekoratif di bagian atas (digambar dengan Canvas). */
@Composable
private fun BungaDekorasi(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension

        // 5 kelopak luar (biru muda)
        for (i in 0 until 5) {
            val ang = Math.toRadians(i * 72.0 - 90.0)
            drawCircle(
                color = HasilBungaMuda,
                radius = r * 0.24f,
                center = Offset(
                    c.x + (cos(ang) * r * 0.26f).toFloat(),
                    c.y + (sin(ang) * r * 0.26f).toFloat()
                )
            )
        }
        // 5 kelopak dalam (biru tua)
        for (i in 0 until 5) {
            val ang = Math.toRadians(i * 72.0 - 90.0)
            drawCircle(
                color = HasilBungaTua,
                radius = r * 0.11f,
                center = Offset(
                    c.x + (cos(ang) * r * 0.12f).toFloat(),
                    c.y + (sin(ang) * r * 0.12f).toFloat()
                )
            )
        }
        drawCircle(color = HasilBungaTua, radius = r * 0.05f, center = c)
    }
}

/**
 * Kartu yang bisa di-flip saat diklik.
 * Awalnya menampilkan bagian belakang, setelah diklik berputar (sumbu Y)
 * dan menampilkan [depan]. Klik lagi untuk menutup kembali.
 */
@Composable
private fun KartuFlip(
    @DrawableRes depan: Int,
    deskripsi: String,
    modifier: Modifier = Modifier
) {
    var terbuka by rememberSaveable { mutableStateOf(false) }

    val rotasi by animateFloatAsState(
        targetValue = if (terbuka) 180f else 0f,
        animationSpec = tween(durationMillis = 600),
        label = "flipKartu"
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                rotationY = rotasi
                cameraDistance = 14f * density
            }
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { terbuka = !terbuka }
    ) {
        if (rotasi <= 90f) {
            Image(
                painter = painterResource(R.drawable.kartu_belakang),
                contentDescription = "Kartu tertutup",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            // Dibalik 180° supaya gambar depan tidak terlihat terbalik (mirror).
            Image(
                painter = painterResource(depan),
                contentDescription = deskripsi,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            )
        }
    }
}

@Composable
fun HasilRoleScreen(
    navController: NavController,
    roleUtama: String = ""
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HasilTopBar(onBackClick = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            BungaDekorasi(modifier = Modifier.size(88.dp))

            Spacer(modifier = Modifier.height(36.dp))

            Text(
                text = "Selamat!",
                fontWeight = FontWeight.Bold,
                fontSize = 40.sp,
                color = HasilTeks
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = buildAnnotatedString {
                    append("Yay! ")
                    withStyle(SpanStyle(color = HasilBiru)) { append("Role") }
                    append(" dan ")
                    withStyle(SpanStyle(color = HasilBiru)) { append("Tim PAD") }
                    append(" kamu udah ada! bisa kamu langsung buka kartu nyaa")
                },
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
                fontSize = 19.sp,
                lineHeight = 28.sp,
                color = HasilTeks
            )

            Spacer(modifier = Modifier.height(28.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Kiri: kartu role (sesuai Role Utama)
                KartuFlip(
                    depan = kartuRole(roleUtama),
                    deskripsi = "Kartu role",
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(274f / 404f)
                )

                // Kanan: kartu kelompok
                KartuFlip(
                    depan = R.drawable.kartu_kelompok_5,
                    deskripsi = "Kartu kelompok 5",
                    modifier = Modifier
                        .weight(1f)
                        .aspectRatio(274f / 404f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Semoga role kamu sesuai ya!",
                fontSize = 19.sp,
                color = HasilTeks
            )

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = { navController.navigate("detail_kelompok") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = HasilBiru,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = "Detail Kelompok 5",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun DetailKelompokScreen(
    navController: NavController,
    teamViewModel: TeamViewModel
) {
    val uiState by teamViewModel.uiState.collectAsState()

    LaunchedEffect(teamViewModel) {
        teamViewModel.loadMyTeam()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SIPADTopAppBar(
            title = "Detail Kelompok 5",
            onBackClick = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                "Anggota Kelompok",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569),
                fontSize = 18.sp,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            when {
                uiState.isLoading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = Color(0xFF1976D2)
                        )
                    }
                }

                uiState.errorMessage != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            color = Color(0xFFDC2626),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Button(
                            onClick = {
                                teamViewModel.loadMyTeam()
                            }
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                uiState.team != null -> {
                    val members = uiState.team!!.members

                    if (members.isEmpty()) {
                        Text(
                            "Belum ada anggota kelompok.",
                            color = Color.Gray
                        )
                    } else {
                        members.forEach { member ->
                            TeamMemberCard(
                                role = getOfficialRoleName(member.officialRole),
                                name = member.name,
                                nim = "NIM ${member.nim}",
                                isMe = member.isMe
                            )
                        }
                    }
                }
            }

            Divider(
                modifier = Modifier.padding(vertical = 16.dp),
                color = Color(0xFF1976D2),
                thickness = 2.dp
            )

            Text(
                "Project",
                fontWeight = FontWeight.Bold,
                color = Color(0xFF475569),
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFEFF6FF)
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Pembuatan Aplikasi Pengacakan Tim PAD",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A),
                        fontSize = 16.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Mitra",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    Text(
                        "PT. Pencari cinta sejati",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E3A8A)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        "Project Owner",
                        color = Color.Gray,
                        fontSize = 12.sp
                    )

                    Text(
                        "Ir. Dinar Nugroho Pratomo, S.Kom., M.IM., M.Cs.",
                        color = Color(0xFF1976D2)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    navController.popBackStack("profil", false)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFF1976D2)
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    "Selesai",
                    fontSize = 16.sp
                )
            }
        }
    }
}

fun getOfficialRoleName(role: String): String {
    return when (role.uppercase()) {
        "PM" -> "Project Manager"
        "UI/UX", "UIUX" -> "UI/UX"
        "FE" -> "Frontend"
        "BE" -> "Backend"
        else -> role
    }
}

@Composable
fun TeamMemberCard(
    role: String,
    name: String,
    nim: String,
    isMe: Boolean = false
) {
    Text(
        role,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569),
        modifier = Modifier.padding(
            top = 12.dp,
            bottom = 4.dp
        )
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFEFF6FF)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(Color.White, CircleShape)
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    name,
                    color = Color(0xFF1E3A8A),
                    fontWeight = FontWeight.Medium
                )

                Text(
                    nim,
                    color = Color.Gray,
                    fontSize = 12.sp
                )
            }

            if (isMe) {
                Box(
                    modifier = Modifier
                        .background(
                            Color(0xFFDBEAFE),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(
                            horizontal = 10.dp,
                            vertical = 5.dp
                        )
                ) {
                    Text(
                        "You",
                        color = Color(0xFF1D4ED8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    name = "Hasil Role & Tim"
)
@Composable
fun HasilRolePreview() {
    SIPADTheme {
        HasilRoleScreen(
            navController = rememberNavController()
        )
    }
}