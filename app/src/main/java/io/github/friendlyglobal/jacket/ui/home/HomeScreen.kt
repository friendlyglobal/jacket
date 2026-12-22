package io.github.friendlyglobal.jacket.ui.home

import io.github.friendlyglobal.jacket.ui.crease
import io.github.friendlyglobal.jacket.ui.roomForTwoPanes
import androidx.compose.animation.togetherWith
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.AnimatedContent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.calculateEndPadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearWavyProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.material3.ripple
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.data.LibrarySort
import io.github.friendlyglobal.jacket.data.LibraryState
import io.github.friendlyglobal.jacket.data.readingStreak
import io.github.friendlyglobal.jacket.reader.Aloud
import io.github.friendlyglobal.jacket.importer.BookImporter
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.CoverSpot
import io.github.friendlyglobal.jacket.ui.Haptics
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.pressScale
import io.github.friendlyglobal.jacket.ui.rememberHaptics
import io.github.friendlyglobal.jacket.ui.sharedCover
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.FilledTonalButton
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.Dp
import io.github.friendlyglobal.jacket.widget.canListen
import androidx.compose.runtime.rememberCoroutineScope
import io.github.friendlyglobal.jacket.data.BookCollection
import io.github.friendlyglobal.jacket.data.LibraryOrganizer
import io.github.friendlyglobal.jacket.data.arrangeShelf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.activity.compose.BackHandler
import androidx.compose.material3.FloatingActionButtonMenu
import androidx.compose.material3.FloatingActionButtonMenuItem
import androidx.compose.material3.ToggleFloatingActionButton
import androidx.compose.material3.ToggleFloatingActionButtonDefaults
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.onLongClick
import androidx.compose.ui.semantics.role
import io.github.friendlyglobal.jacket.ui.asHeading
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.ui.fitOnOneLine
import io.github.friendlyglobal.jacket.ui.spoken
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.VisualTransformation

