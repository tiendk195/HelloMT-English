package com.example.domain.model

data class UnitSeed(
    val unitId: String,
    val cefrLevel: CefrLevel,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val guidebookKeyPhrases: List<GuidebookPhrase>,
    val vocabWords: List<VocabSeed>,
    val grammarLesson: GrammarLessonContent,
    val listeningLesson: ListeningLessonContent,
    val speakingLesson: SpeakingLessonContent,
    val miniStory: MiniStoryContent
)

data class GuidebookPhrase(
    val english: String,
    val ipa: String,
    val meaning: String
)

data class VocabSeed(
    val wordId: String,
    val word: String,
    val ipa: String,
    val partOfSpeech: String,
    val definition: String,
    val vietnameseGloss: String,
    val exampleSentence: String
)

data class GrammarLessonContent(
    val lessonId: String,
    val title: String,
    val ruleTitle: String,
    val explanation: String,
    val formulaExample: String,
    val exercises: List<GrammarExercise>
)

sealed class GrammarExercise {
    abstract val id: String
    abstract val prompt: String
    abstract val explanation: String

    data class FillInTheBlank(
        override val id: String,
        override val prompt: String,
        val sentenceBeforeBlank: String,
        val sentenceAfterBlank: String,
        val options: List<String>,
        val correctOptionIndex: Int,
        override val explanation: String
    ) : GrammarExercise()

    data class SentenceReorder(
        override val id: String,
        override val prompt: String,
        val shuffledTokens: List<String>,
        val correctTokens: List<String>,
        override val explanation: String
    ) : GrammarExercise()
}

data class ListeningLessonContent(
    val lessonId: String,
    val title: String,
    val speakerContext: String,
    val audioTranscript: String,
    val questions: List<ListeningQuestion>
)

data class ListeningQuestion(
    val id: String,
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

data class SpeakingLessonContent(
    val lessonId: String,
    val title: String,
    val tip: String,
    val prompts: List<SpeakingPrompt>
)

data class SpeakingPrompt(
    val id: String,
    val contextLabel: String,
    val targetSentence: String,
    val ipaHint: String
)

data class MiniStoryContent(
    val storyId: String,
    val title: String,
    val cefrLevel: CefrLevel,
    val setting: String,
    val lines: List<StoryDialogueLine>,
    val questions: List<ListeningQuestion>
)

data class StoryDialogueLine(
    val speaker: String,
    val text: String
)

data class RoadmapUnitUi(
    val unitId: String,
    val cefrLevel: CefrLevel,
    val orderIndex: Int,
    val title: String,
    val subtitle: String,
    val lessons: List<RoadmapLessonUi>,
    val completedCount: Int,
    val isUnlocked: Boolean
)

data class RoadmapLessonUi(
    val lessonId: String,
    val unitId: String,
    val cefrLevel: CefrLevel,
    val skillType: SkillType,
    val title: String,
    val description: String,
    val xpReward: Int,
    val isCompleted: Boolean,
    val isLegendaryCompleted: Boolean,
    val bestScorePercent: Int,
    val nodeState: NodeState
)
