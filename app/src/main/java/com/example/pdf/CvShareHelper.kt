package com.example.pdf

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.CvJsonCodec
import com.example.model.CvTemplate
import com.example.model.UploadedTemplatePayload
import java.io.File

object CvShareHelper {
    fun sharePdfFile(context: Context, pdfFile: File, cvTitle: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "$cvTitle - CV")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share CV PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }

    fun openPdfFile(context: Context, pdfFile: File): Boolean {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val viewIntent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "application/pdf")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return runCatching {
            context.startActivity(viewIntent)
            true
        }.getOrDefault(false)
    }

    fun shareTemplateJson(context: Context, template: CvTemplate) {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val safeName = template.name.replace(Regex("[^A-Za-z0-9_\\-]+"), "_")
        val jsonFile = File(exportDir, "${safeName}_template.json")
        val payload = UploadedTemplatePayload(
            name = template.name,
            category = template.category,
            description = template.description,
            layoutStyle = template.layoutStyle.name,
            fontPreset = template.fontPreset.name,
            defaultAccentHex = template.defaultAccentHex,
            showPhotoSlot = template.showPhotoSlot
        )
        jsonFile.writeText(CvJsonCodec.encodeTemplatePayload(payload))

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            jsonFile
        )
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "${template.name} CV Template")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(shareIntent, "Share Template JSON")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
