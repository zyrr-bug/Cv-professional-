package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.IosShare
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CvFontPreset
import com.example.model.CvLayoutStyle
import com.example.model.CvTemplate
import com.example.model.TemplateCatalog
import com.example.ui.components.TemplateSchematicThumbnail
import com.example.ui.components.parseAccentColor

@Composable
fun TemplatesScreen(
    builtInTemplates: List<CvTemplate>,
    customTemplates: List<CvTemplate>,
    onUploadTemplateFile: (Uri) -> Unit,
    onCreateCustomTemplate: (
        name: String,
        layoutStyle: CvLayoutStyle,
        fontPreset: CvFontPreset,
        accentHex: String,
        headerImageUri: Uri?,
        showPhotoSlot: Boolean
    ) -> Unit,
    onDeleteCustomTemplate: (CvTemplate) -> Unit,
    onShareTemplateJson: (CvTemplate) -> Unit,
    onUseTemplate: (CvTemplate, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedCategory by remember { mutableStateOf("All") }
    var showBuilderDialog by remember { mutableStateOf(false) }
    var templateForNewCv by remember { mutableStateOf<CvTemplate?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri -> uri?.let(onUploadTemplateFile) }
    )

    val categories = remember(customTemplates) {
        val base = mutableListOf("All")
        if (customTemplates.isNotEmpty()) base.add("Uploaded")
        base.addAll(builtInTemplates.map { it.category }.distinct())
        base
    }

    val filteredBuiltIn = remember(builtInTemplates, selectedCategory) {
        when (selectedCategory) {
            "All" -> builtInTemplates
            "Uploaded" -> emptyList()
            else -> builtInTemplates.filter { it.category == selectedCategory }
        }
    }

    val filteredCustom = remember(customTemplates, selectedCategory) {
        if (selectedCategory == "All" || selectedCategory == "Uploaded") customTemplates else emptyList()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(
                    text = stringResource(R.string.templates_headline),
                    style = MaterialTheme.typography.headlineMedium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = stringResource(R.string.templates_subhead),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Upload Section Card
        item {
            UploadTemplateSectionCard(
                onUploadFileClick = {
                    filePickerLauncher.launch(arrayOf("application/json", "image/*", "text/plain"))
                },
                onBuildCustomClick = { showBuilderDialog = true }
            )
        }

        // Category Filter Row
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(categories) { category ->
                    FilterChip(
                        selected = selectedCategory == category,
                        onClick = { selectedCategory = category },
                        label = { Text(category) }
                    )
                }
            }
        }

        if (filteredCustom.isNotEmpty()) {
            item {
                Text(
                    text = "Uploaded & Custom Templates (${filteredCustom.size})",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(filteredCustom, key = { it.id }) { template ->
                TemplateGalleryCard(
                    template = template,
                    onUse = { templateForNewCv = template },
                    onShareJson = { onShareTemplateJson(template) },
                    onDelete = { onDeleteCustomTemplate(template) }
                )
            }
        }

        if (filteredBuiltIn.isNotEmpty()) {
            item {
                Text(
                    text = "Curated Professional Templates",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            items(filteredBuiltIn, key = { it.id }) { template ->
                TemplateGalleryCard(
                    template = template,
                    onUse = { templateForNewCv = template },
                    onShareJson = { onShareTemplateJson(template) },
                    onDelete = null
                )
            }
        }

        item { Spacer(Modifier.height(72.dp)) }
    }

    if (showBuilderDialog) {
        CustomTemplateBuilderDialog(
            onDismiss = { showBuilderDialog = false },
            onSave = { name, layout, font, hex, headerUri, showPhoto ->
                onCreateCustomTemplate(name, layout, font, hex, headerUri, showPhoto)
                showBuilderDialog = false
            }
        )
    }

    templateForNewCv?.let { selected ->
        AlertDialog(
            onDismissRequest = { templateForNewCv = null },
            title = { Text("Start with \"${selected.name}\"") },
            text = { Text("Would you like to fill in a blank CV or start with editable sample details so you can see the layout right away?") },
            confirmButton = {
                Button(onClick = {
                    onUseTemplate(selected, true)
                    templateForNewCv = null
                }) {
                    Text("Use Sample Data")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = {
                    onUseTemplate(selected, false)
                    templateForNewCv = null
                }) {
                    Text("Blank CV")
                }
            }
        )
    }
}

@Composable
private fun UploadTemplateSectionCard(
    onUploadFileClick: () -> Unit,
    onBuildCustomClick: () -> Unit
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(42.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CloudUpload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.upload_section_title),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(R.string.upload_section_desc),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onUploadFileClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("upload_template_file_button"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.UploadFile, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Upload File")
                }
                FilledTonalButton(
                    onClick = onBuildCustomClick,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("build_custom_template_button"),
                    shape = MaterialTheme.shapes.small
                ) {
                    Icon(Icons.Default.Palette, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Custom Builder")
                }
            }
        }
    }
}

@Composable
private fun TemplateGalleryCard(
    template: CvTemplate,
    onUse: () -> Unit,
    onShareJson: () -> Unit,
    onDelete: (() -> Unit)?
) {
    val accent = parseAccentColor(template.defaultAccentHex)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onUse)
            .testTag("template_card_${template.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TemplateSchematicThumbnail(
                template = template,
                modifier = Modifier.width(84.dp)
            )
            Spacer(Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = accent.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = template.category.uppercase(),
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                    Row {
                        IconButton(onClick = onShareJson, modifier = Modifier.size(34.dp)) {
                            Icon(
                                Icons.Default.IosShare,
                                contentDescription = "Export template JSON",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        if (onDelete != null) {
                            IconButton(onClick = onDelete, modifier = Modifier.size(34.dp)) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = "Delete custom template",
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Text(template.name, style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(3.dp))
                Text(
                    text = template.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "${template.layoutStyle.label} • ${template.fontPreset.label}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(10.dp))
                Button(
                    onClick = onUse,
                    shape = MaterialTheme.shapes.small,
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Use Template")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomTemplateBuilderDialog(
    onDismiss: () -> Unit,
    onSave: (
        name: String,
        layoutStyle: CvLayoutStyle,
        fontPreset: CvFontPreset,
        accentHex: String,
        headerImageUri: Uri?,
        showPhotoSlot: Boolean
    ) -> Unit
) {
    var name by remember { mutableStateOf("My Studio Template") }
    var layoutStyle by remember { mutableStateOf(CvLayoutStyle.CREATIVE_STUDIO) }
    var fontPreset by remember { mutableStateOf(CvFontPreset.SANS_CLEAN) }
    var accentHex by remember { mutableStateOf("#1E3A5F") }
    var headerUri by remember { mutableStateOf<Uri?>(null) }
    var showPhoto by remember { mutableStateOf(true) }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> if (uri != null) headerUri = uri }
    )

    val previewTemplate = remember(name, layoutStyle, fontPreset, accentHex, showPhoto) {
        CvTemplate(
            id = "preview",
            name = name,
            category = "Uploaded",
            description = "",
            layoutStyle = layoutStyle,
            fontPreset = fontPreset,
            defaultAccentHex = accentHex,
            showPhotoSlot = showPhoto
        )
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Build & Save Template") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TemplateSchematicThumbnail(
                        template = previewTemplate,
                        modifier = Modifier.width(62.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Template Name") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text("Base Layout", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CvLayoutStyle.entries.forEach { style ->
                        FilterChip(
                            selected = layoutStyle == style,
                            onClick = { layoutStyle = style },
                            label = { Text(style.label) }
                        )
                    }
                }

                Text("Typography", style = MaterialTheme.typography.titleSmall)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    CvFontPreset.entries.forEach { preset ->
                        FilterChip(
                            selected = fontPreset == preset,
                            onClick = { fontPreset = preset },
                            label = { Text(preset.label) }
                        )
                    }
                }

                Text("Accent Color", style = MaterialTheme.typography.titleSmall)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    TemplateCatalog.accentSwatches.forEach { swatch ->
                        val color = parseAccentColor(swatch.hex)
                        val selected = accentHex == swatch.hex
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(color)
                                .border(
                                    width = if (selected) 3.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.onBackground else Color.Transparent,
                                    shape = CircleShape
                                )
                                .clickable { accentHex = swatch.hex },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Default.Check, contentDescription = swatch.name, tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        imagePicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(if (headerUri == null) "Upload Header / Letterhead Image" else "Header Image Attached ✓")
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Include Profile Photo Slot")
                    Switch(checked = showPhoto, onCheckedChange = { showPhoto = it })
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(name, layoutStyle, fontPreset, accentHex, headerUri, showPhoto)
            }) {
                Text("Save Template")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
