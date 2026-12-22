package io.github.friendlyglobal.jacket.ui.home

import io.github.friendlyglobal.jacket.ui.AdaptiveSheet
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.data.BookCollection
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.CoverSpot
import io.github.friendlyglobal.jacket.ui.Haptics
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.ui.motionRemoved
import kotlinx.coroutines.delay
import io.github.friendlyglobal.jacket.ui.pressScale
import io.github.friendlyglobal.jacket.ui.sharedCover
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import io.github.friendlyglobal.jacket.ui.asHeading

/** The library's own icons, as path data like [JacketIcons]. */
internal object LibraryIcons {
    val Pin = icon("M16 9V4h1c.55 0 1-.45 1-1s-.45-1-1-1H7c-.55 0-1 .45-1 1s.45 1 1 1h1v5c0 1.66-1.34 3-3 3v2h5.97v7l1 1 1-1v-7H19v-2c-1.66 0-3-1.34-3-3z")
    val Folder = icon("M10 4H4c-1.1 0-1.99.9-1.99 2L2 18c0 1.1.9 2 2 2h16c1.1 0 2-.9 2-2V8c0-1.1-.9-2-2-2h-8l-2-2z")
    val Edit = icon("M3 17.25V21h3.75L17.81 9.94l-3.75-3.75L3 17.25zM20.71 7.04a1 1 0 0 0 0-1.41l-2.34-2.34a1 1 0 0 0-1.41 0l-1.83 1.83 3.75 3.75 1.83-1.83z")
    val More = icon("M12 8a2 2 0 1 0 0-4 2 2 0 0 0 0 4zm0 2a2 2 0 1 0 0 4 2 2 0 0 0 0-4zm0 6a2 2 0 1 0 0 4 2 2 0 0 0 0-4z")
    val Image = icon("M21 19V5c0-1.1-.9-2-2-2H5c-1.1 0-2 .9-2 2v14c0 1.1.9 2 2 2h14c1.1 0 2-.9 2-2zM8.5 13.5l2.5 3.01L14.5 12l4.5 6H5l3.5-4.5z")
    val Palette = icon("M12 3a9 9 0 0 0 0 18c.83 0 1.5-.67 1.5-1.5 0-.39-.15-.74-.39-1.01-.23-.26-.38-.61-.38-.99 0-.83.67-1.5 1.5-1.5H16c2.76 0 5-2.24 5-5 0-4.42-4.03-8-9-8zm-5.5 9a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm3-4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm5 0a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3zm3 4a1.5 1.5 0 1 1 0-3 1.5 1.5 0 0 1 0 3z")

    val Sort = icon("M3 18h6v-2H3v2zM3 6v2h18V6H3zm0 7h12v-2H3v2z")
    val Flame = icon("M19.48,12.35c-1.57-4.08-7.16-4.3-5.81-10.23c0.1-0.44-0.37-0.78-0.75-0.55C9.29,3.71,6.68,8,8.87,13.62c0.18,0.46-0.36,0.89-0.75,0.59c-1.81-1.37-2-3.34-1.84-4.75c0.06-0.52-0.62-0.77-0.91-0.34C4.69,10.16,4,11.84,4,14.37c0.38,5.6,5.11,7.32,6.81,7.54c2.43,0.31,5.06-0.14,6.95-1.87C19.84,18.11,20.6,15.03,19.48,12.35zM10.2,17.38c1.44-0.35,2.18-1.39,2.38-2.31c0.33-1.43-0.96-2.83-0.09-5.09c0.33,1.87,3.27,3.04,3.27,5.08C15.84,17.59,13.1,19.76,10.2,17.38z")
    val Forward = icon("M12 4l-1.41 1.41L16.17 11H4v2h12.17l-5.58 5.59L12 20l8-8z", mirror = true)

    private fun icon(path: String, mirror: Boolean = false): ImageVector =
        ImageVector.Builder(defaultWidth = 24.dp, defaultHeight = 24.dp, viewportWidth = 24f, viewportHeight = 24f, autoMirror = mirror)
            .addPath(pathData = addPathNodes(path), fill = SolidColor(Color.Black))
            .build()
}

