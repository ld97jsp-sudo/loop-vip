package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.viewmodel.IptvViewModel
import com.example.ui.theme.*

@Composable
fun SettingsScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    val account by viewModel.authorizedAccount.collectAsState()
    val developerUnlocked by viewModel.developerUnlocked.collectAsState()

    var showPasswordDialog by remember { mutableStateOf(false) }
    var passwordError by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // User Profile Info Card
        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = CardAdminBg),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElementDim.copy(alpha = 0.25f), MaterialTheme.shapes.large)
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Profile",
                        tint = PrimaryLight,
                        modifier = Modifier.size(48.dp)
                    )
                    Column {
                        Text(
                            text = "اشتراكك الحالي",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = "حسابك مفعل بواسطة كود Loop",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGrayLight
                        )
                    }
                }

                HorizontalDivider(color = ElementDim.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("الكود المفعل:", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    Text(
                        text = account?.code ?: "-",
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = PrimaryLight
                    )
                }

                if (developerUnlocked) {
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("سيرفر الاتصال:", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        Text(account?.host ?: "-", style = MaterialTheme.typography.bodyMedium, color = TextWhite, maxLines = 1)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("اسم المستخدم:", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                        Text(account?.user ?: "-", style = MaterialTheme.typography.bodyMedium, color = TextWhite)
                    }
                }
            }
        }

        // Developer Section trigger
        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = CardAdminBgAlt),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElementDim.copy(alpha = 0.25f), MaterialTheme.shapes.large)
                .clickable {
                    if (developerUnlocked) {
                        // Already unlocked, let's keep it open or close
                        viewModel.lockDeveloperMode()
                    } else {
                        showPasswordDialog = true
                    }
                }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (developerUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                        contentDescription = "Developer Settings",
                        tint = if (developerUnlocked) Success else PrimaryLight,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "لوحة التحكم (قسم المطور)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = if (developerUnlocked) "اضغط لإخفاء لوحة التحكم بالأكواد" else "إضافة وتعديل الأكواد والتحكم الفعلي",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGrayLight
                        )
                    }
                }
                Icon(
                    imageVector = if (developerUnlocked) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint = TextMuted
                )
            }
        }

        // Animated Developer Options Menu inside current screen
        AnimatedVisibility(
            visible = developerUnlocked,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            DeveloperScreen(viewModel = viewModel)
        }

        // 1. Device Interface Mode Selector & Switcher
        val deviceType by viewModel.deviceType.collectAsState()
        val keyPrev by viewModel.keyPrevChannel.collectAsState()
        val keyNext by viewModel.keyNextChannel.collectAsState()
        val keyPlay by viewModel.keyPlayPause.collectAsState()
        val keyInfo by viewModel.keyInfoOverlay.collectAsState()

        ElevatedCard(
            colors = CardDefaults.elevatedCardColors(containerColor = CardAdminBg),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElementDim.copy(alpha = 0.25f), MaterialTheme.shapes.large)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.AspectRatio,
                        contentDescription = "Device Selection Mode",
                        tint = Secondary,
                        modifier = Modifier.size(28.dp)
                    )
                    Column {
                        Text(
                            text = "وضع الواجهة الحالي",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = TextWhite
                        )
                        Text(
                            text = if (deviceType == "tv") "شاشة تلفاز ذكي (TV Box) - تصفح بالريموت" else "هاتف محمول - تصفح باللمس سريع",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextGrayLight
                        )
                    }
                }
                
                Button(
                    onClick = {
                        val opposite = if (deviceType == "tv") "phone" else "tv"
                        viewModel.setDeviceType(opposite)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Secondary.copy(alpha = 0.15f)),
                    border = BorderStroke(1.dp, Secondary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    modifier = Modifier.heightIn(max = 36.dp)
                ) {
                    Text(
                        text = "تبديل الوضع",
                        color = Color.White,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // 2. TV Remote Control Key Mapper Section (Visible only for TV mode)
        if (deviceType == "tv") {
            var editingAction by remember { mutableStateOf<String?>(null) }
            var editingActionName by remember { mutableStateOf("") }

            ElevatedCard(
                colors = CardDefaults.elevatedCardColors(containerColor = CardAdminBg),
                shape = MaterialTheme.shapes.large,
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, Primary.copy(alpha = 0.25f), MaterialTheme.shapes.large)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ConnectedTv,
                            contentDescription = "Remote Mappings",
                            tint = PrimaryLight,
                            modifier = Modifier.size(32.dp)
                        )
                        Column {
                            Text(
                                text = "تعديل أزرار ريموت الكنترول 🎮",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = TextWhite
                            )
                            Text(
                                text = "تخصيص كامل لأكواد الإدخال للتحكم التام بالأزرار",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextGrayLight
                            )
                        }
                    }

                    HorizontalDivider(color = ElementDim.copy(alpha = 0.2f), modifier = Modifier.padding(vertical = 12.dp))

                    RemoteActionRow(
                        actionName = "القناة السابقة (Up / Previous)",
                        currentCode = keyPrev,
                        onEdit = {
                            editingAction = "prev_channel"
                            editingActionName = "القناة السابقة"
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    RemoteActionRow(
                        actionName = "القناة التالية (Down / Next)",
                        currentCode = keyNext,
                        onEdit = {
                            editingAction = "next_channel"
                            editingActionName = "القناة التالية"
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    RemoteActionRow(
                        actionName = "التشغيل / الإيقاف المؤقت (Center OK)",
                        currentCode = keyPlay,
                        onEdit = {
                            editingAction = "play_pause"
                            editingActionName = "التشغيل / الإيقاف المؤقت"
                        }
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    RemoteActionRow(
                        actionName = "عرض تفاصيل القناة (Info / Menu)",
                        currentCode = keyInfo,
                        onEdit = {
                            editingAction = "info_overlay"
                            editingActionName = "عرض تفاصيل القناة"
                        }
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Button(
                        onClick = { viewModel.resetKeyMappingsToDefault() },
                        colors = ButtonDefaults.buttonColors(containerColor = Danger.copy(alpha = 0.2f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Danger, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("إعادة التعيين للقيم الافتراضية", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (editingAction != null) {
                AlertDialog(
                    onDismissRequest = { editingAction = null },
                    title = {
                        Text(
                            text = "تعديل زر: $editingActionName",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Right
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "اختر أحد الأزرار الجاهزة الشائعة بالأسفل لحفظه لهذا الإجراء ومزامنته محلياً:",
                                color = TextGrayLight,
                                style = MaterialTheme.typography.bodyMedium
                            )

                            // Built-Safe preset container columns
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Pair("زر الأعلى (19)", 19),
                                        Pair("زر الأسفل (20)", 20),
                                        Pair("الزر الأوسط (23)", 23)
                                    ).forEach { (label, code) ->
                                        Button(
                                            onClick = {
                                                viewModel.updateKeyMapping(editingAction!!, code)
                                                editingAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark.copy(alpha = 0.5f)),
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(label, color = Color.White, fontSize = 10.sp)
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        Pair("زر القائمة (82)", 82),
                                        Pair("زر الإدخال (66)", 66),
                                        Pair("زر رفع الصوت (24)", 24)
                                    ).forEach { (label, code) ->
                                        Button(
                                            onClick = {
                                                viewModel.updateKeyMapping(editingAction!!, code)
                                                editingAction = null
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = PrimaryDark.copy(alpha = 0.5f)),
                                            modifier = Modifier.weight(1f),
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 2.dp)
                                        ) {
                                            Text(label, color = Color.White, fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = { editingAction = null }) {
                            Text("إلغاء", color = Color.White)
                        }
                    },
                    containerColor = Color(0xFF0F0E17),
                    modifier = Modifier.border(1.dp, Primary.copy(alpha = 0.3f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp)
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = CardAdminBg),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, ElementDim.copy(alpha = 0.15f), MaterialTheme.shapes.medium)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "تطبيق Loop Live IPTV الاحترافي v1.0",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "جميع الحقوق محفوظة © 2026",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElementDim,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }

    // Password Dialog Prompt
    if (showPasswordDialog) {
        var passwordInput by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                showPasswordDialog = false
                passwordError = false
            },
            title = {
                Text(
                    "دخول قسم المطور",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = TextWhite,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Right
                )
            },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        "يرجى كتابة كلمة المرور الخاصة بالمطور للدخول والتحكم بقاعدة بيانات الأكواد والوضع الفعلي:",
                        color = TextGrayLight,
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = ElementDim
                        ),
                        placeholder = { Text("أدخل الرقم السري للمطور", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (passwordError) {
                        Text(
                            text = "كلمة مرور المطور خاطئة!",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val ok = viewModel.unlockDeveloperMode(passwordInput.trim())
                        if (ok) {
                            showPasswordDialog = false
                            passwordError = false
                        } else {
                            passwordError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Text("تأكيـد الدخول", color = TextWhite)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPasswordDialog = false
                        passwordError = false
                    }
                ) {
                    Text("إلغاء", color = TextGrayLight)
                }
            },
            containerColor = BgSurface,
            modifier = Modifier.border(1.dp, Primary.copy(alpha = 0.15f), MaterialTheme.shapes.extraLarge),
            shape = MaterialTheme.shapes.extraLarge
        )
    }
}

@Composable
fun RemoteActionRow(
    actionName: String,
    currentCode: Int,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.Black.copy(alpha = 0.3f), shape = RoundedCornerShape(10.dp))
            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = actionName,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                color = TextWhite
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "رمز المفتاح الفعلي المستمع: $currentCode",
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f)
            )
        }
        
        Button(
            onClick = onEdit,
            colors = ButtonDefaults.buttonColors(containerColor = Primary.copy(alpha = 0.2f)),
            border = BorderStroke(1.dp, Primary),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Text("تعديل الزر", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

