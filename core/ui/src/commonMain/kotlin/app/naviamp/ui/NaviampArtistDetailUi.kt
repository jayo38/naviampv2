package app.naviamp.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.NonRestartableComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.naviamp.ui.generated.resources.download_keep_collection
import app.naviamp.ui.generated.resources.download_stop_keeping_collection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.window.Dialog
import app.naviamp.domain.settings.ConnectionFormHeader
import app.naviamp.domain.settings.ConnectionFormMusicFolder
import app.naviamp.domain.settings.ConnectionFormSecondaryUrl
import app.naviamp.domain.settings.InterfaceSettings
import app.naviamp.domain.settings.AlbumCollectionLayout
import app.naviamp.domain.settings.AlbumSortOrder
import app.naviamp.domain.settings.AppBackgroundStyle
import app.naviamp.domain.settings.DefaultSingleColorHex
import app.naviamp.domain.settings.toggleSelectedMusicFolderId
import app.naviamp.domain.media.AlbumReleaseSection
import app.naviamp.ui.generated.resources.discovery_find_in_aurral
import app.naviamp.ui.generated.resources.Res
import org.jetbrains.compose.resources.pluralStringResource
import app.naviamp.ui.generated.resources.*
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun albumReleaseSectionLabel(section: AlbumReleaseSection): String = when (section) {
    AlbumReleaseSection.Albums -> stringResource(Res.string.artist_releases_albums)
    AlbumReleaseSection.Eps -> stringResource(Res.string.artist_releases_eps)
    AlbumReleaseSection.Singles -> stringResource(Res.string.artist_releases_singles)
    AlbumReleaseSection.Mixtapes -> stringResource(Res.string.artist_releases_mixtapes)
    AlbumReleaseSection.Live -> stringResource(Res.string.artist_releases_live)
    AlbumReleaseSection.Compilations -> stringResource(Res.string.artist_releases_compilations)
    AlbumReleaseSection.Remixes -> stringResource(Res.string.artist_releases_remixes)
    AlbumReleaseSection.Soundtracks -> stringResource(Res.string.artist_releases_soundtracks)
    AlbumReleaseSection.Other -> stringResource(Res.string.artist_releases_other)
}

