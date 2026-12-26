package com.example.data.repository

import com.example.R
import com.example.data.model.AuthUser
import com.example.data.model.Category
import com.example.data.model.DiscountCodeItem
import com.example.data.model.GuideSection
import com.example.data.model.KycStatus
import com.example.data.model.Listing
import com.example.data.model.ListingStatus
import com.example.data.model.MessageItem
import com.example.data.model.MessageThread
import com.example.data.model.NotificationItem
import com.example.data.model.OwnerProfile
import com.example.data.model.ProductCondition
import com.example.data.model.RentalGuideArticle
import com.example.data.model.RentalRequest
import com.example.data.model.RequestStatus
import com.example.data.model.ReviewItem
import com.example.data.model.SiteRule
import com.example.data.model.SpecItem
import com.example.data.model.UserRole

object SeedData {
    val defaultUser = AuthUser(
        id = "user-negar",
        fullName = "نگار احمدی",
        email = "negar.ahmadi@example.com",
        phone = "09120000003",
        city = "تهران",
        avatarInitials = "نا",
        verified = true,
        isAdmin = true, // Enables quick inspection of the ported Admin Console
        kycStatus = KycStatus.VERIFIED,
        renterRating = 4.9,
        renterReviewCount = 4,
        monetizationPlan = "free",
        adCreditBalance = 150_000L,
        smsOptIn = true,
        role = UserRole.RENTER
    )

    val categories: List<Category> = listOf(
        Category("real-estate", "املاک", "ملک", "Home"),
        Category("vehicles", "خودرو", "خودرو", "Car"),
        Category("electronics", "الکترونیک", "الکترونیک", "Laptop"),
        Category("cameras", "دوربین", "دوربین", "Camera"),
        Category("tools", "ابزار", "ابزار", "Wrench"),
        Category("home-appliances", "لوازم خانگی", "خانگی", "Coffee"),
        Category("sports", "ورزشی", "ورزشی", "Bike"),
        Category("events", "مراسم", "مراسم", "Music"),
        Category("office", "اداری", "اداری", "Monitor"),
        Category("other", "سایر", "سایر", "Package")
    )

    val owners: Map<String, OwnerProfile> = mapOf(
        "owner-admin" to OwnerProfile(
            id = "owner-admin",
            name = "مهدی خزاعی",
            avatarInitials = "مخ",
            city = "تهران",
            memberSince = "فروردین ۱۴۰۴",
            rating = 4.9,
            reviewCount = 18,
            responseTime = "کمتر از ۳۰ دقیقه",
            verified = true,
            renterRating = 5.0,
            renterReviewCount = 6,
            activeListingsCount = 3,
            completedRentals = 12,
            online = true,
            kycStatus = KycStatus.VERIFIED
        ),
        "owner-saman" to OwnerProfile(
            id = "owner-saman",
            name = "سامان رضایی",
            avatarInitials = "سر",
            city = "کرج",
            memberSince = "مهر ۱۴۰۴",
            rating = 4.8,
            reviewCount = 11,
            responseTime = "کمتر از ۱ ساعت",
            verified = true,
            renterRating = 4.7,
            renterReviewCount = 4,
            activeListingsCount = 3,
            completedRentals = 7,
            online = false,
            kycStatus = KycStatus.VERIFIED
        ),
        "user-negar" to OwnerProfile(
            id = "user-negar",
            name = "نگار احمدی",
            avatarInitials = "نا",
            city = "تهران",
            memberSince = "دی ۱۴۰۵",
            rating = 4.9,
            reviewCount = 4,
            responseTime = "کمتر از ۱ ساعت",
            verified = true,
            renterRating = 4.9,
            renterReviewCount = 4,
            activeListingsCount = 0,
            completedRentals = 4,
            online = true,
            kycStatus = KycStatus.VERIFIED
        )
    )

