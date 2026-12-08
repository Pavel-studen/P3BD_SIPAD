package com.example.sipad

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sipad.data.remote.dto.TeamMemberDto
import com.example.sipad.data.remote.dto.UserDto
import kotlin.math.cos
import kotlin.math.sin

private val HasilBiru = Color(0xFF0773DF)
private val HasilTeks = Color(0xFF486284)
private val HasilMuted = Color(0xFF5F7693)
private val HasilBungaMuda = Color(0xFFA5CFFA)
private val HasilBungaTua = Color(0xFF0657D6)
private val HasilBorder = Color(0xFF83B9EF)

@DrawableRes
private fun kartuRoleDrawable(roleCodeOrName: String?): Int {
    return when (StudentLogicUtils.normalizeRoleCode(roleCodeOrName)) {
        "PM" -> R.drawable.kartu_pm
        "UIUX" -> R.drawable.kartu_ui_ux
        "FE" -> R.drawable.kartu_fe
        "BE" -> R.drawable.kartu_be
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
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold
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

@Composable
private fun BungaDekorasi(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val c = Offset(size.width / 2f, size.height / 2f)
        val r = size.minDimension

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

@Composable
private fun KartuFlip(
    modifier: Modifier = Modifier,
    frontContent: @Composable () -> Unit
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .graphicsLayer { rotationY = 180f }
            ) {
                frontContent()
            }
        }
    }
}

@Composable
private fun DynamicTeamCardFront(teamId: Int) {
    Surface(
        modifier = Modifier.fillMaxSize(),
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFFAFDFF),
        border = BorderStroke(1.5.dp, Color(0xFF1A1A1A))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                BungaDekorasi(modifier = Modifier.size(26.dp))
            }

            Surface(
                modifier = Modifier.fillMaxWidth(0.88f),
                shape = RoundedCornerShape(6.dp),
                color = Color.White,
                border = BorderStroke(1.dp, HasilBorder)
            ) {
                Column(
                    modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Kelompok",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = HasilBiru
                    )
                    Text(
                        text = "$teamId",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = HasilBiru
                    )
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                BungaDekorasi(modifier = Modifier.size(26.dp))
            }
        }
    }
}

