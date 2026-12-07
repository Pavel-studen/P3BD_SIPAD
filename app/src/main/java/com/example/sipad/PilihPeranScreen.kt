package com.example.sipad

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

private val warnaBiru = Color(0xFF1976D2)
private val warnaBiruTua = Color(0xFF1E3A8A)
private val warnaBiruMuda = Color(0xFF93C5FD)
private val warnaTeks = Color(0xFF475569)

private val daftarRole = listOf(
    "Project Manager",
    "UI/UX Designer",
    "Frontend Developer",
    "Backend Developer"
)

// Warna & gaya mengikuti desain "Profil & Pilih Peran".
private val ProfilBiru = Color(0xFF0675DD)
private val ProfilLabel = Color(0xFF46608C)
private val ProfilIsi = Color(0xFF5B6B80)
private val ProfilBiruMuda = Color(0xFFEAF4FD)
private val ProfilFieldShape = RoundedCornerShape(14.dp)

@Composable
private fun profilFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ProfilBiru,
    unfocusedBorderColor = ProfilBiru,
    disabledBorderColor = ProfilBiru.copy(alpha = 0.4f),
    focusedTextColor = ProfilIsi,
    unfocusedTextColor = ProfilIsi,
    disabledTextColor = ProfilIsi,
    focusedPlaceholderColor = ProfilIsi.copy(alpha = 0.6f),
    unfocusedPlaceholderColor = ProfilIsi.copy(alpha = 0.6f),
    cursorColor = ProfilBiru
)

@Composable
private fun LabelProfil(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = ProfilLabel
    )
}

@Composable
private fun KolomProfil(
    label: String,
    value: String,
    onValueChange: (String) -> Unit = {},
    readOnly: Boolean = true,
    placeholder: String? = null,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LabelProfil(label)

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            shape = ProfilFieldShape,
            colors = profilFieldColors(),
            textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
            placeholder = if (placeholder != null) {
                { Text(placeholder, fontSize = 17.sp) }
            } else {
                null
            },
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType)
        )
    }
}

