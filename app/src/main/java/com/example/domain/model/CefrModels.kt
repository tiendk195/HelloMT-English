package com.example.domain.model

enum class CefrLevel(
    val code: String,
    val title: String,
    val subtitle: String,
    val orderIndex: Int
) {
    A1("A1", "Beginner", "Foundations & everyday phrases", 0),
    A2("A2", "Elementary", "Routine tasks & simple exchanges", 1),
    B1("B1", "Intermediate", "Travel, work & clear narratives", 2),
    B2("B2", "Upper-Intermediate", "Debate, fluency & abstract ideas", 3),
    C1("C1", "Advanced", "Nuanced rhetoric & academic fluency", 4),
    C2("C2", "Mastery", "Precision, idiom & executive command", 5);

    companion object {
        fun fromCode(code: String): CefrLevel =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: A1

        fun fromPlacementScore(correctCount: Int): CefrLevel = when {
            correctCount <= 2 -> A1
            correctCount <= 4 -> A2
            correctCount <= 6 -> B1
            correctCount <= 7 -> B2
            correctCount <= 9 -> C1
            else -> C2
        }
    }
}

enum class SkillType(
    val label: String,
    val shortLabel: String
) {
    VOCABULARY("Vocabulary", "Vocab"),
    GRAMMAR("Grammar", "Grammar"),
    LISTENING("Listening", "Listen"),
    SPEAKING("Speaking", "Speak")
}

data class PlacementQuestion(
    val id: String,
    val targetLevel: CefrLevel,
    val prompt: String,
    val contextSentence: String?,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)
