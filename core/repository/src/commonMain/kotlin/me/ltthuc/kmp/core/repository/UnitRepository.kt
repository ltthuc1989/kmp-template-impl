package me.ltthuc.kmp.core.repository

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import me.ltthuc.kmp.core.datasource.db.dao.LearningProgressDao
import me.ltthuc.kmp.core.datasource.db.dao.LevelDao
import me.ltthuc.kmp.core.datasource.db.dao.PhonicsLessonDao
import me.ltthuc.kmp.core.datasource.db.dao.UnitDao
import me.ltthuc.kmp.core.model.LessonCard
import me.ltthuc.kmp.core.model.LessonStatus
import me.ltthuc.kmp.core.model.PhonicsLesson
import me.ltthuc.kmp.core.model.PhonicsUnit
import me.ltthuc.kmp.core.model.UnitCard
import me.ltthuc.kmp.core.model.UnitLessons
import me.ltthuc.kmp.core.model.UnitLetterPreview
import me.ltthuc.kmp.core.model.UnitStatus

class UnitRepository(
    private val levelDao: LevelDao,
    private val unitDao: UnitDao,
    private val phonicsLessonDao: PhonicsLessonDao,
    private val unitCompletionRepository: UnitCompletionRepository,
    private val learningProgressDao: LearningProgressDao,
    private val appSettingRepository: AppSettingRepository,
    private val levelAccess: LevelAccess,
    private val lessonProgressRepository: LessonProgressRepository,
    private val dispatcher: CoroutineDispatcher,
) {
    fun observeUnits(levelId: String): Flow<List<PhonicsUnit>> = unitDao.observeAll().map { all ->
        all.filter { it.levelId == levelId }.sortedBy { it.orderIndex }.map { it.toModel() }
    }.flowOn(dispatcher)

    fun observeUnit(unitId: String): Flow<PhonicsUnit?> = unitDao.observeAll().map { all ->
        all.firstOrNull { it.id == unitId }?.toModel()
    }.flowOn(dispatcher)

    // toModel() parses each lesson's words/chant JSON — keep it off the UI collector.
    fun observeLessons(unitId: String): Flow<List<PhonicsLesson>> =
        phonicsLessonDao.observeByUnit(unitId).map { lessons -> lessons.map { it.toModel() } }
            .flowOn(dispatcher)

    /**
     * Mọi unit của mọi level kèm lesson, xếp đúng thứ tự học: level theo `orderIndex` của level,
     * unit theo `orderIndex` trong level.
     *
     * Không xếp theo chuỗi `levelId` như [UnitDao.observeAll]: "L10" đứng trước "L2" khi so chuỗi,
     * và game nào "lùi về unit trước" sẽ lặng lẽ lùi sai chỗ.
     *
     * Unit không có lesson nào (dữ liệu hỏng) vẫn giữ chỗ trong danh sách với `lessons` rỗng, để
     * chỉ số "unit trước / unit sau" không bị xô lệch.
     */
    fun observeCurriculum(): Flow<List<UnitLessons>> = combine(
        levelDao.observeAll(),
        unitDao.observeAll(),
        phonicsLessonDao.observeAll(),
    ) { levels, units, lessons ->
        val levelOrder = levels.associate { it.id to it.orderIndex }
        val lessonsByUnit = lessons.map { it.toModel() }.groupBy { it.unitId }
        units
            .sortedWith(compareBy({ levelOrder[it.levelId] ?: Int.MAX_VALUE }, { it.orderIndex }))
            .map { unit ->
                UnitLessons(
                    unit = unit.toModel(),
                    lessons = lessonsByUnit[unit.id].orEmpty().sortedBy { it.orderIndex },
                )
            }
    }.flowOn(dispatcher)

    /**
     * Per-lesson lock state for the Lesson Map. First lesson is always Unlocked; each
     * subsequent lesson unlocks only when the previous one has been completed at least once.
     * Developer mode forces every lesson to Completed (so Story/Mini Games unlock too).
     */
    fun observeLessonCards(unitId: String): Flow<List<LessonCard>> = combine(
        observeLessons(unitId),
        lessonProgressRepository.observeByUnit(unitId),
        learningProgressDao.observe(),
        appSettingRepository.setting,
    ) { lessons, progress, active, setting ->
        val sorted = lessons.sortedBy { it.orderIndex }
        val countById = progress.associateBy({ it.lessonId }, { it.completionCount })
        sorted.mapIndexed { index, lesson ->
            val count = countById[lesson.id] ?: 0
            val isCompleted = count > 0
            val isActive = active?.activeUnitId == unitId && active.activeLessonIndex == lesson.orderIndex
            val prevCompleted = index == 0 || (countById[sorted[index - 1].id] ?: 0) > 0
            val status = when {
                setting.developerMode -> LessonStatus.Completed
                isCompleted -> LessonStatus.Completed
                isActive -> LessonStatus.Active
                prevCompleted -> LessonStatus.Unlocked
                else -> LessonStatus.Locked
            }
            LessonCard(lesson, status, count)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun observeUnitCards(levelId: String): Flow<List<UnitCard>> = observeUnits(levelId).flatMapLatest { units ->
        if (units.isEmpty()) {
            flowOf(emptyList())
        } else {
            combine(
                combine(units.map { unit -> unitSignal(unit) }) { it.toList() },
                learningProgressDao.observe(),
                appSettingRepository.setting,
            ) { signals, progress, setting ->
                buildUnitCards(
                    signals = signals,
                    activeUnitId = progress?.activeUnitId,
                    developerMode = setting.developerMode,
                    levelOpenedFully = levelAccess.isOpenedFully(setting, levelId),
                )
            }
        }
    }

    suspend fun resetUnit(unitId: String) {
        unitCompletionRepository.reset(unitId)
    }

    private fun unitSignal(unit: PhonicsUnit): Flow<UnitSignal> = combine(
        unitCompletionRepository.observeCount(unit.id),
        observeLessons(unit.id),
    ) { count, lessons ->
        UnitSignal(
            unit = unit,
            completionCount = count,
            previewLetters = lessons.map { lesson ->
                UnitLetterPreview(
                    letter = lesson.displayLetter,
                    // Từ đầu tiên CÓ HÌNH (ảnh hoặc emoji), không phải từ đầu tiên có emoji:
                    // từ chỉ có ảnh riêng vẫn vẽ được, chốt theo emoji là bỏ sót nó.
                    word = lesson.words.firstOrNull { it.displays.isNotEmpty() },
                )
            },
        )
    }

    private fun buildUnitCards(
        signals: List<UnitSignal>,
        activeUnitId: String?,
        developerMode: Boolean,
        levelOpenedFully: Boolean,
    ): List<UnitCard> {
        val sorted = signals.sortedBy { it.unit.orderIndex }
        // Only one gate: sequential progress — a unit unlocks when the previous one is completed.
        // There is no payment gate (all content is free; Remove ads only removes ads).
        // Parent "open all" (levelOpenedFully) drops the sequential gate. Developer mode forces
        // every unit to Completed so QA can jump to any lesson/Story via the LessonSelectorSheet.
        return sorted.mapIndexed { index, signal ->
            val status = decideUnitStatus(
                isActive = signal.unit.id == activeUnitId,
                isCompleted = signal.completionCount > 0,
                prevCompleted = index == 0 || sorted[index - 1].completionCount > 0,
                developerMode = developerMode,
                levelOpenedFully = levelOpenedFully,
            )
            UnitCard(
                unit = signal.unit,
                status = status,
                completionCount = signal.completionCount,
                previewLetters = signal.previewLetters,
            )
        }
    }

    private data class UnitSignal(
        val unit: PhonicsUnit,
        val completionCount: Int,
        val previewLetters: List<UnitLetterPreview>,
    )
}

/** Pure per-unit gating decision (extracted for unit testing). */
internal fun decideUnitStatus(
    isActive: Boolean,
    isCompleted: Boolean,
    prevCompleted: Boolean,
    developerMode: Boolean,
    levelOpenedFully: Boolean,
): UnitStatus {
    val sequential = when {
        isCompleted -> UnitStatus.Completed
        isActive -> UnitStatus.Active
        prevCompleted -> UnitStatus.Unlocked
        else -> UnitStatus.Locked
    }
    return when {
        developerMode -> UnitStatus.Completed
        levelOpenedFully -> if (isCompleted) UnitStatus.Completed else UnitStatus.Unlocked
        else -> sequential
    }
}
