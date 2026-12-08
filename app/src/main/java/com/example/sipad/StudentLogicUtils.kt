package com.example.sipad

import com.example.sipad.data.remote.dto.RoleDto
import com.example.sipad.data.remote.dto.SkillDto

data class NimStatus(
    val empty: Boolean,
    val valid: Boolean,
    val angkatan: String?
)

data class SkillCategoryGroup(
    val title: String,
    val skills: List<SkillDto>
)

private data class SkillCategoryRule(
    val title: String,
    val pattern: Regex
)

object StudentLogicUtils {

    /**
     * Strict UGM NIM regex matching `App\Rules\NimFormat` and `SIPAD_FE/resources/js/student/utils.js`:
     * 2 digits / 6 digits / 2 letters / 5 digits (e.g. 21/471001/SV/19001).
     */
    val NIM_REGEX = Regex("^\\d{2}/\\d{6}/[A-Za-z]{2}/\\d{5}$")

    const val NIM_INVALID_MESSAGE =
        "Format NIM tidak valid. Format yang benar: 12/123456/SV/12345 (2 digit angka/6 digit angka/2 huruf/5 digit angka)."

    fun parseNimStatus(nim: String?): NimStatus {
        val trimmed = nim?.trim().orEmpty()
        if (trimmed.isEmpty()) {
            return NimStatus(empty = true, valid = false, angkatan = null)
        }
        val valid = NIM_REGEX.matches(trimmed)
        val angkatan = if (valid) "20${trimmed.take(2)}" else null
        return NimStatus(empty = false, valid = valid, angkatan = angkatan)
    }

    fun normalizeRoleCode(codeOrName: String?): String {
        val raw = codeOrName?.trim()?.uppercase().orEmpty()
        return when {
            raw == "PM" || raw.contains("PROJECT") || raw.contains("MANAGER") -> "PM"
            raw == "UIUX" || raw.contains("UI/UX") || raw.contains("UI") && raw.contains("UX") -> "UIUX"
            raw == "FE" || raw.contains("FRONT") -> "FE"
            raw == "BE" || raw.contains("BACK") -> "BE"
            raw.isEmpty() -> "UIUX"
            else -> raw
        }
    }

    fun roleShortLabel(code: String?, fallbackName: String = ""): String {
        return when (normalizeRoleCode(code?.takeIf { it.isNotBlank() } ?: fallbackName)) {
            "PM" -> "Project Manager"
            "UIUX" -> "UI/UX"
            "FE" -> "FrontEnd Dev"
            "BE" -> "BackEnd Dev"
            else -> fallbackName.ifBlank { code.orEmpty().ifBlank { "Role" } }
        }
    }

    fun roleFullTitle(code: String?, fallbackName: String = ""): String {
        return when (normalizeRoleCode(code?.takeIf { it.isNotBlank() } ?: fallbackName)) {
            "PM" -> "Project Manager"
            "UIUX" -> "UI/UX Designer"
            "FE" -> "Frontend Developer"
            "BE" -> "Backend Developer"
            else -> fallbackName.ifBlank { code.orEmpty().ifBlank { "Role" } }
        }
    }

    fun roleDisplayTag(code: String?, fallbackName: String = ""): String {
        return when (normalizeRoleCode(code?.takeIf { it.isNotBlank() } ?: fallbackName)) {
            "UIUX" -> "UI/UX"
            "PM" -> "Project Manager"
            "FE" -> "Front End"
            "BE" -> "Back End"
            else -> fallbackName.ifBlank { code.orEmpty().ifBlank { "-" } }
        }
    }

    fun roleTableLabel(code: String?, fallbackName: String = ""): String {
        return when (normalizeRoleCode(code?.takeIf { it.isNotBlank() } ?: fallbackName)) {
            "UIUX" -> "UI/UX"
            "PM" -> "Project Manager"
            "FE" -> "Frontend"
            "BE" -> "Backend"
            else -> fallbackName.ifBlank { code.orEmpty().ifBlank { "-" } }
        }
    }

