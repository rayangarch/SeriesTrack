package com.example.seriestrack.ui.util

import androidx.annotation.StringRes
import com.example.seriestrack.R
import com.example.seriestrack.data.repository.ShowNotFoundException
import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException

/** Traduit une erreur technique en message compréhensible (ressource strings.xml). */
@StringRes
fun Throwable.toMessageRes(): Int = when (this) {
    is ShowNotFoundException -> R.string.error_not_found
    is UnknownHostException, is ConnectException -> R.string.error_no_connection
    is SocketTimeoutException -> R.string.error_timeout
    is IOException -> R.string.error_network
    is HttpException -> R.string.error_server
    is JsonParseException -> R.string.error_data
    else -> R.string.error_unknown
}
