package com.example.data

enum class QuoteCategory(val label: String) {
    SIXTEEN_POINTS("16 Points"),
    SAMKALPA("Samkalpa"),
    SADHANA_KIIRTANA("Sadhana & Kiirtana"),
    FOOD_FASTING_HYGIENE("Food, Fasting & Care"),
    SERVICE_ENCOURAGEMENT("Service & Upliftment"),
    REBIRTH_JOURNEY("Rebirth & Cosmic Orbit")
}

data class BabaQuote(
    val id: Int,
    val text: String,
    val source: String?,
    val category: QuoteCategory
)

object QuotesBank {
    val allQuotes: List<BabaQuote> = listOf(
        // Category: sixteen_points (General & 16 Points)
        BabaQuote(
            id = 1,
            text = "The complete seeds of welfare in all the spheres – physical, mental, moral, social and spiritual – are embedded in the sixteen points. Hence be firm on the sixteen points.",
            source = "Ananda Vanii, 1976",
            category = QuoteCategory.SIXTEEN_POINTS
        ),
        BabaQuote(
            id = 2,
            text = "Be firm on sixteen points. Unite all the righteous forces. All the tall talks of the evil forces will be silenced.",
            source = "Ananda Vanii, 1977",
            category = QuoteCategory.SIXTEEN_POINTS
        ),
        BabaQuote(
            id = 3,
            text = "Morality is the base, intuition is the way, and Life Divine is the goal.",
            source = null,
            category = QuoteCategory.SIXTEEN_POINTS
        ),
        BabaQuote(
            id = 4,
            text = "Sadhana is a cult, not a theory... this cult is subjective movement through objective adjustment.",
            source = null,
            category = QuoteCategory.SIXTEEN_POINTS
        ),
        BabaQuote(
            id = 5,
            text = "There must not be any gap between your thinking and your actions. That gap should be minimized step by step, and finally thought and action should coincide.",
            source = null,
            category = QuoteCategory.SIXTEEN_POINTS
        ),
        BabaQuote(
            id = 6,
            text = "Where there is Dharma, there is Ista, and where there is Ista, there is victory.",
            source = "Ananda Vanii, 1975",
            category = QuoteCategory.SIXTEEN_POINTS
        ),

        // Category: samkalpa (Morning Samkalpa & Determination)
        BabaQuote(
            id = 7,
            text = "When the mind is firmly associated with its objects in a relationship of iron-determination it is called Samkalpa. This vast universe has originated from the Samkalpa of the Cosmic Mind.",
            source = null,
            category = QuoteCategory.SAMKALPA
        ),
        BabaQuote(
            id = 8,
            text = "The firmness of a person's resolve makes one great. However lowly a person may be, one can become great by one's determination.",
            source = "Ananda Vacanamrtam",
            category = QuoteCategory.SAMKALPA
        ),
        BabaQuote(
            id = 9,
            text = "Don't say, 'I'll try!' Say, 'I will do!' So there is no question of trying. The question is of being. To be, not to try.",
            source = "Baba in Fiesch",
            category = QuoteCategory.SAMKALPA
        ),
        BabaQuote(
            id = 10,
            text = "A sadhaka is verily a soldier. The pricks of thorns on the difficult path signify one's progress. The collective welfare of the universe is the crowning glory of one's victory.",
            source = "Ananda Vanii, 1956",
            category = QuoteCategory.SAMKALPA
        ),
        BabaQuote(
            id = 11,
            text = "Marching ahead is life, crushing the pebbles of hindrances and obstacles with a stroke of your feet. March on and on, Parama Purusa is with you. Victory is yours.",
            source = "Ananda Vanii, 1968",
            category = QuoteCategory.SAMKALPA
        ),
        BabaQuote(
            id = 12,
            text = "Never retreat. Keep advancing, and you will certainly attain the highest fulfilment of your existence.",
            source = null,
            category = QuoteCategory.SAMKALPA
        ),

        // Category: sadhana_kiirtana (Sadhana, Kiirtana & Dharmacakra)
        BabaQuote(
            id = 13,
            text = "The Supreme Consciousness is inside you like butter in milk; churn your mind through meditation and He will appear. He is like a subterranean river in you. Remove the sands of mind and you will find the clear, cool waters within.",
            source = null,
            category = QuoteCategory.SADHANA_KIIRTANA
        ),
        BabaQuote(
            id = 14,
            text = "The light of sadhana shall dispel the thick darkness, notwithstanding the night of the pangs of humanity. Sunshine is destined in human life.",
            source = "Ananda Vanii, 1973",
            category = QuoteCategory.SADHANA_KIIRTANA
        ),
        BabaQuote(
            id = 15,
            text = "During kiirtana the mind gets lifted, exalted, and as a result you will enjoy a particular nature of peace. And if you start your sadhana just after doing kiirtana, you will enjoy bliss.",
            source = "Baba in Fiesch",
            category = QuoteCategory.SADHANA_KIIRTANA
        ),
        BabaQuote(
            id = 16,
            text = "What is the meaning of kiirtana? Baba Nama Kevalam — 'Only the name of the Dearest One, only the name of Parama Purusa.'",
            source = "Baba in Fiesch",
            category = QuoteCategory.SADHANA_KIIRTANA
        ),
        BabaQuote(
            id = 17,
            text = "Whatever you speak or do, forget Him never; keeping His name in your heart, work, remembering it is for Him, and, endlessly active, drift in bliss.",
            source = "Caryacarya Part 2",
            category = QuoteCategory.SADHANA_KIIRTANA
        ),
        BabaQuote(
            id = 18,
            text = "If there is an iota of love, if there is a wee bit of love, they gain everything.",
            source = null,
            category = QuoteCategory.SADHANA_KIIRTANA
        ),

        // Category: food_fasting_hygiene (Sentient Food, Fasting & Care)
        BabaQuote(
            id = 19,
            text = "In order to have a balanced mind and to progress spiritually, human beings will have to pay attention to the qualities of the food they eat.",
            source = "Yoga Psychology",
            category = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        BabaQuote(
            id = 20,
            text = "Upavasa means to remain in proximity to Iishvara — to keep one's mind absorbed in the thought of Iishvara. A fast day is an excellent time for sadhana.",
            source = "Caryacarya Part 3",
            category = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        BabaQuote(
            id = 21,
            text = "Do not allow any wealth of the world to go to waste; take especially active steps to prevent the waste of food, fuel and water.",
            source = "Caryacarya",
            category = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        BabaQuote(
            id = 22,
            text = "The mutative force is a hundred thousand times more powerful than the static force, and the sentient force is a hundred thousand times more powerful than the mutative force; hence you should not be afraid of any force in the universe.",
            source = "Caryacarya",
            category = QuoteCategory.FOOD_FASTING_HYGIENE
        ),

        // Category: service_encouragement (Service, Duty & Upliftment)
        BabaQuote(
            id = 23,
            text = "It is action that makes a person great. Be great by your sadhana, by your service, by your sacrifice.",
            source = "Ananda Vanii, 1964",
            category = QuoteCategory.SERVICE_ENCOURAGEMENT
        ),
        BabaQuote(
            id = 24,
            text = "For a spiritual aspirant who renders service to society, the service itself is the prize.",
            source = "Ananda Vacanamrtam",
            category = QuoteCategory.SERVICE_ENCOURAGEMENT
        ),
        BabaQuote(
            id = 25,
            text = "Nobody is unimportant, nobody is insignificant. Each and every existence is valuable. Do not develop helplessness or fear, because the Supreme Father is always with you.",
            source = null,
            category = QuoteCategory.SERVICE_ENCOURAGEMENT
        ),
        BabaQuote(
            id = 26,
            text = "Nothing in this universe is insignificant, and every expression of this universe carries significance. Every one of you is a VIP – a very important person.",
            source = null,
            category = QuoteCategory.SERVICE_ENCOURAGEMENT
        ),
        BabaQuote(
            id = 27,
            text = "The wise and intelligent ideate less on their defects and demerits and more on the Supreme desideratum.",
            source = "Ananda Vanii, 1986",
            category = QuoteCategory.SERVICE_ENCOURAGEMENT
        ),

        // Category: rebirth_journey (Rebirth, Urgency & Cosmic Orbit)
        BabaQuote(
            id = 28,
            text = "You have got a human body. Make the best utilization of it. Forget everything of the past from this very moment.",
            source = null,
            category = QuoteCategory.REBIRTH_JOURNEY
        ),
        BabaQuote(
            id = 29,
            text = "I do not want you to wait life after life to reach your goal. You should realize the goal in this very life. Therefore fear not, success is yours for the asking. Go on making the correct effort.",
            source = "Ananda Vacanamrtam",
            category = QuoteCategory.REBIRTH_JOURNEY
        ),
        BabaQuote(
            id = 30,
            text = "What is spiritual advancement? It is the march from electronic imperfection towards nuclear perfection.",
            source = null,
            category = QuoteCategory.REBIRTH_JOURNEY
        ),
        BabaQuote(
            id = 31,
            text = "Do not leave it for tomorrow, tomorrow may not come for you. Dharma has to be practised in human life. Not tomorrow – today.",
            source = null,
            category = QuoteCategory.REBIRTH_JOURNEY
        ),
        BabaQuote(
            id = 32,
            text = "The fulfilment of a bud lies in its unfoldment, not in its withering.",
            source = null,
            category = QuoteCategory.REBIRTH_JOURNEY
        )
    )

    val rebirthFeaturedQuote: BabaQuote = allQuotes.first { it.id == 28 }

    fun randomForCategory(category: QuoteCategory, excludeId: Int? = null): BabaQuote {
        val pool = allQuotes.filter { it.category == category }
        val filtered = pool.filter { it.id != excludeId }.ifEmpty { pool }
        return filtered.random()
    }

    fun nextBannerQuote(currentIndex: Int): Int = (currentIndex + 1) % allQuotes.size
}
