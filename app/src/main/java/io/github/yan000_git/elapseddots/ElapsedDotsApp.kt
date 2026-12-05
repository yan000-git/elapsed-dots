// SPDX-License-Identifier: GPL-3.0-only
package io.github.yan000_git.elapseddots

import android.app.Application
import androidx.work.Configuration

/**
 * WorkManager is initialized on demand (its automatic start-up initializer is removed in
 * AndroidManifest.xml), so the app opens faster and background wake-ups stay light.
 */
class ElapsedDotsApp : Application(), Configuration.Provider {
    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().build()
}