    val listings: List<Listing> = listOf(
        Listing(
            id = "1",
            title = "دوربین کانن EOS R6 مارک ۲ به همراه لنز ۲۴-۷۰",
            categoryId = "cameras",
            city = "تهران",
            neighborhood = "ولیعصر، بالاتر از پارک‌وی",
            priceDaily = 950_000L,
            priceWeekly = 5_700_000L,
            priceMonthly = 19_000_000L,
            deposit = 15_000_000L,
            minDays = 1,
            maxDays = 30,
            condition = ProductCondition.LIKE_NEW,
            brand = "Canon",
            model = "EOS R6 Mark II",
            description = "دوربین حرفه‌ای کانن EOS R6 Mark II با لنز RF 24-70mm f/2.8، مناسب عکاسی عروسی، تبلیغاتی و مستند. کیف حمل، دو باتری و کارت حافظه ۱۲۸ گیگ همراه اجاره است. تحویل حضوری در ولیعصر یا ارسال با پیک در تهران.",
            specs = listOf(
                SpecItem("کیفیت تصویر", "۲۴.۲ مگاپیکسل Full-Frame"),
                SpecItem("فیلم‌برداری", "4K60p با DPAF"),
                SpecItem("لنز همراه", "RF 24-70mm f/2.8 L"),
                SpecItem("وضعیت", "در حد نو، شاتر کم")
            ),
            rules = listOf("تحویل با کارت ملی و چک یا ودیعه نقدی", "استفاده خارج از موضوع ممنوع است"),
            imageResIds = listOf(R.drawable.product_canon_r6),
            ownerId = "owner-admin",
            rating = 4.8,
            reviewCount = 2,
            postedAgo = "۲ ساعت پیش",
            featured = true,
            recommended = true,
            isNew = true,
            unavailableDays = setOf(2, 3, 9),
            reviews = listOf(
                ReviewItem("r1", "نگار احمدی", "نا", 5.0, "آذر ۱۴۰۵", "دوربین عالی بود، دقیقاً مثل عکس‌ها. تحویل سریع و برخورد محترمانه، حتماً دوباره اجاره می‌کنم.", true),
                ReviewItem("r2", "مهدی خزاعی", "مخ", 4.5, "آبان ۱۴۰۵", "اقلام کامل تحویل داده شد و دستگاه بدون هیچ خطایی کار کرد.", true)
            ),
            itemDeclaredValue = 120_000_000L,
            status = ListingStatus.ACTIVE,
            isUrgent = true
        ),
        Listing(
            id = "2",
            title = "دریل چکشی شارژی بوش GSB 18V-55 با ۲ باتری",
            categoryId = "tools",
            city = "کرج",
            neighborhood = "شهرک قدس، خیابان امام",
            priceDaily = 180_000L,
            priceWeekly = 950_000L,
            priceMonthly = 3_200_000L,
            deposit = 3_000_000L,
            minDays = 1,
            maxDays = 30,
            condition = ProductCondition.CLEAN_USED,
            brand = "Bosch",
            model = "GSB 18V-55",
            description = "دریل پرقدرت بوش مدل GSB 18V-55 دو باتری ۴.۰ آمپر و شارژر اصلی، مناسب نصب کابینت، کار با چوب و بتن. برای پروژه‌های کوتاه‌مدت منزل یا کارگاه عالی است. کیف حمل و مجموعه مته هم موجود است.",
            specs = listOf(
                SpecItem("ولتاژ", "۱۸ ولت — باتری لیتیوم"),
                SpecItem("گشتاور", "۵۵ نیوتن‌متر"),
                SpecItem("اقلام همراه", "۲ باتری، شارژر، کیف")
            ),
            rules = listOf("تحویل با کارت ملی هوشمند", "بازگشت ابزار تمیز و همراه مته‌ها"),
            imageResIds = listOf(R.drawable.product_drill_bosch),
            ownerId = "owner-saman",
            rating = 4.9,
            reviewCount = 5,
            postedAgo = "۵ ساعت پیش",
            featured = false,
            recommended = true,
            isNew = true,
            unavailableDays = setOf(4, 5),
            itemDeclaredValue = 9_500_000L,
            status = ListingStatus.ACTIVE
        ),
        Listing(
            id = "3",
            title = "مک‌بوک پرو ۱۶ اینچ M3 Pro رندر و تدوین",
            categoryId = "electronics",
            city = "تهران",
            neighborhood = "سهروردی شمالی",
            priceDaily = 1_400_000L,
            priceWeekly = 8_400_000L,
            priceMonthly = 28_000_000L,
            deposit = 40_000_000L,
            minDays = 1,
            maxDays = 30,
            condition = ProductCondition.LIKE_NEW,
            brand = "Apple",
            model = "MacBook Pro 16 M3 Pro",
            description = "مک‌بوک پرو ۱۶ اینچ با تراشه M3 Pro، ۱۸ گیگ رم و ۵۱۲ گیگ SSD؛ انتخاب اول تدوینگرها و طراحان برای پروژه‌های فشرده. شارژر مگ‌سیف و کیف محافظ همراه دستگاه است. تحویل و بازگشت در دفتر مرکزی یا با پیک.",
            specs = listOf(
                SpecItem("پردازنده", "Apple M3 Pro 11-core"),
                SpecItem("حافظه", "۱۸GB RAM / 512GB SSD"),
                SpecItem("صفحه نمایش", "۱۶ اینچ Liquid Retina XDR")
            ),
            rules = listOf("احراز هویت و چک صیادی ثبت‌شده", "عدم تغییر تنظیمات سیستمی بدون هماهنگی"),
            imageResIds = listOf(R.drawable.product_macbook_pro),
            ownerId = "owner-admin",
            rating = 5.0,
            reviewCount = 4,
            postedAgo = "۱ روز پیش",
            featured = true,
            recommended = true,
            isNew = false,
            unavailableDays = setOf(1, 2, 12),
            itemDeclaredValue = 165_000_000L,
            status = ListingStatus.ACTIVE,
            isPelle = true
        ),
        Listing(
            id = "4",
            title = "دوچرخه کوهستان حرفه‌ای ۲۹ اینچ",
            categoryId = "sports",
            city = "اصفهان",
            neighborhood = "چهارباغ بالا",
            priceDaily = 350_000L,
            priceWeekly = 1_900_000L,
            priceMonthly = 6_200_000L,
            deposit = 5_000_000L,
            minDays = 1,
            maxDays = 30,
            condition = ProductCondition.CLEAN_USED,
            brand = "Trek",
            model = "Marlin 7 29\"",
            description = "دوچرخه کوهستان با فریم آلومینیوم و تعلیق جلو ۱۰۰ میلی‌متر، مناسب جاده‌های خاکی و کوهستان اصفهان. قفل زنجیر در صورت درخواست اضافه می‌شود. سرویس کامل انجام شده و ترمزها تازه تعویض شده‌اند.",
            specs = listOf(
                SpecItem("سایز فریم", "L — مناسب ۱۷۵ تا ۱۸۸ سانتی‌متر"),
                SpecItem("سرعت", "۲۷ دنده Shimano"),
                SpecItem("ترمز", "دیسکی هیدرولیک")
            ),
            rules = listOf("استفاده از کلاه ایمنی توصیه می‌شود", "تحویل با کارت ملی هوشمند"),
            imageResIds = listOf(R.drawable.product_mountain_bike),
            ownerId = "owner-saman",
            rating = 4.7,
            reviewCount = 3,
            postedAgo = "۲ روز پیش",
            featured = false,
            recommended = true,
            isNew = false,
            unavailableDays = setOf(6),
            itemDeclaredValue = 28_000_000L,
            status = ListingStatus.ACTIVE
        ),
        Listing(
            id = "5",
            title = "ویلای استخردار کردان برای آخر هفته",
            categoryId = "real-estate",
            city = "کرج",
            neighborhood = "کردان، بالادست",
            priceDaily = 6_500_000L,
            priceWeekly = 38_000_000L,
            priceMonthly = 110_000_000L,
            deposit = 50_000_000L,
            minDays = 1,
            maxDays = 14,
            condition = ProductCondition.LIKE_NEW,
            description = "ویلای دو خوابه با استخر آبگرم، باربیکیو و باغ ۵۰۰ متری در کردان، مناسب اقامت خانوادگی یا جمع‌های کوچک دوستانه. تا ۸ نفر ظرفیت دارد. نظافت روزانه و نگهبانی شبانه انجام می‌شود. ودیعه پس از تحویل سالم بازمی‌گردد.",
            specs = listOf(
                SpecItem("اتاق خواب", "۲ خواب با تخت دو نفره"),
                SpecItem("امکانات", "استخر آبگرم، باربیکیو، پارکینگ"),
                SpecItem("ظرفیت", "حداکثر ۸ نفر")
            ),
            rules = listOf("رعایت آرامش همسایگان پس از ساعت ۲۳", "ودیعه هم‌زمان با تحویل کلید دریافت می‌شود"),
            imageResIds = listOf(R.drawable.product_villa_kordan),
            ownerId = "owner-saman",
            rating = 5.0,
            reviewCount = 1,
            postedAgo = "۳ روز پیش",
            featured = true,
            recommended = false,
            isNew = true,
            unavailableDays = setOf(3, 4, 10, 11),
            reviews = listOf(
                ReviewItem("r3", "نگار احمدی", "نا", 5.0, "مهر ۱۴۰۵", "ویلای تمیز و آرام بود، استخر عالی. میزبان هم همیشه در دسترس بود.", true)
            ),
            itemDeclaredValue = 0L,
            status = ListingStatus.ACTIVE,
            isUrgent = true
        ),
        Listing(
            id = "6",
            title = "پژو ۲۰۷ اتوماتیک اجاره روزانه با راننده یا بدون راننده",
            categoryId = "vehicles",
            city = "تهران",
            neighborhood = "تجریش",
            priceDaily = 2_200_000L,
            priceWeekly = 13_000_000L,
            priceMonthly = 45_000_000L,
            deposit = 30_000_000L,
            minDays = 1,
            maxDays = 30,
            condition = ProductCondition.NEW,
            brand = "Peugeot",
            model = "207 Automatic",
            description = "خودروی پژو ۲۰۷ اتوماتیک مدل ۱۴۰۳، تمیز و بیمه‌دار، برای مسیرهای درون‌شهری و سفرهای کوتاه. امکان اجاره با راننده یا بدون راننده (با گواهینامه معتبر). تحویل در محل شما در سراسر تهران.",
            specs = listOf(
                SpecItem("سال ساخت", "۱۴۰۳"),
                SpecItem("گیربکس", "اتوماتیک"),
                SpecItem("بیمه", "شخص ثالث و بدنه فعال")
            ),
            rules = listOf("ارائه گواهینامه معتبر برای اجاره بدون راننده", "سقف مسافت روزانه ۲۵۰ کیلومتر"),
            imageResIds = listOf(R.drawable.hero_rental_lifestyle),
            ownerId = "owner-admin",
            rating = 4.6,
            reviewCount = 6,
            postedAgo = "۴ روز پیش",
            featured = true,
            recommended = true,
            isNew = false,
            unavailableDays = setOf(0, 1, 7),
            itemDeclaredValue = 950_000_000L,
            status = ListingStatus.ACTIVE
        ),
        Listing(
            id = "7",
            title = "اسپیکر پرتابل مهمانی ۴۰۰ وات (در انتظار بررسی نمونه)",
            categoryId = "events",
            city = "شیراز",
            neighborhood = "معالی‌آباد",
            priceDaily = 480_000L,
            priceWeekly = 2_600_000L,
            deposit = 4_000_000L,
            condition = ProductCondition.LIKE_NEW,
            brand = "JBL",
            model = "PartyBox 310",
            description = "مناسب مهمانی و دورهمی تا ۸۰ نفر با ۲ میکروفون بی‌سیم و باتری داخلی ۱۲ ساعته. هماهنگی واتساپ در https://wa.me/test و شماره 09121112233.",
            specs = listOf(SpecItem("توان خروجی", "۴۰۰ وات"), SpecItem("میکروفون", "۲ عدد بی‌سیم")),
            rules = listOf("تحویل سالم با شارژر"),
            imageResIds = listOf(R.drawable.hero_rental_lifestyle),
            ownerId = "owner-saman",
            rating = 5.0,
            reviewCount = 0,
            postedAgo = "۱ ساعت پیش",
            status = ListingStatus.PENDING_REVIEW
        )
    )

