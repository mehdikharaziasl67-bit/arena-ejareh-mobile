package com.example.data.repository

import com.example.data.model.AuthUser
import com.example.data.model.Category
import com.example.data.model.DiscountCodeItem
import com.example.data.model.KycStatus
import com.example.data.model.Listing
import com.example.data.model.ListingDraft
import com.example.data.model.ListingStatus
import com.example.data.model.MessageItem
import com.example.data.model.MessageThread
import com.example.data.model.MonetizationSettings
import com.example.data.model.NotificationItem
import com.example.data.model.OwnerProfile
import com.example.data.model.RentalGuideArticle
import com.example.data.model.RentalRequest
import com.example.data.model.RequestStatus
import com.example.data.model.ReviewItem
import com.example.data.model.SafetyReport
import com.example.data.model.SearchFilters
import com.example.data.model.SearchSortKey
import com.example.data.model.SiteRule
import com.example.data.model.SiteSettings
import com.example.data.model.UserRole
import com.example.data.util.evaluateListingModeration
import com.example.data.util.getListingRegistrationFee
import com.example.data.util.isValidIranianNationalCode
import com.example.data.util.parsePersianNumberInput
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

/**
 * In-memory reactive marketplace repository.
 * TODO: Connect to remote REST/Firebase backend when live API endpoints are configured.
 */
class MarketplaceRepository {
    private val _listings = MutableStateFlow(SeedData.listings)
    val listings: StateFlow<List<Listing>> = _listings.asStateFlow()

    private val _owners = MutableStateFlow(SeedData.owners)
    val owners: StateFlow<Map<String, OwnerProfile>> = _owners.asStateFlow()

    private val _favorites = MutableStateFlow(setOf("1", "5"))
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    private val _requests = MutableStateFlow(SeedData.initialRequests)
    val requests: StateFlow<List<RentalRequest>> = _requests.asStateFlow()

    private val _threads = MutableStateFlow(SeedData.initialThreads)
    val threads: StateFlow<List<MessageThread>> = _threads.asStateFlow()

    private val _notifications = MutableStateFlow(SeedData.initialNotifications)
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _authUser = MutableStateFlow<AuthUser?>(SeedData.defaultUser)
    val authUser: StateFlow<AuthUser?> = _authUser.asStateFlow()

    private val _monetizationSettings = MutableStateFlow(MonetizationSettings())
    val monetizationSettings: StateFlow<MonetizationSettings> = _monetizationSettings.asStateFlow()

    private val _siteSettings = MutableStateFlow(SiteSettings())
    val siteSettings: StateFlow<SiteSettings> = _siteSettings.asStateFlow()

    private val _rules = MutableStateFlow(SeedData.rules)
    val rules: StateFlow<List<SiteRule>> = _rules.asStateFlow()

    val guides: List<RentalGuideArticle> = SeedData.guides
    val discountCodes: List<DiscountCodeItem> = SeedData.discountCodes

    private val _reports = MutableStateFlow<List<SafetyReport>>(emptyList())
    val reports: StateFlow<List<SafetyReport>> = _reports.asStateFlow()

    private val _searchFilters = MutableStateFlow(SearchFilters())
    val searchFilters: StateFlow<SearchFilters> = _searchFilters.asStateFlow()

    private val _darkMode = MutableStateFlow(false)
    val darkMode: StateFlow<Boolean> = _darkMode.asStateFlow()

    private val _savedDraft = MutableStateFlow(ListingDraft())
    val savedDraft: StateFlow<ListingDraft> = _savedDraft.asStateFlow()

    fun getCategoriesWithCounts(): List<Category> {
        val active = _listings.value.filter { it.status == ListingStatus.ACTIVE }
        return SeedData.categories.map { cat ->
            cat.copy(count = active.count { it.categoryId == cat.id })
        }
    }

    fun getListingById(id: String): Listing? = _listings.value.find { it.id == id }

    fun getOwnerById(id: String): OwnerProfile? = _owners.value[id]

