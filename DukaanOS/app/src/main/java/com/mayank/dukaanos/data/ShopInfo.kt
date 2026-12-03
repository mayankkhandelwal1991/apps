package com.mayank.dukaanos.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Shop name, phone and address line printed at the top of shared bills. */
data class ShopDetails(val name: String = "", val phone: String = "", val address: String = "", val footer: String = "")

class ShopInfo(context: Context) {
    private val prefs = context.getSharedPreferences("shop", Context.MODE_PRIVATE)
    private val _details = MutableStateFlow(read())
    val details: StateFlow<ShopDetails> = _details.asStateFlow()

    private fun read() = ShopDetails(prefs.getString("name", "")!!, prefs.getString("phone", "")!!, prefs.getString("address", "")!!, prefs.getString("footer", "")!!)

    fun save(d: ShopDetails) {
        prefs.edit().putString("name", d.name).putString("phone", d.phone).putString("address", d.address).putString("footer", d.footer).apply()
        _details.value = d
    }
}