@Composable
fun HomeScreen(
    state: LibraryState,
    outerAvailable: Boolean,
    importing: Boolean,
    snackbar: SnackbarHostState,
    onImport: (List<Uri>) -> Unit,
    onOpen: (Book, CoverSpot) -> Unit,
    onShowOnCover: (Book) -> Unit,
    onDelete: (Book) -> Unit,
    onSort: (LibrarySort) -> Unit,
    onOpenSettings: () -> Unit,
    missing: Set<String> = emptySet(),
    onShelf: (Boolean) -> Unit = {},
    onFinished: (Book, Boolean) -> Unit = { _, _ -> },
    grid: LazyGridState = rememberLazyGridState(),
    /** This library is coming back into view from Settings (its gear has a turn to undo). */
    backFromSettings: Boolean = false,
    /** Opens the book that comes with the app, offered while the library is empty. */
    onSample: () -> Unit = {},
    /** The phone folds: the empty library speaks of its outer screen (see Foldables). */
    foldable: Boolean = false,
    /** Opens the book and starts reading it aloud: the Listen button of the "Continue reading" card. */
    onListen: ((Book) -> Unit)? = null,
    /** Pins, collections, a book's details and cover, the grid or the list; without it, none are offered. */
    organizer: LibraryOrganizer? = null,
    /** Jacket's shelf of free classics; the + menu and the empty library offer it. */
    onFreeBooks: () -> Unit = {},
    /** Opens "Your reading" from the line of today's reading; without it, the line is only a line. */
    onReading: (() -> Unit)? = null,
    /** The book being read aloud with no reader open, and whether the voice is reading or paused: its cover says so. */
    aloud: Aloud? = null,
    /** Pauses the voice (false) or has it read on (true), from the "Continue reading" card or the bar at the foot. */
    onAloud: (Boolean) -> Unit = {},
    /** Takes the voice a sentence back, and stops it: the bar at the foot of the library. */
    onAloudBack: () -> Unit = {},
    onAloudStop: () -> Unit = {},
    /** The locked PDFs whose password is remembered on this phone: their menu offers to forget it. */
    remembered: Set<String> = emptySet(),
    onForgetPassword: (Book) -> Unit = {},
) {
    val haptics = rememberHaptics()
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (uris.isNotEmpty()) onImport(uris)
    }
    val addBooks = { haptics.tick(); picker.launch(BookImporter.MIME_TYPES) }
    var fabMenu by rememberSaveable { mutableStateOf(false) }
    var query by rememberSaveable { mutableStateOf("") }
    val hero = state.heroBook(missing)
    val finishedCount = state.books.count { it.isFinished }
    val onFinishedShelf = state.onFinishedShelf
    val shelf = remember(state.books, onFinishedShelf) { state.books.filter { it.isFinished == onFinishedShelf } }
    // Reading time today and the streak, if the reader wants them shown.
    val stats = state.settings.readingStats
    val today = remember(state.reading) { java.time.LocalDate.now() }
    val readToday = if (stats) ((state.reading[today.toString()] ?: 0L) / 60_000L).toInt() else 0
    val streak = if (stats) remember(state.reading, today) { readingStreak(state.reading, today) } else 0
    // "24 min today · Day 5", the way in to "Your reading". On a day with neither yet it is still
    // the way in, by the page's own name, once there has been any reading to show there.
    val readingLine = if (!stats || state.reading.isEmpty()) null else listOfNotNull(
        stringResource(R.string.stats_today, readToday).takeIf { readToday > 0 },
        stringResource(R.string.stats_streak, streak).takeIf { streak > 1 },
    ).joinToString(stringResource(R.string.separator)).ifEmpty { if (onReading != null) stringResource(R.string.reading_title) else null }
    // A collection shows all its books, finished or not; the shelves split the rest.
    val collection = state.settings.collection?.let { id -> state.collections.firstOrNull { it.id == id } }
    val source = if (collection != null) state.books else shelf
    val shown = remember(source, state.settings.sort, query, collection) { arrangeShelf(source, state.settings.sort, query, collection?.id) }
    val scope = rememberCoroutineScope()

    // What's being asked about: a book to remove, to sort into collections or to edit; a collection to name or delete.
    var removing by remember { mutableStateOf<Book?>(null) }
    var collectionsFor by remember { mutableStateOf<String?>(null) }
    var editing by remember { mutableStateOf<String?>(null) }
    var naming by remember { mutableStateOf<BookCollection?>(null) }
    var newCollection by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<BookCollection?>(null) }
    val actions = BookActions(
        onOpen = { if (it.id in missing) addBooks() else onOpen(it, CoverSpot.TILE) },
        onShowOnCover = onShowOnCover,
        onFinished = onFinished,
        onRemove = { removing = it },
        onPin = { book, pinned -> organizer?.setPinned(book.id, pinned) },
        onCollections = { collectionsFor = it.id },
        onEdit = { editing = it.id },
        organize = organizer != null,
        remembered = remembered,
        onForgetPassword = onForgetPassword,
    )

    // A window with little height (a phone on its side, a Flip's cover screen) keeps it for the
    // books: the bar is lower, and goes away as the shelves are scrolled.
    val short = shortWindow()
    val bar = if (short) TopAppBarDefaults.enterAlwaysScrollBehavior() else null
    // Wide (unfolded, a tablet), it is the same screen with more room: the card is told across the
    // whole width, and the shelves have the rest. On an open foldable each half has what the
    // screen outside shows, so that nothing lies across the crease.
    val wide = roomForTwoPanes() && !short
    val crease = crease()
    val window = with(LocalDensity.current) { LocalWindowInfo.current.containerSize.width.toDp() }
    Scaffold(
        modifier = if (bar == null) Modifier else Modifier.nestedScroll(bar.nestedScrollConnection),
        topBar = {
            TopAppBar(
                title = { Brand() },
                actions = {
                    // Today's reading is told up here where there is room, and leaves the shelves' head to the shelves.
                    if (wide && readingLine != null) ReadingLine(readingLine, onReading, Modifier.padding(end = 8.dp))
                    // A + floating over a window this low would cover what little it shows.
                    if (short && state.books.isNotEmpty()) AddButton(haptics, onFiles = addBooks, onFree = onFreeBooks)
                    SettingsButton(haptics, backFromSettings, onOpenSettings)
                },
                expandedHeight = if (short) 52.dp else TopAppBarDefaults.TopAppBarExpandedHeight,
                scrollBehavior = bar,
            )
        },
        bottomBar = {
            AloudBar(
                book = state.find(aloud?.bookId),
                playing = aloud?.playing == true,
                haptics = haptics,
                onOpen = { onOpen(it, if (it.id == hero?.id) CoverSpot.HERO else CoverSpot.TILE) },
                onPlay = onAloud,
                onBack = onAloudBack,
                onStop = onAloudStop,
                farHalf = crease?.let { window - it },
            )
        },
        floatingActionButton = {
            if (state.books.isNotEmpty() && !short) {
                // The + opens into Material's FAB menu, turning into a ✕: books from your files, or free ones.
                BackHandler(enabled = fabMenu) { fabMenu = false }
                val label = stringResource(R.string.library_add_books)
                FloatingActionButtonMenu(
                    expanded = fabMenu,
                    button = {
                        ToggleFloatingActionButton(
                            checked = fabMenu,
                            onCheckedChange = { haptics.tick(); fabMenu = it },
                            // A button that opens a menu, to a screen reader: "Add books, collapsed",
                            // not a tick box that is "not checked".
                            modifier = Modifier.clearAndSetSemantics {
                                contentDescription = label
                                role = Role.Button
                                onClick {
                                    fabMenu = !fabMenu
                                    true
                                }
                                if (fabMenu) {
                                    collapse {
                                        fabMenu = false
                                        true
                                    }
                                } else {
                                    expand {
                                        fabMenu = true
                                        true
                                    }
                                }
                            },
                        ) {
                            val icon by remember { derivedStateOf { if (checkedProgress > 0.5f) JacketIcons.Close else JacketIcons.Add } }
                            Icon(icon, null, with(ToggleFloatingActionButtonDefaults) { Modifier.animateIcon({ checkedProgress }) })
                        }
                    },
                ) {
                    FloatingActionButtonMenuItem(
                        onClick = { fabMenu = false; addBooks() },
                        icon = { Icon(LibraryIcons.Folder, null) },
                        text = { Text(stringResource(R.string.library_add_from_files)) },
                    )
                    FloatingActionButtonMenuItem(
                        onClick = { fabMenu = false; haptics.tick(); onFreeBooks() },
                        icon = { Icon(FreeBooks.Icon, null) },
                        text = { Text(stringResource(R.string.free_books_find)) },
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        // (On its side, a phone has its camera, and perhaps its navigation buttons, at one end.)
        val side = LocalLayoutDirection.current
        val sideStart = padding.calculateStartPadding(side)
        val sideEnd = padding.calculateEndPadding(side)
        // The shelves, with the "Continue reading" card at their head.
        val shelves: @Composable () -> Unit = {
            LazyVerticalGrid(
                columns = when {
                    // As many on each half as the screen outside has: an even number, with the crease between two of them.
                    crease != null -> GridCells.Fixed(2 * coversAcross((window - 48.dp) / 2, leastCover(window / 2)))
                    wide -> GridCells.Adaptive(minSize = 136.dp)
                    else -> GridCells.Adaptive(minSize = leastCover(window))
                },
                state = grid,
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    start = sideStart + 16.dp, end = sideEnd + 16.dp,
                    top = padding.calculateTopPadding() + 4.dp,
                    // Room for the + to stand clear of the last row.
                    bottom = padding.calculateBottomPadding() + if (short) 16.dp else 104.dp,
                ),
                horizontalArrangement = Arrangement.spacedBy(if (wide) 16.dp else CoverGap),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                if (hero != null && !onFinishedShelf) {
                    item(key = "hero", span = { GridItemSpan(maxLineSpan) }) {
                        // The shelves change under it: it moves over rather than jumping.
                        ContinueCard(
                            hero, outerAvailable, onOpen = { onOpen(it, CoverSpot.HERO) }, modifier = Modifier.animateItem(),
                            aloud = aloud?.takeIf { it.bookId == hero.id }?.playing,
                            haptics = haptics,
                            onListen = onListen,
                            onAloud = onAloud,
                            size = if (short) CardSize.COMPACT else if (wide) CardSize.WIDE else CardSize.USUAL,
                        )
                    }
                }
                item(key = "header", span = { GridItemSpan(maxLineSpan) }) {
                    LibraryHeader(
                        count = if (collection != null) source.count { collection.id in it.collections } else shelf.size,
                        sort = state.settings.sort,
                        onSort = onSort,
                        query = query,
                        onQuery = { query = it },
                        searchable = state.books.size > 6,
                        onFinishedShelf = onFinishedShelf && collection == null,
                        haptics = haptics,
                        modifier = Modifier.animateItem(),
                        reading = readingLine.takeUnless { wide },
                        onReading = onReading,
                        chips = {
                            // Once there's something to sort: a few books, or a collection already.
                            val sorted = state.collections.takeIf { organizer != null && (it.isNotEmpty() || state.books.size >= 3) }
                            if (finishedCount > 0 || sorted != null) {
                                ShelfChips(
                                    finishedCount = finishedCount,
                                    onFinishedShelf = onFinishedShelf,
                                    onShelf = onShelf,
                                    collections = sorted,
                                    selected = collection?.id,
                                    haptics = haptics,
                                    onSelect = { organizer?.showCollection(it) },
                                    onNew = { newCollection = true },
                                    onRename = { naming = it },
                                    onDelete = { deleting = it },
                                )
                            }
                        },
                    )
                }
                if (shown.isEmpty()) {
                    item(key = "nothing", span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            when {
                                query.isNotBlank() -> stringResource(R.string.library_no_match, query)
                                collection != null -> stringResource(R.string.library_collection_empty, collection.name)
                                else -> stringResource(R.string.library_all_finished)
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center,
                            modifier = Modifier.animateItem().padding(vertical = 32.dp),
                        )
                    }
                }
                items(shown, key = { it.id }) { book ->
                    BookTile(
                        book = book,
                        onCover = book.id == hero?.id && !onFinishedShelf,
                        missing = book.id in missing,
                        haptics = haptics,
                        actions = actions,
                        modifier = Modifier.animateItem(),
                        aloud = aloud?.takeIf { it.bookId == book.id }?.playing,
                    )
                }
            }
        }
        Box(Modifier.fillMaxSize()) {
            if (state.books.isEmpty()) {
                EmptyLibrary(
                    Modifier.padding(padding), foldable, onAdd = addBooks, onSample = { haptics.confirm(); onSample() },
                    onFreeBooks = { haptics.tick(); onFreeBooks() },
                )
            } else {
                shelves()
            }
            // The library dims while books come in, and clears as they land.
            AnimatedVisibility(visible = importing, enter = fadeIn(), exit = fadeOut()) {
                Box(
                    Modifier.fillMaxSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.32f)).clickable(enabled = false) {},
                    contentAlignment = Alignment.Center,
                ) { ContainedLoadingIndicator() }
            }
        }
    }

    removing?.let { book ->
        AlertDialog(
            onDismissRequest = { removing = null },
            title = { Text(stringResource(R.string.library_remove_title, book.title)) },
            text = { Text(stringResource(R.string.library_remove_message)) },
            confirmButton = {
                TextButton(onClick = { removing = null; haptics.confirm(); onDelete(book) }) { Text(stringResource(R.string.library_remove_confirm)) }
            },
            dismissButton = { TextButton(onClick = { removing = null }) { Text(stringResource(R.string.common_cancel)) } },
        )
    }
    if (organizer != null) {
        // Looked up afresh, so the ticks follow each change.
        state.find(collectionsFor)?.let { book ->
            CollectionsSheet(
                book = book,
                collections = state.collections,
                haptics = haptics,
                onChange = { organizer.setCollections(book.id, it) },
                onCreate = { organizer.createCollection(it) },
                onDismiss = { collectionsFor = null },
            )
        }
        state.find(editing)?.let { book ->
            EditBookSheet(
                book = book,
                haptics = haptics,
                onDismiss = { editing = null },
                onSave = { title, author, cover ->
                    editing = null
                    if (title != book.title || author != book.author) organizer.editDetails(book.id, title, author)
                    when (cover) {
                        CoverChange.Original -> organizer.setCover(book.id, null)
                        is CoverChange.Photo -> organizer.setCover(book.id, cover.image)
                        // Drawn at full size with the title and author as saved.
                        is CoverChange.Design -> scope.launch {
                            val image = withContext(Dispatchers.Default) { CoverDesigns.render(cover.design, title, author) }
                            organizer.setCover(book.id, image, cover.design.color)
                        }
                        null -> Unit
                    }
                },
            )
        }
        if (newCollection) {
            NameDialog(
                title = stringResource(R.string.library_collection_new),
                initial = "",
                confirm = stringResource(R.string.common_create),
                onDismiss = { newCollection = false },
                onConfirm = { name ->
                    newCollection = false
                    haptics.confirm()
                    organizer.showCollection(organizer.createCollection(name))
                },
            )
        }
        naming?.let { collection ->
            NameDialog(
                title = stringResource(R.string.library_collection_rename),
                initial = collection.name,
                confirm = stringResource(R.string.common_save),
                onDismiss = { naming = null },
                onConfirm = { name -> naming = null; organizer.renameCollection(collection.id, name) },
            )
        }
        deleting?.let { collection ->
            DeleteCollectionDialog(
                collection = collection,
                onDismiss = { deleting = null },
                onConfirm = { deleting = null; haptics.confirm(); organizer.deleteCollection(collection.id) },
            )
        }
    }
}

