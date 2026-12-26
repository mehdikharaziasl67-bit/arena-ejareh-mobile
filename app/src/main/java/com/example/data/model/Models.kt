package com.example.data.model

import androidx.annotation.DrawableRes

enum class UserRole(val labelFa: String) {
    RENTER("اجاره‌کننده"),
    OWNER("صاحب کالا")
}

enum class RentalUnit(val labelFa: String) {
    DAILY("روزانه"),
    WEEKLY("هفتگی"),
    MONTHLY("ماهانه")
}

enum class ProductCondition(val labelFa: String) {
    NEW("نو"),
    LIKE_NEW("در حد نو"),
    CLEAN_USED("کارکرده تمیز"),
    GOOD("خوب")
}

enum class SearchSortKey(val labelFa: String) {
    NEWEST("جدیدترین"),
    CHEAPEST("ارزان‌ترین"),
    POPULAR("محبوب‌ترین"),
    HIGHEST_RATED("بالاترین امتیاز")
}

enum class ListingStatus(val labelFa: String) {
    ACTIVE("فعال"),
    DRAFT("پیش‌نویس"),
    PAUSED("متوقف"),
    PENDING_PAYMENT("در انتظار پرداخت"),
    PENDING_REVIEW("در انتظار بررسی"),
    REJECTED("رد شده"),
    EXPIRED("منقضی شده")
}

enum class RequestStatus(val labelFa: String) {
    PENDING("در انتظار تایید"),
    APPROVED("تایید شده"),
    ACTIVE("در حال اجاره"),
    COMPLETED("پایان‌یافته"),
    CANCELLED("لغو شده")
}

enum class KycStatus(val labelFa: String) {
    UNVERIFIED("احراز نشده"),
    PENDING("در حال بررسی"),
    VERIFIED("هویت تأیید شده"),
    REJECTED("رد شده")
}

data class Category(
    val id: String,
    val name: String,
    val shortName: String,
    val iconName: String,
    val count: Int = 0
)

data class OwnerProfile(
    val id: String,
    val name: String,
    val avatarInitials: String,
    val city: String,
    val memberSince: String,
    val rating: Double,
    val reviewCount: Int,
    val responseTime: String,
    val verified: Boolean,
    val renterRating: Double = 5.0,
    val renterReviewCount: Int = 0,
    val activeListingsCount: Int = 0,
    val completedRentals: Int = 0,
    val online: Boolean = false,
    val kycStatus: KycStatus = KycStatus.UNVERIFIED,
    val isBlacklisted: Boolean = false
)

data class SpecItem(
    val label: String,
    val value: String
)

data class ReviewItem(
    val id: String,
    val authorName: String,
    val authorInitials: String,
    val rating: Double,
    val date: String,
    val comment: String,
    val verifiedRental: Boolean
)

data class Listing(
    val id: String,
    val title: String,
    val categoryId: String,
    val city: String,
    val neighborhood: String,
    val priceDaily: Long,
    val priceWeekly: Long? = null,
    val priceMonthly: Long? = null,
    val deposit: Long,
    val minDays: Int = 1,
    val maxDays: Int = 30,
    val condition: ProductCondition = ProductCondition.LIKE_NEW,
    val brand: String = "",
    val model: String = "",
    val description: String,
    val specs: List<SpecItem> = emptyList(),
    val rules: List<String> = emptyList(),
    val deliveryAvailable: Boolean = true,
    val pickupAvailable: Boolean = true,
    @DrawableRes val imageResIds: List<Int> = emptyList(),
    val imageUris: List<String> = emptyList(),
    val hasVideo: Boolean = false,
    val ownerId: String,
    val rating: Double = 5.0,
    val reviewCount: Int = 0,
    val postedAgo: String = "همین الان",
    val featured: Boolean = false,
    val recommended: Boolean = false,
    val isNew: Boolean = true,
    val unavailableDays: Set<Int> = emptySet(),
    val reviews: List<ReviewItem> = emptyList(),
    val cancellationPolicy: String = "لغو رایگان تا ۲۴ ساعت قبل از تحویل",
    val requiredDocs: String = "کارت ملی هوشمند",
    val guaranteeType: String = "ودیعه نقدی",
    val lateFeeMultiplier: Double = 1.5,
    val itemDeclaredValue: Long = 0L,
    val status: ListingStatus = ListingStatus.ACTIVE,
    val isUrgent: Boolean = false,
    val isPelle: Boolean = false,
    val ladderCount: Int = 0,
    val listingFeeAmount: Long = 0L,
    val rejectionReason: String? = null
)

