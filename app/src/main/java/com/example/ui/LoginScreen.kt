package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.viewmodel.IptvViewModel
import com.example.ui.theme.*

@Composable
fun LoginScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    var codeText by remember { mutableStateOf("") }
    val loginLoading by viewModel.loginLoading.collectAsState()
    val loginError by viewModel.loginError.collectAsState()
    val focusManager = LocalFocusManager.current

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            BgBase,
                            BgSurface,
                            CardAdminBgAlt
                        )
                    )
                )
                .safeDrawingPadding()
        ) {
            // Subtle premium glows representing the brand colors
            Canvas(modifier = Modifier.fillMaxSize()) {
                // Top Primary Purple Glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Primary.copy(alpha = 0.22f), Color.Transparent),
                        center = Offset(size.width / 2f, 0f),
                        radius = size.width * 0.95f
                    )
                )
                // Bottom Secondary Indigo Glow
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Secondary.copy(alpha = 0.15f), Color.Transparent),
                        center = Offset(size.width / 2f, size.height),
                        radius = size.width * 0.8f
                    )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(36.dp))

                // Brand Logo image with soft glow ring
                Box(
                    modifier = Modifier
                        .size(164.dp)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(Primary.copy(alpha = 0.3f), Color.Transparent)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_loop_logo),
                        contentDescription = "Loop Live Logo",
                        modifier = Modifier
                            .size(136.dp)
                            .clip(MaterialTheme.shapes.extraLarge)
                            .border(2.dp, Brush.linearGradient(listOf(Primary, Secondary)), MaterialTheme.shapes.extraLarge)
                    )
                }

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = "مرحباً بك في Loop Live",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        shadow = Shadow(
                            color = Primary.copy(alpha = 0.5f),
                            offset = Offset(2f, 2f),
                            blurRadius = 12f
                        )
                    ),
                    color = TextWhite,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "أدخل كود التفعيل للبدء في الاستمتاع بآلاف القنوات والأفلام والمسلسلات في ثوانٍ معدودة",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextGrayLight,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 10.dp, bottom = 32.dp, start = 8.dp, end = 8.dp),
                    lineHeight = 22.sp
                )

                // Input Card with premium Glassmorphism-style design
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = GlassBg
                    ),
                    shape = MaterialTheme.shapes.extraLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Primary.copy(alpha = 0.25f),
                                    Secondary.copy(alpha = 0.15f)
                                )
                            ),
                            shape = MaterialTheme.shapes.extraLarge
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "تفعيل التطبيق",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = PrimaryLight,
                            modifier = Modifier.align(Alignment.Start)
                        )

                        Spacer(modifier = Modifier.height(18.dp))

                        val customTextFieldColors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Primary,
                            unfocusedBorderColor = ElementDim,
                            focusedLabelColor = PrimaryLight,
                            unfocusedLabelColor = TextMuted,
                            focusedLeadingIconColor = Primary,
                            unfocusedLeadingIconColor = TextMuted,
                            focusedTextColor = TextWhite,
                            unfocusedTextColor = TextWhite,
                            focusedContainerColor = CardAdminBgAlt.copy(alpha = 0.6f),
                            unfocusedContainerColor = CardAdminBgAlt.copy(alpha = 0.3f)
                        )

                        OutlinedTextField(
                            value = codeText,
                            onValueChange = { codeText = it },
                            label = { Text("أدخل الكود الخاص بك (مثال: A1)") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.VpnKey,
                                    contentDescription = "Code Key",
                                    tint = PrimaryLight
                                )
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Text,
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                        focusManager.clearFocus()
                                        if (codeText.isNotBlank() && !loginLoading) {
                                            viewModel.loginWithCode(codeText.trim())
                                        }
                                    }
                            ),
                            shape = MaterialTheme.shapes.large,
                            colors = customTextFieldColors,
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Error message
                        AnimatedVisibility(
                            visible = loginError != null,
                            enter = fadeIn() + expandVertically(),
                            exit = fadeOut() + shrinkVertically()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp)
                                    .background(Danger.copy(alpha = 0.15f), shape = MaterialTheme.shapes.small)
                                    .border(1.dp, Danger.copy(alpha = 0.25f), shape = MaterialTheme.shapes.small)
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = loginError ?: "",
                                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                                    color = Danger,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        // Connect Button with Glowing Violet Gradient
                        Button(
                            onClick = {
                                focusManager.clearFocus()
                                if (codeText.isNotBlank()) {
                                    viewModel.loginWithCode(codeText.trim())
                                }
                            },
                            enabled = codeText.isNotBlank() && !loginLoading,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent, // Managed via brush decoration
                                disabledContainerColor = ElementDim.copy(alpha = 0.4f),
                                contentColor = TextWhite,
                                disabledContentColor = TextWhite.copy(alpha = 0.5f)
                            ),
                            shape = MaterialTheme.shapes.large,
                            contentPadding = PaddingValues(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(MaterialTheme.shapes.large)
                                .then(
                                    if (codeText.isNotBlank() && !loginLoading) {
                                        Modifier.background(
                                            Brush.horizontalGradient(
                                                colors = listOf(PrimaryDark, Primary)
                                            )
                                        )
                                    } else {
                                        Modifier.background(ElementDim.copy(alpha = 0.4f))
                                    }
                                )
                        ) {
                            if (loginLoading) {
                                CircularProgressIndicator(
                                    color = TextWhite,
                                    modifier = Modifier.size(24.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Code,
                                        contentDescription = "Active",
                                        tint = TextWhite
                                    )
                                    Text(
                                        text = "دخـول وتفعيل الخدمة",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Default Tips row
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardAdminBg)
                        .border(1.dp, ElementDim.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "كود التجربة المجاني الافتراضي هو:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted
                    )
                    Text(
                        text = "A1",
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.ExtraBold),
                        color = PrimaryLight
                    )
                }

                Spacer(modifier = Modifier.height(48.dp))
            }
        }
    }
}