    val initialRequests: List<RentalRequest> = listOf(
        RentalRequest(
            id = "req-1",
            listingId = "1",
            listingTitle = "دوربین کانن EOS R6 مارک ۲ به همراه لنز ۲۴-۷۰",
            listingImageRes = R.drawable.product_canon_r6,
            startDateLabel = "۵ دی ۱۴۰۵",
            endDateLabel = "۸ دی ۱۴۰۵",
            days = 3,
            rentalFee = 2_850_000L,
            deposit = 15_000_000L,
            totalEstimated = 17_850_000L,
            status = RequestStatus.APPROVED,
            roleView = UserRole.RENTER,
            counterpartyName = "مهدی خزاعی",
            createdAt = "دیروز",
            contractCode = "EJR-1405-0001",
            lateFeePerDay = 1_425_000L
        ),
        RentalRequest(
            id = "req-2",
            listingId = "5",
            listingTitle = "ویلای استخردار کردان برای آخر هفته",
            listingImageRes = R.drawable.product_villa_kordan,
            startDateLabel = "۱۲ دی ۱۴۰۵",
            endDateLabel = "۱۴ دی ۱۴۰۵",
            days = 2,
            rentalFee = 13_000_000L,
            deposit = 50_000_000L,
            totalEstimated = 63_000_000L,
            status = RequestStatus.PENDING,
            roleView = UserRole.OWNER,
            counterpartyName = "سامان رضایی",
            createdAt = "۲ ساعت پیش",
            contractCode = "EJR-1405-0002",
            lateFeePerDay = 9_750_000L
        )
    )

