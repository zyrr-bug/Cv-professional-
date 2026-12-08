package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.unit.dp
import com.example.model.CertificationEntry
import com.example.model.EducationEntry
import com.example.model.ExperienceEntry
import com.example.model.ProjectEntry
import com.example.model.SampleCvFactory

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExperienceEditDialog(
    initial: ExperienceEntry?,
    onDismiss: () -> Unit,
    onSave: (ExperienceEntry) -> Unit
) {
    var role by remember(initial) { mutableStateOf(initial?.role.orEmpty()) }
    var company by remember(initial) { mutableStateOf(initial?.company.orEmpty()) }
    var location by remember(initial) { mutableStateOf(initial?.location.orEmpty()) }
    var startDate by remember(initial) { mutableStateOf(initial?.startDate.orEmpty()) }
    var endDate by remember(initial) { mutableStateOf(initial?.endDate.orEmpty()) }
    var isCurrent by remember(initial) { mutableStateOf(initial?.isCurrent ?: false) }
    var highlights by remember(initial) { mutableStateOf(initial?.highlights.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Experience" else "Edit Experience") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Job Title / Role*") },
                    placeholder = { Text("e.g. Product Manager") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = company,
                    onValueChange = { company = it },
                    label = { Text("Company / Organization*") },
                    placeholder = { Text("e.g. Acme Corp") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (Optional)") },
                    placeholder = { Text("e.g. London, UK") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("Start") },
                        placeholder = { Text("Jan 2022") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = if (isCurrent) "Present" else endDate,
                        onValueChange = { endDate = it },
                        enabled = !isCurrent,
                        label = { Text("End") },
                        placeholder = { Text("Dec 2024") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("I currently work here")
                    Switch(checked = isCurrent, onCheckedChange = { isCurrent = it })
                }
                OutlinedTextField(
                    value = highlights,
                    onValueChange = { highlights = it },
                    label = { Text("Key Achievements & Responsibilities") },
                    placeholder = { Text("• Led launch of...") },
                    minLines = 3,
                    maxLines = 6,
                    modifier = Modifier.fillMaxWidth()
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SampleCvFactory.experienceBulletStarters.forEach { starter ->
                        AssistChip(
                            onClick = {
                                highlights = if (highlights.isBlank()) "• $starter"
                                else "$highlights\n• $starter"
                            },
                            label = { Text("+ ${starter.take(18)}…") }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: ExperienceEntry()
                    onSave(
                        base.copy(
                            role = role.trim(),
                            company = company.trim(),
                            location = location.trim(),
                            startDate = startDate.trim(),
                            endDate = if (isCurrent) "Present" else endDate.trim(),
                            isCurrent = isCurrent,
                            highlights = highlights.trim()
                        )
                    )
                },
                enabled = role.isNotBlank() || company.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun EducationEditDialog(
    initial: EducationEntry?,
    onDismiss: () -> Unit,
    onSave: (EducationEntry) -> Unit
) {
    var degree by remember(initial) { mutableStateOf(initial?.degree.orEmpty()) }
    var institution by remember(initial) { mutableStateOf(initial?.institution.orEmpty()) }
    var location by remember(initial) { mutableStateOf(initial?.location.orEmpty()) }
    var startYear by remember(initial) { mutableStateOf(initial?.startYear.orEmpty()) }
    var endYear by remember(initial) { mutableStateOf(initial?.endYear.orEmpty()) }
    var details by remember(initial) { mutableStateOf(initial?.details.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Education" else "Edit Education") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = degree,
                    onValueChange = { degree = it },
                    label = { Text("Degree / Program*") },
                    placeholder = { Text("e.g. B.Sc. Computer Science") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = institution,
                    onValueChange = { institution = it },
                    label = { Text("School / University*") },
                    placeholder = { Text("e.g. University of Toronto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = location,
                    onValueChange = { location = it },
                    label = { Text("Location (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startYear,
                        onValueChange = { startYear = it },
                        label = { Text("Start Year") },
                        placeholder = { Text("2018") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endYear,
                        onValueChange = { endYear = it },
                        label = { Text("End Year") },
                        placeholder = { Text("2022") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = details,
                    onValueChange = { details = it },
                    label = { Text("Honors / GPA / Notes (Optional)") },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: EducationEntry()
                    onSave(
                        base.copy(
                            degree = degree.trim(),
                            institution = institution.trim(),
                            location = location.trim(),
                            startYear = startYear.trim(),
                            endYear = endYear.trim(),
                            details = details.trim()
                        )
                    )
                },
                enabled = degree.isNotBlank() || institution.isNotBlank()
            ) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
fun CertificationEditDialog(
    initial: CertificationEntry?,
    onDismiss: () -> Unit,
    onSave: (CertificationEntry) -> Unit
) {
    var title by remember(initial) { mutableStateOf(initial?.title.orEmpty()) }
    var issuer by remember(initial) { mutableStateOf(initial?.issuer.orEmpty()) }
    var year by remember(initial) { mutableStateOf(initial?.year.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Certification" else "Edit Certification") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Certification Title*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = issuer,
                    onValueChange = { issuer = it },
                    label = { Text("Issuing Organization") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = year,
                    onValueChange = { year = it },
                    label = { Text("Year") },
                    placeholder = { Text("2024") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: CertificationEntry()
                    onSave(base.copy(title = title.trim(), issuer = issuer.trim(), year = year.trim()))
                },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ProjectEditDialog(
    initial: ProjectEntry?,
    onDismiss: () -> Unit,
    onSave: (ProjectEntry) -> Unit
) {
    var name by remember(initial) { mutableStateOf(initial?.name.orEmpty()) }
    var role by remember(initial) { mutableStateOf(initial?.role.orEmpty()) }
    var link by remember(initial) { mutableStateOf(initial?.link.orEmpty()) }
    var description by remember(initial) { mutableStateOf(initial?.description.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Add Project" else "Edit Project") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Project Name*") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("Your Role (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = link,
                    onValueChange = { link = it },
                    label = { Text("Link / URL (Optional)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Summary & Impact") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val base = initial ?: ProjectEntry()
                    onSave(
                        base.copy(
                            name = name.trim(),
                            role = role.trim(),
                            link = link.trim(),
                            description = description.trim()
                        )
                    )
                },
                enabled = name.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
