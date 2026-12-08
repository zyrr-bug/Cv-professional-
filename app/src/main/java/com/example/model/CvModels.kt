package com.example.model

import java.util.UUID

data class ExperienceEntry(
    val id: String = UUID.randomUUID().toString(),
    val role: String = "",
    val company: String = "",
    val location: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val isCurrent: Boolean = false,
    val highlights: String = ""
)

data class EducationEntry(
    val id: String = UUID.randomUUID().toString(),
    val degree: String = "",
    val institution: String = "",
    val location: String = "",
    val startYear: String = "",
    val endYear: String = "",
    val details: String = ""
)

data class SkillEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val level: String = "Core"
)

data class LanguageEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val proficiency: String = "Fluent"
)

data class CertificationEntry(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val issuer: String = "",
    val year: String = ""
)

data class ProjectEntry(
    val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val role: String = "",
    val link: String = "",
    val description: String = ""
)

data class CvData(
    val id: Long = 0L,
    val cvTitle: String = "Untitled CV",
    val templateId: String = "swiss_executive",
    val accentColorHex: String = "#1E3A5F",
    val fullName: String = "",
    val jobTitle: String = "",
    val email: String = "",
    val phone: String = "",
    val location: String = "",
    val website: String = "",
    val summary: String = "",
    val photoPath: String? = null,
    val experiences: List<ExperienceEntry> = emptyList(),
    val education: List<EducationEntry> = emptyList(),
    val skills: List<SkillEntry> = emptyList(),
    val languages: List<LanguageEntry> = emptyList(),
    val certifications: List<CertificationEntry> = emptyList(),
    val projects: List<ProjectEntry> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun completionPercent(): Int {
        var score = 0
        if (fullName.isNotBlank()) score += 15
        if (jobTitle.isNotBlank()) score += 10
        if (email.isNotBlank() || phone.isNotBlank()) score += 15
        if (summary.isNotBlank()) score += 15
        if (experiences.any { it.role.isNotBlank() || it.company.isNotBlank() }) score += 20
        if (education.any { it.degree.isNotBlank() || it.institution.isNotBlank() }) score += 15
        if (skills.isNotEmpty()) score += 10
        return score.coerceIn(0, 100)
    }

    fun displayFileName(): String {
        val base = fullName.ifBlank { cvTitle }.ifBlank { "My_CV" }
        val sanitized = base.trim().replace(Regex("[^A-Za-z0-9_\\-]+"), "_")
        return "${sanitized}_CV.pdf"
    }
}
