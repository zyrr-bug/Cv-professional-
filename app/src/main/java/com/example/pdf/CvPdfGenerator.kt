package com.example.pdf

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.CvData
import com.example.model.CvFontPreset
import com.example.model.CvLayoutStyle
import com.example.model.CvTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.min

object CvPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 42f
    private const val MARGIN_TOP = 42f
    private const val MARGIN_BOTTOM = 42f

    suspend fun generatePdfFile(
        context: Context,
        cv: CvData,
        template: CvTemplate
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val outFile = File(exportDir, cv.displayFileName())
            val document = buildPdfDocument(context, cv, template)
            try {
                FileOutputStream(outFile).use { stream ->
                    document.writeTo(stream)
                }
            } finally {
                document.close()
            }
            outFile
        }
    }

    suspend fun exportPdfToUri(
        context: Context,
        cv: CvData,
        template: CvTemplate,
        destinationUri: Uri
    ): Result<Unit> = withContext(Dispatchers.IO) {
        runCatching {
            val document = buildPdfDocument(context, cv, template)
            try {
                context.contentResolver.openOutputStream(destinationUri)?.use { stream ->
                    document.writeTo(stream)
                } ?: error("Could not open destination file for writing.")
            } finally {
                document.close()
            }
        }
    }

    private fun buildPdfDocument(
        context: Context,
        cv: CvData,
        template: CvTemplate
    ): PdfDocument {
        val document = PdfDocument()
        val accentColor = parseColorSafe(cv.accentColorHex, template.defaultAccentHex)
        val fonts = resolveFonts(context, template.fontPreset)

        if (template.layoutStyle == CvLayoutStyle.MODERN_SIDEBAR) {
            renderSidebarLayout(document, cv, template, accentColor, fonts)
        } else {
            renderSingleColumnOrEditorialLayout(document, cv, template, accentColor, fonts)
        }
        return document
    }

    private data class FontSet(
        val heading: Typeface,
        val body: Typeface,
        val bodyBold: Typeface,
        val mono: Typeface
    )

    private fun resolveFonts(context: Context, preset: CvFontPreset): FontSet {
        val playfair = runCatching { ResourcesCompat.getFont(context, R.font.playfair_display) }.getOrNull()
        val jakarta = runCatching { ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) }.getOrNull()
        val jetbrains = runCatching { ResourcesCompat.getFont(context, R.font.jetbrains_mono) }.getOrNull()

        val sansBase = jakarta ?: Typeface.SANS_SERIF
        val serifBase = playfair ?: Typeface.SERIF
        val monoBase = jetbrains ?: Typeface.MONOSPACE

        return when (preset) {
            CvFontPreset.SANS_CLEAN -> FontSet(
                heading = Typeface.create(sansBase, Typeface.BOLD),
                body = sansBase,
                bodyBold = Typeface.create(sansBase, Typeface.BOLD),
                mono = monoBase
            )
            CvFontPreset.SERIF_EDITORIAL -> FontSet(
                heading = Typeface.create(serifBase, Typeface.BOLD),
                body = sansBase,
                bodyBold = Typeface.create(sansBase, Typeface.BOLD),
                mono = monoBase
            )
            CvFontPreset.MONO_TECH -> FontSet(
                heading = Typeface.create(monoBase, Typeface.BOLD),
                body = sansBase,
                bodyBold = Typeface.create(sansBase, Typeface.BOLD),
                mono = monoBase
            )
        }
    }

    private class PagedCanvas(
        private val document: PdfDocument,
        private val onNewPage: ((Canvas) -> Unit)? = null
    ) {
        var pageNumber = 1
        var page: PdfDocument.Page = startPage(pageNumber)
        var canvas: Canvas = page.canvas
        var y: Float = MARGIN_TOP

        private fun startPage(num: Int): PdfDocument.Page {
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
            val p = document.startPage(info)
            onNewPage?.invoke(p.canvas)
            return p
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > PAGE_HEIGHT - MARGIN_BOTTOM) {
                document.finishPage(page)
                pageNumber += 1
                page = startPage(pageNumber)
                canvas = page.canvas
                y = MARGIN_TOP
            }
        }

        fun finish() {
            document.finishPage(page)
        }
    }

    private fun renderSingleColumnOrEditorialLayout(
        document: PdfDocument,
        cv: CvData,
        template: CvTemplate,
        accentColor: Int,
        fonts: FontSet
    ) {
        val pager = PagedCanvas(document)
        val contentWidth = (PAGE_WIDTH - MARGIN_X * 2).toInt()
        val inkDark = Color.parseColor("#111827")
        val inkMuted = Color.parseColor("#4B5563")
        val ruleLight = Color.parseColor("#E5E7EB")

        // Header / Banner
        when (template.layoutStyle) {
            CvLayoutStyle.CREATIVE_STUDIO -> {
                val bannerHeight = 118f
                val headerBmp = loadBitmap(template.headerImagePath, PAGE_WIDTH, bannerHeight.toInt())
                if (headerBmp != null) {
                    val dst = RectF(0f, 0f, PAGE_WIDTH.toFloat(), bannerHeight)
                    pager.canvas.drawBitmap(headerBmp, null, dst, null)
                    val overlayPaint = Paint().apply {
                        color = Color.argb(170, Color.red(accentColor), Color.green(accentColor), Color.blue(accentColor))
                    }
                    pager.canvas.drawRect(dst, overlayPaint)
                } else {
                    val bgPaint = Paint().apply { color = accentColor }
                    pager.canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), bannerHeight, bgPaint)
                }

                var textStartX = MARGIN_X
                if (template.showPhotoSlot) {
                    val photoBmp = loadBitmap(cv.photoPath, 160, 160)
                    if (photoBmp != null) {
                        drawCircularBitmap(pager.canvas, photoBmp, MARGIN_X, 24f, 70f)
                        textStartX += 86f
                    }
                }

                val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.WHITE
                    textSize = 23f
                    typeface = fonts.heading
                }
                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(230, 255, 255, 255)
                    textSize = 11.5f
                    typeface = fonts.body
                }
                val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(215, 255, 255, 255)
                    textSize = 9f
                    typeface = fonts.body
                }

                val headerTextWidth = (PAGE_WIDTH - MARGIN_X - textStartX).toInt().coerceAtLeast(180)
                var headerY = 28f
                headerY += drawWrappedText(pager.canvas, cv.fullName.ifBlank { "Your Name" }, textStartX, headerY, headerTextWidth, namePaint)
                if (cv.jobTitle.isNotBlank()) {
                    headerY += 2f
                    headerY += drawWrappedText(pager.canvas, cv.jobTitle, textStartX, headerY, headerTextWidth, titlePaint)
                }
                val contactLine = listOf(cv.email, cv.phone, cv.location, cv.website)
                    .filter { it.isNotBlank() }
                    .joinToString("  •  ")
                if (contactLine.isNotBlank()) {
                    headerY += 6f
                    drawWrappedText(pager.canvas, contactLine, textStartX, headerY, headerTextWidth, contactPaint)
                }
                pager.y = bannerHeight + 22f
            }

            CvLayoutStyle.EDITORIAL_SERIF -> {
                val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkDark
                    textSize = 25f
                    typeface = fonts.heading
                }
                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    textSize = 11.5f
                    typeface = fonts.bodyBold
                }
                val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkMuted
                    textSize = 9.2f
                    typeface = fonts.body
                }

                pager.y += drawWrappedText(
                    pager.canvas,
                    cv.fullName.ifBlank { "Your Name" },
                    MARGIN_X,
                    pager.y,
                    contentWidth,
                    namePaint,
                    Layout.Alignment.ALIGN_CENTER
                )
                if (cv.jobTitle.isNotBlank()) {
                    pager.y += 3f
                    pager.y += drawWrappedText(
                        pager.canvas,
                        cv.jobTitle.uppercase(),
                        MARGIN_X,
                        pager.y,
                        contentWidth,
                        titlePaint,
                        Layout.Alignment.ALIGN_CENTER
                    )
                }
                val contactLine = listOf(cv.email, cv.phone, cv.location, cv.website)
                    .filter { it.isNotBlank() }
                    .joinToString("   |   ")
                if (contactLine.isNotBlank()) {
                    pager.y += 6f
                    pager.y += drawWrappedText(
                        pager.canvas,
                        contactLine,
                        MARGIN_X,
                        pager.y,
                        contentWidth,
                        contactPaint,
                        Layout.Alignment.ALIGN_CENTER
                    )
                }
                pager.y += 10f
                val dividerPaint = Paint().apply {
                    color = accentColor
                    strokeWidth = 1.6f
                }
                pager.canvas.drawLine(MARGIN_X, pager.y, PAGE_WIDTH - MARGIN_X, pager.y, dividerPaint)
                pager.y += 16f
            }

            else -> {
                // SWISS_EXECUTIVE or MINIMAL_MONO
                var textWidth = contentWidth
                val photoBmp = if (template.showPhotoSlot) loadBitmap(cv.photoPath, 160, 160) else null
                if (photoBmp != null) {
                    val photoSize = 62f
                    drawRoundedBitmap(
                        pager.canvas,
                        photoBmp,
                        PAGE_WIDTH - MARGIN_X - photoSize,
                        pager.y,
                        photoSize,
                        if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) 6f else 31f
                    )
                    textWidth = (contentWidth - photoSize - 16f).toInt()
                }

                val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkDark
                    textSize = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) 21f else 24f
                    typeface = fonts.heading
                }
                val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    textSize = 11.5f
                    typeface = fonts.bodyBold
                }
                val contactPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = inkMuted
                    textSize = 9.2f
                    typeface = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) fonts.mono else fonts.body
                }

                val startY = pager.y
                pager.y += drawWrappedText(pager.canvas, cv.fullName.ifBlank { "Your Name" }, MARGIN_X, pager.y, textWidth, namePaint)
                if (cv.jobTitle.isNotBlank()) {
                    pager.y += 2f
                    pager.y += drawWrappedText(pager.canvas, cv.jobTitle, MARGIN_X, pager.y, textWidth, titlePaint)
                }
                val contactLine = listOf(cv.email, cv.phone, cv.location, cv.website)
                    .filter { it.isNotBlank() }
                    .joinToString("  •  ")
                if (contactLine.isNotBlank()) {
                    pager.y += 6f
                    pager.y += drawWrappedText(pager.canvas, contactLine, MARGIN_X, pager.y, textWidth, contactPaint)
                }
                if (photoBmp != null) {
                    pager.y = max(pager.y, startY + 66f)
                }
                pager.y += 10f
                val accentLine = Paint().apply {
                    color = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) ruleLight else accentColor
                    strokeWidth = if (template.layoutStyle == CvLayoutStyle.MINIMAL_MONO) 1f else 2f
                }
                pager.canvas.drawLine(MARGIN_X, pager.y, PAGE_WIDTH - MARGIN_X, pager.y, accentLine)
                pager.y += 16f
            }
        }

        // Render main sections
        renderMainBodySections(
            pager = pager,
            cv = cv,
            startX = MARGIN_X,
            width = contentWidth,
            accentColor = accentColor,
            fonts = fonts,
            isMonoStyle = template.layoutStyle == CvLayoutStyle.MINIMAL_MONO,
            includeSkillsAndLanguages = true
        )

        pager.finish()
    }

    private fun renderSidebarLayout(
        document: PdfDocument,
        cv: CvData,
        template: CvTemplate,
        accentColor: Int,
        fonts: FontSet
    ) {
        val sidebarWidth = 182f
        val sidebarBg = Color.rgb(
            (Color.red(accentColor) * 0.10f + 245 * 0.90f).toInt(),
            (Color.green(accentColor) * 0.10f + 247 * 0.90f).toInt(),
            (Color.blue(accentColor) * 0.10f + 250 * 0.90f).toInt()
        )
        val sidebarPaint = Paint().apply { color = sidebarBg }
        val accentStripPaint = Paint().apply { color = accentColor }

        val pager = PagedCanvas(document) { canvas ->
            canvas.drawRect(0f, 0f, sidebarWidth, PAGE_HEIGHT.toFloat(), sidebarPaint)
            canvas.drawRect(0f, 0f, 6f, PAGE_HEIGHT.toFloat(), accentStripPaint)
        }

        // Draw Sidebar Content on Page 1
        var sideY = MARGIN_TOP
        val sideX = 22f
        val sideTextWidth = (sidebarWidth - 36f).toInt()

        if (template.showPhotoSlot) {
            val photoBmp = loadBitmap(cv.photoPath, 160, 160)
            if (photoBmp != null) {
                drawCircularBitmap(pager.canvas, photoBmp, sideX + (sideTextWidth - 74f) / 2f, sideY, 74f)
                sideY += 86f
            }
        }

        val sideHeadingPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 9.5f
            typeface = fonts.heading
            letterSpacing = 0.08f
        }
        val sideBodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1F2937")
            textSize = 9f
            typeface = fonts.body
        }
        val sideMutedPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#4B5563")
            textSize = 8.4f
            typeface = fonts.body
        }

        val contactItems = listOf(
            "Email" to cv.email,
            "Phone" to cv.phone,
            "Location" to cv.location,
            "Web" to cv.website
        ).filter { it.second.isNotBlank() }

        if (contactItems.isNotEmpty()) {
            sideY += drawWrappedText(pager.canvas, "CONTACT", sideX, sideY, sideTextWidth, sideHeadingPaint)
            sideY += 6f
            contactItems.forEach { (label, value) ->
                sideY += drawWrappedText(pager.canvas, label.uppercase(), sideX, sideY, sideTextWidth, sideMutedPaint)
                sideY += drawWrappedText(pager.canvas, value, sideX, sideY, sideTextWidth, sideBodyPaint)
                sideY += 6f
            }
            sideY += 8f
        }

        if (cv.skills.isNotEmpty()) {
            sideY += drawWrappedText(pager.canvas, "SKILLS", sideX, sideY, sideTextWidth, sideHeadingPaint)
            sideY += 6f
            cv.skills.forEach { skill ->
                if (sideY < PAGE_HEIGHT - MARGIN_BOTTOM) {
                    val line = if (skill.level.isNotBlank()) "${skill.name} • ${skill.level}" else skill.name
                    sideY += drawWrappedText(pager.canvas, "• $line", sideX, sideY, sideTextWidth, sideBodyPaint)
                    sideY += 3f
                }
            }
            sideY += 10f
        }

        if (cv.languages.isNotEmpty()) {
            sideY += drawWrappedText(pager.canvas, "LANGUAGES", sideX, sideY, sideTextWidth, sideHeadingPaint)
            sideY += 6f
            cv.languages.forEach { lang ->
                if (sideY < PAGE_HEIGHT - MARGIN_BOTTOM) {
                    val line = if (lang.proficiency.isNotBlank()) "${lang.name} (${lang.proficiency})" else lang.name
                    sideY += drawWrappedText(pager.canvas, "• $line", sideX, sideY, sideTextWidth, sideBodyPaint)
                    sideY += 3f
                }
            }
            sideY += 10f
        }

        if (cv.certifications.isNotEmpty()) {
            sideY += drawWrappedText(pager.canvas, "CERTIFICATIONS", sideX, sideY, sideTextWidth, sideHeadingPaint)
            sideY += 6f
            cv.certifications.forEach { cert ->
                if (sideY < PAGE_HEIGHT - MARGIN_BOTTOM) {
                    sideY += drawWrappedText(pager.canvas, cert.title, sideX, sideY, sideTextWidth, sideBodyPaint)
                    val meta = listOf(cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString(" • ")
                    if (meta.isNotBlank()) {
                        sideY += drawWrappedText(pager.canvas, meta, sideX, sideY, sideTextWidth, sideMutedPaint)
                    }
                    sideY += 5f
                }
            }
        }

        // Main Right Column
        val mainX = sidebarWidth + 24f
        val mainWidth = (PAGE_WIDTH - mainX - 32f).toInt()
        val namePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 23f
            typeface = fonts.heading
        }
        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 11.5f
            typeface = fonts.bodyBold
        }

        pager.y += drawWrappedText(pager.canvas, cv.fullName.ifBlank { "Your Name" }, mainX, pager.y, mainWidth, namePaint)
        if (cv.jobTitle.isNotBlank()) {
            pager.y += 3f
            pager.y += drawWrappedText(pager.canvas, cv.jobTitle, mainX, pager.y, mainWidth, titlePaint)
        }
        pager.y += 12f
        val linePaint = Paint().apply {
            color = accentColor
            strokeWidth = 1.5f
        }
        pager.canvas.drawLine(mainX, pager.y, PAGE_WIDTH - 32f, pager.y, linePaint)
        pager.y += 14f

        renderMainBodySections(
            pager = pager,
            cv = cv,
            startX = mainX,
            width = mainWidth,
            accentColor = accentColor,
            fonts = fonts,
            isMonoStyle = false,
            includeSkillsAndLanguages = false
        )

        pager.finish()
    }

    private fun renderMainBodySections(
        pager: PagedCanvas,
        cv: CvData,
        startX: Float,
        width: Int,
        accentColor: Int,
        fonts: FontSet,
        isMonoStyle: Boolean,
        includeSkillsAndLanguages: Boolean
    ) {
        val inkDark = Color.parseColor("#111827")
        val inkBody = Color.parseColor("#374151")
        val inkMuted = Color.parseColor("#6B7280")
        val ruleColor = Color.parseColor("#E5E7EB")

        val sectionPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentColor
            textSize = 10.2f
            typeface = fonts.heading
            letterSpacing = 0.08f
        }
        val itemTitlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkDark
            textSize = 11f
            typeface = fonts.bodyBold
        }
        val itemSubPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkMuted
            textSize = 9.4f
            typeface = if (isMonoStyle) fonts.mono else fonts.body
        }
        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = inkBody
            textSize = 9.6f
            typeface = fonts.body
        }
        val rulePaint = Paint().apply {
            color = ruleColor
            strokeWidth = 0.8f
        }

        fun drawSectionTitle(title: String) {
            pager.ensureSpace(36f)
            pager.y += drawWrappedText(pager.canvas, title.uppercase(), startX, pager.y, width, sectionPaint)
            pager.y += 3f
            pager.canvas.drawLine(startX, pager.y, startX + width, pager.y, rulePaint)
            pager.y += 8f
        }

        // Summary
        if (cv.summary.isNotBlank()) {
            drawSectionTitle("Profile")
            val h = measureWrappedHeight(cv.summary, width, bodyPaint)
            pager.ensureSpace(h + 12f)
            pager.y += drawWrappedText(pager.canvas, cv.summary, startX, pager.y, width, bodyPaint)
            pager.y += 14f
        }

        // Experience
        val validExps = cv.experiences.filter { it.role.isNotBlank() || it.company.isNotBlank() }
        if (validExps.isNotEmpty()) {
            drawSectionTitle("Experience")
            validExps.forEach { exp ->
                val dateStr = buildString {
                    append(exp.startDate)
                    val end = if (exp.isCurrent) "Present" else exp.endDate
                    if (exp.startDate.isNotBlank() && end.isNotBlank()) append(" — ")
                    append(end)
                }
                val headerLine = listOf(exp.role, exp.company).filter { it.isNotBlank() }.joinToString(" • ")
                val metaLine = listOf(dateStr, exp.location).filter { it.isNotBlank() }.joinToString("   |   ")

                val estHeight = measureWrappedHeight(headerLine, width, itemTitlePaint) +
                    measureWrappedHeight(metaLine, width, itemSubPaint) +
                    measureWrappedHeight(exp.highlights, width, bodyPaint) + 14f
                pager.ensureSpace(min(estHeight, 180f))

                if (headerLine.isNotBlank()) {
                    pager.y += drawWrappedText(pager.canvas, headerLine, startX, pager.y, width, itemTitlePaint)
                }
                if (metaLine.isNotBlank()) {
                    pager.y += 2f
                    pager.y += drawWrappedText(pager.canvas, metaLine, startX, pager.y, width, itemSubPaint)
                }
                if (exp.highlights.isNotBlank()) {
                    pager.y += 4f
                    pager.y += drawWrappedText(pager.canvas, exp.highlights, startX, pager.y, width, bodyPaint)
                }
                pager.y += 10f
            }
            pager.y += 4f
        }

        // Education
        val validEdu = cv.education.filter { it.degree.isNotBlank() || it.institution.isNotBlank() }
        if (validEdu.isNotEmpty()) {
            drawSectionTitle("Education")
            validEdu.forEach { edu ->
                val years = listOf(edu.startYear, edu.endYear).filter { it.isNotBlank() }.joinToString(" – ")
                val meta = listOf(edu.institution, edu.location, years).filter { it.isNotBlank() }.joinToString("  •  ")
                pager.ensureSpace(48f)
                if (edu.degree.isNotBlank()) {
                    pager.y += drawWrappedText(pager.canvas, edu.degree, startX, pager.y, width, itemTitlePaint)
                }
                if (meta.isNotBlank()) {
                    pager.y += 2f
                    pager.y += drawWrappedText(pager.canvas, meta, startX, pager.y, width, itemSubPaint)
                }
                if (edu.details.isNotBlank()) {
                    pager.y += 3f
                    pager.y += drawWrappedText(pager.canvas, edu.details, startX, pager.y, width, bodyPaint)
                }
                pager.y += 9f
            }
            pager.y += 4f
        }

        // Projects
        val validProjects = cv.projects.filter { it.name.isNotBlank() }
        if (validProjects.isNotEmpty()) {
            drawSectionTitle("Projects")
            validProjects.forEach { proj ->
                val title = listOf(proj.name, proj.role).filter { it.isNotBlank() }.joinToString(" — ")
                pager.ensureSpace(46f)
                pager.y += drawWrappedText(pager.canvas, title, startX, pager.y, width, itemTitlePaint)
                if (proj.link.isNotBlank()) {
                    pager.y += 1f
                    pager.y += drawWrappedText(pager.canvas, proj.link, startX, pager.y, width, itemSubPaint)
                }
                if (proj.description.isNotBlank()) {
                    pager.y += 3f
                    pager.y += drawWrappedText(pager.canvas, proj.description, startX, pager.y, width, bodyPaint)
                }
                pager.y += 8f
            }
            pager.y += 4f
        }

        if (includeSkillsAndLanguages) {
            if (cv.skills.isNotEmpty()) {
                drawSectionTitle("Skills")
                val skillsText = cv.skills.joinToString("   •   ") { s ->
                    if (s.level.isNotBlank() && s.level != "Core") "${s.name} (${s.level})" else s.name
                }
                val h = measureWrappedHeight(skillsText, width, bodyPaint)
                pager.ensureSpace(h + 12f)
                pager.y += drawWrappedText(pager.canvas, skillsText, startX, pager.y, width, bodyPaint)
                pager.y += 14f
            }

            if (cv.languages.isNotEmpty()) {
                drawSectionTitle("Languages")
                val langText = cv.languages.joinToString("   •   ") { "${it.name} (${it.proficiency})" }
                val h = measureWrappedHeight(langText, width, bodyPaint)
                pager.ensureSpace(h + 10f)
                pager.y += drawWrappedText(pager.canvas, langText, startX, pager.y, width, bodyPaint)
                pager.y += 14f
            }

            val validCerts = cv.certifications.filter { it.title.isNotBlank() }
            if (validCerts.isNotEmpty()) {
                drawSectionTitle("Certifications")
                validCerts.forEach { cert ->
                    val line = listOf(cert.title, cert.issuer, cert.year).filter { it.isNotBlank() }.joinToString("  •  ")
                    pager.ensureSpace(22f)
                    pager.y += drawWrappedText(pager.canvas, "• $line", startX, pager.y, width, bodyPaint)
                    pager.y += 4f
                }
            }
        }
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Int,
        paint: TextPaint,
        alignment: Layout.Alignment = Layout.Alignment.ALIGN_NORMAL
    ): Float {
        if (text.isBlank()) return 0f
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setAlignment(alignment)
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .build()
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun measureWrappedHeight(text: String, width: Int, paint: TextPaint): Float {
        if (text.isBlank()) return 0f
        val layout = StaticLayout.Builder
            .obtain(text, 0, text.length, paint, width.coerceAtLeast(10))
            .setLineSpacing(0f, 1.18f)
            .setIncludePad(false)
            .build()
        return layout.height.toFloat()
    }

    private fun loadBitmap(path: String?, reqWidth: Int, reqHeight: Int): Bitmap? {
        if (path.isNullOrBlank()) return null
        val file = File(path)
        if (!file.exists()) return null
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, opts)
            var sample = 1
            while (opts.outWidth / sample > reqWidth * 2 && opts.outHeight / sample > reqHeight * 2) {
                sample *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            BitmapFactory.decodeFile(path, decodeOpts)
        }.getOrNull()
    }

    private fun drawCircularBitmap(canvas: Canvas, bmp: Bitmap, x: Float, y: Float, diameter: Float) {
        drawRoundedBitmap(canvas, bmp, x, y, diameter, diameter / 2f)
    }

    private fun drawRoundedBitmap(canvas: Canvas, bmp: Bitmap, x: Float, y: Float, size: Float, radius: Float) {
        val rect = RectF(x, y, x + size, y + size)
        val path = Path().apply { addRoundRect(rect, radius, radius, Path.Direction.CW) }
        canvas.save()
        canvas.clipPath(path)
        // Center-crop bitmap into square rect
        val scale = max(size / bmp.width, size / bmp.height)
        val scaledW = bmp.width * scale
        val scaledH = bmp.height * scale
        val left = x + (size - scaledW) / 2f
        val top = y + (size - scaledH) / 2f
        val dst = RectF(left, top, left + scaledW, top + scaledH)
        canvas.drawBitmap(bmp, null, dst, Paint(Paint.FILTER_BITMAP_FLAG))
        canvas.restore()
    }

    fun parseColorSafe(hex: String, fallbackHex: String): Int {
        return runCatching { Color.parseColor(hex) }
            .getOrElse { runCatching { Color.parseColor(fallbackHex) }.getOrElse { Color.parseColor("#1E3A5F") } }
    }
}
