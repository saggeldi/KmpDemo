package com.shageldi.kmpdemo

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.khealth.KHealth
import com.khealth.sampleCheckAllPerms
import com.khealth.sampleReadData
import com.khealth.sampleRequestAllPerms
import com.khealth.sampleWriteData
import com.shageldi.kmpdemo.ui.theme.KmpDemoTheme

class MainActivity : ComponentActivity() {
    private val kHealth = KHealth(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        kHealth.initialise()
        setContent {
            KmpDemoTheme {
                App()
//                Surface(
//                    modifier = Modifier.fillMaxSize(),
//                    color = MaterialTheme.colorScheme.background
//                ) {
//                    Column(
//                        modifier = Modifier
//                            .fillMaxSize()
//                            .wrapContentSize(),
//                        horizontalAlignment = Alignment.CenterHorizontally,
//                        verticalArrangement = Arrangement.spacedBy(24.dp),
//                    ) {
//                        Text(
//                            text = "Please open your logs to check outputs of all button clicks",
//                            textAlign = TextAlign.Center,
//                        )
//
//                        Button(onClick = { sampleCheckAllPerms(kHealth) }) {
//                            Text("Check All Permissions")
//                        }
//
//                        Button(onClick = { sampleRequestAllPerms(kHealth) }) {
//                            Text("Request All Permissions")
//                        }
//
//                        Button(onClick = { sampleWriteData(kHealth) }) {
//                            Text("Write Data")
//                        }
//                        Button(onClick = { sampleReadData(kHealth) }) {
//                            Text("Read Data")
//                        }
//                    }
//                }
            }
        }
    }
}

@Preview
@Composable
fun AppAndroidPreview() {
    App()
}