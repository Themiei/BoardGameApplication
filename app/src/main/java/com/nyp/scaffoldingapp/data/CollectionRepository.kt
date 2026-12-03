package com.nyp.scaffoldingapp.data


import com.nyp.scaffoldingapp.data.model.collections.CollectionData
import com.nyp.scaffoldingapp.data.model.collections.GameCollection
import com.nyp.scaffoldingapp.data.model.collections.GameRef
import com.nyp.scaffoldingapp.data.model.collections.Membership
import com.nyp.scaffoldingapp.data.model.collections.PlaySession
import com.nyp.scaffoldingapp.data.model.collections.CollectionType
import com.nyp.scaffoldingapp.data.model.collections.LoadStatus
import com.nyp.scaffoldingapp.data.model.collections.NameError
import com.nyp.scaffoldingapp.data.model.collections.PlayError
import com.nyp.scaffoldingapp.data.model.collections.reasonFor
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

fun CollectionData.gamesIn(collectionId: Int): List<GameRef> {
    val gameIds = memberships.filter{it.collectionId == collectionId}.map{it.gameId}.toSet()
    return games.filter{it.id in gameIds}
}

fun CollectionData.collectionsContaining(gameID : Int) : List<GameCollection>
{
    val listOfCollectionIDs = memberships.filter{it.gameId == gameID}.map{it.collectionId}.toSet()
    return collections.filter{it.id in listOfCollectionIDs}
}
class CollectionRepository(private val loader: suspend (userId: Int) -> CollectionData) {

    private val collectionState = MutableStateFlow(CollectionData())
    val data: StateFlow<CollectionData> = collectionState.asStateFlow()
    private var collectionIDCounter : Int = 0
    private var playSessionIDCounter : Int = 0
    private val loadStatus = MutableStateFlow<LoadStatus>(LoadStatus.Loading)
    val status : StateFlow<LoadStatus> = loadStatus.asStateFlow()
    private var loadedUserId: Int? = null

    companion object
    {
        const val MAX_PLAY_MINUTES = 1440
    }



    fun createCollection(name : String) : NameError? {
        val result = validateCollectionName(name)
        if(result != null)
            return result

        val customCollection = GameCollection(nextCollectionID(), name.trim(), CollectionType.CUSTOM)
        collectionState.update { it.copy(collections = it.collections + customCollection) }
        return null

    }

    fun deleteCollection(id : Int) {
        if(!isBuiltIn(id))
        {
            collectionState.update{current -> current.copy(
                memberships = current.memberships.filterNot{it.collectionId == id},
                collections = current.collections.filterNot{it.id == id})}
        }
        return
    }

    fun addGameToCollection(game: GameRef, collectionID: Int) {
        if (isMember(collectionID, game.id))
            return

        val wishlistId = collectionOfType(CollectionType.WISHLIST)?.id
        val addingToOwned = collectionOfType(CollectionType.OWNED)?.id == collectionID
        val newMembership = Membership(collectionID, game.id, System.currentTimeMillis())

        collectionState.update { current ->
            val games = if (current.games.any { it.id == game.id })
                current.games
            else
                current.games + game
            val memberships = current.memberships.filterNot { addingToOwned && it.collectionId == wishlistId && it.gameId == game.id } + newMembership
            current.copy(games = games, memberships = memberships)
        }
    }

    fun removeGameFromCollection(gameID : Int, collectionID : Int){

        collectionState.update{current -> current.copy(
            memberships = current.memberships.filterNot{it.collectionId == collectionID && it.gameId == gameID})}
    }

    private fun isMember(collectionID : Int, gameID : Int) : Boolean
    {

        val membershipMatch = collectionState.value.memberships.any{it.collectionId == collectionID && it.gameId == gameID}
        return membershipMatch
    }

    private fun collectionOfType(type : CollectionType) : GameCollection?
    {
        val collection = collectionState.value.collections.find{it.type == type}
        return collection
    }

    fun isBuiltIn(collectionID : Int) : Boolean
    {
        val collection = collectionState.value.collections.find{it.id == collectionID}
        return collection != null && (collection.type == CollectionType.WISHLIST || collection.type == CollectionType.OWNED)
    }

    private fun isNameTaken(name : String, id : Int?= null) : Boolean
    {
        val result = name.filterNot{it.isWhitespace()}.lowercase()
        val list = collectionState.value.collections.filterNot{it.id == id}
        val bool = list.any{it -> it.name.filterNot{it.isWhitespace()}.lowercase() == result}
        return bool
    }

    private fun nextCollectionID() : Int
    {
        val counter = collectionIDCounter
        collectionIDCounter += 1
        return counter
    }



    fun findCollection(id : Int) : GameCollection? {
        return collectionState.value.collections.find{it.id == id}
    }

    fun gameCountInCollection(id : Int) : Int {
        return collectionState.value.gamesIn(id).count()
    }

