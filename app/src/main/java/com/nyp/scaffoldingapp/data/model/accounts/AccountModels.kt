package com.nyp.scaffoldingapp.data.model.accounts

data class Account(
    val id : Int,
    val displayName : String,
    val theme : ThemeSetting,
)

enum class ThemeSetting{
    SYSTEM,
    LIGHT,
    DARK
}

enum class DisplayNameError {
    BLANK,
    TOO_SHORT,
    TOO_LONG,
    INVALID_CHARACTERS
}