package com.example.data.util

import com.example.data.model.SpecItem

data class ListingSpecProfile(
    val profileLabel: String,
    val guidanceText: String,
    val suggestedSpecs: List<SpecItem>
)

fun resolveListingSpecProfile(categoryId: String, title: String): ListingSpecProfile {
    val t = title.trim().lowercase()
    return when (categoryId) {
        "real-estate" -> when {
            listOf("ویلا", "سوئیت", "سوییت", "اقامتگاه", "کلبه", "اتاق").any { t.contains(it) } ->
                ListingSpecProfile(
                    profileLabel = "ویلا / سوئیت / اقامتگاه",
                    guidanceText = "ظرفیت استاندارد، تعداد اتاق خواب، استخر یا پارکینگ و ساعت تحویل را بنویسید.",
                    suggestedSpecs = listOf(
                        SpecItem("متراژ زیربنا", ""),
                        SpecItem("تعداد اتاق خواب", ""),
                        SpecItem("ظرفیت نفرات", ""),
                        SpecItem("امکانات ویژه", ""),
                        SpecItem("ساعت تحویل و تخلیه", "")
                    )
                )
            else ->
                ListingSpecProfile(
                    profileLabel = "خانه / آپارتمان / دفتر کار",
                    guidanceText = "متراژ، تعداد خواب، طبقه، سال ساخت و وضعیت آسانسور/پارکینگ را درج کنید.",
                    suggestedSpecs = listOf(
                        SpecItem("متراژ", ""),
                        SpecItem("تعداد اتاق خواب", ""),
                        SpecItem("طبقه و واحد", ""),
                        SpecItem("امکانات", ""),
                        SpecItem("سال ساخت", "")
                    )
                )
        }
        "vehicles" -> ListingSpecProfile(
            profileLabel = "خودرو و وسایل نقلیه",
            guidanceText = "سال ساخت، گیربکس، وضعیت بیمه و محدودیت کیلومتر روزانه را مشخص کنید.",
            suggestedSpecs = listOf(
                SpecItem("سال ساخت", ""),
                SpecItem("نوع گیربکس", ""),
                SpecItem("وضعیت بیمه", ""),
                SpecItem("سقف کیلومتر روزانه", "")
            )
        )
        "cameras" -> ListingSpecProfile(
            profileLabel = "دوربین و تجهیزات عکاسی",
            guidanceText = "نوع سنسور، لنز و مانت همراه، تعداد باتری و کارت حافظه را دقیق بنویسید.",
            suggestedSpecs = listOf(
                SpecItem("سنسور و رزولوشن", ""),
                SpecItem("لنز همراه", ""),
                SpecItem("تعداد باتری و شارژر", ""),
                SpecItem("کارت حافظه همراه", "")
            )
        )
        "electronics" -> ListingSpecProfile(
            profileLabel = "لپ‌تاپ / رایانه / دیجیتال",
            guidanceText = "پردازنده، رم، حافظه، سلامت باتری و شارژر همراه را وارد کنید.",
            suggestedSpecs = listOf(
                SpecItem("پردازنده (CPU)", ""),
                SpecItem("حافظه رم (RAM)", ""),
                SpecItem("حافظه داخلی", ""),
                SpecItem("سلامت باتری", "")
            )
        )
        "tools" -> ListingSpecProfile(
            profileLabel = "ابزار برقی و ساختمانی",
            guidanceText = "توان موتور یا ولتاژ باتری و لوازم مصرفی همراه را ذکر کنید.",
            suggestedSpecs = listOf(
                SpecItem("توان موتور / ولتاژ", ""),
                SpecItem("نوع تغذیه", ""),
                SpecItem("لوازم و باتری همراه", "")
            )
        )
        "sports" -> ListingSpecProfile(
            profileLabel = "تجهیزات ورزشی و کمپینگ",
            guidanceText = "سایز، سطح کاربری و لوازم ایمنی همراه را مشخص کنید.",
            suggestedSpecs = listOf(
                SpecItem("سایز / ظرفیت", ""),
                SpecItem("سطح کاربری", ""),
                SpecItem("لوازم ایمنی همراه", "")
            )
        )
        "events" -> ListingSpecProfile(
            profileLabel = "تجهیزات مراسم و صوت",
            guidanceText = "توان خروجی یا تعداد اقلام، ظرفیت مهمان و شرایط نصب/حمل را بنویسید.",
            suggestedSpecs = listOf(
                SpecItem("توان / تعداد اقلام", ""),
                SpecItem("ظرفیت مهمان", ""),
                SpecItem("اتصالات / لوازم همراه", "")
            )
        )
        else -> ListingSpecProfile(
            profileLabel = "مشخصات عمومی کالا",
            guidanceText = "ابعاد، وزن، اقلام همراه و شرایط نگهداری کالا را درج کنید.",
            suggestedSpecs = listOf(
                SpecItem("ابعاد / وزن", ""),
                SpecItem("اقلام همراه", ""),
                SpecItem("کاربرد مناسب", "")
            )
        )
    }
}