    val initialThreads: List<MessageThread> = listOf(
        MessageThread(
            id = "conv-1",
            listingId = "1",
            listingTitle = "دوربین کانن EOS R6 مارک ۲",
            listingPriceDaily = 950_000L,
            listingImageRes = R.drawable.product_canon_r6,
            otherOwnerId = "owner-admin",
            otherName = "مهدی خزاعی",
            otherInitials = "مخ",
            otherVerified = true,
            otherOnline = true,
            unreadCount = 1,
            lastMessageAt = "۱۰:۲۴",
            messages = listOf(
                MessageItem("m1", isMe = true, text = "سلام، دوربین برای پنجشنبه تا جمعه موجود است؟", timestamp = "۱۰:۱۵"),
                MessageItem("m2", isMe = false, text = "سلام، بله موجود است. برای تحویل ولیعصر هماهنگ می‌کنیم.", timestamp = "۱۰:۲۴", isRead = false)
            )
        ),
        MessageThread(
            id = "conv-2",
            listingId = "2",
            listingTitle = "دریل چکشی شارژی بوش GSB 18V-55",
            listingPriceDaily = 180_000L,
            listingImageRes = R.drawable.product_drill_bosch,
            otherOwnerId = "owner-saman",
            otherName = "سامان رضایی",
            otherInitials = "سر",
            otherVerified = true,
            otherOnline = false,
            unreadCount = 0,
            lastMessageAt = "دیروز",
            messages = listOf(
                MessageItem("m3", isMe = true, text = "مجموعه مته بتن هم همراه دریل هست؟", timestamp = "دیروز"),
                MessageItem("m4", isMe = false, text = "بله ست کامل مته چوب و بتن داخل کیف موجود است.", timestamp = "دیروز")
            )
        )
    )

