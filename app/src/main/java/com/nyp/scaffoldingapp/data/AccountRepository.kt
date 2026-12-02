package com.nyp.scaffoldingapp.data

import androidx.room.util.copy
import com.nyp.scaffoldingapp.data.model.accounts.Account
import com.nyp.scaffoldingapp.data.model.accounts.DisplayNameError
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import com.nyp.scaffoldingapp.data.model.collections.CollectionData
import com.nyp.scaffoldingapp.data.model.collections.LoadStatus
import com.nyp.scaffoldingapp.data.model.collections.reasonFor
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlin.coroutines.cancellation.CancellationException

class AccountRepository(private val loader: suspend (userId: Int) -> List<Account>){

    private val accounts = MutableStateFlow<List<Account>>(emptyList())
    private val selectedId = MutableStateFlow<Int?>(null)
    private val status = MutableStateFlow<LoadStatus>(LoadStatus.Loading)

    fun selectId(id : Int){
        selectedId.update{id}
    }

    fun signOut(){
        selectedId.update{null}
    }

    fun validateNameDisplay(name : String) : DisplayNameError? {

        if(name.isBlank())
            return DisplayNameError.BLANK

        if(name.length == 1)
            return DisplayNameError.TOO_SHORT

        if(name.length > 20)
            return DisplayNameError.TOO_LONG

        val regex = Regex("^[a-zA-Z0-9_]+$")

        if(!name.matches(regex))
            return DisplayNameError.INVALID_CHARACTERS

        return null
    }

    fun renameAccount(id : Int, name : String) : DisplayNameError? {
        val trim = name.trim()
        val error = validateNameDisplay(trim)
        if(error != null)
            return error

        val account = accounts.value.find{it.id == selectedId.value}
        accounts.update { list -> list.map {
            if (it.id == id)
                it.copy(displayName = trim)
            else
                it }
        }
        return null
    }

    fun setTheme(id : Int, theme : ThemeSetting){
        accounts.update{list -> list.map {
            if(it.id == id)
                it.copy(theme = theme)
            else
                it }
        }
    }

    suspend fun load(userId : Int){
        if(status.value == LoadStatus.Ready)
            return

        status.value = LoadStatus.Loading

        try {
            val loaded = loader(userId)
            accounts.value = loaded
            status.value = LoadStatus.Ready

        } catch (e : CancellationException) {

            throw e

        } catch (e : Exception){

            status.value = LoadStatus.Failed(reasonFor(e))
        }

    }

}