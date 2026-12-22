package com.mayank.udhaaros

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.Surface
import androidx.compose.material3.MaterialTheme
import com.mayank.udhaaros.ui.navigation.UdhaarRoot
import com.mayank.udhaaros.ui.theme.UdhaarTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            UdhaarTheme {
                com.mayank.appkit.KitHost {
                    Surface(color = MaterialTheme.colorScheme.background) { UdhaarRoot() }
                }
            }
        }
    }
}
