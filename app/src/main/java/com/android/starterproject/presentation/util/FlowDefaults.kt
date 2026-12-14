package com.android.starterproject.presentation.util

/**
 * How long a ViewModel's UI state flow stays active after its last collector leaves. Long enough
 * to survive a configuration change, short enough to stop work when the app is in the background.
 * Use with `SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS)`.
 */
const val STOP_TIMEOUT_MILLIS = 5_000L
