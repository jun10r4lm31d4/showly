package com.michaldrabik.ui_widgets.progress_movies

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.michaldrabik.ui_base.Logger
import com.michaldrabik.ui_base.common.WidgetsProvider
import com.michaldrabik.ui_base.utilities.extensions.rethrowCancellation
import com.michaldrabik.ui_model.IdTrakt
import com.michaldrabik.ui_progress_movies.main.cases.ProgressMoviesMainCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
class ProgressMoviesWidgetCheckWorker @AssistedInject constructor(
  @Assisted appContext: Context,
  @Assisted workerParams: WorkerParameters,
  private val progressMoviesCase: ProgressMoviesMainCase,
) : CoroutineWorker(appContext, workerParams) {

  companion object {
    private const val TAG = "PROGRESS_MOVIES_WIDGET_CHECK"
    private const val EXTRA_MOVIE_ID = "EXTRA_MOVIE_ID"

    fun initialize(
      context: Context,
      movieId: IdTrakt,
    ) {
      val data = Data
        .Builder()
        .putLong(EXTRA_MOVIE_ID, movieId.id)
        .build()

      val request = OneTimeWorkRequestBuilder<ProgressMoviesWidgetCheckWorker>()
        .setInputData(data)
        .addTag(TAG)
        .build()

      WorkManager
        .getInstance(context.applicationContext)
        .enqueueUniqueWork("$TAG-${movieId.id}", ExistingWorkPolicy.KEEP, request)
    }
  }

  override suspend fun doWork(): Result {
    val movieId = inputData.getLong(EXTRA_MOVIE_ID, -1)
    if (movieId == -1L) {
      Logger.record(Throwable("Invalid ID."), "ProgressMoviesWidgetCheckWorker::doWork()")
      return Result.failure()
    }

    return try {
      progressMoviesCase.addToMyMovies(IdTrakt(movieId))
      (applicationContext as WidgetsProvider).requestMoviesWidgetsUpdate()
      Result.success()
    } catch (error: Throwable) {
      rethrowCancellation(error)
      Logger.record(error, "ProgressMoviesWidgetCheckWorker::doWork()")
      Result.failure()
    }
  }
}
