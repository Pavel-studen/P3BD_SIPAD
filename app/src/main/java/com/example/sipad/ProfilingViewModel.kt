package com.example.sipad

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.sipad.data.remote.UnauthorizedException
import com.example.sipad.data.remote.dto.EvaluationDto
import com.example.sipad.data.remote.dto.ProfilingConfigDto
import com.example.sipad.data.remote.dto.RoleDto
import com.example.sipad.data.remote.dto.StoreProfileRequest
import com.example.sipad.data.remote.dto.SystemSettingsDto
import com.example.sipad.data.remote.dto.UserDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

data class ProfilingUiState(
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val isSubmitting: Boolean = false,
    val isUploadingAvatar: Boolean = false,
    val config: ProfilingConfigDto? = null,
    val roles: List<RoleDto> = emptyList(),
    val settings: SystemSettingsDto? = null,
    val name: String = "",
    val email: String = "",
    val nim: String = "",
    val role1Id: Int? = null,
    val role2Id: Int? = null,
    val portfolioLink: String = "",
    val selectedSkillIds: Set<Int> = emptySet(),
    val avatarLink: String? = null,
    val lastEvaluation: EvaluationDto? = null,
    val saveSuccessMessage: String? = null,
    val errorMessage: String? = null,
    val unauthorized: Boolean = false
)

