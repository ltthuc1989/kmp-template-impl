package me.ltthuc.kmp.feature.learningpath.game.spellletters

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.delay
import me.ltthuc.kmp.core.resource.Res
import me.ltthuc.kmp.core.resource.spell_letters_guide
import me.ltthuc.kmp.core.ui.audio.ScreenVoicePrompt
import me.ltthuc.kmp.core.ui.screen.AsyncLoadContents
import me.ltthuc.kmp.feature.learningpath.game.common.CreamBackground
import me.ltthuc.kmp.feature.learningpath.game.common.GUIDE_IDLE_MS
import me.ltthuc.kmp.feature.learningpath.game.common.GameHandGuide
import me.ltthuc.kmp.feature.learningpath.game.common.HandStep
import me.ltthuc.kmp.feature.learningpath.game.common.ReadingTextDark
import me.ltthuc.kmp.feature.learningpath.game.common.gameSegmentsFor
import me.ltthuc.kmp.feature.learningpath.game.pickword.view.PicturePanel
import me.ltthuc.kmp.feature.learningpath.game.spellletters.view.DraggableLetterTile
import me.ltthuc.kmp.feature.learningpath.game.spellletters.view.LETTER_TILE_SIZE
import me.ltthuc.kmp.feature.learningpath.game.spellletters.view.WordSlot
import me.ltthuc.kmp.feature.learningpath.step.common.StepHeader
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import kotlin.math.hypot

/**
 * Drag letter tiles from the scatter row into the target word's slots. Industry-standard:
 * wrong drop springs back, correct drop locks. No bottom bar, cream background.
 */
@Composable
internal fun SpellLettersScreen(
    unitId: String,
    gameIndex: Int,
    totalGames: Int,
    onClose: () -> Unit,
    onJumpToGame: (Int) -> Unit,
    onGameComplete: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SpellLettersViewModel = koinViewModel(key = unitId) { parametersOf(unitId) },
) {
    val screenState by viewModel.screenState.collectAsStateWithLifecycle()

    DisposableEffect(viewModel) {
        onDispose { viewModel.onLeaveScreen() }
    }
    val stepSegments = remember(totalGames) { gameSegmentsFor(totalGames) }

    ScreenVoicePrompt("vp_game_spell")

    AsyncLoadContents(
        modifier = modifier.fillMaxSize(),
        screenState = screenState,
        containerColor = Color.Transparent,
    ) { ui ->
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            topBar = {
                StepHeader(
                    currentStepIndex = gameIndex,
                    showBanner = false,
                    stepSegments = stepSegments,
                    onClose = onClose,
                    onStepJump = onJumpToGame,
                    guideText = stringResource(Res.string.spell_letters_guide),
                )
            },
        ) { innerPadding ->
            SpellLettersCanvas(
                ui = ui,
                onGameComplete = onGameComplete,
                onDrop = viewModel::onLetterDroppedOnSlot,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(CreamBackground),
            )
        }
    }
}

