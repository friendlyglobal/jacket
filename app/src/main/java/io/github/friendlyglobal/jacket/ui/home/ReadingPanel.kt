package io.github.friendlyglobal.jacket.ui.home

import android.icu.text.MeasureFormat
import android.icu.text.NumberFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.data.LibraryState
import io.github.friendlyglobal.jacket.data.READ_DAY_MS
import io.github.friendlyglobal.jacket.data.finishedBooks
import io.github.friendlyglobal.jacket.data.longestStreak
import io.github.friendlyglobal.jacket.data.readingStreak
import io.github.friendlyglobal.jacket.data.readingTotals
import io.github.friendlyglobal.jacket.data.weekDays
import io.github.friendlyglobal.jacket.data.weekReading
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.MorphBadge
import io.github.friendlyglobal.jacket.ui.decorative
import io.github.friendlyglobal.jacket.ui.fitOnOneLine
import io.github.friendlyglobal.jacket.ui.pressScale
import io.github.friendlyglobal.jacket.ui.spoken
import java.time.LocalDate
import java.time.format.TextStyle
import java.time.temporal.WeekFields
import java.util.Locale

/**
 * Your reading at a glance, at the head of the library: the days in a row and this week, day by
 * day; in a wide window also the books finished and the year so far. A tap on any of it opens
 * "Your reading", which tells the rest. All of it from what the library keeps on the phone.
 *
 * In a [wide] window it is told in two halves [gap] apart, as the covers under it are, so that on
 * an open foldable the crease falls between them.
 */
@Composable
internal fun ReadingPanel(state: LibraryState, wide: Boolean, gap: Dp, onReading: (() -> Unit)?, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.ROOT
    val today = remember(state.reading) { LocalDate.now() }
    val weekStart = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val totals = remember(state.reading, today, weekStart) { readingTotals(state.reading, today, weekStart) }
    val week = remember(state.reading, today, weekStart) { weekReading(state.reading, today, weekStart) }
    val streak = remember(state.reading, today) { readingStreak(state.reading, today) }
    val longest = remember(state.reading) { longestStreak(state.reading) }
    val readToday = (state.reading[today.toString()] ?: 0L) >= READ_DAY_MS
    val days = @Composable { tile: Modifier -> StreakTile(streak, longest, readToday, locale, onReading, tile) }
    val bars = @Composable { tile: Modifier ->
        WeekTile(week, weekDays(weekStart).map { it.getDisplayName(TextStyle.NARROW_STANDALONE, locale) }, today.let { weekDays(weekStart).indexOf(it.dayOfWeek) }, totals.week, locale, onReading, tile)
    }
    if (LocalDensity.current.fontScale > 1.3f && !wide) {
        // With the phone's font turned up there isn't the width for two.
        Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            days(Modifier.fillMaxWidth())
            bars(Modifier.fillMaxWidth())
        }
        return
    }
    Row(modifier.fillMaxWidth().height(IntrinsicSize.Max), horizontalArrangement = Arrangement.spacedBy(gap)) {
        Half {
            days(Modifier.weight(1f).fillMaxHeight())
            bars(Modifier.weight(1.7f).fillMaxHeight())
        }
        if (wide) Half {
            val finished = remember(state.books) { finishedBooks(state.books) }
            val listened = remember(state.listened, today, weekStart) { readingTotals(state.listened, today, weekStart) }
            FinishedTile(finished, locale, onReading, Modifier.weight(1.35f).fillMaxHeight())
            YearTile(totals.year, listened.year, locale, onReading, Modifier.weight(1.35f).fillMaxHeight())
        }
    }
}

@Composable
private fun RowScope.Half(content: @Composable RowScope.() -> Unit) =
    Row(Modifier.weight(1f).fillMaxHeight(), horizontalArrangement = Arrangement.spacedBy(8.dp), content = content)

