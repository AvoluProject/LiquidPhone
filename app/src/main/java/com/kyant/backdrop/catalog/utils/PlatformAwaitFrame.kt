package com.kyant.backdrop.catalog.utils

import kotlinx.coroutines.android.awaitFrame as awaitAndroidFrame

/**
 * Android-only counterpart of the upstream KMP expect/actual awaitFrame bridge.
 * The imported upstream DampedDragAnimation.kt remains byte-for-byte unchanged.
 */
internal suspend fun awaitFrame() {
    awaitAndroidFrame()
}