data class RentalRequest(
    val id: String,
    val listingId: String,
    val listingTitle: String,
    @DrawableRes val listingImageRes: Int? = null,
    val listingImageUri: String? = null,
    val startDateLabel: String,
    val endDateLabel: String,
    val days: Int,
    val rentalFee: Long,
    val deposit: Long,
    val totalEstimated: Long,
    val status: RequestStatus,
    val roleView: UserRole,
    val counterpartyName: String,
    val createdAt: String,
    val contractCode: String,
    val guaranteeNote: String = "کارت ملی هوشمند و ودیعه توافقی",
    val lateFeePerDay: Long = 0L,
    val handoverPhotoUris: List<String> = emptyList(),
    val handoverNote: String = "",
    val handoverConfirmedByOwner: Boolean = false,
    val handoverConfirmedByRenter: Boolean = false,
    val returnPhotoUris: List<String> = emptyList(),
    val returnNote: String = "",
    val returnConfirmedByOwner: Boolean = false,
    val returnConfirmedByRenter: Boolean = false,
    val extensionRequestedDays: Int? = null,
    val extensionStatus: String = "none",
    val reminderSent: Boolean = false,
    val renterReviewed: Boolean = false,
    val counterpartyVerified: Boolean = true
)

data class MessageItem(
    val id: String,
    val isMe: Boolean,
    val text: String = "",
    val imageUri: String? = null,
    val timestamp: String,
    val isRentalShortcut: Boolean = false,
    val rentalSummary: String? = null,
    val isRead: Boolean = true
)

data class MessageThread(
    val id: String,
    val listingId: String,
    val listingTitle: String,
    val listingPriceDaily: Long,
    @DrawableRes val listingImageRes: Int? = null,
    val otherOwnerId: String,
    val otherName: String,
    val otherInitials: String,
    val otherVerified: Boolean,
    val otherOnline: Boolean,
    val unreadCount: Int,
    val lastMessageAt: String,
    val messages: List<MessageItem>
)

data class NotificationItem(
    val id: String,
    val title: String,
    val description: String,
    val timeAgo: String,
    val read: Boolean,
    val type: String // request, message, system, safety, payment
)

data class SearchFilters(
    val query: String = "",
    val categoryId: String = "all",
    val city: String = "همه شهرها",
    val rentalUnit: RentalUnit = RentalUnit.DAILY,
    val maxPrice: Long = 10_000_000L,
    val maxDeposit: Long = 60_000_000L,
    val verifiedOnly: Boolean = false,
    val condition: ProductCondition? = null,
    val sortBy: SearchSortKey = SearchSortKey.NEWEST,
    val isListMode: Boolean = false
)

data class ListingDraft(
    val categoryId: String = "",
    val title: String = "",
    val description: String = "",
    val brand: String = "",
    val model: String = "",
    val condition: ProductCondition = ProductCondition.LIKE_NEW,
    val specs: List<SpecItem> = emptyList(),
    val imageUris: List<String> = emptyList(),
    val hasVideo: Boolean = false,
    val priceDaily: String = "650000",
    val priceWeekly: String = "3800000",
    val priceMonthly: String = "12000000",
    val deposit: String = "5000000",
    val minDays: String = "1",
    val maxDays: String = "30",
    val city: String = "تهران",
    val neighborhood: String = "سعادت‌آباد",
    val address: String = "",
    val deliveryAvailable: Boolean = true,
    val pickupAvailable: Boolean = true,
    val requiredDocs: String = "کارت ملی هوشمند و شماره تماس معتبر",
    val cancellationPolicy: String = "لغو رایگان تا ۲۴ ساعت قبل از شروع بازه",
    val specialConditions: String = "",
    val guaranteeType: String = "کارت ملی هوشمند و ودیعه توافقی",
    val lateFeeMultiplier: String = "1.5",
    val itemDeclaredValue: String = ""
)

