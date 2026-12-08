package com.example.sipad

import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.UnfoldMore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.sipad.data.remote.dto.RoleDto
import com.example.sipad.data.remote.dto.UserDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private val ProfilBiru = Color(0xFF0773DF)
private val ProfilLabel = Color(0xFF486284)
private val ProfilIsi = Color(0xFF3F4F63)
private val ProfilMuted = Color(0xFF5F7693)
private val ProfilBiruMuda = Color(0xFFEDF5FE)
private val ProfilBorder = Color(0xFF83B9EF)
private val ProfilGreen = Color(0xFF308242)
private val ProfilAmber = Color(0xFFD97706)
private val ProfilFieldShape = RoundedCornerShape(10.dp)

@Composable
private fun profilFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = ProfilBiru,
    unfocusedBorderColor = ProfilBiru,
    disabledBorderColor = ProfilBorder,
    focusedTextColor = ProfilIsi,
    unfocusedTextColor = ProfilIsi,
    disabledTextColor = ProfilMuted,
    focusedPlaceholderColor = ProfilMuted.copy(alpha = 0.65f),
    unfocusedPlaceholderColor = ProfilMuted.copy(alpha = 0.65f),
    cursorColor = ProfilBiru
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfilScreen(
    navController: NavController,
    currentUser: UserDto?,
    profilingViewModel: ProfilingViewModel,
    onAvatarUpdated: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val uiState by profilingViewModel.uiState.collectAsState()

    LaunchedEffect(currentUser?.id) {
        profilingViewModel.loadProfiling(currentUser = currentUser)
    }

    val isLocked = uiState.config?.isLocked == true
    val isBypass = uiState.config?.isBypass == true || uiState.config?.role2Status == "disabled"
    val isRole2Required = !isBypass && uiState.config?.isRole2Required == true

    val role1 = uiState.roles.firstOrNull { it.id == uiState.role1Id }
    val role2 = if (isBypass) null else uiState.roles.firstOrNull { it.id == uiState.role2Id }
    val nimStatus = StudentLogicUtils.parseNimStatus(uiState.nim)

    val avatarPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            try {
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                if (mimeType !in listOf("image/jpeg", "image/jpg", "image/png", "image/webp")) {
                    profilingViewModel.setValidationError("Format foto profil harus JPG, JPEG, PNG, atau WEBP.")
                    return@launch
                }

                val fileName = context.contentResolver.query(
                    uri,
                    arrayOf(OpenableColumns.DISPLAY_NAME),
                    null,
                    null,
                    null
                )?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(cursor.getColumnIndexOrThrow(OpenableColumns.DISPLAY_NAME))
                    } else null
                } ?: "avatar.jpg"

                val bytes = withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                } ?: throw IllegalStateException("File foto tidak dapat dibaca.")

                if (bytes.size > 2 * 1024 * 1024) {
                    profilingViewModel.setValidationError("Ukuran foto profil maksimal 2 MB.")
                    return@launch
                }

                val part = MultipartBody.Part.createFormData(
                    "avatar",
                    fileName,
                    bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                )
                profilingViewModel.uploadAvatar(part) {
                    Toast.makeText(context, "Foto profil berhasil diperbarui.", Toast.LENGTH_SHORT).show()
                    onAvatarUpdated()
                }
            } catch (e: Exception) {
                profilingViewModel.setValidationError("Gagal mengunggah foto profil: ${e.message}")
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        SIPADTopAppBar(
            title = "Profil & Pilih Peran",
            onBackClick = { navController.popBackStack() }
        )

        if (uiState.isLoading && !uiState.hasLoaded) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = ProfilBiru)
            }
            return@Column
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (isLocked) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF0F7FF)),
                    border = BorderStroke(1.dp, ProfilBorder)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = null,
                            tint = Color(0xFF045DDA),
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Form profiling telah dikunci oleh dosen pengampu. Data profil hanya dapat dilihat.",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF045DDA)
                        )
                    }
                }
            }

            // ---- Avatar & Nama ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                RemoteAvatarImage(
                    rawUrl = uiState.avatarLink ?: currentUser?.avatarLink,
                    contentDescription = "Foto Profil Mahasiswa",
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(ProfilBiruMuda)
                        .clickable(enabled = !isLocked && !uiState.isUploadingAvatar) {
                            avatarPicker.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
                        }
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "Foto profil",
                        tint = ProfilBiru,
                        modifier = Modifier.size(42.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = uiState.name.ifBlank { currentUser?.name ?: "Mahasiswa" },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = ProfilLabel
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (uiState.isUploadingAvatar) {
                            "Mengunggah foto..."
                        } else {
                            "Upload Your Best Look!"
                        },
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (isLocked) ProfilMuted else ProfilBiru,
                        modifier = Modifier.clickable(enabled = !isLocked && !uiState.isUploadingAvatar) {
                            avatarPicker.launch(arrayOf("image/jpeg", "image/png", "image/webp"))
                        }
                    )
                }
            }

            // ---- Nama ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Nama", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = { profilingViewModel.updateName(it) },
                    readOnly = isLocked,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ProfilFieldShape,
                    colors = profilFieldColors(),
                    textStyle = TextStyle(fontSize = 15.sp),
                    placeholder = { Text("Nama Kamu siapa?", fontSize = 14.sp) }
                )
            }

            // ---- Email (read-only) ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Email", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
                OutlinedTextField(
                    value = uiState.email.ifBlank { currentUser?.email.orEmpty() },
                    onValueChange = {},
                    readOnly = true,
                    enabled = false,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ProfilFieldShape,
                    colors = profilFieldColors(),
                    textStyle = TextStyle(fontSize = 15.sp)
                )
            }

            // ---- NIM / Angkatan ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("NIM / Angkatan", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
                OutlinedTextField(
                    value = uiState.nim,
                    onValueChange = { profilingViewModel.updateNim(it) },
                    readOnly = isLocked,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ProfilFieldShape,
                    colors = profilFieldColors(),
                    textStyle = TextStyle(fontSize = 15.sp),
                    placeholder = { Text("21/471001/SV/19001", fontSize = 14.sp) }
                )
                val nimHelperText = when {
                    nimStatus.empty -> "Format NIM UGM: 21/471001/SV/19001"
                    nimStatus.valid -> "Format NIM valid • Angkatan ${nimStatus.angkatan}"
                    else -> "Gunakan format NIM UGM: 21/471001/SV/19001"
                }
                val nimHelperColor = when {
                    nimStatus.empty -> ProfilMuted
                    nimStatus.valid -> ProfilGreen
                    else -> ProfilAmber
                }
                Text(
                    text = nimHelperText,
                    fontSize = 11.sp,
                    fontWeight = if (nimStatus.empty) FontWeight.Normal else FontWeight.Medium,
                    color = nimHelperColor
                )
            }

            // ---- Role Utama ----
            RoleDropdownField(
                label = "Role utama",
                selectedRole = role1,
                options = uiState.roles,
                enabled = !isLocked,
                placeholder = "Pilih Role Utama",
                onRoleSelected = { profilingViewModel.selectRole1(it.id) }
            )

            // ---- Role Kedua (Bypass vs Wajib/Opsional) ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Role kedua", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
                    if (isRole2Required && role2 == null) {
                        Text(
                            text = "Wajib",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ProfilBiru,
                            modifier = Modifier
                                .background(Color(0xFFE6F2FF), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }

                if (isBypass) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = ProfilFieldShape,
                        color = Color(0xFFF8FAFC),
                        border = BorderStroke(1.dp, ProfilBorder)
                    ) {
                        Text(
                            text = "Gabisa ambil role kedua :(",
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            color = Color(0xFF64748B),
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 15.dp)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(modifier = Modifier.weight(1f)) {
                            RoleDropdownField(
                                label = null,
                                selectedRole = role2,
                                options = uiState.roles.filter { it.id != uiState.role1Id },
                                enabled = !isLocked,
                                placeholder = "Pilih Role Kedua",
                                onRoleSelected = { profilingViewModel.selectRole2(it.id) }
                            )
                        }
                        if (role2 != null && !isRole2Required && !isLocked) {
                            IconButton(
                                onClick = { profilingViewModel.selectRole2(null) }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Hapus pilihan role ke-2",
                                    tint = ProfilMuted
                                )
                            }
                        }
                    }
                }
            }

            // ---- Portofolio ----
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Portofolio", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
                OutlinedTextField(
                    value = uiState.portfolioLink,
                    onValueChange = { profilingViewModel.updatePortfolioLink(it) },
                    readOnly = isLocked,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = ProfilFieldShape,
                    colors = profilFieldColors(),
                    textStyle = TextStyle(fontSize = 15.sp),
                    placeholder = { Text("https://github.com/...", fontSize = 14.sp) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    val validationError = profilingViewModel.validateProfileStep()
                    if (validationError != null) {
                        profilingViewModel.setValidationError(validationError)
                    } else {
                        navController.navigate("skillset")
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ProfilBiru,
                    contentColor = Color.White
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Selanjutnya",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun RoleDropdownField(
    label: String?,
    selectedRole: RoleDto?,
    options: List<RoleDto>,
    enabled: Boolean,
    placeholder: String,
    onRoleSelected: (RoleDto) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (label != null) {
            Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = ProfilLabel)
        }

        Box(modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = selectedRole?.let { StudentLogicUtils.roleShortLabel(it.code, it.name) }.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = enabled,
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = ProfilFieldShape,
                colors = profilFieldColors(),
                textStyle = TextStyle(fontSize = 15.sp),
                placeholder = { Text(placeholder, fontSize = 14.sp) },
                trailingIcon = {
                    Icon(
                        imageVector = Icons.Default.UnfoldMore,
                        contentDescription = null,
                        tint = ProfilMuted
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
                        text = {
                            Text(
                                text = StudentLogicUtils.roleShortLabel(option.code, option.name),
                                color = ProfilLabel
                            )
                        },
                        onClick = {
                            onRoleSelected(option)
                            expanded = false
                        }
                    )
                }
            }

            if (enabled) {
                Spacer(
                    modifier = Modifier
                        .matchParentSize()
                        .clickable { expanded = true }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SkillsetScreen(
    navController: NavController,
    profilingViewModel: ProfilingViewModel,
    onProfileSaved: () -> Unit = {}
) {
    val uiState by profilingViewModel.uiState.collectAsState()
    val isLocked = uiState.config?.isLocked == true
    val isBypass = uiState.config?.isBypass == true || uiState.config?.role2Status == "disabled"

    val role1 = uiState.roles.firstOrNull { it.id == uiState.role1Id }
    val role2 = if (!isBypass) uiState.roles.firstOrNull { it.id == uiState.role2Id } else null

    var activeSlot by remember(role1?.id, role2?.id) { mutableStateOf(1) }
    val currentSlot = if (activeSlot == 2 && role2 != null) 2 else 1
    val activeRole = if (currentSlot == 2) role2 else role1

    var showConfirmDialog by remember { mutableStateOf(false) }
    var showSuccessDialog by remember { mutableStateOf<String?>(null) }

    if (showConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showConfirmDialog = false },
            title = { Text("Yakin nihh?", fontWeight = FontWeight.Bold, color = ProfilLabel) },
            text = {
                Text("Pastikan data profil, pilihan role, dan skillset kamu sudah sesuai sebelum disimpan.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmDialog = false
                        profilingViewModel.submitProfile { eval ->
                            val roleTag = eval?.recommendedRole?.let {
                                StudentLogicUtils.roleDisplayTag(it.code, it.name)
                            }
                            showSuccessDialog = if (roleTag != null) {
                                "Rekomendasi awal sistem: $roleTag. Cek tab Hasil Role untuk status tim PAD kamu!"
                            } else {
                                "Data profil dan skillset kamu berhasil disimpan."
                            }
                            onProfileSaved()
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilBiru)
                ) {
                    Text("Simpan!")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmDialog = false }) {
                    Text("Batal")
                }
            }
        )
    }

    if (showSuccessDialog != null) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text(
                    text = "Yeay! Profile Kamu Tersimpan",
                    fontWeight = FontWeight.Bold,
                    color = ProfilLabel
                )
            },
            text = { Text(showSuccessDialog.orEmpty()) },
            confirmButton = {
                Button(
                    onClick = {
                        showSuccessDialog = null
                        navController.navigate("hasil_role") {
                            popUpTo("dashboard") { saveState = false }
                            launchSingleTop = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilBiru)
                ) {
                    Text("Lihat Hasil Role")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopAppBar(
            title = {
                Text(
                    text = "Skillset Form",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold
                )
            },
            navigationIcon = {
                IconButton(onClick = { navController.popBackStack() }) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Kembali",
                        tint = Color.White
                    )
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = ProfilBiru)
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (activeRole == null) {
                Text(
                    text = "Role utama belum dipilih. Silakan lengkapi Profil terlebih dahulu.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 14.sp
                )
                return@Column
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Wih! Kerenn kamu pilih",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ProfilLabel,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = StudentLogicUtils.roleShortLabel(activeRole.code, activeRole.name),
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp,
                    color = ProfilBiru,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "sebagai role pilihan kamu!",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = ProfilLabel,
                    textAlign = TextAlign.Center
                )
            }

            if (role2 != null && role1 != null) {
                val count1 = role1.skills.count { it.id in uiState.selectedSkillIds }
                val count2 = role2.skills.count { it.id in uiState.selectedSkillIds }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoleSwitchButton(
                        text = "Role 1: ${StudentLogicUtils.roleShortLabel(role1.code, role1.name)} ($count1)",
                        selected = currentSlot == 1,
                        onClick = { activeSlot = 1 },
                        modifier = Modifier.weight(1f)
                    )
                    RoleSwitchButton(
                        text = "Role 2: ${StudentLogicUtils.roleShortLabel(role2.code, role2.name)} ($count2)",
                        selected = currentSlot == 2,
                        onClick = { activeSlot = 2 },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            val skillGroups = remember(activeRole) {
                StudentLogicUtils.groupRoleSkills(activeRole)
            }

            if (skillGroups.isEmpty()) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, ProfilBiru)
                ) {
                    Text(
                        text = "Belum ada item skillset terdaftar untuk role ini.",
                        color = ProfilMuted,
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    )
                }
            } else {
                skillGroups.forEach { group ->
                    Text(
                        text = group.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = ProfilLabel
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.5.dp, ProfilBiru)
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            group.skills.forEachIndexed { idx, skill ->
                                if (idx > 0) {
                                    HorizontalDivider(color = Color(0xFFD8E8FC))
                                }
                                val checked = skill.id in uiState.selectedSkillIds
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable(enabled = !isLocked) {
                                            profilingViewModel.toggleSkill(skill.id)
                                        }
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        enabled = !isLocked,
                                        onCheckedChange = { profilingViewModel.toggleSkill(skill.id) },
                                        colors = CheckboxDefaults.colors(checkedColor = ProfilBiru)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = skill.name,
                                        color = ProfilLabel,
                                        fontSize = 14.sp,
                                        fontStyle = FontStyle.Italic
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (!uiState.errorMessage.isNullOrBlank()) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            if (role2 != null && currentSlot == 1) {
                OutlinedButton(
                    onClick = { activeSlot = 2 },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, ProfilBiru),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ProfilBiru)
                ) {
                    Text(
                        text = "Lanjut Skill Role 2: ${StudentLogicUtils.roleShortLabel(role2.code, role2.name)}",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = { showConfirmDialog = true },
                    enabled = !isLocked && !uiState.isSubmitting,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ProfilBiru),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Menyimpan...", fontSize = 15.sp)
                    } else {
                        Text(
                            text = if (isLocked) "Terkunci" else "Simpan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                TextButton(
                    onClick = { profilingViewModel.clearSkillsForRole(activeRole.id) },
                    enabled = !isLocked && !uiState.isSubmitting
                ) {
                    Text("Clear", color = ProfilBiru, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun RoleSwitchButton(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.heightIn(min = 42.dp),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) ProfilBiru else Color.White,
            contentColor = if (selected) Color.White else ProfilLabel
        ),
        border = if (selected) null else BorderStroke(1.dp, ProfilBorder)
    ) {
        Text(
            text = text,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.Center
        )
    }
}