/**
 * The book on the "Continue reading" card: the one you're reading, if its file is here (after a
 * restore it may not be yet).
 */
internal fun LibraryState.heroBook(missing: Set<String>): Book? =
    current?.takeIf { !it.isFinished && it.id !in missing }
        ?: books.filter { !it.isFinished && it.id !in missing }.maxByOrNull { maxOf(it.lastOpenedAt, it.addedAt) }

/** Showing the finished shelf, which only exists once something is on it (and has no hero card). */
internal val LibraryState.onFinishedShelf: Boolean get() = settings.showFinished && books.any { it.isFinished }

@Composable
private fun Brand() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        // The app icon's mark, in the current book's colour.
        Icon(
            painterResource(R.drawable.ic_brand_mark), null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.height(26.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
    }
}

/** The + on the top bar, where there's no room for one that floats: books from your files, or free ones. */
@Composable
private fun AddButton(haptics: Haptics, onFiles: () -> Unit, onFree: () -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        FilledTonalIconButton(onClick = { haptics.tick(); open = true }, modifier = Modifier.padding(end = 4.dp)) {
            Icon(JacketIcons.Add, stringResource(R.string.library_add_books))
        }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            DropdownMenuItem(
                text = { Text(stringResource(R.string.library_add_from_files)) }, leadingIcon = { Icon(LibraryIcons.Folder, null) },
                onClick = { open = false; onFiles() },
            )
            DropdownMenuItem(
                text = { Text(stringResource(R.string.free_books_find)) }, leadingIcon = { Icon(FreeBooks.Icon, null) },
                onClick = { open = false; haptics.tick(); onFree() },
            )
        }
    }
}