@Composable
fun ProfilScreen(
    navController: NavController,
    currentUser: com.example.sipad.data.remote.dto.UserDto? = null,
    mahasiswaViewModel: MahasiswaViewModel
) {
    val context = LocalContext.current
    val nim = currentUser?.studentProfile?.nim.orEmpty()

    val mahasiswa by mahasiswaViewModel
        .getMahasiswaByNim(nim)
        .collectAsState(initial = null)

    val scope = rememberCoroutineScope()

    var roleUtama by remember { mutableStateOf("") }
    var roleKedua by remember { mutableStateOf("") }
    var linkPortofolio by remember { mutableStateOf("") }
    var fotoPath by remember { mutableStateOf<String?>(null) }
    var errorMessage by remember { mutableStateOf("") }
    var sedangMenyimpan by remember { mutableStateOf(false) }
    var dataSudahDimuat by remember { mutableStateOf(false) }

    // Isi form dari database hanya sekali, agar pilihan yang sedang diisi
    // tidak tertimpa saat data di database berubah (mis. setelah foto disimpan).
    LaunchedEffect(mahasiswa) {
        val data = mahasiswa
        if (data != null && !dataSudahDimuat) {
            roleUtama = data.roleUtama
            roleKedua = data.roleKedua
            linkPortofolio = data.portfolioUri.orEmpty()
            fotoPath = data.fotoProfilUri
            dataSudahDimuat = true
        }
    }

    // Angkatan tidak diinput manual: pakai data tersimpan, atau dua digit awal NIM.
    val angkatan = remember(mahasiswa, nim) {
        mahasiswa?.angkatan?.takeIf { it.isNotBlank() }
            ?: Regex("^(\\d{2})/").find(nim)?.groupValues?.get(1).orEmpty()
    }

    // Pemilih foto profil (disalin ke penyimpanan internal aplikasi).
    val pemilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                val jenis = context.contentResolver.getType(uri).orEmpty()
                val ekstensi = when {
                    "png" in jenis -> "png"
                    "webp" in jenis -> "webp"
                    else -> "jpg"
                }

                // NIM bisa berisi karakter "/" (mis. 25/123456/SV/56427) yang
                // dianggap pemisah folder, sehingga file gagal dibuat.
                // Karena itu nama file dibersihkan dulu.
                val namaAman = nim
                    .replace(Regex("[^A-Za-z0-9]"), "_")
                    .ifBlank { "profil" }

                val tujuan = File(
                    context.filesDir,
                    "foto_${namaAman}_${UUID.randomUUID()}.$ekstensi"
                )

                val input = context.contentResolver.openInputStream(uri)
                    ?: throw IllegalStateException("File tidak dapat dibaca.")

                input.use { masuk ->
                    tujuan.outputStream().use { keluar ->
                        masuk.copyTo(keluar)
                    }
                }

                // Hapus foto lama agar penyimpanan tidak menumpuk.
                fotoPath?.let { lama ->
                    if (lama != tujuan.absolutePath) File(lama).delete()
                }

                fotoPath = tujuan.absolutePath

                // Simpan juga ke database supaya foto tidak hilang
                // walaupun pengguna keluar sebelum menekan "Selanjutnya".
                mahasiswa?.let {
                    mahasiswaViewModel.updateMahasiswa(
                        it.copy(fotoProfilUri = tujuan.absolutePath)
                    )
                }

                errorMessage = ""
            } catch (e: Exception) {
                errorMessage = "Gagal menyimpan foto profil: ${e.message}"
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        ProfilTopBar(onBackClick = { navController.popBackStack() })

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // ---- Foto & identitas ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                val bitmap = remember(fotoPath) {
                    fotoPath?.let { muatBitmapFoto(it)?.asImageBitmap() }
                }

                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                        .background(ProfilBiruMuda)
                        .clickable { pemilihFoto.launch(arrayOf("image/*")) },
                    contentAlignment = Alignment.Center
                ) {
                    if (bitmap != null) {
                        Image(
                            bitmap = bitmap,
                            contentDescription = "Foto profil",
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Foto profil",
                            tint = ProfilBiru,
                            modifier = Modifier.size(52.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = currentUser?.name ?: "Nama belum tersedia",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfilLabel
                    )

                    Spacer(Modifier.height(6.dp))

                    Text(
                        text = "Upload Your Best Look!",
                        fontSize = 17.sp,
                        color = ProfilBiru,
                        modifier = Modifier.clickable {
                            pemilihFoto.launch(arrayOf("image/*"))
                        }
                    )
                }
            }

            KolomProfil(label = "Nama", value = currentUser?.name.orEmpty())

            KolomProfil(label = "Email", value = currentUser?.email.orEmpty())

            KolomProfil(label = "Angkatan", value = angkatan)

            DropdownRoleProfil(
                label = "Role utama",
                selectedRole = roleUtama,
                options = daftarRole,
                onRoleSelected = {
                    roleUtama = it
                    if (roleKedua == it) roleKedua = ""
                    errorMessage = ""
                }
            )

            DropdownRoleProfil(
                label = "Role kedua",
                selectedRole = roleKedua,
                options = daftarRole.filter { it != roleUtama },
                onRoleSelected = {
                    roleKedua = it
                    errorMessage = ""
                }
            )

            // Portofolio berupa link, bukan unggah file.
            KolomProfil(
                label = "Portofolio",
                value = linkPortofolio,
                onValueChange = {
                    linkPortofolio = it
                    errorMessage = ""
                },
                readOnly = false,
                placeholder = "https://github.com/username",
                keyboardType = KeyboardType.Uri
            )

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
            }

            Button(
                onClick = {
                    when {
                        nim.isBlank() -> {
                            errorMessage = "NIM mahasiswa tidak ditemukan dari akun login."
                        }

                        roleUtama.isBlank() || roleKedua.isBlank() -> {
                            errorMessage = "Pilih Role Utama dan Role Kedua terlebih dahulu."
                        }

                        roleUtama == roleKedua -> {
                            errorMessage = "Role Utama dan Role Kedua tidak boleh sama."
                        }

                        linkPortofolio.isNotBlank() &&
                                !linkPortofolio.startsWith("https://") &&
                                !linkPortofolio.startsWith("http://") -> {
                            errorMessage = "Link portofolio harus diawali http:// atau https://."
                        }

                        else -> {
                            sedangMenyimpan = true

                            scope.launch {
                                try {
                                    val dataLama = mahasiswa

                                    val dataBaru = MahasiswaEntity(
                                        nim = nim,
                                        nama = currentUser?.name.orEmpty(),
                                        email = currentUser?.email.orEmpty(),
                                        angkatan = angkatan,
                                        roleUtama = roleUtama,
                                        roleKedua = roleKedua,
                                        skillset = dataLama?.skillset.orEmpty(),
                                        portfolioUri = linkPortofolio,
                                        fotoProfilUri = fotoPath,
                                        hasSubmitted = dataLama?.hasSubmitted ?: false,
                                        isFinalized = dataLama?.isFinalized ?: false
                                    )

                                    mahasiswaViewModel.saveMahasiswa(dataBaru)
                                    navController.navigate("skillset")
                                } catch (e: Exception) {
                                    errorMessage = "Gagal menyimpan profil: ${e.message}"
                                } finally {
                                    sedangMenyimpan = false
                                }
                            }
                        }
                    }
                },
                enabled = !sedangMenyimpan,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfilBiru,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    if (sedangMenyimpan) "Menyimpan..." else "Selanjutnya",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/**
 * Membaca foto dari penyimpanan internal dengan ukuran diperkecil
 * (agar hemat memori) dan memutarnya sesuai data EXIF.
 */
private fun muatBitmapFoto(path: String, sisiMaks: Int = 600): Bitmap? {
    return try {
        val batas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(path, batas)

        var skala = 1
        while (
            batas.outWidth / (skala * 2) >= sisiMaks &&
            batas.outHeight / (skala * 2) >= sisiMaks
        ) {
            skala *= 2
        }

        val opsi = BitmapFactory.Options().apply { inSampleSize = skala }
        val bitmap = BitmapFactory.decodeFile(path, opsi) ?: return null

        val derajat = when (
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        if (derajat == 0f) {
            bitmap
        } else {
            Bitmap.createBitmap(
                bitmap, 0, 0, bitmap.width, bitmap.height,
                Matrix().apply { postRotate(derajat) },
                true
            )
        }
    } catch (e: Exception) {
        null
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProfilTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Profil & Pilih Peran",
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
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ProfilBiru)
    )
}

@Composable
fun DropdownRoleProfil(
    label: String,
    selectedRole: String,
    options: List<String>,
    onRoleSelected: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LabelProfil(label)

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedRole,
                onValueChange = {},
                readOnly = true,
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
                shape = ProfilFieldShape,
                colors = profilFieldColors(),
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
                placeholder = { Text("Pilih role", fontSize = 17.sp) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.UnfoldMore,
                        contentDescription = "Pilih $label",
                        tint = ProfilIsi
                    )
                }
            )

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                modifier = Modifier.background(Color.White)
            ) {
                options.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = ProfilLabel) },
                        onClick = {
                            onRoleSelected(option)
                            expanded = false
                        }
                    )
                }
            }

            // Seluruh kotak bisa diklik untuk membuka dropdown.
            Spacer(
                modifier = Modifier
                    .matchParentSize()
                    .clickable { expanded = true }
            )
        }
    }
}