@Composable
fun NaviampArtistDetailContent(
    colors: NaviampColors,
    screen: NaviampArtistDetailScreenUi,
    keptDownloaded: Boolean = false,
    albumCollectionLayout: AlbumCollectionLayout,
    albumSortOrder: AlbumSortOrder,
    groupAlbumsByReleaseType: Boolean,
    actions: NaviampArtistDetailActions,
    playlistChoices: List<NaviampPlaylistChoiceUi> = emptyList(),
    playlistActionStatus: String? = null,
    scrollState: androidx.compose.foundation.ScrollState = rememberScrollState(),
    appearanceState: NaviampArtistAppearanceState = rememberNaviampArtistAppearanceState(screen.detail?.artist?.id),
    artistPlaylistLayout: AlbumCollectionLayout = AlbumCollectionLayout.List,
    artistAppearanceAlbumLayout: AlbumCollectionLayout = AlbumCollectionLayout.List,
) {
    val detail = screen.detail
    if (detail == null) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxSize()) {
            IconButton(onClick = actions.onBack, modifier = Modifier.size(36.dp)) {
                Icon(NaviampIcons.Back, contentDescription = stringResource(Res.string.common_back), tint = colors.primaryText)
            }
            Text(
                screen.selectedArtist?.title ?: stringResource(Res.string.tv_artist),
                color = colors.primaryText,
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
            )
            screen.status?.let { Text(it.resolve(), color = colors.secondaryText) }
        }
        return
    }
    ArtistDetailContent(
        colors = colors,
        detail = detail,
        albumCollectionLayout = albumCollectionLayout,
        artistPlaylistLayout = artistPlaylistLayout,
        artistAppearanceAlbumLayout = artistAppearanceAlbumLayout,
        albumSortOrder = albumSortOrder,
        groupAlbumsByReleaseType = groupAlbumsByReleaseType,
        onBack = actions.onBack,
        onArtistRadio = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.StartRadio),
            )
        },
        onKeepDownloaded = { actions.onKeepDownloaded(detail.artist) },
        keptDownloaded = keptDownloaded,
        onArtistPlay = { albums ->
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(
                    detail.artist,
                    NaviampArtistDetailCommand.PlayCatalog(albums, shuffle = false),
                ),
            )
        },
        onArtistShuffle = { albums ->
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(
                    detail.artist,
                    NaviampArtistDetailCommand.PlayCatalog(albums, shuffle = true),
                ),
            )
        },
        onArtistAddToQueue = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.AddToQueue),
            )
        },
        onArtistAddToPlaylist = { playlist ->
            playlist?.let {
                actions.onArtistAction(
                    NaviampArtistDetailActionRequest(
                        detail.artist,
                        NaviampArtistDetailCommand.AddToPlaylist(it),
                    ),
                )
            }
        },
        onArtistCreatePlaylistAndAdd = { name ->
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(
                    detail.artist,
                    NaviampArtistDetailCommand.CreatePlaylistAndAdd(name),
                ),
            )
        },
        onArtistFavoriteToggled = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.ToggleFavorite),
            )
        },
        onPopularPlay = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.PlayPopular),
            )
        },
        onPopularRadio = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.StartPopularRadio),
            )
        },
        onPopularAddToQueue = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.AddPopularToQueue),
            )
        },
        onPopularTrackAction = actions.onPopularTrackAction,
        onFindInAurral = detail.aurralSourceId?.let { source -> { actions.onFindInAurral(source, detail.artist.id) } },
        onFindSimilarArtists = {
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(detail.artist, NaviampArtistDetailCommand.FindSimilar),
            )
        },
        onSimilarArtistSelected = { similarArtist ->
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(
                    detail.artist,
                    NaviampArtistDetailCommand.SelectSimilar(similarArtist),
                ),
            )
        },
        onSimilarArtistExternalSelected = { url ->
            actions.onArtistAction(
                NaviampArtistDetailActionRequest(
                    detail.artist,
                    NaviampArtistDetailCommand.OpenSimilarExternal(url),
                ),
            )
        },
        onAlbumSelected = { album ->
            actions.onAlbumAction(
                NaviampArtistAlbumActionRequest(album, NaviampArtistAlbumCommand.Select),
            )
        },
        onAlbumFavoriteToggled = { album ->
            actions.onAlbumAction(
                NaviampArtistAlbumActionRequest(album, NaviampArtistAlbumCommand.ToggleFavorite),
            )
        },
        onAlbumAction = actions.onAlbumAction,
        onPlaylistSelected = actions.onPlaylistSelected,
        onPlaylistsRefresh = { actions.onPlaylistsRefresh(detail.artist.id) },
        playlistChoices = playlistChoices,
        playlistActionStatus = playlistActionStatus,
        scrollState = scrollState,
        appearanceState = appearanceState,
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ArtistDetailContent(
    colors: NaviampColors,
    detail: SharedArtistDetailUi,
    albumCollectionLayout: AlbumCollectionLayout,
    artistPlaylistLayout: AlbumCollectionLayout,
    artistAppearanceAlbumLayout: AlbumCollectionLayout,
    albumSortOrder: AlbumSortOrder,
    groupAlbumsByReleaseType: Boolean,
    onBack: () -> Unit,
    onArtistRadio: () -> Unit,
    onKeepDownloaded: () -> Unit,
    keptDownloaded: Boolean,
    onArtistPlay: (List<SharedMediaItemUi>) -> Unit,
    onArtistShuffle: (List<SharedMediaItemUi>) -> Unit,
    onArtistAddToQueue: () -> Unit,
    onArtistAddToPlaylist: (NaviampPlaylistChoiceUi?) -> Unit,
    onArtistCreatePlaylistAndAdd: (String) -> Unit,
    onArtistFavoriteToggled: () -> Unit,
    onPopularPlay: () -> Unit,
    onPopularRadio: () -> Unit,
    onPopularAddToQueue: () -> Unit,
    onPopularTrackAction: (SharedTrackRowActionRequest) -> Unit,
    onFindInAurral: (() -> Unit)? = null,
    onFindSimilarArtists: () -> Unit,
    onSimilarArtistSelected: (SharedSimilarArtistUi) -> Unit,
    onSimilarArtistExternalSelected: (String) -> Unit,
    onAlbumSelected: (SharedMediaItemUi) -> Unit,
    onAlbumFavoriteToggled: (SharedMediaItemUi) -> Unit,
    onAlbumAction: (NaviampArtistAlbumActionRequest) -> Unit,
    onPlaylistSelected: (SharedMediaItemUi) -> Unit,
    onPlaylistsRefresh: () -> Unit,
    playlistChoices: List<NaviampPlaylistChoiceUi>,
    playlistActionStatus: String?,
    scrollState: androidx.compose.foundation.ScrollState,
    appearanceState: NaviampArtistAppearanceState,
) {
    var addArtistToPlaylistOpen by remember(detail.artist.id) { mutableStateOf(false) }
    var albumForPlaylist by remember(detail.artist.id) { mutableStateOf<SharedMediaItemUi?>(null) }
    var artistImageOpen by remember(detail.artist.id) { mutableStateOf(false) }
    val similarArtistsVisible = detail.similarArtistsExpanded
    val visibleAlbumSections = detail.albumSectionsForDisplay(
        groupByReleaseType = groupAlbumsByReleaseType,
        sortOrder = albumSortOrder,
    )
    val displayedAlbums = visibleAlbumSections.flatMap { section -> section.albums }
    val labelText = rememberNaviampLabelText()
    val albumMenuItems: (SharedMediaItemUi) -> List<NaviampRowMenuItem> = { album ->
        albumRowActions(
            canStartRadio = true,
            canDownload = true,
            canAddToQueue = true,
            canAddToPlaylist = true,
            canFavorite = false,
            favoriteActive = album.favoriteActive,
        ).mapNotNull { action ->
            val command = action.action.albumMediaCommandOrNull()
            when {
                action.action == NaviampAction.AddToPlaylist -> NaviampRowMenuItem(
                    labelText(action.label),
                    action.icon,
                    { albumForPlaylist = album },
                    action.enabled,
                )
                command != null -> {
                NaviampRowMenuItem(
                    labelText(action.label),
                    action.icon,
                    { onAlbumAction(NaviampArtistAlbumActionRequest(album, command)) },
                    action.enabled,
                )
                }
                else -> null
            }
        }
    }

    // v35 (Nazmo): página de artista rediseñada, estilo Spotify. Orden: cabecera → Lo último → Populares →
    // Álbumes populares → Artistas similares → Apariciones en → Acerca de.
    val forkArtistArt = detail.artist.coverArtUrl ?: detail.artist.fallbackCoverArtUrl
    val forkHeaderColors = rememberNaviampCoverArtPlayerColors(forkArtistArt, colors)
    var forkPopularAll by remember(detail.artist.id) { mutableStateOf(false) }
    var forkAboutOpen by remember(detail.artist.id) { mutableStateOf(false) }
    LaunchedEffect(detail.artist.id) {
        // Los artistas similares se cargan solos (antes había que pulsar un botón).
        if (!detail.similarArtistsExpanded) onFindSimilarArtists()
    }
    val forkGreen = NaviampColors.Dark.accent
    val forkPopularAlbumTitles = detail.popularTracks.map { it.meta }.toSet()
    // "Álbumes populares": primero los que tienen canciones populares; luego el resto.
    val forkLatest = detail.albums.filter { it.releaseYear != null }.maxByOrNull { it.releaseYear ?: 0 }
    // v44: el más reciente va el primero; el resto, por importancia (los que tienen canciones populares delante).
    val forkAlbums = displayedAlbums.sortedByDescending { album -> forkPopularAlbumTitles.any { it.isNotBlank() && it.contains(album.title) } }
        .let { sorted -> forkLatest?.let { latest -> listOfNotNull(sorted.firstOrNull { it.id == latest.id }) + sorted.filter { it.id != latest.id } } ?: sorted }
    val forkMenuItems = buildList {
        add(NaviampRowMenuItem(stringResource(Res.string.misc2_start_artist_radio), NaviampTransportIcons.Radio, onArtistRadio, detail.albums.isNotEmpty()))
        add(NaviampRowMenuItem(
            if (keptDownloaded) stringResource(Res.string.download_stop_keeping_collection) else "Descargar todo el artista",
            NaviampIcons.Downloads, onKeepDownloaded, detail.albums.isNotEmpty() || keptDownloaded,
        ))
        add(NaviampRowMenuItem(stringResource(Res.string.misc2_add_artist_to_queue), NaviampIcons.Queue, onArtistAddToQueue, detail.albums.isNotEmpty()))
        add(NaviampRowMenuItem(stringResource(Res.string.misc2_add_artist_to_playlist), NaviampIcons.Playlist, { addArtistToPlaylistOpen = true }, detail.albums.isNotEmpty()))
        add(NaviampRowMenuItem(stringResource(Res.string.misc2_play_artist_catalog), NaviampTransportIcons.Play, { onArtistPlay(displayedAlbums) }, displayedAlbums.isNotEmpty()))
        onFindInAurral?.let { add(NaviampRowMenuItem(stringResource(Res.string.discovery_find_in_aurral), NaviampIcons.Search, it)) }
    }
    val forkCanPlay = detail.popularTracks.isNotEmpty() || displayedAlbums.isNotEmpty()
    val forkProgress = (scrollState.value / 520f).coerceIn(0f, 1f)
    // v37: "Canciones que te gustan de X" (tus ❤ de este artista), en su propia pantalla.
    var forkLikedOpen by remember(detail.artist.id) { mutableStateOf(false) }
    val forkLiked by androidx.compose.runtime.produceState(emptyList<app.naviamp.domain.Track>(), detail.artist.id) {
        value = ForkUi.likedOfArtist(detail.artist.id, detail.artist.title)
    }
    val forkLikedRows = remember(forkLiked) { ForkUi.likedRows(forkLiked) }
    androidx.compose.runtime.DisposableEffect(forkLikedOpen, forkLiked) {
        app.naviamp.domain.settings.ForkCloud.artistLiked = forkLiked
        app.naviamp.domain.settings.ForkCloud.artistLikedOpen = forkLikedOpen
        onDispose { app.naviamp.domain.settings.ForkCloud.artistLikedOpen = false }
    }
    NaviampSystemBackHandler(enabled = forkLikedOpen) { forkLikedOpen = false }
    if (forkLikedOpen) {
        ForkArtistLikedScreen(colors, naviampMediaText(detail.artist.title), forkLiked, forkLikedRows, onPopularTrackAction) { forkLikedOpen = false }
        return
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState).padding(bottom = ForkUi.bottomOverlay + 16.dp),
        ) {
            // 1. Cabecera: fondo con el color de la foto, foto grande que se encoge al bajar, nombre y ❤.
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        androidx.compose.ui.graphics.Brush.verticalGradient(
                            listOf(forkHeaderColors.backgroundStart, forkHeaderColors.backgroundMid.copy(alpha = 0.55f), Color.Transparent),
                        ),
                    )
                    .padding(top = 52.dp, start = 16.dp, end = 16.dp),
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .graphicsLayer {
                            val shrink = 1f - 0.35f * forkProgress
                            scaleX = shrink; scaleY = shrink; alpha = 1f - forkProgress
                        },
                ) {
                    Box(
                        modifier = Modifier.clickable(enabled = forkArtistArt != null, onClick = { artistImageOpen = true }),
                    ) {
                        NaviampCoverArt(
                            detail.artist.coverArtUrl,
                            colors,
                            210.dp,
                            105.dp,
                            fallbackUrl = detail.artist.fallbackCoverArtUrl,
                            mediaKind = SharedMediaItemKind.Artist,
                        )
                    }
                }
                Spacer(Modifier.height(18.dp))
                Text(
                    naviampMediaText(detail.artist.title),
                    color = colors.primaryText,
                    fontSize = 32.sp,
                    lineHeight = 36.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 4.dp)) {
                    if (detail.artist.canFavorite) {
                        IconButton(onClick = onArtistFavoriteToggled, modifier = Modifier.size(40.dp)) {
                            Icon(
                                if (detail.artist.favoriteActive) NaviampTransportIcons.HeartFilled else NaviampTransportIcons.Heart,
                                contentDescription = stringResource(if (detail.artist.favoriteActive) Res.string.action_remove_artist_favorite else Res.string.action_favorite_artist),
                                tint = if (detail.artist.favoriteActive) forkGreen else colors.secondaryText,
                                modifier = Modifier.size(26.dp),
                            )
                        }
                    }
                    Text(
                        pluralStringResource(Res.plurals.tv_release_count, detail.albums.size, detail.albums.size),
                        color = colors.secondaryText,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f),
                    )
                    // Aleatorio y Play grandes, como en las playlists: reproducen las canciones populares.
                    IconButton(onClick = { onArtistShuffle(displayedAlbums) }, enabled = displayedAlbums.isNotEmpty(), modifier = Modifier.size(48.dp)) {
                        Icon(
                            NaviampTransportIcons.Shuffle,
                            contentDescription = stringResource(Res.string.misc2_shuffle_artist_catalog),
                            tint = colors.primaryText,
                            modifier = Modifier.size(28.dp),
                        )
                    }
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .size(58.dp)
                            .clip(androidx.compose.foundation.shape.CircleShape)
                            .background(if (forkCanPlay) forkGreen else colors.mutedText)
                            .clickable(enabled = forkCanPlay) {
                                if (detail.popularTracks.isNotEmpty()) onPopularPlay() else onArtistPlay(displayedAlbums)
                            },
                    ) {
                        Icon(
                            NaviampTransportIcons.Play,
                            contentDescription = stringResource(Res.string.misc2_play_popular_tracks),
                            tint = Color.Black,
                            modifier = Modifier.size(32.dp),
                        )
                    }
                }
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp),
            ) {
                // Canciones que te gustan de X.
                if (forkLiked.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { forkLikedOpen = true }
                            .padding(4.dp),
                    ) {
                        ForkLikedArt(60.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text("Canciones que te gustan", color = colors.primaryText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                "${forkLiked.size} " + (if (forkLiked.size == 1) "canción" else "canciones") + " de " + naviampMediaText(detail.artist.title),
                                color = colors.secondaryText,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(NaviampIcons.ChevronRight, contentDescription = null, tint = colors.secondaryText, modifier = Modifier.size(24.dp))
                    }
                }
                // 3. Populares: 6 filas; la 6.ª, difuminada bajo "Ver más".
                if (detail.popularTracksVisible && (detail.popularTracks.isNotEmpty() || detail.popularTracksStatus != null)) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ForkArtistSectionTitle(stringResource(Res.string.artist_top_tracks), colors)
                        detail.popularTracksStatus?.let { status ->
                            Text(status.resolve(), color = colors.secondaryText, fontSize = 12.sp)
                        }
                        val collapsed = !forkPopularAll && detail.popularTracks.size > 5
                        Box(Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                (if (collapsed) detail.popularTracks.take(6) else detail.popularTracks).forEach { track ->
                                    TrackRow(
                                        track,
                                        colors,
                                        onTrackAction = onPopularTrackAction,
                                        canSelect = true,
                                        canStartRadio = true,
                                        canAddToQueue = true,
                                        canDownload = true,
                                        canAddToPlaylist = true,
                                        verticalPadding = 5.dp,
                                    )
                                }
                            }
                            if (collapsed) {
                                Box(
                                    contentAlignment = Alignment.BottomCenter,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .height(64.dp)
                                        .background(
                                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                                listOf(Color.Transparent, colors.background.copy(alpha = 0.92f), colors.background),
                                            ),
                                        )
                                        .clickable { forkPopularAll = true },
                                ) {
                                    Text(
                                        "Ver más",
                                        color = colors.primaryText,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier
                                            .padding(bottom = 6.dp)
                                            .border(1.dp, colors.secondaryText.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                            .padding(horizontal = 16.dp, vertical = 6.dp),
                                    )
                                }
                            }
                        }
                        // v44: abierto → "Ver menos" para volver a recogerlo.
                        if (forkPopularAll && detail.popularTracks.size > 5) {
                            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(
                                    "Ver menos",
                                    color = colors.primaryText,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(999.dp))
                                        .clickable { forkPopularAll = false }
                                        .border(1.dp, colors.secondaryText.copy(alpha = 0.6f), RoundedCornerShape(999.dp))
                                        .padding(horizontal = 16.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
                // 4. Álbumes populares: carrusel grande.
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    ForkArtistSectionTitle("Álbumes populares", colors)
                    if (detail.albums.isEmpty()) {
                        Text(stringResource(Res.string.artist_no_primary_releases), color = colors.secondaryText, fontSize = 13.sp)
                    } else {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        ) {
                            forkAlbums.forEach { album ->
                                SharedAlbumGridTile(
                                    item = album,
                                    colors = colors,
                                    onClick = { onAlbumSelected(album) },
                                    menuItems = albumMenuItems(album),
                                    onFavoriteToggled = onAlbumFavoriteToggled,
                                    tileSize = 180.dp,
                                )
                            }
                        }
                    }
                }
                // 5. "Con X": mixes basados en el artista (no radios de una canción).
                if (detail.albums.isNotEmpty()) {
                    val forkName = naviampMediaText(detail.artist.title)
                    val forkMixes = buildList {
                        add(Triple("Mix de $forkName", "Sus canciones y otras que suenan parecido", onArtistRadio))
                        if (detail.popularTracks.isNotEmpty()) {
                            add(Triple("$forkName: los clásicos", "Sus canciones más populares", onPopularPlay))
                            add(Triple("$forkName y parecidos", "A partir de sus éxitos", onPopularRadio))
                        }
                    }
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForkArtistSectionTitle("Con $forkName", colors)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        ) {
                            forkMixes.forEachIndexed { index, (title, subtitle, action) ->
                                val tint = listOf(forkHeaderColors.backgroundStart, forkHeaderColors.accent, forkHeaderColors.backgroundMid)[index % 3]
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier.width(230.dp).clip(RoundedCornerShape(10.dp)).clickable(onClick = action),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(230.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                androidx.compose.ui.graphics.Brush.linearGradient(listOf(tint, Color.Black.copy(alpha = 0.85f))),
                                            ),
                                    ) {
                                        Box(Modifier.align(Alignment.Center)) {
                                            NaviampCoverArt(
                                                detail.artist.coverArtUrl,
                                                colors,
                                                130.dp,
                                                65.dp,
                                                fallbackUrl = detail.artist.fallbackCoverArtUrl,
                                                mediaKind = SharedMediaItemKind.Artist,
                                            )
                                        }
                                        Text(
                                            title,
                                            color = Color.White,
                                            fontSize = 18.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.align(Alignment.BottomStart).padding(12.dp),
                                        )
                                    }
                                    Text(subtitle, color = colors.secondaryText, fontSize = 13.sp, maxLines = 2, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
                if (detail.playlistsVisible && detail.playlists.items.isNotEmpty()) {
                    ArtistPlaylistsSection(detail.playlists, colors, onPlaylistSelected, onPlaylistsRefresh, artistPlaylistLayout)
                }
                // 5. Artistas similares: fotos redondas en carrusel.
                if (detail.similarArtists.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForkArtistSectionTitle(stringResource(Res.string.discovery_similar_artists), colors)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                        ) {
                            detail.similarArtists.forEach { similar ->
                                val external = similar.externalUrl
                                val local = similar.localArtistId != null
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .width(120.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable(enabled = local || external != null) {
                                            if (local) onSimilarArtistSelected(similar) else if (external != null) onSimilarArtistExternalSelected(external)
                                        }
                                        .padding(4.dp),
                                ) {
                                    NaviampCoverArt(similar.imageUrl, colors, 112.dp, 56.dp, mediaKind = SharedMediaItemKind.Artist)
                                    Text(
                                        naviampMediaText(similar.title),
                                        color = if (local) colors.primaryText else colors.secondaryText,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis,
                                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }
                // 6. Apariciones en: otros álbumes y recopilatorios.
                if (detail.appearanceAlbums.isNotEmpty() || detail.appearanceTracks.isNotEmpty()) {
                    val visibleAppearances = appearanceState.visibleCount
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForkArtistSectionTitle(stringResource(Res.string.artist_appears_on), colors)
                        if (detail.appearanceAlbums.isNotEmpty()) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).testTag("artist_appearance_albums"),
                            ) {
                                detail.appearanceAlbums.forEach { album ->
                                    SharedAlbumGridTile(
                                        item = album,
                                        colors = colors,
                                        onClick = { onAlbumSelected(album) },
                                        menuItems = albumMenuItems(album),
                                        onFavoriteToggled = onAlbumFavoriteToggled,
                                        tileSize = 150.dp,
                                    )
                                }
                            }
                        }
                        detail.appearanceTracks.take(visibleAppearances).forEach { track ->
                            TrackRow(
                                track,
                                colors,
                                onTrackAction = onPopularTrackAction,
                                canSelect = true,
                                canStartRadio = true,
                                canAddToQueue = true,
                                canDownload = true,
                                canAddToPlaylist = true,
                            )
                        }
                        if (detail.appearanceTracks.size > visibleAppearances) {
                            TextButton(onClick = appearanceState::showMore) {
                                Text(stringResource(Res.string.artist_appearances_load_more))
                            }
                        }
                    }
                }
                if (detail.appearanceLoadFailed) {
                    Text(stringResource(Res.string.artist_appearances_failed), color = colors.secondaryText)
                }
                // 7. Acerca de: tarjeta con la foto de fondo y el comienzo de la biografía.
                val forkBio = remember(detail.biography) {
                    detail.biography?.normalizedProviderDescription()?.toProviderRichText()?.text?.takeIf { it.isNotBlank() }
                }
                if (forkBio != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ForkArtistSectionTitle("Acerca de", colors)
                        BoxWithConstraints(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, Color.White.copy(alpha = 0.22f), RoundedCornerShape(16.dp))
                                .clickable { forkAboutOpen = true },
                        ) {
                            NaviampCoverArt(
                                detail.artist.coverArtUrl,
                                colors,
                                maxWidth,
                                0.dp,
                                fallbackUrl = detail.artist.fallbackCoverArtUrl,
                                mediaKind = SharedMediaItemKind.Artist,
                            )
                            Box(
                                Modifier.fillMaxSize().background(
                                    androidx.compose.ui.graphics.Brush.verticalGradient(
                                        listOf(Color.Black.copy(alpha = 0.1f), Color.Black.copy(alpha = 0.85f)),
                                    ),
                                ),
                            )
                            Column(
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.align(Alignment.BottomStart).padding(14.dp),
                            ) {
                                Text(naviampMediaText(detail.artist.title), color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                                Text(forkBio, color = Color.White.copy(alpha = 0.85f), fontSize = 13.sp, lineHeight = 18.sp, maxLines = 3, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }
            }
        }
        // Barra de arriba: atrás y ⋮ en círculos translúcidos; al bajar aparece el nombre con el color de la foto.
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .background(forkHeaderColors.backgroundStart.copy(alpha = forkProgress * 0.95f))
                .padding(horizontal = 8.dp, vertical = 6.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f))
                    .clickable(onClick = onBack),
            ) {
                Icon(NaviampIcons.Back, contentDescription = stringResource(Res.string.common_back), tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Text(
                naviampMediaText(detail.artist.title),
                color = colors.primaryText.copy(alpha = forkProgress),
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(40.dp)
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(Color.Black.copy(alpha = 0.35f)),
            ) {
                NaviampRowOverflowMenu(colors = colors, items = forkMenuItems, buttonSize = 40.dp, iconSize = 24.dp)
            }
        }
    }

    if (forkAboutOpen) {
        // v44: "Acerca de" es una pantalla completa (como una playlist), no un aviso emergente.
        androidx.compose.ui.window.Dialog(
            onDismissRequest = { forkAboutOpen = false },
            properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
        ) {
            Column(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF121212))
                    .verticalScroll(rememberScrollState()),
            ) {
                BoxWithConstraints(Modifier.fillMaxWidth().height(320.dp)) {
                    NaviampCoverArt(
                        detail.artist.coverArtUrl,
                        colors,
                        maxWidth,
                        0.dp,
                        fallbackUrl = detail.artist.fallbackCoverArtUrl,
                        mediaKind = SharedMediaItemKind.Artist,
                    )
                    Box(
                        Modifier.fillMaxSize().background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(listOf(Color.Black.copy(alpha = 0.35f), Color.Transparent, Color(0xFF121212))),
                        ),
                    )
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .windowInsetsPadding(androidx.compose.foundation.layout.WindowInsets.statusBars)
                            .padding(12.dp)
                            .size(44.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.Black.copy(alpha = 0.45f))
                            .clickable { forkAboutOpen = false },
                    ) {
                        Icon(NaviampIcons.Back, contentDescription = "Atrás", tint = Color.White, modifier = Modifier.size(26.dp))
                    }
                    Text(
                        naviampMediaText(detail.artist.title),
                        color = Color.White,
                        fontSize = 30.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.align(Alignment.BottomStart).padding(horizontal = 18.dp, vertical = 10.dp),
                    )
                }
                Column(Modifier.padding(horizontal = 18.dp, vertical = 8.dp)) {
                    NaviampProviderDescription(detail.biography, detail.artist.id + "#about", colors)
                }
                Spacer(Modifier.height(48.dp))
            }
        }
    }

    if (addArtistToPlaylistOpen) {
        AddToPlaylistDialog(
            title = detail.artist.title,
            colors = colors,
            playlists = playlistChoices,
            status = playlistActionStatus,
            onDismissRequest = { addArtistToPlaylistOpen = false },
            onAddToExisting = { playlist ->
                addArtistToPlaylistOpen = false
                onArtistAddToPlaylist(playlist)
            },
            onCreateAndAdd = { name ->
                addArtistToPlaylistOpen = false
                onArtistCreatePlaylistAndAdd(name)
            },
        )
    }

    albumForPlaylist?.let { album ->
        AddToPlaylistDialog(
            title = album.title,
            colors = colors,
            playlists = playlistChoices,
            status = playlistActionStatus,
            onDismissRequest = { albumForPlaylist = null },
            onAddToExisting = { playlist ->
                albumForPlaylist = null
                onAlbumAction(
                    NaviampArtistAlbumActionRequest(
                        album,
                        NaviampArtistAlbumCommand.AddToPlaylist(playlist),
                    ),
                )
            },
            onCreateAndAdd = { name ->
                albumForPlaylist = null
                onAlbumAction(
                    NaviampArtistAlbumActionRequest(
                        album,
                        NaviampArtistAlbumCommand.CreatePlaylistAndAdd(name),
                    ),
                )
            },
        )
    }

    if (artistImageOpen) {
        ExpandedMediaImageDialog(
            imageUrl = detail.artist.coverArtUrl,
            fallbackImageUrl = detail.artist.fallbackCoverArtUrl,
            colors = colors,
            onDismissRequest = { artistImageOpen = false },
        )
    }
}

