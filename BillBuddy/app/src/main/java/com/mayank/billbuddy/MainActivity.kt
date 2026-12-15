package com.mayank.billbuddy

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.CompositionLocalProvider
import com.mayank.billbuddy.ui.navigation.BillRoot
import com.mayank.billbuddy.ui.theme.BillTheme

/** AppCompatActivity so per-app language (English/Hindi) works on all supported Android versions. */
class MainActivity : AppCompatActivity() {
    private lateinit var ads: Ads

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        ads = Ads(this)
        setContent {
            CompositionLocalProvider(LocalAds provides ads) {
                BillTheme {
                    Surface(color = MaterialTheme.colorScheme.background) { BillRoot() }
                }
            }
        }
        ads.start()
    }

    override fun onResume() { super.onResume(); ads.resume() }
    override fun onPause() { ads.pause(); super.onPause() }
    override fun onDestroy() { ads.destroy(); super.onDestroy() }
}