@Composable
fun SkillsetScreen(
    navController: NavController,
    nimMahasiswa: String,
    mahasiswaViewModel: MahasiswaViewModel
) {
    val mahasiswa by mahasiswaViewModel
        .getMahasiswaByNim(nimMahasiswa)
        .collectAsState(initial = null)

    val scope = rememberCoroutineScope()

    val roleUtama = mahasiswa?.roleUtama.orEmpty()
    val roleKedua = mahasiswa?.roleKedua.orEmpty()

    var skillTerpilih by remember { mutableStateOf(setOf<String>()) }
    var sedangMenyimpan by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf("") }

    LaunchedEffect(mahasiswa?.skillset, roleUtama, roleKedua) {
        val tersimpan = mahasiswa?.skillset.orEmpty()

        skillTerpilih = tersimpan
            .split("\n")
            .flatMap { baris ->
                val bagian = baris.split("||", limit = 2)

                if (bagian.size == 2 && bagian[1].isNotBlank()) {
                    bagian[1].split("~~").map {
                        "${bagian[0]}::$it"
                    }
                } else {
                    emptyList()
                }
            }
            .toSet()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SIPADTopAppBar(
            title = "Skillset Form",
            onBackClick = { navController.popBackStack() }
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Wih! Kerenn kamu pilih role pilihan kamu!",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = warnaBiruTua,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(24.dp))

            if (mahasiswa == null) {
                Text("Memuat data mahasiswa...")
            } else if (roleUtama.isBlank() || roleKedua.isBlank()) {
                Text(
                    text = "Role belum lengkap. Silakan lengkapi Profil terlebih dahulu.",
                    color = MaterialTheme.colorScheme.error
                )
            } else {
                // FORM SKILLSET ROLE UTAMA
                Text(
                    text = "ROLE UTAMA",
                    fontWeight = FontWeight.Bold,
                    color = warnaBiru
                )

                Text(
                    text = roleUtama,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = warnaBiruTua
                )

                daftarSkillUntukRole(roleUtama).forEach { kategori ->
                    SkillsetGroup(
                        title = kategori.first,
                        items = kategori.second,
                        role = roleUtama,
                        selectedSkills = skillTerpilih,
                        onSkillChanged = { skill, checked ->
                            val key = "$roleUtama::$skill"
                            skillTerpilih = if (checked) {
                                skillTerpilih + key
                            } else {
                                skillTerpilih - key
                            }
                        }
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))
                HorizontalDivider(color = warnaBiruMuda)
                Spacer(modifier = Modifier.height(24.dp))

                // FORM SKILLSET ROLE KEDUA
                Text(
                    text = "ROLE KEDUA",
                    fontWeight = FontWeight.Bold,
                    color = warnaBiru
                )

                Text(
                    text = roleKedua,
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    color = warnaBiruTua
                )

                daftarSkillUntukRole(roleKedua).forEach { kategori ->
                    SkillsetGroup(
                        title = kategori.first,
                        items = kategori.second,
                        role = roleKedua,
                        selectedSkills = skillTerpilih,
                        onSkillChanged = { skill, checked ->
                            val key = "$roleKedua::$skill"
                            skillTerpilih = if (checked) {
                                skillTerpilih + key
                            } else {
                                skillTerpilih - key
                            }
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            if (errorMessage.isNotBlank()) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val data = mahasiswa ?: return@Button

                        val skillUtama = skillTerpilih
                            .filter { it.startsWith("$roleUtama::") }
                            .map { it.substringAfter("::") }

                        val skillKedua = skillTerpilih
                            .filter { it.startsWith("$roleKedua::") }
                            .map { it.substringAfter("::") }

                        val hasilSkillset = listOf(
                            "$roleUtama||${skillUtama.joinToString("~~")}",
                            "$roleKedua||${skillKedua.joinToString("~~")}"
                        ).joinToString("\n")

                        sedangMenyimpan = true

                        scope.launch {
                            try {
                                mahasiswaViewModel.saveMahasiswa(
                                    data.copy(skillset = hasilSkillset)
                                )
                                navController.navigate("hasil_role")
                            } catch (e: Exception) {
                                errorMessage = "Gagal menyimpan skillset: ${e.message}"
                            } finally {
                                sedangMenyimpan = false
                            }
                        }
                    },
                    enabled = mahasiswa != null &&
                            roleUtama.isNotBlank() &&
                            roleKedua.isNotBlank() &&
                            !sedangMenyimpan,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = warnaBiru
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        if (sedangMenyimpan) "Menyimpan..." else "Simpan",
                        fontSize = 16.sp
                    )
                }

                TextButton(
                    onClick = { skillTerpilih = emptySet() }
                ) {
                    Text("Clear", color = warnaBiru)
                }
            }
        }
    }
}

