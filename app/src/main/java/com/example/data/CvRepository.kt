package com.example.data

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.example.data.local.CustomTemplateDao
import com.example.data.local.CustomTemplateEntity
import com.example.data.local.CvDao
import com.example.data.local.CvProfileEntity
import com.example.model.CvData
import com.example.model.CvFontPreset
import com.example.model.CvLayoutStyle
import com.example.model.CvTemplate
import com.example.model.UploadedTemplatePayload
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

class CvRepository(
    private val context: Context,
    private val cvDao: CvDao,
    private val customTemplateDao: CustomTemplateDao
) {
    val allCvs: Flow<List<CvData>> = cvDao.observeAllCvs().map { list ->
        list.map { it.toDomain() }
    }

    val customTemplates: Flow<List<CvTemplate>> = customTemplateDao.observeAllTemplates().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun getCvById(id: Long): CvData? = withContext(Dispatchers.IO) {
        cvDao.getCvById(id)?.toDomain()
    }

    suspend fun saveCv(cv: CvData): Long = withContext(Dispatchers.IO) {
        val updated = cv.copy(updatedAt = System.currentTimeMillis())
        cvDao.upsertCv(updated.toEntity())
    }

    suspend fun duplicateCv(cv: CvData): Long = withContext(Dispatchers.IO) {
        val copy = cv.copy(
            id = 0L,
            cvTitle = "${cv.cvTitle.ifBlank { cv.fullName.ifBlank { "Untitled" } }} (Copy)",
            updatedAt = System.currentTimeMillis()
        )
        cvDao.upsertCv(copy.toEntity())
    }

    suspend fun deleteCv(id: Long) = withContext(Dispatchers.IO) {
        cvDao.deleteCvById(id)
    }

    suspend fun saveCustomTemplate(template: CvTemplate) = withContext(Dispatchers.IO) {
        val id = template.id.ifBlank { "custom_${UUID.randomUUID().toString().take(8)}" }
        val finalTemplate = template.copy(
            id = id,
            isCustomUploaded = true,
            createdAt = if (template.createdAt == 0L) System.currentTimeMillis() else template.createdAt
        )
        customTemplateDao.upsertTemplate(finalTemplate.toEntity())
    }

    suspend fun deleteCustomTemplate(id: String) = withContext(Dispatchers.IO) {
        customTemplateDao.deleteTemplateById(id)
    }

    suspend fun copyPickedImageToAppStorage(uri: Uri, folderName: String): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetDir = File(context.filesDir, folderName).apply { mkdirs() }
                val destFile = File(targetDir, "img_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                destFile.absolutePath
            }.getOrNull()
        }

    suspend fun importTemplateFromFileUri(uri: Uri): Result<CvTemplate> =
        withContext(Dispatchers.IO) {
            runCatching {
                val mimeType = context.contentResolver.getType(uri).orEmpty()
                val fileName = resolveFileName(uri) ?: "Custom Template"

                if (mimeType.startsWith("image/")) {
                    val savedImage = copyPickedImageToAppStorage(uri, "template_headers")
                        ?: error("Could not read selected image file.")
                    val cleanTitle = fileName.substringBeforeLast('.')
                        .replace('_', ' ')
                        .replace('-', ' ')
                        .trim()
                        .ifBlank { "Custom Letterhead" }
                    val template = CvTemplate(
                        id = "custom_${UUID.randomUUID().toString().take(8)}",
                        name = cleanTitle.take(32),
                        category = "Uploaded",
                        description = "Uploaded custom header image applied to Creative Studio layout.",
                        layoutStyle = CvLayoutStyle.CREATIVE_STUDIO,
                        fontPreset = CvFontPreset.SANS_CLEAN,
                        defaultAccentHex = "#1E3A5F",
                        headerImagePath = savedImage,
                        showPhotoSlot = true,
                        isCustomUploaded = true,
                        createdAt = System.currentTimeMillis()
                    )
                    customTemplateDao.upsertTemplate(template.toEntity())
                    return@runCatching template
                }

                val text = context.contentResolver.openInputStream(uri)?.bufferedReader()?.use {
                    it.readText()
                } ?: error("Unable to read template file.")

                val payload: UploadedTemplatePayload = CvJsonCodec.decodeTemplatePayload(text)
                    ?: error("Invalid template JSON. Expected fields like name, layoutStyle, fontPreset, defaultAccentHex.")

                val layout = CvLayoutStyle.entries.firstOrNull {
                    it.name.equals(payload.layoutStyle, ignoreCase = true)
                } ?: CvLayoutStyle.SWISS_EXECUTIVE

                val font = CvFontPreset.entries.firstOrNull {
                    it.name.equals(payload.fontPreset, ignoreCase = true)
                } ?: CvFontPreset.SANS_CLEAN

                val validHex = if (Regex("^#[0-9A-Fa-f]{6}$").matches(payload.defaultAccentHex)) {
                    payload.defaultAccentHex
                } else {
                    "#1E3A5F"
                }

                val template = CvTemplate(
                    id = "custom_${UUID.randomUUID().toString().take(8)}",
                    name = payload.name.ifBlank { fileName.substringBeforeLast('.') }.take(32),
                    category = payload.category.ifBlank { "Uploaded" },
                    description = payload.description.ifBlank { "Imported from JSON template file." },
                    layoutStyle = layout,
                    fontPreset = font,
                    defaultAccentHex = validHex,
                    headerImagePath = null,
                    showPhotoSlot = payload.showPhotoSlot,
                    isCustomUploaded = true,
                    createdAt = System.currentTimeMillis()
                )
                customTemplateDao.upsertTemplate(template.toEntity())
                template
            }
        }

    private fun resolveFileName(uri: Uri): String? {
        return context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIdx >= 0 && cursor.moveToFirst()) cursor.getString(nameIdx) else null
        }
    }

    private fun CvProfileEntity.toDomain(): CvData = CvData(
        id = id,
        cvTitle = cvTitle,
        templateId = templateId,
        accentColorHex = accentColorHex,
        fullName = fullName,
        jobTitle = jobTitle,
        email = email,
        phone = phone,
        location = location,
        website = website,
        summary = summary,
        photoPath = photoPath,
        experiences = CvJsonCodec.decodeExperiences(experiencesJson),
        education = CvJsonCodec.decodeEducation(educationJson),
        skills = CvJsonCodec.decodeSkills(skillsJson),
        languages = CvJsonCodec.decodeLanguages(languagesJson),
        certifications = CvJsonCodec.decodeCertifications(certificationsJson),
        projects = CvJsonCodec.decodeProjects(projectsJson),
        updatedAt = updatedAt
    )

    private fun CvData.toEntity(): CvProfileEntity = CvProfileEntity(
        id = id,
        cvTitle = cvTitle,
        templateId = templateId,
        accentColorHex = accentColorHex,
        fullName = fullName,
        jobTitle = jobTitle,
        email = email,
        phone = phone,
        location = location,
        website = website,
        summary = summary,
        photoPath = photoPath,
        experiencesJson = CvJsonCodec.encodeExperiences(experiences),
        educationJson = CvJsonCodec.encodeEducation(education),
        skillsJson = CvJsonCodec.encodeSkills(skills),
        languagesJson = CvJsonCodec.encodeLanguages(languages),
        certificationsJson = CvJsonCodec.encodeCertifications(certifications),
        projectsJson = CvJsonCodec.encodeProjects(projects),
        updatedAt = updatedAt
    )

    private fun CustomTemplateEntity.toDomain(): CvTemplate = CvTemplate(
        id = id,
        name = name,
        category = category,
        description = description,
        layoutStyle = CvLayoutStyle.entries.firstOrNull { it.name == layoutStyle }
            ?: CvLayoutStyle.SWISS_EXECUTIVE,
        fontPreset = CvFontPreset.entries.firstOrNull { it.name == fontPreset }
            ?: CvFontPreset.SANS_CLEAN,
        defaultAccentHex = defaultAccentHex,
        headerImagePath = headerImagePath,
        showPhotoSlot = showPhotoSlot,
        isCustomUploaded = true,
        createdAt = createdAt
    )

    private fun CvTemplate.toEntity(): CustomTemplateEntity = CustomTemplateEntity(
        id = id,
        name = name,
        category = category,
        description = description,
        layoutStyle = layoutStyle.name,
        fontPreset = fontPreset.name,
        defaultAccentHex = defaultAccentHex,
        headerImagePath = headerImagePath,
        showPhotoSlot = showPhotoSlot,
        createdAt = createdAt
    )
}