    fun getSimilarListings(listing: Listing): List<Listing> {
        return _listings.value
            .filter { it.id != listing.id && it.status == ListingStatus.ACTIVE }
            .sortedByDescending { if (it.categoryId == listing.categoryId) 1 else 0 }
            .take(4)
    }

    fun filterListings(filters: SearchFilters): List<Listing> {
        val q = filters.query.trim().lowercase()
        val ownersMap = _owners.value
        return _listings.value
            .filter { it.status == ListingStatus.ACTIVE }
            .filter { filters.categoryId == "all" || it.categoryId == filters.categoryId }
            .filter { filters.city == "همه شهرها" || it.city == filters.city }
            .filter {
                q.isEmpty() ||
                    it.title.lowercase().contains(q) ||
                    it.description.lowercase().contains(q) ||
                    it.neighborhood.lowercase().contains(q) ||
                    it.brand.lowercase().contains(q)
            }
            .filter { it.priceDaily <= filters.maxPrice }
            .filter { it.deposit <= filters.maxDeposit }
            .filter { !filters.verifiedOnly || ownersMap[it.ownerId]?.verified == true }
            .filter { filters.condition == null || it.condition == filters.condition }
            .let { list ->
                when (filters.sortBy) {
                    SearchSortKey.NEWEST -> list.sortedByDescending { if (it.isPelle || it.isUrgent) 1 else 0 }
                    SearchSortKey.CHEAPEST -> list.sortedBy { it.priceDaily }
                    SearchSortKey.POPULAR -> list.sortedByDescending { (if (it.featured) 100 else 0) + it.reviewCount }
                    SearchSortKey.HIGHEST_RATED -> list.sortedByDescending { it.rating }
                }
            }
    }

    fun updateSearchFilters(transform: (SearchFilters) -> SearchFilters) {
        _searchFilters.update(transform)
    }

    fun toggleDarkMode() {
        _darkMode.update { !it }
    }

    fun toggleRole(role: UserRole) {
        _authUser.update { it?.copy(role = role) }
    }

    fun toggleFavorite(listingId: String) {
        _favorites.update { current ->
            if (listingId in current) current - listingId else current + listingId
        }
    }

    fun saveDraft(draft: ListingDraft) {
        _savedDraft.value = draft
    }

