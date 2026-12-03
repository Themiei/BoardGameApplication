package com.nyp.scaffoldingapp

import android.util.Log
import com.nyp.scaffoldingapp.UserApi.parse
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
import org.json.JSONArray
import org.json.JSONException

object UserApi {

    private const val ENDPOINT =
        "https://v8xafi.mockapi.dog/"

    private const val TIMEOUT_MS = 10_000

    suspend fun <T> fetchData(
        category: String,
        itemId: Int,
        subCategory: String,
        parser: (JSONObject) -> T
    ): List<T> = withContext(Dispatchers.IO) {

        val connection =
            (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }

        try {
            val body = connection.inputStream.bufferedReader().use {
                it.readText()
            }

            parse(body, category, itemId, subCategory, parser)

        } finally {
            connection.disconnect()
        }
    }

    private fun <T> parse(
        body: String,
        category: String,
        itemId: Int,
        subCategory: String,
        parser: (JSONObject) -> T
    ): List<T> {

        val json = JSONObject(body)
        val items = json.getJSONArray(category)

        var selectedUser: JSONObject? = null

        for (i in 0 until items.length()) {
            val item = items.getJSONObject(i)

            if (item.getInt("id") == itemId) {
                selectedUser = item
                break
            }
        }

        val dataArray = selectedUser
            ?.getJSONArray(subCategory)
            ?: throw Exception("Item not found")

        val result = mutableListOf<T>()

        for (i in 0 until dataArray.length()) {
            result.add(parser(dataArray.getJSONObject(i)))
        }

        return result
    }


    suspend fun loadCollectionData(userId: Int): CollectionData = withContext(Dispatchers.IO) {

        val connection =
            (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }

        try {
            val body = connection.inputStream.bufferedReader().use {
                it.readText()
            }

            val root = JSONObject(body)
            val users = root.getJSONArray("users")
            val user = (0 until users.length()).map { users.getJSONObject(it) }
                .firstOrNull { it.getInt("id") == userId }
                ?: throw JSONException("No user with id $userId")

            parseCollectionData(user, root.getJSONArray("gameListings"))

        } finally {
            connection.disconnect()
        }

    }

    suspend fun loadAccounts() : List<Account> = withContext(Dispatchers.IO){
        val connection =
            (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
            }

        try {
            val body = connection.inputStream.bufferedReader().use {
                it.readText()
            }
            val json = JSONObject(body)
            val users = json.getJSONArray("users").let {array ->
                (0 until array.length()).map {
                    parseAccount(array.getJSONObject(it))
                }
            }

            return@withContext users
        } finally {
            connection.disconnect()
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
