package io.github.friendlyglobal.jacket.ui

import android.view.WindowManager
import androidx.activity.compose.LocalActivity
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.awaitHorizontalTouchSlopOrCancellation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.VerticalDragHandle
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.PointerInputChange
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onPlaced
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import androidx.window.layout.FoldingFeature
import androidx.window.layout.WindowInfoTracker
import io.github.friendlyglobal.jacket.R
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/*
 * Two things side by side, on a screen with the room for them: an open foldable, a tablet, a phone
 * on its side.
 *
 * On a screen that folds down its middle, the crease is where they part: nothing to be read or
 * tapped lies across it, and held half-open each half is a page of its own. Opened flat, the
 * handle between them makes either side larger; it settles on the crease when it is let go near
 * it, and a double tap puts it back.
 */

/** A fold that runs down the window from its top to its bottom, and whether it is held [halfOpen]. */
data class UprightFold(val bounds: IntRect, val halfOpen: Boolean = false)

/** The window's upright fold; null on a phone without one, or folded shut. Given to every screen by the app's root. */
val LocalUprightFold = compositionLocalOf<UprightFold?> { null }

@Composable
fun rememberUprightFold(): State<UprightFold?> {
    val activity = LocalContext.current.findActivity()
    return produceState<UprightFold?>(null, activity) {
        value = null
        if (activity == null) return@produceState
        WindowInfoTracker.getOrCreate(activity).windowLayoutInfo(activity).collect { layout ->
            value = layout.displayFeatures.firstNotNullOfOrNull { it as? FoldingFeature }
                ?.takeIf { it.orientation == FoldingFeature.Orientation.VERTICAL }
                ?.let { UprightFold(IntRect(it.bounds.left, it.bounds.top, it.bounds.right, it.bounds.bottom), it.state == FoldingFeature.State.HALF_OPENED) }
        }
    }
}

/** Where a window is divided, all in dp from the side the reader starts at (the right, in Arabic). */
internal object Split {
    /** Windows at least this wide have room for two panes. */
    const val ROOMY = 700f

    /** With a fold down the middle, so do narrower ones: the halves of an open foldable are two screens already. */
    const val ROOMY_FOLDED = 580f

    /** Neither pane is dragged narrower than this. */
    const val LEAST = 280f

    /** Let go this near the crease (or the usual place), the handle settles on it. */
    const val SNAP = 32f

    /** The middle of a fold from [foldLeft] to [foldRight], if it is near enough the middle of a window [width] wide to part it in two. */
    fun crease(width: Float, foldLeft: Float?, foldRight: Float?, leftToRight: Boolean = true): Float? {
        if (foldLeft == null || foldRight == null || width <= 0f) return null
        val middle = (foldLeft + foldRight) / 2f
        return (if (leftToRight) middle else width - middle).takeIf { it in width * 0.4f..width * 0.6f }
    }

    fun roomForTwo(width: Float, crease: Float?): Boolean = width >= if (crease != null) ROOMY_FOLDED else ROOMY

    /**
     * Where the panes part: the crease of a phone held half-open, whatever was [chosen]; else the
     * share of the window chosen (0 while nothing was); else the crease; else the [usual] place.
     */
    fun at(width: Float, crease: Float?, halfOpen: Boolean, chosen: Float, usual: Float): Float = when {
        crease != null && (halfOpen || chosen <= 0f) -> crease
        chosen <= 0f -> usual
        else -> within(width, chosen * width)
    }

    fun within(width: Float, at: Float): Float = at.coerceIn(LEAST, (width - LEAST).coerceAtLeast(LEAST))

    /** The share of the window to keep when the handle is let go [at] a place: 0, the place it has by itself, when it is near that. */
    fun letGo(width: Float, at: Float, crease: Float?, usual: Float, snap: Float = SNAP): Float =
        if (kotlin.math.abs(at - (crease ?: usual)) <= snap) 0f else within(width, at) / width
}

/** The window's width and the crease down it, as [Split] reckons them. */
private class WindowSplit(val width: Float, val crease: Float?, val halfOpen: Boolean)

