package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.model.CertificationEntry
import com.example.model.CvData
import com.example.model.CvTemplate
import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.ProjectEntry
import com.example.model.SampleCvFactory
import com.example.model.TemplateCatalog
import com.example.ui.components.CertificationEditDialog
import com.example.ui.components.EducationEditDialog
import com.example.ui.components.ExperienceEditDialog
import com.example.ui.components.ProjectEditDialog
import com.example.ui.components.TemplateSchematicThumbnail
import com.example.ui.components.parseAccentColor
import java.io.File

private enum class EditorSection(val label: String) {
    BASICS("1. Basics"),
    SUMMARY("2. Summary"),
    EXPERIENCE("3. Experience"),
    EDUCATION("4. Education"),
    SKILLS("5. Skills & More"),
    STYLE("6. Template")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CvEditorScreen(
    cv: CvData,
    templates: List<CvTemplate>,
    onUpdateCv: ((CvData) -> CvData) -> Unit,
    onPickPhoto: (Uri) -> Unit,
    onRemovePhoto: () -> Unit,
    onUpsertExperience: (ExperienceEntry) -> Unit,
    onRemoveExperience: (String) -> Unit,
    onUpsertEducation: (EducationEntry) -> Unit,
    onRemoveEducation: (String) -> Unit,
    onAddSkill: (String, String) -> Unit,
    onRemoveSkill: (String) -> Unit,
    onAddLanguage: (String, String) -> Unit,
    onRemoveLanguage: (String) -> Unit,
    onUpsertCertification: (CertificationEntry) -> Unit,
    onRemoveCertification: (String) -> Unit,
    onUpsertProject: (ProjectEntry) -> Unit,
    onRemoveProject: (String) -> Unit,
    onSelectTemplate: (CvTemplate) -> Unit,
    onSaveOnly: () -> Unit,
    onSaveAndPreview: () -> Unit,
    onNavigateToUploadTemplates: () -> Unit,
    onBack: () -> Unit
) {
    var activeSectionIndex by rememberSaveable { mutableIntStateOf(0) }
    val sections = EditorSection.entries
    val activeSection = sections[activeSectionIndex]

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onPickPhoto) }
    )

    var showExpDialog by remember { mutableStateOf(false) }
    var editingExp by remember { mutableStateOf<ExperienceEntry?>(null) }

    var showEduDialog by remember { mutableStateOf(false) }
    var editingEdu by remember { mutableStateOf<EducationEntry?>(null) }

    var showCertDialog by remember { mutableStateOf(false) }
    var editingCert by remember { mutableStateOf<CertificationEntry?>(null) }

    var showProjDialog by remember { mutableStateOf(false) }
    var editingProj by remember { mutableStateOf<ProjectEntry?>(null) }

    BackHandler {
        onSaveOnly()
        onBack()
    }

    Scaffold(
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = cv.cvTitle.ifBlank { "Edit CV" },
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${cv.completionPercent()}% complete",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {
                        onSaveOnly()
                        onBack()
                    }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to My CVs")
                    }
                },
                actions = {
                    IconButton(
                        onClick = onSaveOnly,
                        modifier = Modifier.testTag("save_cv_icon_button")
                    ) {
                        Icon(Icons.Default.Save, contentDescription = "Save CV")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 4.dp,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = onSaveOnly,
                        modifier = Modifier
                            .weight(0.42f)
                            .testTag("save_cv_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Save")
                    }
                    Button(
                        onClick = onSaveAndPreview,
                        modifier = Modifier
                            .weight(0.58f)
                            .testTag("preview_pdf_button"),
                        shape = MaterialTheme.shapes.small
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Preview & PDF")
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                itemsIndexed(sections) { index, section ->
                    FilterChip(
                        selected = index == activeSectionIndex,
                        onClick = { activeSectionIndex = index },
                        label = { Text(section.label) },
                        modifier = Modifier.testTag("editor_tab_${section.name.lowercase()}")
                    )
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (activeSection) {
                    EditorSection.BASICS -> {
                        Text("Personal Information", style = MaterialTheme.typography.titleLarge)

                        // Photo upload card
                        Surface(
                            shape = MaterialTheme.shapes.medium,
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (!cv.photoPath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(cv.photoPath),
                                        contentDescription = "Selected profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(64.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier.size(64.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                Icons.Default.Person,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(30.dp)
                                            )
                                        }
                                    }
                                }
                                Spacer(Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Profile Photo (Optional)", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Included in photo-enabled CV templates.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        FilledTonalButton(
                                            onClick = {
                                                photoPickerLauncher.launch(
                                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                )
                                            },
                                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(if (cv.photoPath == null) "Choose Photo" else "Change")
                                        }
                                        if (!cv.photoPath.isNullOrBlank()) {
                                            TextButton(onClick = onRemovePhoto) {
                                                Text("Remove")
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = cv.cvTitle,
                            onValueChange = { v -> onUpdateCv { it.copy(cvTitle = v) } },
                            label = { Text("CV Label (for your library)") },
                            placeholder = { Text("e.g. Product Designer Resume") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_cv_title")
                        )
                        OutlinedTextField(
                            value = cv.fullName,
                            onValueChange = { v -> onUpdateCv { it.copy(fullName = v) } },
                            label = { Text("Full Name*") },
                            placeholder = { Text("e.g. Jordan Taylor") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_full_name")
                        )
                        OutlinedTextField(
                            value = cv.jobTitle,
                            onValueChange = { v -> onUpdateCv { it.copy(jobTitle = v) } },
                            label = { Text("Professional Headline / Target Role") },
                            placeholder = { Text("e.g. Senior Software Engineer") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_job_title")
                        )
                        OutlinedTextField(
                            value = cv.email,
                            onValueChange = { v -> onUpdateCv { it.copy(email = v) } },
                            label = { Text("Email Address") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_email")
                        )
                        OutlinedTextField(
                            value = cv.phone,
                            onValueChange = { v -> onUpdateCv { it.copy(phone = v) } },
                            label = { Text("Phone Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_phone")
                        )
                        OutlinedTextField(
                            value = cv.location,
                            onValueChange = { v -> onUpdateCv { it.copy(location = v) } },
                            label = { Text("City / Country") },
                            placeholder = { Text("e.g. Austin, TX") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_location")
                        )
                        OutlinedTextField(
                            value = cv.website,
                            onValueChange = { v -> onUpdateCv { it.copy(website = v) } },
                            label = { Text("LinkedIn / Portfolio URL") },
                            placeholder = { Text("e.g. linkedin.com/in/jordantaylor") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("input_website")
                        )
                    }

                    EditorSection.SUMMARY -> {
                        Text("Professional Summary", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "A concise 2–4 sentence overview highlighting your strengths, years of experience, and impact.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedTextField(
                            value = cv.summary,
                            onValueChange = { v -> onUpdateCv { it.copy(summary = v) } },
                            label = { Text("About You") },
                            placeholder = { Text("Write a short pitch about your career focus...") },
                            minLines = 5,
                            maxLines = 10,
                            modifier = Modifier.fillMaxWidth().testTag("input_summary")
                        )
                        Text("Tap to insert starter phrase:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            SampleCvFactory.summaryQuickPhrases.forEach { phrase ->
                                AssistChip(
                                    onClick = {
                                        onUpdateCv { current ->
                                            val joined = if (current.summary.isBlank()) phrase
                                            else "${current.summary.trim()} $phrase"
                                            current.copy(summary = joined)
                                        }
                                    },
                                    label = { Text(phrase.take(36) + "…") }
                                )
                            }
                        }
                    }

                    EditorSection.EXPERIENCE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Work Experience", style = MaterialTheme.typography.titleLarge)
                            FilledTonalButton(
                                onClick = {
                                    editingExp = null
                                    showExpDialog = true
                                },
                                modifier = Modifier.testTag("add_experience_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }

                        if (cv.experiences.isEmpty()) {
                            EmptySectionPlaceholder(
                                title = "No roles added yet",
                                subtitle = "Add internships, full-time roles, or freelance work.",
                                buttonLabel = "Add First Role",
                                onAdd = {
                                    editingExp = null
                                    showExpDialog = true
                                }
                            )
                        } else {
                            cv.experiences.forEach { exp ->
                                EntryItemCard(
                                    title = listOf(exp.role, exp.company).filter { it.isNotBlank() }.joinToString(" • "),
                                    subtitle = listOf(
                                        listOf(exp.startDate, if (exp.isCurrent) "Present" else exp.endDate)
                                            .filter { it.isNotBlank() }
                                            .joinToString(" – "),
                                        exp.location
                                    ).filter { it.isNotBlank() }.joinToString(" | "),
                                    body = exp.highlights,
                                    onEdit = {
                                        editingExp = exp
                                        showExpDialog = true
                                    },
                                    onDelete = { onRemoveExperience(exp.id) }
                                )
                            }
                        }
                    }

                    EditorSection.EDUCATION -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Education", style = MaterialTheme.typography.titleLarge)
                            FilledTonalButton(
                                onClick = {
                                    editingEdu = null
                                    showEduDialog = true
                                },
                                modifier = Modifier.testTag("add_education_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }

                        if (cv.education.isEmpty()) {
                            EmptySectionPlaceholder(
                                title = "No education added",
                                subtitle = "Include degrees, bootcamps, or diplomas.",
                                buttonLabel = "Add Education",
                                onAdd = {
                                    editingEdu = null
                                    showEduDialog = true
                                }
                            )
                        } else {
                            cv.education.forEach { edu ->
                                EntryItemCard(
                                    title = edu.degree.ifBlank { edu.institution },
                                    subtitle = listOf(
                                        edu.institution,
                                        listOf(edu.startYear, edu.endYear).filter { it.isNotBlank() }.joinToString(" – ")
                                    ).filter { it.isNotBlank() }.joinToString(" • "),
                                    body = edu.details,
                                    onEdit = {
                                        editingEdu = edu
                                        showEduDialog = true
                                    },
                                    onDelete = { onRemoveEducation(edu.id) }
                                )
                            }
                        }
                    }

                    EditorSection.SKILLS -> {
                        var skillInput by remember { mutableStateOf("") }
                        var skillLevel by remember { mutableStateOf("Core") }
                        val levels = listOf("Core", "Intermediate", "Advanced", "Expert")

                        Text("Skills", style = MaterialTheme.typography.titleLarge)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = skillInput,
                                onValueChange = { skillInput = it },
                                label = { Text("Add a skill") },
                                placeholder = { Text("e.g. Kotlin, Figma, SQL") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("input_skill")
                            )
                            Button(
                                onClick = {
                                    onAddSkill(skillInput, skillLevel)
                                    skillInput = ""
                                },
                                enabled = skillInput.isNotBlank(),
                                modifier = Modifier.testTag("add_skill_button")
                            ) {
                                Text("Add")
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(levels) { lvl ->
                                FilterChip(
                                    selected = skillLevel == lvl,
                                    onClick = { skillLevel = lvl },
                                    label = { Text(lvl) }
                                )
                            }
                        }
                        if (cv.skills.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                cv.skills.forEach { skill ->
                                    InputChip(
                                        selected = false,
                                        onClick = { onRemoveSkill(skill.id) },
                                        label = { Text("${skill.name} (${skill.level})") },
                                        trailingIcon = {
                                            Icon(Icons.Default.Close, contentDescription = "Remove ${skill.name}", modifier = Modifier.size(16.dp))
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text("Languages", style = MaterialTheme.typography.titleLarge)
                        var langInput by remember { mutableStateOf("") }
                        var langProf by remember { mutableStateOf("Fluent") }
                        val profs = listOf("Native", "Fluent", "Professional", "Conversational")

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = langInput,
                                onValueChange = { langInput = it },
                                label = { Text("Language") },
                                placeholder = { Text("e.g. English, French") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    onAddLanguage(langInput, langProf)
                                    langInput = ""
                                },
                                enabled = langInput.isNotBlank()
                            ) { Text("Add") }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(profs) { p ->
                                FilterChip(
                                    selected = langProf == p,
                                    onClick = { langProf = p },
                                    label = { Text(p) }
                                )
                            }
                        }
                        if (cv.languages.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                cv.languages.forEach { lang ->
                                    InputChip(
                                        selected = false,
                                        onClick = { onRemoveLanguage(lang.id) },
                                        label = { Text("${lang.name} • ${lang.proficiency}") },
                                        trailingIcon = {
                                            Icon(Icons.Default.Close, contentDescription = "Remove ${lang.name}", modifier = Modifier.size(16.dp))
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Certifications", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = {
                                editingCert = null
                                showCertDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                        cv.certifications.forEach { cert ->
                            EntryItemCard(
                                title = cert.title,
                                subtitle = listOf(cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString(" • "),
                                body = "",
                                onEdit = {
                                    editingCert = cert
                                    showCertDialog = true
                                },
                                onDelete = { onRemoveCertification(cert.id) }
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Projects", style = MaterialTheme.typography.titleMedium)
                            TextButton(onClick = {
                                editingProj = null
                                showProjDialog = true
                            }) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Add")
                            }
                        }
                        cv.projects.forEach { proj ->
                            EntryItemCard(
                                title = listOf(proj.name, proj.role).filter { it.isNotBlank() }.joinToString(" — "),
                                subtitle = proj.link,
                                body = proj.description,
                                onEdit = {
                                    editingProj = proj
                                    showProjDialog = true
                                },
                                onDelete = { onRemoveProject(proj.id) }
                            )
                        }
                    }

                    EditorSection.STYLE -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Template & Color", style = MaterialTheme.typography.titleLarge)
                            TextButton(onClick = onNavigateToUploadTemplates) {
                                Text("Upload New")
                            }
                        }

                        Text("Accent Color", style = MaterialTheme.typography.titleSmall)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            TemplateCatalog.accentSwatches.forEach { swatch ->
                                val swatchColor = parseAccentColor(swatch.hex)
                                val selected = cv.accentColorHex.equals(swatch.hex, ignoreCase = true)
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(swatchColor)
                                        .border(
                                            width = if (selected) 3.dp else 1.dp,
                                            color = if (selected) MaterialTheme.colorScheme.onBackground else Color.White.copy(alpha = 0.6f),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            onUpdateCv { it.copy(accentColorHex = swatch.hex) }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "${swatch.name} selected",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(6.dp))
                        Text("Choose Template", style = MaterialTheme.typography.titleSmall)
                        templates.forEach { template ->
                            val isSelected = cv.templateId == template.id
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectTemplate(template) },
                                shape = MaterialTheme.shapes.medium,
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TemplateSchematicThumbnail(
                                        template = template,
                                        modifier = Modifier.width(64.dp)
                                    )
                                    Spacer(Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(template.name, style = MaterialTheme.typography.titleMedium)
                                            if (template.isCustomUploaded) {
                                                Spacer(Modifier.width(6.dp))
                                                Surface(
                                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                                    shape = RoundedCornerShape(4.dp)
                                                ) {
                                                    Text(
                                                        "Uploaded",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            template.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (isSelected) {
                                        Icon(
                                            Icons.Default.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Inline Step Navigation
                Spacer(Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    if (activeSectionIndex > 0) {
                        TextButton(onClick = { activeSectionIndex -= 1 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Previous")
                        }
                    } else {
                        Spacer(Modifier.width(8.dp))
                    }
                    if (activeSectionIndex < sections.lastIndex) {
                        FilledTonalButton(onClick = { activeSectionIndex += 1 }) {
                            Text("Next: ${sections[activeSectionIndex + 1].label.substringAfter(". ")}")
                            Spacer(Modifier.width(4.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (showExpDialog) {
        ExperienceEditDialog(
            initial = editingExp,
            onDismiss = { showExpDialog = false },
            onSave = {
                onUpsertExperience(it)
                showExpDialog = false
            }
        )
    }

    if (showEduDialog) {
        EducationEditDialog(
            initial = editingEdu,
            onDismiss = { showEduDialog = false },
            onSave = {
                onUpsertEducation(it)
                showEduDialog = false
            }
        )
    }

    if (showCertDialog) {
        CertificationEditDialog(
            initial = editingCert,
            onDismiss = { showCertDialog = false },
            onSave = {
                onUpsertCertification(it)
                showCertDialog = false
            }
        )
    }

    if (showProjDialog) {
        ProjectEditDialog(
            initial = editingProj,
            onDismiss = { showProjDialog = false },
            onSave = {
                onUpsertProject(it)
                showProjDialog = false
            }
        )
    }
}

@Composable
private fun EntryItemCard(
    title: String,
    subtitle: String,
    body: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(title.ifBlank { "Untitled Entry" }, style = MaterialTheme.typography.titleMedium)
                if (subtitle.isNotBlank()) {
                    Text(
                        subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (body.isNotBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        body,
                        style = MaterialTheme.typography.bodySmall,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit entry")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@Composable
private fun EmptySectionPlaceholder(
    title: String,
    subtitle: String,
    buttonLabel: String,
    onAdd: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(
                subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(buttonLabel)
            }
        }
    }
}