/**
 * The way into Settings: a gear that turns a notch under your thumb, a quarter turn as it takes
 * you there, and back again when you return. A quarter turn of an eight-toothed gear looks like
 * where it started, so it can rest at either end.
 */
@Composable
private fun SettingsButton(haptics: Haptics, backFromSettings: Boolean, onClick: () -> Unit) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    var leaving by remember { mutableStateOf(false) }
    val turn = remember { Animatable(if (backFromSettings) GEAR_TURN else 0f) }
    val spring = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
    LaunchedEffect(pressed, leaving) {
        turn.animateTo(if (leaving) GEAR_TURN else if (pressed) GEAR_TURN / 3f else 0f, spring)
    }
    FilledTonalIconButton(
        onClick = {
            haptics.tick()
            leaving = true
            onClick()
        },
        interactionSource = interaction,
        modifier = Modifier.padding(end = 8.dp),
    ) {
        Icon(
            JacketIcons.Settings, stringResource(R.string.library_profile_and_settings),
            Modifier.graphicsLayer { rotationZ = turn.value },
        )
    }
}

private const val GEAR_TURN = 90f

/** How much room the "Continue reading" card has: a window with little height, a phone's, or one wide enough to tell it in two halves. */
private enum class CardSize { COMPACT, USUAL, WIDE }

/**
 * The book on your cover screen, one tap from where you left off: reading it (the card), or
 * listening to it (its Listen button, which pauses the voice and takes it up again while the book
 * is being read aloud).
 *
 * In a wide window it is told in two halves: which book it is, then where you are in it and the
 * ways on. On an open foldable they are the halves of the screen.
 */