    private val categorySchemas: Map<String, List<SkillCategoryRule>> = mapOf(
        "UIUX" to listOf(
            SkillCategoryRule(
                title = "Tools Design yang akan digunakan?",
                pattern = Regex("figma|adobe|xd|protopie|framer|sketch|canva|tool", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "UI Design skills yang dikuasai?",
                pattern = Regex("ui design|prototyp|grid|auto-layout|typography|color|micro-interaction|component library|visual", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "UX & Research skills yang dikuasai?",
                pattern = Regex("ux|research|interview|usability|journey|persona|wirefram|ia\\b", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Collaboration & Feasibility skills?",
                pattern = Regex("handoff|zeplin|dev mode|html|css|collab|feasib", RegexOption.IGNORE_CASE)
            )
        ),
        "PM" to listOf(
            SkillCategoryRule(
                title = "Metodologi yang digunakan?",
                pattern = Regex("agile|scrum|kanban|waterfall|method", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Tools yang dikuasai?",
                pattern = Regex("jira|trello|clickup|linear|notion|gantt|asana|tool", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Manajemen & Dokumentasi skills?",
                pattern = Regex("prd|brd|sprint|backlog|risk|mitig|estimat|manajemen|dokumentasi", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Soft Skills yang dimiliki?",
                pattern = Regex("stakeholder|communication|conflict|leadership|soft|team", RegexOption.IGNORE_CASE)
            )
        ),
        "FE" to listOf(
            SkillCategoryRule(
                title = "Core Technology yang dikuasai?",
                pattern = Regex("html|css3|tailwind|javascript|typescript|core", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Framework / Library yang dikuasai?",
                pattern = Regex("react|vue|next|nuxt|angular|svelte|bootstrap|framework|library", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "State & Data Management?",
                pattern = Regex("state|redux|zustand|context|rest|api|graphql|data|fetch|axios", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Tooling & Optimization skills?",
                pattern = Regex("git|performance|responsive|optim|tool|version|vite|webpack", RegexOption.IGNORE_CASE)
            )
        ),
        "BE" to listOf(
            SkillCategoryRule(
                title = "Bahasa & Framework yang dikuasai?",
                pattern = Regex("node|express|nest|python|fastapi|django|php|laravel|go\\b|java\\b|framework|bahasa", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "Database skills?",
                pattern = Regex("database|db\\b|sql|mysql|postgres|mongo|nosql|schema|orm|prisma|eloquent|sequelize", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "API & Keamanan skills?",
                pattern = Regex("api|rest|oauth|jwt|sanctum|auth|security|rate|keamanan", RegexOption.IGNORE_CASE)
            ),
            SkillCategoryRule(
                title = "DevOps & Infrastructure skills?",
                pattern = Regex("docker|container|ci/cd|ci-cd|pipeline|git|devops|infra|linux|nginx", RegexOption.IGNORE_CASE)
            )
        )
    )

    /**
     * Groups a RoleDto's skills into the exact same categories as `SIPAD_FE/resources/js/student/skills.js`.
     */
    fun groupRoleSkills(role: RoleDto?): List<SkillCategoryGroup> {
        if (role == null || role.skills.isEmpty()) return emptyList()

        val code = normalizeRoleCode(role.code.ifBlank { role.name })
        val rules = categorySchemas[code].orEmpty()
        val buckets = rules.map { it.title to mutableListOf<SkillDto>() }
        val otherSkills = mutableListOf<SkillDto>()

        for (skill in role.skills) {
            val matchedIndex = rules.indexOfFirst { it.pattern.containsMatchIn(skill.name) }
            if (matchedIndex >= 0) {
                buckets[matchedIndex].second.add(skill)
            } else {
                otherSkills.add(skill)
            }
        }

        val groups = buckets
            .filter { it.second.isNotEmpty() }
            .map { SkillCategoryGroup(title = it.first, skills = it.second) }
            .toMutableList()

        if (otherSkills.isNotEmpty()) {
            groups.add(SkillCategoryGroup(title = "Keahlian Lainnya?", skills = otherSkills))
        }

        return groups
    }

    /**
     * Combines complaint reason + detailed description into the exact format used by SIPAD_FE:
     * `"Alasan: <reason>\n\n<details>"`.
     */
    fun buildCombinedComplaintDescription(reason: String, details: String): String {
        val cleanReason = reason.trim()
        val cleanDetails = details.trim()
        return when {
            cleanReason.isNotEmpty() && cleanDetails.isNotEmpty() ->
                "Alasan: $cleanReason\n\n$cleanDetails"
            cleanReason.isNotEmpty() -> cleanReason
            else -> cleanDetails
        }
    }

    /**
     * Parses a stored complaint description back into (reason, details),
     * matching `parseComplaintText()` in `SIPAD_FE/resources/js/student/utils.js`.
     */
    fun parseComplaintText(rawDescription: String?): Pair<String, String> {
        val raw = rawDescription?.trim().orEmpty()
        if (raw.isEmpty()) return "-" to "-"

        val lines = raw.split(Regex("\\r?\\n"))
        val firstLine = lines.firstOrNull()?.trim().orEmpty()
        val alasanPrefix = Regex("^Alasan:\\s*", RegexOption.IGNORE_CASE)
        if (alasanPrefix.containsMatchIn(firstLine)) {
            val reason = firstLine.replaceFirst(alasanPrefix, "").trim().ifEmpty { "-" }
            val details = lines.drop(1).joinToString("\n").trim().ifEmpty { reason }
            return reason to details
        }

        val shortReason = if (raw.length > 56) "${raw.take(56).trim()}..." else raw
        return shortReason to raw
    }
}
