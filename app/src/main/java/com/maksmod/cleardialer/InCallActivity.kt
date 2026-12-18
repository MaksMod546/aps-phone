package com.maksmod.cleardialer

import android.os.Bundle
import android.telecom.Call
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class InCallActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            OldGoogleInCallScreen(onFinish = { finish() })
        }
    }
}

@Composable
fun OldGoogleInCallScreen(onFinish: () -> Unit) {
    val call by CallManager.currentCall.collectAsState()
    val state by CallManager.callState.collectAsState()
    var isMuted by remember { mutableStateOf(false) }
    var isSpeaker by remember { mutableStateOf(false) }

    LaunchedEffect(call, state) {
        if (call == null || state == Call.STATE_DISCONNECTED) {
            onFinish()
        }
    }

    val number = call?.details?.handle?.schemeSpecificPart ?: "Nieznany numer"
    val stateText = when (state) {
        Call.STATE_DIALING, Call.STATE_CONNECTING -> "Wybieranie numeru..."
        Call.STATE_RINGING -> "Połączenie przychodzące..."
        Call.STATE_ACTIVE -> "Połączono"
        Call.STATE_HOLDING -> "Wstrzymano"
        else -> "Rozłączanie..."
    }

    // Klasyczny układ starego Google Dialer (niebieska góra + ciemny dół)
    Column(modifier = Modifier.fillMaxSize().background(Color(0xFF1A1C1E))) {
        // Górna niebieska sekcja w stylu starego Google Phone
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(0.55f)
                .background(Color(0xFF1A73E8))
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(Modifier.height(16.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(text = stateText, color = Color(0xFFD2E3FC), fontSize = 15.sp)
                Spacer(Modifier.height(8.dp))
                Text(text = number, color = Color.White, fontSize = 32.sp, fontWeight = FontWeight.Normal)
            }
            // Duży okrągły awatar rozmówcy na środku
            Box(
                modifier = Modifier.size(110.dp).clip(CircleShape).background(Color(0xFF174EA6)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Call, contentDescription = null, tint = Color.White, modifier = Modifier.size(54.dp))
            }
            Spacer(Modifier.height(8.dp))
        }

        // Dolna sekcja sterowania połączeniem
        Column(
            modifier = Modifier.fillMaxWidth().weight(0.45f).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            if (state == Call.STATE_RINGING) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    FloatingActionButton(
                        onClick = { call?.disconnect() },
                        containerColor = Color(0xFFD93025),
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(Icons.Rounded.CallEnd, contentDescription = "Odrzuć", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                    FloatingActionButton(
                        onClick = { call?.answer(0) },
                        containerColor = Color(0xFF1E8E3E),
                        shape = CircleShape,
                        modifier = Modifier.size(72.dp)
                    ) {
                        Icon(Icons.Rounded.Call, contentDescription = "Odbierz", tint = Color.White, modifier = Modifier.size(34.dp))
                    }
                }
            } else {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    // Przycisk Wycisz
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { isMuted = !isMuted; CallManager.setMuted(isMuted) },
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(if (isMuted) Color.White else Color(0xFF2C2F33))
                        ) {
                            Icon(Icons.Rounded.MicOff, contentDescription = "Wycisz", tint = if (isMuted) Color.Black else Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Wycisz", color = Color.LightGray, fontSize = 13.sp)
                    }
                    // Przycisk Głośnik
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { isSpeaker = !isSpeaker; CallManager.setSpeaker(isSpeaker) },
                            modifier = Modifier.size(64.dp).clip(CircleShape).background(if (isSpeaker) Color.White else Color(0xFF2C2F33))
                        ) {
                            Icon(Icons.Rounded.VolumeUp, contentDescription = "Głośnik", tint = if (isSpeaker) Color.Black else Color.White, modifier = Modifier.size(28.dp))
                        }
                        Spacer(Modifier.height(6.dp))
                        Text("Głośnik", color = Color.LightGray, fontSize = 13.sp)
                    }
                }

                // Wielka czerwona słuchawka kończenia rozmowy (stary Google Dialer)
                FloatingActionButton(
                    onClick = { call?.disconnect() },
                    containerColor = Color(0xFFD93025),
                    shape = CircleShape,
                    modifier = Modifier.size(74.dp)
                ) {
                    Icon(Icons.Rounded.CallEnd, contentDescription = "Rozłącz", tint = Color.White, modifier = Modifier.size(36.dp))
                }
            }
        }
    }
}
