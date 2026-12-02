package com.sarotech.files.core.storage

import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import androidx.documentfile.provider.DocumentFile
import com.sarotech.files.core.common.FileItem
import com.sarotech.files.core.common.FileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.IOException

object SafFileOperations {
    suspend fun list(context: Context, uri: Uri): List<FileItem> = withContext(Dispatchers.IO) {
        val dir = DocumentFile.fromTreeUri(context, uri)
            ?: DocumentFile.fromSingleUri(context, uri)
            ?: return@withContext emptyList()
        if (!dir.isDirectory) return@withContext emptyList()
        dir.listFiles().map { file ->
            val mime = file.type
            val name = file.name ?: "Unnamed"
            FileItem(
                id = file.uri.toString(),
                name = name,
                uri = file.uri,
                mimeType = mime,
                size = file.length(),
                modified = file.lastModified(),
                isDirectory = file.isDirectory,
                kind = if (file.isDirectory) FileKind.FOLDER else kindFor(name, mime)
            )
        }.sortedWith(compareByDescending<FileItem> { it.isDirectory }.thenBy { it.name.lowercase() })
    }

    suspend fun createFolder(context: Context, parent: Uri, name: String): Uri? =
        withContext(Dispatchers.IO) {
            val dir = DocumentFile.fromTreeUri(context, parent) ?: return@withContext null
            dir.createDirectory(name)?.uri
        }

    suspend fun rename(context: Context, uri: Uri, newName: String): Uri? =
        withContext(Dispatchers.IO) {
            val file = DocumentFile.fromSingleUri(context, uri)
                ?: DocumentFile.fromTreeUri(context, uri)
                ?: return@withContext null
            if (file.renameTo(newName)) file.uri else null
        }

    suspend fun delete(context: Context, uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val file = DocumentFile.fromSingleUri(context, uri)
            ?: DocumentFile.fromTreeUri(context, uri)
        file?.delete() ?: false
    }

    suspend fun copy(context: Context, source: Uri, destinationDirectory: Uri): Uri? =
        withContext(Dispatchers.IO) {
            val sourceDoc = DocumentFile.fromSingleUri(context, source)
                ?: DocumentFile.fromTreeUri(context, source)
                ?: return@withContext null
            val destination = DocumentFile.fromTreeUri(context, destinationDirectory)
                ?: return@withContext null
            if (sourceDoc.isDirectory) return@withContext null // Recursive directory copy is handled in a later engine milestone.
            val target = destination.createFile(sourceDoc.type ?: "application/octet-stream",
                sourceDoc.name ?: "copy")
                ?: return@withContext null
            try {
                context.contentResolver.openInputStream(source)?.use { input ->
                    context.contentResolver.openOutputStream(target.uri, "wt")?.use { output ->
                        input.copyTo(output)
                    } ?: throw IOException("Cannot open destination")
                } ?: throw IOException("Cannot open source")
                target.uri
            } catch (e: Exception) {
                target.delete()
                throw e
            }
        }

    suspend fun move(context: Context, source: Uri, destinationDirectory: Uri): Uri? =
        withContext(Dispatchers.IO) {
            val sourceDoc = DocumentFile.fromSingleUri(context, source)
                ?: DocumentFile.fromTreeUri(context, source)
                ?: return@withContext null
            val parent = DocumentFile.fromTreeUri(context, destinationDirectory)
                ?: return@withContext null
            val name = sourceDoc.name ?: return@withContext null
            val copied = copy(context, source, destinationDirectory) ?: return@withContext null
            if (sourceDoc.delete()) copied else {
                DocumentFile.fromSingleUri(context, copied)?.delete()
                null
            }
        }

    private fun kindFor(name: String, mime: String?): FileKind {
        val ext = name.substringAfterLast('.', "").lowercase()
        return when {
            mime?.startsWith("image/") == true -> FileKind.IMAGE
            mime?.startsWith("video/") == true -> FileKind.VIDEO
            mime?.startsWith("audio/") == true -> FileKind.AUDIO
            ext in setOf("zip", "rar", "7z", "tar", "gz") -> FileKind.ARCHIVE
            ext == "apk" -> FileKind.APK
            ext in setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv") -> FileKind.DOCUMENT
            else -> FileKind.OTHER
        }
    }
}
