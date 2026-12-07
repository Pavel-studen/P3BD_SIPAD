package com.example.sipad

import android.net.Uri
import android.provider.OpenableColumns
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
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.*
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import android.widget.Toast

private data class SelectedEvidence(
    val uri: Uri,
    val name: String,
    val mimeType: String
)

// Warna & gaya mengikuti desain "Pengaduan Tim".
private val PengaduanBlue = Color(0xFF0675DD)
private val PengaduanLabel = Color(0xFF46608C)
private val PengaduanHint = Color(0xFF5B6B80)
private val PengaduanFieldShape = RoundedCornerShape(12.dp)

private val PengaduanInputStyle = TextStyle(
    fontSize = 18.sp,
    fontStyle = FontStyle.Italic,
    color = PengaduanHint
)

@Composable
private fun FieldLabel(text: String) {
    Text(
        text = text,
        fontSize = 18.sp,
        fontWeight = FontWeight.SemiBold,
        color = PengaduanLabel
    )
}

@Composable
private fun pengaduanFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = PengaduanBlue,
    unfocusedBorderColor = PengaduanBlue,
    disabledBorderColor = PengaduanBlue.copy(alpha = 0.4f),
    focusedLeadingIconColor = PengaduanBlue,
    unfocusedLeadingIconColor = PengaduanBlue,
    disabledLeadingIconColor = PengaduanBlue.copy(alpha = 0.4f),
    focusedTextColor = PengaduanHint,
    unfocusedTextColor = PengaduanHint,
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
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = PengaduanBlue
        )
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

    var selectedTeammate by remember {
        mutableStateOf<com.example.sipad.data.remote.dto.TeammateDto?>(null)
    }

    var expandedTeammate by remember { mutableStateOf(false) }
    var reason by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var confirmation by remember { mutableStateOf(false) }
    var selectedFiles by remember {
        mutableStateOf<List<SelectedEvidence>>(emptyList())
    }

    val documentPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        val newFiles = uris.mapNotNull { uri ->
            val mimeType = context.contentResolver.getType(uri)
                ?: return@mapNotNull null

            if (
                mimeType !in listOf(
                    "image/jpeg",
                    "image/png",
                    "application/pdf"
                )
            ) {
                return@mapNotNull null
            }

            val fileName = context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    cursor.getString(
                        cursor.getColumnIndexOrThrow(
                            OpenableColumns.DISPLAY_NAME
                        )
                    )
                } else {
                    null
                }
            } ?: "Bukti_pengaduan"

            SelectedEvidence(
                uri = uri,
                name = fileName,
                mimeType = mimeType
            )
        }

        selectedFiles = (selectedFiles + newFiles)
            .distinctBy { it.uri }
    }

    LaunchedEffect(Unit) {
        complaintViewModel.loadTeammates()
    }

    LaunchedEffect(uiState.successMessage) {
        val message = uiState.successMessage

        if (message != null) {
            // Reset formulir setelah pengaduan berhasil dikirim.
            selectedTeammate = null
            expandedTeammate = false
            reason = ""
            description = ""
            confirmation = false
            selectedFiles = emptyList()

            // Tampilkan notifikasi sementara.
            Toast.makeText(
                context,
                message,
                Toast.LENGTH_SHORT
            ).show()

            // Hapus pesan sukses dari UI state.
            complaintViewModel.clearMessages()
        }
    }

    val formEnabled = !uiState.isSubmitting

    val clearForm = {
        selectedTeammate = null
        reason = ""
        description = ""
        confirmation = false
        selectedFiles = emptyList()
        complaintViewModel.clearMessages()
    }

    val openPicker = {
        documentPicker.launch(
            arrayOf("image/jpeg", "image/png", "application/pdf")
        )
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
                .padding(horizontal = 20.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = "Pengaduan",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = PengaduanLabel
            )

            Spacer(Modifier.height(16.dp))

            // ---- Nama Anggota ----
            FieldLabel("Nama Anggota")

            ExposedDropdownMenuBox(
                expanded = expandedTeammate && uiState.teammates.isNotEmpty(),
                onExpandedChange = {
                    if (!uiState.isLoading && uiState.teammates.isNotEmpty()) {
                        expandedTeammate = !expandedTeammate
                    }
                }
            ) {
                OutlinedTextField(
                    value = selectedTeammate?.name.orEmpty(),
                    onValueChange = {},
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(
                            type = ExposedDropdownMenuAnchorType.PrimaryNotEditable,
                            enabled = true
                        ),
                    enabled = !uiState.isLoading && uiState.teammates.isNotEmpty(),
                    shape = PengaduanFieldShape,
                    colors = pengaduanFieldColors(),
                    textStyle = PengaduanInputStyle,
                    placeholder = {
                        Text("Pilih nama anggota", style = PengaduanInputStyle)
                    },
                    leadingIcon = {
                        Icon(Icons.Default.PersonAdd, contentDescription = null)
                    },
                    singleLine = true
                )

                ExposedDropdownMenu(
                    expanded = expandedTeammate,
                    onDismissRequest = { expandedTeammate = false }
                ) {
                    uiState.teammates.forEach { teammate ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(teammate.name)
                                    Text(
                                        teammate.role ?: "Mahasiswa",
                                        style = MaterialTheme.typography.bodySmall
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

            if (uiState.teammates.isEmpty() && !uiState.isLoading) {
                Text(
                    text = "Daftar rekan satu tim belum tersedia.",
                    color = MaterialTheme.colorScheme.error,
                    fontSize = 13.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            // ---- NIM Anggota (otomatis) ----
            FieldLabel("NIM Anggota")

            OutlinedTextField(
                value = selectedTeammate?.nim.orEmpty(),
                onValueChange = {},
                readOnly = true,
                modifier = Modifier.fillMaxWidth(),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle,
                placeholder = {
                    Text("NIM terisi otomatis", style = PengaduanInputStyle)
                },
                leadingIcon = {
                    Icon(Icons.Default.Badge, contentDescription = null)
                },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            // ---- Alasan pengaduan ----
            FieldLabel("Alasan pengaduan")

            OutlinedTextField(
                value = reason,
                onValueChange = {
                    reason = it
                    complaintViewModel.clearMessages()
                },
                modifier = Modifier.fillMaxWidth(),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle,
                placeholder = {
                    Text("Masukkan alasan pengaduan", style = PengaduanInputStyle)
                },
                leadingIcon = {
                    Icon(
                        Icons.AutoMirrored.Filled.Assignment,
                        contentDescription = null
                    )
                },
                singleLine = true
            )

            Spacer(Modifier.height(8.dp))

            // ---- File Bukti ----
            FieldLabel("File Bukti")

            val fileSummary = when (selectedFiles.size) {
                0 -> null
                1 -> selectedFiles.first().name
                else -> "${selectedFiles.size} file dipilih"
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .border(BorderStroke(1.dp, PengaduanBlue), PengaduanFieldShape)
                    .clickable(enabled = formEnabled) { openPicker() }
                    .padding(start = 16.dp, end = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.Description,
                    contentDescription = null,
                    tint = PengaduanBlue
                )

                Spacer(Modifier.width(16.dp))

                Text(
                    text = fileSummary ?: "Pilih file bukti (JPG, PNG, PDF)",
                    style = PengaduanInputStyle,
                    color = if (fileSummary == null) {
                        PengaduanHint.copy(alpha = 0.7f)
                    } else {
                        PengaduanHint
                    },
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                if (selectedFiles.isNotEmpty()) {
                    IconButton(
                        onClick = { selectedFiles = emptyList() },
                        enabled = formEnabled
                    ) {
                        Icon(
                            Icons.Default.Close,
                            contentDescription = "Hapus semua file",
                            tint = PengaduanHint
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(width = 68.dp, height = 40.dp)
                        .background(PengaduanBlue, RoundedCornerShape(20.dp))
                        .clickable(enabled = formEnabled) { openPicker() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.FileUpload,
                        contentDescription = "Unggah file bukti",
                        tint = Color.White
                    )
                }
            }

            // Jika file lebih dari satu, tampilkan daftar agar bisa dihapus satu per satu.
            if (selectedFiles.size > 1) {
                selectedFiles.forEach { file ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = file.name,
                            fontSize = 14.sp,
                            fontStyle = FontStyle.Italic,
                            color = PengaduanHint,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = {
                                selectedFiles = selectedFiles.filter {
                                    it.uri != file.uri
                                }
                            },
                            enabled = formEnabled
                        ) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = "Hapus ${file.name}",
                                tint = PengaduanHint
                            )
                        }
                    }
                }
            }

            Text(
                text = "Format: JPG, JPEG, PNG, PDF. Maksimal 10 MB per file.",
                fontSize = 12.sp,
                color = PengaduanHint
            )

            Spacer(Modifier.height(8.dp))

            // ---- Deskripsi lanjut ----
            FieldLabel("Deskripsi lanjut")

            OutlinedTextField(
                value = description,
                onValueChange = {
                    description = it
                    complaintViewModel.clearMessages()
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 180.dp),
                shape = PengaduanFieldShape,
                colors = pengaduanFieldColors(),
                textStyle = PengaduanInputStyle.copy(
                    fontStyle = FontStyle.Normal
                ),
                placeholder = {
                    Text(
                        "Jelaskan pengaduan secara terperinci...",
                        style = PengaduanInputStyle
                    )
                },
                minLines = 6
            )

            Spacer(Modifier.height(12.dp))

            // ---- Konfirmasi ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Checkbox(
                    checked = confirmation,
                    onCheckedChange = { confirmation = it },
                    colors = CheckboxDefaults.colors(
                        checkedColor = PengaduanBlue,
                        uncheckedColor = PengaduanBlue
                    )
                )

                Text(
                    text = "Semua bukti dan alasan yang saya kirimkan merupakan benar adanya",
                    fontSize = 17.sp,
                    fontStyle = FontStyle.Italic,
                    color = PengaduanHint,
                    modifier = Modifier.padding(start = 4.dp)
                )
            }

            // ---- Pesan error ----
            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(Modifier.height(12.dp))

            // ---- Simpan + Clear ----
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        val teammate = selectedTeammate

                        when {
                            teammate == null -> {
                                Toast.makeText(
                                    context,
                                    "Silakan pilih anggota tim terlebih dahulu.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            reason.isBlank() -> {
                                Toast.makeText(
                                    context,
                                    "Alasan pengaduan wajib diisi.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            description.trim().length < 5 -> {
                                Toast.makeText(
                                    context,
                                    "Deskripsi minimal 5 karakter.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            selectedFiles.isEmpty() -> {
                                Toast.makeText(
                                    context,
                                    "Silakan pilih minimal satu bukti pengaduan.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            !confirmation -> {
                                Toast.makeText(
                                    context,
                                    "Silakan centang pernyataan konfirmasi.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }

                            else -> {
                                coroutineScope.launch {
                                    try {
                                        val parts = withContext(Dispatchers.IO) {
                                            selectedFiles.map { file ->
                                                val bytes = context.contentResolver
                                                    .openInputStream(file.uri)
                                                    ?.use { it.readBytes() }
                                                    ?: throw Exception(
                                                        "Gagal membaca file ${file.name}"
                                                    )

                                                if (bytes.size > 10 * 1024 * 1024) {
                                                    throw Exception(
                                                        "File ${file.name} melebihi 10 MB."
                                                    )
                                                }

                                                val requestBody = bytes.toRequestBody(
                                                    file.mimeType.toMediaTypeOrNull()
                                                )

                                                MultipartBody.Part.createFormData(
                                                    "evidence_files[]",
                                                    file.name,
                                                    requestBody
                                                )
                                            }
                                        }

                                        complaintViewModel.submitComplaint(
                                            teamMemberId = teammate.teamMemberId,
                                            reason = reason.trim(),
                                            description = description.trim(),
                                            evidenceFiles = parts
                                        )

                                    } catch (e: Exception) {
                                        Toast.makeText(
                                            context,
                                            e.message ?: "Gagal memproses bukti pengaduan.",
                                            Toast.LENGTH_LONG
                                        ).show()
                                    }
                                }
                            }
                        }
                    },
                    enabled = formEnabled,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PengaduanBlue,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(64.dp)
                ) {
                    if (uiState.isSubmitting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            strokeWidth = 2.dp,
                            color = Color.White
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Mengirim...", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    } else {
                        Text("Simpan", fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                TextButton(
                    onClick = clearForm,
                    enabled = formEnabled,
                    modifier = Modifier.padding(start = 8.dp)
                ) {
                    Text(
                        "Clear",
                        fontSize = 20.sp,
                        color = PengaduanBlue
                    )
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}