package com.example.sipad

import com.example.sipad.data.remote.ApiErrorParser
import com.example.sipad.data.remote.dto.ApiResponse
import com.example.sipad.data.remote.dto.ComplaintDto
import com.example.sipad.data.remote.dto.MyTeamDataDto
import com.example.sipad.data.remote.dto.ProfilingDataDto
import com.example.sipad.data.remote.dto.RoleDto
import com.example.sipad.data.remote.dto.SkillDto
import com.example.sipad.data.remote.dto.TeammatesDataDto
import com.example.sipad.data.remote.dto.UserDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StudentLogicUtilsTest {

    private val gson = Gson()

    @Test
    fun `parseNimStatus validates UGM NIM format identically to NimFormat`() {
        val empty = StudentLogicUtils.parseNimStatus("   ")
        assertTrue(empty.empty)
        assertFalse(empty.valid)
        assertNull(empty.angkatan)

        val valid = StudentLogicUtils.parseNimStatus("21/471001/SV/19001")
        assertFalse(valid.empty)
        assertTrue(valid.valid)
        assertEquals("2021", valid.angkatan)

        val invalid = StudentLogicUtils.parseNimStatus("565845")
        assertFalse(invalid.empty)
        assertFalse(invalid.valid)
        assertNull(invalid.angkatan)
    }

    @Test
    fun `normalizeRoleCode and display helpers match SIPAD_FE utils`() {
        assertEquals("PM", StudentLogicUtils.normalizeRoleCode("Project Manager"))
        assertEquals("UIUX", StudentLogicUtils.normalizeRoleCode("UI/UX Designer"))
        assertEquals("FE", StudentLogicUtils.normalizeRoleCode("Front-End Developer"))
        assertEquals("BE", StudentLogicUtils.normalizeRoleCode("Back-End Developer"))

        assertEquals("Project Manager", StudentLogicUtils.roleShortLabel("PM"))
        assertEquals("UI/UX", StudentLogicUtils.roleShortLabel("UIUX"))
        assertEquals("FrontEnd Dev", StudentLogicUtils.roleShortLabel("FE"))
        assertEquals("BackEnd Dev", StudentLogicUtils.roleShortLabel("BE"))
    }

    @Test
    fun `groupRoleSkills categorizes skills dynamically matching skills_js`() {
        val role = RoleDto(
            id = 2,
            code = "UIUX",
            name = "UI/UX Designer",
            skills = listOf(
                SkillDto(1, 2, "Figma / UI Design System", null, null),
                SkillDto(2, 2, "Typography & Color Hierarchy", null, null),
                SkillDto(3, 2, "Usability Testing", null, null),
                SkillDto(4, 2, "Design Handoff", null, null),
                SkillDto(5, 2, "Custom Workshop Skill", null, null)
            ),
            createdAt = null,
            updatedAt = null
        )

        val groups = StudentLogicUtils.groupRoleSkills(role)
        assertEquals(5, groups.size)
        assertEquals("Tools Design yang akan digunakan?", groups[0].title)
        assertEquals("UI Design skills yang dikuasai?", groups[1].title)
        assertEquals("UX & Research skills yang dikuasai?", groups[2].title)
        assertEquals("Collaboration & Feasibility skills?", groups[3].title)
        assertEquals("Keahlian Lainnya?", groups[4].title)
    }

    @Test
    fun `complaint description builder and parser roundtrip cleanly`() {
        val combined = StudentLogicUtils.buildCombinedComplaintDescription(
            reason = "Suka ilang ilangan",
            details = "Tidak menghadiri sprint selama 2 pekan."
        )
        assertEquals("Alasan: Suka ilang ilangan\n\nTidak menghadiri sprint selama 2 pekan.", combined)

        val (reason, details) = StudentLogicUtils.parseComplaintText(combined)
        assertEquals("Suka ilang ilangan", reason)
        assertEquals("Tidak menghadiri sprint selama 2 pekan.", details)
    }

    @Test
    fun `ApiErrorParser extracts first Laravel validation error`() {
        val json = """
            {
                "status": "error",
                "message": "The given data was invalid.",
                "errors": {
                    "nim": ["Format NIM tidak valid."]
                }
            }
        """.trimIndent()

        assertEquals("Format NIM tidak valid.", ApiErrorParser.parseMessage(json, "Fallback"))
    }

    @Test
    fun `Gson deserializes exact SIPAD_FE student JSON responses`() {
        val meJson = """
            {
                "status": "success",
                "message": "OK",
                "data": {
                    "id": 10,
                    "name": "Aulia Rahman",
                    "nip": null,
                    "email": "mhs.uiux1@mail.ugm.ac.id",
                    "google_id_sub": null,
                    "user_role": "student",
                    "role": "student",
                    "role_label": "Mahasiswa",
                    "avatar_link": "http://localhost:8000/avatars/abc.jpg",
                    "status": "active",
                    "is_bypass": false,
                    "has_profile": true,
                    "is_locked": false,
                    "student_profile": {
                        "id": 4,
                        "nim": "21/471003/SV/19003",
                        "is_bypass": false,
                        "role_1_id": 2,
                        "role_2_id": 3,
                        "team_id": 1,
                        "portfolio_link": "https://github.com/sample"
                    }
                }
            }
        """.trimIndent()
        val meType = object : TypeToken<ApiResponse<UserDto>>() {}.type
        val meResp: ApiResponse<UserDto> = gson.fromJson(meJson, meType)
        assertEquals("student", meResp.data?.userRole)
        assertEquals("21/471003/SV/19003", meResp.data?.studentProfile?.nim)

        val myTeamJson = """
            {
                "status": "success",
                "message": "OK",
                "data": {
                    "has_team": true,
                    "final_role": {"id": 2, "code": "UIUX", "name": "UI/UX Designer"},
                    "team": {
                        "id": 1,
                        "team_type": "internal",
                        "is_locked": false,
                        "supervisor": {"id": 4, "name": "Dimas Asisten", "email": "asisten@mail.ugm.ac.id", "role": "assistant", "role_label": "Asisten Praktikum"},
                        "project": {
                            "id": 1,
                            "name": "Sistem Informasi PAD",
                            "description": "Proyek simulasi",
                            "associate": "Program Studi TRPL SV UGM",
                            "owner_display_name": "Dr. Ir. Budi Santoso, M.T.",
                            "owner": {"id": 2, "name": "Dr. Ir. Budi Santoso, M.T.", "email": "dosen@mail.ugm.ac.id"}
                        },
                        "members": [
                            {
                                "id": 3,
                                "user_id": 10,
                                "name": "Aulia Rahman",
                                "email": "mhs.uiux1@mail.ugm.ac.id",
                                "nim": "21/471003/SV/19003",
                                "avatar_link": null,
                                "portfolio_link": "https://github.com/sample",
                                "final_role": {"id": 2, "code": "UIUX", "name": "UI/UX Designer"}
                            }
                        ]
                    }
                }
            }
        """.trimIndent()
        val myTeamType = object : TypeToken<ApiResponse<MyTeamDataDto>>() {}.type
        val teamResp: ApiResponse<MyTeamDataDto> = gson.fromJson(myTeamJson, myTeamType)
        assertTrue(teamResp.data?.hasTeam == true)
        assertEquals("Sistem Informasi PAD", teamResp.data?.team?.project?.name)
        assertEquals("UIUX", teamResp.data?.team?.members?.first()?.finalRole?.code)

        val teammatesJson = """
            {
                "status": "success",
                "message": "OK",
                "data": {
                    "team_id": 1,
                    "team_type": "internal",
                    "teammates": [
                        {
                            "user_id": 11,
                            "name": "Bagas Saputra",
                            "email": "mhs.fe1@mail.ugm.ac.id",
                            "nim": "21/471005/SV/19005",
                            "role": {"id": 3, "code": "FE", "name": "Front-End Developer"}
                        }
                    ]
                }
            }
        """.trimIndent()
        val teammatesType = object : TypeToken<ApiResponse<TeammatesDataDto>>() {}.type
        val matesResp: ApiResponse<TeammatesDataDto> = gson.fromJson(teammatesJson, teammatesType)
        assertEquals(11, matesResp.data?.teammates?.first()?.userId)
        assertEquals("FE", matesResp.data?.teammates?.first()?.role?.code)

        val profilingJson = """
            {
                "status": "success",
                "message": "OK",
                "data": {
                    "config": {"is_bypass": true, "is_role_2_required": false, "allow_role_2": false, "role_2_status": "disabled", "is_locked": false},
                    "current_profile": {"nim": "21/471009/SV/19009", "role_1_id": 1, "role_2_id": null, "portfolio_link": null, "is_bypass": true, "selected_skill_ids": [1, 2]},
                    "roles": []
                }
            }
        """.trimIndent()
        val profilingType = object : TypeToken<ApiResponse<ProfilingDataDto>>() {}.type
        val profResp: ApiResponse<ProfilingDataDto> = gson.fromJson(profilingJson, profilingType)
        assertTrue(profResp.data?.config?.isBypass == true)
        assertEquals(listOf(1, 2), profResp.data?.currentProfile?.selectedSkillIds)

        val complaintsJson = """
            {
                "status": "success",
                "message": "OK",
                "data": [
                    {
                        "id": 7,
                        "team_id": 1,
                        "description": "Alasan: Telat\n\nSering absen",
                        "evidence_file_path": "complaints/ev.pdf",
                        "evidence_exists": true,
                        "evidence_download_url": "http://localhost:8000/api/complaints/7/evidence",
                        "reported": {"id": 11, "name": "Bagas Saputra", "email": "mhs.fe1@mail.ugm.ac.id", "nim": "21/471005/SV/19005"},
                        "is_reviewed": false,
                        "created_at": "2026-12-08T10:00:00Z"
                    }
                ]
            }
        """.trimIndent()
        val complaintsType = object : TypeToken<ApiResponse<List<ComplaintDto>>>() {}.type
        val compResp: ApiResponse<List<ComplaintDto>> = gson.fromJson(complaintsJson, complaintsType)
        assertNotNull(compResp.data?.firstOrNull())
        assertEquals(7, compResp.data?.first()?.id)
    }
}
