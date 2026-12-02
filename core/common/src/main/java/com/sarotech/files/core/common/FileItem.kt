package com.sarotech.files.core.common

import android.net.Uri

enum class FileKind { FOLDER, IMAGE, VIDEO, AUDIO, DOCUMENT, ARCHIVE, APK, OTHER }

data class FileItem(
    val id: String,
    val name: String,
    val uri: Uri,
    val mimeType: String?,
    val size: Long,
    val modified: Long,
    val isDirectory: Boolean,
    val kind: FileKind
)
