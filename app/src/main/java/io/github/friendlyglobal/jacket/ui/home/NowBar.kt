package io.github.friendlyglobal.jacket.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.WavyProgressIndicatorDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.data.LibraryState
import io.github.friendlyglobal.jacket.reader.Aloud
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.CoverSpot
import io.github.friendlyglobal.jacket.ui.Haptics
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.ui.sharedCover
import io.github.friendlyglobal.jacket.ui.spoken
import io.github.friendlyglobal.jacket.widget.canListen

/** The book the bar at the library's foot holds: the one being read aloud, else the one you're reading. */
internal fun LibraryState.bookNow(missing: Set<String>, aloud: Aloud?): Book? = find(aloud?.bookId) ?: heroBook(missing)

/**
 * The book of the moment, in a bar beside the + at the foot of the library: a tap on it reads on
 * from where you left off, and the round button listens. While the voice reads with the book shut
 * it is the player: pause and play, a sentence back where there's room, and stop. Whatever the
 * shelves are showing, the book you're in is never out of reach.
 *
 * The ring around the button is how far through the book you are; it ripples while the voice reads.
 */
@Composable
internal fun NowBar(
    /** Null when there is no book to go on with: the bar slides away. */
    book: Book?,
    /** [book] is being read aloud: true while the voice reads, false while it is paused; null when it isn't. */
    aloud: Boolean?,
    /** The cover is, or can be, on the phone's outer screen. */
    outerAvailable: Boolean,
    haptics: Haptics,
    onOpen: (Book) -> Unit,
    /** Opens the book and starts reading it aloud; null where that isn't offered. */
    onListen: ((Book) -> Unit)?,
    onPlay: (Boolean) -> Unit,
    onBack: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val motion = MaterialTheme.motionScheme
    // (It keeps its book while it slides away.)
    var last by remember { mutableStateOf(book) }
    if (book != null) last = book
    AnimatedVisibility(
        visible = book != null,
        enter = slideInVertically(motion.defaultSpatialSpec()) { it } + fadeIn(motion.defaultEffectsSpec()),
        exit = slideOutVertically(motion.fastSpatialSpec()) { it } + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier,
    ) {
        val shown = last ?: return@AnimatedVisibility
        // Quiet while it waits; while it is the player, in the colour the mark of listening has on a cover.
        val container by animateColorAsState(
            if (aloud != null) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
            motion.defaultEffectsSpec(), label = "now-bar",
        )
        val content by animateColorAsState(
            if (aloud != null) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurface,
            motion.defaultEffectsSpec(), label = "now-bar-words",
        )
        Surface(shape = CircleShape, color = container, contentColor = content, shadowElevation = 4.dp, modifier = Modifier.fillMaxWidth().height(NowBarHeight)) {
            BoxWithConstraints {
                // Beside the + on a narrow screen the title comes before a sentence back.
                val roomForBack = maxWidth >= BACK_FROM
                Row(Modifier.fillMaxHeight().padding(end = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    BookNow(shown, aloud, outerAvailable, onOpen, Modifier.weight(1f))
                    AnimatedVisibility(
                        visible = aloud != null && roomForBack,
                        enter = expandHorizontally(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                        exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                    ) {
                        IconButton(onClick = { haptics.tick(); onBack() }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(44.dp)) {
                            Icon(JacketIcons.SkipBack, stringResource(R.string.listen_previous_sentence))
                        }
                    }
                    RoundButton(
                        shown, aloud,
                        listens = aloud != null || onListen != null && shown.canListen,
                        onClick = {
                            when {
                                aloud != null -> { haptics.toggle(!aloud); onPlay(!aloud) }
                                onListen != null && shown.canListen -> { haptics.tick(); onListen(shown) }
                                else -> { haptics.tick(); onOpen(shown) }
                            }
                        },
                    )
                    AnimatedVisibility(
                        visible = aloud != null,
                        enter = expandHorizontally(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                        exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
                    ) {
                        IconButton(onClick = { haptics.tick(); onStop() }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(44.dp)) {
                            Icon(JacketIcons.Close, stringResource(R.string.listen_stop))
                        }
                    }
                }
            }
        }
    }
}

/** The bar is as tall as Material's floating toolbar; the + beside it is a little less, on the same line. */
internal val NowBarHeight = 64.dp

/** A bar this wide has room for a sentence back beside the title. */
private val BACK_FROM = 300.dp

/** Its cover, its title and how far you are, with the mark of listening while it is being read aloud. One thing to a screen reader, and a tap reads on. */
@Composable
private fun BookNow(book: Book, aloud: Boolean?, outerAvailable: Boolean, onOpen: (Book) -> Unit, modifier: Modifier) {
    val status = book.statusLabel(LocalResources.current)
    // (To the eye the mark beside it says that the voice is reading.)
    val said = spoken(
        stringResource(R.string.list_separator), book.title, aloud?.let { aloudLabel(it) }, status,
        stringResource(R.string.library_on_your_cover).takeIf { outerAvailable },
    )
    val reads = stringResource(R.string.library_read)
    Row(
        modifier
            .fillMaxHeight()
            .clickable { onOpen(book) }
            .clearAndSetSemantics {
                contentDescription = said
                role = Role.Button
                onClick(label = reads) {
                    onOpen(book)
                    true
                }
            }
            // (Clear of the bar's round end.)
            .padding(start = 16.dp, end = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CoverImage(
            book,
            // The clip stays outside the shared cover: in flight it is drawn scaled, corners and all.
            Modifier.size(width = 32.dp, height = 48.dp).clip(RoundedCornerShape(6.dp)).sharedCover(book.id, CoverSpot.HERO).decorative(),
            maxHeight = 600,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(book.title, style = MaterialTheme.typography.titleSmallEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (aloud != null) {
                    ListeningMark(aloud, LocalContentColor.current, Modifier.size(12.dp))
                    Spacer(Modifier.width(6.dp))
                } else if (outerAvailable) {
                    Icon(JacketIcons.OuterScreen, null, Modifier.size(14.dp))
                    Spacer(Modifier.width(6.dp))
                }
                Text(status, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** Listen, or pause and resume while the voice is in the book; for a book that can't be read aloud, Read. Around it, how far through you are. */
@Composable
private fun RoundButton(book: Book, aloud: Boolean?, listens: Boolean, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    // Back from reading, the ring runs on to where you got to.
    val progress = animateFloatAsState(book.progress, WavyProgressIndicatorDefaults.ProgressAnimationSpec, label = "progress")
    val color by animateColorAsState(
        if (aloud != null) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary, motion.defaultEffectsSpec(), label = "ring",
    )
    val ripple = animateFloatAsState(if (aloud == true) 1f else 0f, motion.slowEffectsSpec(), label = "ripple")
    Box(contentAlignment = Alignment.Center) {
        // (The words beside it say as much: it isn't read out too.)
        CircularWavyProgressIndicator(
            progress = { progress.value },
            modifier = Modifier.size(52.dp).decorative(),
            color = color,
            trackColor = LocalContentColor.current.copy(alpha = 0.16f),
            amplitude = { ripple.value },
        )
        FilledIconButton(
            onClick = onClick, shapes = IconButtonDefaults.shapes(), modifier = Modifier.size(38.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = color,
                contentColor = if (aloud != null) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onPrimary,
            ),
        ) {
            AnimatedContent(
                targetState = listens to aloud,
                transitionSpec = { fadeIn(motion.fastEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
                label = "now-button",
            ) { (canListen, reading) ->
                when {
                    !canListen -> Icon(JacketIcons.Book, stringResource(R.string.library_read), Modifier.size(20.dp))
                    reading == null -> Icon(JacketIcons.Headphones, stringResource(R.string.library_listen), Modifier.size(20.dp))
                    reading -> Icon(JacketIcons.Pause, stringResource(R.string.listen_pause), Modifier.size(20.dp))
                    else -> Icon(JacketIcons.Play, stringResource(R.string.library_resume), Modifier.size(20.dp))
                }
            }
        }
    }
}