    fun publishListing(draft: ListingDraft): Result<Listing> {
        val user = _authUser.value ?: return Result.failure(IllegalStateException("لطفاً ابتدا وارد حساب کاربری شوید."))
        val daily = parsePersianNumberInput(draft.priceDaily)
        val weekly = parsePersianNumberInput(draft.priceWeekly).takeIf { it > 0 }
        val monthly = parsePersianNumberInput(draft.priceMonthly).takeIf { it > 0 }
        val deposit = parsePersianNumberInput(draft.deposit)
        if (draft.categoryId.isBlank()) return Result.failure(IllegalArgumentException("دسته‌بندی انتخاب نشده است."))
        if (draft.title.trim().length < 5) return Result.failure(IllegalArgumentException("عنوان آگهی باید حداقل ۵ حرف باشد."))
        if (daily <= 0) return Result.failure(IllegalArgumentException("مبلغ اجاره روزانه معتبر نیست."))

        val mod = evaluateListingModeration(
            title = draft.title,
            description = draft.description,
            priceDaily = daily,
            deposit = deposit,
            imagesCount = draft.imageUris.size,
            rules = listOfNotNull(draft.specialConditions.takeIf { it.isNotBlank() }),
            customBannedKeywordsRaw = _monetizationSettings.value.bannedKeywords
        )

        val settings = _monetizationSettings.value
        val shouldAutoApprove = !settings.requireAdminApproval ||
            (settings.autoApproveVerifiedUsers && user.verified && mod.eligibleForAutoApprove)

        val status = if (shouldAutoApprove) ListingStatus.ACTIVE else ListingStatus.PENDING_REVIEW
        val fee = getListingRegistrationFee(draft.categoryId, draft.title, draft.description, draft.specs)
        val newListing = Listing(
            id = "lst-${System.currentTimeMillis()}",
            title = draft.title.trim(),
            categoryId = draft.categoryId,
            city = draft.city,
            neighborhood = draft.neighborhood.ifBlank { draft.city },
            priceDaily = daily,
            priceWeekly = weekly,
            priceMonthly = monthly,
            deposit = deposit,
            minDays = parsePersianNumberInput(draft.minDays).toInt().coerceAtLeast(1),
            maxDays = parsePersianNumberInput(draft.maxDays).toInt().coerceAtLeast(1),
            condition = draft.condition,
            brand = draft.brand.trim(),
            model = draft.model.trim(),
            description = draft.description.trim(),
            specs = draft.specs.filter { it.label.isNotBlank() && it.value.isNotBlank() },
            rules = listOfNotNull(
                "مدارک لازم: ${draft.requiredDocs}",
                draft.specialConditions.takeIf { it.isNotBlank() }
            ),
            deliveryAvailable = draft.deliveryAvailable,
            pickupAvailable = draft.pickupAvailable,
            imageUris = draft.imageUris,
            hasVideo = draft.hasVideo,
            ownerId = user.id,
            postedAgo = "همین الان",
            isNew = true,
            cancellationPolicy = draft.cancellationPolicy,
            requiredDocs = draft.requiredDocs,
            guaranteeType = draft.guaranteeType,
            lateFeeMultiplier = draft.lateFeeMultiplier.toDoubleOrNull() ?: 1.5,
            itemDeclaredValue = parsePersianNumberInput(draft.itemDeclaredValue),
            status = status,
            listingFeeAmount = fee
        )

        _listings.update { listOf(newListing) + it }
        _savedDraft.value = ListingDraft()
        addNotification(
            title = if (status == ListingStatus.ACTIVE) "آگهی شما منتشر شد" else "آگهی در صف بررسی است",
            description = "«${newListing.title}» با موفقیت ثبت شد.",
            type = "system"
        )
        return Result.success(newListing)
    }

    fun updateListingStatus(listingId: String, status: ListingStatus, rejectionReason: String? = null) {
        _listings.update { list ->
            list.map {
                if (it.id == listingId) it.copy(status = status, rejectionReason = rejectionReason) else it
            }
        }
    }

    fun promoteListing(listingId: String, kind: String) {
        _listings.update { list ->
            list.map {
                if (it.id != listingId) it
                else when (kind) {
                    "ladder" -> it.copy(ladderCount = it.ladderCount + 1, postedAgo = "نردبان‌شده همین الان")
                    "urgent" -> it.copy(isUrgent = true)
                    "pelle" -> it.copy(isPelle = true)
                    "renew" -> it.copy(status = ListingStatus.ACTIVE, postedAgo = "تمدیدشده همین الان")
                    else -> it
                }
            }
        }
        addNotification("ارتقای آگهی انجام شد", "درخواست ارتقای نمایش آگهی به‌صورت آزمایشی اعمال شد.", "payment")
    }

    fun deleteListing(listingId: String) {
        _listings.update { list -> list.filterNot { it.id == listingId } }
    }

    fun submitRentalRequest(
        listing: Listing,
        startDateLabel: String,
        endDateLabel: String,
        days: Int,
        rentalFee: Long,
        deposit: Long,
        totalEstimated: Long
    ): RentalRequest {
        val owner = _owners.value[listing.ownerId]
        val code = "EJR-1405-${(1000..9999).random()}"
        val req = RentalRequest(
            id = "req-${UUID.randomUUID().toString().take(8)}",
            listingId = listing.id,
            listingTitle = listing.title,
            listingImageRes = listing.imageResIds.firstOrNull(),
            listingImageUri = listing.imageUris.firstOrNull(),
            startDateLabel = startDateLabel,
            endDateLabel = endDateLabel,
            days = days,
            rentalFee = rentalFee,
            deposit = deposit,
            totalEstimated = totalEstimated,
            status = RequestStatus.PENDING,
            roleView = UserRole.RENTER,
            counterpartyName = owner?.name ?: "مالک آگهی",
            createdAt = "همین الان",
            contractCode = code,
            lateFeePerDay = (listing.priceDaily * listing.lateFeeMultiplier).toLong()
        )
        _requests.update { listOf(req) + it }
        addNotification("درخواست اجاره ثبت شد", "درخواست شما برای «${listing.title}» با کد $code ثبت شد.", "request")
        return req
    }

