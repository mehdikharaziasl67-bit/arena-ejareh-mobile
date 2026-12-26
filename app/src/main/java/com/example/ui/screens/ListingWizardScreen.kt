package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.Category
import com.example.data.model.ListingDraft
import com.example.data.model.ProductCondition
import com.example.data.model.SpecItem
import com.example.data.repository.IranCitiesData
import com.example.data.util.ModerationRiskLevel
import com.example.data.util.evaluateListingModeration
import com.example.data.util.formatToman
import com.example.data.util.getListingRegistrationFee
import com.example.data.util.parsePersianNumberInput
import com.example.data.util.resolveListingSpecProfile
import com.example.data.util.toPersianDigits
import com.example.ui.components.categoryIconFor
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.UrgentRose
import com.example.ui.theme.WarningAmber

private val WIZARD_STEPS = listOf(
    "دسته‌بندی",
    "مشخصات کالا",
    "تصاویر",
    "قیمت و ودیعه",
    "مکان و تحویل",
    "قوانین",
    "پیش‌نمایش"
)

@Composable
fun ListingWizardScreen(
    categories: List<Category>,
    initialDraft: ListingDraft,
    onSaveDraft: (ListingDraft) -> Unit,
    onPublish: (ListingDraft) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(initialDraft) }
    var errorMsg by remember { mutableStateOf("") }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            val next = (draft.imageUris + uris.map { it.toString() }).distinct().take(6)
            draft = draft.copy(imageUris = next)
        }
    }

    val specProfile = remember(draft.categoryId, draft.title) {
        resolveListingSpecProfile(draft.categoryId, draft.title)
    }

    val dailyFee = parsePersianNumberInput(draft.priceDaily)
    val depositFee = parsePersianNumberInput(draft.deposit)
    val registrationFee = getListingRegistrationFee(draft.categoryId, draft.title, draft.description, draft.specs)
    val moderation = remember(draft) {
        evaluateListingModeration(
            title = draft.title,
            description = draft.description,
            priceDaily = dailyFee,
            deposit = depositFee,
            imagesCount = draft.imageUris.size
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header + Progress
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "ثبت آگهی جدید",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Row {
                    TextButton(onClick = { onSaveDraft(draft) }) {
                        Icon(Icons.Filled.Save, null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("پیش‌نویس")
                    }
                    TextButton(onClick = onCancel) { Text("انصراف") }
                }
            }
            Text(
                text = "مرحله ${toPersianDigits(step + 1)} از ${toPersianDigits(WIZARD_STEPS.size)}: ${WIZARD_STEPS[step]}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
            LinearProgressIndicator(
                progress = { (step + 1f) / WIZARD_STEPS.size },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
            )
        }

        if (errorMsg.isNotBlank()) {
            Surface(
                color = UrgentRose.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                Text(errorMsg, color = UrgentRose, style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(10.dp))
            }
        }

        // Step Body
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (step) {
                // Step 0: Category
                0 -> {
                    item {
                        Text("دسته‌بندی کالای خود را انتخاب کنید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(categories.chunked(2)) { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { cat ->
                                val selected = draft.categoryId == cat.id
                                Card(
                                    onClick = {
                                        val nextProfile = resolveListingSpecProfile(cat.id, draft.title)
                                        draft = draft.copy(
                                            categoryId = cat.id,
                                            specs = if (draft.specs.any { it.value.isNotBlank() }) draft.specs else nextProfile.suggestedSpecs
                                        )
                                        errorMsg = ""
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                                    ),
                                    border = BorderStroke(
                                        width = if (selected) 2.dp else 1.dp,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("wizard_cat_${cat.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(categoryIconFor(cat.iconName), null, tint = MaterialTheme.colorScheme.primary)
                                        Text(cat.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }

                // Step 1: Details & Suggested Specs
                1 -> {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(specProfile.profileLabel, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                                Text(specProfile.guidanceText, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = draft.title,
                            onValueChange = { draft = draft.copy(title = it); errorMsg = "" },
                            label = { Text("عنوان آگهی *") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_title_input")
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.description,
                            onValueChange = { draft = draft.copy(description = it); errorMsg = "" },
                            label = { Text("توضیحات کامل *") },
                            minLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("wizard_desc_input")
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                            OutlinedTextField(
                                value = draft.brand,
                                onValueChange = { draft = draft.copy(brand = it) },
                                label = { Text("برند") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = draft.model,
                                onValueChange = { draft = draft.copy(model = it) },
                                label = { Text("مدل") },
                                singleLine = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    item {
                        Text("وضعیت کالا", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(ProductCondition.entries) { cond ->
                                FilterChip(
                                    selected = draft.condition == cond,
                                    onClick = { draft = draft.copy(condition = cond) },
                                    label = { Text(cond.labelFa) }
                                )
                            }
                        }
                    }
                    item {
                        Text("مشخصات فنی پیشنهادی", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    }
                    items(draft.specs.size) { idx ->
                        val spec = draft.specs[idx]
                        OutlinedTextField(
                            value = spec.value,
                            onValueChange = { newVal ->
                                val updated = draft.specs.toMutableList()
                                updated[idx] = spec.copy(value = newVal)
                                draft = draft.copy(specs = updated)
                            },
                            label = { Text(spec.label) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Step 2: Photos (Zero-Permission Android Photo Picker)
                2 -> {
                    item {
                        Text("تصاویر واضح از کالا اضافه کنید", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("آگهی‌های دارای تصویر بازدید بسیار بیشتری دارند.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    item {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .testTag("wizard_pick_photo_btn")
                        ) {
                            Icon(Icons.Filled.AddPhotoAlternate, null)
                            Spacer(Modifier.width(8.dp))
                            Text("انتخاب عکس از گالری (${toPersianDigits(draft.imageUris.size)}/۶)")
                        }
                    }
                    if (draft.imageUris.isNotEmpty()) {
                        item {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                items(draft.imageUris) { uri ->
                                    Box(modifier = Modifier.size(110.dp)) {
                                        AsyncImage(
                                            model = uri,
                                            contentDescription = "تصویر انتخاب‌شده",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        IconButton(
                                            onClick = { draft = draft.copy(imageUris = draft.imageUris - uri) },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Icon(Icons.Filled.Delete, "حذف", tint = UrgentRose)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Step 3: Pricing & Deposit
                3 -> {
                    item {
                        OutlinedTextField(
                            value = draft.priceDaily,
                            onValueChange = { draft = draft.copy(priceDaily = it) },
                            label = { Text("اجاره روزانه (تومان) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            supportingText = { Text(formatToman(dailyFee)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.priceWeekly,
                            onValueChange = { draft = draft.copy(priceWeekly = it) },
                            label = { Text("اجاره هفتگی (اختیاری - تومان)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.priceMonthly,
                            onValueChange = { draft = draft.copy(priceMonthly = it) },
                            label = { Text("اجاره ماهانه (اختیاری - تومان)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.deposit,
                            onValueChange = { draft = draft.copy(deposit = it) },
                            label = { Text("ودیعه قابل بازگشت (تومان)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            supportingText = { Text(formatToman(depositFee)) },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = draft.minDays,
                                onValueChange = { draft = draft.copy(minDays = it) },
                                label = { Text("حداقل روز") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = draft.maxDays,
                                onValueChange = { draft = draft.copy(maxDays = it) },
                                label = { Text("حداکثر روز") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Step 4: Location & Delivery
                4 -> {
                    item {
                        Text("انتخاب شهر", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(IranCitiesData.ALL_CITIES.take(12)) { info ->
                                FilterChip(
                                    selected = draft.city == info.name,
                                    onClick = { draft = draft.copy(city = info.name) },
                                    label = { Text(info.name) }
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(
                            value = draft.neighborhood,
                            onValueChange = { draft = draft.copy(neighborhood = it) },
                            label = { Text("محله / محدوده") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("امکان ارسال با پیک")
                            Switch(checked = draft.deliveryAvailable, onCheckedChange = { draft = draft.copy(deliveryAvailable = it) })
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("امکان تحویل حضوری")
                            Switch(checked = draft.pickupAvailable, onCheckedChange = { draft = draft.copy(pickupAvailable = it) })
                        }
                    }
                }

                // Step 5: Rules & Guarantee
                5 -> {
                    item {
                        OutlinedTextField(
                            value = draft.guaranteeType,
                            onValueChange = { draft = draft.copy(guaranteeType = it) },
                            label = { Text("نوع ضمانت درخواستی") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.requiredDocs,
                            onValueChange = { draft = draft.copy(requiredDocs = it) },
                            label = { Text("مدارک لازم هنگام تحویل") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.cancellationPolicy,
                            onValueChange = { draft = draft.copy(cancellationPolicy = it) },
                            label = { Text("سیاست لغو رزرو") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(
                            value = draft.specialConditions,
                            onValueChange = { draft = draft.copy(specialConditions = it) },
                            label = { Text("شرایط ویژه (اختیاری)") },
                            minLines = 2,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                // Step 6: Preview & Auto-Moderation
                6 -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(draft.title.ifBlank { "بدون عنوان" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text("${draft.city} • ${draft.neighborhood}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("اجاره روزانه: ${formatToman(dailyFee)}", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                                Text("ودیعه: ${formatToman(depositFee)}", style = MaterialTheme.typography.bodySmall)
                                Text("هزینه ثبت آگهی (ثابت، مدل دیوار): ${formatToman(registrationFee)}", style = MaterialTheme.typography.labelLarge)
                                Text("TODO: اتصال درگاه زرین‌پال/زیبال برای پرداخت واقعی هزینه ثبت", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    item {
                        val modColor = when (moderation.riskLevel) {
                            ModerationRiskLevel.LOW -> SuccessEmerald
                            ModerationRiskLevel.MEDIUM -> WarningAmber
                            ModerationRiskLevel.HIGH -> UrgentRose
                        }
                        Surface(
                            color = modColor.copy(alpha = 0.12f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(
                                        imageVector = if (moderation.riskLevel == ModerationRiskLevel.LOW) Icons.Filled.Check else Icons.Filled.Warning,
                                        contentDescription = null,
                                        tint = modColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "بررسی خودکار محتوا: ${moderation.riskLevel.labelFa} (امتیاز ریسک: ${toPersianDigits(moderation.score)})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = modColor
                                    )
                                }
                                moderation.flags.forEach { flag ->
                                    Text("• $flag", style = MaterialTheme.typography.bodySmall, color = modColor)
                                }
                                if (moderation.flags.isEmpty()) {
                                    Text("آگهی آماده انتشار بدون هیچ پرچم هشداری است.", style = MaterialTheme.typography.bodySmall, color = modColor)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Bottom Navigation Buttons
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 3.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { step -= 1; errorMsg = "" },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("قبلی")
                    }
                }
                Button(
                    onClick = {
                        when (step) {
                            0 -> if (draft.categoryId.isBlank()) errorMsg = "لطفاً یک دسته‌بندی انتخاب کنید." else step++
                            1 -> if (draft.title.trim().length < 5) errorMsg = "عنوان آگهی باید حداقل ۵ حرف باشد." else step++
                            3 -> if (dailyFee <= 0) errorMsg = "مبلغ اجاره روزانه را صحیح وارد کنید." else step++
                            WIZARD_STEPS.lastIndex -> onPublish(draft)
                            else -> step++
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1.5f)
                        .height(50.dp)
                        .testTag("wizard_next_btn")
                ) {
                    Text(if (step == WIZARD_STEPS.lastIndex) "انتشار آگهی" else "مرحله بعد", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        if (step == WIZARD_STEPS.lastIndex) Icons.Filled.Check else Icons.AutoMirrored.Filled.ArrowForward,
                        null,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
