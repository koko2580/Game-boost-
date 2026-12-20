package com.example.data

import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import java.io.File

/**
 * Zero-storage-permission MediaStore repository for Turbo X's own recordings in Movies/TurboX.
 * Under Scoped Storage (Android 10+), apps retain full read/rename/delete access to their own created entries.
 */
class RecordingsLibraryRepository(private val context: Context) {

    fun loadRecordings(bookmarksMap: Map<String, List<Long>>): List<SavedRecordingItem> {
        val results = mutableListOf<SavedRecordingItem>()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            runCatching {
                val projection = arrayOf(
                    MediaStore.Video.Media._ID,
                    MediaStore.Video.Media.DISPLAY_NAME,
                    MediaStore.Video.Media.DURATION,
                    MediaStore.Video.Media.SIZE,
                    MediaStore.Video.Media.WIDTH,
                    MediaStore.Video.Media.HEIGHT,
                    MediaStore.Video.Media.DATE_ADDED,
                    MediaStore.Video.Media.RELATIVE_PATH
                )
                val selection = "${MediaStore.Video.Media.RELATIVE_PATH} LIKE ? AND ${MediaStore.Video.Media.IS_PENDING} = 0"
                val args = arrayOf("%${Environment.DIRECTORY_MOVIES}/TurboX%")
                val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
                context.contentResolver.query(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    args,
                    sortOrder
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
                    val nameCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DISPLAY_NAME)
                    val durCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DURATION)
                    val sizeCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.SIZE)
                    val wCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.WIDTH)
                    val hCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.HEIGHT)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media.DATE_ADDED)
                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val name = cursor.getString(nameCol) ?: "TurboX.mp4"
                        val uri = ContentUris.withAppendedId(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, id)
                        results.add(
                            SavedRecordingItem(
                                uriString = uri.toString(),
                                displayName = name,
                                durationMs = cursor.getLong(durCol).coerceAtLeast(0L),
                                sizeBytes = cursor.getLong(sizeCol).coerceAtLeast(0L),
                                width = cursor.getInt(wCol).coerceAtLeast(0),
                                height = cursor.getInt(hCol).coerceAtLeast(0),
                                dateAddedSec = cursor.getLong(dateCol).coerceAtLeast(0L),
                                bookmarksSec = bookmarksMap[name].orEmpty()
                            )
                        )
                    }
                }
            }
        } else {
            val dir = File(context.getExternalFilesDir(Environment.DIRECTORY_MOVIES), "TurboX")
            val files = dir.listFiles { f -> f.isFile && f.extension.equals("mp4", ignoreCase = true) }
                ?.sortedByDescending { it.lastModified() }
                .orEmpty()
            files.forEach { file ->
                results.add(
                    SavedRecordingItem(
                        uriString = Uri.fromFile(file).toString(),
                        displayName = file.name,
                        durationMs = 0L,
                        sizeBytes = file.length(),
                        width = 0,
                        height = 0,
                        dateAddedSec = file.lastModified() / 1000L,
                        bookmarksSec = bookmarksMap[file.name].orEmpty(),
                        filePath = file.absolutePath
                    )
                )
            }
        }
        return results
    }

    fun renameRecording(item: SavedRecordingItem, rawNewName: String): String? {
        val sanitizedBase = rawNewName.trim()
            .replace(Regex("[\\\\/:*?\"<>|]"), "_")
            .removeSuffix(".mp4")
            .take(48)
            .trim()
        if (sanitizedBase.isBlank()) return null
        val targetName = "$sanitizedBase.mp4"
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && item.filePath == null) {
                val values = ContentValues().apply {
                    put(MediaStore.Video.Media.DISPLAY_NAME, targetName)
                }
                val rows = context.contentResolver.update(Uri.parse(item.uriString), values, null, null)
                if (rows > 0) targetName else null
            } else {
                val oldFile = item.filePath?.let { File(it) } ?: return null
                val dest = File(oldFile.parentFile, targetName)
                if (oldFile.renameTo(dest)) targetName else null
            }
        }.getOrNull()
    }

    fun deleteRecording(item: SavedRecordingItem): Boolean {
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && item.filePath == null) {
                context.contentResolver.delete(Uri.parse(item.uriString), null, null) > 0
            } else {
                val file = item.filePath?.let { File(it) } ?: return false
                file.delete()
            }
        }.getOrDefault(false)
    }

    fun createPlayIntent(item: SavedRecordingItem): Intent {
        val uri = resolveShareableUri(item)
        return Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uri, "video/mp4")
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createShareIntent(item: SavedRecordingItem): Intent {
        val uri = resolveShareableUri(item)
        return Intent(Intent.ACTION_SEND).apply {
            type = "video/mp4"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    private fun resolveShareableUri(item: SavedRecordingItem): Uri {
        if (item.filePath == null) return Uri.parse(item.uriString)
        return runCatching {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(item.filePath))
        }.getOrElse { Uri.parse(item.uriString) }
    }
}
