package com.example.sipad

import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.example.sipad.data.remote.dto.ComplaintDto
import com.example.sipad.data.remote.dto.TeammateDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

private data class SelectedEvidence(
    val uri: Uri,
    val name: String,
    val mimeType: String
)

private val PengaduanBlue = Color(0xFF0773DF)
private val PengaduanLabel = Color(0xFF486284)
private val PengaduanHint = Color(0xFF5F7693)
private val PengaduanBorder = Color(0xFF83B9EF)
private val PengaduanFieldShape = RoundedCornerShape(10.dp)

private val PengaduanInputStyle = TextStyle(
    fontSize = 15.sp,
    color = Color(0xFF181C1F)
)

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 14.sp,
        fontWeight = FontWeight.Bold,
        color = PengaduanLabel
    )
}

@Composable
private fun pengaduanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PengaduanBlue,
    unfocusedBorderColor = PengaduanBlue,
    disabledBorderColor = PengaduanBorder,
    focusedLeadingIconColor = PengaduanBlue,
    unfocusedLeadingIconColor = PengaduanBlue,
    disabledLeadingIconColor = PengaduanBorder,
    focusedTextColor = Color(0xFF181C1F),
    unfocusedTextColor = Color(0xFF181C1F),
    disabledTextColor = PengaduanHint,
    focusedPlaceholderColor = PengaduanHint.copy(alpha = 0.7f),
    unfocusedPlaceholderColor = PengaduanHint.copy(alpha = 0.7f),
    disabledPlaceholderColor = PengaduanHint.copy(alpha = 0.7f),
    cursorColor = PengaduanBlue
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PengaduanTopBar(onBackClick: () -> Unit) {
    TopAppBar(
        title = {
            Text(
                text = "Pengaduan Tim",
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
        colors = TopAppBarDefaults.topAppBarColors(containerColor = PengaduanBlue)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaduanScreen(
    navController: NavController,
    complaintViewModel: ComplaintViewModel
) {
    val context = LocalContext.current
    val uiState by complaintViewModel.uiState.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()

    var selectedTeammate by remember { mutableStateOf<TeammateDto?>(null) }
    var expandedTeammate by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf(false) }
    var selectedFile by remember { mutableStateOf<SelectedEvidence?>(null) }
    var historyOpen by remember { mutableStateOf(false) }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult

        val mimeType = context.contentResolver.getType(uri).orEmpty()
        if (mimeType !in listOf("image/jpeg", "image/jpg", "image/png", "application/pdf")) {
            Toast.makeText(
                context,
                "Format berkas bukti harus JPG, JPEG, PNG, atau PDF.",
                Toast.LENGTH_SHORT
            ).show()
            return@rememberLauncherForActivityResult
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
        } ?: "Bukti_pengaduan"

        selectedFile = SelectedEvidence(
            uri = uri,
            name = fileName,
            mimeType = mimeType
        )
        complaintViewModel.clearMessages()
    }

    LaunchedEffect(Unit) {
        complaintViewModel.loadComplaintContext(force = true)
    }

    LaunchedEffect(uiState.successMessage) {
        val message = uiState.successMessage
        if (message != null) {
            selectedTeammate = null
            expandedTeammate = false
            reason = ""
            description = ""
            confirmation = false
            selectedFile = null
            historyOpen = true

            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            complaintViewModel.clearMessages()
        }
    }

    val noTeam = !uiState.teammatesError.isNullOrBlank()
    val formEnabled = !noTeam && !uiState.isSubmitting

    val clearForm = {
        selectedTeammate = null
        reason = ""
        description = ""
        confirmation = false
        selectedFile = null
        complaintViewModel.clearMessages()
    }

    val openPicker = {
        documentPicker.launch(arrayOf("image/jpeg", "image/png", "application/pdf"))
    }

    Scaffold(
        containerColor = Color.White,
        topBar = {
            PengaduanTopBar(onBackClick = { navController.popBackStack() })
        }
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Pengaduan",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = PengaduanLabel
            )

            if (noTeam) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F8FF)),
                    border = BorderStroke(1.dp, PengaduanBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = uiState.teammatesError.orEmpty(),
                            fontSize = 13.sp,
                            color = PengaduanLabel
                        )
                        TextButton(onClick = { navController.navigate("hasil_role") }) {
                            Text(
                                text = "Cek status Tim di Hasil Role ->",
                                color = PengaduanBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // ---- Nama Anggota ----
            FieldLabel("Nama Anggota")

            ExposedDropdownMenuBox(
                expanded = expandedTeammate && uiState.teammates.isNotEmpty() && formEnabled,
                onExpandedChange = {
                    if (formEnabled && !uiState.isLoading && uiState.teammates.isNotEmpty()) {
                        expandedTeammate = !expandedTeammate
                    }
                }
            ) {
                OutlinedTextField(
                    value = selectedTeammate?.let { it.name ?: it.email }.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = formEnabled && !uiState.isLoading && uiState.teammates.isNotEmpty()
                        ),
                    enabled = formEnabled && !uiState.isLoading && uiState.teammates.isNotEmpty(),
                    shape = PengaduanFieldShape,
                    colors = pengaduanFieldColors(),
                    textStyle = PengaduanInputStyle,
                    placeholder = { Text("Pilih Nama Anggota", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.PersonAdd, contentDescription = null) },
                    singleLine = true
                )

                ExposedDropdownMenu(
                    expanded = expandedTeammate,
                    onDismissRequest = { expandedTeammate = false },
                    modifier = Modifier.background(Color.White)
                ) {
                    uiState.teammates.forEach { teammate ->
                        val roleTag = teammate.role?.let {
                            StudentLogicUtils.roleDisplayTag(it.code, it.name)
                        }
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(
                                        text = teammate.name ?: teammate.email ?: "Mahasiswa",
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF181C1F)
                                    )
                                    Text(
                                        text = buildString {
                                            append(teammate.nim ?: "-")
                                            if (!roleTag.isNullOrBlank()) {
                                                append(" • $roleTag")
                                            }
                                        },
                                        fontSize = 12.sp,
                                        color = PengaduanHint
                                    )
                                }
                            },
                            onClick = {
                                selectedTeammate = teammate
                                expandedTeammate = false
                                complaintViewModel.clearMessages()
                            }
                        )
                    }
                }
            }

            if (uiState.isLoading) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth(),
                    color = PengaduanBlue
                )
            }

            // ---- NIM Anggota ----
            FieldLabel("NIM Anggota")
            OutlinedTextField(
                value = selectedTeammate?.nim.orEmpty(),
                onValueChange = {},
                readOnly = true,
                enabled = false,
                modifier = Modifier.fillMaxWidth(),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle,
                placeholder = { Text("NIM Anggota", fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Badge, contentDescription = null) },
                singleLine = true
            )

            // ---- Alasan pengaduan ----
            FieldLabel("Alasan pengaduan")
            OutlinedTextField(
                value = reason,
                onValueChange = {
                    reason = it
                    complaintViewModel.clearMessages()
                },
                enabled = formEnabled,
                modifier = Modifier.fillMaxWidth(),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle,
                placeholder = { Text("Alasan pengaduan", fontSize = 14.sp) },
                leadingIcon = {
                    Icon(Icons.AutoMirrored.Filled.Assignment, contentDescription = null)
                },
                singleLine = true
            )

            // ---- File Bukti (single evidence_file matching ComplaintController::store) ----
            FieldLabel("File Bukti")
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(
                        BorderStroke(1.dp, if (formEnabled) PengaduanBlue else PengaduanBorder),
                        PengaduanFieldShape
                    )
                    .clickable(enabled = formEnabled) { openPicker() }
                    .padding(start = 14.dp, end = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = if (formEnabled) PengaduanBlue else PengaduanBorder
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    text = selectedFile?.name ?: "File Bukti (JPG, PNG, PDF)",
                    fontSize = 14.sp,
                    fontStyle = if (selectedFile == null) FontStyle.Italic else FontStyle.Normal,
                    color = if (selectedFile == null) PengaduanHint else Color(0xFF181C1F),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (selectedFile != null) {
                    IconButton(
                        onClick = { selectedFile = null },
                        enabled = formEnabled
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Hapus file bukti",
                            tint = PengaduanHint
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 48.dp, height = 36.dp)
                        .background(
                            if (formEnabled) PengaduanBlue else PengaduanBorder,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable(enabled = formEnabled) { openPicker() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FileUpload,
                        contentDescription = "Pilih file bukti",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Text(
                text = "Format: JPG, JPEG, PNG, PDF. Maksimal 10 MB.",
                fontSize = 12.sp,
                color = PengaduanHint
            )

            // ---- Deskripsi lanjut ----
            FieldLabel("Deskripsi lanjut")
            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    complaintViewModel.clearMessages()
                },
                enabled = formEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 140.dp),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle,
                placeholder = { Text("Tuliskan kronologi lengkap pengaduan...", fontSize = 14.sp) },
                minLines = 5
            )

            // ---- Konfirmasi ----
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = formEnabled) { confirmation = !confirmation },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = confirmation,
                    enabled = formEnabled,
                    onCheckedChange = { confirmation = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = PengaduanBlue,
                        uncheckedColor = PengaduanBlue
                    )
                )
                Text(
                    text = "Semua bukti dan alasan yang saya kirimkan merupakan benar apa adanya",
                    fontSize = 13.sp,
                    fontStyle = FontStyle.Italic,
                    color = PengaduanLabel,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            // ---- Simpan + Clear ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        val teammate = selectedTeammate
                        val file = selectedFile
                        val combined = StudentLogicUtils.buildCombinedComplaintDescription(reason, description)

                        when {
                            teammate == null -> Toast.makeText(
                                context,
                                "Silakan pilih anggota tim yang dilaporkan.",
                                Toast.LENGTH_SHORT
                            ).show()

                            reason.isBlank() -> Toast.makeText(
                                context,
                                "Alasan pengaduan wajib diisi.",
                                Toast.LENGTH_SHORT
                            ).show()

                            combined.length < 5 -> Toast.makeText(
                                context,
                                "Deskripsi pengaduan minimal 5 karakter.",
                                Toast.LENGTH_SHORT
                            ).show()

                            combined.length > 2000 -> Toast.makeText(
                                context,
                                "Deskripsi pengaduan maksimal 2000 karakter.",
                                Toast.LENGTH_SHORT
                            ).show()

                            file == null -> Toast.makeText(
                                context,
                                "Berkas bukti pengaduan wajib dilampirkan.",
                                Toast.LENGTH_SHORT
                            ).show()

                            !confirmation -> Toast.makeText(
                                context,
                                "Silakan centang pernyataan konfirmasi.",
                                Toast.LENGTH_SHORT
                            ).show()

                            else -> {
                                coroutineScope.launch {
                                    try {
                                        val bytes = withContext(Dispatchers.IO) {
                                            context.contentResolver
                                                .openInputStream(file.uri)
                                                ?.use { it.readBytes() }
                                                ?: throw Exception("Gagal membaca file ${file.name}")
                                        }

                                        if (bytes.size > 10 * 1024 * 1024) {
                                            throw Exception("File ${file.name} melebihi batas 10 MB.")
                                        }

                                        val requestBody = bytes.toRequestBody(
                                            file.mimeType.toMediaTypeOrNull()
                                        )
                                        val part = MultipartBody.Part.createFormData(
                                            "evidence_file",
                                            file.name,
                                            requestBody
                                        )

                                        complaintViewModel.submitComplaint(
                                            reportedId = teammate.userId,
                                            reason = reason.trim(),
                                            details = description.trim(),
                                            evidenceFile = part
                                        )
                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            e.message ?: "Gagal memproses berkas bukti.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = formEnabled,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PengaduanBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Mengirim...", fontSize = 15.sp)
                    } else {
                        Text("Simpan", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                TextButton(
                    onClick = clearForm,
                    enabled = !uiState.isSubmitting
                ) {
                    Text(
                        text = "Clear",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PengaduanBlue
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // ---- Collapsible Riwayat Pengaduan Saya ----
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { historyOpen = !historyOpen },
                shape = RoundedCornerShape(10.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, PengaduanBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Riwayat Pengaduan Saya (${uiState.complaints.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PengaduanLabel
                    )
                    Icon(
                        imageVector = if (historyOpen) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = PengaduanBlue
                    )
                }
            }

            if (historyOpen) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, PengaduanBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (uiState.complaints.isEmpty()) {
                            Text(
                                text = "Belum ada pengaduan yang Anda kirim.",
                                fontSize = 13.sp,
                                color = PengaduanHint,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        } else {
                            uiState.complaints.forEach { complaint ->
                                ComplaintHistoryCard(complaint)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComplaintHistoryCard(complaint: ComplaintDto) {
    val (parsedReason, parsedDetails) = remember(complaint.description) {
        StudentLogicUtils.parseComplaintText(complaint.description)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFAFBFD)),
        border = BorderStroke(1.dp, PengaduanBorder.copy(alpha = 0.7f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Terlapor: ${complaint.reported?.name ?: "-"}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = PengaduanLabel,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = if (complaint.isReviewed) "Sudah Ditinjau" else "Menunggu Tinjauan",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (complaint.isReviewed) Color(0xFF308242) else PengaduanBlue,
                    modifier = Modifier
                        .background(
                            if (complaint.isReviewed) Color(0xFFDDF3E4) else Color(0xFFE6F2FF),
                            RoundedCornerShape(4.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }

            if (!complaint.reported?.nim.isNullOrBlank()) {
                Text(
                    text = complaint.reported?.nim.orEmpty(),
                    fontSize = 11.sp,
                    color = PengaduanHint
                )
            }

            Text(
                text = "Alasan: $parsedReason",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF181C1F)
            )

            if (parsedDetails.isNotBlank() && parsedDetails != parsedReason) {
                Text(
                    text = parsedDetails,
                    fontSize = 12.sp,
                    color = Color(0xFF3F4F63),
                    lineHeight = 17.sp
                )
            }
        }
    }
}
