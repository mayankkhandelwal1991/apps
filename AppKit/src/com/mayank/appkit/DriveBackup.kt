package com.mayank.appkit

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import java.io.File
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Google Drive backup without a Google sign-in inside the app: the backup file (the app's own CSV backup)
 * is handed to the Google Drive app, which uploads it to the user's Drive. Restoring uses the normal
 * file picker, where Google Drive is listed. Nothing goes to us; the app keeps no Google account access.
 */
internal object DriveBackup {
    private const val DRIVE = "com.google.android.apps.docs"

    fun fileName(ext: String = "csv") = "${AppKit.appName.ifBlank { "Backup" }}-backup-${LocalDate.now()}.$ext"

    /** Writes [text] to a private cache file; returns the send intent with a content URI other apps can read. */
    fun prepare(context: Context, text: String, ext: String = "csv", mime: String = "text/csv"): Intent {
        val dir = File(context.cacheDir, "appkit_backup").apply { mkdirs() }
        dir.listFiles()?.forEach { it.delete() }
        val file = File(dir, fileName(ext))
        file.writeText(text)
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.appkit.files", file)
        return Intent(Intent.ACTION_SEND)
            .setType(mime)
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_TITLE, file.name)
            .putExtra(Intent.EXTRA_SUBJECT, file.name)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            .apply { clipData = ClipData.newRawUri(file.name, uri) }
    }

    /** Main thread: hands the file to the Drive app (or a chooser if Drive is missing). */
    fun send(context: Context, send: Intent): Boolean {
        AdManager.skipNextAppOpen()
        return try {
            context.startActivity(Intent(send).setPackage(DRIVE))
            true
        } catch (_: ActivityNotFoundException) {
            // No Drive app: let the user choose (Drive in a browser, Gmail, WhatsApp to self...).
            runCatching { context.startActivity(Intent.createChooser(send, send.getStringExtra(Intent.EXTRA_TITLE))) }.isSuccess
        }
    }
}

/**
 * Settings card: "Back up to Google Drive" and "Restore from Google Drive".
 * [makeBackup] returns the app's backup text (the same CSV as Export). [onRestore] opens the app's own
 * restore flow (its file picker), where the user picks the file from Google Drive.
 */
@Composable
fun KitDriveBackupCard(
    hasData: Boolean,
    makeBackup: suspend () -> String,
    onRestore: (() -> Unit)?,
    modifier: Modifier = Modifier,
    ext: String = "csv",
    mime: String = "text/csv",
) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    val noDrive = tr("Could not open Google Drive", "Google Drive नहीं खुल सका")
    Card(
        modifier.fillMaxWidth().testTag("kit_drive"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("☁️  ", style = MaterialTheme.typography.titleMedium)
                Text(tr("Google Drive backup", "Google Drive बैकअप"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(
                if (onRestore != null) tr(
                    "Keep a copy of your data in your own Google Drive, safe if you lose or change your phone. In Drive, tap Upload / Save. To restore, tap Restore and pick the file from Drive.",
                    "अपना डेटा अपने Google Drive में रखें, फ़ोन खोने या बदलने पर भी सुरक्षित। Drive में Upload / Save दबाएँ। वापस लाने के लिए Restore दबाएँ और Drive से फ़ाइल चुनें।",
                ) else tr(
                    "Save a copy of all your records as a spreadsheet file (CSV) in your own Google Drive. In Drive, tap Upload / Save.",
                    "अपने सारे रिकॉर्ड की एक कॉपी स्प्रेडशीट फ़ाइल (CSV) के रूप में अपने Google Drive में रखें। Drive में Upload / Save दबाएँ।",
                ),
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Button(
                    onClick = {
                        busy = true
                        scope.launch {
                            val text = runCatching { makeBackup() }.getOrNull()
                            val intent = text?.let { withContext(Dispatchers.IO) { runCatching { DriveBackup.prepare(ctx, it, ext, mime) }.getOrNull() } }
                            val ok = intent != null && DriveBackup.send(ctx, intent)
                            busy = false
                            if (!ok) Toast.makeText(ctx, noDrive, Toast.LENGTH_SHORT).show()
                        }
                    },
                    enabled = hasData && !busy,
                    modifier = Modifier.weight(1.5f).testTag("kit_drive_backup"),
                ) { Text(tr("Back up to Drive", "Drive पर बैकअप"), maxLines = 1) }
                if (onRestore != null) OutlinedButton(
                    onClick = { AdManager.skipNextAppOpen(); onRestore() },
                    modifier = Modifier.weight(1f).testTag("kit_drive_restore"),
                ) { Text(tr("Restore", "वापस लाएँ")) }
            }
        }
    }
}
