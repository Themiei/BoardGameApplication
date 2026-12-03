package com.nyp.scaffoldingapp.ui.pages.accounts

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.nyp.scaffoldingapp.BoardGameApp
import com.nyp.scaffoldingapp.data.AccountRepository
import com.nyp.scaffoldingapp.data.model.accounts.Account
import com.nyp.scaffoldingapp.data.model.accounts.DisplayNameError
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import com.nyp.scaffoldingapp.data.model.collections.LoadStatus
import com.nyp.scaffoldingapp.data.model.collections.NameError
import com.nyp.scaffoldingapp.ui.pages.collections.NameDialogState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AccountViewModel private constructor(private val repo : AccountRepository) : ViewModel() {


    val status: StateFlow<LoadStatus> = repo.status

    private val _dialog = MutableStateFlow(EditDialogState())
    val dialog : StateFlow<EditDialogState> = _dialog.asStateFlow()

    fun retry() {
        viewModelScope.launch {
            repo.load()
        }
    }

    val profile: StateFlow<Account?> =
        combine(repo.accounts, repo.selectedId) { accounts, id ->
            accounts.find { it.id == id }
        }.stateIn(viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            null)

    val accounts : StateFlow<List<Account>> = repo.accounts

    init {
        viewModelScope.launch {
            repo.load()
        }
    }

    fun openEditName() {
        val account = profile.value ?: return
        _dialog.value = EditDialogState(isOpen = true, text = account.displayName)
    }

    fun onNameChanged(text : String){
        _dialog.update {
                current -> current.copy(
            text = text, error = repo.validateNameDisplay(text)
        ) }
    }

    fun confirmName() {
        val account = profile.value ?: return
        val error = repo.renameAccount(account.id, _dialog.value.text)
        if (error == null) dismissEditName()
        else _dialog.update { it.copy(error = error) }
    }

    fun dismissEditName(){
        _dialog.update{EditDialogState()}
    }

    fun selectAccount(id : Int){
        repo.selectId(id)
    }

    fun switchProfile(){
        repo.signOut()
    }

    fun setTheme(theme : ThemeSetting){
        val account = profile.value ?: return
        repo.setTheme(account.id, theme)
    }

    companion object {
        val Factory : ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as BoardGameApp
                AccountViewModel(app.accountRepository)
            }
        }
    }
}

data class EditDialogState(val isOpen : Boolean = false,
                           val text: String = "",
                           val error : DisplayNameError? = null)