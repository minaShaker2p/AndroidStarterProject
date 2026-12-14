package com.android.starterproject.presentation.util

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.android.starterproject.R
import com.android.starterproject.domain.result.AppError

/** Maps a domain [AppError] to a localized, user-facing message. */
@Composable
fun AppError.message(): String = when (this) {
    AppError.Network -> stringResource(R.string.error_network)
    is AppError.Http -> stringResource(R.string.error_http, code)
    is AppError.Unknown -> stringResource(R.string.error_unknown)
}
