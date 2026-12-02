package com.sarotech.files

import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.sarotech.files.core.common.FileItem
import com.sarotech.files.core.designsystem.FilesTheme
import com.sarotech.files.core.storage.AndroidFileRepository
import com.sarotech.files.feature.explorer.ExplorerScreen
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var repository: AndroidFileRepository

    private val folderPicker = registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
        uri?.let {
            val flags = android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            runCatching { contentResolver.takePersistableUriPermission(it, flags) }
            selectedTree = it
            refresh()
        }
    }

    private var selectedTree by mutableStateOf<Uri?>(null)
    private var currentDirectory by mutableStateOf<Uri?>(null)
    private var fileItems by mutableStateOf<List<FileItem>>(emptyList())
    private var loading by mutableStateOf(false)
    private var errorMessage by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        repository = AndroidFileRepository(this)
        setContent {
            FilesTheme {
                ExplorerScreen(
                    currentUri = currentDirectory ?: selectedTree,
                    files = fileItems,
                    loading = loading,
                    error = errorMessage,
                    onChooseFolder = { folderPicker.launch(null) },
                    onOpen = { item ->
                        if (item.isDirectory) {
                            currentDirectory = item.uri
                            load(item.uri)
                        } else {
                            openFile(item)
                        }
                    },
                    onRefresh = { refresh() },
                    onCreateFolder = { name ->
                        val parent = currentDirectory ?: selectedTree
                        if (parent != null) lifecycleScope.launch {
                            runCatching { repository.createFolder(parent, name) }
                                .onFailure { errorMessage = it.message }
                            refresh()
                        }
                    },
                    onDelete = { item ->
                        lifecycleScope.launch {
                            runCatching { repository.delete(item.uri) }
                                .onFailure { errorMessage = it.message }
                            refresh()
                        }
                    }
                )
            }
        }
    }

    private fun refresh() {
        load(currentDirectory ?: selectedTree ?: return)
    }

    private fun load(uri: Uri) {
        lifecycleScope.launch {
            loading = true
            errorMessage = null
            runCatching { repository.list(uri) }
                .onSuccess { fileItems = it }
                .onFailure { errorMessage = it.message ?: "Unable to read folder" }
            loading = false
        }
    }

    private fun openFile(item: FileItem) {
        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
            setDataAndType(item.uri, item.mimeType ?: "*/*")
            addFlags(android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        runCatching { startActivity(intent) }
            .onFailure { errorMessage = "No app found to open this file." }
    }
}
