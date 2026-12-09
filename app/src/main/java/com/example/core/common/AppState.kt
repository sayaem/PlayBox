package com.example.core.common

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

sealed interface UiState<out T> {
  data object Loading : UiState<Nothing>

  data class Success<T>(val data: T) : UiState<T>

  data class Error(val error: AppError) : UiState<Nothing>
}

sealed interface AppError {
  val message: String

  data class PermissionDenied(
    override val message: String = "Media permission is required to access local files."
  ) : AppError

  data class MediaLoadFailed(
    override val message: String = "Unable to load local media library.",
    val cause: Throwable? = null,
  ) : AppError

  data class PlaybackFailed(
    override val message: String = "Unable to play the selected media item.",
    val cause: Throwable? = null,
  ) : AppError

  data class StorageFailed(
    override val message: String = "Unable to save library state locally.",
    val cause: Throwable? = null,
  ) : AppError

  data class Unknown(
    override val message: String = "An unexpected error occurred.",
    val cause: Throwable? = null,
  ) : AppError
}

class AppErrorHandler {
  private val _errors = MutableSharedFlow<AppError>(extraBufferCapacity = 16)
  val errors: SharedFlow<AppError> = _errors.asSharedFlow()

  fun report(error: AppError) {
    _errors.tryEmit(error)
  }
}