@Composable
private fun ContinueCard(
    book: Book,
    outerAvailable: Boolean,
    onOpen: (Book) -> Unit,
    modifier: Modifier = Modifier,
    /** The book is being read aloud: true while the voice reads, false while it is paused; null when it isn't. */
    aloud: Boolean? = null,
    haptics: Haptics? = null,
    /** Opens the book and starts reading it aloud; null for no Listen button. */
    onListen: ((Book) -> Unit)? = null,
    /** Pauses the voice (false) or has it read on (true). */
    onAloud: (Boolean) -> Unit = {},
    /** [CardSize.COMPACT] is half as tall: a smaller cover, and Listen beside the words. */
    size: CardSize = CardSize.USUAL,
) {
    val interaction = remember { MutableInteractionSource() }
    // Back from reading, the line runs on to where you got to.
    val progress = animateFloatAsState(book.progress, WavyProgressIndicatorDefaults.ProgressAnimationSpec, label = "progress")
    val listens = onListen != null && haptics != null && book.canListen
    val compact = size == CardSize.COMPACT
    val wide = size == CardSize.WIDE
    val cover: @Composable (Dp) -> Unit = { width ->
        CoverImage(
            book,
            // The clip stays outside the shared cover: in flight it is drawn scaled, corners and all.
            // (The card says the title in words: "Cover of" the same title isn't said as well.)
            Modifier.width(width).aspectRatio(2f / 3f).clip(RoundedCornerShape(if (wide) 14.dp else 10.dp)).sharedCover(book.id, CoverSpot.HERO).decorative(),
            maxHeight = if (wide) 900 else 600,
        )
    }
    val words: @Composable () -> Unit = {
        if (!compact) Text(
            if (book.isNew) stringResource(R.string.library_start_reading) else stringResource(R.string.library_continue_reading),
            style = MaterialTheme.typography.labelMedium, letterSpacing = 1.4.sp, fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(if (wide) 8.dp else 4.dp))
        Text(
            book.title, maxLines = if (compact) 1 else if (wide) 3 else 2, overflow = TextOverflow.Ellipsis,
            style = when (size) {
                CardSize.COMPACT -> MaterialTheme.typography.titleMediumEmphasized
                CardSize.USUAL -> MaterialTheme.typography.titleLargeEmphasized
                CardSize.WIDE -> MaterialTheme.typography.headlineSmallEmphasized
            },
            modifier = Modifier.saidAloud(book.title, aloud),
        )
        if (book.author.isNotEmpty()) {
            if (wide) Spacer(Modifier.height(4.dp))
            Text(book.author, style = if (wide) MaterialTheme.typography.bodyLarge else MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
    val place: @Composable () -> Unit = {
        // The line is the words under it ("42% read") for the eye: it isn't read out too.
        LinearWavyProgressIndicator(
            progress = { progress.value },
            modifier = Modifier.fillMaxWidth().decorative(),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.18f),
        )
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            HeroListeningMark(aloud)
            Text(book.statusLabel(LocalResources.current), style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
            AnimatedVisibility(outerAvailable) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary) {
                    Row(Modifier.padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(JacketIcons.OuterScreen, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onPrimary)
                        Spacer(Modifier.width(6.dp))
                        Text(stringResource(R.string.library_on_your_cover), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
        }
    }
    Card(
        onClick = { onOpen(book) },
        interactionSource = interaction,
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
        modifier = modifier.fillMaxWidth().pressScale(interaction, pressed = if (wide) 0.99f else 0.98f),
    ) {
        if (wide) {
            Row(
                Modifier.padding(20.dp),
                horizontalArrangement = Arrangement.spacedBy(32.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                    cover(108.dp)
                    Spacer(Modifier.width(16.dp))
                    Column(Modifier.weight(1f)) { words() }
                }
                Column(Modifier.weight(1f)) {
                    place()
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onOpen(book) }, shapes = ButtonDefaults.shapes(), modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Icon(JacketIcons.Book, null, Modifier.size(ButtonDefaults.IconSize))
                            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                            Text(stringResource(R.string.library_read), maxLines = 1, autoSize = fitOnOneLine(MaterialTheme.typography.labelLarge))
                        }
                        if (listens) ListenButton(aloud, haptics, onListen = { onListen(book) }, onAloud = onAloud, modifier = Modifier.weight(1f).heightIn(min = 48.dp))
                    }
                }
            }
            return@Card
        }
        Row(Modifier.padding(if (compact) 12.dp else 16.dp), verticalAlignment = Alignment.CenterVertically) {
            cover(if (compact) 60.dp else 96.dp)
            Spacer(Modifier.width(if (compact) 14.dp else 18.dp))
            Column(Modifier.weight(1f)) {
                words()
                Spacer(Modifier.height(if (compact) 8.dp else 12.dp))
                place()
                // Formats that can be read aloud: listening is one tap from the library, as reading is.
                // (Under the words, where it has the card's width: a narrow screen has no room beside them.)
                if (listens && !compact) {
                    Spacer(Modifier.height(12.dp))
                    ListenButton(aloud, haptics, onListen = { onListen(book) }, onAloud = onAloud, modifier = Modifier.heightIn(min = 40.dp))
                }
            }
            if (listens && compact) {
                Spacer(Modifier.width(8.dp))
                FilledTonalIconButton(
                    onClick = {
                        when (aloud) {
                            null -> { haptics.tick(); onListen(book) }
                            else -> { haptics.toggle(!aloud); onAloud(!aloud) }
                        }
                    },
                ) {
                    val (icon, label) = listenFace(aloud)
                    Icon(icon, stringResource(label))
                }
            }
        }
    }
}

/**
 * Listen, on the "Continue reading" card: opens the book and starts reading it aloud.
 * While the book is being read aloud (the voice reading on with the book shut), the same button
 * pauses the voice ("Pause") and takes it up again ("Resume"), where it stands.
 */
@Composable
private fun ListenButton(
    /** The book is being read aloud: true while the voice reads, false while it is paused; null when it isn't. */
    aloud: Boolean?,
    haptics: Haptics,
    onListen: () -> Unit,
    onAloud: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    FilledTonalButton(
        onClick = {
            when (aloud) {
                null -> { haptics.tick(); onListen() }
                else -> { haptics.toggle(!aloud); onAloud(!aloud) }
            }
        },
        shapes = ButtonDefaults.shapes(),
        modifier = modifier,
    ) {
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            targetState = aloud,
            transitionSpec = { fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "listen-button",
        ) { reading ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                val (icon, label) = listenFace(reading)
                Icon(icon, null, Modifier.size(ButtonDefaults.IconSize))
                Spacer(Modifier.width(ButtonDefaults.IconSpacing))
                Text(stringResource(label), maxLines = 1, autoSize = fitOnOneLine(MaterialTheme.typography.labelLarge))
            }
        }
    }
}

