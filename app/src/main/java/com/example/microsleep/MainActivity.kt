package com.example.microsleep

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.microsleep.ui.theme.MicrosleepTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MicrosleepTheme {
                ZenrixaApp()
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainPreview() {
    MicrosleepTheme {
        ZenrixaApp()
    }
}
