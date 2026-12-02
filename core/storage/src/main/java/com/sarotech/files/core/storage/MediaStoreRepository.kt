package com.sarotech.files.core.storage

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import com.sarotech.files.core.common.FileItem
import com.sarotech.files.core.common.FileKind
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class MediaStoreRepository(private val context: Context) {
    suspend fun list(kind: FileKind): List<FileItem> = withContext(Dispatchers.IO) {
        val (collection, fileKind) = when (kind) {
            FileKind.IMAGE -> MediaStore.Images.Media.EXTERNAL_CONTENT_URI to FileKind.IMAGE
            FileKind.VIDEO -> MediaStore.Video.Media.EXTERNAL_CONTENT_URI to FileKind.VIDEO
            FileKind.AUDIO -> MediaStore.Audio.Media.EXTERNAL_CONTENT_URI to FileKind.AUDIO
            else -> return@withContext emptyList()
        }
        val projection = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.MIME_TYPE,
            MediaStore.MediaColumns.SIZE,
            MediaStore.MediaColumns.DATE_MODIFIED
        )
        val result = mutableListOf<FileItem>()
        context.contentResolver.query(collection, projection, null, null,
            "${MediaStore.MediaColumns.DATE_MODIFIED} DESC")?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
            val nameCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
            val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
            val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
            val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)
            while (cursor.moveToNext()) {
                val id = cursor.getLong(idCol)
                result += FileItem(
                    id = id.toString(),
                    name = cursor.getString(nameCol) ?: "Unnamed",
                    uri = ContentUris.withAppendedId(collection, id),
                    mimeType = cursor.getString(mimeCol),
                    size = cursor.getLong(sizeCol),
                    modified = cursor.getLong(dateCol) * 1000,
                    isDirectory = false,
                    kind = fileKind
                )
            }
        }
        result
    }
}