/** One thing to the eye, to a finger and to a screen reader ([said]). */
@Composable
private fun PanelTile(
    said: String,
    color: Color,
    onClick: (() -> Unit)?,
    modifier: Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val opens = stringResource(R.string.reading_title)
    val shape = MaterialTheme.shapes.extraLarge
    val inside = @Composable {
        Column(Modifier.heightIn(min = 140.dp).padding(16.dp), content = content)
    }
    val ink = androidx.compose.material3.contentColorFor(color)
    if (onClick == null) {
        Surface(shape = shape, color = color, contentColor = ink, modifier = modifier.clearAndSetSemantics { contentDescription = said }, content = inside)
    } else {
        Surface(
            onClick = onClick, shape = shape, color = color, contentColor = ink, interactionSource = interaction,
            modifier = modifier.pressScale(interaction, pressed = 0.97f).clearAndSetSemantics {
                contentDescription = said
                role = Role.Button
                onClick(label = opens) {
                    onClick()
                    true
                }
            },
            content = inside,
        )
    }
}

/** A tile's number, and under it what it is of. */
@Composable
private fun Figure(value: String, label: String) {
    val style = MaterialTheme.typography.titleLargeEmphasized
    // (Each kept to its line, so that a long one is written smaller rather than losing its end.)
    Text(value, style = style, maxLines = 1, softWrap = false, autoSize = fitOnOneLine(style))
    val small = MaterialTheme.typography.labelMedium
    Text(label, style = small, color = LocalContentColor.current.copy(alpha = 0.8f), maxLines = 1, softWrap = false, autoSize = fitOnOneLine(small))
}

/**
 * The days in a row with reading on each. The flame's badge is a full burst once today is one of
 * them; until then it is a quiet circle, the run being yesterday's. With no run on, the longest there was.
 */
@Composable
private fun StreakTile(streak: Int, longest: Int, readToday: Boolean, locale: Locale, onClick: (() -> Unit)?, modifier: Modifier) {
    val label = stringResource(if (streak > 0) R.string.reading_streak else R.string.reading_longest_streak)
    val shown = if (streak > 0) streak else longest
    val value = remember(shown, locale) { MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.WIDE).format(Measure(shown, MeasureUnit.DAY)) }
    val colors = MaterialTheme.colorScheme
    PanelTile(spoken(stringResource(R.string.list_separator), label, value), colors.tertiaryContainer, onClick, modifier) {
        MorphBadge(
            if (readToday) MaterialShapes.SoftBurst else MaterialShapes.Circle,
            if (readToday) colors.tertiary else colors.onTertiaryContainer.copy(alpha = 0.12f),
            Modifier.size(44.dp),
        ) {
            Icon(LibraryIcons.Flame, null, Modifier.size(24.dp), tint = if (readToday) colors.onTertiary else colors.onTertiaryContainer)
        }
        Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
        Figure(value, label)
    }
}

