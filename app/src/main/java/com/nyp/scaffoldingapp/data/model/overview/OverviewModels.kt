package com.nyp.scaffoldingapp.data.model.overview

data class GameListing(
    val id: Int,
    val baseInformation: List<BaseInformation>,
    val detailedInformation: List<DetailedInformation>
)

data class BaseInformation(
    val name: String,
    val thumbnailUrl: String
)

data class DetailedInformation(
    val creator: String,
    val artist: String,
    val publisher: String,
    val players: String,
    val playingTime: String,
    val age: Int,
    val weight: Double,
    val subtitle: String,
    val description: String,
    val retailPrice: Double,
)