/** What the Listen button shows and says: listen, or pause and resume while the book is being read [aloud]. */
private fun listenFace(aloud: Boolean?) = when (aloud) {
    null -> JacketIcons.Headphones to R.string.library_listen
    true -> JacketIcons.Pause to R.string.listen_pause
    false -> JacketIcons.Play to R.string.library_resume
}

/**
 * What a screen reader says of a book's [title] where it stands on the "Continue reading" card:
 * the title, and that the book is being read aloud ("Moby Dick, being read aloud"), or that
 * read-aloud is paused in it. The small mark beside the book's progress says the same to the eye.
 */
@Composable
private fun Modifier.saidAloud(title: String, aloud: Boolean?): Modifier {
    if (aloud == null) return this
    val said = spoken(stringResource(R.string.list_separator), title, aloudLabel(aloud))
    return semantics { contentDescription = said }
}

/** "Being read aloud", or that read-aloud is paused. */
@Composable
private fun aloudLabel(playing: Boolean): String =
    if (playing) stringResource(R.string.library_being_read_aloud) else stringResource(R.string.library_read_aloud_paused)

/**
 * The listening mark on the "Continue reading" card, ahead of how far through the book is: it
 * unfolds into the line when the voice starts in the book, and folds away when it stops.
 */
@Composable
private fun HeroListeningMark(aloud: Boolean?) {
    val motion = MaterialTheme.motionScheme
    // (It keeps its last look while it folds away.)
    val playing = remember { booleanArrayOf(false) }
    if (aloud != null) playing[0] = aloud
    AnimatedVisibility(
        visible = aloud != null,
        enter = expandHorizontally(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
        exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
    ) {
        Row {
            ListeningMark(playing[0], LocalContentColor.current, Modifier.size(14.dp))
            Spacer(Modifier.width(8.dp))
        }
    }
}

/** Between two covers on a shelf. */
private val CoverGap = 14.dp

/** The narrowest a cover is on a screen [width] wide: three to a row on a phone, and on half an open foldable. */
private fun leastCover(width: Dp): Dp = if (width < 400.dp) 94.dp else 112.dp

/** How many covers, none narrower than [least], fit across [width]. */
private fun coversAcross(width: Dp, least: Dp): Int = ((width + CoverGap) / (least + CoverGap)).toInt().coerceAtLeast(2)

/** Windows lower than this keep what height they have for the books: see [shortWindow]. */
private val SHORT_BELOW = 480.dp

/** The window has little height: a phone on its side, or the cover screen of one that flips shut. */
@Composable
internal fun shortWindow(): Boolean =
    with(LocalDensity.current) { LocalWindowInfo.current.containerSize.height.toDp() } < SHORT_BELOW

/**
 * The head of the shelves, in as little height as it can be told: the library's name, how many
 * books and today's reading in one line, the shelves and collections in the next, and the search
 * with the order beside it in the last. Given the width, the search goes up beside the name.
 */
@Composable
private fun LibraryHeader(
    count: Int,
    sort: LibrarySort,
    onSort: (LibrarySort) -> Unit,
    query: String,
    onQuery: (String) -> Unit,
    searchable: Boolean,
    onFinishedShelf: Boolean,
    haptics: Haptics,
    modifier: Modifier = Modifier,
    /** Today's reading in a line ("24 min today · Day 5"); null when there is none to tell, or the reader has it switched off. */
    reading: String? = null,
    /** Opens "Your reading". */
    onReading: (() -> Unit)? = null,
    /** The shelves' and collections' chips. */
    chips: @Composable () -> Unit = {},
) {
    BoxWithConstraints(modifier.padding(top = 2.dp)) {
        val searches = searchable || query.isNotEmpty()
        val oneRow = searches && maxWidth >= SEARCH_BESIDE_FROM
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Its name and today's reading, side by side where they fit, else one under the other.
                FlowRow(
                    Modifier.weight(1f).padding(end = if (oneRow) 12.dp else 0.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    itemVerticalAlignment = Alignment.CenterVertically,
                ) {
                    LibraryName(onFinishedShelf, count, Modifier.padding(end = 8.dp))
                    // (It keeps the words it had while it folds away.)
                    val said = remember { arrayOf("") }
                    if (reading != null) said[0] = reading
                    val motion = MaterialTheme.motionScheme
                    AnimatedVisibility(
                        visible = reading != null,
                        enter = expandHorizontally(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec()),
                        exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                    ) {
                        // (Its words line up with the edge: the room around them for a finger hangs outside.)
                        ReadingLine(reading ?: said[0], onReading, Modifier.offset(x = 4.dp))
                    }
                }
                // (It has the far half of an open foldable, less the button beside it.)
                if (oneRow) SearchField(query, onQuery, Modifier.width(((this@BoxWithConstraints.maxWidth - 16.dp) / 2 - 48.dp).coerceIn(230.dp, 360.dp)))
                if (oneRow || !searches) SortButton(sort, onSort, haptics)
            }
            chips()
            if (searches && !oneRow) {
                Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    SearchField(query, onQuery, Modifier.weight(1f))
                    SortButton(sort, onSort, haptics)
                }
            }
        }
    }
}

