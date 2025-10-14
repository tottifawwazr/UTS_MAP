// util/ExportUtil.kt
package com.example.uts.util

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.example.uts.data.local.entity.MemberEntity
import java.io.OutputStreamWriter

object ExportUtil {
    fun exportMembersToCsv(context: Context, treeUri: Uri, list: List<MemberEntity>): Boolean {
        return runCatching {
            val dir = DocumentFile.fromTreeUri(context, treeUri) ?: return false
            val file = dir.createFile("text/csv", "members.csv") ?: return false
            context.contentResolver.openOutputStream(file.uri)?.use { os ->
                OutputStreamWriter(os).use { w ->
                    w.appendLine("Id,Name,Email,Phone,BirthDate")
                    list.forEach { m ->
                        w.appendLine("${m.id},\"${m.name}\",${m.email},${m.phone ?: ""},${m.birthDate}")
                    }
                }
            }
            true
        }.getOrDefault(false)
    }
}
