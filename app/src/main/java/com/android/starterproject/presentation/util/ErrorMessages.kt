package com.android.starterproject.presentation.util

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.android.starterproject.R
import com.android.starterproject.domain.result.AppError

/** Maps a domain [AppError] to a localized, user-facing message. */
fun AppError.toMessage(context: Context): String = when (this) {
    AppError.Network -> context.getString(R.string.error_network)
    is AppError.Http -> context.getString(R.string.error_http, code)
    is AppError.Unknown -> context.getString(R.string.error_unknown)
}

/** Composable shorthand for [toMessage]. */
@Composable
fun AppError.message(): String = toMessage(LocalContext.current)
