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

object SeedBeginnerUnits {
    val units: List<UnitSeed> = listOf(
        // A1 Unit 1
        UnitSeed(
            unitId = "a1_u1",
            cefrLevel = CefrLevel.A1,
            orderIndex = 1,
            title = "Everyday Greetings & Introductions",
            subtitle = "Introduce yourself, greet new people, and use 'to be' naturally.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("Pleased to meet you.", "/pliːzd tuː miːt juː/", "Rất vui được gặp bạn."),
                GuidebookPhrase("Where is your hometown?", "/wer ɪz jʊr ˈhoʊm.taʊn/", "Quê hương của bạn ở đâu?"),
                GuidebookPhrase("She is my colleague.", "/ʃiː ɪz maɪ ˈkɑː.liːɡ/", "Cô ấy là đồng nghiệp của tôi.")
            ),
            vocabWords = listOf(
                VocabSeed("a1_u1_v1", "greet", "/ɡriːt/", "verb", "To say hello or welcome someone warmly.", "chào hỏi", "I always greet my neighbors with a smile."),
                VocabSeed("a1_u1_v2", "colleague", "/ˈkɑː.liːɡ/", "noun", "A person you work with in the same team or company.", "đồng nghiệp", "Sofia is my colleague in the design studio."),
                VocabSeed("a1_u1_v3", "pleased", "/pliːzd/", "adjective", "Happy or glad about meeting someone or hearing good news.", "vui lòng", "I am very pleased to meet you today."),
                VocabSeed("a1_u1_v4", "hometown", "/ˈhoʊm.taʊn/", "noun", "The city or town where you grew up.", "quê hương", "My hometown is famous for its coastal markets."),
                VocabSeed("a1_u1_v5", "polite", "/pəˈlaɪt/", "adjective", "Showing good manners and respect to others.", "lịch sự", "Saying 'excuse me' is a polite way to get attention.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "a1_u1_grammar",
                title = "Present Simple of 'To Be'",
                ruleTitle = "Am / Is / Are with Subject Pronouns",
                explanation = "In English, 'to be' changes depending on the subject: use 'am' with I, 'is' with he/she/it, and 'are' with you/we/they.",
                formulaExample = "I am from Seoul. • She is an architect. • They are my friends.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "a1_u1_g1",
                        prompt = "Complete the introduction.",
                        sentenceBeforeBlank = "My colleagues and I ",
                        sentenceAfterBlank = " excited about the workshop.",
                        options = listOf("am", "is", "are"),
                        correctOptionIndex = 2,
                        explanation = "'My colleagues and I' equals 'we', so use 'are'."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "a1_u1_g2",
                        prompt = "Arrange the words into a clear greeting.",
                        shuffledTokens = listOf("am", "from", "I", "Lisbon."),
                        correctTokens = listOf("I", "am", "from", "Lisbon."),
                        explanation = "Standard English order is Subject ('I') + Verb ('am') + Complement ('from Lisbon.')."
                    ),
                    GrammarExercise.FillInTheBlank(
                        id = "a1_u1_g3",
                        prompt = "Choose the correct question form.",
                        sentenceBeforeBlank = "Where ",
                        sentenceAfterBlank = " your brother right now?",
                        options = listOf("am", "is", "are"),
                        correctOptionIndex = 1,
                        explanation = "'Your brother' is singular (he), so the question uses 'is'."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "a1_u1_listening",
                title = "First Day at the Language Hub",
                speakerContext = "Maya meets Liam at an international meetup.",
                audioTranscript = "Hi there! I am Maya, and this is my first week in Chicago. My hometown is Osaka, Japan. I work as a junior illustrator, and I am really pleased to meet you. Where are you from?",
                questions = listOf(
                    ListeningQuestion("a1_u1_l1", "Where is Maya's hometown?", listOf("Chicago", "Osaka", "Seoul", "Toronto"), 1, "Maya says, 'My hometown is Osaka, Japan.'"),
                    ListeningQuestion("a1_u1_l2", "What is Maya's job?", listOf("Chef", "Teacher", "Junior illustrator", "Engineer"), 2, "She states that she works as a junior illustrator.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "a1_u1_speaking",
                title = "Confident Self-Introduction",
                tip = "Pause briefly after commas and pronounce the final 'd' in 'pleased'.",
                prompts = listOf(
                    SpeakingPrompt("a1_u1_s1", "Warm greeting", "Hello, I am pleased to meet you today.", "/həˈloʊ aɪ æm pliːzd tuː miːt juː təˈdeɪ/"),
                    SpeakingPrompt("a1_u1_s2", "Sharing your background", "My hometown is quiet, friendly, and near the sea.", "/maɪ ˈhoʊm.taʊn ɪz ˈkwaɪ.ət ˈfrend.li ænd nɪr ðə siː/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "a1_u1_story",
                title = "Coffee Before Orientation",
                cefrLevel = CefrLevel.A1,
                setting = "Two new coworkers meet in the lobby before orientation.",
                lines = listOf(
                    StoryDialogueLine("Linh", "Good morning! Are you new here too?"),
                    StoryDialogueLine("Noah", "Yes! I am Noah. Today is my first day on the product team."),
                    StoryDialogueLine("Linh", "Pleased to meet you, Noah! I am Linh, your colleague from design."),
                    StoryDialogueLine("Noah", "Nice to meet you, Linh! Where is your hometown?"),
                    StoryDialogueLine("Linh", "I am from Da Nang, right by the beach!")
                ),
                questions = listOf(
                    ListeningQuestion("a1_u1_st1", "Which team is Noah joining?", listOf("Design team", "Product team", "Finance team"), 1, "Noah says, 'Today is my first day on the product team.'"),
                    ListeningQuestion("a1_u1_st2", "Where is Linh from?", listOf("Chicago", "Da Nang", "Osaka"), 1, "Linh tells Noah she is from Da Nang.")
                )
            )
        ),

        // A1 Unit 2
        UnitSeed(
            unitId = "a1_u2",
            cefrLevel = CefrLevel.A1,
            orderIndex = 2,
            title = "Daily Routines & Café Orders",
            subtitle = "Order food politely and talk about everyday schedules.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("I would like an iced tea, please.", "/aɪ wʊd laɪk æn aɪst tiː pliːz/", "Tôi muốn gọi một ly trà đá, làm ơn."),
                GuidebookPhrase("Could I have a receipt?", "/kʊd aɪ hæv ə rɪˈsiːt/", "Tôi có thể xin hóa đơn được không?"),
                GuidebookPhrase("I commute by train.", "/aɪ kəˈmjuːt baɪ treɪn/", "Tôi đi làm bằng tàu hỏa.")
            ),
            vocabWords = listOf(
                VocabSeed("a1_u2_v1", "beverage", "/ˈbev.ər.ɪdʒ/", "noun", "Any drink such as water, tea, juice, or coffee.", "đồ uống", "Would you like a hot beverage with your pastry?"),
                VocabSeed("a1_u2_v2", "commute", "/kəˈmjuːt/", "verb", "To travel regularly between home and work or school.", "đi làm hằng ngày", "I commute by train for twenty minutes every morning."),
                VocabSeed("a1_u2_v3", "receipt", "/rɪˈsiːt/", "noun", "A paper or digital note showing what you paid for.", "hóa đơn", "Could I have a receipt for my coffee, please?"),
                VocabSeed("a1_u2_v4", "schedule", "/ˈskedʒ.uːl/", "noun", "A plan listing times for events or daily tasks.", "lịch trình", "My Tuesday schedule starts with an English class."),
                VocabSeed("a1_u2_v5", "fresh", "/freʃ/", "adjective", "Recently made, baked, or picked; not old.", "tươi mới", "This bakery always serves fresh croissants at seven.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "a1_u2_grammar",
                title = "Present Simple Habits & Polite Requests",
                ruleTitle = "Third-Person '-s' & 'Would like'",
                explanation = "Use the base verb for I/you/we/they habits, and add '-s' or '-es' for he/she/it. To order politely, use 'I would like...'.",
                formulaExample = "He walks to the café. • I would like an oat latte, please.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "a1_u2_g1",
                        prompt = "Complete the daily habit.",
                        sentenceBeforeBlank = "Every weekday, Daniel ",
                        sentenceAfterBlank = " his emails before breakfast.",
                        options = listOf("check", "checks", "checking"),
                        correctOptionIndex = 1,
                        explanation = "With 'Daniel' (he), present simple routines require 'checks'."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "a1_u2_g2",
                        prompt = "Order a drink politely at the counter.",
                        shuffledTokens = listOf("like", "green", "would", "tea,", "I", "a", "please."),
                        correctTokens = listOf("I", "would", "like", "a", "green", "tea,", "please."),
                        explanation = "'I would like + noun + please' is the clearest polite request."
                    ),
                    GrammarExercise.FillInTheBlank(
                        id = "a1_u2_g3",
                        prompt = "Make the negative habit sentence.",
                        sentenceBeforeBlank = "We ",
                        sentenceAfterBlank = " usually eat lunch at our desks.",
                        options = listOf("doesn't", "don't", "aren't"),
                        correctOptionIndex = 1,
                        explanation = "Use 'don't' (do not) + base verb with 'we'."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "a1_u2_listening",
                title = "Morning Order at Cedar Café",
                speakerContext = "A customer orders breakfast before catching the train.",
                audioTranscript = "Good morning! I would like a medium iced coffee and a fresh blueberry muffin, please. Could I also get a small cup of water? I commute at eight fifteen, so I will take everything to go.",
                questions = listOf(
                    ListeningQuestion("a1_u2_l1", "What food item does the customer order?", listOf("A cheese sandwich", "A blueberry muffin", "A chocolate croissant", "Toast and jam"), 1, "The customer asks for 'a fresh blueberry muffin'."),
                    ListeningQuestion("a1_u2_l2", "Why does the customer want the order to go?", listOf("The café has no tables", "They commute at 8:15", "They forgot their wallet", "They are meeting a friend outside"), 1, "They mention commuting at 8:15, so they take it to go.")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "a1_u2_speaking",
                title = "Ordering at a Café",
                tip = "Remember 'receipt' has a silent 'p' (/rɪˈsiːt/).",
                prompts = listOf(
                    SpeakingPrompt("a1_u2_s1", "Polite café order", "I would like a warm tea and a receipt, please.", "/aɪ wʊd laɪk ə wɔːrm tiː ænd ə rɪˈsiːt pliːz/"),
                    SpeakingPrompt("a1_u2_s2", "Describing your morning", "I wake up early and commute to work by bus.", "/aɪ weɪk ʌp ˈɜːr.li ænd kəˈmjuːt tuː wɜːrk baɪ bʌs/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "a1_u2_story",
                title = "The Missing Train Pass",
                cefrLevel = CefrLevel.A1,
                setting = "Tariq orders breakfast in a hurry before commuting.",
                lines = listOf(
                    StoryDialogueLine("Barista", "Welcome to Cedar Café! What beverage would you like?"),
                    StoryDialogueLine("Tariq", "I would like a hot green tea and a fresh croissant, please."),
                    StoryDialogueLine("Barista", "Here is your receipt. Wait—you left your train card on the counter!"),
                    StoryDialogueLine("Tariq", "Oh, thank you! My schedule is tight today—I commute in five minutes!")
                ),
                questions = listOf(
                    ListeningQuestion("a1_u2_st1", "What did Tariq accidentally leave on the counter?", listOf("His receipt", "His train card", "His phone"), 1, "The barista warns him he left his train card on the counter."),
                    ListeningQuestion("a1_u2_st2", "Why is Tariq in a hurry?", listOf("He commutes in five minutes", "The café is closing", "He lost his keys"), 0, "He says his schedule is tight because he commutes in five minutes.")
                )
            )
        ),

        // A2 Unit 1
        UnitSeed(
            unitId = "a2_u1",
            cefrLevel = CefrLevel.A2,
            orderIndex = 1,
            title = "City Navigation & Shopping",
            subtitle = "Ask for directions, compare items, and talk about yesterday.",
            guidebookKeyPhrases = listOf(
                GuidebookPhrase("How do I get to the station?", "/haʊ duː aɪ ɡet tuː ðə ˈsteɪ.ʃən/", "Làm sao để tôi đến nhà ga?"),
                GuidebookPhrase("Turn left at the intersection.", "/tɜːrn left æt ði ˌɪn.tərˈsek.ʃən/", "Rẽ trái ở ngã tư."),
                GuidebookPhrase("I would like to exchange this size.", "/aɪ wʊd laɪk tuː ɪksˈtʃeɪndʒ ðɪs saɪz/", "Tôi muốn đổi kích cỡ này.")
            ),
            vocabWords = listOf(
                VocabSeed("a2_u1_v1", "intersection", "/ˌɪn.tərˈsek.ʃən/", "noun", "A place where two or more streets cross each other.", "ngã tư", "Turn right at the second intersection after the park."),
                VocabSeed("a2_u1_v2", "affordable", "/əˈfɔːr.də.bəl/", "adjective", "Reasonably priced; not too expensive.", "giá phải chăng", "That neighborhood market has fresh, affordable fruit."),
                VocabSeed("a2_u1_v3", "exchange", "/ɪksˈtʃeɪndʒ/", "verb", "To return an item and get a different size or item instead.", "đổi hàng", "I would like to exchange this jacket for a medium."),
                VocabSeed("a2_u1_v4", "landmark", "/ˈlænd.mɑːrk/", "noun", "A well-known building or feature that helps you find your way.", "địa danh", "The clock tower is the easiest landmark to spot.")
            ),
            grammarLesson = GrammarLessonContent(
                lessonId = "a2_u1_grammar",
                title = "Comparatives & Past Simple",
                ruleTitle = "Comparing Options & Completed Actions",
                explanation = "Short adjectives add '-er' (cheaper), while longer adjectives use 'more' (more affordable). Use past simple for finished actions yesterday or last week.",
                formulaExample = "This coat is warmer than that one. • We visited the harbor yesterday.",
                exercises = listOf(
                    GrammarExercise.FillInTheBlank(
                        id = "a2_u1_g1",
                        prompt = "Choose the correct comparative phrase.",
                        sentenceBeforeBlank = "The downtown train is ",
                        sentenceAfterBlank = " than the express bus during rush hour.",
                        options = listOf("faster", "more fast", "fastest"),
                        correctOptionIndex = 0,
                        explanation = "'Fast' is a one-syllable adjective, so its comparative is 'faster'."
                    ),
                    GrammarExercise.SentenceReorder(
                        id = "a2_u1_g2",
                        prompt = "Build a polite direction question.",
                        shuffledTokens = listOf("station?", "get", "to", "do", "I", "How", "the"),
                        correctTokens = listOf("How", "do", "I", "get", "to", "the", "station?"),
                        explanation = "Use 'How do I get to + destination?' when asking for directions."
                    )
                )
            ),
            listeningLesson = ListeningLessonContent(
                lessonId = "a2_u1_listening",
                title = "Finding the Bookshop",
                speakerContext = "A local resident gives clear walking directions.",
                audioTranscript = "Sure, the independent bookshop is easy to reach. Walk straight for two blocks until you reach the main intersection. You will see a stone fountain, which is a famous landmark. Turn left there, and the shop is next to the pharmacy.",
                questions = listOf(
                    ListeningQuestion("a2_u1_l1", "What landmark marks the turn?", listOf("A stone fountain", "A train bridge", "A red post office", "A cinema sign"), 0, "The speaker points out a stone fountain at the main intersection."),
                    ListeningQuestion("a2_u1_l2", "Which direction should the listener turn at the intersection?", listOf("Right", "Left", "Straight ahead", "Backwards"), 1, "They instruct: 'Turn left there, and the shop is next to the pharmacy.'")
                )
            ),
            speakingLesson = SpeakingLessonContent(
                lessonId = "a2_u1_speaking",
                title = "Asking & Exchanging",
                tip = "Link 'get to' smoothly without pausing between the two 't' sounds.",
                prompts = listOf(
                    SpeakingPrompt("a2_u1_s1", "Asking for directions", "Excuse me, how do I get to the nearest subway station?", "/ɪkˈskjuːz miː haʊ duː aɪ ɡet tuː ðə ˈnɪr.ɪst ˈsʌb.weɪ ˈsteɪ.ʃən/")
                )
            ),
            miniStory = MiniStoryContent(
                storyId = "a2_u1_story",
                title = "The Jacket Exchange",
                cefrLevel = CefrLevel.A2,
                setting = "Minh visits a downtown boutique to swap a gift.",
                lines = listOf(
                    StoryDialogueLine("Clerk", "Hello! How can I help you today?"),
                    StoryDialogueLine("Minh", "I bought this coat yesterday, and I would like to exchange it for a smaller size."),
                    StoryDialogueLine("Clerk", "Of course! This wool coat is warmer, and it is also more affordable than the leather one."),
                    StoryDialogueLine("Minh", "That medium fits great! Also, how do I get to the clock tower landmark?"),
                    StoryDialogueLine("Clerk", "Walk straight to the main intersection and turn right!")
                ),
                questions = listOf(
                    ListeningQuestion("a2_u1_st1", "Why did Minh return to the shop?", listOf("To buy shoes", "To exchange a coat for a smaller size", "To ask for a refund"), 1, "Minh wants to exchange the coat for a smaller size."),
                    ListeningQuestion("a2_u1_st2", "Where is the clock tower landmark?", listOf("Left at the park", "Right at the main intersection", "Behind the shop"), 1, "The clerk says to walk straight to the main intersection and turn right.")
                )
            )
        )
    )
}