class ProfilingViewModel(
    private val profilingRepository: ProfilingRepository,
    private val mahasiswaRepository: MahasiswaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfilingUiState())
    val uiState: StateFlow<ProfilingUiState> = _uiState.asStateFlow()

    fun loadProfiling(currentUser: UserDto? = null, force: Boolean = false) {
        val current = _uiState.value
        if (current.isLoading || (current.hasLoaded && !force)) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                errorMessage = null,
                unauthorized = false
            )

            val settingsResult = profilingRepository.getSystemSettings().getOrNull()

            profilingRepository.getProfilingConfig()
                .onSuccess { data ->
                    val profile = data.currentProfile
                    val resolvedName = profile?.name?.takeIf { it.isNotBlank() }
                        ?: currentUser?.name
                        ?: _uiState.value.name
                    val resolvedEmail = currentUser?.email ?: _uiState.value.email
                    val resolvedNim = profile?.nim
                        ?: currentUser?.studentProfile?.nim
                        ?: _uiState.value.nim
                    val isBypass = data.config.isBypass
                    val resolvedRole2 = if (isBypass) null else profile?.role2Id

                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        hasLoaded = true,
                        config = data.config,
                        roles = data.roles,
                        settings = settingsResult ?: _uiState.value.settings,
                        name = resolvedName,
                        email = resolvedEmail,
                        nim = resolvedNim,
                        role1Id = profile?.role1Id,
                        role2Id = resolvedRole2,
                        portfolioLink = profile?.portfolioLink.orEmpty(),
                        selectedSkillIds = profile?.selectedSkillIds.orEmpty().toSet(),
                        avatarLink = currentUser?.avatarLink ?: _uiState.value.avatarLink,
                        errorMessage = null
                    )

                    syncRoomCache(
                        nim = resolvedNim,
                        name = resolvedName,
                        email = resolvedEmail,
                        role1Id = profile?.role1Id,
                        role2Id = resolvedRole2,
                        roles = data.roles,
                        skillIds = profile?.selectedSkillIds.orEmpty().toSet(),
                        portfolioLink = profile?.portfolioLink,
                        avatarLink = currentUser?.avatarLink,
                        isLocked = data.config.isLocked
                    )
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Gagal memuat konfigurasi profiling.",
                        unauthorized = error is UnauthorizedException
                    )
                }
        }
    }

    fun updateName(value: String) {
        _uiState.value = _uiState.value.copy(name = value, errorMessage = null)
    }

    fun updateNim(value: String) {
        _uiState.value = _uiState.value.copy(nim = value, errorMessage = null)
    }

    fun selectRole1(roleId: Int) {
        val current = _uiState.value
        val nextRole2 = if (current.role2Id == roleId) null else current.role2Id
        _uiState.value = current.copy(
            role1Id = roleId,
            role2Id = nextRole2,
            errorMessage = null
        )
    }

    fun selectRole2(roleId: Int?) {
        _uiState.value = _uiState.value.copy(role2Id = roleId, errorMessage = null)
    }

    fun updatePortfolioLink(value: String) {
        _uiState.value = _uiState.value.copy(portfolioLink = value, errorMessage = null)
    }

    fun toggleSkill(skillId: Int) {
        val current = _uiState.value
        if (current.config?.isLocked == true) return
        val next = current.selectedSkillIds.toMutableSet()
        if (!next.add(skillId)) {
            next.remove(skillId)
        }
        _uiState.value = current.copy(selectedSkillIds = next, errorMessage = null)
    }

    fun clearSkillsForRole(roleId: Int) {
        val current = _uiState.value
        if (current.config?.isLocked == true) return
        val roleSkillIds = current.roles
            .firstOrNull { it.id == roleId }
            ?.skills
            ?.map { it.id }
            ?.toSet()
            .orEmpty()
        _uiState.value = current.copy(
            selectedSkillIds = current.selectedSkillIds - roleSkillIds,
            errorMessage = null
        )
    }

    fun validateProfileStep(): String? {
        val s = _uiState.value
        if (s.config?.isLocked == true) return null

        val cleanName = s.name.trim()
        if (cleanName.isEmpty()) return "Nama lengkap wajib diisi."
        if (cleanName.length > 128) return "Nama lengkap maksimal 128 karakter."

        val cleanNim = s.nim.trim()
        if (cleanNim.isEmpty()) return "NIM mahasiswa wajib diisi."
        if (!StudentLogicUtils.NIM_REGEX.matches(cleanNim)) {
            return StudentLogicUtils.NIM_INVALID_MESSAGE
        }

        if (s.role1Id == null) return "Pilihan role ke-1 wajib dipilih."

        val isBypass = s.config?.isBypass == true
        val isRole2Required = !isBypass && (s.config?.isRole2Required == true)
        if (isRole2Required && s.role2Id == null) {
            return "Pilihan role ke-2 wajib diisi sesuai pengaturan sistem."
        }
        if (!isBypass && s.role2Id != null && s.role2Id == s.role1Id) {
            return "Pilihan role 1 dan role 2 tidak boleh sama."
        }

        val portfolio = s.portfolioLink.trim()
        if (portfolio.isNotEmpty() &&
            !portfolio.startsWith("http://", ignoreCase = true) &&
            !portfolio.startsWith("https://", ignoreCase = true)
        ) {
            return "Format link portofolio tidak valid. Gunakan URL yang diawali http:// atau https://."
        }
        if (portfolio.length > 500) {
            return "Link portofolio maksimal 500 karakter."
        }

        return null
    }

    fun setValidationError(message: String) {
        _uiState.value = _uiState.value.copy(errorMessage = message)
    }

    fun clearFeedbackMessages() {
        _uiState.value = _uiState.value.copy(
            errorMessage = null,
            saveSuccessMessage = null
        )
    }

    fun uploadAvatar(part: MultipartBody.Part, onUploaded: () -> Unit = {}) {
        val current = _uiState.value
        if (current.config?.isLocked == true || current.isUploadingAvatar) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isUploadingAvatar = true, errorMessage = null)
            profilingRepository.uploadAvatar(part)
                .onSuccess { avatarUrl ->
                    _uiState.value = _uiState.value.copy(
                        isUploadingAvatar = false,
                        avatarLink = avatarUrl
                    )
                    onUploaded()
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isUploadingAvatar = false,
                        errorMessage = error.message ?: "Gagal mengunggah foto profil.",
                        unauthorized = error is UnauthorizedException
                    )
                }
        }
    }

    fun submitProfile(onSuccess: (EvaluationDto?) -> Unit) {
        val validationError = validateProfileStep()
        if (validationError != null) {
            _uiState.value = _uiState.value.copy(errorMessage = validationError)
            return
        }

        val s = _uiState.value
        val role1Id = s.role1Id ?: return
        val isBypass = s.config?.isBypass == true
        val effectiveRole2Id = if (isBypass) null else s.role2Id
        val portfolio = s.portfolioLink.trim().ifEmpty { null }

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isSubmitting = true,
                errorMessage = null,
                saveSuccessMessage = null
            )

            val request = StoreProfileRequest(
                name = s.name.trim(),
                nim = s.nim.trim(),
                role1Id = role1Id,
                role2Id = effectiveRole2Id,
                skillIds = s.selectedSkillIds.toList(),
                portfolioLink = portfolio
            )

            profilingRepository.storeProfile(request)
                .onSuccess { result ->
                    val evalRole = result.evaluation?.recommendedRole
                    val successMsg = if (evalRole != null) {
                        "Rekomendasi awal sistem: ${StudentLogicUtils.roleDisplayTag(evalRole.code, evalRole.name)}. Cek tab Hasil Role untuk status tim PAD kamu!"
                    } else {
                        "Data profil dan skillset kamu berhasil disimpan."
                    }

                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        lastEvaluation = result.evaluation,
                        saveSuccessMessage = successMsg
                    )

                    syncRoomCache(
                        nim = result.profile.nim ?: s.nim.trim(),
                        name = result.profile.name ?: s.name.trim(),
                        email = s.email,
                        role1Id = result.profile.role1Id,
                        role2Id = result.profile.role2Id,
                        roles = s.roles,
                        skillIds = result.profile.selectedSkillIds.orEmpty().toSet(),
                        portfolioLink = result.profile.portfolioLink,
                        avatarLink = s.avatarLink,
                        isLocked = result.evaluation?.isLocked == true
                    )

                    onSuccess(result.evaluation)
                }
                .onFailure { error ->
                    _uiState.value = _uiState.value.copy(
                        isSubmitting = false,
                        errorMessage = error.message ?: "Gagal menyimpan profil.",
                        unauthorized = error is UnauthorizedException
                    )
                }
        }
    }

    private suspend fun syncRoomCache(
        nim: String,
        name: String,
        email: String,
        role1Id: Int?,
        role2Id: Int?,
        roles: List<RoleDto>,
        skillIds: Set<Int>,
        portfolioLink: String?,
        avatarLink: String?,
        isLocked: Boolean
    ) {
        if (nim.isBlank()) return
        val role1Name = roles.firstOrNull { it.id == role1Id }?.name.orEmpty()
        val role2Name = roles.firstOrNull { it.id == role2Id }?.name.orEmpty()
        val angkatan = StudentLogicUtils.parseNimStatus(nim).angkatan.orEmpty()
        val skillNames = roles
            .flatMap { it.skills }
            .filter { it.id in skillIds }
            .joinToString(", ") { it.name }

        runCatching {
            mahasiswaRepository.insertMahasiswa(
                MahasiswaEntity(
                    nim = nim,
                    nama = name,
                    email = email,
                    angkatan = angkatan,
                    roleUtama = role1Name,
                    roleKedua = role2Name,
                    skillset = skillNames,
                    portfolioUri = portfolioLink,
                    fotoProfilUri = avatarLink,
                    hasSubmitted = role1Id != null,
                    isFinalized = isLocked
                )
            )
        }
    }

    fun reset() {
        _uiState.value = ProfilingUiState()
    }
}