/** What a book's menu can do; the organizing items only show when [organize] is on. */
internal class BookActions(
    val onOpen: (Book) -> Unit,
    val onShowOnCover: (Book) -> Unit,
    val onFinished: (Book, Boolean) -> Unit,
    val onRemove: (Book) -> Unit,
    val onPin: (Book, Boolean) -> Unit,
    val onCollections: (Book) -> Unit,
    val onEdit: (Book) -> Unit,
    val organize: Boolean,
    /** The locked PDFs whose password is remembered on this phone, and forgetting one's. */
    val remembered: Set<String> = emptySet(),
    val onForgetPassword: (Book) -> Unit = {},
)

/** The items of a book's menu, for the grid's long press and the list's ⋮ alike. */
@Composable
internal fun BookMenuItems(book: Book, onCover: Boolean, haptics: Haptics, actions: BookActions, close: () -> Unit) {
    DropdownMenuItem(text = { Text(stringResource(R.string.library_menu_open)) }, leadingIcon = { Icon(JacketIcons.Book, null) }, onClick = { close(); actions.onOpen(book) })
    if (actions.organize) {
        DropdownMenuItem(
            text = { Text(stringResource(if (book.isPinned) R.string.library_unpin else R.string.library_pin)) },
            leadingIcon = { Icon(LibraryIcons.Pin, null) },
            onClick = { close(); haptics.toggle(!book.isPinned); actions.onPin(book, !book.isPinned) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.library_add_to_collection)) }, leadingIcon = { Icon(LibraryIcons.Folder, null) },
            onClick = { close(); actions.onCollections(book) },
        )
        DropdownMenuItem(
            text = { Text(stringResource(R.string.library_edit_book)) }, leadingIcon = { Icon(LibraryIcons.Edit, null) },
            onClick = { close(); actions.onEdit(book) },
        )
    }
    if (!onCover) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.library_menu_show_on_cover)) }, leadingIcon = { Icon(JacketIcons.OuterScreen, null) },
            onClick = { close(); haptics.confirm(); actions.onShowOnCover(book) },
        )
    }
    DropdownMenuItem(
        text = { Text(stringResource(if (book.isFinished) R.string.library_menu_mark_unfinished else R.string.library_menu_mark_finished)) },
        leadingIcon = { Icon(JacketIcons.Check, null) },
        onClick = { close(); haptics.confirm(); actions.onFinished(book, !book.isFinished) },
    )
    if (book.id in actions.remembered) {
        DropdownMenuItem(
            text = { Text(stringResource(R.string.library_menu_forget_password)) }, leadingIcon = { Icon(JacketIcons.Lock, null) },
            onClick = { close(); haptics.confirm(); actions.onForgetPassword(book) },
        )
    }
    DropdownMenuItem(
        text = { Text(stringResource(R.string.library_menu_remove)) }, leadingIcon = { Icon(JacketIcons.Delete, null) },
        onClick = { close(); actions.onRemove(book) },
    )
}

/**
 * The same things [BookMenuItems] offers, as actions of the book itself: a screen reader or a
 * switch reaches them from the book, without the long press that opens the menu.
 */
@Composable
internal fun bookActionsFor(book: Book, onCover: Boolean, haptics: Haptics, actions: BookActions): List<CustomAccessibilityAction> {
    val pin = stringResource(if (book.isPinned) R.string.library_unpin else R.string.library_pin)
    val collections = stringResource(R.string.library_add_to_collection)
    val edit = stringResource(R.string.library_edit_book)
    val cover = stringResource(R.string.library_menu_show_on_cover)
    val finished = stringResource(if (book.isFinished) R.string.library_menu_mark_unfinished else R.string.library_menu_mark_finished)
    val remove = stringResource(R.string.library_menu_remove)
    val forget = stringResource(R.string.library_menu_forget_password)
    return buildList {
        if (actions.organize) {
            add(CustomAccessibilityAction(pin) { haptics.toggle(!book.isPinned); actions.onPin(book, !book.isPinned); true })
            add(CustomAccessibilityAction(collections) { actions.onCollections(book); true })
            add(CustomAccessibilityAction(edit) { actions.onEdit(book); true })
        }
        if (!onCover) add(CustomAccessibilityAction(cover) { haptics.confirm(); actions.onShowOnCover(book); true })
        add(CustomAccessibilityAction(finished) { haptics.confirm(); actions.onFinished(book, !book.isFinished); true })
        if (book.id in actions.remembered) add(CustomAccessibilityAction(forget) { haptics.confirm(); actions.onForgetPassword(book); true })
        add(CustomAccessibilityAction(remove) { actions.onRemove(book); true })
    }
}