data class MonetizationSettings(
    val itemListingFee: Long = 35_000L,
    val shortStayListingFee: Long = 90_000L,
    val longTermListingFee: Long = 120_000L,
    val ladderFee: Long = 25_000L,
    val pelleFee: Long = 65_000L,
    val urgentFee: Long = 30_000L,
    val renewFee: Long = 35_000L,
    val proPackagePrice: Long = 490_000L,
    val agencyPackagePrice: Long = 1_290_000L,
    val listingValidityDays: Int = 30,
    val firstListingFree: Boolean = true,
    val requireAdminApproval: Boolean = true,
    val autoApproveVerifiedUsers: Boolean = true,
    val manualCardNumber: String = "۶۰۳۷-۹۹۷۵-۰۰۰۰-۰۰۰۰",
    val manualAccountOwner: String = "پلتفرم اجاره (تست)",
    val bannedKeywords: String = ""
)

data class DiscountCodeItem(
    val id: String,
    val code: String,
    val title: String,
    val description: String,
    val isPercent: Boolean,
    val discountValue: Long,
    val minOrderAmount: Long = 0L,
    val isActive: Boolean = true
)

data class SiteRule(
    val id: String,
    val section: String, // "terms" | "privacy" | "safety"
    val title: String,
    val body: String,
    val sortOrder: Int,
    val isActive: Boolean = true
)

data class GuideSection(
    val heading: String,
    val paragraphs: List<String>,
    val bullets: List<String> = emptyList()
)

data class RentalGuideArticle(
    val slug: String,
    val title: String,
    val categoryLabel: String,
    val readTime: String,
    val summary: String,
    val searchCategoryId: String? = null,
    val sections: List<GuideSection>
)

data class SafetyReport(
    val id: String,
    val reportType: String, // "listing" | "user" | "dispute"
    val targetRef: String,
    val description: String,
    val status: String, // "در انتظار بررسی" | "رسیدگی شد"
    val createdAt: String
)

data class AuthUser(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val city: String,
    val avatarInitials: String,
    val verified: Boolean,
    val isAdmin: Boolean,
    val kycStatus: KycStatus,
    val renterRating: Double,
    val renterReviewCount: Int,
    val monetizationPlan: String, // "free" | "pro" | "agency"
    val adCreditBalance: Long,
    val smsOptIn: Boolean,
    val role: UserRole
)

data class SiteSettings(
    val heroTitle: String = "هر چیزی که نیاز داری، لازم نیست بخری؛ اجاره کن!",
    val heroSubtitle: String = "دوربین حرفه‌ای، ابزار تخصصی، خودرو یا اقامتگاه را مستقیماً از مالکان واقعی با شفافیت کامل در اجاره‌بها و ودیعه قابل بازگشت اجاره کنید.",
    val announcementText: String = "کارمزد اجاره‌گیرنده در پلتفرم اجاره همیشه ۰٪ است — تنها هزینه ثابت ثبت آگهی از مالک دریافت می‌شود.",
    val announcementEnabled: Boolean = true,
    val supportEmail: String = "support@ejareh.example",
    val supportPhone: String = "۰۲۱-۰۰۰-۰۰۰۰",
    val supportHours: String = "شنبه تا پنج‌شنبه، ۹ صبح تا ۸ شب",
    val footerAbout: String = "پلتفرم اجاره کالا، تجهیزات تخصصی، خودرو و املاک در ایران با تمرکز بر شفافیت قیمت، رسید دیجیتال و امنیت دوطرفه."
)

data class IranCityInfo(
    val name: String,
    val province: String,
    val lat: Double,
    val lng: Double,
    val neighborhoods: List<String> = emptyList()
)
