package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Balance
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AuthUser
import com.example.data.model.SafetyReport
import com.example.data.model.SiteRule
import com.example.ui.components.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.WarningAmber

@Composable
fun TrustSafetyScreen(
    user: AuthUser?,
    rules: List<SiteRule>,
    reports: List<SafetyReport>,
    onBack: () -> Unit,
    onSubmitReport: (String, String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val safetyRules = remember(rules) { rules.filter { it.section == "safety" && it.isActive } }
    var reportType by remember { mutableStateOf("listing") }
    var targetRef by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Text("مرکز اعتماد و امنیت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text("ساختار شفاف برای اجاره امن و بی‌دغدغه", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                Text(
                    "هیچ کاربری بدون تکمیل احراز هویت واقعی نشان «تأیید شده» دریافت نمی‌کند.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                val pillars = listOf(
                    Triple(Icons.Filled.VerifiedUser, "احراز هویت مالک و اجاره‌کننده", "تطبیق شماره موبایل و کد ملی پیش از اعطای نشان تأیید."),
                    Triple(Icons.Filled.Assignment, "قرارداد و صورت‌جلسه تحویل", "ثبت وضعیت فنی و ظاهری کالا در تحویل و بازگشت."),
                    Triple(Icons.Filled.Balance, "مدیریت اختلاف و بازگشت ودیعه", "ودیعه قابل بازگشت پس از تأیید سلامت کالا آزاد می‌شود.")
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    pillars.forEach { (icon, title, desc) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(icon, null, tint = MaterialTheme.colorScheme.primary)
                                Column {
                                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(desc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            items(safetyRules, key = { it.id }) { rule ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(rule.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(rule.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("ثبت گزارش تخلف یا اختلاف", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("وضعیت حساب شما: ${user?.kycStatus?.labelFa ?: "مهمان"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("listing" to "آگهی", "user" to "کاربر", "dispute" to "اختلاف").forEach { (k, label) ->
                                FilterChip(
                                    selected = reportType == k,
                                    onClick = { reportType = k },
                                    label = { Text(label) }
                                )
                            }
                        }
                        OutlinedTextField(
                            value = targetRef,
                            onValueChange = { targetRef = it },
                            label = { Text("شناسه یا عنوان آگهی/کاربر") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = description,
                            onValueChange = { description = it },
                            label = { Text("شرح کامل گزارش") },
                            minLines = 3,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Button(
                            onClick = {
                                onSubmitReport(reportType, targetRef, description)
                                targetRef = ""
                                description = ""
                            },
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Text("ارسال گزارش")
                        }
                    }
                }
            }

            if (reports.isNotEmpty()) {
                item {
                    Text("گزارش‌های ثبت‌شده شما", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                }
                items(reports, key = { it.id }) { rep ->
                    Card(
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rep.targetRef, style = MaterialTheme.typography.labelLarge)
                                StatusPill(
                                    label = rep.status,
                                    containerColor = if (rep.status == "رسیدگی شد") SuccessEmerald.copy(alpha = 0.14f) else WarningAmber.copy(alpha = 0.14f),
                                    contentColor = if (rep.status == "رسیدگی شد") SuccessEmerald else WarningAmber
                                )
                            }
                            Text(rep.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}
