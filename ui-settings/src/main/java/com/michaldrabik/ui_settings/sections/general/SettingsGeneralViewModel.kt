package com.michaldrabik.ui_settings.sections.general

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.michaldrabik.common.Config
import com.michaldrabik.ui_base.common.AppCountry
import com.michaldrabik.ui_base.dates.AppDateFormat
import com.michaldrabik.ui_base.utilities.events.Event
import com.michaldrabik.ui_base.utilities.extensions.SUBSCRIBE_STOP_TIMEOUT
import com.michaldrabik.ui_base.utilities.extensions.combine
import com.michaldrabik.ui_model.ProgressDateSelectionType
import com.michaldrabik.ui_model.ProgressNextEpisodeType
import com.michaldrabik.ui_model.Settings
import com.michaldrabik.ui_settings.helpers.AppLanguage
import com.michaldrabik.ui_settings.helpers.AppTheme
import com.michaldrabik.ui_settings.sections.general.cases.SettingsGeneralMainCase
import com.michaldrabik.ui_settings.sections.general.cases.SettingsGeneralStreamingsCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsGeneralViewModel @Inject constructor(
  private val mainCase: SettingsGeneralMainCase,
  private val streamingsCase: SettingsGeneralStreamingsCase,
) : ViewModel() {

  private val settingsState = MutableStateFlow<Settings?>(null)
  private val languageState = MutableStateFlow(AppLanguage.ENGLISH)
  private val countryState = MutableStateFlow<AppCountry?>(null)
  private val dateFormatState = MutableStateFlow<AppDateFormat?>(null)
  private val moviesEnabledState = MutableStateFlow(true)
  private val streamingsEnabledState = MutableStateFlow(true)
  private val themeState = MutableStateFlow(AppTheme.DARK)
  private val dynamicColorsState = MutableStateFlow(false)
  private val amoledState = MutableStateFlow(false)
  private val recreateActivityState = MutableStateFlow<Event<Boolean>?>(null)
  private val restartAppState = MutableStateFlow(false)
  private val progressTypeState = MutableStateFlow<ProgressNextEpisodeType?>(null)
  private val progressDateSelectionState = MutableStateFlow<ProgressDateSelectionType?>(null)
  private val progressUpcomingDaysState = MutableStateFlow<Long?>(null)
  private val tabletsColumnsState = MutableStateFlow(Config.DEFAULT_LISTS_GRID_SPAN)

  fun loadSettings() {
    viewModelScope.launch {
      refreshSettings()
    }
  }

  private suspend fun refreshSettings(restartApp: Boolean = false) {
    settingsState.value = mainCase.getSettings()
    languageState.value = mainCase.getLanguage()
    themeState.value = mainCase.getTheme()
    dynamicColorsState.value = mainCase.isDynamicColors()
    amoledState.value = mainCase.isAmoled()
    countryState.value = mainCase.getCountry()
    dateFormatState.value = mainCase.getDateFormat()
    moviesEnabledState.value = mainCase.isMoviesEnabled()
    streamingsEnabledState.value = mainCase.isStreamingsEnabled()
    progressTypeState.value = mainCase.getProgressType()
    progressDateSelectionState.value = mainCase.getDateSelectionType()
    progressUpcomingDaysState.value = mainCase.getProgressUpcomingDays()
    tabletsColumnsState.value = mainCase.getTabletsColumns()
    restartAppState.value = restartApp
  }

  fun setRecentShowsAmount(amount: Int) {
    viewModelScope.launch {
      mainCase.setRecentShowsAmount(amount)
      refreshSettings()
    }
  }

  fun enableSpecialSeasons(enable: Boolean) {
    viewModelScope.launch {
      mainCase.enableSpecialSeasons(enable)
      refreshSettings()
    }
  }

  fun enableMovies(enable: Boolean) {
    viewModelScope.launch {
      mainCase.enableMovies(enable)
      delay(300)
      refreshSettings(restartApp = true)
    }
  }

  fun enableStreamings(enable: Boolean) {
    viewModelScope.launch {
      mainCase.enableStreamings(enable)
      refreshSettings()
    }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch {
      mainCase.setLanguage(language)
      val locales = LocaleListCompat.forLanguageTags(language.code)
      AppCompatDelegate.setApplicationLocales(locales)
    }
  }

  fun setTheme(theme: AppTheme) {
    viewModelScope.launch {
      mainCase.setTheme(theme)
      // The night mode goes on here rather than in BaseActivity so that the Activity being built next already has it, and AppCompat has no reason to re-apply its theme mid-creation and flatten the overlays.
      AppCompatDelegate.setDefaultNightMode(theme.nightMode)
      // Asked for unconditionally: AppCompat only recreates when the resolved configuration changes, so dark to follow-system on an already dark phone would otherwise change nothing.
      recreateActivityState.value = Event(true)
      refreshSettings()
    }
  }

  fun setDynamicColors(enabled: Boolean) {
    viewModelScope.launch {
      mainCase.setDynamicColors(enabled)
      recreateActivityState.value = Event(true)
      refreshSettings()
    }
  }

  fun setAmoled(enabled: Boolean) {
    viewModelScope.launch {
      mainCase.setAmoled(enabled)
      recreateActivityState.value = Event(true)
      refreshSettings()
    }
  }

  fun setTabletColumns(columns: Int) {
    viewModelScope.launch {
      mainCase.setTabletsColumns(columns)
      refreshSettings()
    }
  }

  fun setCountry(country: AppCountry) {
    viewModelScope.launch {
      mainCase.setCountry(country)
      streamingsCase.deleteCache()
      refreshSettings()
    }
  }

  fun setProgressType(type: ProgressNextEpisodeType) {
    viewModelScope.launch {
      mainCase.setProgressType(type)
      refreshSettings()
    }
  }

  fun setDateSelectionType(type: ProgressDateSelectionType) {
    viewModelScope.launch {
      mainCase.setDateSelectionType(type)
      refreshSettings()
    }
  }

  fun setProgressUpcomingDays(days: Long) {
    viewModelScope.launch {
      mainCase.setProgressUpcomingDays(days)
      refreshSettings()
    }
  }

  fun setDateFormat(
    format: AppDateFormat,
    context: Context,
  ) {
    viewModelScope.launch {
      mainCase.setDateFormat(format, context)
      refreshSettings()
    }
  }

  private val themeOptionsState = kotlinx.coroutines.flow.combine(
    themeState,
    dynamicColorsState,
    amoledState,
  ) { theme, dynamicColors, amoled -> Triple(theme, dynamicColors, amoled) }

  val uiState = combine(
    settingsState,
    themeOptionsState,
    languageState,
    countryState,
    dateFormatState,
    moviesEnabledState,
    streamingsEnabledState,
    progressTypeState,
    restartAppState,
    progressUpcomingDaysState,
    tabletsColumnsState,
    progressDateSelectionState,
    recreateActivityState,
  ) { s1, themeOptions, s3, s4, s5, s6, s7, s8, s9, s10, s11, s12, s13 ->
    SettingsGeneralUiState(
      settings = s1,
      theme = themeOptions.first,
      language = s3,
      country = s4,
      dateFormat = s5,
      moviesEnabled = s6,
      streamingsEnabled = s7,
      progressNextType = s8,
      restartApp = s9,
      progressUpcomingDays = s10,
      tabletColumns = s11,
      progressDateSelectionType = s12,
      dynamicColors = themeOptions.second,
      amoled = themeOptions.third,
      recreateActivity = s13,
    )
  }.stateIn(
    scope = viewModelScope,
    started = SharingStarted.WhileSubscribed(SUBSCRIBE_STOP_TIMEOUT),
    initialValue = SettingsGeneralUiState(),
  )
}
