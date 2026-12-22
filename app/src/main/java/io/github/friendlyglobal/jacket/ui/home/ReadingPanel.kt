package io.github.friendlyglobal.jacket.ui.home

import android.icu.text.MeasureFormat
import android.icu.text.NumberFormat
import android.icu.util.Measure
import android.icu.util.MeasureUnit
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.carousel.CarouselItemDrawInfo
import androidx.compose.material3.carousel.CarouselItemScope
import androidx.compose.material3.carousel.HorizontalMultiBrowseCarousel
import androidx.compose.material3.carousel.rememberCarouselState
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.zIndex
import io.github.friendlyglobal.jacket.R
import io.github.friendlyglobal.jacket.data.Book
import io.github.friendlyglobal.jacket.data.LibraryState
import io.github.friendlyglobal.jacket.data.READ_DAY_MS
import io.github.friendlyglobal.jacket.data.finishedBooks
import io.github.friendlyglobal.jacket.data.lastDays
import io.github.friendlyglobal.jacket.data.longestStreak
import io.github.friendlyglobal.jacket.data.readingShade
import io.github.friendlyglobal.jacket.data.readingStreak
import io.github.friendlyglobal.jacket.data.readingTotals
import io.github.friendlyglobal.jacket.data.weekDays
import io.github.friendlyglobal.jacket.data.weekReading
import io.github.friendlyglobal.jacket.ui.CoverImage
import io.github.friendlyglobal.jacket.ui.JacketIcons
import io.github.friendlyglobal.jacket.ui.MorphBadge
import io.github.friendlyglobal.jacket.ui.pressScale
import io.github.friendlyglobal.jacket.ui.rememberHaptics
import io.github.friendlyglobal.jacket.ui.spoken
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale
import kotlinx.coroutines.launch

/** What the carousel tells, in its order. The last of them is the way to all the rest. */
private enum class Told { WEEK, STREAK, FINISHED, YEAR, ALL }

private val TileGap = 8.dp

/**
 * Your reading at a glance, at the head of the library: a carousel of this week, day by day, the
 * days in a row, the books finished and the year so far. The last tile opens "Your reading", which
 * tells all of it. Everything is from what the library keeps on the phone.
 *
 * It is Material's multi-browse carousel: a tile is large, less large, or squeezed to its badge,
 * and grows out of one into the other under the finger. A phone has one of each. A [wide] window
 * has three large ones, each of a width that puts the space between the second and the third in
 * the middle, where an open foldable has its crease.
 */
