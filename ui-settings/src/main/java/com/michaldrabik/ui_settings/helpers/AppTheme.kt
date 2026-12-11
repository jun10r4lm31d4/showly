package com.michaldrabik.ui_settings.helpers

import androidx.annotation.StringRes
import androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
import androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_NO
import androidx.appcompat.app.AppCompatDelegate.MODE_NIGHT_YES
import com.michaldrabik.ui_settings.R

/**
 * What the Theme row offers.
 *
 * A theme is only a night mode. Material You and AMOLED are independent switches on top of it - see [com.michaldrabik.repository.settings.SettingsRepository.isDynamicColors] and [com.michaldrabik.repository.settings.SettingsRepository.isAmoled] - because either can apply to more than one of these.
 *
 * [id] is what gets persisted, so these names are storage and must not be renamed casually.
 */
enum class AppTheme(
  val id: String,
  @StringRes val displayName: Int,
  val nightMode: Int,
) {
  SYSTEM("SYSTEM", R.string.textThemeSystem, MODE_NIGHT_FOLLOW_SYSTEM),
  LIGHT("LIGHT", R.string.textThemeLight, MODE_NIGHT_NO),
  DARK("DARK", R.string.textThemeDark, MODE_NIGHT_YES),
  ;

  /**
   * Whether this theme can ever resolve to a dark one, and so whether the AMOLED switch has anything to act on.
   * Expressed as a property rather than a list of names, so a theme added later cannot be forgotten.
   */
  val canBeDark: Boolean
    get() = nightMode != MODE_NIGHT_NO

  companion object {
    /**
     * The old Material You entries, split into a theme and an overlay.
     * Keeping them here lets an install that predates the split resolve to the same brightness, while its stored dynamic-colours flag is carried over separately - see [com.michaldrabik.repository.settings.SettingsRepository.isDynamicColors].
     */
    private val legacyDynamicIds = mapOf(
      "DYNAMIC_SYSTEM" to SYSTEM,
      "DYNAMIC_LIGHT" to LIGHT,
      "DYNAMIC_DARK" to DARK,
    )

    /**
     * Resolves a stored id, falling back to the nearest theme this device can honour.
     * A backup restored from a Pixel onto an older phone may name a Material You theme; the brightness is kept and the dynamic overlay is simply not applied there.
     */
    fun fromId(id: String?): AppTheme {
      if (id == null) return DARK
      return entries.firstOrNull { it.id == id } ?: legacyDynamicIds[id] ?: DARK
    }
  }
}
