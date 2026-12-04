package com.nyp.scaffoldingapp

import android.util.Log
import com.nyp.scaffoldingapp.data.model.accounts.Account
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import com.nyp.scaffoldingapp.data.model.collections.CollectionData
import com.nyp.scaffoldingapp.data.model.collections.CollectionType
import com.nyp.scaffoldingapp.data.model.collections.GameCollection
import com.nyp.scaffoldingapp.data.model.collections.GameRef
import com.nyp.scaffoldingapp.data.model.collections.Membership
import com.nyp.scaffoldingapp.data.model.collections.PlaySession
import com.nyp.scaffoldingapp.data.model.market.*
import com.nyp.scaffoldingapp.data.model.overview.*
import org.json.JSONArray
import org.json.JSONException

object UserApi {

    private const val ENDPOINT = "https://v8xafi.mockapi.dog/"
    private const val TIMEOUT_MS = 10_000

    // Downloads the whole JSON document
    private suspend fun fetchRoot(): JSONObject = withContext(Dispatchers.IO) {
        val connection =
            (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }

        try {
            JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
        } finally {
            connection.disconnect()
        }
    }

    suspend fun loadCollectionData(userId: Int): CollectionData {
        val root = fetchRoot()
        val users = root.getJSONArray("users")
        val user = (0 until users.length())
            .map { users.getJSONObject(it) }
            .firstOrNull { it.getInt("id") == userId }
            ?: throw JSONException("No user with id $userId")

        return parseCollectionData(user, root.getJSONArray("gameListings"))
    }

    suspend fun loadAccounts(): List<Account> {
        val users = fetchRoot().getJSONArray("users")
        return (0 until users.length()).map { parseAccount(users.getJSONObject(it)) }
    }

    suspend fun loadMarketData(): List<MarketListing> {
        val listings = fetchRoot().getJSONArray("marketListings")
        return (0 until listings.length()).map {
            parseMarketListing(listings.getJSONObject(it))
        }
    }

    suspend fun loadGameList(): List<GameListing> {
        val listings = fetchRoot().getJSONArray("gameListings")
        return (0 until listings.length()).map {
            parseGameListing(listings.getJSONObject(it))
        }
    }
}

// Parse CollectionData
fun parseCollectionData(user: JSONObject, listings: JSONArray): CollectionData{

    val wanted = user.getJSONArray("gameIDs").let { a -> (0 until a.length()).map { a.getInt(it) }.toSet() }

    val games = (0 until listings.length())
        .map { listings.getJSONObject(it) }
        .filter { it.getInt("id") in wanted }
        .map { parseGame(it) }

    return CollectionData(

        collections = user.getJSONArray("collections").let { array ->
            (0 until array.length()).map {
                parseGameCollection(array.getJSONObject(it))
            }
        },

        games = games,

        memberships = user.getJSONArray("memberships").let { array ->
            (0 until array.length()).map {
                parseMembership(array.getJSONObject(it))
            }
        },

        playSessions = user.getJSONArray("plays").let { array ->
            (0 until array.length()).map {
                parsePlay(array.getJSONObject(it))
            }
        }
    )
}

// Parse GameCollection
fun parseGameCollection(json: JSONObject) = GameCollection(
    id = json.getInt("id"),
    name = json.getString("name"),
    type = CollectionType.valueOf(json.getString("type"))
)

// Parse PlaySession
fun parsePlay(json: JSONObject) = PlaySession(
    id = json.getInt("id"),
    gameId = json.getInt("gameId"),
    datePlayed = json.getLong("datePlayed"),
    durationMinutes = json.getInt("durationMinutes"),
    players = json.getJSONArray("players").let { array ->
        (0 until array.length()).map {
            array.getString(it)
        }
    },
    winner = if (json.isNull("winner")) null else json.getString("winner")
)

// Parse Membership
fun parseMembership(json: JSONObject) = Membership(
    collectionId = json.getInt("collectionId"),
    gameId = json.getInt("gameId"),
    dateAdded = json.getLong("dateAdded")
)


// Parse Game
fun parseGame(listing: JSONObject): GameRef {
    val info = listing.getJSONArray("baseInformation").getJSONObject(0)

    return GameRef(
        id = listing.getInt("id"),
        name = info.getString("name"),
        thumbnailURL = info.getString("thumbnailUrl")
    )
}

fun parseAccount(user: JSONObject): Account {
    val data = user.getJSONArray("userData").getJSONObject(0)
    return Account(
        id = user.getInt("id"),
        displayName = data.getString("displayName"),
        theme = ThemeSetting.valueOf(data.optString("theme", "SYSTEM").uppercase())
    )
}

fun parseMarketListing(json: JSONObject) = MarketListing(
    id = json.getInt("id"),
    baseListingInfo = json.getJSONArray("baseListingInfo").let { array ->
        (0 until array.length()).map {
            parseBaseListingInfo(array.getJSONObject(it))
        }
    },
    detailedListingInfo = json.getJSONArray("detailedListingInfo").let { array ->
        (0 until array.length()).map {
            parseDetailedListingInfo(array.getJSONObject(it))
        }
    }
)

fun parseBaseListingInfo(json: JSONObject) = BaseListingInfo(
    status = ListingStatus.valueOf(json.getString("status").uppercase()),
    displayTitle = json.getString("displayTitle"),
    price = json.getDouble("price"),
    condition = Condition.valueOf(
        json.getString("condition").uppercase().replace(" ", "_").replace("-", "_")
    ),
    seller = json.getString("seller"),
    thumbnailUrl = json.getString("thumbnailUrl")
)

fun parseDetailedListingInfo(json: JSONObject) = DetailedListingInfo(
    description = json.getString("description"),
    meetupLocation = json.getString("meetupLocation"),
    payment = Payment.valueOf(json.getString("payment").uppercase()),
    dateAdded = json.getLong("dateAdded")
)

fun parseGameListing(json: JSONObject) = GameListing(
    id = json.getInt("id"),
    baseInformation = json.getJSONArray("baseInformation").let { array ->
        (0 until array.length()).map {
            parseBaseInformation(array.getJSONObject(it))
        }
    },
    detailedInformation = json.getJSONArray("detailedInformation").let { array ->
        (0 until array.length()).map {
            parseDetailedInformation(array.getJSONObject(it))
        }
    }
)

fun parseBaseInformation(json: JSONObject) = BaseInformation(
    name = json.getString("name"),
    thumbnailUrl = json.getString("thumbnailUrl")
)

fun parseDetailedInformation(json: JSONObject) = DetailedInformation(
    creator = json.getString("creator"),
    artist = json.getString("artist"),
    publisher = json.getString("publisher"),
    type = GameType.valueOf(json.getString("type").uppercase()),
    categories = json.getJSONArray("categories").let { array ->
        (0 until array.length()).map { array.getString(it) }
    },
    players = json.getString("players"),
    playingTime = json.getString("playingTime"),
    age = json.getInt("age"),
    weight = json.getDouble("weight"),
    subtitle = json.getString("subtitle"),
    description = json.getString("description"),
    retailPrice = json.getDouble("retailPrice"),
    rating = json.getDouble("rating"),
    reviewCount = json.getInt("reviewCount"),
    trendingRank = json.getInt("trendingRank")
)
