package com.nyp.scaffoldingapp.data.model.collections


data class GameCollection(
    val id : Int,
    val name : String,
    val type : CollectionType)

data class GameRef(val id : Int,
                   val name : String,
                   val thumbnailURL : String)

data class Membership(val collectionId : Int,
                      val gameId : Int,
                      val dateAdded : Long)

data class CollectionData(val collections : List<GameCollection> = emptyList(),
                          val games : List<GameRef> = emptyList(),
                          val memberships : List<Membership> = emptyList(),
                          val playSessions : List<PlaySession> = emptyList())
data class PlaySession(
    val id : Int,
    val gameId : Int,
    val datePlayed : Long,
    val durationMinutes : Int,
    val players : List<String>,
    val winner : String?
)
enum class CollectionType{
    OWNED,
    WISHLIST,
    CUSTOM
}

enum class PlayError{
    GAME_NOT_FOUND,
    NO_PLAYERS,
    BLANK_NAME,
    DUPLICATE_NAME,
    WINNER_NOT_A_PLAYER,
    DURATION_TOO_SHORT,
    DURATION_TOO_LONG,
    DATE_IN_FUTURE
}

enum class NameError{
    BLANK,
    TAKEN
}