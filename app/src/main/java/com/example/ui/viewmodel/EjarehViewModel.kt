package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import com.example.data.model.Listing
import com.example.data.model.ListingDraft
import com.example.data.model.ListingStatus
import com.example.data.model.MonetizationSettings
import com.example.data.model.RequestStatus
import com.example.data.model.SearchFilters
import com.example.data.model.UserRole
import com.example.data.repository.MarketplaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class EjarehViewModel(
    val repository: MarketplaceRepository = MarketplaceRepository()
) : ViewModel() {

    val listings = repository.listings
    val owners = repository.owners
    val favorites = repository.favorites
    val requests = repository.requests
    val threads = repository.threads
    val notifications = repository.notifications
    val authUser = repository.authUser
    val monetizationSettings = repository.monetizationSettings
    val siteSettings = repository.siteSettings
    val rules = repository.rules
    val reports = repository.reports
    val searchFilters = repository.searchFilters
    val darkMode = repository.darkMode
    val savedDraft = repository.savedDraft

    val guides = repository.guides
    val discountCodes = repository.discountCodes

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    private val _activeThreadId = MutableStateFlow("conv-1")
    val activeThreadId: StateFlow<String> = _activeThreadId.asStateFlow()

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    fun toggleDarkMode() = repository.toggleDarkMode()
    fun toggleRole(role: UserRole) = repository.toggleRole(role)
    fun toggleFavorite(listingId: String) {
        repository.toggleFavorite(listingId)
    }

    fun updateSearchFilters(transform: (SearchFilters) -> SearchFilters) {
        repository.updateSearchFilters(transform)
    }

    fun saveDraft(draft: ListingDraft) {
        repository.saveDraft(draft)
        showToast("پیش‌نویس ذخیره شد")
    }

    fun publishListing(draft: ListingDraft): Result<Listing> {
        val result = repository.publishListing(draft)
        result.onSuccess {
            showToast(
                if (it.status == ListingStatus.ACTIVE) "آگهی با موفقیت منتشر شد"
                else "آگهی ثبت شد و در صف بررسی است"
            )
        }.onFailure { err ->
            showToast(err.message ?: "خطا در ثبت آگهی")
        }
        return result
    }

    fun openChatForListing(listing: Listing): String {
        val threadId = repository.openOrCreateThread(listing)
        _activeThreadId.value = threadId
        repository.markThreadRead(threadId)
        return threadId
    }

    fun selectThread(threadId: String) {
        _activeThreadId.value = threadId
        repository.markThreadRead(threadId)
    }

    fun sendMessage(threadId: String, text: String, imageUri: String? = null) {
        repository.sendMessage(threadId, text, imageUri)
    }

    fun submitRentalRequest(
        listing: Listing,
        startLabel: String,
        endLabel: String,
        days: Int,
        rentalFee: Long,
        deposit: Long,
        total: Long
    ) {
        repository.submitRentalRequest(listing, startLabel, endLabel, days, rentalFee, deposit, total)
        showToast("درخواست اجاره با موفقیت ثبت شد")
    }

    fun updateRequestStatus(requestId: String, status: RequestStatus) {
        repository.updateRequestStatus(requestId, status)
        showToast("وضعیت درخواست به «${status.labelFa}» تغییر کرد")
    }

    fun confirmHandover(requestId: String, note: String, photoUris: List<String>, asOwner: Boolean) {
        repository.confirmHandover(requestId, note, photoUris, asOwner)
        showToast("صورت‌جلسه تحویل ثبت و تأیید شد")
    }

    fun confirmReturn(requestId: String, note: String, photoUris: List<String>, asOwner: Boolean) {
        repository.confirmReturn(requestId, note, photoUris, asOwner)
        showToast("صورت‌جلسه بازگشت کالا ثبت شد")
    }

    fun requestExtension(requestId: String, extraDays: Int) {
        repository.requestExtension(requestId, extraDays)
        showToast("درخواست تمدید ارسال شد")
    }

    fun addReview(listingId: String, rating: Double, comment: String) {
        if (comment.trim().length < 5) {
            showToast("لطفاً نظر خود را با حداقل ۵ حرف بنویسید")
            return
        }
        repository.addReview(listingId, rating, comment)
        showToast("امتیاز و نظر شما ثبت شد")
    }

    fun promoteListing(listingId: String, kind: String) {
        repository.promoteListing(listingId, kind)
        showToast("ارتقای آگهی اعمال شد (آزمایشی)")
    }

    fun updateListingStatus(listingId: String, status: ListingStatus, reason: String? = null) {
        repository.updateListingStatus(listingId, status, reason)
        showToast("وضعیت آگهی به «${status.labelFa}» تغییر کرد")
    }

    fun deleteListing(listingId: String) {
        repository.deleteListing(listingId)
        showToast("آگهی حذف شد")
    }

    fun markAllNotificationsRead() = repository.markAllNotificationsRead()
    fun markNotificationRead(id: String) = repository.markNotificationRead(id)

    fun submitKyc(nationalCode: String, cardLast4: String): Result<Unit> {
        val res = repository.submitKyc(nationalCode, cardLast4)
        res.onSuccess { showToast("مدارک احراز هویت ثبت شد") }
            .onFailure { showToast(it.message ?: "خطا در ثبت اطلاعات") }
        return res
    }

    fun updateProfile(fullName: String, city: String, smsOptIn: Boolean) {
        repository.updateProfile(fullName, city, smsOptIn)
        showToast("تغییرات پروفایل ذخیره شد")
    }

    fun submitSafetyReport(type: String, targetRef: String, description: String): Result<Unit> {
        val res = repository.submitSafetyReport(type, targetRef, description)
        return res.map {
            showToast("گزارش شما با موفقیت ثبت شد")
        }.onFailure {
            showToast(it.message ?: "ثبت گزارش ناموفق بود")
        }
    }

    fun resolveReport(id: String) {
        repository.resolveReport(id)
        showToast("گزارش بررسی و بسته شد")
    }

    fun updateMonetizationSettings(settings: MonetizationSettings) {
        repository.updateMonetizationSettings(settings)
        showToast("تعرفه‌ها ذخیره شد")
    }

    fun signIn(name: String, phone: String) {
        repository.signInMock(name, phone)
        showToast("خوش آمدید!")
    }

    fun signOut() {
        repository.signOut()
        showToast("از حساب کاربری خارج شدید")
    }
}
