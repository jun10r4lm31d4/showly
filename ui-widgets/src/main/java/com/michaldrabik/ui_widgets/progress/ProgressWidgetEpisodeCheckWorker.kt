package com.michaldrabik.ui_widgets.progress

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.michaldrabik.repository.EpisodesManager
import com.michaldrabik.ui_base.Logger
import com.michaldrabik.ui_base.common.WidgetsProvider
import com.michaldrabik.ui_base.scrob.quicksync.ScrobQuickSyncManager
import com.michaldrabik.ui_base.utilities.extensions.rethrowCancellation
import com.michaldrabik.ui_model.IdTrakt
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ProgressWidgetEpisodeCheckWorker @AssistedInject constructor(
  @Assisted appContext: Context,
  @Assisted workerParams: WorkerParameters,
  private val episodesManager: EpisodesManager,
  private val scrobQuickSyncManager: ScrobQuickSyncManager,
) : CoroutineWorker(appContext, workerParams) {

  companion object {
    private const val TAG = "PROGRESS_WIDGET_EPISODE_CHECK"
    private const val EXTRA_EPISODE_ID = "EXTRA_EPISODE_ID"
    private const val EXTRA_SEASON_ID = "EXTRA_SEASON_ID"
    private const val EXTRA_SHOW_ID = "EXTRA_SHOW_ID"

    fun initialize(
      context: Context,
      episodeId: Long,
      seasonId: Long,
      showId: IdTrakt,
    ) {
      val data = Data
        .Builder()
        .putLong(EXTRA_EPISODE_ID, episodeId)
        .putLong(EXTRA_SEASON_ID, seasonId)
        .putLong(EXTRA_SHOW_ID, showId.id)
        .build()

      val request = OneTimeWorkRequestBuilder<ProgressWidgetEpisodeCheckWorker>()
        .setInputData(data)
        .addTag(TAG)
        .build()

      WorkManager
        .getInstance(context.applicationContext)
        .enqueueUniqueWork("$TAG-${showId.id}-$seasonId-$episodeId", ExistingWorkPolicy.KEEP, request)
    }
  }

  override suspend fun doWork(): Result {
    val episodeId = inputData.getLong(EXTRA_EPISODE_ID, -1)
    val seasonId = inputData.getLong(EXTRA_SEASON_ID, -1)
    val showId = inputData.getLong(EXTRA_SHOW_ID, -1)

    if (episodeId == -1L || seasonId == -1L || showId == -1L) {
      Logger.record(Throwable("Invalid ID."), "ProgressWidgetEpisodeCheckWorker::doWork()")
      return Result.failure()
    }

    return try {
      val bundle = episodesManager.setEpisodeWatched(episodeId, seasonId, IdTrakt(showId), null)
      scrobQuickSyncManager.scheduleEpisodes(
        showTmdbId = bundle.show.ids.tmdb.id,
        episodes = listOf(
          ScrobQuickSyncManager.EpisodeRef(
            tmdbId = bundle.episode.ids.tmdb.id,
            seasonNumber = bundle.season.number,
            episodeNumber = bundle.episode.number,
          ),
        ),
      )
      (applicationContext as WidgetsProvider).requestShowsWidgetsUpdate()
      Result.success()
    } catch (error: Throwable) {
      rethrowCancellation(error)
      Logger.record(error, "ProgressWidgetEpisodeCheckWorker::doWork()")
      Result.failure()
    }
  }
}
