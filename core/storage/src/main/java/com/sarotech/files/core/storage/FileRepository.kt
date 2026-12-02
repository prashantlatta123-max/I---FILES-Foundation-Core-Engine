package com.sarotech.files.core.storage

import android.content.Context
import android.net.Uri
import com.sarotech.files.core.common.FileItem

interface FileRepository {
    suspend fun list(uri: Uri): List<FileItem>
    suspend fun createFolder(parent: Uri, name: String): Uri?
    suspend fun rename(uri: Uri, newName: String): Uri?
    suspend fun delete(uri: Uri): Boolean
    suspend fun copy(source: Uri, destinationDirectory: Uri): Uri?
    suspend fun move(source: Uri, destinationDirectory: Uri): Uri?
}

class AndroidFileRepository(context: Context) : FileRepository {
    private val appContext = context.applicationContext

    override suspend fun list(uri: Uri): List<FileItem> =
        SafFileOperations.list(appContext, uri)

    override suspend fun createFolder(parent: Uri, name: String): Uri? =
        SafFileOperations.createFolder(appContext, parent, name)

    override suspend fun rename(uri: Uri, newName: String): Uri? =
        SafFileOperations.rename(appContext, uri, newName)

    override suspend fun delete(uri: Uri): Boolean =
        SafFileOperations.delete(appContext, uri)

    override suspend fun copy(source: Uri, destinationDirectory: Uri): Uri? =
        SafFileOperations.copy(appContext, source, destinationDirectory)

    override suspend fun move(source: Uri, destinationDirectory: Uri): Uri? =
        SafFileOperations.move(appContext, source, destinationDirectory)
}
