package com.example.berliner_notfallrettung_sop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import com.example.berliner_notfallrettung_sop.ui.SopScreen
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.berliner_notfallrettung_sop.ui.theme.BerlinerNotfallrettungSOPTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BerlinerNotfallrettungSOPTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    SopScreen(
                        modifier = Modifier.padding(innerPadding),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainActivityPreview() {
    BerlinerNotfallrettungSOPTheme {
        SopScreen()
    }
}