/** This week, a bar for each of its days: how much of the week was read on it. */
@Composable
private fun WeekTile(week: List<Long?>, initials: List<String>, today: Int, total: Long, locale: Locale, onClick: (() -> Unit)?, modifier: Modifier) {
    val label = stringResource(R.string.reading_this_week)
    val value = readingTime(total, locale, MeasureFormat.FormatWidth.NARROW)
    val said = spoken(stringResource(R.string.list_separator), label, readingTime(total, locale, MeasureFormat.FormatWidth.WIDE))
    val colors = MaterialTheme.colorScheme
    PanelTile(said, colors.primaryContainer, onClick, modifier) {
        // (A few minutes are a short bar, even in a week with nothing more.)
        val most = maxOf(week.maxOf { it ?: 0L }, FULL_BAR_FROM_MS)
        Row(Modifier.fillMaxWidth().weight(1f).heightIn(min = 52.dp), horizontalArrangement = Arrangement.SpaceBetween) {
            week.forEachIndexed { index, millis ->
                Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                    val read = (millis ?: 0L) >= READ_DAY_MS
                    val height by animateFloatAsState(
                        if (read) ((millis ?: 0L) / most.toFloat()).coerceIn(0.24f, 1f) else 0f,
                        MaterialTheme.motionScheme.slowSpatialSpec(), label = "day",
                    )
                    Box(Modifier.weight(1f).width(12.dp), contentAlignment = Alignment.BottomCenter) {
                        // A day without is a dot on the line, paler if it is still to come.
                        Box(Modifier.size(6.dp).clip(CircleShape).background(colors.onPrimaryContainer.copy(alpha = if (millis == null) 0.12f else 0.28f)))
                        if (height > 0f) Box(Modifier.fillMaxWidth().fillMaxHeight(height).clip(CircleShape).background(colors.primary))
                    }
                    Text(
                        initials[index], style = MaterialTheme.typography.labelSmall, maxLines = 1,
                        fontWeight = if (index == today) FontWeight.Bold else null,
                        color = LocalContentColor.current.copy(alpha = if (index == today) 1f else 0.7f),
                        modifier = Modifier.padding(top = 2.dp),
                    )
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        Figure(value, label)
    }
}

/** A day this long fills its bar when no day of the week was longer. */
private const val FULL_BAR_FROM_MS = 30 * 60_000L

/** The books read to the end, the latest of them fanned out like cards in a hand. */
@Composable
private fun FinishedTile(finished: List<Book>, locale: Locale, onClick: (() -> Unit)?, modifier: Modifier) {
    val label = stringResource(R.string.reading_books_finished)
    val count = remember(finished.size, locale) { NumberFormat.getIntegerInstance(locale).format(finished.size) }
    PanelTile(spoken(stringResource(R.string.list_separator), label, count), MaterialTheme.colorScheme.secondaryContainer, onClick, modifier) {
        Row(Modifier.height(44.dp).decorative(), horizontalArrangement = Arrangement.spacedBy((-10).dp), verticalAlignment = Alignment.CenterVertically) {
            if (finished.isEmpty()) {
                MorphBadge(MaterialShapes.Circle, LocalContentColor.current.copy(alpha = 0.12f), Modifier.size(44.dp)) { Icon(JacketIcons.Check, null, Modifier.size(22.dp)) }
            }
            finished.take(3).forEachIndexed { index, book ->
                CoverImage(
                    book,
                    Modifier.zIndex(3f - index).rotate((index - 1) * 5f).size(width = 29.dp, height = 43.dp).clip(RoundedCornerShape(5.dp)),
                    maxHeight = 200,
                )
            }
        }
        Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
        Figure(count, label)
    }
}

/** A long time in whole hours, from so many [hours] of it: at a glance the minutes are no matter. ("Your reading" has them.) */
private fun glance(millis: Long, hours: Int): Long = if (millis >= hours * HOUR_MS) millis - millis % HOUR_MS else millis

private const val HOUR_MS = 60 * 60_000L

/** The year so far, and how much of it was listened to. */
@Composable
private fun YearTile(year: Long, listened: Long, locale: Locale, onClick: (() -> Unit)?, modifier: Modifier) {
    val label = stringResource(R.string.reading_this_year)
    val heard = listened.takeIf { it >= READ_DAY_MS }
    val said = spoken(
        stringResource(R.string.list_separator), label, readingTime(year, locale, MeasureFormat.FormatWidth.WIDE),
        heard?.let { stringResource(R.string.reading_listened, readingTime(it, locale, MeasureFormat.FormatWidth.WIDE)) },
    )
    PanelTile(said, MaterialTheme.colorScheme.surfaceContainerHigh, onClick, modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MorphBadge(MaterialShapes.Cookie9Sided, MaterialTheme.colorScheme.primary, Modifier.size(44.dp)) {
                Icon(JacketIcons.Clock, null, Modifier.size(22.dp), tint = MaterialTheme.colorScheme.onPrimary)
            }
            // (Beside the badge there is no room for it with the phone's font turned up; "Your reading" has it.)
            if (heard != null && LocalDensity.current.fontScale <= 1.3f) {
                Spacer(Modifier.width(8.dp).weight(1f))
                Icon(JacketIcons.Headphones, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.width(4.dp))
                Text(
                    readingTime(glance(heard, 1), locale, MeasureFormat.FormatWidth.NARROW), style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, softWrap = false,
                )
            }
        }
        Spacer(Modifier.weight(1f).heightIn(min = 8.dp))
        Figure(readingTime(glance(year, 10), locale, MeasureFormat.FormatWidth.NARROW), label)
    }
}
