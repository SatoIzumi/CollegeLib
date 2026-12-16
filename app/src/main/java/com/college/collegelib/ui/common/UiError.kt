package com.college.collegelib.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.college.collegelib.R
import retrofit2.HttpException
import java.io.IOException

enum class ErrorKind { NETWORK, SERVER, EMPTY_RESPONSE, GENERIC }

data class UiError(val kind: ErrorKind, val code: Int? = null)

fun Throwable.toUiError(): UiError = when (this) {
    is IOException -> UiError(ErrorKind.NETWORK)
    is HttpException -> UiError(ErrorKind.SERVER, code())
    is IllegalStateException -> UiError(ErrorKind.EMPTY_RESPONSE)
    else -> UiError(ErrorKind.GENERIC)
}

@Composable
fun UiError.asText(): String = when (kind) {
    ErrorKind.NETWORK -> stringResource(R.string.error_network)
    ErrorKind.SERVER -> stringResource(R.string.error_server_fmt, code ?: 0)
    ErrorKind.EMPTY_RESPONSE -> stringResource(R.string.error_empty_response)
    ErrorKind.GENERIC -> stringResource(R.string.error_generic)
}