@Composable
private fun windowSplit(): WindowSplit = with(LocalDensity.current) {
    val width = LocalWindowInfo.current.containerSize.width.toDp().value
    val fold = LocalUprightFold.current
    val crease = Split.crease(
        width, fold?.bounds?.left?.toDp()?.value, fold?.bounds?.right?.toDp()?.value,
        LocalLayoutDirection.current == LayoutDirection.Ltr,
    )
    WindowSplit(width, crease, fold?.halfOpen == true)
}

/** The crease of an open foldable, from the side the reader starts at; null where there is none, or the window is too narrow to mind it. */
@Composable
internal fun crease(): Dp? = windowSplit().let { window -> window.crease?.takeIf { Split.roomForTwo(window.width, it) }?.dp }

/** The window has room for two panes side by side. */
@Composable
fun roomForTwoPanes(): Boolean = windowSplit().let { Split.roomForTwo(it.width, it.crease) }

/**
 * Two panes, [start] and [end], and the handle between them. [chosen] is the share of the window
 * the first was given (0 while it is where it falls by itself: the crease, or [usual]).
 */
@Composable
fun TwoPanes(
    chosen: Float,
    onChosen: (Float) -> Unit,
    usual: (Dp) -> Dp,
    start: @Composable () -> Unit,
    /** Given the width there is for it. */
    end: @Composable (Dp) -> Unit,
    modifier: Modifier = Modifier,
) {
    val window = windowSplit()
    val natural = usual(window.width.dp).value
    val settled = Split.at(window.width, window.crease, window.halfOpen, chosen, natural)
    // Where the handle is while a finger has it; negative while none has.
    var held by remember { mutableFloatStateOf(-1f) }
    val at = if (held >= 0f) Split.within(window.width, held) else settled
    Row(modifier.fillMaxSize()) {
        // Side by side, each is read through before the other: not a line of one, then whatever
        // of the other happens to be level with it.
        Box(Modifier.width((at - PaneGap.value / 2f).dp).fillMaxHeight().semantics { isTraversalGroup = true }) { start() }
        PaneHandle(
            at = at, width = window.width,
            // Held half-open there is nothing to choose: the crease is the edge of both.
            enabled = !(window.halfOpen && window.crease != null),
            onDrag = { held = (if (held >= 0f) held else settled) + it },
            onLetGo = {
                if (held >= 0f) onChosen(Split.letGo(window.width, held, window.crease, natural))
                held = -1f
            },
            // (A key's step is hardly longer than the snap: it would never get away from the crease.)
            onPlace = { onChosen(Split.letGo(window.width, it, window.crease, natural, snap = 4f)) },
            onReset = { onChosen(0f) },
        )
        Box(Modifier.weight(1f).fillMaxHeight().semantics { isTraversalGroup = true }) { end((window.width - at - PaneGap.value / 2f).dp) }
    }
}

/** The room between two panes, the handle in its middle. */
private val PaneGap = 24.dp

/** The arrow keys move a handle by this share of the window. */
private const val KEY_STEP = 0.05f

/**
 * The handle between two panes. Dragged, it moves the edge; to a screen reader it is a slider,
 * and with a keyboard the arrows move it.
 */
