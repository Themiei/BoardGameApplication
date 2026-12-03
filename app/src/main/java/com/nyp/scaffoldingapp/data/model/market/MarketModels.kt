package com.nyp.scaffoldingapp.data.model.market

data class MarketListing(
    val id: Int,
    val baseListingInfo: List<BaseListingInfo>,
    val detailedListingInfo: List<DetailedListingInfo>
)

data class BaseListingInfo(
    val status: ListingStatus,
    val displayTitle: String,
    val price: Double,
    val condition: String,
    val seller: String,
    val thumbnailUrl: String
)

data class DetailedListingInfo(
    val description: String,
    val meetupLocation: String,
)

enum class ListingStatus {
    SOLD,
    UNSOLD
}