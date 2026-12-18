package com.maksmod.cleardialer

import android.Manifest
import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.ContactsContract
import android.telecom.TelecomManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import kotlin.math.abs

data class ContactItem(val name: String, val number: String, val color: Color)

val AvatarColors = listOf(
    Color(0xFF1A73E8), Color(0xFF1E8E3E), Color(0xFFD93025),
    Color(0xFFF29900), Color(0xFF8E24AA), Color(0xFF00897B)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        requestDefaultDialerRole()
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(background = Color(0xFF121316), surface = Color(0xFF1E2025))) {
                Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                    LineageDialer(this)
                }
            }
        }
    }

    private fun requestDefaultDialerRole() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val rm = getSystemService(RoleManager::class.java)
            if (rm != null && rm.isRoleAvailable(RoleManager.ROLE_DIALER) && !rm.isRoleHeld(RoleManager.ROLE_DIALER)) {
                startActivityForResult(rm.createRequestRoleIntent(RoleManager.ROLE_DIALER), 101)
            }
        } else {
            val tm = getSystemService(Context.TELECOM_SERVICE) as? TelecomManager
            if (tm != null && tm.defaultDialerPackage != packageName) {
                val intent = Intent(TelecomManager.ACTION_CHANGE_DEFAULT_DIALER).putExtra(TelecomManager.EXTRA_CHANGE_DEFAULT_DIALER_PACKAGE_NAME, packageName)
                startActivity(intent)
            }
        }
    }
}

fun getContacts(ctx: Context): List<ContactItem> {
    val res = mutableListOf<ContactItem>()
    ctx.contentResolver.query(
        ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
        arrayOf(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME, ContactsContract.CommonDataKinds.Phone.NUMBER),
        null, null, ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME + " ASC"
    )?.use { c ->
        val nIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
        val pIdx = c.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
        while (c.moveToNext()) {
            val name = c.getString(nIdx) ?: continue
            val num = (c.getString(pIdx) ?: continue).replace(" ", "")
            res.add(ContactItem(name, num, AvatarColors[abs(name.hashCode()) % AvatarColors.size]))
        }
    }
    return res.distinctBy { it.name + it.number }
}

@Composable
fun LineageDialer(ctx: Context) {
    var num by remember { mutableStateOf("") }
    var showPad by remember { mutableStateOf(true) }
    var contacts by remember { mutableStateOf<List<ContactItem>>(emptyList()) }
    var permOk by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(ctx, Manifest.permission.READ_CONTACTS) == PackageManager.PERMISSION_GRANTED)
    }

    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { p ->
        if (p[Manifest.permission.READ_CONTACTS] == true) { permOk = true; contacts = getContacts(ctx) }
        if (p[Manifest.permission.CALL_PHONE] == true && num.isNotEmpty()) ctx.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$num")))
    }

    LaunchedEffect(permOk) {
        if (permOk) contacts = getContacts(ctx)
        else launcher.launch(arrayOf(Manifest.permission.READ_CONTACTS, Manifest.permission.CALL_PHONE))
    }

    fun call(target: String) {
        if (target.isEmpty()) return
        if (ContextCompat.checkSelfPermission(ctx, Manifest.permission.CALL_PHONE) == PackageManager.PERMISSION_GRANTED) {
            ctx.startActivity(Intent(Intent.ACTION_CALL, Uri.parse("tel:$target")))
        } else { num = target; launcher.launch(arrayOf(Manifest.permission.CALL_PHONE)) }
    }

    val list = remember(num, contacts) {
        if (num.isEmpty()) contacts else contacts.filter { it.number.contains(num) || it.name.contains(num, true) }
    }

    val keys = listOf(
        listOf("1" to "", "2" to "ABC", "3" to "DEF"),
        listOf("4" to "GHI", "5" to "JKL", "6" to "MNO"),
        listOf("7" to "PQRS", "8" to "TUV", "9" to "WXYZ"),
        listOf("*" to "", "0" to "+", "#" to "")
    )

    Scaffold(
        topBar = {
            Surface(color = Color(0xFF1E2025), shape = RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp)) {
                Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Aps Phone", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color(0xFF8AB4F8))
                    Text("${contacts.size}", color = Color.Gray)
                }
            }
        },
        floatingActionButton = {
            if (!showPad) {
                FloatingActionButton(onClick = { showPad = true }, containerColor = Color(0xFF8AB4F8)) {
                    Text("⠿", fontSize = 24.sp, color = Color.Black)
                }
            }
        },
        bottomBar = {
            if (showPad) {
                Surface(color = Color(0xFF1E2025), shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)) {
                    Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(onClick = { showPad = false }) { Text("▼", color = Color(0xFF8AB4F8)) }
                            Text(num.ifEmpty { "Wybierz numer" }, fontSize = 28.sp, color = Color.White, maxLines = 1)
                            TextButton(onClick = { if (num.isNotEmpty()) num = num.dropLast(1) }) { Text("⌫", fontSize = 22.sp, color = Color.Gray) }
                        }
                        Spacer(Modifier.height(8.dp))
                        keys.forEach { row ->
                            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                                row.forEach { (d, l) ->
                                    Surface(
                                        modifier = Modifier.width(96.dp).height(54.dp).clip(RoundedCornerShape(27.dp)).clickable { num += d },
                                        color = Color(0xFF2B2E36)
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                            Text(d, fontSize = 22.sp, color = Color.White)
                                            if (l.isNotEmpty()) Text(l, fontSize = 10.sp, color = Color(0xFF8AB4F8))
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        // Klasyczny przycisk połączenia z ikoną Google Phone
                        Button(
                            onClick = { call(num) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1A73E8)),
                            shape = CircleShape,
                            modifier = Modifier.size(68.dp),
                            contentPadding = PaddingValues(0.dp)
                        ) {
                            Icon(Icons.Rounded.Call, contentDescription = "Zadzwoń", tint = Color.White, modifier = Modifier.size(32.dp))
                        }
                    }
                }
            }
        }
    ) { pad ->
        LazyColumn(Modifier.fillMaxSize().padding(pad)) {
            items(list) { c ->
                Row(Modifier.fillMaxWidth().clickable { call(c.number) }.padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(44.dp).clip(CircleShape).background(c.color), contentAlignment = Alignment.Center) {
                        Text(c.name.firstOrNull()?.uppercase() ?: "?", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(c.name, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                        Text(c.number, color = Color.Gray, fontSize = 13.sp)

                    }
                    Icon(Icons.Rounded.Call, contentDescription = null, tint = Color(0xFF8AB4F8), modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
