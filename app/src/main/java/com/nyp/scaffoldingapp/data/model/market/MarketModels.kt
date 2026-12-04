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
    val condition: Condition,
    val seller: String,
    val thumbnailUrl: String
)

data class DetailedListingInfo(
    val description: String,
    val meetupLocation: String,
    val payment: Payment,
    val dateAdded: Long // epoch milliseconds
)

enum class ListingStatus {
    SOLD,
    UNSOLD
}

enum class Payment {
    CASH,
    ONLINE,
    BOTH
}

enum class Condition {
    NEW,
    LIKE_NEW,
    VERY_GOOD,
    GOOD,
    ACCEPTABLE
}