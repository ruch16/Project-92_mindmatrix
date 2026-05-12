package com.kaushalya.karnataka.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import com.kaushalya.karnataka.data.db.AppDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BackupManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val FILE_PROVIDER_AUTHORITY = "com.kaushalya.karnataka.fileprovider"
    }

    suspend fun createBackupZip(): Result<Uri> = withContext(Dispatchers.IO) {
        runCatching {
            val ts      = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val zipFile = File(context.externalCacheDir, "kaushalya_backup_$ts.zip")

            ZipOutputStream(FileOutputStream(zipFile)).use { zip ->
                addDatabaseFiles(zip)
                addDirectory(zip, File(context.filesDir, "images"),              "backup/images")
                addDirectory(zip, File(context.filesDir, QrCodeEngine.QR_DIR),   "backup/qr_codes")
            }

            FileProvider.getUriForFile(context, FILE_PROVIDER_AUTHORITY, zipFile)
        }
    }

    private fun addDatabaseFiles(zip: ZipOutputStream) {
        val dbPath = context.getDatabasePath(AppDatabase.DATABASE_NAME)
        listOf(dbPath.name, "${dbPath.name}-wal", "${dbPath.name}-shm")
            .map { File(dbPath.parentFile!!, it) }
            .filter { it.exists() }
            .forEach { addFileToZip(zip, it, "backup/database/${it.name}") }
    }

    private fun addDirectory(zip: ZipOutputStream, dir: File, prefix: String) {
        if (!dir.exists()) return
        dir.walkTopDown().filter { it.isFile }
            .forEach { addFileToZip(zip, it, "$prefix/${it.relativeTo(dir).path}") }
    }

    private fun addFileToZip(zip: ZipOutputStream, file: File, entry: String) {
        zip.putNextEntry(ZipEntry(entry))
        FileInputStream(file).use { it.copyTo(zip) }
        zip.closeEntry()
    }
}