@Composable
private fun PaneHandle(
    at: Float,
    width: Float,
    enabled: Boolean,
    onDrag: (Float) -> Unit,
    onLetGo: () -> Unit,
    onPlace: (Float) -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val gap = modifier.width(PaneGap).fillMaxHeight()
    if (!enabled) return Box(gap)
    val haptics = rememberHaptics()
    val interaction = remember { MutableInteractionSource() }
    val ltr = LocalLayoutDirection.current == LayoutDirection.Ltr
    val label = stringResource(R.string.pane_resize)
    val place by rememberUpdatedState(onPlace)
    val reset by rememberUpdatedState(onReset)
    val drag by rememberUpdatedState(onDrag)
    val letGo by rememberUpdatedState(onLetGo)
    val placed = remember { PlacedAt() }
    Box(gap, contentAlignment = Alignment.Center) {
        VerticalDragHandle(
            interactionSource = interaction,
            modifier = Modifier
                .pointerInput(Unit) { detectTapGestures(onDoubleTap = { haptics.tick(); reset() }) }
                .onPlaced { placed.at = it }
                .pointerInput(ltr) {
                    // Where the finger is in the window. The handle moves as it is dragged, so how
                    // far the finger has gone can't be told from the handle: it would lag behind.
                    fun PointerInputChange.across() = placed.at?.takeIf { it.isAttached }?.localToRoot(position)?.x ?: position.x
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        // (Until it has moved a little it may be a tap, the first of two perhaps.)
                        var gone = 0f
                        val start = awaitHorizontalTouchSlopOrCancellation(down.id) { change, over -> change.consume(); gone = over } ?: return@awaitEachGesture
                        val dragging = DragInteraction.Start()
                        interaction.tryEmit(dragging)
                        haptics.tick()
                        var last = start.across() - gone
                        try {
                            while (true) {
                                val finger = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                                val x = finger.across()
                                if (x != last) drag((if (ltr) x - last else last - x).toDp().value)
                                last = x
                                finger.consume()
                                if (!finger.pressed) break
                            }
                        } finally {
                            interaction.tryEmit(DragInteraction.Stop(dragging))
                            letGo()
                        }
                    }
                }
                .pointerHoverIcon(ResizeIcon)
                .onKeyEvent { event ->
                    val step = when (event.key) {
                        Key.DirectionLeft -> -KEY_STEP
                        Key.DirectionRight -> KEY_STEP
                        else -> return@onKeyEvent false
                    }
                    if (event.type == KeyEventType.KeyDown) place(at + (if (ltr) step else -step) * width)
                    true
                }
                .semantics {
                    contentDescription = label
                    val least = Split.LEAST / width
                    progressBarRangeInfo = ProgressBarRangeInfo(at / width, least..(1f - least).coerceAtLeast(least))
                    setProgress { place(it * width); true }
                }
                .focusable(interactionSource = interaction),
        )
    }
}

/** Where the handle was last placed: read by its gestures, and by nothing that is drawn. */
private class PlacedAt(var at: LayoutCoordinates? = null)

private val ResizeIcon = PointerIcon(android.view.PointerIcon.TYPE_HORIZONTAL_DOUBLE_ARROW)

// ---------------------------------------------------------------------------------------------
// Sheets
// ---------------------------------------------------------------------------------------------

/**
 * A sheet: up from the bottom of a phone, and at the side of a window with room for two panes,
 * where what it is about stays in view beside it (the page whose text size is being changed, say).
 * On an open foldable it is the far half of the screen, from the crease.
 *
 * Choosing something in it calls `leave`: the sheet slides away on its own spring, and only then
 * is it dropped from the composition and the given follow-up run. (Dropped at once, a sheet just
 * vanishes from the middle of the screen.)
 */
@Composable
fun AdaptiveSheet(
    onGone: () -> Unit,
    /** Opens as tall as the screen allows, rather than half way. */
    fullHeight: Boolean = false,
    content: @Composable ColumnScope.(leave: (then: () -> Unit) -> Unit) -> Unit,
) {
    if (roomForTwoPanes()) SideSheet(onGone, content) else BottomSheet(onGone, fullHeight, content)
}

@Composable
private fun BottomSheet(onGone: () -> Unit, fullHeight: Boolean, content: @Composable ColumnScope.(leave: (then: () -> Unit) -> Unit) -> Unit) {
    val state = rememberBottomSheetState(SheetValue.Hidden, if (fullHeight) FullHeightOnly else AnyHeight)
    val scope = rememberCoroutineScope()
    val gone by rememberUpdatedState(onGone)
    val leave: (() -> Unit) -> Unit = { then ->
        scope.launch {
            try {
                state.hide()
            } finally {
                gone()
                then()
            }
        }
    }
    ModalBottomSheet(onDismissRequest = onGone, sheetState = state) { content(leave) }
}

private val AnyHeight = setOf(SheetValue.Hidden, SheetValue.PartiallyExpanded, SheetValue.Expanded)
private val FullHeightOnly = setOf(SheetValue.Hidden, SheetValue.Expanded)

/** How wide a sheet at the side is by itself, where there is no crease for it to start from. */
private val SideSheetWidth = 400.dp

