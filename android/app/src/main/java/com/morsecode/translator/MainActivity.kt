package com.morsecode.translator

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.morsecode.translator.ui.MorseTranslatorScreen
import com.morsecode.translator.ui.theme.MorseCodeTranslatorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MorseCodeTranslatorTheme {
                MorseTranslatorScreen()
            }
        }
    }
}
