package com.michaldrabik.ui_base.utilities

import android.content.Context
import android.os.Build
import com.michaldrabik.repository.settings.SettingsRepository
import com.michaldrabik.ui_base.R
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

/**
 * Applies the dynamic colours and AMOLED theme overlays to any [Context]'s theme.
 *
 * Activities call this in onCreate. Any context that builds its own theme from
 * @style/AppTheme - notably the ContextThemeWrapper behind every bottom sheet -
 * must call it too: applying AppTheme forces the static accent back over the
 * runtime overlays, which would leave those screens on the brand red.
 */
object ThemeOverlays {

  @EntryPoint
  @InstallIn(SingletonComponent::class)
  interface SettingsEntryPoint {
    fun settingsRepository(): SettingsRepository
  }

  fun apply(context: Context) {
    val settings = EntryPointAccessors
      .fromApplication(context.applicationContext, SettingsEntryPoint::class.java)
      .settingsRepository()

    if (settings.isDynamicColors && Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
      context.theme.applyStyle(R.style.ThemeOverlay_Scrobly_MaterialYou, true)
    }

    if (settings.isAmoled) {
      context.theme.applyStyle(R.style.ThemeOverlay_Scrobly_Amoled, true)
    }
  }
}