/** A header at least this wide has the search beside the library's name. */
private val SEARCH_BESIDE_FROM = 500.dp

/** "Library", or "Finished", and how many books there are. */
@Composable
private fun LibraryName(finished: Boolean, count: Int, modifier: Modifier = Modifier) {
    Box(modifier.heightIn(min = 48.dp), contentAlignment = Alignment.CenterStart) {
    Row {
        AnimatedContent(
            targetState = finished,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            label = "shelf-title",
            modifier = Modifier.alignByBaseline(),
        ) { done ->
            Text(
                if (done) stringResource(R.string.library_title_finished) else stringResource(R.string.library_title),
                style = MaterialTheme.typography.headlineSmallEmphasized,
                modifier = Modifier.asHeading(),
            )
        }
        Spacer(Modifier.width(10.dp))
        Text(
            pluralStringResource(R.plurals.library_book_count, count, count),
            style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.alignByBaseline(),
        )
    }
    }
}

/** A search field no taller than a finger needs, where Material's own is a form's. */
@Composable
private fun SearchField(query: String, onQuery: (String) -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }
    val colors = TextFieldDefaults.colors(
        focusedIndicatorColor = Color.Transparent,
        unfocusedIndicatorColor = Color.Transparent,
        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
    )
    val placeholder = stringResource(R.string.library_search_placeholder)
    val keyboard = LocalSoftwareKeyboardController.current
    BasicTextField(
        value = query,
        onValueChange = onQuery,
        singleLine = true,
        textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
        cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
        // (The shelves follow every letter: Search only puts the keyboard away.)
        keyboardActions = KeyboardActions(onSearch = { keyboard?.hide() }),
        interactionSource = interaction,
        modifier = modifier.heightIn(min = 48.dp),
        decorationBox = { field ->
            TextFieldDefaults.DecorationBox(
                value = query,
                innerTextField = field,
                enabled = true,
                singleLine = true,
                visualTransformation = VisualTransformation.None,
                interactionSource = interaction,
                placeholder = { Text(placeholder, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(JacketIcons.Search, null) },
                trailingIcon = if (query.isNotEmpty()) {
                    { IconButton(onClick = { onQuery("") }) { Icon(JacketIcons.Close, stringResource(R.string.library_clear_search)) } }
                } else null,
                shape = CircleShape,
                colors = colors,
                contentPadding = PaddingValues(vertical = 8.dp),
                container = { TextFieldDefaults.Container(enabled = true, isError = false, interactionSource = interaction, colors = colors, shape = CircleShape) },
            )
        },
    )
}

/** The order the books are in: a button that opens the choice of it, with today's ticked. */
@Composable
private fun SortButton(sort: LibrarySort, onSort: (LibrarySort) -> Unit, haptics: Haptics, modifier: Modifier = Modifier) {
    var open by remember { mutableStateOf(false) }
    val said = spoken(stringResource(R.string.list_separator), stringResource(R.string.library_sort), stringResource(sort.label))
    Box(modifier) {
        IconButton(onClick = { haptics.tick(); open = true }) { Icon(LibraryIcons.Sort, said) }
        DropdownMenu(expanded = open, onDismissRequest = { open = false }) {
            LibrarySort.entries.forEach { choice ->
                DropdownMenuItem(
                    text = { Text(stringResource(choice.label)) },
                    leadingIcon = { if (choice == sort) Icon(JacketIcons.Check, null) },
                    onClick = {
                        open = false
                        haptics.tick()
                        if (choice != sort) onSort(choice)
                    },
                    modifier = Modifier.semantics {
                        role = Role.RadioButton
                        selected = choice == sort
                    },
                )
            }
        }
    }
}

