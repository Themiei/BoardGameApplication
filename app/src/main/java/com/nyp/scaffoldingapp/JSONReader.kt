package com.nyp.scaffoldingapp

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

object UserApi {

    private const val ENDPOINT =
        "https://bg-application-rendell-nepomuceno.bopbee.app"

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

    // Parse CollectionData
    fun parseCollectionData(json: JSONObject) = CollectionData(

        collection = json.getJSONArray("collection").let { array ->
            (0 until array.length()).map {
                parseGameCollection(array.getJSONObject(it))
            }
        },

        games = json.getJSONArray("games").let { array ->
            (0 until array.length()).map {
                parseGame(array.getJSONObject(it))
            }
        },

        membership = json.getJSONArray("membership").let { array ->
            (0 until array.length()).map {
                parseMembership(array.getJSONObject(it))
            }
        },

        playSessions = json.getJSONArray("playSessions").let { array ->
            (0 until array.length()).map {
                parsePlay(array.getJSONObject(it))
            }
        }
    )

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
        winner = json.getString("winner")
    )

    // Parse Membership
    fun parseMembership(json: JSONObject) = Membership(
        collectionID = json.getInt("collectionID"),
        gameID = json.getInt("gameID"),
        dateAdded = json.getLong("dateAdded")
    )

    // Parse Game
    fun parseGame(json: JSONObject) = GameRef(
        id = json.getInt("id"),
        name = json.getString("name"),
        thumbNailURL = json.getString("thumbNailURL")
    )
}