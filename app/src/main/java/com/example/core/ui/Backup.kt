package com.example.core.ui

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import java.io.File
import java.time.LocalDate
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/**
 * Backup without an account: the app's own settings and records (trackers, missed prayers, khatm,
 * favourites) packed into one file that the user saves wherever they like. Nothing is uploaded.
 */
object Backup {
    private const val MARKER = "muslims-day-backup.txt"
    private val DIRS = listOf("shared_prefs", "databases")

    fun fileName(): String = "muslims-day-backup-${LocalDate.now()}.zip"

    fun export(context: Context, uri: Uri): Boolean = runCatching {
        val dataDir = File(context.applicationInfo.dataDir)
        context.contentResolver.openOutputStream(uri)!!.use { os ->
            ZipOutputStream(os).use { zip ->
                zip.putNextEntry(ZipEntry(MARKER)); zip.write("1".toByteArray()); zip.closeEntry()
                DIRS.forEach { dir ->
                    File(dataDir, dir).listFiles()?.filter { it.isFile }?.forEach { f ->
                        zip.putNextEntry(ZipEntry("$dir/${f.name}"))
                        f.inputStream().use { it.copyTo(zip) }
                        zip.closeEntry()
                    }
                }
            }
        }
    }.isSuccess

    /** Replaces the app's data with the backup. The app must restart right after. */
    fun restore(context: Context, uri: Uri): Boolean = runCatching {
        val entries = mutableMapOf<String, ByteArray>()
        context.contentResolver.openInputStream(uri)!!.use { input ->
            ZipInputStream(input).use { zip ->
                while (true) {
                    val e = zip.nextEntry ?: break
                    if (!e.isDirectory) entries[e.name] = zip.readBytes()
                }
            }
        }
        require(entries.containsKey(MARKER))
        val dataDir = File(context.applicationInfo.dataDir)
        // Old journal files of a replaced database would not match it, so they go first.
        entries.keys.filter { it.startsWith("databases/") }.forEach { name ->
            val base = File(name).name
            if (!base.endsWith("-wal") && !base.endsWith("-shm")) {
                listOf("-wal", "-shm", "-journal").forEach { File(File(dataDir, "databases"), base + it).delete() }
            }
        }
        entries.forEach { (name, bytes) ->
            val dir = name.substringBefore('/', "")
            if (dir in DIRS) {
                // Only the bare file name is used, so nothing can be written outside the app's folders.
                val target = File(File(dataDir, dir).apply { mkdirs() }, File(name).name)
                target.writeBytes(bytes)
            }
        }
    }.isSuccess

    fun restart(context: Context) {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
            ?.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        if (intent != null) context.startActivity(intent)
        (context as? Activity)?.finishAffinity()
        Runtime.getRuntime().exit(0)
    }
}

/** The two rows in Settings. */
@Composable
fun BackupRows() {
    val context = LocalContext.current
    var pending by remember { mutableStateOf<Uri?>(null) }
    val exporter = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/zip")) { uri ->
        if (uri != null) {
            val ok = Backup.export(context, uri)
            Toast.makeText(context, if (ok) R.string.backup_done else R.string.backup_failed, Toast.LENGTH_SHORT).show()
        }
    }
    val importer = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri -> if (uri != null) pending = uri }

    Column {
        BackupRow(Icons.Outlined.SaveAlt, stringResource(R.string.set_backup), stringResource(R.string.set_backup_d)) {
            exporter.launch(Backup.fileName())
        }
        BackupRow(Icons.Outlined.CloudDownload, stringResource(R.string.set_restore), stringResource(R.string.set_restore_d)) {
            importer.launch(arrayOf("application/zip", "application/octet-stream", "*/*"))
        }
    }

    pending?.let { uri ->
        AlertDialog(
            onDismissRequest = { pending = null },
            containerColor = Sky.Card,
            title = { Text(stringResource(R.string.restore_confirm_title), color = Sky.Ink) },
            text = { Text(stringResource(R.string.restore_confirm_body), color = Sky.InkSoft) },
            confirmButton = {
                TextButton(onClick = {
                    pending = null
                    if (Backup.restore(context, uri)) Backup.restart(context)
                    else Toast.makeText(context, R.string.restore_failed, Toast.LENGTH_LONG).show()
                }) { Text(stringResource(R.string.restore_yes), color = Sky.Ink) }
            },
            dismissButton = { TextButton(onClick = { pending = null }) { Text(stringResource(R.string.kit_cancel), color = Sky.Muted) } }
        )
    }
}

@Composable
private fun BackupRow(icon: ImageVector, title: String, detail: String, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = Sky.InkSoft, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, fontSize = 15.sp, color = Sky.Ink)
            Text(detail, fontSize = 12.sp, lineHeight = 16.sp, color = Sky.Muted)
        }
    }
}