@Composable
internal fun ReadingPanel(state: LibraryState, wide: Boolean, onReading: (() -> Unit)?, modifier: Modifier = Modifier) {
    val locale = LocalConfiguration.current.locales[0] ?: Locale.ROOT
    val today = remember(state.reading) { LocalDate.now() }
    val weekStart = remember(locale) { WeekFields.of(locale).firstDayOfWeek }
    val totals = remember(state.reading, today, weekStart) { readingTotals(state.reading, today, weekStart) }
    val listened = remember(state.listened, today, weekStart) { readingTotals(state.listened, today, weekStart) }
    val finished = remember(state.books) { finishedBooks(state.books) }

    val tiles = remember(onReading != null) { Told.entries.filter { it != Told.ALL || onReading != null } }
    val carousel = rememberCarouselState { tiles.size }
    val scope = rememberCoroutineScope()
    val haptics = rememberHaptics()
    val motion = MaterialTheme.motionScheme
    // As tall as a badge and two lines under it, in whatever size the phone has its font (line by
    // line: Android enlarges small letters more than large ones), and the letters of the days.
    val height = with(LocalDensity.current) { 80.dp + 28.sp.toDp() + 16.sp.toDp() * 2 }
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val large = if (wide) (maxWidth - TileGap * 3) / 4 else (maxWidth - TileGap * 2 - SQUEEZED) * 0.6f
        // What a tile has for its words when it is the less large one, so that they are whole there too.
        val words = large * 2 / 3 - TilePadding * 2
        HorizontalMultiBrowseCarousel(
            state = carousel, preferredItemWidth = large, itemSpacing = TileGap,
            modifier = Modifier.fillMaxWidth().height(height),
        ) { index ->
            val told = tiles[index]
            val density = LocalDensity.current
            val onClick: (() -> Unit)? = onReading?.let { open ->
                {
                    haptics.tick()
                    // A tile squeezed to its badge comes out first; the last one says where it leads even so.
                    val squeezed = carouselItemDrawInfo.size < with(density) { OPEN.toPx() }
                    if (squeezed && told != Told.ALL) scope.launch { carousel.animateScrollToItem(index, motion.defaultSpatialSpec()) } else open()
                }
            }
            when (told) {
                Told.WEEK -> {
                    val week = remember(state.reading, today, weekStart) { weekReading(state.reading, today, weekStart) }
                    WeekTile(week, weekDays(weekStart).indexOf(today.dayOfWeek), totals.week, locale, onClick, onReading)
                }
                Told.STREAK -> {
                    val streak = remember(state.reading, today) { readingStreak(state.reading, today) }
                    val longest = remember(state.reading) { longestStreak(state.reading) }
                    StreakTile(streak, longest, (state.reading[today.toString()] ?: 0L) >= READ_DAY_MS, words, locale, onClick, onReading)
                }
                Told.FINISHED -> FinishedTile(finished, words, locale, onClick, onReading)
                Told.YEAR -> YearTile(totals.year, listened.year, words, locale, onClick, onReading)
                Told.ALL -> AllTile(remember(state.reading, today) { lastDays(state.reading, today, 28) }, large, onClick, onReading)
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// A tile, from its badge to its whole width
// ---------------------------------------------------------------------------------------------

private val TilePadding = 16.dp
private val BadgeSize = 44.dp

/** The most a squeezed tile is wide (Material's own measure), and from where one has room for its words. */
private val SQUEEZED = 56.dp
private val OPEN = 88.dp

/**
 * Where a tile's things are while the carousel squeezes it. The carousel gives every tile its
 * whole width and shows a part from the middle of it, which would cut words at both ends; so what
 * is on the tile keeps to the edge that is showing. Read only while drawing: a tile grows and
 * shrinks under the finger without anything being laid out again.
 */
private class Squeeze(private val shown: CarouselItemDrawInfo, density: Density, direction: LayoutDirection) {
    private val toEnd = if (direction == LayoutDirection.Ltr) 1f else -1f
    private val squeezed = with(density) { SQUEEZED.toPx() }
    private val roomy = with(density) { OPEN.toPx() }
    private val padding = with(density) { TilePadding.toPx() }
    private val badge = with(density) { BadgeSize.toPx() }
    private val margin = with(density) { 6.dp.toPx() }

    /** 0 for a tile squeezed to its badge, 1 from the width its words need. */
    val open: Float get() = ((shown.size - squeezed) / (roomy - squeezed)).coerceIn(0f, 1f)

    /** 1 for a tile at its largest, and nothing from a little under it. */
    val whole: Float get() = if (shown.maxSize <= 0f) 0f else ((shown.size / shown.maxSize - 0.8f) / 0.2f).coerceIn(0f, 1f)

    /** Keeps to the edge that is showing. */
    fun Modifier.atItsEdge() = graphicsLayer { translationX = toEnd * shown.maskRect.left }

    /** The badge, in the corner of an open tile and in the middle of a squeezed one, clear of its sides. */
    fun Modifier.asBadge() = graphicsLayer {
        val fits = lerp(((shown.size - margin * 2) / badge).coerceIn(0.5f, 1f), 1f, open)
        scaleX = fits
        scaleY = fits
        translationX = toEnd * lerp((shown.size - badge) / 2f - padding, 0f, open)
        translationY = lerp((shown.maskRect.height - badge) / 2f - padding, 0f, open)
    }

    fun Modifier.whenOpen() = graphicsLayer { alpha = open }

    fun Modifier.whenSqueezed() = graphicsLayer { alpha = 1f - open }

    fun Modifier.whenWhole() = graphicsLayer { alpha = whole }
}

/** One thing to the eye, to a finger and to a screen reader ([said]), which goes straight to the page it opens. */
@Composable
private fun CarouselItemScope.ReadingTile(
    said: String,
    color: Color,
    onClick: (() -> Unit)?,
    onReading: (() -> Unit)?,
    content: @Composable Squeeze.(BoxScope) -> Unit,
) {
    val interaction = remember { MutableInteractionSource() }
    val opens = stringResource(R.string.reading_title)
    val density = LocalDensity.current
    val direction = LocalLayoutDirection.current
    val squeeze = remember(carouselItemDrawInfo, density, direction) { Squeeze(carouselItemDrawInfo, density, direction) }
    Box(
        Modifier
            .fillMaxSize()
            .then(if (onClick != null) Modifier.pressScale(interaction, pressed = 0.97f) else Modifier)
            .maskClip(MaterialTheme.shapes.extraLarge)
            .background(color)
            .then(if (onClick != null) Modifier.clickable(interaction, ripple(), onClick = onClick) else Modifier)
            .clearAndSetSemantics {
                contentDescription = said
                if (onReading != null) {
                    role = Role.Button
                    onClick(label = opens) {
                        onReading()
                        true
                    }
                }
            },
    ) {
        CompositionLocalProvider(LocalContentColor provides contentColorFor(color)) {
            with(squeeze) {
                Box(Modifier.fillMaxSize().atItsEdge().padding(TilePadding)) { content(this) }
            }
        }
    }
}

/** Written smaller where its room is too narrow for it, rather than losing its end. */
@Composable
internal fun OneLine(text: String, style: TextStyle, least: TextUnit, color: Color = Color.Unspecified) =
    Text(text, style = style, color = color, maxLines = 1, softWrap = false, autoSize = TextAutoSize.StepBased(minFontSize = least, maxFontSize = style.fontSize, stepSize = 0.5.sp))

/** A tile's number, and under it what it is of. */
@Composable
private fun Figure(value: String, label: String, modifier: Modifier = Modifier) = Column(modifier) {
    OneLine(value, MaterialTheme.typography.titleLargeEmphasized, 12.sp)
    OneLine(label, MaterialTheme.typography.labelMedium, 8.sp, LocalContentColor.current.copy(alpha = 0.8f))
}

// ---------------------------------------------------------------------------------------------
// The tiles
// ---------------------------------------------------------------------------------------------

/** This week, a bar for each of its days. */
@Composable
private fun CarouselItemScope.WeekTile(week: List<Long?>, today: Int, total: Long, locale: Locale, onClick: (() -> Unit)?, onReading: (() -> Unit)?) {
    val label = stringResource(R.string.reading_this_week)
    val said = spoken(stringResource(R.string.list_separator), label, readingTime(total, locale, MeasureFormat.FormatWidth.WIDE))
    ReadingTile(said, MaterialTheme.colorScheme.primaryContainer, onClick, onReading) {
        Column(Modifier.fillMaxSize().whenOpen()) {
            WeekBars(week, today, locale, Modifier.fillMaxWidth().weight(1f))
            Spacer(Modifier.height(8.dp))
            Figure(readingTime(total, locale, MeasureFormat.FormatWidth.NARROW), label)
        }
        // Squeezed, there is no room for seven days: three bars stand for them.
        Row(Modifier.asBadge().whenSqueezed().size(BadgeSize).padding(8.dp), Arrangement.spacedBy(5.dp, Alignment.CenterHorizontally), Alignment.Bottom) {
            for (tall in listOf(0.45f, 1f, 0.7f)) Box(Modifier.width(6.dp).fillMaxHeight(tall).clip(CircleShape).background(MaterialTheme.colorScheme.primary))
        }
    }
}

/**
 * The days of a week ([week] as [weekReading] has it), a bar for each: how much of the most read on
 * one of them was read on it. [today] is the place in the week of today, whose letter is bold. On
 * the theme's primary container.
 */
@Composable
internal fun WeekBars(week: List<Long?>, today: Int, locale: Locale, modifier: Modifier = Modifier, bar: Dp = 12.dp) {
    val colors = MaterialTheme.colorScheme
    val initials = remember(locale) { weekDays(WeekFields.of(locale).firstDayOfWeek).map { it.getDisplayName(java.time.format.TextStyle.NARROW_STANDALONE, locale) } }
    // (A few minutes are a short bar, even in a week with nothing more.)
    val most = maxOf(week.maxOf { it ?: 0L }, FULL_BAR_FROM_MS)
    Row(modifier, horizontalArrangement = Arrangement.SpaceBetween) {
        week.forEachIndexed { index, millis ->
            Column(Modifier.fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally) {
                val read = (millis ?: 0L) >= READ_DAY_MS
                val height by animateFloatAsState(
                    if (read) ((millis ?: 0L) / most.toFloat()).coerceIn(0.24f, 1f) else 0f,
                    MaterialTheme.motionScheme.slowSpatialSpec(), label = "day",
                )
                Box(Modifier.weight(1f).width(bar), contentAlignment = Alignment.BottomCenter) {
                    // A day without is a dot on the line, paler if it is still to come.
                    Box(Modifier.size(6.dp).clip(CircleShape).background(colors.onPrimaryContainer.copy(alpha = if (millis == null) 0.12f else 0.28f)))
                    if (height > 0f) Box(Modifier.fillMaxWidth().fillMaxHeight(height).clip(CircleShape).background(colors.primary))
                }
                Text(
                    initials[index], style = MaterialTheme.typography.labelSmall, maxLines = 1,
                    fontWeight = if (index == today) FontWeight.Bold else null,
                    color = colors.onPrimaryContainer.copy(alpha = if (index == today) 1f else 0.7f),
                    modifier = Modifier.padding(top = 2.dp),
                )
            }
        }
    }
}

/** A day this long fills its bar when no day of the week was longer. */
private const val FULL_BAR_FROM_MS = 30 * 60_000L

/**
 * The days in a row with reading on each. The flame's badge is a full burst once today is one of
 * them; until then it is a quiet circle, the run being yesterday's. With no run on, the longest there was.
 */
@Composable
private fun CarouselItemScope.StreakTile(streak: Int, longest: Int, readToday: Boolean, words: Dp, locale: Locale, onClick: (() -> Unit)?, onReading: (() -> Unit)?) {
    val label = stringResource(if (streak > 0) R.string.reading_streak else R.string.reading_longest_streak)
    val value = daysInARow(if (streak > 0) streak else longest, locale)
    ReadingTile(spoken(stringResource(R.string.list_separator), label, value), MaterialTheme.colorScheme.tertiaryContainer, onClick, onReading) { tile ->
        FlameBadge(readToday, Modifier.asBadge())
        with(tile) { Figure(value, label, Modifier.align(Alignment.BottomStart).widthIn(max = words).whenOpen()) }
    }
}

/** "5 days", in the phone's language. */
@Composable
internal fun daysInARow(days: Int, locale: Locale): String =
    remember(days, locale) { MeasureFormat.getInstance(locale, MeasureFormat.FormatWidth.WIDE).format(Measure(days, MeasureUnit.DAY)) }

/** The streak's flame, [lit] once today is one of its days. On the theme's tertiary container. */
@Composable
internal fun FlameBadge(lit: Boolean, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    MorphBadge(
        if (lit) MaterialShapes.SoftBurst else MaterialShapes.Circle,
        if (lit) colors.tertiary else colors.onTertiaryContainer.copy(alpha = 0.12f),
        modifier.size(BadgeSize),
    ) {
        Icon(LibraryIcons.Flame, null, Modifier.size(24.dp), tint = if (lit) colors.onTertiary else colors.onTertiaryContainer)
    }
}

/** The books read to the end, the latest of them fanned out like cards in a hand; squeezed, the hand closes. */
@Composable
private fun CarouselItemScope.FinishedTile(finished: List<Book>, words: Dp, locale: Locale, onClick: (() -> Unit)?, onReading: (() -> Unit)?) {
    val count = remember(finished.size, locale) { NumberFormat.getIntegerInstance(locale).format(finished.size) }
    val said = spoken(stringResource(R.string.list_separator), stringResource(R.string.reading_books_finished), count)
    ReadingTile(said, MaterialTheme.colorScheme.secondaryContainer, onClick, onReading) { tile ->
        Box(Modifier.asBadge().size(BadgeSize), contentAlignment = Alignment.CenterStart) {
            if (finished.isEmpty()) {
                MorphBadge(MaterialShapes.Circle, LocalContentColor.current.copy(alpha = 0.12f), Modifier.size(BadgeSize)) { Icon(JacketIcons.Check, null, Modifier.size(22.dp)) }
            }
            val side = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1f else -1f
            finished.take(3).forEachIndexed { index, book ->
                CoverImage(
                    book,
                    Modifier.zIndex(3f - index).graphicsLayer {
                        translationX = side * lerp(((BadgeSize - CoverWidth) / 2).toPx() + index * 2.dp.toPx(), index * 19.dp.toPx(), open)
                        rotationZ = (index - 1) * lerp(3f, 5f, open)
                    }.size(width = CoverWidth, height = 43.dp).clip(RoundedCornerShape(5.dp)),
                    maxHeight = 200,
                )
            }
        }
        // (The covers say that it is books: the shelf's own word for them is enough, and short.)
        with(tile) { Figure(count, stringResource(R.string.library_title_finished), Modifier.align(Alignment.BottomStart).widthIn(max = words).whenOpen()) }
    }
}

private val CoverWidth = 29.dp

/** A long time in whole hours, from so many [hours] of it: at a glance the minutes are no matter. ("Your reading" has them.) */
private fun glance(millis: Long, hours: Int): Long = if (millis >= hours * HOUR_MS) millis - millis % HOUR_MS else millis

private const val HOUR_MS = 60 * 60_000L

/** The year so far, and how much of it was listened to. */
@Composable
private fun CarouselItemScope.YearTile(year: Long, listened: Long, words: Dp, locale: Locale, onClick: (() -> Unit)?, onReading: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.reading_this_year)
    val heard = listened.takeIf { it >= READ_DAY_MS }
    val said = spoken(
        stringResource(R.string.list_separator), label, readingTime(year, locale, MeasureFormat.FormatWidth.WIDE),
        heard?.let { stringResource(R.string.reading_listened, readingTime(it, locale, MeasureFormat.FormatWidth.WIDE)) },
    )
    ReadingTile(said, colors.surfaceContainerHigh, onClick, onReading) { tile ->
        MorphBadge(MaterialShapes.Cookie9Sided, colors.primary, Modifier.asBadge().size(BadgeSize)) {
            Icon(JacketIcons.Clock, null, Modifier.size(22.dp), tint = colors.onPrimary)
        }
        with(tile) {
            // (Beside the badge there is no room for it with the phone's font turned up; "Your reading" has it.)
            if (heard != null && LocalDensity.current.fontScale <= 1.3f) {
                Row(Modifier.align(Alignment.TopEnd).height(BadgeSize).whenWhole(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(JacketIcons.Headphones, null, Modifier.size(14.dp), tint = colors.onSurfaceVariant)
                    Spacer(Modifier.width(4.dp))
                    Text(
                        readingTime(glance(heard, 1), locale, MeasureFormat.FormatWidth.NARROW), style = MaterialTheme.typography.labelMedium,
                        color = colors.onSurfaceVariant, maxLines = 1, softWrap = false,
                    )
                }
            }
            Figure(readingTime(glance(year, 10), locale, MeasureFormat.FormatWidth.NARROW), label, Modifier.align(Alignment.BottomStart).widthIn(max = words).whenOpen())
        }
    }
}

/** The way to the whole of "Your reading": an arrow, and beside it the last four weeks as the calendar there has them. */
@Composable
private fun CarouselItemScope.AllTile(days: List<Long>, large: Dp, onClick: (() -> Unit)?, onReading: (() -> Unit)?) {
    val colors = MaterialTheme.colorScheme
    val label = stringResource(R.string.reading_see_all)
    // Seven days to a row, in what the arrow leaves of the tile's width.
    val dot = ((large - TilePadding * 2 - BadgeSize - 28.dp) / 7).coerceIn(5.dp, 8.dp)
    ReadingTile(label, colors.primary, onClick, onReading) { tile ->
        MorphBadge(MaterialShapes.Circle, colors.onPrimary, Modifier.asBadge().size(BadgeSize)) {
            Icon(LibraryIcons.Forward, null, Modifier.size(24.dp), tint = colors.primary)
        }
        with(tile) {
            Column(Modifier.align(Alignment.TopEnd).whenWhole(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                for (week in days.chunked(7)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (day in week) {
                            Box(Modifier.size(dot).clip(CircleShape).background(colors.onPrimary.copy(alpha = 0.18f + 0.205f * readingShade(day))))
                        }
                    }
                }
            }
            Figure(label, stringResource(R.string.reading_title), Modifier.align(Alignment.BottomStart).whenOpen())
        }
    }
}
