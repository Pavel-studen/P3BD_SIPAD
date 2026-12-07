package com.example.sipad.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MyTeamDataDto(
    @SerializedName("has_team")
    val hasTeam: Boolean,

    @SerializedName("final_role")
    val finalRole: TeamRoleDto?,

    @SerializedName("team")
    val team: TeamDto?
)

data class TeamRoleDto(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("code")
    val code: String,

    @SerializedName("name")
    val name: String
)

data class TeamDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("team_type")
    val teamType: String,

    @SerializedName("is_locked")
    val isLocked: Boolean,

    @SerializedName("supervisor")
    val supervisor: TeamSupervisorDto?,

    @SerializedName("project")
    val project: TeamProjectDto?,

    @SerializedName("members")
    val members: List<TeamMemberDto>
)

data class TeamMemberDto(
    @SerializedName("id")
    val id: Int,

    @SerializedName("user_id")
    val userId: Int?,

    @SerializedName("name")
    val name: String,

    @SerializedName("email")
    val email: String?,

    @SerializedName("nim")
    val nim: String,

    @SerializedName("avatar_link")
    val avatarLink: String?,

    @SerializedName("portfolio_link")
    val portfolioLink: String?,

    @SerializedName("final_role")
    val finalRole: TeamRoleDto?,

    @SerializedName("official_role")
    val officialRole: String,

    @SerializedName("is_me")
    val isMe: Boolean
)

data class TeamSupervisorDto(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("name")
    val name: String?
)

data class TeamProjectDto(
    @SerializedName("id")
    val id: Int?,

    @SerializedName("title")
    val title: String?,

    @SerializedName("partner")
    val partner: String?
)
