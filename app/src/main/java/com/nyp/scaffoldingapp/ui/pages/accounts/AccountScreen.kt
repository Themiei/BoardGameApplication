package com.nyp.scaffoldingapp.ui.pages.accounts

import androidx.compose.foundation.background
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.nyp.scaffoldingapp.data.AccountRepository
import com.nyp.scaffoldingapp.data.model.accounts.Account
import com.nyp.scaffoldingapp.data.model.accounts.DisplayNameError
import com.nyp.scaffoldingapp.data.model.accounts.ThemeSetting
import com.nyp.scaffoldingapp.data.model.collections.LoadStatus
import com.nyp.scaffoldingapp.ui.components.LoadError
import com.nyp.scaffoldingapp.ui.components.LoadingSkeleton
import com.nyp.scaffoldingapp.ui.components.loadErrorMessage
import com.nyp.scaffoldingapp.ui.theme.ScaffoldingTheme

@Composable
fun AccountScreen(modifier: Modifier = Modifier) {
    val viewModel : AccountViewModel = viewModel(factory = AccountViewModel.Factory)
    val status by viewModel.status.collectAsState()
    val profile by viewModel.profile.collectAsState()
    val accounts by viewModel.accounts.collectAsState()
    val dialog by viewModel.dialog.collectAsState()

    if(dialog.isOpen)
        EditNameDialog(
            state = dialog,
            onTextChange = viewModel::onNameChanged,
            onConfirm = viewModel::confirmName,
            onDismiss = viewModel::dismissEditName
        )

    when(val current = status){
        is LoadStatus.Loading ->
        LoadingSkeleton()
        is LoadStatus.Failed ->
            LoadError(loadErrorMessage(current.reason), onRetry = viewModel::retry)
        is LoadStatus.Ready -> {
            val current = profile
            if (current == null) ProfilePicker(accounts,
                onSelect = viewModel::selectAccount)
            else ProfileView(current,
                onEditName = viewModel::openEditName,
                onThemeChange = viewModel::setTheme,
                onSwitch = viewModel::switchProfile)
        }
    }


}

//Screen to pick profile
@Composable
fun ProfilePicker(accounts: List<Account>, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    if (accounts.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No profiles found")
        }
        return
    }
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Choose a profile", style = MaterialTheme.typography.headlineSmall)
            Text("Pick who's using the app",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        items(accounts, key = { it.id }) { account ->
            ProfileRow(account, onClick = { onSelect(account.id) })
        }
    }
}

//Row to display 1 profile
@Composable
private fun ProfileRow(account: Account, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(account.displayName, style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}



@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun ProfileView(account : Account,
                onEditName : () -> Unit,
                onThemeChange : (ThemeSetting) -> Unit,
                onSwitch : () -> Unit,
                modifier: Modifier = Modifier){

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(account.displayName, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.weight(1f))
            TextButton(onClick = onEditName) { Text("Edit") }
        }


        Column {
            Text("Theme", style = MaterialTheme.typography.titleMedium)
            ThemeSetting.entries.forEach { theme ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onThemeChange(theme) }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = account.theme == theme, onClick = { onThemeChange(theme) })
                    Text(themeLabel(theme))
                }
            }
        }

        OutlinedButton(onClick = onSwitch, modifier = Modifier.fillMaxWidth()) {
            Text("Switch profile")
        }
    }
}

//popup dialog to edit name
@Composable
fun EditNameDialog(state : EditDialogState,
                   onTextChange: (String) -> Unit,
                   onConfirm : () -> Unit,
                   onDismiss : () -> Unit){

    val confirm = state.text.isNotBlank() && state.error == null

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {Text("Edit Name Display") },
        text = {
            OutlinedTextField(
                value = state.text,
                onValueChange = onTextChange,
                label = {Text("Name")},
                singleLine = true,
                isError = state.error != null,
                supportingText = {
                    if(state.error != null){
                        Text(displayNameErrorMessage(state.error))
                    }
                }
            )

        },

        confirmButton = {
            TextButton(
                onClick = onConfirm,
                enabled = confirm
            ){
                Text("Rename")

            }
        },

        dismissButton = {
            TextButton(onClick = onDismiss){
                Text("Cancel")
            }
        }
    )
}


private fun themeLabel(theme: ThemeSetting): String = when (theme) {
    ThemeSetting.SYSTEM -> "Follow system"
    ThemeSetting.LIGHT  -> "Light"
    ThemeSetting.DARK   -> "Dark"
}

@Preview(showBackground = true)
@Composable
private fun ProfilePickerPreview() {
    ScaffoldingTheme(darkTheme = false, dynamicColor = false) {
        ProfilePicker(
            accounts = emptyList(),
            onSelect = {}
        )
    }
}

private fun displayNameErrorMessage(error: DisplayNameError): String = when (error) {
    DisplayNameError.BLANK              -> "Name cannot be empty"
    DisplayNameError.TOO_SHORT          -> "At least ${AccountRepository.MIN_NAME_LENGTH} characters"
    DisplayNameError.TOO_LONG           -> "At most ${AccountRepository.MAX_NAME_LENGTH} characters"
    DisplayNameError.INVALID_CHARACTERS -> "Invalid characters in name"
}