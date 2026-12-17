package com.maksmod.cleardialer

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.abs

data class ContactItem(val name: String, val number: String, val color: Color)

val LineageColors = listOf(
    Color(0xFF1A73E8), Color(0xFF1E8E3E), Color(0xFFD93025),
    Color(0xFFF29900), Color(0xFF8E24AA), Color(0xFF00897B), Color(0xFF3949AB)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color(0xFF121316), surface = Color(0xFF1E2025), primary = Color(0xFF8AB4F8))) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LineageDialerScreen()
                }
            }
        }
    }
}

fun loadContacts(context: Context): List<ContactItem> {
    val list = mutableListOf<ContactItem>()
    val seen = mutableSetOf<String>()
    context.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
        null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    )?.use {
        val nameIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val numIdx = it.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
        while (it.moveToNext()) {
            val name = it.getString(nameIdx) ?: continue
            val cleanNum = (it.getString(numIdx) ?: continue).replace("\\s+".toRegex(), "")
            if (seen.add("$name-$cleanNum")) {
                list.add(ContactItem(name, cleanNum, LineageColors[abs(name.hashCode()) % LineageColors.size]))
            }
        }
    }
    return list
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LineageDialerScreen() {
    val context = LocalContext.current
    val haptic = LocalHapticFeedback.current
    var number by remember { mutableStateOf("") }
    var dialpadVisible by remember { mutableStateOf(true) }
    var contacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    var hasContactsPerm by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED)
    }

    val permLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { perms ->
        if (perms[Manifest.permission.READ_CONTACTS] == true) { hasContactsPerm = true; contacts = loadContacts(context) }
        if (perms[Manifest.permission.CALL_PHONE] == true && number.isNotEmpty()) context.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$number")))
    }

    LaunchedEffect(hasContactsPerm) {
        if (hasContactsPerm) contacts = loadContacts(context)
        else permLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE))
    }

    fun makeCall(target: String) {
        if (target.isEmpty()) return
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            context.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$target")))
        } else { number = target; permLauncher.launch(arrayOf(Manifest.permission.CALL_PHONE)) }
    }

    val filtered = remember(number, contacts) {
        if (number.isEmpty()) contacts else contacts.filter { it.number.contains(number) || it.name.contains(number, ignoreCase = true) }
    }

    val keys = listOf(listOf("1" to "", "2" to "ABC", "3" to "DEF"), listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"), listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"), listOf("*" to "", "0" to "+", "#" to ""))

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Surface(color = Color(0xFF1E2025), shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Aps Phone", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF8AB4F8))
                    Text("${contacts.size} kontaktów", fontSize = 13.sp, color = Color.Gray)
                }
            }
            if (!hasContactsPerm) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Button(onClick = { permLauncher.launch(arrayOf(Manifest.permission.READ_CONTACTS)) }) { Text("Pokaż kontakty") }
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth(), contentPadding = PaddingValues(top = 8.dp, bottom = if (dialpadVisible) 410.dp else 96.dp)) {
                    items(filtered) { c ->
                        Row(modifier = Modifier.fillMaxWidth().clickable { makeCall(c.number) }.padding(horizontal = 20.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(c.color), contentAlignment = Alignment.Center) {
                                Text(c.name.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                            }
                            Spacer(modifier = Modifier.width(16.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(c.name, fontSize = 16.sp, fontWeight = FontWeight.Medium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text(c.number, fontSize = 13.sp, color = Color(0xFF9AA0A6))
                            }
                            Text("📞", fontSize = 18.sp)
                        }
                    }
                }
            }
        }
        AnimatedVisibility(visible = dialpadVisible, modifier = Modifier.align(Alignment.BottomCenter)) {
            Surface(color = Color(0xFF1E2025), shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), shadowElevation = 12.dp, modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        TextButton(onClick = { dialpadVisible = false }) { Text("▼", color = Color(0xFF8AB4F8), fontSize = 18.sp) }
                        Text(number.ifEmpty { "Wybierz numer" }, fontSize = if (number.length > 11) 24.sp else 32.sp, color = if (number.isEmpty()) Color.Gray else Color.White, maxLines = 1)
                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).combinedClickable(
                            onClick = { if (number.isNotEmpty()) { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); number = number.dropLast(1) } },
                            onLongClick = { haptic.performHapticFeedback(HapticFeedbackType.LongPress); number = "" }
                        ), contentAlignment = Alignment.Center) { Text("⌫", fontSize = 22.sp, color = Color(0xFF9AA0A6)) }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        keys.forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                                row.forEach { (digit, letters) ->
                                    Surface(modifier = Modifier.width(96.dp).height(58.dp).clip(RoundedCornerShape(29.dp)).clickable {
                                        haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); number += digit
                                    }, shape = RoundedCornerShape(29.dp), color = Color(0xFF2B2E36)) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                            Text(digit, fontSize = 24.sp, fontWeight = FontWeight.Medium, color = Color.White)
                                            if (letters.isNotEmpty()) Text(letters, fontSize = 10.sp, letterSpacing = 1.5.sp, color = Color(0xFF8AB4F8))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(onClick = { makeCall(number) }, colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E8E3E)), shape = RoundedCornerShape(28.dp), modifier = Modifier.width(140.dp).height(56.dp)) {
                        Text("📞  Zadzwoń", fontSize = 17.sp, color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        if (!dialpadVisible) {
            FloatingActionButton(onClick = { dialpadVisible = true }, containerColor = Color(0xFF8AB4F8), contentColor = Color(0xFF121316), shape = RoundedCornerShape(16.dp), modifier = Modifier.align(Alignment.BottomEnd).padding(24.dp)) {
                Text("⠿", fontSize = 26.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
