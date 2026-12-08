package com.example.model

enum class CvLayoutStyle(val label: String) {
    SWISS_EXECUTIVE("Swiss Executive"),
    EDITORIAL_SERIF("Editorial Serif"),
    MODERN_SIDEBAR("Modern Sidebar"),
    MINIMAL_MONO("Minimalist Mono"),
    CREATIVE_STUDIO("Creative Studio")
}

enum class CvFontPreset(val label: String) {
    SANS_CLEAN("Modern Sans"),
    SERIF_EDITORIAL("Classic Serif"),
    MONO_TECH("Technical Mono")
}

data class CvTemplate(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val layoutStyle: CvLayoutStyle,
    val fontPreset: CvFontPreset,
    val defaultAccentHex: String,
    val headerImagePath: String? = null,
    val showPhotoSlot: Boolean = true,
    val isCustomUploaded: Boolean = false,
    val createdAt: Long = 0L
)

data class AccentSwatch(
    val name: String,
    val hex: String
)

data class UploadedTemplatePayload(
    val name: String = "Imported Template",
    val category: String = "Uploaded",
    val description: String = "Custom uploaded CV layout",
    val layoutStyle: String = CvLayoutStyle.SWISS_EXECUTIVE.name,
    val fontPreset: String = CvFontPreset.SANS_CLEAN.name,
    val defaultAccentHex: String = "#1E3A5F",
    val showPhotoSlot: Boolean = true
)

object TemplateCatalog {
    val accentSwatches: List<AccentSwatch> = listOf(
        AccentSwatch("Navy Slate", "#1E3A5F"),
        AccentSwatch("Terracotta", "#C25E3A"),
        AccentSwatch("Deep Teal", "#0F766E"),
        AccentSwatch("Royal Indigo", "#3730A3"),
        AccentSwatch("Charcoal Ink", "#1F2937"),
        AccentSwatch("Burgundy", "#881337")
    )

    val builtInTemplates: List<CvTemplate> = listOf(
        CvTemplate(
            id = "swiss_executive",
            name = "Swiss Executive",
            category = "Corporate",
            description = "Structured grid with crisp hairline rules, strong section hierarchy, and ATS-friendly flow.",
            layoutStyle = CvLayoutStyle.SWISS_EXECUTIVE,
            fontPreset = CvFontPreset.SANS_CLEAN,
            defaultAccentHex = "#1E3A5F",
            showPhotoSlot = true
        ),
        CvTemplate(
            id = "editorial_serif",
            name = "Editorial Serif",
            category = "Leadership",
            description = "Timeless centered masthead with classic serif headings and generous margins.",
            layoutStyle = CvLayoutStyle.EDITORIAL_SERIF,
            fontPreset = CvFontPreset.SERIF_EDITORIAL,
            defaultAccentHex = "#881337",
            showPhotoSlot = false
        ),
        CvTemplate(
            id = "modern_sidebar",
            name = "Modern Sidebar",
            category = "Product & Tech",
            description = "Distinctive tinted sidebar for contact, skills, and portrait paired with clean career timeline.",
            layoutStyle = CvLayoutStyle.MODERN_SIDEBAR,
            fontPreset = CvFontPreset.SANS_CLEAN,
            defaultAccentHex = "#0F766E",
            showPhotoSlot = true
        ),
        CvTemplate(
            id = "minimal_mono",
            name = "Minimalist Mono",
            category = "Engineering",
            description = "Architectural whitespace with monospace dates, skill tags, and sharp typographic alignment.",
            layoutStyle = CvLayoutStyle.MINIMAL_MONO,
            fontPreset = CvFontPreset.MONO_TECH,
            defaultAccentHex = "#1F2937",
            showPhotoSlot = false
        ),
        CvTemplate(
            id = "creative_studio",
            name = "Creative Studio",
            category = "Design",
            description = "Bold header banner supporting custom uploaded artwork or letterhead with modern skill pills.",
            layoutStyle = CvLayoutStyle.CREATIVE_STUDIO,
            fontPreset = CvFontPreset.SANS_CLEAN,
            defaultAccentHex = "#C25E3A",
            showPhotoSlot = true
        )
    )

    fun resolveTemplate(id: String, customTemplates: List<CvTemplate>): CvTemplate {
        return customTemplates.firstOrNull { it.id == id }
            ?: builtInTemplates.firstOrNull { it.id == id }
            ?: builtInTemplates.first()
    }
}

object SampleCvFactory {
    val summaryQuickPhrases: List<String> = listOf(
        "Results-driven professional with experience leading cross-functional initiatives.",
        "Focused on building reliable, user-centered products from concept to launch.",
        "Proven track record of streamlining workflows and mentoring high-performing teams."
    )

    val experienceBulletStarters: List<String> = listOf(
        "Led end-to-end delivery of...",
        "Improved team efficiency by...",
        "Collaborated across design & engineering to..."
    )

    fun createSampleCv(templateId: String = "swiss_executive", accentHex: String = "#1E3A5F"): CvData {
        return CvData(
            cvTitle = "Product Designer CV",
            templateId = templateId,
            accentColorHex = accentHex,
            fullName = "Elena Vance",
            jobTitle = "Senior Product Designer",
            email = "elena.vance@example.com",
            phone = "+1 (415) 555-0194",
            location = "San Francisco, CA",
            website = "linkedin.com/in/elenavance",
            summary = "Product designer with 6+ years crafting accessible mobile and web platforms. Combines systems thinking, rapid prototyping, and user research to turn complex workflows into intuitive products.",
            experiences = listOf(
                ExperienceEntry(
                    role = "Senior Product Designer",
                    company = "Northstar Labs",
                    location = "San Francisco, CA",
                    startDate = "Mar 2022",
                    endDate = "Present",
                    isCurrent = true,
                    highlights = "• Redesigned mobile onboarding flow, lifting Day-7 retention by 24%.\n• Established unified Material 3 design system across Android and iOS."
                ),
                ExperienceEntry(
                    role = "Product Designer",
                    company = "Craftline Studio",
                    location = "Seattle, WA",
                    startDate = "Jun 2019",
                    endDate = "Feb 2022",
                    isCurrent = false,
                    highlights = "• Partnered with 3 engineering squads to ship real-time collaboration tools.\n• Conducted 40+ moderated usability sessions to validate workflow changes."
                )
            ),
            education = listOf(
                EducationEntry(
                    degree = "B.Des. in Interaction Design",
                    institution = "University of Washington",
                    location = "Seattle, WA",
                    startYear = "2015",
                    endYear = "2019",
                    details = "Magna Cum Laude • Design Leadership Fellow"
                )
            ),
            skills = listOf(
                SkillEntry(name = "Design Systems", level = "Expert"),
                SkillEntry(name = "Figma & Prototyping", level = "Expert"),
                SkillEntry(name = "User Research", level = "Advanced"),
                SkillEntry(name = "Material Design 3", level = "Advanced"),
                SkillEntry(name = "HTML / CSS", level = "Core")
            ),
            languages = listOf(
                LanguageEntry(name = "English", proficiency = "Native"),
                LanguageEntry(name = "Spanish", proficiency = "Professional")
            ),
            certifications = listOf(
                CertificationEntry(
                    title = "Google UX Design Professional Certificate",
                    issuer = "Coursera",
                    year = "2021"
                )
            ),
            projects = listOf(
                ProjectEntry(
                    name = "OpenType Accessibility Kit",
                    role = "Creator",
                    link = "github.com/elenavance/a11y-kit",
                    description = "Open-source contrast and touch-target checklist used by 1,200+ designers."
                )
            )
        )
    }
}
