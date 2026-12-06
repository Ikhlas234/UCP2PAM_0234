package com.ikhlas.ternakku

import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import com.ikhlas.ternakku.ui.theme.TernakKUTheme
import com.ikhlas.ternakku.uicontroller.TernakApp

class MainActivity : ComponentActivity() {

    // Android 17 memblokir akses ke jaringan lokal (server backend di laptop)
    // sampai pengguna memberi izin ini.
    private val izinJaringanLokal = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mintaIzinJaringanLokal()
        enableEdgeToEdge()
        setContent {
            TernakKUTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    TernakApp(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }

    private fun mintaIzinJaringanLokal() {
        val izin = IZIN_JARINGAN_LOKAL
        if (ContextCompat.checkSelfPermission(this, izin) != PackageManager.PERMISSION_GRANTED) {
            izinJaringanLokal.launch(izin)
        }
    }

    companion object {
        private const val IZIN_JARINGAN_LOKAL = "android.permission.ACCESS_LOCAL_NETWORK"
    }
}
