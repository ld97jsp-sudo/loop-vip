package com.example.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import com.example.ui.viewmodel.IptvViewModel

@Composable
fun DeviceSelectionScreen(
    viewModel: IptvViewModel,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.widthIn(max = 680.dp)
        ) {
            // Elegant Welcome Badge
            Text(
                text = "مرحباً بك في Loop IPTV ✨",
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = PrimaryLight,
                    letterSpacing = 1.sp
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = "لتوفير تجربة مستخدم مثالية وخيارات مخصصة، يرجى اختيار نوع جهازك الفعلي لتكييف واجهات التحكم والقوائم:",
                style = MaterialTheme.typography.bodyLarge,
                color = Color.White.copy(alpha = 0.85f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Two Responsive layouts (arranged horizontally or vertically)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // TV Option Card
                DeviceOptionCard(
                    title = "شاشة تلفاز (Smart TV)",
                    description = "واجهة عريضة متوافقة 100% مع ريموت الكنترول (DPAD)، تصفح سريع وسهل، مشغل يملأ الشاشة تلقائياً.",
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Tv,
                            contentDescription = "TV",
                            tint = PrimaryLight,
                            modifier = Modifier.size(56.dp)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setDeviceType("tv") }
                )

                // Phone Option Card
                DeviceOptionCard(
                    title = "هاتف محمول (Smartphone)",
                    description = "واجهة طولية تدعم اللمس السريع، تصفح مرن للفئات والتصنيفات، مناسب للاستخدام الشخصي المحمول.",
                    icon = {
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = "Phone",
                            tint = Color(0xFFFFB300),
                            modifier = Modifier.size(56.dp)
                        )
                    },
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.setDeviceType("phone") }
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "• اختيارك يظهر لمرة واحدة فقط ويمكنك تغيير وضع التحكم لاحقاً من قسم الإعدادات.",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.5f),
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
fun DeviceOptionCard(
    title: String,
    description: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var isFocused by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isFocused) Color(0xFF14121A) else Color(0xFF0A090F)
        ),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .clickable { onClick() }
            .border(
                width = if (isFocused) 3.dp else 1.dp,
                brush = Brush.linearGradient(
                    if (isFocused) {
                        listOf(Primary, Secondary)
                    } else {
                        listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
                    }
                ),
                shape = RoundedCornerShape(20.dp)
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(90.dp)
                    .background(Color.Black.copy(alpha = 0.4f), shape = RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                icon()
            }

            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                ),
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                lineHeight = 20.sp,
                modifier = Modifier.heightIn(min = 80.dp)
            )
        }
    }
}
