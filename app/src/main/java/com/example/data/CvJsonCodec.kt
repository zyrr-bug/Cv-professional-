package com.example.data

import com.example.model.CertificationEntry
import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.LanguageEntry
import com.example.model.ProjectEntry
import com.example.model.SkillEntry
import com.example.model.UploadedTemplatePayload
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory

object CvJsonCodec {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val expListAdapter = moshi.adapter<List<ExperienceEntry>>(
        Types.newParameterizedType(List::class.java, ExperienceEntry::class.java)
    )
    private val eduListAdapter = moshi.adapter<List<EducationEntry>>(
        Types.newParameterizedType(List::class.java, EducationEntry::class.java)
    )
    private val skillListAdapter = moshi.adapter<List<SkillEntry>>(
        Types.newParameterizedType(List::class.java, SkillEntry::class.java)
    )
    private val langListAdapter = moshi.adapter<List<LanguageEntry>>(
        Types.newParameterizedType(List::class.java, LanguageEntry::class.java)
    )
    private val certListAdapter = moshi.adapter<List<CertificationEntry>>(
        Types.newParameterizedType(List::class.java, CertificationEntry::class.java)
    )
    private val projListAdapter = moshi.adapter<List<ProjectEntry>>(
        Types.newParameterizedType(List::class.java, ProjectEntry::class.java)
    )
    private val templatePayloadAdapter = moshi.adapter(UploadedTemplatePayload::class.java)

    fun encodeExperiences(items: List<ExperienceEntry>): String = expListAdapter.toJson(items) ?: "[]"
    fun decodeExperiences(json: String): List<ExperienceEntry> =
        runCatching { expListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeEducation(items: List<EducationEntry>): String = eduListAdapter.toJson(items) ?: "[]"
    fun decodeEducation(json: String): List<EducationEntry> =
        runCatching { eduListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeSkills(items: List<SkillEntry>): String = skillListAdapter.toJson(items) ?: "[]"
    fun decodeSkills(json: String): List<SkillEntry> =
        runCatching { skillListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeLanguages(items: List<LanguageEntry>): String = langListAdapter.toJson(items) ?: "[]"
    fun decodeLanguages(json: String): List<LanguageEntry> =
        runCatching { langListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeCertifications(items: List<CertificationEntry>): String = certListAdapter.toJson(items) ?: "[]"
    fun decodeCertifications(json: String): List<CertificationEntry> =
        runCatching { certListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeProjects(items: List<ProjectEntry>): String = projListAdapter.toJson(items) ?: "[]"
    fun decodeProjects(json: String): List<ProjectEntry> =
        runCatching { projListAdapter.fromJson(json) }.getOrNull().orEmpty()

    fun encodeTemplatePayload(payload: UploadedTemplatePayload): String =
        templatePayloadAdapter.indent("  ").toJson(payload) ?: "{}"

    fun decodeTemplatePayload(json: String): UploadedTemplatePayload? =
        runCatching { templatePayloadAdapter.fromJson(json) }.getOrNull()
}
