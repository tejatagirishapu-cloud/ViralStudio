package com.viralstudio.app.data.local

import android.content.Context
import android.net.Uri
import java.io.File

object ReferenceImageStorage {
    fun copyToInternal(context: Context, uri: Uri): String {
        val dir = File(context.filesDir, "character_refs").apply { mkdirs() }
        val outFile = File(dir, "ref_${System.currentTimeMillis()}.jpg")
        context.contentResolver.openInputStream(uri)?.use { input ->
            outFile.outputStream().use { output -> input.copyTo(output) }
        }
        return outFile.absolutePath
    }
}