    val initialNotifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "n1",
            title = "درخواست شما تأیید شد",
            description = "اجاره دوربین کانن EOS R6 از ۵ دی تأیید شد؛ هماهنگی تحویل با مالک انجام می‌شود.",
            timeAgo = "۱ ساعت پیش",
            read = false,
            type = "request"
        ),
        NotificationItem(
            id = "n2",
            title = "پیام جدید از مهدی خزاعی",
            description = "سلام، بله موجود است. برای تحویل ولیعصر هماهنگ می‌کنیم.",
            timeAgo = "۲ ساعت پیش",
            read = false,
            type = "message"
        ),
        NotificationItem(
            id = "n3",
            title = "اعتبار هدیه ثبت آگهی",
            description = "مبلغ ۱۵۰٬۰۰۰ تومان اعتبار هدیه برای ثبت و ارتقای آگهی‌های شما فعال است.",
            timeAgo = "۲ روز پیش",
            read = true,
            type = "payment"
        )
    )

    val discountCodes: List<DiscountCodeItem> = listOf(
        DiscountCodeItem("d1", "WELCOME50", "۵۰٪ تخفیف اولین آگهی", "قابل استفاده برای ثبت آگهی اول", true, 50, 0, true),
        DiscountCodeItem("d2", "EJAREH20", "۲۰٪ تخفیف ارتقا و نردبان", "تخفیف خدمات نمایش ویژه", true, 20, 20_000, true),
        DiscountCodeItem("d3", "OFF15K", "۱۵٬۰۰۰ تومان تخفیف ثابت", "برای سفارش‌های بالای ۳۰٬۰۰۰ تومان", false, 15_000, 30_000, true)
    )

    val rules: List<SiteRule> = listOf(
        SiteRule(
            "t1", "terms",
            "۱. جایگاه حقوقی پلتفرم (واسط ثبت آگهی)",
            "«اجاره» یک پلتفرم معرفی و ثبت آگهی اجاره کالا، تجهیزات و املاک است و طرف هیچ‌یک از قراردادهای اجاره محسوب نمی‌شود. مالکیت، سلامت فنی، اصالت کالا، دریافت و بازگرداندن ودیعه و تسویه اجاره‌بها مستقیماً میان اجاره‌دهنده و اجاره‌گیرنده انجام می‌شود.",
            1
        ),
        SiteRule(
            "t2", "terms",
            "۲. مدل مالی و تعرفه ثبت آگهی (کارمزد ۰٪ از اجاره)",
            "درآمد پلتفرم صرفاً از هزینه ثابت ثبت آگهی، خدمات ارتقا (نردبان، نشان فوری، تمدید) و بسته‌های ویژه فروشگاه‌ها و املاک تأمین می‌شود. هیچ کارمزد یا درصدی از مبلغ اجاره یا ودیعه توسط سایت دریافت نمی‌گردد.",
            2
        ),
        SiteRule(
            "t3", "terms",
            "۳. نحوه قیمت‌گذاری املاک",
            "در دسته‌بندی املاک، اقامتگاه‌های کوتاه‌مدت (سوئیت، اتاق و ویلا) با نرخ روزانه و املاک بلندمدت (خانه، آپارتمان، زمین، مغازه و...) با نرخ ماهانه نمایش داده می‌شوند. در بازه‌های بیشتر از ۱۲ ماه، محاسبه اجاره‌بها به‌صورت خودکار بر مبنای نرخ سالانه انجام می‌گیرد.",
            3
        ),
        SiteRule(
            "t4", "terms",
            "۴. مسئولیت نگهداری، ضمانت و استفاده از ابزارهای ۵ لایه امنیت",
            "پلتفرم ابزارهای کمکی شامل احراز هویت اختیاری، رسید دیجیتال با کد قرارداد، ثبت عکس وضعیت قبل و بعد از تحویل، یادآوری بازگشت، درخواست تمدید، امتیازدهی دوطرفه و لیست سیاه را فراهم کرده است.",
            4
        ),
        SiteRule(
            "t5", "terms",
            "۵. آگهی‌های غیرمجاز و مسدودیت حساب",
            "ثبت هرگونه کالای غیرقانونی، آگهی جعلی، قیمت‌گذاری گمراه‌کننده یا سوءاستفاده از اطلاعات کاربران ممنوع است و منجر به حذف آگهی و درج متخلف در لیست سیاه سیستم خواهد شد.",
            5
        ),
        SiteRule(
            "p1", "privacy",
            "چه اطلاعاتی ذخیره می‌شود؟",
            "اطلاعات پایه حساب (نام، شهر، شماره موبایل یا ایمیل)، آگهی‌ها و پیام‌های داخل سامانه، و در صورت درخواست کاربر برای تکمیل احراز هویت، کد ملی و ۴ رقم آخر کارت بانکی (صرفاً برای بررسی مدیریت).",
            1
        ),
        SiteRule(
            "p2", "privacy",
            "نمایش عمومی و امنیت نشست‌ها",
            "کد ملی، ۴ رقم آخر کارت بانکی، آدرس دقیق و اطلاعات تماس محرمانه هرگز در صفحه عمومی آگهی‌ها نمایش داده نمی‌شوند.",
            2
        ),
        SiteRule(
            "p3", "privacy",
            "عکس‌های صورت‌جلسه و درخواست حذف حساب",
            "تصاویر ثبت‌شده در صورت‌جلسه تحویل و بازگشت فقط برای مالک و اجاره‌گیرنده همان قرارداد قابل مشاهده است.",
            3
        ),
        SiteRule(
            "s1", "safety",
            "پیش از تحویل کالا حتماً عکس بگیرید",
            "برای جلوگیری از هرگونه اختلاف هنگام بازگشت، از همه زوایا، صفحه نمایش و لوازم جانبی کالا عکس واضح در بخش رسید دیجیتال ثبت کنید.",
            1
        ),
        SiteRule(
            "s2", "safety",
            "پرداخت امن و ودیعه شفاف",
            "مبلغ ودیعه را فقط در ازای تحویل واقعی کالا و ثبت صورت‌جلسه دوطرفه پرداخت کنید و از ارسال پیش‌پرداخت برای افراد ناشناس خودداری نمایید.",
            2
        )
    )

    val guides: List<RentalGuideArticle> = listOf(
        RentalGuideArticle(
            slug = "handover-checklist",
            title = "چک‌لیست تحویل سالم دوربین، ابزار و تجهیزات قبل و بعد از اجاره",
            categoryLabel = "اجاره ایمن",
            readTime = "۴ دقیقه مطالعه",
            summary = "با انجام ۵ بررسی ساده و ثبت عکس‌های قبل و بعد داخل اپ، احتمال اختلاف در زمان بازگشت کالا را به صفر برسانید.",
            searchCategoryId = "cameras",
            sections = listOf(
                GuideSection(
                    heading = "۱. ثبت عکس و یادداشت وضعیت پیش از تحویل",
                    paragraphs = listOf("مهم‌ترین ابزار جلوگیری از سوءتفاهم، ثبت تصویر واضح از تمام زوایای کالا در زمان تحویل است."),
                    bullets = listOf(
                        "از بدنه، نمایشگر، لنز یا قطعات حساس در نور کافی عکس بگیرید.",
                        "هرگونه خط‌وخش قبلی، ترک جزئی یا نقص ظاهری را شفاف یادداشت کنید.",
                        "تعداد لوازم جانبی (باتری، شارژر، کیف، کابل، مته و...) را دقیق بنویسید."
                    )
                ),
                GuideSection(
                    heading = "۲. تست عملی در حضور هر دو طرف",
                    paragraphs = listOf("در کالاهای برقی و تخصصی حتماً دستگاه را چند دقیقه روشن و تست کنید تا از سلامت عملکرد آن مطمئن شوید.")
                ),
                GuideSection(
                    heading = "۳. تأیید دوطرفه و تحویل در موعد مقرر",
                    paragraphs = listOf("هم مالک و هم اجاره‌گیرنده باید صورت‌جلسه تحویل و بازگشت را تأیید کنند. اگر به زمان بیشتری نیاز دارید، پیش از پایان مهلت درخواست تمدید ثبت کنید.")
                )
            )
        ),
        RentalGuideArticle(
            slug = "guarantee-and-docs",
            title = "مدارک لازم و بهترین روش ضمانت برای اجاره ایمن کالا",
            categoryLabel = "ضمانت و قرارداد",
            readTime = "۳ دقیقه مطالعه",
            summary = "آشنایی با انواع ضمانت رایج (ودیعه نقدی، چک صیادی، سفته و احراز هویت) و نحوه انتخاب بهترین گزینه متناسب با ارزش کالا.",
            searchCategoryId = "tools",
            sections = listOf(
                GuideSection(
                    heading = "انتخاب ضمانت متناسب با ارزش کالا",
                    paragraphs = listOf("در پلتفرم اجاره، مالک و اجاره‌گیرنده مستقیم و شفاف بر سر نوع ضمانت توافق می‌کنند. هیچ کارمزد پنهانی کسر نمی‌شود."),
                    bullets = listOf(
                        "کالاهای کم‌ارزش تا متوسط: احراز هویت + کارت ملی هوشمند + ودیعه توافقی.",
                        "تجهیزات حرفه‌ای و گران‌قیمت: ودیعه نقدی قابل بازگشت + چک صیادی ثبت‌شده یا سفته با رسید.",
                        "برای همه موارد: استفاده از کد قرارداد دیجیتال و امتیازدهی دوطرفه."
                    )
                )
            )
        ),
        RentalGuideArticle(
            slug = "real-estate-pricing-guide",
            title = "راهنمای اجاره سوئیت، ویلا و املاک بلندمدت (روزانه، ماهانه و سالانه)",
            categoryLabel = "املاک و اقامتگاه",
            readTime = "۳ دقیقه مطالعه",
            summary = "تفاوت مدل قیمت‌گذاری اقامتگاه‌های کوتاه‌مدت (سوئیت و اتاق) با املاک بلندمدت (خانه، آپارتمان، زمین و مغازه).",
            searchCategoryId = "real-estate",
            sections = listOf(
                GuideSection(
                    heading = "اقامتگاه‌های کوتاه‌مدت",
                    paragraphs = listOf("برای سوئیت، اتاق و ویلا مبنای قیمت‌گذاری به‌صورت «اجاره روزانه» است و مالک می‌تواند نرخ هفتگی یا ماهانه به‌صرفه تعریف کند.")
                ),
                GuideSection(
                    heading = "املاک بلندمدت",
                    paragraphs = listOf("در املاک بلندمدت قیمت‌گذاری پایه ماهانه است و برای بازه‌های بالای ۱۲ ماه نرخ سالانه به‌صورت خودکار محاسبه می‌شود.")
                )
            )
        ),
        RentalGuideArticle(
            slug = "earn-from-idle-items",
            title = "چگونه از وسایل بلااستفاده خود درآمد ثابت بسازیم؟",
            categoryLabel = "کسب درآمد",
            readTime = "۳ دقیقه مطالعه",
            summary = "راهنمای عملی برای صاحبان ابزار، دوربین، تجهیزات مراسم و خودرو تا با حداقل ریسک آگهی پربازدید بسازند.",
            searchCategoryId = "events",
            sections = listOf(
                GuideSection(
                    heading = "عکاسی تمیز و قیمت‌گذاری واقعی",
                    paragraphs = listOf("آگهی‌هایی که عکس واضح، توضیح کامل لوازم جانبی و قیمت منطقی دارند، تا چند برابر بیشتر درخواست اجاره دریافت می‌کنند."),
                    bullets = listOf(
                        "تخفیف پلکانی هفتگی و ماهانه بگذارید.",
                        "شرایط نگهداری، مدارک لازم و ضریب جریمه تأخیر را شفاف بنویسید.",
                        "با تکمیل احراز هویت، نشان «مالک تأیید شده» بگیرید."
                    )
                )
            )
        )
    )
}
