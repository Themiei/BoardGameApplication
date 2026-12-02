package com.nyp.scaffoldingapp.data.model.collections

import org.json.JSONException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

sealed interface LoadStatus {
    object Loading : LoadStatus
    object Ready : LoadStatus
    data class Failed(val reason : ErrorStatus) : LoadStatus

}

enum class ErrorStatus{
    NO_CONNECTION,
    TIMEOUT,
    SERVER,
    BAD_DATA,
    UNKNOWN
}

fun reasonFor(e: Exception): ErrorStatus = when (e) {
    is UnknownHostException, is ConnectException -> ErrorStatus.NO_CONNECTION
    is SocketTimeoutException -> ErrorStatus.TIMEOUT
    is JSONException -> ErrorStatus.BAD_DATA
    is IOException -> ErrorStatus.SERVER
    else -> ErrorStatus.UNKNOWN
}