@Composable
fun SkillsetGroup(
    title: String,
    items: List<String>,
    role: String,
    selectedSkills: Set<String>,
    onSkillChanged: (String, Boolean) -> Unit
) {
    Text(
        text = title,
        fontWeight = FontWeight.Bold,
        color = warnaTeks,
        modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
    )

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, warnaBiruMuda),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            items.forEach { item ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Checkbox(
                        checked = selectedSkills.contains("$role::$item"),
                        onCheckedChange = { checked ->
                            onSkillChanged(item, checked)
                        },
                        colors = CheckboxDefaults.colors(
                            checkedColor = warnaBiru
                        )
                    )

                    Text(
                        text = item,
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}

private fun daftarSkillUntukRole(
    role: String
): List<Pair<String, List<String>>> {
    return when (role) {
        "Project Manager" -> listOf(
            "Project Management" to listOf(
                "Project Planning & Scheduling",
                "Work Breakdown Structure (WBS)",
                "Task & Progress Management",
                "Risk Management",
                "Resource Management"
            ),
            "Team & Communication" to listOf(
                "Team Coordination",
                "Leadership",
                "Stakeholder Communication",
                "Conflict Resolution",
                "Meeting Facilitation"
            ),
            "Tools & Documentation" to listOf(
                "Trello",
                "Jira",
                "Notion",
                "Gantt Chart",
                "Project Documentation"
            )
        )

        "UI/UX Designer" -> listOf(
            "Tools Design yang akan digunakan?" to listOf(
                "Figma",
                "Adobe XD",
                "ProtoPie / Framer"
            ),
            "UI Design skills yang dikuasai?" to listOf(
                "Design System & Component Library",
                "Responsive Grid & Auto-layout",
                "Typography & Color Hierarchy",
                "Micro-interactions",
                "Visual Design"
            ),
            "UX & Research skills yang dikuasai?" to listOf(
                "Wireframing & Information Architecture",
                "User Research & Interview",
                "Usability Testing",
                "User Journey Mapping / Persona",
                "Prototyping"
            ),
            "Collaboration & Feasibility skills?" to listOf(
                "Design Handoff (Dev Mode / Zeplin)",
                "Pemahaman Dasar HTML/CSS"
            )
        )

        "Frontend Developer" -> listOf(
            "Programming Languages" to listOf(
                "HTML",
                "CSS",
                "JavaScript",
                "TypeScript"
            ),
            "Framework & Libraries" to listOf(
                "React.js",
                "Vue.js",
                "Next.js",
                "Tailwind CSS",
                "Bootstrap"
            ),
            "Frontend Development Skills" to listOf(
                "Responsive Web Design",
                "Component-Based Development",
                "State Management",
                "API Integration",
                "Form Validation",
                "Web Accessibility"
            ),
            "Tools & Collaboration" to listOf(
                "Git & GitHub",
                "Browser Developer Tools",
                "Figma to Code",
                "Debugging"
            )
        )

        "Backend Developer" -> listOf(
            "Programming Languages" to listOf(
                "PHP",
                "Python",
                "Java",
                "JavaScript / Node.js"
            ),
            "Backend Development" to listOf(
                "RESTful API Development",
                "Authentication & Authorization",
                "CRUD Operations",
                "Server-Side Validation",
                "Business Logic Implementation"
            ),
            "Database Management" to listOf(
                "MySQL",
                "PostgreSQL",
                "Database Design",
                "Entity Relationship Diagram (ERD)",
                "SQL Query & Optimization"
            ),
            "Tools & Collaboration" to listOf(
                "Laravel",
                "Postman",
                "Git & GitHub",
                "API Documentation",
                "Debugging & Testing"
            )
        )

        else -> emptyList()
    }
}