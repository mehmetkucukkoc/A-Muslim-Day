package com.example.core.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.DocumentsContract
import android.provider.MediaStore
import android.util.Log
import androidx.annotation.StringRes
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.example.R
import java.io.File
import java.io.OutputStream
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/**
 * Automatic backup: the same file as the manual backup, written on a schedule the user picks
 * (every 24 hours at midnight by default). Only one file is kept and it is overwritten each time.
 * It goes to a folder the user chose, or else to Downloads/A Muslim's Day on the phone.
 */
object AutoBackup {
    enum class Interval(val hours: Long, @StringRes val title: Int) {
        OFF(0, R.string.ab_off),
        H1(1, R.string.ab_1h),
        H3(3, R.string.ab_3h),
        H6(6, R.string.ab_6h),
        H12(12, R.string.ab_12h),
        H24(24, R.string.ab_24h),
        WEEK(24 * 7, R.string.ab_week),
        MONTH(24 * 30, R.string.ab_month)
    }

    const val FILE_NAME = "muslims-day-auto-backup.zip"
    private const val FOLDER = "A Muslim's Day"
    private const val PREFS = "core_auto_backup"
    private const val WORK = "auto_backup"

    private fun prefs(c: Context) = c.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun interval(c: Context): Interval =
        runCatching { Interval.valueOf(prefs(c).getString("interval", null) ?: Interval.H24.name) }.getOrDefault(Interval.H24)

    fun setInterval(c: Context, i: Interval) {
        prefs(c).edit().putString("interval", i.name).apply()
        schedule(c, replace = true)
    }

    /** The folder the user picked (a document tree), or null for the default Downloads folder. */
    fun folder(c: Context): Uri? = prefs(c).getString("tree", null)?.let(Uri::parse)

    fun setFolder(c: Context, tree: Uri?) {
        if (tree != null) {
            runCatching {
                c.contentResolver.takePersistableUriPermission(
                    tree, Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                )
            }
        }
        prefs(c).edit().apply { if (tree == null) remove("tree") else putString("tree", tree.toString()) }.apply()
    }

    fun lastBackup(c: Context): Long = prefs(c).getLong("last_ok", 0L)

    /** Plans the periodic job. Called at start-up and whenever the setting changes. */
    fun schedule(c: Context, replace: Boolean = false) {
        val wm = runCatching { WorkManager.getInstance(c.applicationContext) }.getOrNull() ?: return
        val i = interval(c)
        if (i == Interval.OFF) {
            wm.cancelUniqueWork(WORK)
            return
        }
        // Daily and longer intervals run at midnight; shorter ones start one interval from now.
        val delay = if (i.hours >= 24) {
            Duration.between(LocalDateTime.now(), LocalDate.now().plusDays(1).atStartOfDay()).toMinutes().coerceAtLeast(1)
        } else i.hours * 60
        val request = PeriodicWorkRequestBuilder<AutoBackupWorker>(i.hours, TimeUnit.HOURS)
            .setInitialDelay(delay, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniquePeriodicWork(
            WORK,
            if (replace) ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE else ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    /** Writes the backup now. Returns true when the file was written. */
    fun runNow(c: Context): Boolean {
        val ok = runCatching { open(c)?.use { Backup.writeZip(c, it); true } ?: false }
            .onFailure { Log.w("AutoBackup", "Backup failed", it) }
            .getOrDefault(false)
        if (ok) prefs(c).edit().putLong("last_ok", System.currentTimeMillis()).apply()
        return ok
    }

    /** Opens the single backup file for writing, replacing what was there. */
    private fun open(c: Context): OutputStream? {
        val resolver = c.contentResolver
        folder(c)?.let { tree ->
            val dir = DocumentsContract.buildDocumentUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
            val existing = findChild(c, tree, FILE_NAME)
            val doc = existing ?: DocumentsContract.createDocument(resolver, dir, "application/zip", FILE_NAME)
            if (doc != null) return resolver.openOutputStream(doc, "wt")
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
            val path = Environment.DIRECTORY_DOWNLOADS + "/" + FOLDER + "/"
            val found = resolver.query(
                collection, arrayOf(MediaStore.MediaColumns._ID),
                "${MediaStore.MediaColumns.DISPLAY_NAME}=? AND ${MediaStore.MediaColumns.RELATIVE_PATH}=?",
                arrayOf(FILE_NAME, path), null
            )?.use { cur -> if (cur.moveToFirst()) android.content.ContentUris.withAppendedId(collection, cur.getLong(0)) else null }
            val uri = found ?: resolver.insert(collection, ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, FILE_NAME)
                put(MediaStore.MediaColumns.MIME_TYPE, "application/zip")
                put(MediaStore.MediaColumns.RELATIVE_PATH, path)
            })
            return uri?.let { resolver.openOutputStream(it, "wt") }
        }
        val dir = c.getExternalFilesDir("backup") ?: return null
        dir.mkdirs()
        return File(dir, FILE_NAME).outputStream()
    }

    private fun findChild(c: Context, tree: Uri, name: String): Uri? {
        val children = DocumentsContract.buildChildDocumentsUriUsingTree(tree, DocumentsContract.getTreeDocumentId(tree))
        return runCatching {
            c.contentResolver.query(
                children,
                arrayOf(DocumentsContract.Document.COLUMN_DOCUMENT_ID, DocumentsContract.Document.COLUMN_DISPLAY_NAME),
                null, null, null
            )?.use { cur ->
                while (cur.moveToNext()) {
                    if (cur.getString(1) == name) return@use DocumentsContract.buildDocumentUriUsingTree(tree, cur.getString(0))
                }
                null
            }
        }.getOrNull()
    }

    /** A short, readable name for where the backups go. */
    fun folderLabel(c: Context): String {
        val tree = folder(c) ?: return c.getString(R.string.ab_default_folder)
        return runCatching { DocumentsContract.getTreeDocumentId(tree).substringAfter(':').ifBlank { "/" } }.getOrDefault(tree.toString())
    }
}

class AutoBackupWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result = if (AutoBackup.runNow(applicationContext)) Result.success() else Result.retry()
}
