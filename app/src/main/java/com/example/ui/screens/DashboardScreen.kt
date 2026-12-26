package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AuthUser
import com.example.data.model.DiscountCodeItem
import com.example.data.model.Listing
import com.example.data.model.ListingStatus
import com.example.data.model.MonetizationSettings
import com.example.data.model.NotificationItem
import com.example.data.model.OwnerProfile
import com.example.data.model.RentalRequest
import com.example.data.model.RequestStatus
import com.example.data.model.UserRole
import com.example.data.util.formatToman
import com.example.data.util.toPersianDigits
import com.example.ui.components.AvatarCircle
import com.example.ui.components.ListingHorizontalCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandTealDark
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentRose
import com.example.ui.theme.WarningAmber

@Composable
fun DashboardScreen(
    user: AuthUser?,
    listings: List<Listing>,
    owners: Map<String, OwnerProfile>,
    favorites: Set<String>,
    requests: List<RentalRequest>,
    notifications: List<NotificationItem>,
    monetization: MonetizationSettings,
    discountCodes: List<DiscountCodeItem>,
    darkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onToggleRole: (UserRole) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectListing: (String) -> Unit,
    onOpenWizard: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenSafety: () -> Unit,
    onPromoteListing: (String, String) -> Unit,
    onUpdateListingStatus: (String, ListingStatus) -> Unit,
    onDeleteListing: (String) -> Unit,
    onUpdateRequestStatus: (String, RequestStatus) -> Unit,
    onConfirmHandover: (String, String, List<String>, Boolean) -> Unit,
    onConfirmReturn: (String, String, List<String>, Boolean) -> Unit,
    onRequestExtension: (String, Int) -> Unit,
    onMarkAllNotificationsRead: () -> Unit,
    onSubmitKyc: (String, String) -> Unit,
    onUpdateProfile: (String, String, Boolean) -> Unit,
    onSignIn: (String, String) -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf("overview") }
    var protocolTarget by remember { mutableStateOf<RentalRequest?>(null) }
    var protocolIsReturn by remember { mutableStateOf(false) }

    if (user == null) {
        var nameInput by remember { mutableStateOf("") }
        var phoneInput by remember { mutableStateOf("") }
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(Icons.Filled.Login, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
            Spacer(Modifier.height(12.dp))
            Text("ورود به حساب کاربری", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
            Text("برای مدیریت آگهی‌ها، درخواست‌ها و احراز هویت وارد شوید (حالت آزمایشی).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(16.dp))
            OutlinedTextField(
                value = nameInput,
                onValueChange = { nameInput = it },
                label = { Text("نام و نام خانوادگی") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            OutlinedTextField(
                value = phoneInput,
                onValueChange = { phoneInput = it },
                label = { Text("شماره موبایل (مثال: 09120000003)") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { onSignIn(nameInput.ifBlank { "نگار احمدی" }, phoneInput.ifBlank { "09120000003" }) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text("ورود به داشبورد")
            }
        }
        return
    }

    val myListings = listings.filter { it.ownerId == user.id || it.ownerId == "owner-admin" }
    val favListings = listings.filter { it.id in favorites }
    val unreadNotifs = notifications.count { !it.read }

    val tabs = listOf(
        "overview" to "نمای کلی",
        "listings" to "آگهی‌ها",
        "requests" to "درخواست‌ها",
        "billing" to "مالی و ارتقا",
        "favorites" to "علاقه‌مندی",
        "notifications" to "اعلان‌ها (${toPersianDigits(unreadNotifs)})",
        "settings" to "تنظیمات"
    )

    Column(modifier = modifier.fillMaxSize()) {
        // Header Profile Strip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            AvatarCircle(initials = user.avatarInitials, sizeDp = 48, showOnlineDot = true)
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(user.fullName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    if (user.verified) Icon(Icons.Filled.Verified, "تأیید شده", tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                }
                Text("${user.city} • ${user.kycStatus.labelFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (user.isAdmin) {
                IconButton(onClick = onOpenAdmin, modifier = Modifier.testTag("dashboard_admin_btn")) {
                    Icon(Icons.Filled.AdminPanelSettings, "پنل مدیریت", tint = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Scrollable Tab Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(tabs) { (key, label) ->
                FilterChip(
                    selected = activeTab == key,
                    onClick = { activeTab = key },
                    label = { Text(label) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (activeTab) {
                "overview" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("آگهی‌های من", toPersianDigits(myListings.size), Modifier.weight(1f))
                            KpiCard("درخواست‌ها", toPersianDigits(requests.size), Modifier.weight(1f))
                        }
                    }
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            KpiCard("علاقه‌مندی", toPersianDigits(favListings.size), Modifier.weight(1f))
                            KpiCard("اعتبار هدیه", formatToman(user.adCreditBalance), Modifier.weight(1f))
                        }
                    }
                    item {
                        Button(onClick = onOpenWizard, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
                            Text("ثبت آگهی جدید")
                        }
                    }
                    item {
                        OutlinedButton(onClick = onOpenSafety, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) {
                            Text("مرکز اعتماد، امنیت و گزارش تخلف")
                        }
                    }
                }

                "listings" -> {
                    items(myListings, key = { it.id }) { listing ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().clickable { onSelectListing(listing.id) },
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(listing.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(
                                        label = listing.status.labelFa,
                                        containerColor = if (listing.status == ListingStatus.ACTIVE) SuccessEmerald.copy(alpha = 0.14f) else WarningAmber.copy(alpha = 0.14f),
                                        contentColor = if (listing.status == ListingStatus.ACTIVE) SuccessEmerald else WarningAmber
                                    )
                                }
                                Text("${formatToman(listing.priceDaily)} / روز • ${listing.city}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(onClick = { onPromoteListing(listing.id, "ladder") }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                        Icon(Icons.Filled.TrendingUp, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("نردبان", style = MaterialTheme.typography.labelSmall)
                                    }
                                    OutlinedButton(onClick = { onPromoteListing(listing.id, "urgent") }, contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp)) {
                                        Icon(Icons.Filled.LocalFireDepartment, null, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("فوری", style = MaterialTheme.typography.labelSmall)
                                    }
                                    IconButton(onClick = {
                                        val next = if (listing.status == ListingStatus.ACTIVE) ListingStatus.PAUSED else ListingStatus.ACTIVE
                                        onUpdateListingStatus(listing.id, next)
                                    }) {
                                        Icon(if (listing.status == ListingStatus.ACTIVE) Icons.Filled.Pause else Icons.Filled.PlayArrow, "توقف/فعال")
                                    }
                                    IconButton(onClick = { onDeleteListing(listing.id) }) {
                                        Icon(Icons.Filled.Delete, "حذف", tint = UrgentRose)
                                    }
                                }
                            }
                        }
                    }
                }

                "requests" -> {
                    items(requests, key = { it.id }) { req ->
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(req.listingTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(
                                        label = req.status.labelFa,
                                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                Text("کد قرارداد: ${req.contractCode} • طرف مقابل: ${req.counterpartyName}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${req.startDateLabel} تا ${req.endDateLabel} (${toPersianDigits(req.days)} روز)", style = MaterialTheme.typography.bodySmall)
                                Text("مبلغ کل: ${formatToman(req.totalEstimated)}", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (req.status == RequestStatus.PENDING) {
                                        Button(onClick = { onUpdateRequestStatus(req.id, RequestStatus.APPROVED) }) {
                                            Text("تأیید")
                                        }
                                        OutlinedButton(onClick = { onUpdateRequestStatus(req.id, RequestStatus.CANCELLED) }) {
                                            Text("لغو")
                                        }
                                    }
                                    if (req.status == RequestStatus.APPROVED) {
                                        Button(onClick = { protocolTarget = req; protocolIsReturn = false }) {
                                            Icon(Icons.Filled.Assignment, null, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("رسید تحویل")
                                        }
                                    }
                                    if (req.status == RequestStatus.ACTIVE) {
                                        Button(onClick = { protocolTarget = req; protocolIsReturn = true }) {
                                            Text("رسید بازگشت")
                                        }
                                        OutlinedButton(onClick = { onRequestExtension(req.id, 2) }) {
                                            Text("تمدید ۲ روز")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "billing" -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("تعرفه‌های ثابت ثبت و ارتقای آگهی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("ثبت آگهی کالا: ${formatToman(monetization.itemListingFee)}", style = MaterialTheme.typography.bodySmall)
                                Text("ثبت اقامتگاه کوتاه‌مدت: ${formatToman(monetization.shortStayListingFee)}", style = MaterialTheme.typography.bodySmall)
                                Text("ثبت ملک بلندمدت: ${formatToman(monetization.longTermListingFee)}", style = MaterialTheme.typography.bodySmall)
                                Text("نردبان: ${formatToman(monetization.ladderFee)} • فوری: ${formatToman(monetization.urgentFee)}", style = MaterialTheme.typography.bodySmall)
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                Text("شماره کارت آزمایشی: ${monetization.manualCardNumber}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text("TODO: اتصال درگاه بانکی واقعی (زرین‌پال / زیبال) برای پرداخت آنلاین.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        Text("کدهای تخفیف فعال", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(discountCodes, key = { it.id }) { code ->
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(code.title, style = MaterialTheme.typography.labelLarge)
                                    Text(code.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                StatusPill(code.code, BrandTealDark, Color.White)
                            }
                        }
                    }
                }

                "favorites" -> {
                    if (favListings.isEmpty()) {
                        item {
                            Text("هنوز آگهی‌ای را به علاقه‌مندی‌ها اضافه نکرده‌اید.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(favListings, key = { it.id }) { listing ->
                            ListingHorizontalCard(
                                listing = listing,
                                owner = owners[listing.ownerId],
                                isFavorite = true,
                                onToggleFavorite = { onToggleFavorite(listing.id) },
                                onClick = { onSelectListing(listing.id) }
                            )
                        }
                    }
                }

                "notifications" -> {
                    item {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("اعلان‌ها", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = onMarkAllNotificationsRead) {
                                Icon(Icons.Filled.DoneAll, null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("خوانده شد")
                            }
                        }
                    }
                    items(notifications, key = { it.id }) { notif ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (notif.read) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                            ),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(notif.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                "settings" -> {
                    item {
                        var fullName by remember(user.fullName) { mutableStateOf(user.fullName) }
                        var city by remember(user.city) { mutableStateOf(user.city) }
                        var smsOptIn by remember(user.smsOptIn) { mutableStateOf(user.smsOptIn) }
                        var nationalCode by remember { mutableStateOf("") }
                        var cardLast4 by remember { mutableStateOf("") }

                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("اطلاعات پروفایل", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("نام و نام خانوادگی") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("شهر") }, modifier = Modifier.fillMaxWidth())
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Icon(Icons.Filled.DarkMode, null)
                                            Text("حالت تاریک")
                                        }
                                        Switch(checked = darkMode, onCheckedChange = { onToggleDarkMode() })
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Text("دریافت پیامک یادآوری")
                                        Switch(checked = smsOptIn, onCheckedChange = { smsOptIn = it })
                                    }
                                    Button(onClick = { onUpdateProfile(fullName, city, smsOptIn) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("ذخیره تغییرات")
                                    }
                                }
                            }

                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text("احراز هویت (کد ملی + کارت بانکی)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("وضعیت فعلی: ${user.kycStatus.labelFa}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                                    OutlinedTextField(value = nationalCode, onValueChange = { nationalCode = it }, label = { Text("کد ملی ۱۰ رقمی") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedTextField(value = cardLast4, onValueChange = { cardLast4 = it }, label = { Text("۴ رقم آخر کارت بانکی") }, modifier = Modifier.fillMaxWidth())
                                    OutlinedButton(onClick = { onSubmitKyc(nationalCode, cardLast4) }, modifier = Modifier.fillMaxWidth()) {
                                        Text("ارسال مدارک احراز هویت")
                                    }
                                }
                            }

                            OutlinedButton(
                                onClick = onSignOut,
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Icon(Icons.Filled.Logout, null, tint = UrgentRose)
                                Spacer(Modifier.width(8.dp))
                                Text("خروج از حساب", color = UrgentRose)
                            }
                        }
                    }
                }
            }
        }
    }

    // Handover / Return Digital Protocol Dialog
    protocolTarget?.let { target ->
        var note by remember { mutableStateOf("") }
        var pickedUris by remember { mutableStateOf<List<String>>(emptyList()) }
        val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickMultipleVisualMedia(4)) { uris ->
            pickedUris = (pickedUris + uris.map { it.toString() }).distinct().take(4)
        }
        AlertDialog(
            onDismissRequest = { protocolTarget = null },
            title = { Text(if (protocolIsReturn) "صورت‌جلسه بازگشت کالا" else "صورت‌جلسه تحویل کالا") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("کد قرارداد: ${target.contractCode}", style = MaterialTheme.typography.labelMedium)
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("توضیح وضعیت ظاهری و فنی") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedButton(onClick = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }) {
                        Icon(Icons.Filled.AddPhotoAlternate, null)
                        Spacer(Modifier.width(6.dp))
                        Text("افزودن عکس (${toPersianDigits(pickedUris.size)}/۴)")
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (protocolIsReturn) {
                        onConfirmReturn(target.id, note, pickedUris, user.role == UserRole.OWNER)
                    } else {
                        onConfirmHandover(target.id, note, pickedUris, user.role == UserRole.OWNER)
                    }
                    protocolTarget = null
                }) {
                    Text("تأیید و ثبت")
                }
            },
            dismissButton = {
                TextButton(onClick = { protocolTarget = null }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun KpiCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