/** The share of the window left to what is beside a side sheet, once it has been dragged: the next one opens as wide. */
private var chosen by mutableFloatStateOf(0f)

/** Dragged narrower than this and let go, a side sheet closes. */
private const val CLOSES_BELOW = 220f

@Composable
private fun SideSheet(onGone: () -> Unit, content: @Composable ColumnScope.(leave: (then: () -> Unit) -> Unit) -> Unit) {
    val scope = rememberCoroutineScope()
    val gone by rememberUpdatedState(onGone)
    val shown = remember { MutableTransitionState(false).apply { targetState = true } }
    var leaving by remember { mutableStateOf(false) }
    val leave: (() -> Unit) -> Unit = { then ->
        if (!leaving) {
            leaving = true
            shown.targetState = false
            scope.launch {
                try {
                    snapshotFlow { shown.isIdle && !shown.currentState }.first { it }
                } finally {
                    gone()
                    then()
                }
            }
        }
    }
    val window = windowSplit()
    val activityWindow = LocalActivity.current?.window
    var held by remember { mutableFloatStateOf(-1f) }
    Dialog(
        onDismissRequest = { leave {} },
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false),
    ) {
        val dialog = (LocalView.current.parent as? DialogWindowProvider)?.window
        SideEffect {
            if (dialog == null) return@SideEffect
            // What the sheet is about stays as it is beside it: not dimmed. The sheet moves by itself, and not the window with it.
            dialog.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
            dialog.setWindowAnimations(0)
            // (The clock and the battery over the page are still the page's.)
            if (activityWindow != null) {
                val under = WindowCompat.getInsetsController(activityWindow, activityWindow.decorView)
                WindowCompat.getInsetsController(dialog, dialog.decorView).apply {
                    isAppearanceLightStatusBars = under.isAppearanceLightStatusBars
                    isAppearanceLightNavigationBars = under.isAppearanceLightNavigationBars
                }
            }
        }
        val usual = window.width - minOf(SideSheetWidth.value, window.width / 2f)
        val settled = Split.at(window.width, window.crease, window.halfOpen, chosen, usual)
        val at = if (held >= 0f) held.coerceIn(Split.LEAST, window.width - CLOSES_BELOW / 2f) else settled
        val direction = if (LocalLayoutDirection.current == LayoutDirection.Ltr) 1 else -1
        val motion = MaterialTheme.motionScheme
        BoxWithConstraints(Modifier.fillMaxSize()) {
            // A tap beside the sheet closes it.
            Box(Modifier.fillMaxSize().pointerInput(Unit) { detectTapGestures { leave {} } })
            AnimatedVisibility(
                visibleState = shown,
                enter = slideInHorizontally(motion.defaultSpatialSpec()) { it * direction },
                exit = slideOutHorizontally(motion.fastSpatialSpec()) { it * direction },
                modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
            ) {
                Surface(
                    shape = RoundedCornerShape(topStart = 28.dp, bottomStart = 28.dp),
                    color = BottomSheetDefaults.ContainerColor,
                    shadowElevation = 6.dp,
                    modifier = Modifier.width(max(maxWidth - at.dp, 0.dp)).fillMaxHeight(),
                ) {
                    Row(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical + WindowInsetsSides.End))) {
                        PaneHandle(
                            at = at, width = window.width,
                            enabled = !(window.halfOpen && window.crease != null),
                            onDrag = { held = (if (held >= 0f) held else settled) + it },
                            onLetGo = {
                                val let = held
                                held = -1f
                                when {
                                    let < 0f -> {}
                                    window.width - let < CLOSES_BELOW -> leave {}
                                    else -> chosen = Split.letGo(window.width, let, window.crease, usual)
                                }
                            },
                            onPlace = { chosen = Split.letGo(window.width, it, window.crease, usual) },
                            onReset = { chosen = 0f },
                        )
                        Column(Modifier.weight(1f).fillMaxHeight()) {
                            IconButton(onClick = { leave {} }, modifier = Modifier.align(Alignment.End).padding(end = 4.dp)) {
                                Icon(JacketIcons.Close, stringResource(R.string.common_dismiss))
                            }
                            content(leave)
                        }
                    }
                }
            }
        }
    }
}
