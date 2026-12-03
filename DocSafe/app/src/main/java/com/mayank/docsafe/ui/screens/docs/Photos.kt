package com.mayank.docsafe.ui.screens.docs

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.mayank.docsafe.R
import com.mayank.docsafe.data.PhotoStore
import com.mayank.docsafe.domain.Photo

@Composable
private fun rememberPhoto(store: PhotoStore, file: String, maxSide: Int): Bitmap? {
    val bmp by produceState<Bitmap?>(null, file, maxSide) { value = store.load(file, maxSide) }
    return bmp
}

@Composable
fun PhotoThumb(store: PhotoStore, p: Photo, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bmp = rememberPhoto(store, p.file, 400)
    Box(
        modifier.aspectRatio(1f).clip(MaterialTheme.shapes.small).background(MaterialTheme.colorScheme.surfaceVariant).clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (bmp != null) Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        else CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
    }
}

/** Full-screen photo with share and delete. */
@Composable
fun PhotoViewer(store: PhotoStore, p: Photo, onDismiss: () -> Unit, onDelete: () -> Unit) {
    val ctx = LocalContext.current
    val bmp = rememberPhoto(store, p.file, 2000)
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(color = Color.Black, modifier = Modifier.fillMaxSize()) {
            Column {
                Box(Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    if (bmp != null) Image(bmp.asImageBitmap(), null, contentScale = ContentScale.Fit, modifier = Modifier.fillMaxSize())
                    else CircularProgressIndicator()
                }
                Row(Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                    TextButton(onClick = { runCatching { ctx.startActivity(store.shareIntent(p.file)) } }) { Text(stringResource(R.string.action_share), color = Color.White) }
                    TextButton(onClick = { onDelete(); onDismiss() }) { Text(stringResource(R.string.action_delete), color = Color(0xFFFF8A80)) }
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_close), color = Color.White) }
                }
            }
        }
    }
}