/** A pin in a cookie, on a pinned book's cover. */
@Composable
internal fun PinBadge(modifier: Modifier = Modifier, size: Int = 28) {
    Box(
        modifier.size(size.dp).clip(MaterialShapes.Cookie9Sided.toShape()).background(MaterialTheme.colorScheme.secondary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(LibraryIcons.Pin, stringResource(R.string.library_pinned), Modifier.size((size * 0.55f).dp), tint = MaterialTheme.colorScheme.onSecondary)
    }
}

/**
 * The mark of a book being read aloud: three small bars, as on a sound meter. While the voice
 * reads they rise and fall slowly, one after another, on the theme's own fades; paused, they rest
 * low and level. With animations removed they stand still, at different heights while it reads.
 * It is only a picture: what it means is said in words wherever it is shown.
 */
@Composable
internal fun ListeningMark(playing: Boolean, color: Color, modifier: Modifier = Modifier) {
    val motion = MaterialTheme.motionScheme
    val swell = motion.slowEffectsSpec<Float>()
    // How much the bars stand up: all the way while the voice reads, not at all while it is paused.
    val standing by animateFloatAsState(if (playing) 1f else 0f, motion.defaultEffectsSpec(), label = "listening")
    val beat = remember { Animatable(0.5f) }
    LaunchedEffect(playing) {
        if (!playing || motionRemoved()) return@LaunchedEffect
        while (true) {
            beat.animateTo(1f, swell)
            delay(LISTENING_REST_MS)
            beat.animateTo(0f, swell)
            delay(LISTENING_REST_MS)
        }
    }
    Canvas(modifier.decorative()) {
        val bar = size.width / 5f
        // Each bar's height at either end of the beat; the middle one moves against the other two.
        val ends = listOf(0.45f to 0.85f, 1f to 0.5f, 0.6f to 0.95f)
        ends.forEachIndexed { i, (low, high) ->
            val moving = low + (high - low) * beat.value
            val height = size.height * (LISTENING_AT_REST + (moving - LISTENING_AT_REST) * standing)
            drawRoundRect(
                color = color,
                topLeft = Offset(i * 2f * bar, size.height - height),
                size = Size(bar, height),
                cornerRadius = CornerRadius(bar / 2f),
            )
        }
    }
}

/** How tall the mark's bars stand while the voice is paused, of the mark's height. */
private const val LISTENING_AT_REST = 0.3f

/** How long the mark's bars rest between swells: slow enough to sit quietly beside a cover. */
private const val LISTENING_REST_MS = 260L

/**
 * [ListeningMark] as a badge on a cover, beside the pin and the cover-screen badge: it comes and
 * goes on the theme's springs, like them.
 */
@Composable
internal fun ListeningBadge(playing: Boolean, modifier: Modifier = Modifier, size: Int = 28) {
    Box(
        modifier.size(size.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        ListeningMark(playing, MaterialTheme.colorScheme.onTertiaryContainer, Modifier.size((size * 0.46f).dp))
    }
}

/**
 * What the library is showing, as one row of chips: the books being read and those finished (All,
 * while none is), each collection, and a new one. Tapping the chosen collection again offers to
 * rename or delete it.
 */
@Composable
internal fun ShelfChips(
    /** How many books are finished: with none, there is one shelf, All. */
    finishedCount: Int,
    onFinishedShelf: Boolean,
    onShelf: (Boolean) -> Unit,
    /** Null while the library can't be organized, or has nothing to sort yet. */
    collections: List<BookCollection>?,
    selected: String?,
    haptics: Haptics,
    onSelect: (String?) -> Unit,
    onNew: () -> Unit,
    onRename: (BookCollection) -> Unit,
    onDelete: (BookCollection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val shelf = { finished: Boolean ->
        haptics.tick()
        if (selected != null) onSelect(null)
        if (finished != onFinishedShelf) onShelf(finished)
    }
    Row(modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = selected == null && !onFinishedShelf,
            onClick = { shelf(false) },
            label = { Text(stringResource(if (finishedCount > 0) R.string.library_shelf_reading else R.string.library_collection_all)) },
        )
        if (finishedCount > 0) {
            FilterChip(
                selected = selected == null && onFinishedShelf,
                onClick = { shelf(true) },
                label = { Text(stringResource(R.string.library_shelf_finished_count, finishedCount)) },
            )
        }
        if (collections == null) return@Row
        collections.forEach { collection ->
            val chosen = collection.id == selected
            var menu by remember { mutableStateOf(false) }
            Box {
                FilterChip(
                    selected = chosen,
                    onClick = { haptics.tick(); if (chosen) menu = true else onSelect(collection.id) },
                    label = { Text(collection.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = { Icon(LibraryIcons.Folder, null, Modifier.size(FilterChipDefaults.IconSize)) },
                    trailingIcon = if (chosen) {
                        { Icon(JacketIcons.ExpandMore, stringResource(R.string.library_collection_options), Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                )
                DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.library_collection_rename)) }, leadingIcon = { Icon(LibraryIcons.Edit, null) },
                        onClick = { menu = false; onRename(collection) },
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.library_collection_delete)) }, leadingIcon = { Icon(JacketIcons.Delete, null) },
                        onClick = { menu = false; onDelete(collection) },
                    )
                }
            }
        }
        AssistChip(
            onClick = { haptics.tick(); onNew() },
            label = { Text(stringResource(R.string.library_collection_new)) },
            leadingIcon = { Icon(JacketIcons.Add, null, Modifier.size(FilterChipDefaults.IconSize)) },
        )
    }
}

