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

object SeedIntermediateUnits {
    val units: List<UnitSeed> = listOf(
        // B1 Unit 1
        UnitSeed(
            unitId = "b1_u1",
            cefrLevel = CefrLevel.B1,
            orderIndex = 1,
            title = "Travel Storytelling & Past Experiences",
            subtitle = "Blend present perfect with past simple to share memorable journeys.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("Have you ever traveled solo?", "/hæv juː ˈev.ər ˈtræv.əld ˈsoʊ.loʊ/", "Bạn đã bao giờ đi du lịch một mình chưa?"),
                GuidebookPhrase("Our spontaneous detour paid off.", "/ˈaʊ.ər spɑːnˈteɪ.ni.əs ˈdiː.tʊr peɪd ɔːf/", "Chuyến rẽ ngang ngẫu hứng của chúng tôi thật xứng đáng."),
                GuidebookPhrase("The hospitality was unforgettable.", "/ðə ˌhɑː.spɪˈtæl.ə.ti wʌz ˌʌn.fərˈɡet.ə.bəl/", "Lòng hiếu khách thật khó quên.")
            ),
            vocabWords = listOf(
                VocabSeed("b1_u1_v1", "itinerary", "/aɪˈtɪn.ə.rer.i/", "noun", "A planned route or detailed list of places to visit on a trip.", "lịch trình chuyến đi", "We adjusted our itinerary when the coastal ferry was delayed."),
                VocabSeed("b1_u1_v2", "scenic", "/ˈsiː.nɪk/", "adjective", "Having beautiful natural views of mountains, coasts, or valleys.", "phong cảnh đẹp", "The scenic railway wound past emerald lakes and pine forests."),
                VocabSeed("b1_u1_v3", "spontaneous", "/spɑːnˈteɪ.ni.əs/", "adjective", "Done naturally on impulse without advance planning.", "ngẫu hứng", "Our spontaneous detour led us to a quiet mountain village."),
                VocabSeed("b1_u1_v4", "immerse", "/ɪˈmɜːrs/", "verb", "To involve yourself deeply in an activity or local culture.", "đắm mình vào", "Staying with a host family helped her immerse herself in the language."),
                VocabSeed("b1_u1_v5", "hospitality", "/ˌhɑː.spɪˈtæl.ə.ti/", "noun", "Friendly and generous treatment of guests or strangers.", "lòng hiếu khách", "We will never forget the warm hospitality of our hosts.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "b1_u1_grammar",
                title = "Present Perfect vs. Past Simple",
                ruleTitle = "Life Experience vs. Specific Past Time",
                explanation = "Use Present Perfect (have/has + past participle) for general life experiences without a specific date. Switch to Past Simple once you mention when it happened.",
                formulaExample = "Have you ever visited Iceland? • Yes, I went there in August.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "b1_u1_g1",
                        prompt = "Choose the correct tense for an unspecified life experience.",
                        sentenceBeforeBlank = "I ",
                        sentenceAfterBlank = " never traveled alone across another continent.",
                        options = listOf("have", "did", "was"),
                        correctOptionIndex = 0,
                        explanation = "Use 'have + never + past participle' for experiences up to now."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "b1_u1_g2",
                        prompt = "Order the story detail with a specific time marker.",
                        shuffledTokens = listOf("arrived", "at", "We", "midnight", "heavy", "rain.", "in"),
                        correctTokens = listOf("We", "arrived", "at", "midnight", "in", "heavy", "rain."),
                        explanation = "Time ('at midnight') comes before manner/condition ('in heavy rain')."
                    ),
                    GrammarExercise.FillInTheBlank(
                        id = "b1_u1_g3",
                        prompt = "Switch accurately to a specific past detail.",
                        sentenceBeforeBlank = "Yes, I have tried kayaking—in fact, I ",
                        sentenceAfterBlank = " down the fjord last summer.",
                        options = listOf("have paddled", "paddled", "paddle"),
                        correctOptionIndex = 1,
                        explanation = "'Last summer' anchors the event in finished past time, requiring Past Simple ('paddled')."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "b1_u1_listening",
                title = "An Unexpected Detour in Patagonia",
                speakerContext = "Elena reflects on a memorable hiking trip.",
                audioTranscript = "I have hiked in several national parks, but my trip to Patagonia two years ago still stands out. When snow closed the high pass, we changed our itinerary and followed a scenic valley trail instead. The detour turned out to be the highlight because a local family invited us in for hot soup.",
                questions = listOf(
                    ListeningQuestion("b1_u1_l1", "Why did Elena's group change their itinerary?", listOf("They missed their bus", "Snow closed the high pass", "The trail was too crowded", "They lost their map"), 1, "She explains that snow closed the high pass, prompting a valley detour."),
                    ListeningQuestion("b1_u1_l2", "What made the detour the highlight of the trip?", listOf("They spotted rare birds", "The weather turned sunny", "A local family invited them in for hot soup", "They finished two days early"), 2, "Warm hospitality from a local family made the change memorable.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "b1_u1_speaking",
                title = "Narrating a Travel Highlight",
                tip = "Stress key descriptive adjectives like 'scenic' and 'spontaneous'.",
                prompts = listOf(
                    SpeakingPrompt("b1_u1_s1", "Sharing an experience", "Our spontaneous detour led us along a scenic mountain road.", "/ˈaʊ.ər spɑːnˈteɪ.ni.əs ˈdiː.tʊr led ʌs əˈlɔːŋ ə ˈsiː.nɪk ˈmaʊn.tən roʊd/"),
                    SpeakingPrompt("b1_u1_s2", "Reflecting on culture", "I have always loved immersing myself in local food markets.", "/aɪ hæv ˈɔːl.weɪz lʌvd ɪˈmɜːr.sɪŋ maɪˈself ɪn ˈloʊ.kəl fuːd ˈmɑːr.kɪts/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "b1_u1_story",
                title = "The Missed Coastal Ferry",
                cefrLevel = CefrLevel.B1,
                setting = "Two friends recount a spontaneous detour in northern Vietnam.",
                lines = listOf(
                    StoryDialogueLine("Sam", "Have you ever missed the last ferry on an island trip?"),
                    StoryDialogueLine("Mai", "Yes! Last October, we arrived ten minutes late and had to rewrite our whole itinerary."),
                    StoryDialogueLine("Sam", "Oh no! What did you end up doing?"),
                    StoryDialogueLine("Mai", "We rented bicycles along a scenic coastal road and immersed ourselves in a night market.")
                ),
                questions = listOf(
                    ListeningQuestion("b1_u1_st1", "When did Mai miss the ferry?", listOf("Yesterday", "Last October", "Two years ago"), 1, "Mai specifically says 'Last October' with Past Simple."),
                    ListeningQuestion("b1_u1_st2", "How did they turn the setback into a win?", listOf("They slept at the port", "They rented bicycles along a scenic road", "They flew home early"), 1, "They rented bicycles and explored a night market.")
                )
            )
        ),

        // B1 Unit 2
        UnitSeed(
            unitId = "b1_u2",
            cefrLevel = CefrLevel.B1,
            orderIndex = 2,
            title = "Workplace Collaboration & Opinions",
            subtitle = "Share constructive ideas, negotiate timelines, and propose solutions.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("Does this timeline seem feasible?", "/dʌz ðɪs ˈtaɪm.laɪn siːm ˈfiː.zə.bəl/", "Lịch trình này có khả thi không?"),
                GuidebookPhrase("Let's streamline the handoff.", "/lets ˈstriːm.laɪn ðə ˈhænd.ɔːf/", "Hãy tinh gọn quy trình bàn giao."),
                GuidebookPhrase("We reached a clear consensus.", "/wiː riːtʃt ə klɪr kənˈsen.səs/", "Chúng ta đã đạt được sự đồng thuận rõ ràng.")
            ),
            vocabWords = listOf(
                VocabSeed("b1_u2_v1", "consensus", "/kənˈsen.səs/", "noun", "General agreement reached by all members of a group.", "sự đồng thuận", "After an hour of discussion, the team reached a consensus."),
                VocabSeed("b1_u2_v2", "delegate", "/ˈdel.ə.ɡeɪt/", "verb", "To give a task or responsibility to another team member.", "ủy quyền", "Good managers delegate routine tasks so they can focus on strategy."),
                VocabSeed("b1_u2_v3", "feasible", "/ˈfiː.zə.bəl/", "adjective", "Possible and practical to achieve smoothly.", "khả thi", "Launching the beta by Friday is feasible if we trim scope."),
                VocabSeed("b1_u2_v4", "streamline", "/ˈstriːm.laɪn/", "verb", "To make a system or process simpler and more efficient.", "tinh gọn", "Automating weekly reports helped streamline our workflow."),
                VocabSeed("b1_u2_v5", "feedback", "/ˈfiːd.bæk/", "noun", "Helpful comments about how well something works or can improve.", "phản hồi", "Thank you for the thoughtful feedback on my prototype.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "b1_u2_grammar",
                title = "Second Conditional & Soft Modals",
                ruleTitle = "Hypothetical Proposals at Work",
                explanation = "Use 'If + past simple, ... would/could + base verb' to pitch realistic improvements diplomatically without sounding pushy.",
                formulaExample = "If we streamlined onboarding, new hires could ramp up faster.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "b1_u2_g1",
                        prompt = "Complete the diplomatic team suggestion.",
                        sentenceBeforeBlank = "If we ",
                        sentenceAfterBlank = " the design review to Tuesday, everyone would have time to prepare.",
                        options = listOf("move", "moved", "will move"),
                        correctOptionIndex = 1,
                        explanation = "Second conditional 'if' clauses use Past Simple ('moved') to frame a hypothetical plan."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "b1_u2_g2",
                        prompt = "Form a constructive meeting question.",
                        shuffledTokens = listOf("think", "feasible?", "Do", "timeline", "this", "is", "you"),
                        correctTokens = listOf("Do", "you", "think", "this", "timeline", "is", "feasible?"),
                        explanation = "Indirect opinion questions follow: 'Do you think + subject + verb...?'"
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "b1_u2_listening",
                title = "Sprint Planning Check-In",
                speakerContext = "A product lead aligns two teammates on Friday's release.",
                audioTranscript = "Thanks for joining early. Right now our test suite takes forty minutes, which slows everyone down. If we split the checks into parallel jobs, we could streamline releases and still meet Friday's deadline. Does that sound feasible to both of you?",
                questions = listOf(
                    ListeningQuestion("b1_u2_l1", "What bottleneck does the product lead identify?", listOf("Missing design assets", "A 40-minute test suite slowing releases", "Too many customer emails", "Server downtime"), 1, "The speaker notes the test suite takes forty minutes and slows everyone down."),
                    ListeningQuestion("b1_u2_l2", "What solution is proposed?", listOf("Delaying the launch by two weeks", "Splitting checks into parallel jobs", "Removing automated tests", "Hiring an external agency"), 1, "They suggest splitting checks into parallel jobs to streamline releases.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "b1_u2_speaking",
                title = "Pitching a Team Improvement",
                tip = "Keep 'feasible' crisp: /ˈfiː.zə.bəl/ with primary stress on 'fee'.",
                prompts = listOf(
                    SpeakingPrompt("b1_u2_s1", "Diplomatic proposal", "If we delegate the research, finishing by Friday becomes feasible.", "/ɪf wiː ˈdel.ə.ɡeɪt ðə rɪˈsɜːrtʃ ˈfɪn.ɪ.ʃɪŋ baɪ ˈfraɪ.deɪ bɪˈkʌmz ˈfiː.zə.bəl/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "b1_u2_story",
                title = "Friday Release Standup",
                cefrLevel = CefrLevel.B1,
                setting = "Kiet and Sara resolve a release bottleneck.",
                lines = listOf(
                    StoryDialogueLine("Sara", "Kiet, our QA checklist is taking too long before Friday's release."),
                    StoryDialogueLine("Kiet", "If we delegated UI checks to two squads, we could streamline the whole review."),
                    StoryDialogueLine("Sara", "That sounds feasible! Do we have consensus from engineering?"),
                    StoryDialogueLine("Kiet", "Yes—they already sent positive feedback in the channel.")
                ),
                questions = listOf(
                    ListeningQuestion("b1_u2_st1", "What did Kiet propose?", listOf("Canceling QA", "Delegating UI checks to two squads", "Moving the launch to Monday"), 1, "He suggested delegating UI checks to streamline review."),
                    ListeningQuestion("b1_u2_st2", "How did engineering react?", listOf("They objected", "They sent positive feedback", "They didn't reply"), 1, "Kiet reports engineering already sent positive feedback.")
                )
            )
        ),

        // B2 Unit 1
        UnitSeed(
            unitId = "b2_u1",
            cefrLevel = CefrLevel.B2,
            orderIndex = 1,
            title = "Media Literacy & Persuasive Debate",
            subtitle = "Evaluate claims, contrast viewpoints, and cite evidence persuasively.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("Primary data corroborates the claim.", "/ˈpraɪ.mer.i ˈdeɪ.tə kəˈrɑː.bə.reɪts ðə kleɪm/", "Dữ liệu gốc xác thực nhận định này."),
                GuidebookPhrase("Despite the headline, nuance matters.", "/dɪˈspaɪt ðə ˈhed.laɪn ˈnuː.ɑːns ˈmæt.ərz/", "Dù tiêu đề gây chú ý, sắc thái vẫn quan trọng."),
                GuidebookPhrase("That theory sounds plausible.", "/ðæt ˈθɪr.i saʊndz ˈplɔː.zə.bəl/", "Giả thuyết đó nghe có vẻ hợp lý.")
            ),
            vocabWords = listOf(
                VocabSeed("b2_u1_v1", "corroborate", "/kəˈrɑː.bə.reɪt/", "verb", "To confirm or give support to a claim with independent evidence.", "xác thực", "Two independent studies corroborate the report's conclusions."),
                VocabSeed("b2_u1_v2", "nuance", "/ˈnuː.ɑːns/", "noun", "A subtle difference in meaning, tone, or expression.", "sắc thái", "Short headlines often erase the nuance of complex policy debates."),
                VocabSeed("b2_u1_v3", "plausible", "/ˈplɔː.zə.bəl/", "adjective", "Seeming reasonable, credible, or likely to be true.", "hợp lý", "Her explanation sounded plausible, yet the data showed otherwise."),
                VocabSeed("b2_u1_v4", "bias", "/ˈbaɪ.əs/", "noun", "An unfair preference for or against a person, group, or idea.", "thiên kiến", "Checking primary sources helps readers detect editorial bias.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "b2_u1_grammar",
                title = "Concessive Clauses & Contrast",
                ruleTitle = "'Despite' vs. 'Although' vs. 'Whereas'",
                explanation = "Use 'Despite / In spite of' before noun phrases or '-ing' forms. Use 'Although / Even though' before full subject-verb clauses.",
                formulaExample = "Despite the tight budget, the documentary won acclaim.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "b2_u1_g1",
                        prompt = "Select the grammatically accurate contrast connector.",
                        sentenceBeforeBlank = "",
                        sentenceAfterBlank = " the article cited three polls, it omitted the margin of error.",
                        options = listOf("Despite", "Although", "However"),
                        correctOptionIndex = 1,
                        explanation = "'Although' introduces a full subject-verb clause ('the article cited...')."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "b2_u1_g2",
                        prompt = "Assemble a balanced argument.",
                        shuffledTokens = listOf("plausible,", "it", "evidence.", "lacks", "While", "sounds", "the", "theory"),
                        correctTokens = listOf("While", "the", "theory", "sounds", "plausible,", "it", "lacks", "evidence."),
                        explanation = "'While + concession clause, main contrasting clause' is ideal for B2 debate."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "b2_u1_listening",
                title = "Podcast: Evaluating Viral Statistics",
                speakerContext = "A journalist explains how to verify viral charts.",
                audioTranscript = "When a dramatic statistic goes viral, pause before sharing it. Even though a chart may look polished, it can still distort reality by cropping the vertical axis. Always ask whether primary research corroborates the headline.",
                questions = listOf(
                    ListeningQuestion("b2_u1_l1", "How can a polished chart mislead readers according to the speaker?", listOf("By using bright colors", "By cropping the vertical axis", "By citing too many footnotes", "By translating into other languages"), 1, "The speaker warns that cropping the vertical axis can distort reality.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "b2_u1_speaking",
                title = "Challenging a Claim Diplomatically",
                tip = "Emphasize 'corroborate' clearly across its four syllables: cor-ROB-o-rate.",
                prompts = listOf(
                    SpeakingPrompt("b2_u1_s1", "Critical evaluation", "That argument sounds plausible, yet primary data does not corroborate it.", "/ðæt ˈɑːrɡ.jə.mənt saʊndz ˈplɔː.zə.bəl jet ˈpraɪ.mer.i ˈdeɪ.tə dʌz nɑːt kəˈrɑː.bə.reɪt ɪt/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "b2_u1_story",
                title = "Fact-Checking the Viral Chart",
                cefrLevel = CefrLevel.B2,
                setting = "Two editors review a trending infographic before publishing.",
                lines = listOf(
                    StoryDialogueLine("An", "Despite its sleek design, this viral chart crops the y-axis at ninety percent."),
                    StoryDialogueLine("Leo", "Good catch. Although the conclusion sounds plausible, no lab report corroborates it."),
                    StoryDialogueLine("An", "Exactly—we must preserve nuance and avoid amplifying unverified bias.")
                ),
                questions = listOf(
                    ListeningQuestion("b2_u1_st1", "What visual trick did the viral chart use?", listOf("Cropping the y-axis", "Hiding the title", "Using blurry text"), 0, "An noticed the chart cropped the y-axis at ninety percent."),
                    ListeningQuestion("b2_u1_st2", "Why did they hold off on publishing?", listOf("No lab report corroborates the claim", "The server crashed", "They ran out of time"), 0, "Leo points out no lab report corroborates it.")
                )
            )
        )
    )
}
