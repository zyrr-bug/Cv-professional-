package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.CvData
import com.example.model.CvFontPreset
import com.example.model.CvLayoutStyle
import com.example.model.CvTemplate
import com.example.pdf.CvPdfGenerator
import com.example.ui.theme.JakartaFontFamily
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlayfairFontFamily
import java.io.File

fun parseAccentColor(hex: String, fallbackHex: String = "#1E3A5F"): Color {
    return Color(CvPdfGenerator.parseColorSafe(hex, fallbackHex))
}

@Composable
fun fontFamilyForPreset(preset: CvFontPreset): FontFamily {
    return when (preset) {
        CvFontPreset.SANS_CLEAN -> JakartaFontFamily
        CvFontPreset.SERIF_EDITORIAL -> PlayfairFontFamily
        CvFontPreset.MONO_TECH -> JetBrainsMonoFontFamily
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CvDocumentPreviewCard(
    cv: CvData,
    template: CvTemplate,
    modifier: Modifier = Modifier
) {
    val accent = parseAccentColor(cv.accentColorHex, template.defaultAccentHex)
    val headingFont = fontFamilyForPreset(template.fontPreset)
    val inkDark = Color(0xFF111827)
    val inkBody = Color(0xFF374151)
    val inkMuted = Color(0xFF6B7280)

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 6.dp,
        border = BorderStroke(1.dp, Color(0xFFE5E0D8))
    ) {
        if (template.layoutStyle == CvLayoutStyle.MODERN_SIDEBAR) {
            Row(modifier = Modifier.fillMaxWidth().height(androidx.compose.foundation.layout.IntrinsicSize.Min)) {
                // Sidebar
                Column(
                    modifier = Modifier
                        .weight(0.34f)
                        .fillMaxHeight()
                        .background(accent.copy(alpha = 0.08f))
                        .padding(14.dp)
                ) {
                    if (template.showPhotoSlot && !cv.photoPath.isNullOrBlank()) {
                        AsyncImage(
                            model = File(cv.photoPath),
                            contentDescription = "Profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(64.dp)
                                .align(Alignment.CenterHorizontally)
                                .clip(CircleShape)
                                .border(2.dp, accent, CircleShape)
                        )
                        Spacer(Modifier.height(10.dp))
                    }

                    val contacts = listOf(
                        cv.email,
                        cv.phone,
                        cv.location,
                        cv.website
                    ).filter { it.isNotBlank() }
                    if (contacts.isNotEmpty()) {
                        PreviewSectionHeader("Contact", accent, headingFont)
                        contacts.forEach { line ->
                            Text(
                                text = line,
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = inkBody,
                                fontFamily = JakartaFontFamily
                            )
                            Spacer(Modifier.height(3.dp))
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    if (cv.skills.isNotEmpty()) {
                        PreviewSectionHeader("Skills", accent, headingFont)
                        cv.skills.forEach { skill ->
                            Text(
                                text = "• ${skill.name}",
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = inkBody,
                                fontFamily = JakartaFontFamily
                            )
                        }
                        Spacer(Modifier.height(10.dp))
                    }

                    if (cv.languages.isNotEmpty()) {
                        PreviewSectionHeader("Languages", accent, headingFont)
                        cv.languages.forEach { lang ->
                            Text(
                                text = "• ${lang.name} (${lang.proficiency})",
                                fontSize = 9.5.sp,
                                lineHeight = 13.sp,
                                color = inkBody,
                                fontFamily = JakartaFontFamily
                            )
                        }
                    }
                }

                // Main right column
                Column(
                    modifier = Modifier
                        .weight(0.66f)
                        .padding(16.dp)
                ) {
                    Text(
                        text = cv.fullName.ifBlank { "Your Full Name" },
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = inkDark,
                        fontFamily = headingFont
                    )
                    if (cv.jobTitle.isNotBlank()) {
                        Text(
                            text = cv.jobTitle,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accent,
                            fontFamily = JakartaFontFamily
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    HorizontalDivider(color = accent, thickness = 1.5.dp)
                    Spacer(Modifier.height(10.dp))

                    PreviewBodySections(
                        cv = cv,
                        accent = accent,
                        headingFont = headingFont,
                        isMono = false,
                        includeSkillsAndLanguages = false,
                        inkDark = inkDark,
                        inkBody = inkBody,
                        inkMuted = inkMuted
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxWidth()) {
                when (template.layoutStyle) {
                    CvLayoutStyle.CREATIVE_STUDIO -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(accent)
                        ) {
                            if (!template.headerImagePath.isNullOrBlank()) {
                                AsyncImage(
                                    model = File(template.headerImagePath),
                                    contentDescription = "Template header artwork",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .matchParentSize()
                                        .background(accent.copy(alpha = 0.68f))
                                )
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(18.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (template.showPhotoSlot && !cv.photoPath.isNullOrBlank()) {
                                    AsyncImage(
                                        model = File(cv.photoPath),
                                        contentDescription = "Profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                    Spacer(Modifier.width(14.dp))
                                }
                                Column {
                                    Text(
                                        text = cv.fullName.ifBlank { "Your Full Name" },
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontFamily = headingFont
                                    )
                                    if (cv.jobTitle.isNotBlank()) {
                                        Text(
                                            text = cv.jobTitle,
                                            fontSize = 11.5.sp,
                                            color = Color.White.copy(alpha = 0.9f),
                                            fontFamily = JakartaFontFamily
                                        )
                                    }
                                    val contact = listOf(cv.email, cv.phone, cv.location, cv.website)
                                        .filter { it.isNotBlank() }
                                        .joinToString("  •  ")
                                    if (contact.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = contact,
                                            fontSize = 9.5.sp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontFamily = JakartaFontFamily
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CvLayoutStyle.EDITORIAL_SERIF -> {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = cv.fullName.ifBlank { "Your Full Name" },
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = inkDark,
                                fontFamily = headingFont,
                                textAlign = TextAlign.Center
                            )
                            if (cv.jobTitle.isNotBlank()) {
                                Text(
                                    text = cv.jobTitle.uppercase(),
                                    fontSize = 10.5.sp,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = accent,
                                    textAlign = TextAlign.Center
                                )
                            }
                            val contact = listOf(cv.email, cv.phone, cv.location, cv.website)
                                .filter { it.isNotBlank() }
                                .joinToString("  |  ")
                            if (contact.isNotBlank()) {
                                Spacer(Modifier.height(4.dp))
                                Text(
                                    text = contact,
                                    fontSize = 9.5.sp,
                                    color = inkMuted,
                                    textAlign = TextAlign.Center
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(color = accent, thickness = 1.5.dp)
                        }
                    }

                    else -> {
                        // SWISS_EXECUTIVE or MINIMAL_MONO
                        Column(modifier = Modifier.padding(start = 18.dp, end = 18.dp, top = 18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = cv.fullName.ifBlank { "Your Full Name" },
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = inkDark,
                                        fontFamily = headingFont
                                    )
                                    if (cv.jobTitle.isNotBlank()) {
                                        Text(
                                            text = cv.jobTitle,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = accent
                                        )
                                    }
                                    val contact = listOf(cv.email, cv.phone, cv.location, cv.website)
                                        .filter { it.isNotBlank() }
                                        .joinToString("  •  ")
                                    if (contact.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = contact,
                                            fontSize = 9.5.sp,
                                            color = inkMuted,
                                            fontFamily = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) JetBrainsMonoFontFamily else JakartaFontFamily
                                        )
                                    }
                                }
                                if (template.showPhotoSlot && !cv.photoPath.isNullOrBlank()) {
                                    Spacer(Modifier.width(12.dp))
                                    AsyncImage(
                                        model = File(cv.photoPath),
                                        contentDescription = "Profile photo",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(
                                                if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) RoundedCornerShape(8.dp) else CircleShape
                                            )
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            HorizontalDivider(
                                color = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) Color(0xFFE5E7EB) else accent,
                                thickness = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) 1.dp else 2.dp
                            )
                        }
                    }
                }

                Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
                    PreviewBodySections(
                        cv = cv,
                        accent = accent,
                        headingFont = headingFont,
                        isMono = template.layoutStyle == CvLayoutStyle.MINIMAL_MONO,
                        includeSkillsAndLanguages = true,
                        inkDark = inkDark,
                        inkBody = inkBody,
                        inkMuted = inkMuted
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewBodySections(
    cv: CvData,
    accent: Color,
    headingFont: FontFamily,
    isMono: Boolean,
    includeSkillsAndLanguages: Boolean,
    inkDark: Color,
    inkBody: Color,
    inkMuted: Color
) {
    if (cv.summary.isNotBlank()) {
        PreviewSectionHeader("Profile", accent, headingFont)
        Text(
            text = cv.summary,
            fontSize = 10.sp,
            lineHeight = 14.sp,
            color = inkBody
        )
        Spacer(Modifier.height(12.dp))
    }

    val validExps = cv.experiences.filter { it.role.isNotBlank() || it.company.isNotBlank() }
    if (validExps.isNotEmpty()) {
        PreviewSectionHeader("Experience", accent, headingFont)
        validExps.forEach { exp ->
            val dateStr = buildString {
                append(exp.startDate)
                val end = if (exp.isCurrent) "Present" else exp.endDate
                if (exp.startDate.isNotBlank() && end.isNotBlank()) append(" — ")
                append(end)
            }
            Text(
                text = listOf(exp.role, exp.company).filter { it.isNotBlank() }.joinToString(" • "),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = inkDark
            )
            val meta = listOf(dateStr, exp.location).filter { it.isNotBlank() }.joinToString("  |  ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    fontSize = 9.sp,
                    color = inkMuted,
                    fontFamily = if (isMono) JetBrainsMonoFontFamily else JakartaFontFamily
                )
            }
            if (exp.highlights.isNotBlank()) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = exp.highlights,
                    fontSize = 9.5.sp,
                    lineHeight = 13.5.sp,
                    color = inkBody
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    val validEdu = cv.education.filter { it.degree.isNotBlank() || it.institution.isNotBlank() }
    if (validEdu.isNotEmpty()) {
        PreviewSectionHeader("Education", accent, headingFont)
        validEdu.forEach { edu ->
            Text(
                text = edu.degree.ifBlank { edu.institution },
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = inkDark
            )
            val years = listOf(edu.startYear, edu.endYear).filter { it.isNotBlank() }.joinToString(" – ")
            val meta = listOf(edu.institution, edu.location, years).filter { it.isNotBlank() }.joinToString(" • ")
            if (meta.isNotBlank()) {
                Text(
                    text = meta,
                    fontSize = 9.sp,
                    color = inkMuted,
                    fontFamily = if (isMono) JetBrainsMonoFontFamily else JakartaFontFamily
                )
            }
            if (edu.details.isNotBlank()) {
                Text(text = edu.details, fontSize = 9.5.sp, color = inkBody)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    val validProjects = cv.projects.filter { it.name.isNotBlank() }
    if (validProjects.isNotEmpty()) {
        PreviewSectionHeader("Projects", accent, headingFont)
        validProjects.forEach { proj ->
            Text(
                text = listOf(proj.name, proj.role).filter { it.isNotBlank() }.joinToString(" — "),
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = inkDark
            )
            if (proj.link.isNotBlank()) {
                Text(text = proj.link, fontSize = 9.sp, color = accent)
            }
            if (proj.description.isNotBlank()) {
                Text(text = proj.description, fontSize = 9.5.sp, lineHeight = 13.5.sp, color = inkBody)
            }
            Spacer(Modifier.height(8.dp))
        }
    }

    if (includeSkillsAndLanguages) {
        if (cv.skills.isNotEmpty()) {
            PreviewSectionHeader("Skills", accent, headingFont)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                cv.skills.forEach { skill ->
                    Surface(
                        color = accent.copy(alpha = 0.1f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = skill.name,
                            fontSize = 9.sp,
                            color = accent,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
        }

        if (cv.languages.isNotEmpty()) {
            PreviewSectionHeader("Languages", accent, headingFont)
            Text(
                text = cv.languages.joinToString("  •  ") { "${it.name} (${it.proficiency})" },
                fontSize = 9.5.sp,
                color = inkBody
            )
            Spacer(Modifier.height(10.dp))
        }

        val validCerts = cv.certifications.filter { it.title.isNotBlank() }
        if (validCerts.isNotEmpty()) {
            PreviewSectionHeader("Certifications", accent, headingFont)
            validCerts.forEach { cert ->
                Text(
                    text = "• ${listOf(cert.title, cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString(" • ")}",
                    fontSize = 9.5.sp,
                    color = inkBody
                )
            }
        }
    }
}

@Composable
private fun PreviewSectionHeader(
    title: String,
    accent: Color,
    fontFamily: FontFamily
) {
    Text(
        text = title.uppercase(),
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.8.sp,
        color = accent,
        fontFamily = fontFamily
    )
    Spacer(Modifier.height(2.dp))
    HorizontalDivider(color = Color(0xFFE5E7EB), thickness = 0.7.dp)
    Spacer(Modifier.height(5.dp))
}

@Composable
fun TemplateSchematicThumbnail(
    template: CvTemplate,
    modifier: Modifier = Modifier
) {
    val accent = parseAccentColor(template.defaultAccentHex)
    Surface(
        modifier = modifier.aspectRatio(0.72f),
        color = Color.White,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, Color(0xFFE2DDD3)),
        shadowElevation = 2.dp
    ) {
        when (template.layoutStyle) {
            CvLayoutStyle.MODERN_SIDEBAR -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .weight(0.35f)
                            .fillMaxHeight()
                            .background(accent.copy(alpha = 0.14f))
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (template.showPhotoSlot) {
                            Box(
                                modifier = Modifier
                                    .size(18.dp)
                                    .align(Alignment.CenterHorizontally)
                                    .clip(CircleShape)
                                    .background(accent.copy(alpha = 0.4f))
                            )
                        }
                        Box(Modifier.fillMaxWidth().height(3.dp).background(accent, RoundedCornerShape(2.dp)))
                        Box(Modifier.fillMaxWidth(0.8f).height(2.dp).background(Color(0xFFCBD5E1)))
                        Box(Modifier.fillMaxWidth(0.7f).height(2.dp).background(Color(0xFFCBD5E1)))
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.fillMaxWidth().height(3.dp).background(accent, RoundedCornerShape(2.dp)))
                        Box(Modifier.fillMaxWidth(0.9f).height(2.dp).background(Color(0xFFCBD5E1)))
                    }
                    Column(
                        modifier = Modifier
                            .weight(0.65f)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(0.85f).height(5.dp).background(Color(0xFF1E293B), RoundedCornerShape(2.dp)))
                        Box(Modifier.fillMaxWidth(0.55f).height(3.dp).background(accent, RoundedCornerShape(2.dp)))
                        Spacer(Modifier.height(4.dp))
                        repeat(4) {
                            Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFE2E8F0)))
                        }
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.fillMaxWidth(0.45f).height(3.dp).background(accent, RoundedCornerShape(2.dp)))
                        repeat(3) {
                            Box(Modifier.fillMaxWidth(0.9f).height(2.5.dp).background(Color(0xFFE2E8F0)))
                        }
                    }
                }
            }

            CvLayoutStyle.CREATIVE_STUDIO -> {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .background(accent)
                    ) {
                        if (!template.headerImagePath.isNullOrBlank()) {
                            AsyncImage(
                                model = File(template.headerImagePath),
                                contentDescription = template.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.matchParentSize()
                            )
                            Box(Modifier.matchParentSize().background(accent.copy(alpha = 0.55f)))
                        }
                        Row(
                            modifier = Modifier.fillMaxSize().padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(Modifier.size(16.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.85f)))
                            Spacer(Modifier.width(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Box(Modifier.width(42.dp).height(4.dp).background(Color.White, RoundedCornerShape(2.dp)))
                                Box(Modifier.width(28.dp).height(2.5.dp).background(Color.White.copy(alpha = 0.75f)))
                            }
                        }
                    }
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(Modifier.fillMaxWidth(0.4f).height(3.dp).background(accent))
                        repeat(3) { Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFE2E8F0))) }
                        Spacer(Modifier.height(4.dp))
                        Box(Modifier.fillMaxWidth(0.45f).height(3.dp).background(accent))
                        repeat(3) { Box(Modifier.fillMaxWidth(0.9f).height(2.5.dp).background(Color(0xFFE2E8F0))) }
                    }
                }
            }

            CvLayoutStyle.EDITORIAL_SERIF -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(Modifier.fillMaxWidth(0.65f).height(5.dp).background(Color(0xFF1E293B), RoundedCornerShape(2.dp)))
                    Box(Modifier.fillMaxWidth(0.4f).height(2.5.dp).background(accent))
                    HorizontalDivider(color = accent, thickness = 1.dp)
                    Spacer(Modifier.height(2.dp))
                    repeat(6) {
                        Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFE2E8F0)))
                    }
                    Spacer(Modifier.height(2.dp))
                    Box(Modifier.fillMaxWidth(0.35f).height(2.5.dp).align(Alignment.Start).background(accent))
                    repeat(3) {
                        Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFE2E8F0)))
                    }
                }
            }

            else -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Box(Modifier.width(52.dp).height(5.dp).background(Color(0xFF1E293B), RoundedCornerShape(2.dp)))
                            Box(Modifier.width(34.dp).height(3.dp).background(accent))
                        }
                        if (template.showPhotoSlot) {
                            Box(Modifier.size(16.dp).clip(CircleShape).background(accent.copy(alpha = 0.25f)))
                        }
                    }
                    HorizontalDivider(color = accent, thickness = 1.2.dp)
                    Spacer(Modifier.height(2.dp))
                    Box(Modifier.fillMaxWidth(0.35f).height(3.dp).background(accent))
                    repeat(3) { Box(Modifier.fillMaxWidth().height(2.5.dp).background(Color(0xFFE2E8F0))) }
                    Spacer(Modifier.height(4.dp))
                    Box(Modifier.fillMaxWidth(0.4f).height(3.dp).background(accent))
                    repeat(4) { Box(Modifier.fillMaxWidth(0.92f).height(2.5.dp).background(Color(0xFFE2E8F0))) }
                }
            }
        }
    }
}
