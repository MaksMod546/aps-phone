package com.maksmod.cleardialer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SimpleDialer()
                }
            }
        }
    }
}

@Composable
fun SimpleDialer() {
    val context = LocalContext.current
    var number by remember { mutableStateOf("") }

    val callLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted && number.isNotEmpty()) {
            context.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
        }
    }

    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("*", "0", "#")
    )

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        Text(
            text = number.ifEmpty { "Wpisz numer" },
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
        )
        Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
            keys.forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                    row.forEach { digit ->
                        Surface(
                            modifier = Modifier.size(80.dp).clickable { number += digit },
                            shape = CircleShape,
                            color = Color(0xFF2C2C2C)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = digit, fontSize = 28.sp, color = Color.White)
                            }
                        }
                    }
                }
            }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Button(
                onClick = {
                    if (number.isNotEmpty()) {
                        val ok = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CALL_PHONE
                        ) == PackageManager.PERMISSION_GRANTED
                        if (ok) {
                            context.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
                        } else {
                            callLauncher.launch(Manifest.permission.CALL_PHONE)
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2E7D32)),
                shape = CircleShape,
                modifier = Modifier.size(80.dp)
            ) {
                Text("📞", fontSize = 28.sp)
            }
            if (number.isNotEmpty()) {
                TextButton(onClick = { number = number.dropLast(1) }) {
                    Text("⌫", fontSize = 28.sp, color = Color.LightGray)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))
    }
}
