package com.example.bencanasiaga

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.material3.MaterialTheme
import com.example.bencanasiaga.ui.AppRoot
import com.example.bencanasiaga.ui.GempaViewModel

class MainActivity : ComponentActivity() {
    private val vm: GempaViewModel by viewModels()
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { AppRoot(vm) } }
    }
}
