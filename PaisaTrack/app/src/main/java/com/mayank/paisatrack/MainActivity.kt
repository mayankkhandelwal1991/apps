package com.mayank.paisatrack

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.mayank.paisatrack.ui.navigation.PaisaRoot
import com.mayank.paisatrack.ui.theme.PaisaTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            PaisaTheme {
                com.mayank.appkit.KitHost {
                    Surface(color = MaterialTheme.colorScheme.background) { PaisaRoot() }
                }
            }
        }
    }
}
