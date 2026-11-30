package com.nyp.scaffoldingapp

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.*
import coil.compose.rememberAsyncImagePainter
import com.nyp.scaffoldingapp.data.dataClasses.*

object UserApi {

    private const val ENDPOINT = "https://bg-application-rendell-nepomuceno.bopbee.app"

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

    fun parsePlay(json: JSONObject) = Play(
        id = json.getInt("id"),
        gameId = json.getInt("gameId"),
        datePlayed = json.getLong("datePlayed"),
        durationMinutes = json.getInt("durationMinutes"),
        players = json.getJSONArray("players").let { array ->
            (0 until array.length()).map { array.getString(it) }
        },
        winner = json.getString("winner")
    )

    fun parseMembership(json: JSONObject) = Membership(
        collectionId = json.getInt("collectionId"),
        gameId = json.getInt("gameId"),
        dateAdded = json.getLong("dateAdded")
    )

    fun parseGame(json: JSONObject) = Game(
        id = json.getInt("id"),
        name = json.getString("name"),
        thumbnailUrl = json.getString("thumbnailUrl")
    )
}