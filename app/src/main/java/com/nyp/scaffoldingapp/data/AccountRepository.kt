package com.nyp.scaffoldingapp.data


import com.nyp.scaffoldingapp.data.model.accounts.Account
import com.nyp.scaffoldingapp.data.model.accounts.DisplayNameError
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import com.nyp.scaffoldingapp.data.model.collections.LoadStatus
import com.nyp.scaffoldingapp.data.model.collections.reasonFor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlin.coroutines.cancellation.CancellationException

class AccountRepository(private val loader: suspend () -> List<Account>){

    private val _accounts = MutableStateFlow<List<Account>>(emptyList())
    val accounts : StateFlow<List<Account>> = _accounts.asStateFlow()
    private val _selectedId = MutableStateFlow<Int?>(null)
    val selectedId : StateFlow<Int?> = _selectedId.asStateFlow()
    private val _status = MutableStateFlow<LoadStatus>(LoadStatus.Loading)
    val status : StateFlow<LoadStatus> = _status.asStateFlow()

    val currentTheme: Flow<ThemeSetting> =
        combine(_accounts, _selectedId) { accounts, id ->
            accounts.find { it.id == id }?.theme ?: ThemeSetting.SYSTEM
        }

    companion object {
        const val MIN_NAME_LENGTH = 2
        const val MAX_NAME_LENGTH = 20
    }

    fun selectId(id : Int){
        _selectedId.update{id}
    }

    fun signOut(){
        _selectedId.update{null}
    }

    fun validateNameDisplay(name : String) : DisplayNameError? {
        val trim = name.trim()

        if(trim.isBlank())
            return DisplayNameError.BLANK

        if(trim.length < MIN_NAME_LENGTH)
            return DisplayNameError.TOO_SHORT

        if(trim.length > MAX_NAME_LENGTH)
            return DisplayNameError.TOO_LONG

        val regex = Regex("^[a-zA-Z0-9_]+$")

        if(!trim.matches(regex))
            return DisplayNameError.INVALID_CHARACTERS

        return null
    }

    fun renameAccount(id : Int, name : String) : DisplayNameError? {
        val trim = name.trim()
        val error = validateNameDisplay(trim)
        if(error != null)
            return error


        _accounts.update { list -> list.map {
            if (it.id == id)
                it.copy(displayName = trim)
            else
                it }
        }
        return null
    }

    fun setTheme(id : Int, theme : ThemeSetting){
        _accounts.update{list -> list.map {
            if(it.id == id)
                it.copy(theme = theme)
            else
                it }
        }
    }

    suspend fun load(){
        if(status.value == LoadStatus.Ready)
            return

        _status.value = LoadStatus.Loading

        try {
            val loaded = loader()
            _accounts.value = loaded
            if (_selectedId.value == null)
                _selectedId.value = loaded.firstOrNull()?.id
            _status.value = LoadStatus.Ready

        } catch (e : CancellationException) {

            throw e

        } catch (e : Exception){

            _status.value = LoadStatus.Failed(reasonFor(e))
        }

    }

}