package io.github.friendlyglobal.jacket.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.Haptics
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.ui.spoken

/**
 * The player at the foot of the library, there for as long as a book is being read aloud with no
 * reader open: which book it is, a sentence back, pause and play, and stop. A tap on the book
 * opens it where the voice is. Whatever the shelves are showing, the voice is never out of reach.
 */
@Composable
internal fun AloudBar(
    /** The book being read aloud; null when none is, and the bar folds away. */
    book: Book?,
    playing: Boolean,
    haptics: Haptics,
    onOpen: (Book) -> Unit,
    onPlay: (Boolean) -> Unit,
    onBack: () -> Unit,
    onStop: () -> Unit,
    modifier: Modifier = Modifier,
    /** On an open foldable, the width of the half past the crease: the bar keeps to it. */
    farHalf: Dp? = null,
) {
    val motion = MaterialTheme.motionScheme
    // (It keeps its book while it folds away.)
    var last by remember { mutableStateOf(book) }
    if (book != null) last = book
    AnimatedVisibility(
        visible = book != null,
        enter = expandVertically(motion.defaultSpatialSpec(), expandFrom = Alignment.Top) + fadeIn(motion.defaultEffectsSpec()),
        exit = shrinkVertically(motion.fastSpatialSpec(), shrinkTowards = Alignment.Top) + fadeOut(motion.fastEffectsSpec()),
        modifier = modifier,
    ) {
        val shown = last ?: return@AnimatedVisibility
        val around = WindowInsets.systemBars.union(WindowInsets.displayCutout)
            .only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
        Box(
            Modifier.fillMaxWidth().windowInsetsPadding(around).padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = if (farHalf != null) Alignment.CenterEnd else Alignment.Center,
        ) {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 3.dp,
                modifier = if (farHalf != null) Modifier.width(farHalf - 20.dp) else Modifier.widthIn(max = 560.dp).fillMaxWidth(),
            ) {
                Row(Modifier.padding(end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    val state = stringResource(if (playing) R.string.library_being_read_aloud else R.string.library_read_aloud_paused)
                    // One thing to a screen reader: "Moby Dick, being read aloud", and a tap opens it.
                    val said = spoken(stringResource(R.string.list_separator), shown.title, state)
                    val opens = stringResource(R.string.library_menu_open)
                    Row(
                        Modifier
                            .weight(1f)
                            .clickable { onOpen(shown) }
                            .clearAndSetSemantics {
                                contentDescription = said
                                role = Role.Button
                                onClick(label = opens) {
                                    onOpen(shown)
                                    true
                                }
                            }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        CoverImage(shown, Modifier.height(48.dp).aspectRatio(2f / 3f).clip(RoundedCornerShape(6.dp)).decorative(), maxHeight = 200)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(shown.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(
                                state, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    IconButton(onClick = { haptics.tick(); onBack() }) {
                        Icon(JacketIcons.SkipBack, stringResource(R.string.listen_previous_sentence))
                    }
                    FilledIconButton(onClick = { haptics.toggle(!playing); onPlay(!playing) }) {
                        Icon(
                            if (playing) JacketIcons.Pause else JacketIcons.Play,
                            stringResource(if (playing) R.string.listen_pause else R.string.library_resume),
                        )
                    }
                    IconButton(onClick = { haptics.tick(); onStop() }) {
                        Icon(JacketIcons.Close, stringResource(R.string.listen_stop))
                    }
                }
            }
        }
    }
}