    fun renameCollection(id: Int, name : String) : Boolean {
        if(isBuiltIn(id))
            return false
        if(validateCollectionName(name, id) != null)
            return false
        val index = collectionState.value.collections.indexOfFirst{it.id == id}
        if(index != -1)
        {
            collectionState.update{it.copy(collections = it.collections.map {c ->
                if(c.id == id)
                c.copy(name = name.trim())
            else
                c})}
            return true
        }
        return false
    }

    fun validateCollectionName(name : String, id : Int?= null) : NameError? {
        val trim = name.trim()

        if(trim.isBlank())
            return NameError.BLANK

        if(isNameTaken(trim, id))
            return NameError.TAKEN

        return null
    }


    private fun nextPlaySessionID() : Int
    {
        val counter = playSessionIDCounter
        playSessionIDCounter += 1
        return counter
    }

    fun validatePlayers(players : List<String>) : PlayError?
    {
        val cleanPlayers = cleanNames(players)
        if(cleanPlayers.isEmpty())
            return PlayError.NO_PLAYERS

        if(cleanPlayers.any{it.isEmpty()})
            return PlayError.BLANK_NAME

        if(cleanPlayers.map{it.lowercase()}.distinct().size != cleanPlayers.size)
            return PlayError.DUPLICATE_NAME

        return null
    }

    fun validateWinner(winner : String?, players : List<String>) : PlayError?
    {
        val cleanWinner = cleanWinner(winner) ?: return null
        if(cleanNames(players).none{it.equals(cleanWinner, ignoreCase = true)})
            return PlayError.WINNER_NOT_A_PLAYER
        return null
    }

    fun validateDuration(durationMinutes : Int) : PlayError?
    {
        if(durationMinutes <= 0)
            return PlayError.DURATION_TOO_SHORT
        if(durationMinutes > MAX_PLAY_MINUTES)
            return PlayError.DURATION_TOO_LONG
        return null
    }

    fun validateDate(datePlayed : Long) : PlayError?
    {
        if(datePlayed > System.currentTimeMillis())
            return PlayError.DATE_IN_FUTURE
        return null
    }

    fun logPlay(gameId : Int, datePlayed : Long, durationMinutes : Int, players : List<String>, winner : String? = null) : PlayError?
    {
        if(collectionState.value.games.none{it.id == gameId})
            return PlayError.GAME_NOT_FOUND

        val error = validatePlayers(players)
            ?: validateWinner(winner, players)
            ?: validateDuration(durationMinutes)
            ?: validateDate(datePlayed)

        if(error != null)
            return error

        val cleanPlayers = cleanNames(players)
        val storedWinner = cleanWinner(winner)?.let {typed ->
            cleanPlayers.first {it.equals(typed, ignoreCase = true) }
        }
        val play = PlaySession(nextPlaySessionID(), gameId, datePlayed, durationMinutes, cleanPlayers, storedWinner)
        collectionState.update{it.copy(playSessions = it.playSessions + play)}
        return null
    }

    fun playsFor(gameId : Int) : List<PlaySession>
    {
        return collectionState.value.playSessions.filter{it.gameId == gameId}.sortedByDescending { it.datePlayed }
    }

    fun deletePlay(playId : Int) : Boolean
    {
        val playValid = collectionState.value.playSessions.any{it.id == playId}
        collectionState.update{it.copy(playSessions = it.playSessions.filterNot{it.id == playId})}
        return playValid
    }

    private fun cleanNames(players : List<String>) : List<String>
    {
        return players.map {it.trim()}
    }

    private fun cleanWinner(winner : String?) : String?
    {
        return winner?.trim()?.takeIf{it.isNotEmpty()}
    }

    suspend fun load(userId : Int)
    {
        if (loadStatus.value == LoadStatus.Ready && loadedUserId == userId)
            return



        loadStatus.value = LoadStatus.Loading

        try{
            val loaded = loader(userId)

            collectionIDCounter = (loaded.collections.maxOfOrNull { it.id } ?: -1) + 1
            playSessionIDCounter = (loaded.playSessions.maxOfOrNull { it.id } ?: -1) + 1

            val missingBuiltIns = buildList {
                if (loaded.collections.none { it.type == CollectionType.OWNED })
                    add(GameCollection(nextCollectionID(), "Owned", CollectionType.OWNED))
                if (loaded.collections.none { it.type == CollectionType.WISHLIST })
                    add(GameCollection(nextCollectionID(), "Wishlist", CollectionType.WISHLIST))
            }

            collectionState.value = loaded.copy(collections = loaded.collections + missingBuiltIns)

            loadedUserId = userId
            loadStatus.value = LoadStatus.Ready

            loadStatus.value = LoadStatus.Ready
        } catch (e : CancellationException)
        {

            throw e

        } catch (e : Exception)
        {

            loadStatus.value = LoadStatus.Failed(reasonFor(e))

        }


    }



}

