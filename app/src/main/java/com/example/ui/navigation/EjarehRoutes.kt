package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
sealed interface EjarehRoute {
    @Serializable data object Home : EjarehRoute
    @Serializable data object Search : EjarehRoute
    @Serializable data object Wizard : EjarehRoute
    @Serializable data object Messages : EjarehRoute
    @Serializable data object Dashboard : EjarehRoute
    @Serializable data class ListingDetail(val listingId: String) : EjarehRoute
    @Serializable data class Guides(val slug: String? = null) : EjarehRoute
    @Serializable data object Safety : EjarehRoute
    @Serializable data class Legal(val section: String) : EjarehRoute // terms | privacy | contact
    @Serializable data object Admin : EjarehRoute
}
