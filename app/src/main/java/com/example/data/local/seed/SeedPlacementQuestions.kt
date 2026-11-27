package com.example.data.local.seed

import com.example.domain.model.CefrLevel
import com.example.domain.model.PlacementQuestion

object SeedPlacementQuestions {
    val questions: List<PlacementQuestion> = listOf(
        PlacementQuestion(
            id = "pq_01",
            targetLevel = CefrLevel.A1,
            prompt = "Choose the correct greeting and verb form.",
            contextSentence = "Hello! My name ___ Elena, and I am from Madrid.",
            options = listOf("am", "is", "are", "be"),
            correctIndex = 1,
            explanation = "Use 'is' with singular third-person subjects like 'My name'."
        ),
        PlacementQuestion(
            id = "pq_02",
            targetLevel = CefrLevel.A1,
            prompt = "Complete the daily routine sentence.",
            contextSentence = "She usually ___ coffee at 8:00 every morning.",
            options = listOf("drink", "drinking", "drinks", "drank"),
            correctIndex = 2,
            explanation = "Present simple habits with 'she' take the '-s' ending: 'drinks'."
        ),
        PlacementQuestion(
            id = "pq_03",
            targetLevel = CefrLevel.A2,
            prompt = "Select the natural past-tense response.",
            contextSentence = "Did you enjoy the museum yesterday? — Yes, we ___ a wonderful time.",
            options = listOf("have", "had", "has", "having"),
            correctIndex = 1,
            explanation = "'Had' is the irregular past simple form of 'have' for completed past events."
        ),
        PlacementQuestion(
            id = "pq_04",
            targetLevel = CefrLevel.A2,
            prompt = "Choose the best preposition of movement.",
            contextSentence = "Walk ___ the bridge and turn left at the library.",
            options = listOf("across", "between", "underneath", "during"),
            correctIndex = 0,
            explanation = "'Walk across' describes moving from one side of a bridge or street to the other."
        ),
        PlacementQuestion(
            id = "pq_05",
            targetLevel = CefrLevel.B1,
            prompt = "Select the correct tense for an ongoing life experience.",
            contextSentence = "Marcus ___ in Kyoto since 2022 and still loves living there.",
            options = listOf("lives", "lived", "has lived", "was living"),
            correctIndex = 2,
            explanation = "Use present perfect ('has lived') with 'since' for actions continuing into the present."
        ),
        PlacementQuestion(
            id = "pq_06",
            targetLevel = CefrLevel.B1,
            prompt = "Choose the polite workplace conditional.",
            contextSentence = "If we ___ the deadline by two days, the design team could polish every slide.",
            options = listOf("extend", "extended", "will extend", "extending"),
            correctIndex = 1,
            explanation = "Second conditional uses past simple ('extended') + 'could/would' for hypothetical improvements."
        ),
        PlacementQuestion(
            id = "pq_07",
            targetLevel = CefrLevel.B2,
            prompt = "Pick the most precise discourse connector.",
            contextSentence = "___ the initial skepticism from analysts, the renewable grid outperformed projections.",
            options = listOf("Despite", "Although", "Whereas", "Nevertheless"),
            correctIndex = 0,
            explanation = "'Despite' is followed by a noun phrase ('the initial skepticism'), whereas 'Although' needs a clause."
        ),
        PlacementQuestion(
            id = "pq_08",
            targetLevel = CefrLevel.B2,
            prompt = "Identify the natural third-conditional reflection.",
            contextSentence = "Had they verified the sensor calibration earlier, the launch ___ delayed.",
            options = listOf(
                "would not be",
                "would not have been",
                "will not have been",
                "had not been"
            ),
            correctIndex = 1,
            explanation = "Inverted third conditional ('Had they verified...') pairs with 'would not have been' for past counterfactuals."
        ),
        PlacementQuestion(
            id = "pq_09",
            targetLevel = CefrLevel.C1,
            prompt = "Choose the idiomatic C1 academic collocation.",
            contextSentence = "The committee's findings ___ the long-standing assumption that remote work erodes mentorship.",
            options = listOf(
                "refute",
                "disagree",
                "collapse",
                "decline"
            ),
            correctIndex = 0,
            explanation = "'Refute an assumption' is a formal academic collocation meaning to disprove with evidence."
        ),
        PlacementQuestion(
            id = "pq_10",
            targetLevel = CefrLevel.C2,
            prompt = "Select the nuanced literary inversion.",
            contextSentence = "Scarcely ___ the keynote concluded when investors began revising their forecasts.",
            options = listOf(
                "the CEO had",
                "had the CEO",
                "did the CEO",
                "was the CEO"
            ),
            correctIndex = 1,
            explanation = "Negative/restrictive adverbs like 'Scarcely' at the start of a sentence trigger subject-auxiliary inversion: 'Scarcely had the CEO concluded...'."
        )
    )
}