/** Which collections [book] is in, each a tick away; and a new one, which it joins. */
@Composable
internal fun CollectionsSheet(
    book: Book,
    collections: List<BookCollection>,
    haptics: Haptics,
    onChange: (Set<String>) -> Unit,
    onCreate: (String) -> String,
    onDismiss: () -> Unit,
) {
    var naming by remember { mutableStateOf(false) }
    AdaptiveSheet(onGone = onDismiss, fullHeight = true) {
        Column(Modifier.navigationBarsPadding().padding(bottom = 16.dp)) {
            Text(
                stringResource(R.string.library_collections_title), style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 24.dp).asHeading(),
            )
            Text(
                book.title, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(horizontal = 24.dp),
            )
            Spacer(Modifier.height(8.dp))
            if (collections.isEmpty()) {
                Text(
                    stringResource(R.string.library_collections_none), style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp),
                )
            }
            collections.forEach { collection ->
                val inIt = collection.id in book.collections
                ListItem(
                    headlineContent = { Text(collection.name) },
                    leadingContent = { Icon(LibraryIcons.Folder, null) },
                    trailingContent = { Checkbox(checked = inIt, onCheckedChange = null) },
                    colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                    // A tick box, ticked or not: as a plain row it never said whether the book was in.
                    modifier = Modifier.toggleable(inIt, role = Role.Checkbox) { on ->
                        haptics.toggle(on)
                        onChange(if (on) book.collections + collection.id else book.collections - collection.id)
                    }.padding(horizontal = 8.dp),
                )
            }
            ListItem(
                headlineContent = { Text(stringResource(R.string.library_collection_new)) },
                leadingContent = { Icon(JacketIcons.Add, null) },
                colors = ListItemDefaults.colors(containerColor = Color.Transparent),
                modifier = Modifier.clickable { haptics.tick(); naming = true }.padding(horizontal = 8.dp),
            )
        }
    }
    if (naming) {
        NameDialog(
            title = stringResource(R.string.library_collection_new),
            initial = "",
            confirm = stringResource(R.string.common_create),
            onDismiss = { naming = false },
            onConfirm = { name ->
                naming = false
                haptics.confirm()
                val id = onCreate(name)
                onChange(book.collections + id)
            },
        )
    }
}

/** Asks for a collection's name. */
@Composable
internal fun NameDialog(title: String, initial: String, confirm: String, onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var name by rememberSaveable { mutableStateOf(initial) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it.take(60) },
                label = { Text(stringResource(R.string.library_collection_name)) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Done),
                modifier = Modifier.fillMaxWidth(),
            )
        },
        confirmButton = { TextButton(onClick = { onConfirm(name.trim()) }, enabled = name.isNotBlank()) { Text(confirm) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}

/** Makes sure about deleting a collection: its books stay. */
@Composable
internal fun DeleteCollectionDialog(collection: BookCollection, onDismiss: () -> Unit, onConfirm: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.library_collection_delete_title, collection.name)) },
        text = { Text(stringResource(R.string.library_collection_delete_message)) },
        confirmButton = { TextButton(onClick = onConfirm) { Text(stringResource(R.string.library_collection_delete)) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text(stringResource(R.string.common_cancel)) } },
    )
}
