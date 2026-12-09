package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.core.common.UiState
import com.example.core.di.AppContainer
import com.example.domain.model.AlbumSummary
import com.example.domain.model.ArtistSummary
import com.example.domain.model.AudioTrack
import com.example.domain.model.FolderSummary
import com.example.domain.model.MediaType
import com.example.domain.model.PlaylistSummary
import com.example.domain.model.SortOrder
import com.example.domain.model.VideoItem
import com.example.domain.repository.LibrarySearchResult
import com.example.domain.repository.MediaHistoryRecord
import com.example.domain.repository.MediaLibraryRepository
import com.example.domain.repository.PlaybackRepository
import com.example.domain.repository.StreamHistoryRecord
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SearchScope {
  ALL,
  AUDIO,
  VIDEO,
}

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModel(
  private val mediaLibraryRepository: MediaLibraryRepository,
  private val playbackRepository: PlaybackRepository,
) : ViewModel() {

  private val _audioSortOrder = MutableStateFlow(SortOrder.TITLE_ASC)
  val audioSortOrder: StateFlow<SortOrder> = _audioSortOrder.asStateFlow()

  private val _videoSortOrder = MutableStateFlow(SortOrder.DATE_ADDED_DESC)
  val videoSortOrder: StateFlow<SortOrder> = _videoSortOrder.asStateFlow()

  val audioTracksState: StateFlow<UiState<List<AudioTrack>>> =
    _audioSortOrder
      .flatMapLatest { sort -> mediaLibraryRepository.observeAudioTracks(sort) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Success(emptyList()),
      )

  val videoItemsState: StateFlow<UiState<List<VideoItem>>> =
    _videoSortOrder
      .flatMapLatest { sort -> mediaLibraryRepository.observeVideoItems(sort) }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UiState.Success(emptyList()),
      )

  val favouriteIds: StateFlow<Set<Long>> =
    mediaLibraryRepository
      .observeFavouriteIds()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

  val recentlyPlayed: StateFlow<List<MediaHistoryRecord>> =
    mediaLibraryRepository
      .observeRecentlyPlayed()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val continueWatching: StateFlow<List<MediaHistoryRecord>> =
    mediaLibraryRepository
      .observeContinueWatching()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val playlists: StateFlow<List<PlaylistSummary>> =
    mediaLibraryRepository
      .observePlaylists()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val recentStreams: StateFlow<List<StreamHistoryRecord>> =
    mediaLibraryRepository
      .observeRecentStreams()
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val albums: StateFlow<List<AlbumSummary>> =
    audioTracksState
      .map { state ->
        val tracks = (state as? UiState.Success)?.data.orEmpty()
        tracks
          .groupBy { it.albumId }
          .map { (albumId, group) ->
            val first = group.first()
            AlbumSummary(
              albumId = albumId,
              title = first.album,
              artist = first.artist,
              trackCount = group.size,
              artworkUri = first.artworkUri,
            )
          }
          .sortedBy { it.title.lowercase() }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val artists: StateFlow<List<ArtistSummary>> =
    audioTracksState
      .map { state ->
        val tracks = (state as? UiState.Success)?.data.orEmpty()
        tracks
          .groupBy { it.artist }
          .map { (artist, group) ->
            ArtistSummary(
              name = artist,
              albumCount = group.map { it.albumId }.distinct().size,
              trackCount = group.size,
            )
          }
          .sortedBy { it.name.lowercase() }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val genres: StateFlow<List<Pair<String, Int>>> =
    audioTracksState
      .map { state ->
        val tracks = (state as? UiState.Success)?.data.orEmpty()
        tracks
          .groupBy { it.genre?.takeIf { g -> g.isNotBlank() } ?: "Uncategorized" }
          .map { (genre, group) -> genre to group.size }
          .sortedBy { it.first.lowercase() }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val audioFolders: StateFlow<List<FolderSummary>> =
    audioTracksState
      .map { state ->
        val tracks = (state as? UiState.Success)?.data.orEmpty()
        tracks
          .groupBy { it.folderName }
          .map { (folder, group) ->
            FolderSummary(
              name = folder,
              path = folder,
              itemCount = group.size,
              mediaType = MediaType.AUDIO,
            )
          }
          .sortedBy { it.name.lowercase() }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  val videoFolders: StateFlow<List<FolderSummary>> =
    videoItemsState
      .map { state ->
        val videos = (state as? UiState.Success)?.data.orEmpty()
        videos
          .groupBy { it.folderPath.ifBlank { it.folderName } }
          .map { (path, group) ->
            FolderSummary(
              name = group.first().folderName,
              path = path,
              itemCount = group.size,
              mediaType = MediaType.VIDEO,
            )
          }
          .sortedBy { it.name.lowercase() }
      }
      .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

  private val _searchQuery = MutableStateFlow("")
  val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

  private val _searchScope = MutableStateFlow(SearchScope.ALL)
  val searchScope: StateFlow<SearchScope> = _searchScope.asStateFlow()

  private val _isSearching = MutableStateFlow(false)
  val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

  private val _searchResult = MutableStateFlow(LibrarySearchResult())
  val searchResult: StateFlow<LibrarySearchResult> = _searchResult.asStateFlow()

  init {
    refreshLibrary()
  }

  fun setAudioSortOrder(sortOrder: SortOrder) {
    _audioSortOrder.value = sortOrder
  }

  fun setVideoSortOrder(sortOrder: SortOrder) {
    _videoSortOrder.value = sortOrder
  }

  fun refreshLibrary() {
    viewModelScope.launch { mediaLibraryRepository.refreshLibrary() }
  }

  fun toggleFavourite(mediaId: Long, mediaType: MediaType) {
    viewModelScope.launch { mediaLibraryRepository.toggleFavourite(mediaId, mediaType) }
  }

  fun createPlaylist(name: String) {
    if (name.isBlank()) return
    viewModelScope.launch { mediaLibraryRepository.createPlaylist(name) }
  }

  fun addTrackToPlaylist(playlistId: Long, mediaId: Long) {
    viewModelScope.launch { mediaLibraryRepository.addTrackToPlaylist(playlistId, mediaId) }
  }

  fun removeTrackFromPlaylist(playlistId: Long, mediaId: Long) {
    viewModelScope.launch { mediaLibraryRepository.removeTrackFromPlaylist(playlistId, mediaId) }
  }

  fun deletePlaylist(playlistId: Long) {
    viewModelScope.launch { mediaLibraryRepository.deletePlaylist(playlistId) }
  }

  fun observePlaylistTracks(playlistId: Long): Flow<List<AudioTrack>> =
    combine(
      mediaLibraryRepository.observePlaylistTrackIds(playlistId),
      audioTracksState,
    ) { ids, state ->
      val tracksById =
        ((state as? UiState.Success)?.data.orEmpty()).associateBy { it.id }
      ids.mapNotNull { tracksById[it] }
    }

  fun onSearchQueryChange(query: String) {
    _searchQuery.value = query
    viewModelScope.launch {
      if (query.isBlank()) {
        _isSearching.value = false
        _searchResult.value = LibrarySearchResult()
      } else {
        _isSearching.value = true
        _searchResult.value = mediaLibraryRepository.searchMedia(query)
        _isSearching.value = false
      }
    }
  }

  fun setSearchScope(scope: SearchScope) {
    _searchScope.value = scope
  }

  fun playAudioTrack(track: AudioTrack, queueTracks: List<AudioTrack>? = null) {
    val sourceQueue =
      queueTracks ?: (audioTracksState.value as? UiState.Success)?.data.orEmpty()
    val startIndex = sourceQueue.indexOfFirst { it.id == track.id }.coerceAtLeast(0)
    val finalQueue = if (sourceQueue.isEmpty()) listOf(track) else sourceQueue
    playbackRepository.playAudioQueue(finalQueue, startIndex)
    viewModelScope.launch {
      mediaLibraryRepository.recordPlayback(
        mediaId = track.id,
        mediaType = MediaType.AUDIO,
        title = track.title,
        subtitle = track.artist,
        contentUri = track.contentUri,
        artworkUri = track.artworkUri,
        positionMs = 0L,
        durationMs = track.durationMs,
      )
    }
  }

  fun shuffleAudioTracks(tracks: List<AudioTrack>) {
    if (tracks.isEmpty()) return
    playbackRepository.setShuffleEnabled(true)
    playbackRepository.playAudioQueue(tracks.shuffled(), 0)
  }

  fun enqueueNext(track: AudioTrack) {
    playbackRepository.enqueueNext(track)
  }

  fun addToQueue(track: AudioTrack) {
    playbackRepository.addToQueue(track)
  }

  fun playVideoItem(video: VideoItem, resumePositionMs: Long = video.lastPositionMs) {
    playbackRepository.playUri(
      mediaId = video.id,
      mediaType = MediaType.VIDEO,
      contentUri = video.contentUri,
      title = video.title,
      subtitle = video.folderName,
      artworkUri = video.contentUri,
      startPositionMs = resumePositionMs,
    )
    viewModelScope.launch {
      mediaLibraryRepository.recordPlayback(
        mediaId = video.id,
        mediaType = MediaType.VIDEO,
        title = video.title,
        subtitle = video.folderName,
        contentUri = video.contentUri,
        artworkUri = video.contentUri,
        positionMs = resumePositionMs,
        durationMs = video.durationMs,
      )
    }
  }

  fun playHistoryRecord(record: MediaHistoryRecord) {
    playbackRepository.playUri(
      mediaId = record.mediaId,
      mediaType = record.mediaType,
      contentUri = record.contentUri,
      title = record.title,
      subtitle = record.subtitle,
      artworkUri = record.artworkUri,
      startPositionMs = if (record.mediaType == MediaType.VIDEO) record.lastPositionMs else 0L,
    )
  }

  fun recordVideoProgress(
    videoId: Long,
    contentUri: String,
    title: String,
    folderName: String,
    positionMs: Long,
    durationMs: Long,
  ) {
    viewModelScope.launch {
      mediaLibraryRepository.recordPlayback(
        mediaId = videoId,
        mediaType = MediaType.VIDEO,
        title = title,
        subtitle = folderName,
        contentUri = contentUri,
        artworkUri = contentUri,
        positionMs = positionMs,
        durationMs = durationMs,
      )
    }
  }

  fun recordStreamUrl(url: String, title: String, formatLabel: String) {
    viewModelScope.launch { mediaLibraryRepository.recordStreamUrl(url, title, formatLabel) }
  }

  fun removeRecentStream(url: String) {
    viewModelScope.launch { mediaLibraryRepository.removeRecentStream(url) }
  }

  fun clearRecentStreams() {
    viewModelScope.launch { mediaLibraryRepository.clearRecentStreams() }
  }

  companion object {
    fun factory(container: AppContainer): ViewModelProvider.Factory =
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return LibraryViewModel(
            mediaLibraryRepository = container.mediaLibraryRepository,
            playbackRepository = container.playbackRepository,
          )
            as T
        }
      }
  }
}