    fun updateRequestStatus(requestId: String, status: RequestStatus) {
        _requests.update { list ->
            list.map { if (it.id == requestId) it.copy(status = status) else it }
        }
    }

    fun confirmHandover(requestId: String, note: String, photoUris: List<String>, asOwner: Boolean) {
        _requests.update { list ->
            list.map { req ->
                if (req.id != requestId) req
                else req.copy(
                    handoverNote = note.ifBlank { req.handoverNote },
                    handoverPhotoUris = (req.handoverPhotoUris + photoUris).distinct().take(4),
                    handoverConfirmedByOwner = req.handoverConfirmedByOwner || asOwner,
                    handoverConfirmedByRenter = req.handoverConfirmedByRenter || !asOwner,
                    status = RequestStatus.ACTIVE
                )
            }
        }
    }

    fun confirmReturn(requestId: String, note: String, photoUris: List<String>, asOwner: Boolean) {
        _requests.update { list ->
            list.map { req ->
                if (req.id != requestId) req
                else req.copy(
                    returnNote = note.ifBlank { req.returnNote },
                    returnPhotoUris = (req.returnPhotoUris + photoUris).distinct().take(4),
                    returnConfirmedByOwner = req.returnConfirmedByOwner || asOwner,
                    returnConfirmedByRenter = req.returnConfirmedByRenter || !asOwner,
                    status = RequestStatus.COMPLETED
                )
            }
        }
    }

    fun requestExtension(requestId: String, extraDays: Int) {
        _requests.update { list ->
            list.map { req ->
                if (req.id == requestId) req.copy(extensionRequestedDays = extraDays, extensionStatus = "pending")
                else req
            }
        }
        addNotification("درخواست تمدید ثبت شد", "درخواست تمدید به مدت $extraDays روز ارسال شد.", "request")
    }

    fun addReview(listingId: String, rating: Double, comment: String) {
        val user = _authUser.value ?: return
        val newReview = ReviewItem(
            id = "rev-${System.currentTimeMillis()}",
            authorName = user.fullName,
            authorInitials = user.avatarInitials,
            rating = rating,
            date = "همین الان",
            comment = comment.trim(),
            verifiedRental = true
        )
        _listings.update { list ->
            list.map { l ->
                if (l.id != listingId) l
                else {
                    val updated = listOf(newReview) + l.reviews
                    val avg = updated.map { it.rating }.average()
                    l.copy(reviews = updated, reviewCount = updated.size, rating = avg)
                }
            }
        }
    }

    fun openOrCreateThread(listing: Listing): String {
        val existing = _threads.value.find { it.listingId == listing.id }
        if (existing != null) return existing.id
        val owner = _owners.value[listing.ownerId]
        val newThread = MessageThread(
            id = "conv-${System.currentTimeMillis()}",
            listingId = listing.id,
            listingTitle = listing.title,
            listingPriceDaily = listing.priceDaily,
            listingImageRes = listing.imageResIds.firstOrNull(),
            otherOwnerId = listing.ownerId,
            otherName = owner?.name ?: "مالک آگهی",
            otherInitials = owner?.avatarInitials ?: "ما",
            otherVerified = owner?.verified ?: false,
            otherOnline = owner?.online ?: false,
            unreadCount = 0,
            lastMessageAt = "همین الان",
            messages = emptyList()
        )
        _threads.update { listOf(newThread) + it }
        return newThread.id
    }

    fun markThreadRead(threadId: String) {
        _threads.update { list ->
            list.map { if (it.id == threadId) it.copy(unreadCount = 0) else it }
        }
    }

