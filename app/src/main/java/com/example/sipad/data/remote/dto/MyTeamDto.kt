package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MyTeamDataDto(
    @SerializedName("has_team")
    val hasTeam: Boolean = false,

    @SerializedName("final_role")
    val finalRole: RoleSummaryDto? = null,

    @SerializedName("team")
    val team: TeamDto? = null
)

data class TeamDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("team_type")
    val teamType: String = "internal",

    @SerializedName("is_locked")
    val isLocked: Boolean = false,

    @SerializedName("supervisor")
    val supervisor: TeamSupervisorDto? = null,

    @SerializedName("project")
    val project: TeamProjectDto? = null,

    @SerializedName("members")
    val members: List<TeamMemberDto> = emptyList()
)

data class TeamMemberDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("nim")
    val nim: String? = null,

    @SerializedName("avatar_link")
    val avatarLink: String? = null,

    @SerializedName("portfolio_link")
    val portfolioLink: String? = null,

    @SerializedName("final_role")
    val finalRole: RoleSummaryDto? = null
)

data class TeamSupervisorDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null,

    @SerializedName("role")
    val role: String? = null,

    @SerializedName("role_label")
    val roleLabel: String? = null
)

data class TeamProjectDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("description")
    val description: String? = null,

    @SerializedName("associate")
    val associate: String? = null,

    @SerializedName("owner_display_name")
    val ownerDisplayName: String? = null,

    @SerializedName("owner")
    val owner: ProjectOwnerDto? = null
)

data class ProjectOwnerDto(
    @SerializedName("id")
    val id: Int? = null,

    @SerializedName("name")
    val name: String? = null,

    @SerializedName("email")
    val email: String? = null
)