@Composable
fun HasilRoleScreen(
    navController: NavController,
    teamViewModel: TeamViewModel
) {
    val uiState by teamViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        teamViewModel.loadMyTeam()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        HasilTopBar(onBackClick = { navController.popBackStack() })

        when {
            uiState.isLoading && !uiState.hasLoaded -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = HasilBiru)
                }
            }

            !uiState.errorMessage.isNullOrBlank() && !uiState.hasLoaded -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = uiState.errorMessage.orEmpty(),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { teamViewModel.loadMyTeam(force = true) },
                        colors = ButtonDefaults.buttonColors(containerColor = HasilBiru)
                    ) {
                        Text("Muat Ulang")
                    }
                }
            }

            else -> {
                val data = uiState.myTeamData
                val hasTeam = data?.hasTeam == true && data.team != null

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 24.dp, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BungaDekorasi(modifier = Modifier.size(72.dp))
                    Spacer(modifier = Modifier.height(22.dp))

                    if (!hasTeam) {
                        Text(
                            text = "Sabar Yaa!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 30.sp,
                            color = HasilTeks
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = buildAnnotatedString {
                                append("Maaf ya! Tapi ")
                                withStyle(SpanStyle(color = HasilBiru)) { append("Role") }
                                append(" dan ")
                                withStyle(SpanStyle(color = HasilBiru)) { append("Tim PAD") }
                                append(" kamu belum ada :(")
                            },
                            textAlign = TextAlign.Center,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            color = HasilTeks
                        )

                        Spacer(modifier = Modifier.height(26.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            Image(
                                painter = painterResource(R.drawable.kartu_misteri),
                                contentDescription = "Kartu role belum tersedia",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(274f / 404f)
                            )
                            Image(
                                painter = painterResource(R.drawable.kartu_misteri),
                                contentDescription = "Kartu kelompok belum tersedia",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(274f / 404f)
                            )
                        }

                        if (data?.finalRole != null) {
                            Spacer(modifier = Modifier.height(20.dp))
                            Text(
                                text = "Profilmu sudah terekam. Pengumuman resmi Role & Kelompok akan terbuka setelah proses pengelompokan tim dirilis oleh dosen.",
                                textAlign = TextAlign.Center,
                                fontSize = 13.sp,
                                lineHeight = 20.sp,
                                color = HasilMuted
                            )
                        }
                    } else {
                        val team = data!!.team!!
                        val finalRoleCode = data.finalRole?.code ?: data.finalRole?.name

                        Text(
                            text = "Selamat!",
                            fontWeight = FontWeight.Bold,
                            fontSize = 32.sp,
                            color = HasilTeks
                        )

                        Spacer(modifier = Modifier.height(12.dp))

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
                            fontSize = 17.sp,
                            lineHeight = 24.sp,
                            color = HasilTeks
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(20.dp)
                        ) {
                            KartuFlip(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(274f / 404f)
                            ) {
                                Image(
                                    painter = painterResource(kartuRoleDrawable(finalRoleCode)),
                                    contentDescription = "Kartu role",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            KartuFlip(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(274f / 404f)
                            ) {
                                DynamicTeamCardFront(teamId = team.id)
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Text(
                            text = "Semoga role kamu sesuai ya!",
                            fontSize = 16.sp,
                            color = HasilMuted
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { navController.navigate("detail_kelompok") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = HasilBiru,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "Detail Kelompok ${team.id}",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DetailKelompokScreen(
    navController: NavController,
    teamViewModel: TeamViewModel,
    currentUser: UserDto? = null
) {
    val uiState by teamViewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        teamViewModel.loadMyTeam()
    }

    val team = uiState.myTeamData?.team
    val teamTitle = if (team != null) "Detail Kelompok ${team.id}" else "Detail Kelompok"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SIPADTopAppBar(
            title = teamTitle,
            onBackClick = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            when {
                uiState.isLoading && !uiState.hasLoaded -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = HasilBiru)
                    }
                }

                !uiState.errorMessage.isNullOrBlank() && team == null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = uiState.errorMessage.orEmpty(),
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { teamViewModel.loadMyTeam(force = true) },
                            colors = ButtonDefaults.buttonColors(containerColor = HasilBiru)
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                team == null -> {
                    Text(
                        text = "Anda belum terdaftar dalam kelompok.",
                        color = HasilMuted,
                        fontSize = 14.sp
                    )
                }

                else -> {
                    val members = team.members
                    val roleSections = listOf(
                        "UIUX" to "UI/UX",
                        "BE" to "Backend",
                        "FE" to "Frontend",
                        "PM" to "Project Manager"
                    )

                    roleSections.forEach { (code, label) ->
                        val matched = members.filter { member ->
                            StudentLogicUtils.normalizeRoleCode(
                                member.finalRole?.code ?: member.finalRole?.name
                            ) == code
                        }

                        Text(
                            text = label,
                            fontWeight = FontWeight.Bold,
                            color = HasilTeks,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                        )

                        if (matched.isEmpty()) {
                            EmptyMemberCard()
                        } else {
                            matched.forEachIndexed { idx, member ->
                                if (idx > 0) Spacer(modifier = Modifier.height(8.dp))
                                TeamMemberCard(
                                    member = member,
                                    isMe = member.userId != null && member.userId == currentUser?.id
                                )
                            }
                        }
                    }

                    val otherMembers = members.filter { member ->
                        StudentLogicUtils.normalizeRoleCode(
                            member.finalRole?.code ?: member.finalRole?.name
                        ) !in listOf("UIUX", "BE", "FE", "PM")
                    }
                    if (otherMembers.isNotEmpty()) {
                        Text(
                            text = "Anggota Lainnya",
                            fontWeight = FontWeight.Bold,
                            color = HasilTeks,
                            fontSize = 15.sp,
                            modifier = Modifier.padding(top = 10.dp, bottom = 6.dp)
                        )
                        otherMembers.forEach { member ->
                            TeamMemberCard(
                                member = member,
                                isMe = member.userId != null && member.userId == currentUser?.id
                            )
                        }
                    }

                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 18.dp),
                        color = HasilBiru,
                        thickness = 2.dp
                    )

                    Text(
                        text = "Project",
                        fontWeight = FontWeight.Bold,
                        color = HasilTeks,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )

                    val project = team.project
                    val supervisor = team.supervisor

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDF5FE)),
                        border = BorderStroke(1.dp, HasilBiru.copy(alpha = 0.55f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = project?.name ?: "Proyek PAD Belum Ditentukan",
                                fontWeight = FontWeight.Bold,
                                color = HasilTeks,
                                fontSize = 16.sp
                            )

                            Column {
                                Text("Mitra", color = HasilMuted, fontSize = 12.sp)
                                Text(
                                    text = project?.associate ?: "Internal / Program Studi",
                                    fontWeight = FontWeight.Bold,
                                    color = HasilTeks,
                                    fontSize = 14.sp
                                )
                            }

                            Column {
                                Text("Project Owner", color = HasilMuted, fontSize = 12.sp)
                                Text(
                                    text = project?.ownerDisplayName ?: project?.owner?.name ?: "-",
                                    fontWeight = FontWeight.Bold,
                                    color = HasilTeks,
                                    fontSize = 14.sp
                                )
                            }

                            if (!project?.description.isNullOrBlank()) {
                                Column {
                                    Text("Deskripsi", color = HasilMuted, fontSize = 12.sp)
                                    Text(
                                        text = project?.description.orEmpty(),
                                        color = HasilTeks,
                                        fontSize = 13.sp,
                                        lineHeight = 19.sp
                                    )
                                }
                            }

                            if (supervisor != null) {
                                HorizontalDivider(color = HasilBorder.copy(alpha = 0.45f))
                                Column {
                                    Text("Asisten Praktikum", color = HasilMuted, fontSize = 12.sp)
                                    Text(
                                        text = supervisor.name ?: supervisor.email ?: "-",
                                        fontWeight = FontWeight.SemiBold,
                                        color = HasilTeks,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    Button(
                        onClick = { navController.popBackStack() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = HasilBiru),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Selesai",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyMemberCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDF5FE)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Groups,
                contentDescription = null,
                tint = HasilBiru.copy(alpha = 0.45f),
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "Belum ada anggota",
                    color = HasilMuted,
                    fontSize = 14.sp
                )
                Text(
                    text = "NIM -",
                    color = HasilMuted,
                    fontSize = 12.sp
                )
            }
        }
    }
}

@Composable
private fun TeamMemberCard(
    member: TeamMemberDto,
    isMe: Boolean
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEDF5FE)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RemoteAvatarImage(
                rawUrl = member.avatarLink,
                contentDescription = member.name,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(1.dp, HasilBorder, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = HasilBiru,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.name ?: member.email ?: "Mahasiswa",
                    color = Color(0xFF181C1F),
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = "NIM ${member.nim ?: "-"}",
                    color = HasilTeks,
                    fontSize = 12.sp
                )
            }

            if (isMe) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFFDBEAFE), RoundedCornerShape(10.dp))
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Kamu",
                        color = Color(0xFF1D4ED8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    )
                }
            }
        }
    }
}