@Composable
private fun BookTile(
    book: Book,
    onCover: Boolean,
    missing: Boolean,
    haptics: Haptics,
    actions: BookActions,
    modifier: Modifier,
    /** The book is being read aloud: true while the voice reads, false while it is paused; null when it isn't. */
    aloud: Boolean? = null,
) {
    var menu by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    // To a screen reader a book is one thing with one name: its title, who wrote it, how far
    // through it you are, and what its badges say; not a "Cover of" the title, the title again
    // and the author, each a stop of its own. What its menu offers is offered as its actions.
    val resources = LocalResources.current
    val separator = stringResource(R.string.list_separator)
    val said = spoken(
        separator,
        book.title,
        // "Moby Dick, being read aloud": what the mark on its cover says to the eye.
        aloud?.let { aloudLabel(it) },
        book.author,
        if (missing) stringResource(R.string.library_add_file_again) else book.statusLabel(resources),
        stringResource(R.string.library_pinned).takeIf { book.isPinned },
        stringResource(R.string.library_on_cover_screen).takeIf { onCover },
    )
    val openLabel = stringResource(R.string.library_menu_open)
    val menuLabel = stringResource(R.string.library_more_options)
    val doing = bookActionsFor(book, onCover, haptics, actions)
    Column(
        modifier.clearAndSetSemantics {
            contentDescription = said
            onClick(label = openLabel) {
                actions.onOpen(book)
                true
            }
            onLongClick(label = menuLabel) {
                menu = true
                true
            }
            customActions = doing
        },
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .pressScale(interaction, held = menu)
                .clip(MaterialTheme.shapes.large)
                .combinedClickable(
                    interactionSource = interaction,
                    indication = ripple(),
                    onClick = { actions.onOpen(book) },
                    onLongClick = { haptics.longPress(); menu = true },
                    onLongClickLabel = stringResource(R.string.library_more_options),
                ),
        ) {
            // The hero card may show this book too: each spot has its own key (see CoverSpot).
            CoverImage(book, Modifier.fillMaxSize().sharedCover(book.id, CoverSpot.TILE), maxHeight = 600)
            if (missing) {
                // Restored from a backup without the file: tap to add it again.
                Box(
                    Modifier.matchParentSize().background(MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f)),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
                        Icon(JacketIcons.Upload, null, tint = Color.White)
                        Text(
                            stringResource(R.string.library_add_file_again), style = MaterialTheme.typography.labelMedium, color = Color.White,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            } else if (book.isFinished) {
                Box(
                    Modifier.align(Alignment.TopStart).padding(8.dp).size(28.dp)
                        .clip(MaterialShapes.Cookie9Sided.toShape())
                        .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(JacketIcons.Check, stringResource(R.string.library_finished_badge), Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onTertiary)
                }
            }
            // (At the cover's foot: at its head it sat on the title most covers have there.)
            if (book.isNew && !missing) {
                Surface(
                    shape = CircleShape, color = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.align(Alignment.BottomStart).padding(8.dp),
                ) {
                    Text(
                        stringResource(R.string.library_new_badge), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    )
                }
            }
            Row(Modifier.align(Alignment.TopEnd).padding(8.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                // Being read aloud: a small mark that comes and goes with the voice.
                // (It keeps its last look while it leaves.)
                val motion = MaterialTheme.motionScheme
                val playing = remember { booleanArrayOf(false) }
                if (aloud != null) playing[0] = aloud
                AnimatedVisibility(
                    visible = aloud != null,
                    enter = scaleIn(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                    exit = scaleOut(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                ) { ListeningBadge(playing[0]) }
                if (book.isPinned) PinBadge()
                if (onCover) {
                    Box(
                        Modifier.size(28.dp)
                            .clip(MaterialShapes.Cookie9Sided.toShape())
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(JacketIcons.OuterScreen, stringResource(R.string.library_on_cover_screen), Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            }
            if (!book.isNew && !book.isFinished && book.progress > 0f) {
                Box(
                    Modifier.align(Alignment.BottomStart).fillMaxWidth(book.progress).height(4.dp)
                        .background(MaterialTheme.colorScheme.primary),
                )
            }
            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                BookMenuItems(book, onCover, haptics, actions, close = { menu = false })
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(book.title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
        if (book.author.isNotEmpty()) {
            Text(
                book.author, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun EmptyLibrary(modifier: Modifier, foldable: Boolean, onAdd: () -> Unit, onSample: () -> Unit, onFreeBooks: () -> Unit) {
    val spin by rememberInfiniteTransition(label = "spin").animateFloat(
        initialValue = 0f, targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(24_000, easing = LinearEasing)), label = "rotation",
    )
    Column(
        modifier.fillMaxSize().padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier.size(148.dp)
                .graphicsLayer { rotationZ = spin }
                .clip(MaterialShapes.Cookie9Sided.toShape())
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                JacketIcons.Book, null, tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(56.dp).graphicsLayer { rotationZ = -spin },
            )
        }
        Spacer(Modifier.height(28.dp))
        // A phone that folds is told about the cover on its outer screen; any other, about reading and listening.
        Text(
            stringResource(if (foldable) R.string.library_empty_title else R.string.library_empty_title_phone),
            style = MaterialTheme.typography.headlineSmallEmphasized, textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            stringResource(if (foldable) R.string.library_empty_message else R.string.library_empty_message_phone),
            style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center, modifier = Modifier.widthIn(max = 420.dp),
        )
        Spacer(Modifier.height(24.dp))
        Button(onClick = onAdd, shapes = ButtonDefaults.shapes()) {
            Icon(JacketIcons.Add, null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.library_add_books))
        }
        Spacer(Modifier.height(4.dp))
        // Nothing to add yet? A classic comes with the app, and more are free to download.
        TextButton(onClick = onSample) { Text(stringResource(R.string.library_try_sample)) }
        TextButton(onClick = onFreeBooks) {
            Icon(FreeBooks.Icon, null, Modifier.size(ButtonDefaults.IconSize))
            Spacer(Modifier.width(ButtonDefaults.IconSpacing))
            Text(stringResource(R.string.free_books_find))
        }
    }
}