@Composable
private fun ForkArtistLikedScreen(
    colors: NaviampColors,
    artistName: String,
    tracks: List<app.naviamp.domain.Track>,
    rows: List<SharedTrackRowUi>,
    onTrackAction: (SharedTrackRowActionRequest) -> Unit,
    onBack: () -> Unit,
) {
    val title = "Canciones que te gustan de $artistName"
    val play: (Boolean) -> Unit = { shuffle ->
        ForkUi.playingFrom = title to rows.map { it.id }.toSet()
        app.naviamp.domain.settings.ForkCloud.playTracks?.invoke(tracks, shuffle)
    }
    Column(Modifier.fillMaxSize()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
                Icon(NaviampIcons.Back, contentDescription = stringResource(Res.string.common_back), tint = colors.primaryText, modifier = Modifier.size(24.dp))
            }
            Text(title, color = colors.primaryText, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(bottom = ForkUi.bottomOverlay + 16.dp)
                .padding(horizontal = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ForkLikedArt(110.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("Canciones que te gustan", color = colors.primaryText, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                    Text(artistName + " · " + tracks.size + (if (tracks.size == 1) " canción" else " canciones"), color = colors.secondaryText, fontSize = 14.sp)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                IconButton(
                    onClick = { app.naviamp.domain.settings.ForkCloud.downloadTracks?.invoke(title, tracks) },
                    enabled = tracks.isNotEmpty(),
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(NaviampIcons.Downloads, contentDescription = "Descargar todas", tint = colors.primaryText, modifier = Modifier.size(28.dp))
                }
                Box(Modifier.weight(1f))
                IconButton(onClick = { play(true) }, enabled = tracks.size > 1, modifier = Modifier.size(48.dp)) {
                    Icon(NaviampTransportIcons.Shuffle, contentDescription = "Aleatorio", tint = colors.primaryText, modifier = Modifier.size(28.dp))
                }
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .padding(start = 8.dp)
                        .size(58.dp)
                        .clip(androidx.compose.foundation.shape.CircleShape)
                        .background(if (tracks.isNotEmpty()) NaviampColors.Dark.accent else colors.mutedText)
                        .clickable(enabled = tracks.isNotEmpty()) { play(false) },
                ) {
                    Icon(NaviampTransportIcons.Play, contentDescription = "Reproducir", tint = Color.Black, modifier = Modifier.size(32.dp))
                }
            }
            rows.forEach { row ->
                TrackRow(
                    row,
                    colors,
                    onTrackAction = onTrackAction,
                    canSelect = true,
                    canStartRadio = true,
                    canAddToQueue = true,
                    canDownload = true,
                    canAddToPlaylist = true,
                    verticalPadding = 5.dp,
                )
            }
        }
    }
}