@Composable
private fun SpellLettersCanvas(
    ui: SpellLettersUiState,
    onGameComplete: () -> Unit,
    onDrop: (letter: Char, slotIndex: Int?) -> Boolean,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val snapRadiusPx = with(density) { SNAP_RADIUS_DP.dp.toPx() }

    // Keyed by round so each new word starts with fresh empty maps (no inherited positions/snap
    // targets). Using remember(round) instead of a clearing LaunchedEffect avoids a race where the
    // clear ran AFTER the new slots reported their centers, leaving slotCenters empty → nothing
    // droppable on round 2+.
    val slotCenters = remember(ui.currentRoundIndex) { mutableStateMapOf<Int, Offset>() }
    // matchedSnapTargets / usedTiles keyed by tile position in tileOrder (NOT by letter) so words
    // with duplicate letters (e.g. "egg") track each physical tile independently.
    val matchedSnapTargets = remember(ui.currentRoundIndex) { mutableStateMapOf<Int, Offset>() }
    val usedTiles = remember(ui.currentRoundIndex) { mutableStateMapOf<Int, Boolean>() }
    val tileOrigins = remember(ui.currentRoundIndex) { mutableStateMapOf<Int, Offset>() }

    // Idle 5s → hand guide demos dragging a tile into the first empty slot. Only on the FIRST round
    // (teach the drag once); later rounds get no hand. A drop re-arms it within round 0.
    var boxOrigin by remember { mutableStateOf(Offset.Zero) }
    var interactionTick by remember { mutableStateOf(0) }
    var showHint by remember { mutableStateOf(false) }
    LaunchedEffect(interactionTick, ui.currentRoundIndex, ui.isComplete) {
        showHint = false
        if (!ui.isComplete && ui.currentRoundIndex == 0) {
            delay(GUIDE_IDLE_MS)
            showHint = true
        }
    }

    // Auto-advance to the next game once the final word's audio has finished
    // (isComplete is only set after playWordAndAwait completes in the ViewModel).
    LaunchedEffect(ui.isComplete) {
        if (ui.isComplete) {
            delay(1_000L)
            onGameComplete()
        }
    }

    BoxWithConstraints(modifier = modifier.onGloballyPositioned { boxOrigin = it.boundsInWindow().topLeft }) {
        // Cấp 5 có từ 5–6 chữ (`nature`, `famous`): 6 ô 72dp + khe là ~550dp, tràn màn điện
        // thoại. Hàng ô kéo (khe 14dp, rộng hơn hàng ô trống) là hàng chật nhất nên tính theo nó.
        val letterCount = ui.currentRound.word.length.coerceAtLeast(1)
        val tileSize = ((maxWidth - SIDE_PADDING * 2 - TILE_GAP * (letterCount - 1)) / letterCount)
            .coerceAtMost(LETTER_TILE_SIZE)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SIDE_PADDING, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = "${ui.currentRoundIndex + 1} / ${ui.totalRounds}",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = ReadingTextDark.copy(alpha = 0.7f),
            )
            Spacer(Modifier.height(12.dp))

            val round = ui.currentRound
            PicturePanel(
                word = round.picture,
                modifier = Modifier
                    .fillMaxWidth(fraction = 0.40f)
                    .aspectRatio(1f),
            )
            Spacer(Modifier.height(20.dp))

            // Key both rows by current round so each new round forces fresh internal state
            // in WordSlot + DraggableLetterTile (Animatable position resets to scatter origin).
            androidx.compose.runtime.key(ui.currentRoundIndex) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                ) {
                    round.word.forEachIndexed { slotIdx, char ->
                        WordSlot(
                            letter = char,
                            filled = slotIdx in ui.filledSlots,
                            tileSize = tileSize,
                            onCenterPositioned = { slotCenters[slotIdx] = it },
                        )
                    }
                }

                Spacer(Modifier.weight(1f, fill = true))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(TILE_GAP, Alignment.CenterHorizontally),
                ) {
                    round.tileOrder.forEachIndexed { tileIdx, letter ->
                        DraggableLetterTile(
                            letter = letter,
                            tint = round.tint,
                            tileSize = tileSize,
                            isUsed = usedTiles[tileIdx] == true,
                            snapTarget = matchedSnapTargets[tileIdx],
                            onCenterPositioned = { tileOrigins[tileIdx] = it },
                            onDragEnd = { center ->
                                interactionTick++
                                val nearest = nearestSlot(center, slotCenters, snapRadiusPx)
                                val matched = onDrop(letter, nearest)
                                if (matched && nearest != null) {
                                    usedTiles[tileIdx] = true
                                    slotCenters[nearest]?.let { slot ->
                                        matchedSnapTargets[tileIdx] = slot
                                    }
                                }
                                matched
                            },
                        )
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
        }

        // Hand guide: drag the needed tile into the first empty slot.
        val firstEmpty = ui.currentRound.word.indices.firstOrNull { it !in ui.filledSlots }
        val needed = firstEmpty?.let { ui.currentRound.word[it] }
        val tileIdx = if (needed != null) {
            ui.currentRound.tileOrder.indices.firstOrNull { i ->
                ui.currentRound.tileOrder[i].equals(needed, ignoreCase = true) && usedTiles[i] != true
            }
        } else {
            null
        }
        val from = tileIdx?.let { tileOrigins[it] }
        val to = firstEmpty?.let { slotCenters[it] }
        val steps = if (from != null && to != null) {
            persistentListOf(HandStep.Drag(from - boxOrigin, to - boxOrigin))
        } else {
            persistentListOf()
        }
        GameHandGuide(isVisible = showHint && steps.isNotEmpty(), steps = steps)
    }
}

private fun nearestSlot(
    tileCenter: Offset,
    slotCenters: Map<Int, Offset>,
    radiusPx: Float,
): Int? {
    return slotCenters
        .map { (idx, center) -> idx to hypot(center.x - tileCenter.x, center.y - tileCenter.y) }
        .filter { (_, dist) -> dist <= radiusPx }
        .minByOrNull { it.second }
        ?.first
}

private const val SNAP_RADIUS_DP = 80
private val SIDE_PADDING = 24.dp
private val TILE_GAP = 14.dp
