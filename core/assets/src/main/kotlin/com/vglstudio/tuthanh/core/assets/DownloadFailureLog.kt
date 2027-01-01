package com.vglstudio.tuthanh.core.assets

import com.vglstudio.tuthanh.core.logging.AppLogger
import java.io.IOException

private const val LOG_TAG = "Assets"

/** Logs a failed download as a warning under the tag "Assets", shown as VGL.Assets (ADR-0019). */
internal fun downloadFailureLogger(logger: AppLogger): (AssetPath, IOException) -> Unit =
    { path, error -> logger.warn(LOG_TAG, downloadFailureMessage(path, error), error) }
