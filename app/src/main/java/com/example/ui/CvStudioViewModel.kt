package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CvRepository
import com.example.data.local.FolioCvDatabase
import com.example.model.CertificationEntry
import com.example.model.CvData
import com.example.model.CvFontPreset
import com.example.model.CvLayoutStyle
import com.example.model.CvTemplate
import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.LanguageEntry
import com.example.model.ProjectEntry
import com.example.model.SampleCvFactory
import com.example.model.SkillEntry
import com.example.model.TemplateCatalog
import com.example.pdf.CvPdfGenerator
import com.example.pdf.CvShareHelper
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface UiEvent {
    data class ShowMessage(val message: String) : UiEvent
    data class OpenEditor(val cvId: Long) : UiEvent
    data class OpenPreview(val cvId: Long) : UiEvent
}

class CvStudioViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: CvRepository

    init {
        val db = FolioCvDatabase.getInstance(application)
        repository = CvRepository(application.applicationContext, db.cvDao(), db.customTemplateDao())
    }

    val cvs: StateFlow<List<CvData>> = repository.allCvs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customTemplates: StateFlow<List<CvTemplate>> = repository.customTemplates
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTemplates: StateFlow<List<CvTemplate>> = combine(
        customTemplates
    ) { (custom) ->
        custom + TemplateCatalog.builtInTemplates
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        TemplateCatalog.builtInTemplates
    )

    private val _editorCv = MutableStateFlow(CvData())
    val editorCv: StateFlow<CvData> = _editorCv.asStateFlow()

    private val _isBusy = MutableStateFlow(false)
    val isBusy: StateFlow<Boolean> = _isBusy.asStateFlow()

    private val _events = MutableSharedFlow<UiEvent>()
    val events = _events.asSharedFlow()

    fun createNewCvAndOpen(
        useSample: Boolean,
        templateId: String = "swiss_executive",
        accentHex: String? = null
    ) {
        viewModelScope.launch {
            val resolvedTemplate = TemplateCatalog.resolveTemplate(templateId, customTemplates.value)
            val chosenAccent = accentHex ?: resolvedTemplate.defaultAccentHex
            val initial = if (useSample) {
                SampleCvFactory.createSampleCv(resolvedTemplate.id, chosenAccent)
            } else {
                CvData(
                    cvTitle = "My Professional CV",
                    templateId = resolvedTemplate.id,
                    accentColorHex = chosenAccent
                )
            }
            val newId = repository.saveCv(initial)
            val saved = initial.copy(id = newId)
            _editorCv.value = saved
            _events.emit(UiEvent.OpenEditor(newId))
        }
    }

    fun loadCvIntoEditor(cvId: Long) {
        viewModelScope.launch {
            val existing = repository.getCvById(cvId)
            if (existing != null) {
                _editorCv.value = existing
            }
        }
    }

    fun updateEditorCv(transform: (CvData) -> CvData) {
        _editorCv.update(transform)
    }

    fun saveEditorCv(openPreviewAfter: Boolean = false) {
        viewModelScope.launch {
            val current = _editorCv.value
            val normalizedTitle = current.cvTitle.ifBlank {
                current.fullName.ifBlank { "Untitled CV" }
            }
            val updated = current.copy(cvTitle = normalizedTitle)
            val savedId = repository.saveCv(updated)
            _editorCv.value = updated.copy(id = savedId)
            if (openPreviewAfter) {
                _events.emit(UiEvent.OpenPreview(savedId))
            } else {
                _events.emit(UiEvent.ShowMessage("CV saved"))
            }
        }
    }

    fun applyTemplateToEditor(template: CvTemplate) {
        _editorCv.update {
            it.copy(
                templateId = template.id,
                accentColorHex = template.defaultAccentHex
            )
        }
    }

    fun applyTemplateAndSave(cv: CvData, template: CvTemplate) {
        viewModelScope.launch {
            val updated = cv.copy(
                templateId = template.id,
                accentColorHex = template.defaultAccentHex
            )
            val id = repository.saveCv(updated)
            if (_editorCv.value.id == id || _editorCv.value.id == cv.id) {
                _editorCv.value = updated.copy(id = id)
            }
        }
    }

    fun updateAccentAndSave(cv: CvData, hex: String) {
        viewModelScope.launch {
            val updated = cv.copy(accentColorHex = hex)
            val id = repository.saveCv(updated)
            if (_editorCv.value.id == id || _editorCv.value.id == cv.id) {
                _editorCv.value = updated.copy(id = id)
            }
        }
    }

    fun duplicateCv(cv: CvData) {
        viewModelScope.launch {
            repository.duplicateCv(cv)
            _events.emit(UiEvent.ShowMessage("Created a copy of ${cv.cvTitle}"))
        }
    }

    fun deleteCv(cv: CvData) {
        viewModelScope.launch {
            repository.deleteCv(cv.id)
            _events.emit(UiEvent.ShowMessage("Deleted ${cv.cvTitle}"))
        }
    }

    fun importProfilePhoto(uri: Uri) {
        viewModelScope.launch {
            val savedPath = repository.copyPickedImageToAppStorage(uri, "profile_photos")
            if (savedPath != null) {
                _editorCv.update { it.copy(photoPath = savedPath) }
                _events.emit(UiEvent.ShowMessage("Profile photo added"))
            } else {
                _events.emit(UiEvent.ShowMessage("Could not load selected photo"))
            }
        }
    }

    fun removeProfilePhoto() {
        _editorCv.update { it.copy(photoPath = null) }
    }

    fun importTemplateFile(uri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val result = repository.importTemplateFromFileUri(uri)
            _isBusy.value = false
            result.onSuccess { template ->
                _events.emit(UiEvent.ShowMessage("Uploaded template \"${template.name}\""))
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage(err.message ?: "Template upload failed"))
            }
        }
    }

    fun createCustomTemplate(
        name: String,
        layoutStyle: CvLayoutStyle,
        fontPreset: CvFontPreset,
        accentHex: String,
        headerImageUri: Uri?,
        showPhotoSlot: Boolean
    ) {
        viewModelScope.launch {
            _isBusy.value = true
            val headerPath = headerImageUri?.let {
                repository.copyPickedImageToAppStorage(it, "template_headers")
            }
            val template = CvTemplate(
                id = "custom_${UUID.randomUUID().toString().take(8)}",
                name = name.trim().ifBlank { "My Custom Template" },
                category = "Uploaded",
                description = "Custom ${layoutStyle.label} template with ${fontPreset.label} typography.",
                layoutStyle = layoutStyle,
                fontPreset = fontPreset,
                defaultAccentHex = accentHex,
                headerImagePath = headerPath,
                showPhotoSlot = showPhotoSlot,
                isCustomUploaded = true,
                createdAt = System.currentTimeMillis()
            )
            repository.saveCustomTemplate(template)
            _isBusy.value = false
            _events.emit(UiEvent.ShowMessage("Saved template \"${template.name}\""))
        }
    }

    fun deleteCustomTemplate(template: CvTemplate) {
        viewModelScope.launch {
            repository.deleteCustomTemplate(template.id)
            _events.emit(UiEvent.ShowMessage("Removed template \"${template.name}\""))
        }
    }

    fun shareTemplateJson(context: Context, template: CvTemplate) {
        runCatching {
            CvShareHelper.shareTemplateJson(context, template)
        }.onFailure {
            viewModelScope.launch {
                _events.emit(UiEvent.ShowMessage("Could not export template file"))
            }
        }
    }

    fun generateAndSharePdf(context: Context, cv: CvData) {
        viewModelScope.launch {
            _isBusy.value = true
            val template = TemplateCatalog.resolveTemplate(cv.templateId, customTemplates.value)
            val result = CvPdfGenerator.generatePdfFile(context, cv, template)
            _isBusy.value = false
            result.onSuccess { file ->
                CvShareHelper.sharePdfFile(context, file, cv.cvTitle.ifBlank { cv.fullName })
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage("PDF export failed: ${err.message}"))
            }
        }
    }

    fun generateAndOpenPdf(context: Context, cv: CvData) {
        viewModelScope.launch {
            _isBusy.value = true
            val template = TemplateCatalog.resolveTemplate(cv.templateId, customTemplates.value)
            val result = CvPdfGenerator.generatePdfFile(context, cv, template)
            _isBusy.value = false
            result.onSuccess { file ->
                val opened = CvShareHelper.openPdfFile(context, file)
                if (!opened) {
                    _events.emit(UiEvent.ShowMessage("No PDF viewer app installed — use Share or Save PDF instead"))
                }
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Could not open PDF: ${err.message}"))
            }
        }
    }

    fun savePdfToUserUri(context: Context, cv: CvData, destinationUri: Uri) {
        viewModelScope.launch {
            _isBusy.value = true
            val template = TemplateCatalog.resolveTemplate(cv.templateId, customTemplates.value)
            val result = CvPdfGenerator.exportPdfToUri(context, cv, template, destinationUri)
            _isBusy.value = false
            result.onSuccess {
                _events.emit(UiEvent.ShowMessage("Saved ${cv.displayFileName()}"))
            }.onFailure { err ->
                _events.emit(UiEvent.ShowMessage("Save failed: ${err.message}"))
            }
        }
    }

    // Convenience list mutations for editor
    fun upsertExperience(entry: ExperienceEntry) {
        _editorCv.update { cv ->
            val exists = cv.experiences.any { it.id == entry.id }
            val next = if (exists) {
                cv.experiences.map { if (it.id == entry.id) entry else it }
            } else {
                listOf(entry) + cv.experiences
            }
            cv.copy(experiences = next)
        }
    }

    fun removeExperience(id: String) {
        _editorCv.update { it.copy(experiences = it.experiences.filterNot { e -> e.id == id }) }
    }

    fun upsertEducation(entry: EducationEntry) {
        _editorCv.update { cv ->
            val exists = cv.education.any { it.id == entry.id }
            val next = if (exists) {
                cv.education.map { if (it.id == entry.id) entry else it }
            } else {
                listOf(entry) + cv.education
            }
            cv.copy(education = next)
        }
    }

    fun removeEducation(id: String) {
        _editorCv.update { it.copy(education = it.education.filterNot { e -> e.id == id }) }
    }

    fun addSkill(name: String, level: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        _editorCv.update { cv ->
            if (cv.skills.any { it.name.equals(trimmed, ignoreCase = true) }) cv
            else cv.copy(skills = cv.skills + SkillEntry(name = trimmed, level = level))
        }
    }

    fun removeSkill(id: String) {
        _editorCv.update { it.copy(skills = it.skills.filterNot { s -> s.id == id }) }
    }

    fun addLanguage(name: String, proficiency: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        _editorCv.update { cv ->
            if (cv.languages.any { it.name.equals(trimmed, ignoreCase = true) }) cv
            else cv.copy(languages = cv.languages + LanguageEntry(name = trimmed, proficiency = proficiency))
        }
    }

    fun removeLanguage(id: String) {
        _editorCv.update { it.copy(languages = it.languages.filterNot { l -> l.id == id }) }
    }

    fun upsertCertification(entry: CertificationEntry) {
        _editorCv.update { cv ->
            val exists = cv.certifications.any { it.id == entry.id }
            val next = if (exists) {
                cv.certifications.map { if (it.id == entry.id) entry else it }
            } else {
                cv.certifications + entry
            }
            cv.copy(certifications = next)
        }
    }

    fun removeCertification(id: String) {
        _editorCv.update { it.copy(certifications = it.certifications.filterNot { c -> c.id == id }) }
    }

    fun upsertProject(entry: ProjectEntry) {
        _editorCv.update { cv ->
            val exists = cv.projects.any { it.id == entry.id }
            val next = if (exists) {
                cv.projects.map { if (it.id == entry.id) entry else it }
            } else {
                cv.projects + entry
            }
            cv.copy(projects = next)
        }
    }

    fun removeProject(id: String) {
        _editorCv.update { it.copy(projects = it.projects.filterNot { p -> p.id == id }) }
    }
}
