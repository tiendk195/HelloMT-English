package com.example.data.local.seed

import com.example.domain.model.CefrLevel
import com.example.domain.model.GrammarExercise
import com.example.domain.model.GrammarLessonContent
import com.example.domain.model.GuidebookPhrase
import com.example.domain.model.ListeningLessonContent
import com.example.domain.model.ListeningQuestion
import com.example.domain.model.MiniStoryContent
import com.example.domain.model.SpeakingLessonContent
import com.example.domain.model.SpeakingPrompt
import com.example.domain.model.StoryDialogueLine
import com.example.domain.model.UnitSeed
import com.example.domain.model.VocabSeed

object SeedAdvancedUnits {
    val units: List<UnitSeed> = listOf(
        // C1 Unit 1
        UnitSeed(
            unitId = "c1_u1",
            cefrLevel = CefrLevel.C1,
            orderIndex = 1,
            title = "Nuanced Rhetoric & Academic Discourse",
            subtitle = "Master inversion, hedging language, and high-register precision.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("Seldom have we observed such clarity.", "/ˈsel.dəm hæv wiː əbˈzɜːrvd sʌtʃ ˈkler.ə.ti/", "Hiếm khi chúng tôi quan sát thấy sự rõ ràng như vậy."),
                GuidebookPhrase("Longitudinal trials substantiate the claim.", "/ˌlɑːn.dʒəˈtuː.dən.əl traɪəlz səbˈstæn.ʃi.eɪt ðə kleɪm/", "Các thử nghiệm dài hạn chứng minh nhận định này."),
                GuidebookPhrase("Canopies mitigate summer heat.", "/ˈkæn.ə.piz ˈmɪt.ə.ɡeɪt ˈsʌm.ər hiːt/", "Tán cây giúp giảm bớt cái nóng mùa hè.")
            ),
            vocabWords = listOf(
                VocabSeed("c1_u1_v1", "ubiquitous", "/juːˈbɪk.wɪ.təs/", "adjective", "Present, appearing, or found seemingly everywhere at once.", "phổ biến khắp nơi", "Algorithmic curation has become ubiquitous across modern media."),
                VocabSeed("c1_u1_v2", "substantiate", "/səbˈstæn.ʃi.eɪt/", "verb", "To provide solid evidence proving the truth of a claim.", "chứng minh", "Longitudinal trials are needed to substantiate the early hypothesis."),
                VocabSeed("c1_u1_v3", "ramification", "/ˌræm.ə.fɪˈkeɪ.ʃən/", "noun", "A complex or unwelcome consequence of an action or decision.", "hệ lụy", "Policymakers underestimated the legal ramifications of the statute."),
                VocabSeed("c1_u1_v4", "mitigate", "/ˈmɪt.ə.ɡeɪt/", "verb", "To make something harmful, unpleasant, or severe less intense.", "giảm nhẹ", "Urban tree canopies significantly mitigate summer heat islands."),
                VocabSeed("c1_u1_v5", "ambiguous", "/æmˈbɪɡ.ju.əs/", "adjective", "Open to more than one interpretation; unclear or inexact.", "mơ hồ", "Ambiguous contract clauses often trigger costly disputes.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "c1_u1_grammar",
                title = "Negative Inversion & Cleft Emphasis",
                ruleTitle = "Fronted Negative Adverbials",
                explanation = "When placing 'Not only', 'Rarely', or 'Seldom' at the start of a formal sentence, invert the auxiliary and subject just like a question.",
                formulaExample = "Not only did the study reveal new patterns, but it also reshaped policy.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "c1_u1_g1",
                        prompt = "Complete the inverted formal statement.",
                        sentenceBeforeBlank = "Seldom ",
                        sentenceAfterBlank = " such a clear consensus among rival economists.",
                        options = listOf("we have observed", "have we observed", "we observed"),
                        correctOptionIndex = 1,
                        explanation = "'Seldom' at the beginning requires subject-auxiliary inversion: 'have we observed'."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "c1_u1_g2",
                        prompt = "Construct a cleft sentence for rhetorical emphasis.",
                        shuffledTokens = listOf("that", "is", "It", "drives", "curiosity", "discovery.", "sustained"),
                        correctTokens = listOf("It", "is", "sustained", "curiosity", "that", "drives", "discovery."),
                        explanation = "It-clefts ('It is X that...') highlight the focal element of an academic claim."
                    ),
                    GrammarExercise.FillInTheBlank(
                        id = "c1_u1_g3",
                        prompt = "Choose the formal academic hedging expression.",
                        sentenceBeforeBlank = "The findings ",
                        sentenceAfterBlank = " suggest a correlation rather than direct causation.",
                        options = listOf("would appear to", "are totally", "must obviously"),
                        correctOptionIndex = 0,
                        explanation = "'Would appear to' exemplifies cautious, evidence-bound C1 academic hedging."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "c1_u1_listening",
                title = "Symposium Keynote: Urban Microclimates",
                speakerContext = "An environmental researcher addresses city planners.",
                audioTranscript = "Not only have concrete skylines reshaped urban aesthetics, they have also amplified nocturnal heat retention. However, preliminary trials indicate that reflective pavements, paired with native shade corridors, can substantially mitigate peak afternoon temperatures without straining water reserves.",
                questions = listOf(
                    ListeningQuestion("c1_u1_l1", "What unintended ramification of concrete skylines does the speaker cite?", listOf("Higher transit noise", "Amplified nocturnal heat retention", "Reduced daylight in subways", "Increased wind erosion"), 1, "The speaker states that concrete skylines have 'amplified nocturnal heat retention'."),
                    ListeningQuestion("c1_u1_l2", "What advantage do reflective pavements and native shade offer?", listOf("They lower afternoon temperatures without straining water reserves", "They eliminate the need for public transit", "They generate solar electricity", "They cost nothing to maintain"), 0, "They mitigate peak afternoon heat without straining water reserves.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "c1_u1_speaking",
                title = "Delivering Academic Precision",
                tip = "Articulate 'ubiquitous' as /juːˈbɪk.wɪ.təs/—do not drop the 'kw' cluster.",
                prompts = listOf(
                    SpeakingPrompt("c1_u1_s1", "Formal synthesis", "To substantiate this hypothesis, we must examine its long-term ramifications.", "/tuː səbˈstæn.ʃi.eɪt ðɪs haɪˈpɑː.θə.sɪs wiː mʌst ɪɡˈzæm.ɪn ɪts ˈlɔːŋ.tɜːrm ˌræm.ə.fɪˈkeɪ.ʃənz/"),
                    SpeakingPrompt("c1_u1_s2", "Inverted emphasis", "Rarely do ubiquitous technologies arrive without subtle social tradeoffs.", "/ˈrer.li duː juːˈbɪk.wɪ.təs tekˈnɑː.lə.dʒiz əˈraɪv wɪˈðaʊt ˈsʌt.əl ˈsoʊ.ʃəl ˈtreɪd.ɔːfs/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "c1_u1_story",
                title = "Peer Review Panel",
                cefrLevel = CefrLevel.C1,
                setting = "Two fellows examine an urban cooling policy paper.",
                lines = listOf(
                    StoryDialogueLine("Dr. Lin", "Rarely have I seen a municipal trial mitigate peak temperatures so decisively."),
                    StoryDialogueLine("Dr. Patel", "Agreed, yet the funding clause remains ambiguous and could carry legal ramifications."),
                    StoryDialogueLine("Dr. Lin", "True—let's ask the authors to substantiate their five-year maintenance budget.")
                ),
                questions = listOf(
                    ListeningQuestion("c1_u1_st1", "What weakness does Dr. Patel identify?", listOf("The temperatures were mismeasured", "The funding clause is ambiguous", "The trial lasted too long"), 1, "Dr. Patel warns the funding clause remains ambiguous with legal ramifications.")
                )
            )
        ),

        // C1 Unit 2
        UnitSeed(
            unitId = "c1_u2",
            cefrLevel = CefrLevel.C1,
            orderIndex = 2,
            title = "Global Economics & Diplomatic Negotiation",
            subtitle = "Navigate high-stakes tradeoffs, soften disagreement, and frame concessions.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("To break this impasse...", "/tuː breɪk ðɪs ˈɪm.pæs/", "Để phá vỡ thế bế tắc này..."),
                GuidebookPhrase("A commercially viable alternative.", "/ə kəˈmɜːr.ʃəl.i ˈvaɪ.ə.bəl ɔːlˈtɜːr.nə.tɪv/", "Một lựa chọn khả thi về mặt thương mại."),
                GuidebookPhrase("Pressured by volatile markets...", "/ˈpreʃ.ərd baɪ ˈvɑː.lə.təl ˈmɑːr.kɪts/", "Chịu áp lực từ thị trường biến động...")
            ),
            vocabWords = listOf(
                VocabSeed("c1_u2_v1", "concession", "/kənˈseʃ.ən/", "noun", "Something yielded or granted during negotiation to reach an accord.", "nhượng bộ", "Both ministries made strategic concessions to finalize the trade pact."),
                VocabSeed("c1_u2_v2", "leverage", "/ˈlev.ər.ɪdʒ/", "noun", "Strategic advantage or power used to influence an outcome.", "đòn bẩy", "Diversifying suppliers gave the firm greater leverage in pricing talks."),
                VocabSeed("c1_u2_v3", "volatile", "/ˈvɑː.lə.təl/", "adjective", "Liable to change rapidly and unpredictably, especially for the worse.", "biến động", "Hedging currency exposure protects margins in volatile markets."),
                VocabSeed("c1_u2_v4", "viable", "/ˈvaɪ.ə.bəl/", "adjective", "Capable of working successfully over the long run.", "khả thi lâu dài", "Clean hydrogen is becoming a commercially viable shipping fuel."),
                VocabSeed("c1_u2_v5", "impasse", "/ˈɪm.pæs/", "noun", "A deadlock situation in which no progress seems possible.", "bế tắc", "An independent mediator helped the parties break the impasse.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "c1_u2_grammar",
                title = "Participle Clauses & Diplomatic Conditionals",
                ruleTitle = "Concise Framing with Participles",
                explanation = "Use past or present participle clauses at the start of a sentence to condense cause, condition, or timing in executive briefs.",
                formulaExample = "Given the volatile outlook, we recommend phased capital allocation.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "c1_u2_g1",
                        prompt = "Select the most concise participle opener.",
                        sentenceBeforeBlank = "",
                        sentenceAfterBlank = " by supply constraints, manufacturers pivoted to regional sourcing.",
                        options = listOf("Pressuring", "Pressured", "Having pressure"),
                        correctOptionIndex = 1,
                        explanation = "The passive past participle 'Pressured' modifies 'manufacturers' cleanly."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "c1_u2_g2",
                        prompt = "Frame a formal negotiation offer.",
                        shuffledTokens = listOf("were", "to", "concede", "tariffs,", "reciprocal", "we", "would", "access.", "grant", "they", "If"),
                        correctTokens = listOf("If", "they", "were", "to", "concede", "tariffs,", "we", "would", "grant", "reciprocal", "access."),
                        explanation = "'If + subject + were to + verb' expresses a formal, tentative diplomatic condition."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "c1_u2_listening",
                title = "Bilateral Trade Roundtable",
                speakerContext = "A senior negotiator breaks a deadlock during closing talks.",
                audioTranscript = "To break this impasse without eroding either side's leverage, we propose a staggered transition. Were your delegation to endorse joint customs verification, we would accelerate tariff relief across green manufacturing components within two quarters.",
                questions = listOf(
                    ListeningQuestion("c1_u2_l1", "What mechanism does the negotiator propose to resolve the impasse?", listOf("Canceling the agreement", "A staggered transition linking verification to tariff relief", "Immediate elimination of all customs checks", "Arbitration in five years"), 1, "They propose a staggered transition pairing joint customs verification with accelerated tariff relief.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "c1_u2_speaking",
                title = "Executive Negotiation Framing",
                tip = "Note 'impasse': keep the final vowel crisp (/ˈɪm.pæs/).",
                prompts = listOf(
                    SpeakingPrompt("c1_u2_s1", "Breaking a deadlock", "With balanced concessions on both sides, a viable accord remains within reach.", "/wɪð ˈbæl.ənst kənˈseʃ.ənz ɑːn boʊθ saɪdz ə ˈvaɪ.ə.bəl əˈkɔːrd rɪˈmeɪnz wɪˈðɪn riːtʃ/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "c1_u2_story",
                title = "Closing the Green Accord",
                cefrLevel = CefrLevel.C1,
                setting = "Delegates finalize terms after midnight.",
                lines = listOf(
                    StoryDialogueLine("Envoy A", "Faced with volatile shipping rates, neither coalition can afford another impasse."),
                    StoryDialogueLine("Envoy B", "Agreed. Were you to offer a modest concession on port fees, our clean-energy corridor would remain viable.")
                ),
                questions = listOf(
                    ListeningQuestion("c1_u2_st1", "What concession is requested to keep the corridor viable?", listOf("Port fees", "Visa rules", "Airspace"), 0, "Envoy B asks for a modest concession on port fees.")
                )
            )
        ),

        // C2 Unit 1
        UnitSeed(
            unitId = "c2_u1",
            cefrLevel = CefrLevel.C2,
            orderIndex = 1,
            title = "Literary Idioms & Executive Precision",
            subtitle = "Wield near-native nuance, understatement, and rhetorical cadence.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("No sooner had it aired than critics praised it.", "/noʊ ˈsuː.nər hæd ɪt erd ðæn ˈkrɪt.ɪks preɪzd ɪt/", "Ngay khi phát sóng, giới phê bình đã ca ngợi nó."),
                GuidebookPhrase("A watershed moment for privacy.", "/ə ˈwɔː.tər.ʃed ˈmoʊ.mənt fɔːr ˈpraɪ.və.si/", "Một bước ngoặt cho quyền riêng tư."),
                GuidebookPhrase("A cogent, unflinching critique.", "/ə ˈkoʊ.dʒənt ʌnˈflɪn.tʃɪŋ krɪˈtiːk/", "Một bài phê bình sắc bén và thẳng thắn.")
            ),
            vocabWords = listOf(
                VocabSeed("c2_u1_v1", "ephemeral", "/ɪˈfem.ər.əl/", "adjective", "Lasting for only a brief, fleeting span of time.", "phù du ngắn ngủi", "Hype cycles are ephemeral, whereas institutional trust compounds slowly."),
                VocabSeed("c2_u1_v2", "equivocal", "/ɪˈkwɪv.ə.kəl/", "adjective", "Deliberately ambiguous or open to conflicting interpretations.", "nước đôi", "The spokesperson offered an equivocal reply that satisfied neither camp."),
                VocabSeed("c2_u1_v3", "cogent", "/ˈkoʊ.dʒənt/", "adjective", "Clear, logical, and deeply convincing.", "thuyết phục sắc bén", "She delivered a cogent critique of the fiscal model in three minutes."),
                VocabSeed("c2_u1_v4", "watershed", "/ˈwɔː.tər.ʃed/", "noun", "A critical turning point marking a decisive change in direction.", "bước ngoặt", "The ruling proved a watershed moment for digital privacy law.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "c2_u1_grammar",
                title = "Subjunctive Mandates & Literary Inversion",
                ruleTitle = "Scarcely / No Sooner & Mandative Subjunctive",
                explanation = "Pair 'Scarcely ... when' and 'No sooner ... than' with past-perfect inversion for dramatic immediacy. Use the bare infinitive after verbs of formal recommendation.",
                formulaExample = "No sooner had the bell rung than trading volume surged.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "c2_u1_g1",
                        prompt = "Complete the correlative literary inversion.",
                        sentenceBeforeBlank = "No sooner had the treatise appeared in print ",
                        sentenceAfterBlank = " critics hailed it as a watershed work.",
                        options = listOf("when", "than", "that"),
                        correctOptionIndex = 1,
                        explanation = "'No sooner ... than' is the exact idiomatic pair; 'Scarcely/Hardly' pairs with 'when'."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "c2_u1_g2",
                        prompt = "Form a C2 mandative subjunctive clause.",
                        shuffledTokens = listOf("be", "that", "The", "board", "insisted", "published.", "the", "audit"),
                        correctTokens = listOf("The", "board", "insisted", "that", "the", "audit", "be", "published."),
                        explanation = "After 'insisted that', formal English uses the bare subjunctive 'be'."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "c2_u1_listening",
                title = "Editorial Commentary: Ephemeral Trends",
                speakerContext = "An essayist contrasts fleeting market hype with durable craft.",
                audioTranscript = "No sooner had commentators declared print journalism obsolete than independent long-form essays quietly regained an ardent readership. What endures is seldom the loudest voice, but the most cogent one.",
                questions = listOf(
                    ListeningQuestion("c2_u1_l1", "What irony does the essayist highlight?", listOf("Long-form essays revived right after print was declared obsolete", "Commentators stopped reading newspapers altogether", "Short posts replaced every book publisher", "Loud headlines always produce the best journalism"), 0, "Independent long-form essays gained an ardent readership immediately after pundits wrote print off.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "c2_u1_speaking",
                title = "C2 Rhetorical Cadence",
                tip = "Let 'cogent' (/ˈkoʊ.dʒənt/) land firmly before pausing slightly.",
                prompts = listOf(
                    SpeakingPrompt("c2_u1_s1", "Precision critique", "What endures beyond ephemeral hype is a cogent, unflinching argument.", "/wʌt ɪnˈdʊrz biˈjɑːnd ɪˈfem.ər.əl haɪp ɪz ə ˈkoʊ.dʒənt ʌnˈflɪn.tʃɪŋ ˈɑːrɡ.jə.mənt/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "c2_u1_story",
                title = "The Watershed Essay",
                cefrLevel = CefrLevel.C2,
                setting = "Two senior columnists discuss an influential review.",
                lines = listOf(
                    StoryDialogueLine("Clara", "No sooner had her essay dropped than every boardroom quoted its cogent thesis."),
                    StoryDialogueLine("Julian", "Indeed—she refused to give an equivocal verdict on ephemeral tech bubbles.")
                ),
                questions = listOf(
                    ListeningQuestion("c2_u1_st1", "What set the essay apart according to Julian?", listOf("Its length", "Its refusal to be equivocal", "Its humor"), 1, "Julian praises her refusal to offer an equivocal verdict.")
                )
            )
        )
    )
}