    fun sendMessage(threadId: String, text: String, imageUri: String? = null) {
        val msg = MessageItem(
            id = "msg-${System.currentTimeMillis()}",
            isMe = true,
            text = text.trim(),
            imageUri = imageUri,
            timestamp = "الان",
            isRead = true
        )
        _threads.update { list ->
            list.map { t ->
                if (t.id == threadId) t.copy(messages = t.messages + msg, lastMessageAt = "الان") else t
            }
        }
    }

    fun markAllNotificationsRead() {
        _notifications.update { list -> list.map { it.copy(read = true) } }
    }

    fun markNotificationRead(id: String) {
        _notifications.update { list -> list.map { if (it.id == id) it.copy(read = true) else it } }
    }

    private fun addNotification(title: String, description: String, type: String) {
        val item = NotificationItem(
            id = "n-${System.currentTimeMillis()}",
            title = title,
            description = description,
            timeAgo = "همین الان",
            read = false,
            type = type
        )
        _notifications.update { listOf(item) + it }
    }

    fun submitKyc(nationalCode: String, cardLast4: String): Result<Unit> {
        if (!isValidIranianNationalCode(nationalCode)) {
            return Result.failure(IllegalArgumentException("کد ملی واردشده نامعتبر است."))
        }
        val cleanCard = cardLast4.filter { it.isDigit() }
        if (cleanCard.length != 4) {
            return Result.failure(IllegalArgumentException("لطفاً دقیقاً ۴ رقم آخر کارت بانکی را وارد کنید."))
        }
        _authUser.update { it?.copy(kycStatus = KycStatus.PENDING) }
        addNotification("درخواست احراز هویت ثبت شد", "مدارک شما در صف بررسی مدیریت قرار گرفت.", "safety")
        return Result.success(Unit)
    }

    fun updateProfile(fullName: String, city: String, smsOptIn: Boolean) {
        _authUser.update {
            it?.copy(
                fullName = fullName.trim().ifBlank { it.fullName },
                city = city,
                smsOptIn = smsOptIn
            )
        }
    }

    fun signInMock(name: String, phone: String) {
        val initials = name.trim().take(2).ifBlank { "کا" }
        _authUser.value = AuthUser(
            id = "user-negar",
            fullName = name.trim().ifBlank { "کاربر اجاره" },
            email = "user@ejareh.example",
            phone = phone.ifBlank { "09120000003" },
            city = "تهران",
            avatarInitials = initials,
            verified = true,
            isAdmin = true,
            kycStatus = KycStatus.VERIFIED,
            renterRating = 4.9,
            renterReviewCount = 4,
            monetizationPlan = "free",
            adCreditBalance = 150_000L,
            smsOptIn = true,
            role = UserRole.RENTER
        )
    }

    fun signOut() {
        _authUser.value = null
    }

    fun submitSafetyReport(reportType: String, targetRef: String, description: String): Result<SafetyReport> {
        if (description.trim().length < 5) {
            return Result.failure(IllegalArgumentException("لطفاً حداقل ۵ حرف برای شرح گزارش بنویسید."))
        }
        val report = SafetyReport(
            id = "rep-${System.currentTimeMillis()}",
            reportType = reportType,
            targetRef = targetRef.trim().ifBlank { "عمومی" },
            description = description.trim(),
            status = "در انتظار بررسی",
            createdAt = "همین الان"
        )
        _reports.update { listOf(report) + it }
        return Result.success(report)
    }

    fun resolveReport(reportId: String) {
        _reports.update { list -> list.map { if (it.id == reportId) it.copy(status = "رسیدگی شد") else it } }
    }

    fun updateMonetizationSettings(settings: MonetizationSettings) {
        _monetizationSettings.value = settings
    }

    fun validateCoupon(codeRaw: String, orderAmount: Long): DiscountCodeItem? {
        val clean = codeRaw.trim().uppercase()
        return discountCodes.find {
            it.isActive && it.code.equals(clean, ignoreCase = true) && orderAmount >= it.minOrderAmount
        }
    }
}
