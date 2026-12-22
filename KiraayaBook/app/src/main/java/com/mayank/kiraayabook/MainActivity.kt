package com.mayank.kiraayabook

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.mayank.kiraayabook.ui.navigation.AppRoot
import com.mayank.kiraayabook.ui.theme.AppTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
                com.mayank.appkit.KitHost {
                    Surface(color = MaterialTheme.colorScheme.background) { AppRoot() }
                }
            }
        }
    }
}
