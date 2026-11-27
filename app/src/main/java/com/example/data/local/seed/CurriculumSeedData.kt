package com.example.data.local.seed

import com.example.data.local.LessonEntity
import com.example.data.local.UnitEntity
import com.example.data.local.VocabCardEntity
import com.example.domain.model.CefrLevel
import com.example.domain.model.MiniStoryContent
import com.example.domain.model.PlacementQuestion
import com.example.domain.model.SkillType
import com.example.domain.model.UnitSeed

object CurriculumSeedData {
    val placementQuestions: List<PlacementQuestion> = SeedPlacementQuestions.questions

    val allUnits: List<UnitSeed> =
        SeedBeginnerUnits.units + SeedIntermediateUnits.units + SeedAdvancedUnits.units

    private val unitById: Map<String, UnitSeed> = allUnits.associateBy { it.unitId }

    val allStories: List<MiniStoryContent> = allUnits.map { it.miniStory }

    fun getUnitSeed(unitId: String): UnitSeed? = unitById[unitId]

    fun getStoryById(storyId: String): MiniStoryContent? =
        allStories.firstOrNull { it.storyId == storyId }

    fun findUnitForLesson(lessonId: String): UnitSeed? {
        return allUnits.firstOrNull { unit ->
            lessonId == "${unit.unitId}_vocab" ||
                lessonId == unit.grammarLesson.lessonId ||
                lessonId == unit.listeningLesson.lessonId ||
                lessonId == unit.speakingLesson.lessonId
        }
    }

    fun toUnitEntities(unlockedUpToLevel: CefrLevel = CefrLevel.A1): List<UnitEntity> {
        return allUnits.map { seed ->
            UnitEntity(
                unitId = seed.unitId,
                cefrLevel = seed.cefrLevel.code,
                orderIndex = seed.orderIndex,
                title = seed.title,
                subtitle = seed.subtitle,
                isUnlocked = seed.cefrLevel.orderIndex <= unlockedUpToLevel.orderIndex
            )
        }
    }

    fun toLessonEntities(): List<LessonEntity> {
        return allUnits.flatMap { unit ->
            val baseOrder = (unit.cefrLevel.orderIndex * 100) + (unit.orderIndex * 10)
            listOf(
                LessonEntity(
                    lessonId = "${unit.unitId}_vocab",
                    unitId = unit.unitId,
                    cefrLevel = unit.cefrLevel.code,
                    skillType = SkillType.VOCABULARY.name,
                    title = "Core Vocabulary & Match Madness",
                    description = "Flashcards, recall & timed pair matching",
                    xpReward = 20,
                    orderIndex = baseOrder + 1
                ),
                LessonEntity(
                    lessonId = unit.grammarLesson.lessonId,
                    unitId = unit.unitId,
                    cefrLevel = unit.cefrLevel.code,
                    skillType = SkillType.GRAMMAR.name,
                    title = unit.grammarLesson.title,
                    description = unit.grammarLesson.ruleTitle,
                    xpReward = 25,
                    orderIndex = baseOrder + 2
                ),
                LessonEntity(
                    lessonId = unit.listeningLesson.lessonId,
                    unitId = unit.unitId,
                    cefrLevel = unit.cefrLevel.code,
                    skillType = SkillType.LISTENING.name,
                    title = unit.listeningLesson.title,
                    description = "Normal & Turtle 0.65x audio comprehension",
                    xpReward = 25,
                    orderIndex = baseOrder + 3
                ),
                LessonEntity(
                    lessonId = unit.speakingLesson.lessonId,
                    unitId = unit.unitId,
                    cefrLevel = unit.cefrLevel.code,
                    skillType = SkillType.SPEAKING.name,
                    title = unit.speakingLesson.title,
                    description = "Read-aloud scoring with speech check",
                    xpReward = 30,
                    orderIndex = baseOrder + 4
                )
            )
        }
    }

    fun toVocabEntities(): List<VocabCardEntity> {
        return allUnits.flatMap { unit ->
            unit.vocabWords.map { word ->
                VocabCardEntity(
                    wordId = word.wordId,
                    unitId = unit.unitId,
                    cefrLevel = unit.cefrLevel.code,
                    word = word.word,
                    ipa = word.ipa,
                    partOfSpeech = word.partOfSpeech,
                    definition = word.definition,
                    vietnameseGloss = word.vietnameseGloss,
                    exampleSentence = word.exampleSentence
                )
            }
        }
    }
}
