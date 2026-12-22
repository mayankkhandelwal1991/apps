package com.mayank.docsafe

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.mayank.docsafe.ui.navigation.AppRoot
import com.mayank.docsafe.ui.screens.lock.LockGate
import com.mayank.docsafe.ui.theme.AppTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions, and the lock prompt can show. */
class MainActivity : AppCompatActivity() {
    private val lock get() = (application as AppMain).container.lock

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                com.mayank.appkit.KitHost {
                    Surface(color = MaterialTheme.colorScheme.background) { LockGate { AppRoot() } }
                }
            }
        }
    }

    override fun onStart() { super.onStart(); lock.onForeground() }
    override fun onStop() { super.onStop(); lock.onBackground() }
}
