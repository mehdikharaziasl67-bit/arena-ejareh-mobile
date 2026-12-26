package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Message
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.Listing
import com.example.data.model.OwnerProfile
import com.example.data.util.JalaliCalendar
import com.example.data.util.calculateRentalCost
import com.example.data.util.formatDurationFa
import com.example.data.util.formatRatingFa
import com.example.data.util.formatToman
import com.example.data.util.isLongTermRealEstate
import com.example.data.util.toPersianDigits
import com.example.ui.components.AvatarCircle
import com.example.ui.components.ListingHorizontalCard
import com.example.ui.components.ListingMediaBox
import com.example.ui.components.StatusPill
import com.example.ui.theme.BrandTealDark
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentRose
import com.example.ui.theme.WarningAmber

@Composable
fun ListingDetailScreen(
    listing: Listing,
    owner: OwnerProfile?,
    similarListings: List<Listing>,
    owners: Map<String, OwnerProfile>,
    favorites: Set<String>,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onSelectListing: (String) -> Unit,
    onStartChat: (Listing) -> Unit,
    onSubmitRequest: (String, String, Int, Long, Long, Long) -> Unit,
    onAddReview: (Double, String) -> Unit,
    onReportListing: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val isFav = listing.id in favorites
    var startOffset by remember(listing.id) {
        val firstFree = (0..10).firstOrNull { it !in listing.unavailableDays } ?: 0
        mutableIntStateOf(firstFree)
    }
    var endOffset by remember(listing.id) { mutableIntStateOf(startOffset + 2) }
    var showReviewDialog by remember { mutableStateOf(false) }
    var reviewText by remember { mutableStateOf("") }
    var reviewStars by remember { mutableDoubleStateOf(5.0) }
    var submittedSuccess by remember(listing.id) { mutableStateOf(false) }

    val days = (endOffset - startOffset).coerceAtLeast(listing.minDays)
    val isLongTerm = isLongTermRealEstate(listing.categoryId, listing.title, listing.description, listing.specs)
    val cost = remember(days, listing) {
        calculateRentalCost(
            days = days,
            priceDaily = listing.priceDaily,
            priceWeekly = listing.priceWeekly,
            priceMonthly = listing.priceMonthly,
            deposit = listing.deposit,
            isLongTermProperty = isLongTerm
        )
    }

    val startLabel = JalaliCalendar.formatFull(startOffset)
    val endLabel = JalaliCalendar.formatFull(startOffset + days)

    Column(modifier = modifier.fillMaxSize()) {
        // Top Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("detail_back_btn")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "بازگشت")
            }
            Text(
                text = "جزئیات آگهی",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = { onToggleFavorite(listing.id) }) {
                Icon(
                    imageVector = if (isFav) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                    contentDescription = "علاقه‌مندی",
                    tint = if (isFav) UrgentRose else MaterialTheme.colorScheme.onSurface
                )
            }
            IconButton(onClick = { onReportListing(listing.title) }) {
                Icon(Icons.Filled.Flag, contentDescription = "گزارش تخلف")
            }
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Media
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .aspectRatio(1.45f)
                        .clip(RoundedCornerShape(20.dp))
                ) {
                    ListingMediaBox(
                        imageResIds = listing.imageResIds,
                        imageUris = listing.imageUris,
                        contentDescription = listing.title,
                        modifier = Modifier.fillMaxSize()
                    )
                    if (listing.isUrgent) {
                        StatusPill(
                            label = "فوری",
                            containerColor = UrgentRose,
                            contentColor = Color.White,
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        )
                    }
                    StatusPill(
                        label = listing.condition.labelFa,
                        containerColor = Color.Black.copy(alpha = 0.65f),
                        contentColor = Color.White,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                    )
                }
            }

            // Title & Location & Rating
            item {
                Column(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = listing.title,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                            Text("${listing.city} • ${listing.neighborhood}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.weight(1f))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Icon(Icons.Filled.Star, null, tint = WarningAmber, modifier = Modifier.size(16.dp))
                            Text("${formatRatingFa(listing.rating)} (${toPersianDigits(listing.reviewCount)} نظر)", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }

            // Pricing Summary Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        PriceRow("اجاره روزانه", formatToman(listing.priceDaily), highlight = true)
                        listing.priceWeekly?.let { PriceRow("اجاره هفتگی", formatToman(it)) }
                        listing.priceMonthly?.let { PriceRow("اجاره ماهانه", formatToman(it)) }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        PriceRow("ودیعه قابل بازگشت", formatToman(listing.deposit))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Filled.Shield, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Text("کارمزد ۰٪ از اجاره‌گیرنده — پرداخت امن با رسید دیجیتال", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
                            }
                        }
                    }
                }
            }

            // Jalali Availability Picker & Calculator
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.CalendarMonth, null, tint = MaterialTheme.colorScheme.primary)
                            Text("تقویم شمسی و محاسبه هزینه", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }

                        Text(
                            text = "برای انتخاب بازه روی روزهای آزاد ضربه بزنید (قرمز = رزروشده):",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items((0..20).toList()) { offset ->
                                val parts = JalaliCalendar.getPartsFromOffset(offset)
                                val isBlocked = offset in listing.unavailableDays
                                val isSelectedEdge = offset == startOffset || offset == (startOffset + days)
                                val inRange = offset in startOffset..(startOffset + days)

                                val bgColor = when {
                                    isBlocked -> UrgentRose.copy(alpha = 0.14f)
                                    isSelectedEdge -> BrandTealDark
                                    inRange -> MaterialTheme.colorScheme.primaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                val txtColor = when {
                                    isBlocked -> UrgentRose
                                    isSelectedEdge -> Color.White
                                    inRange -> MaterialTheme.colorScheme.onPrimaryContainer
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                Column(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(bgColor)
                                        .clickable(enabled = !isBlocked) {
                                            if (offset <= startOffset) {
                                                startOffset = offset
                                                endOffset = offset + listing.minDays.coerceAtLeast(1)
                                            } else {
                                                endOffset = offset
                                            }
                                            submittedSuccess = false
                                        }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = JalaliCalendar.WEEKDAYS_SHORT[parts.weekdayIndex],
                                        style = MaterialTheme.typography.labelSmall,
                                        color = txtColor.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = toPersianDigits(parts.jd),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = txtColor
                                    )
                                    Text(
                                        text = JalaliCalendar.MONTH_NAMES[parts.jm - 1].take(3),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = txtColor.copy(alpha = 0.8f)
                                    )
                                }
                            }
                        }

                        // Cost Breakdown
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                PriceRow("بازه انتخابی", "$startLabel تا $endLabel")
                                PriceRow("مدت اجاره", formatDurationFa(days))
                                PriceRow(cost.appliedTierLabel, formatToman(cost.baseRentalFee))
                                if (cost.savings > 0) {
                                    PriceRow("تخفیف پلکانی شما", formatToman(cost.savings), valueColor = SuccessEmerald)
                                }
                                PriceRow("کارمزد پلتفرم", "۰ تومان (رایگان)", valueColor = SuccessEmerald)
                                PriceRow("ودیعه قابل بازگشت", formatToman(cost.deposit))
                                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                                PriceRow("جمع برآورد شده", formatToman(cost.totalEstimated), highlight = true)
                            }
                        }

                        if (submittedSuccess) {
                            Surface(
                                color = SuccessEmerald.copy(alpha = 0.14f),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(Icons.Filled.CheckCircle, null, tint = SuccessEmerald)
                                    Text("درخواست شما ثبت شد! از تب «حساب» قابل پیگیری است.", style = MaterialTheme.typography.bodySmall, color = SuccessEmerald)
                                }
                            }
                        }
                    }
                }
            }

            // Description
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("توضیحات", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(listing.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            if (listing.deliveryAvailable) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.LocalShipping, null, tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                                    Text("ارسال با پیک", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            if (listing.pickupAvailable) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Icon(Icons.Filled.Storefront, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                    Text("تحویل حضوری", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                        }
                    }
                }
            }

            // Specs
            if (listing.specs.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("مشخصات فنی", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            listing.specs.forEachIndexed { idx, spec ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(spec.label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(spec.value, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End)
                                }
                                if (idx < listing.specs.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                                }
                            }
                        }
                    }
                }
            }

            // Rules
            if (listing.rules.isNotEmpty()) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("شرایط اجاره و ضمانت", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("ضمانت: ${listing.guaranteeType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            Text("مدارک لازم: ${listing.requiredDocs}", style = MaterialTheme.typography.bodySmall)
                            Text("لغو: ${listing.cancellationPolicy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            listing.rules.forEach { rule ->
                                Text("• $rule", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // Owner Card
            if (owner != null) {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AvatarCircle(initials = owner.avatarInitials, sizeDp = 50, showOnlineDot = owner.online)
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(owner.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    if (owner.verified) {
                                        Icon(Icons.Filled.Verified, "تأیید شده", tint = SuccessEmerald, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Text(
                                    "${owner.city} • عضویت از ${owner.memberSince}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    "پاسخگویی: ${owner.responseTime} • ${toPersianDigits(owner.completedRentals)} اجاره موفق",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }

            // Reviews
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("نظرات کاربران (${toPersianDigits(listing.reviews.size)})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            TextButton(onClick = { showReviewDialog = true }) {
                                Text("ثبت نظر")
                            }
                        }
                        if (listing.reviews.isEmpty()) {
                            Text("هنوز نظری ثبت نشده است.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        } else {
                            listing.reviews.forEach { rev ->
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(rev.authorName, style = MaterialTheme.typography.labelLarge)
                                        Text(rev.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Spacer(Modifier.weight(1f))
                                        Icon(Icons.Filled.Star, null, tint = WarningAmber, modifier = Modifier.size(14.dp))
                                        Text(formatRatingFa(rev.rating), style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text(rev.comment, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            }
                        }
                    }
                }
            }

            // Similar Listings
            if (similarListings.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            "آگهی‌های مشابه",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        similarListings.forEach { sim ->
                            ListingHorizontalCard(
                                listing = sim,
                                owner = owners[sim.ownerId],
                                isFavorite = sim.id in favorites,
                                onToggleFavorite = { onToggleFavorite(sim.id) },
                                onClick = { onSelectListing(sim.id) },
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }
                    }
                }
            }
        }

        // Sticky Bottom CTA Bar
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onStartChat(listing) },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("detail_chat_btn")
                ) {
                    Icon(Icons.Filled.Message, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("گفتگو")
                }
                Button(
                    onClick = {
                        onSubmitRequest(
                            startLabel,
                            endLabel,
                            days,
                            cost.baseRentalFee,
                            cost.deposit,
                            cost.totalEstimated
                        )
                        submittedSuccess = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.6f)
                        .height(50.dp)
                        .testTag("detail_submit_request_btn")
                ) {
                    Text("ثبت درخواست (${toPersianDigits(days)} روز)", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showReviewDialog) {
        AlertDialog(
            onDismissRequest = { showReviewDialog = false },
            title = { Text("ثبت امتیاز و نظر") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (1..5).forEach { star ->
                            IconButton(onClick = { reviewStars = star.toDouble() }) {
                                Icon(
                                    imageVector = Icons.Filled.Star,
                                    contentDescription = "$star ستاره",
                                    tint = if (star <= reviewStars.toInt()) WarningAmber else MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                    OutlinedTextField(
                        value = reviewText,
                        onValueChange = { reviewText = it },
                        placeholder = { Text("تجربه اجاره خود را بنویسید…") },
                        minLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAddReview(reviewStars, reviewText)
                    reviewText = ""
                    showReviewDialog = false
                }) {
                    Text("ثبت")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReviewDialog = false }) { Text("انصراف") }
            }
        )
    }
}

@Composable
private fun PriceRow(
    label: String,
    value: String,
    highlight: Boolean = false,
    valueColor: Color = Color.Unspecified
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            color = if (highlight) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal
        )
        Text(
            text = value,
            style = if (highlight) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall,
            fontWeight = if (highlight) FontWeight.ExtraBold else FontWeight.SemiBold,
            color = when {
                valueColor != Color.Unspecified -> valueColor
                highlight -> MaterialTheme.colorScheme.primary
                else -> MaterialTheme.colorScheme.onSurface
            }
        )
    }
}
