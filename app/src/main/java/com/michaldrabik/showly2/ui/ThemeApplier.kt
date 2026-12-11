package com.michaldrabik.showly2.ui

import android.app.Activity
import androidx.appcompat.app.AppCompatDelegate
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import com.michaldrabik.repository.settings.SettingsRepository
import com.michaldrabik.ui_base.utilities.ThemeOverlays
import com.michaldrabik.ui_settings.helpers.AppTheme

/**
 * Puts the selected theme onto an Activity.
 *
 * The app has one theme style, @style/AppTheme, with a DayNight parent.
 * Light and dark are that style resolved against values/ and values-night/, chosen by the night mode; dynamic colours and AMOLED are overlays composed on top of it.
 * That is how three entries and two switches produce every combination without needing a style per combination.
 *
 * Order matters: dynamic colours first, then AMOLED, so a pure black background wins over the dynamic surface and a dark theme with both switches on is black carrying wallpaper accents rather than a dynamic dark grey.
 */
object ThemeApplier {

  /**
   * Reaches the settings before Hilt has injected the Activity.
   *
   * Activity field injection is dispatched from inside ComponentActivity.onCreate, so an @Inject field is still null in the window before super.onCreate - which is exactly where a theme has to be applied.
   * The singleton component is already built by then, so going through it directly is the way in.
   */
  @EntryPoint
  @InstallIn(SingletonComponent::class)
  interface ThemeEntryPoint {
    fun settingsRepository(): SettingsRepository
  }

  private fun settings(activity: Activity) =
    EntryPointAccessors
      .fromApplication(activity.applicationContext, ThemeEntryPoint::class.java)
      .settingsRepository()

  /**
   * Applies the night mode for the stored theme.
   *
   * Call before super.onCreate, and from Application.onCreate for the first launch of a process.
   * By this point the settings screen has already set it, so it is normally a no-op; the guard keeps it that way rather than letting a redundant set trigger AppCompat's own recreate.
   */
  fun applyNightMode(settingsRepository: SettingsRepository) {
    val theme = AppTheme.fromId(settingsRepository.themeId)
    if (AppCompatDelegate.getDefaultNightMode() != theme.nightMode) {
      AppCompatDelegate.setDefaultNightMode(theme.nightMode)
    }
  }

  fun applyNightMode(activity: Activity) = applyNightMode(settings(activity))

  /**
   * Applies the overlays.
   * Call before super.onCreate, so the theme is settled before anything inflates against it.
   *
   * Both go on with applyStyle rather than through DynamicColors.applyToActivityIfAvailable.
   * That helper gates on a manufacturer and brand allowlist and skips in silence when it does not recognise the device; the overlay names @android:color/system_* directly, and those are framework resources on every API 34 device, so there is nothing to detect and nothing to be excluded from.
   *
   * Dynamic colours are version-gated here as well as in the picker. The empty overlay below API 34 would make this harmless either way, but the check keeps the intent explicit.
   *
   * The AMOLED overlay is applied whenever the switch is on, without asking whether the app is currently dark.
   * It cannot ask - under "Follow system" that answer belongs to the configuration, not to us - so instead the overlay's own colours are qualified, carrying the ordinary light surfaces in values/ and black in values-night/.
   * By day it therefore resolves to a no-op.
   */
  fun applyOverlays(activity: Activity) = ThemeOverlays.apply(activity)
}
