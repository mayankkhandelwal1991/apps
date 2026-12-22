package com.mayank.billbuddy

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.mayank.billbuddy.ui.navigation.BillRoot
import com.mayank.billbuddy.ui.theme.BillTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions. */
class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            BillTheme {
                com.mayank.appkit.KitHost {
                    Surface(color = MaterialTheme.colorScheme.background) { BillRoot() }
                }
            }
        }
    }
}
