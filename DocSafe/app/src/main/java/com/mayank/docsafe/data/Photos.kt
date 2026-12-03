package com.mayank.docsafe.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Document photos, kept only in the app's private storage (files/photos), never in the backup file
 * or Android's cloud backup. Imported pictures are turned upright and scaled to at most [MAX_SIDE] px.
 */
class PhotoStore(private val context: Context) {
    private val dir = File(context.filesDir, "photos").apply { mkdirs() }

    fun file(name: String) = File(dir, name)

    /** Copies the picture at [uri] into the app. Returns the stored file name, or null if it is not a readable image. */
    suspend fun import(uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val cr = context.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@runCatching null
            val opts = BitmapFactory.Options().apply { inSampleSize = sample(bounds.outWidth, bounds.outHeight, MAX_SIDE) }
            var bmp = cr.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) } ?: return@runCatching null
            val rotation = runCatching { cr.openInputStream(uri)?.use { ExifInterface(it).rotationDegrees() } }.getOrNull() ?: 0
            if (rotation != 0) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.width, bmp.height, Matrix().apply { postRotate(rotation.toFloat()) }, true)
            val scale = MAX_SIDE.toFloat() / maxOf(bmp.width, bmp.height)
            if (scale < 1f) bmp = Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
            val name = UUID.randomUUID().toString() + ".jpg"
            file(name).outputStream().use { bmp.compress(Bitmap.CompressFormat.JPEG, 85, it) }
            name
        }.getOrNull()
    }

    /** Decodes a stored photo no bigger than about [maxSide] px (for thumbnails and the viewer). */
    suspend fun load(name: String, maxSide: Int): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val f = file(name)
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(f.path, bounds)
            BitmapFactory.decodeFile(f.path, BitmapFactory.Options().apply { inSampleSize = sample(bounds.outWidth, bounds.outHeight, maxSide) })
        }.getOrNull()
    }

    suspend fun delete(names: List<String>) = withContext(Dispatchers.IO) { names.forEach { file(it).delete() } }

    /** Removes files no longer referenced by any photo row (after a restore or a crash mid-delete). */
    suspend fun keepOnly(names: Collection<String>) = withContext(Dispatchers.IO) {
        val keep = names.toSet()
        dir.listFiles()?.filter { it.name !in keep }?.forEach { it.delete() }
    }

    /** A temporary file the camera app writes to, shared through the FileProvider. */
    fun captureUri(): Uri {
        val f = File(context.cacheDir, "capture/photo.jpg").apply { parentFile?.mkdirs(); delete() }
        return FileProvider.getUriForFile(context, context.packageName + ".files", f)
    }

    /** Share sheet for one photo (e.g. send a licence copy on WhatsApp). Read access is granted only to the chosen app. */
    fun shareIntent(name: String): Intent {
        val uri = FileProvider.getUriForFile(context, context.packageName + ".files", file(name))
        return Intent.createChooser(
            Intent(Intent.ACTION_SEND).setType("image/jpeg").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION), null,
        )
    }

    private fun ExifInterface.rotationDegrees(): Int = when (getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90
        ExifInterface.ORIENTATION_ROTATE_180 -> 180
        ExifInterface.ORIENTATION_ROTATE_270 -> 270
        else -> 0
    }

    private fun sample(w: Int, h: Int, max: Int): Int {
        var s = 1
        while (maxOf(w, h) / (s * 2) >= max) s *= 2
        return s
    }

    companion object { const val MAX_SIDE = 2000 }
}
