package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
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
import com.example.data.model.Listing
import com.example.data.model.ListingStatus
import com.example.data.model.MonetizationSettings
import com.example.data.model.SafetyReport
import com.example.data.util.ModerationRiskLevel
import com.example.data.util.evaluateListingModeration
import com.example.data.util.parsePersianNumberInput
import com.example.data.util.toPersianDigits
import com.example.ui.components.StatusPill
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentRose
import com.example.ui.theme.WarningAmber

@Composable
fun AdminConsoleScreen(
    listings: List<Listing>,
    reports: List<SafetyReport>,
    monetization: MonetizationSettings,
    onBack: () -> Unit,
    onApproveListing: (String) -> Unit,
    onRejectListing: (String) -> Unit,
    onResolveReport: (String) -> Unit,
    onSaveSettings: (MonetizationSettings) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("queue") }
    val pendingQueue = remember(listings) { listings.filter { it.status == ListingStatus.PENDING_REVIEW } }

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
            Text("پنل مدیریت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                listOf(
                    "queue" to "صف بررسی (${toPersianDigits(pendingQueue.size)})",
                    "reports" to "گزارش‌ها (${toPersianDigits(reports.size)})",
                    "fees" to "تعرفه‌ها و تنظیمات"
                )
            ) { (k, label) ->
                FilterChip(
                    selected = activeTab == k,
                    onClick = { activeTab = k },
                    label = { Text(label) }
                )
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                "queue" -> {
                    if (pendingQueue.isEmpty()) {
                        item {
                            Text("آگهی‌ای در صف بررسی وجود ندارد.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(pendingQueue, key = { it.id }) { listing ->
                            val mod = evaluateListingModeration(
                                title = listing.title,
                                description = listing.description,
                                priceDaily = listing.priceDaily,
                                deposit = listing.deposit,
                                imagesCount = listing.imageResIds.size + listing.imageUris.size,
                                customBannedKeywordsRaw = monetization.bannedKeywords
                            )
                            val riskColor = when (mod.riskLevel) {
                                ModerationRiskLevel.LOW -> SuccessEmerald
                                ModerationRiskLevel.MEDIUM -> WarningAmber
                                ModerationRiskLevel.HIGH -> UrgentRose
                            }
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text(listing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                        StatusPill("ریسک: ${mod.riskLevel.labelFa}", riskColor.copy(alpha = 0.14f), riskColor)
                                    }
                                    Text(listing.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    mod.flags.forEach { flag ->
                                        Text("• $flag", style = MaterialTheme.typography.labelSmall, color = UrgentRose)
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { onApproveListing(listing.id) }, modifier = Modifier.weight(1f)) {
                                            Text("تأیید و انتشار")
                                        }
                                        OutlinedButton(onClick = { onRejectListing(listing.id) }, modifier = Modifier.weight(1f)) {
                                            Text("رد آگهی", color = UrgentRose)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "reports" -> {
                    if (reports.isEmpty()) {
                        item {
                            Text("گزارش باز جدیدی ثبت نشده است.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(reports, key = { it.id }) { rep ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${rep.reportType} • ${rep.targetRef}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(rep.description, style = MaterialTheme.typography.bodySmall)
                                    if (rep.status != "رسیدگی شد") {
                                        Button(onClick = { onResolveReport(rep.id) }) {
                                            Text("علامت‌گذاری به‌عنوان رسیدگی‌شده")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "fees" -> {
                    item {
                        var itemFee by remember(monetization.itemListingFee) { mutableStateOf(monetization.itemListingFee.toString()) }
                        var ladderFee by remember(monetization.ladderFee) { mutableStateOf(monetization.ladderFee.toString()) }
                        var requireApproval by remember(monetization.requireAdminApproval) { mutableStateOf(monetization.requireAdminApproval) }
                        var bannedKw by remember(monetization.bannedKeywords) { mutableStateOf(monetization.bannedKeywords) }

                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("تنظیمات مالی و پالایش محتوا", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                OutlinedTextField(value = itemFee, onValueChange = { itemFee = it }, label = { Text("هزینه ثبت آگهی کالا (تومان)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = ladderFee, onValueChange = { ladderFee = it }, label = { Text("هزینه نردبان (تومان)") }, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = bannedKw, onValueChange = { bannedKw = it }, label = { Text("کلمات ممنوعه سفارشی (با کاما جدا کنید)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("نیاز به تأیید مدیر پیش از انتشار")
                                    Switch(checked = requireApproval, onCheckedChange = { requireApproval = it })
                                }
                                Text("TODO: اتصال پنل پیامک ملی‌پیامک و گزارش‌های مالی سرور.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(Modifier.width(4.dp))
                                Button(
                                    onClick = {
                                        onSaveSettings(
                                            monetization.copy(
                                                itemListingFee = parsePersianNumberInput(itemFee).takeIf { it > 0 } ?: monetization.itemListingFee,
                                                ladderFee = parsePersianNumberInput(ladderFee).takeIf { it > 0 } ?: monetization.ladderFee,
                                                requireAdminApproval = requireApproval,
                                                bannedKeywords = bannedKw
                                            )
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("ذخیره تنظیمات")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