@Composable
private fun ForkArtistSectionTitle(title: String, colors: NaviampColors) {
    Text(title, color = colors.primaryText, fontSize = 21.sp, fontWeight = FontWeight.Bold)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ArtistSectionMediaCollection(
    items: List<SharedMediaItemUi>,
    layout: AlbumCollectionLayout,
    mediaKind: SharedMediaItemKind,
    colors: NaviampColors,
    onSelected: (SharedMediaItemUi) -> Unit,
    menuItems: (SharedMediaItemUi) -> List<NaviampRowMenuItem> = { emptyList() },
    onFavoriteToggled: ((SharedMediaItemUi) -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Box(modifier.fillMaxWidth()) {
        if (layout == AlbumCollectionLayout.Grid) {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val tileSize = artistAlbumGridTileSize(maxWidth)
                FlowRow(
                    modifier = Modifier.fillMaxWidth().testTag("artist_section_grid"),
                    horizontalArrangement = Arrangement.spacedBy(ArtistAlbumGridSpacing),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    items.forEach { item ->
                        SharedMediaGridTile(item = item, mediaKind = mediaKind, colors = colors,
                            onClick = { onSelected(item) }, menuItems = menuItems(item),
                            onFavoriteToggled = onFavoriteToggled, tileSize = tileSize,
                            modifier = Modifier.testTag("artist_section_item:${item.id}"))
                    }
                }
            }
        } else {
            Column(Modifier.fillMaxWidth().testTag("artist_section_list"), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                items.forEach { item ->
                    SharedMediaRow(item = item, mediaKind = mediaKind, colors = colors,
                        onClick = { onSelected(item) }, menuItems = menuItems(item),
                        onFavoriteToggled = onFavoriteToggled,
                        modifier = Modifier.testTag("artist_section_item:${item.id}"))
                }
            }
        }
    }
}

private val ArtistAlbumGridSpacing = 6.dp
private val ArtistAlbumGridPreferredTileSize = 144.dp

internal fun artistAlbumGridTileSize(availableWidth: Dp): Dp =
    minOf(
        ArtistAlbumGridPreferredTileSize,
        ((availableWidth - ArtistAlbumGridSpacing) / 2f).coerceAtLeast(1.dp),
    )

@Composable
private fun SimilarArtistRow(
    artist: SharedSimilarArtistUi,
    colors: NaviampColors,
    onSimilarArtistSelected: (SharedSimilarArtistUi) -> Unit,
    onSimilarArtistExternalSelected: (String) -> Unit,
) {
    val opensLocalArtist = artist.localArtistId != null
    val externalUrl = artist.externalUrl
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(5.dp))
            .background(Color.Black.copy(alpha = 0.12f))
            .clickable(enabled = opensLocalArtist || externalUrl != null) {
                if (opensLocalArtist) {
                    onSimilarArtistSelected(artist)
                } else if (externalUrl != null) {
                    onSimilarArtistExternalSelected(externalUrl)
                }
            }
            .padding(horizontal = 8.dp, vertical = 6.dp),
    ) {
        NaviampCoverArt(artist.imageUrl, colors, 42.dp, 21.dp, mediaKind = SharedMediaItemKind.Artist)
        Column(
            verticalArrangement = Arrangement.spacedBy(1.dp),
            modifier = Modifier.weight(1f),
        ) {
            Text(
                naviampMediaText(artist.title),
                color = colors.primaryText,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                naviampMediaText(artist.displaySubtitle()),
                color = colors.secondaryText,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!opensLocalArtist && externalUrl != null) {
            NaviampTooltip(stringResource(Res.string.misc2_view_in_browser), colors) {
                IconButton(
                    onClick = { onSimilarArtistExternalSelected(externalUrl) },
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = NaviampIcons.ExternalLink,
                        contentDescription = stringResource(Res.string.misc2_view_in_browser),
                        tint = colors.secondaryText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        } else {
            Icon(
                imageVector = NaviampIcons.ChevronRight,
                contentDescription = null,
                tint = colors.secondaryText,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

private val ArtistActionsExpandedMinWidth = 232.dp
