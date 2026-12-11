package com.example.data

enum class PointCadence(val label: String) {
    DAILY_ACTIVE("Daily Active"),
    SCHEDULED("Scheduled / Periodic"),
    SAMKALPA_CONDUCT("Morning Samkalpa & Conduct")
}

enum class VitalityDomain(val label: String) {
    PHYSICAL("Physical (Annamaya)"),
    PSYCHIC("Psychic (Manomaya)"),
    SPIRITUAL("Spiritual (Atman)")
}

data class SixteenPointInfo(
    val number: Int,
    val title: String,
    val shortSummary: String,
    val cadence: PointCadence,
    val primaryDomain: VitalityDomain,
    val maleOnly: Boolean = false,
    val howGuide: String,
    val whyGuide: String,
    val quoteCategory: QuoteCategory
)

object VyapakaSlot {
    const val MORNING_SADHANA = "morning_sadhana"
    const val MEALS = "meals"
    const val EVENING_SADHANA = "evening_sadhana"
    const val SLEEP = "sleep"

    val allSlots: List<Pair<String, String>> = listOf(
        MORNING_SADHANA to "Before Morning Sadhana",
        MEALS to "Before Meals",
        EVENING_SADHANA to "Before Evening Sadhana",
        SLEEP to "Before Sleep"
    )
}

object SixteenPointsCatalog {
    const val SAMKALPA_TOOLTIP =
        "Samkalpa means linking the mind to one's Supreme Ideal with iron determination — moving from 'trying' to firmly being."

    val allPoints: List<SixteenPointInfo> = listOf(
        SixteenPointInfo(
            number = 1,
            title = "Water Hygiene",
            shortSummary = "Use cool water for cleansing after urination.",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.PHYSICAL,
            howGuide = "After urination, wash with cool, clean water to keep the lower urinary tract hygienic and calm.",
            whyGuide = "Maintains physical cleanliness, cools local nerve endings, and supports subtle balance for meditation.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 2,
            title = "Male Genital Hygiene",
            shortSummary = "Circumcision or keeping foreskin pulled back for cleanliness (Male profile).",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PHYSICAL,
            maleOnly = true,
            howGuide = "Follow the prescribed yogic hygiene practice to prevent accumulation and maintain effortless cleanliness.",
            whyGuide = "Prevents local irritation and infections while keeping the physical body fresh for daily Sadhana.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 3,
            title = "Joint Hair Preservation",
            shortSummary = "Never cut the hair of the joints of the body.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PHYSICAL,
            howGuide = "Leave hair around the body's joints (such as armpits and groin) uncut as nature designed.",
            whyGuide = "Joint hair regulates glandular temperature and supports subtle lymph and endocrine balance.",
            quoteCategory = QuoteCategory.SIXTEEN_POINTS
        ),
        SixteenPointInfo(
            number = 4,
            title = "Kaopiina / Langota",
            shortSummary = "Wear a supportive kaopiina / langota (Male profile).",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PHYSICAL,
            maleOnly = true,
            howGuide = "Wear a clean, breathable kaopiina or supportive undergarment during daily activities and asanas.",
            whyGuide = "Provides firm physical support, helps prevent hernia, and stabilizes lower-body energy during yoga.",
            quoteCategory = QuoteCategory.SAMKALPA
        ),
        SixteenPointInfo(
            number = 5,
            title = "Vyapaka Shaoca (Half-Bath)",
            shortSummary = "Cool refreshing half-bath 4 times daily before Sadhana, meals, and sleep.",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.PHYSICAL,
            howGuide = "Wash genital organs; hands up to elbows and legs up to knees; hold a mouthful of water and splash eyes and face at least 12 times; wash ears and neck; do nasapana (flushing nostrils) if stomach is empty.",
            whyGuide = "Cools the nervous system, refreshes the eyes and subtle chakras, and prepares mind and body for deep concentration, digestion, or restful sleep.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 6,
            title = "Full Bath",
            shortSummary = "Take a daily full bath according to the prescribed yogic system.",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.PHYSICAL,
            howGuide = "Pour cool or comfortable water first over the navel/lower body, then shoulders and spine, and finally over the head so heat moves downward gently.",
            whyGuide = "Purifies the skin, balances internal heat, and revitalizes prana across the entire Annamaya Kosha.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 7,
            title = "Sentient (Sattvika) Food",
            shortSummary = "Eat pure sentient food conducive to both body and mind.",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.PHYSICAL,
            howGuide = "Nourish yourself with wholesome grains, pulses, fresh fruits, vegetables, nuts, and milk/dairy. Avoid static (tamasika) foods such as meat, fish, eggs, onion, garlic, mushrooms, and intoxicants.",
            whyGuide = "Food directly shapes the lymph and subtle mind. Sattvika nutrition yields clarity, vitality, and effortless serenity during Sadhana.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 8,
            title = "Upavasa (Fasting)",
            shortSummary = "Observe Ekadashi fasting (plus optional Purnima & Amavasya for full-timers).",
            cadence = PointCadence.SCHEDULED,
            primaryDomain = VitalityDomain.SPIRITUAL,
            howGuide = "On Ekadashi (the 11th lunar day after New Moon and Full Moon), observe fasting according to your health capacity—waterless or with water/fruit if needed—and break the fast gently the next morning.",
            whyGuide = "Upavasa literally means 'sitting near Parama Purusa'. Fasting rests the digestive organs, purifies the system, and frees vital energy for deeper Sadhana.",
            quoteCategory = QuoteCategory.FOOD_FASTING_HYGIENE
        ),
        SixteenPointInfo(
            number = 9,
            title = "Regular Sadhana",
            shortSummary = "Meditate twice daily — before breakfast and before dinner.",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.SPIRITUAL,
            howGuide = "Sit with a straight spine after Vyapaka Shaoca and a few minutes of Kiirtana. Practice your morning meditation before breakfast and evening meditation before dinner.",
            whyGuide = "Regular Sadhana churns the mind toward Supreme Consciousness, steadily shrinking the orbital radius toward Cosmic Merger.",
            quoteCategory = QuoteCategory.SADHANA_KIIRTANA
        ),
        SixteenPointInfo(
            number = 10,
            title = "Sanctity of the Ista",
            shortSummary = "Uncompromising strictness and faith in the sanctity of the Supreme Goal.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.SPIRITUAL,
            howGuide = "Hold Parama Purusa as your unwavering North Star in joy and adversity alike, never compromising your highest ideal.",
            whyGuide = "Unifies scattered psychic tendencies into a single luminous current of devotion and fearlessness.",
            quoteCategory = QuoteCategory.SAMKALPA
        ),
        SixteenPointInfo(
            number = 11,
            title = "Sanctity of the Adarsha",
            shortSummary = "Uncompromising strictness and faith in the sanctity of the Ideology.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PSYCHIC,
            howGuide = "Study and uphold the universal, neo-humanist ideology of self-realization and service to all creation without dogma or narrow sentiment.",
            whyGuide = "Keeps intellect sharp, compassionate, and aligned with universal welfare rather than selfish drift.",
            quoteCategory = QuoteCategory.SAMKALPA
        ),
        SixteenPointInfo(
            number = 12,
            title = "Sanctity of the Supreme Command",
            shortSummary = "Uncompromising strictness and faith in the Supreme Command.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PSYCHIC,
            howGuide = "Remember the Supreme Command daily: practice Sadhana twice a day, serve humanity with love, and inspire others on the path of righteousness.",
            whyGuide = "Bridges thought and action so spiritual philosophy becomes living everyday transformation.",
            quoteCategory = QuoteCategory.SAMKALPA
        ),
        SixteenPointInfo(
            number = 13,
            title = "Sanctity of Conduct Rules",
            shortSummary = "Uncompromising strictness in Yama-Niyama, 15 Shiilas, and Caryacarya.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PSYCHIC,
            howGuide = "Cultivate Yama & Niyama (moral balance), the 15 Shiilas (humility, courage, poise), and harmonious social conduct in Caryacarya.",
            whyGuide = "Morality is the base of spiritual life; ethical integrity removes inner friction and amplifies peace.",
            quoteCategory = QuoteCategory.SIXTEEN_POINTS
        ),
        SixteenPointInfo(
            number = 14,
            title = "Remembering One's Oaths",
            shortSummary = "Always remember the content and spirit of your oaths.",
            cadence = PointCadence.SAMKALPA_CONDUCT,
            primaryDomain = VitalityDomain.PSYCHIC,
            howGuide = "Pause during Morning Samkalpa to recall your spiritual commitments and live them honestly throughout the day.",
            whyGuide = "Steadfast remembrance fortifies willpower and turns resolve into joyful habit.",
            quoteCategory = QuoteCategory.SAMKALPA
        ),
        SixteenPointInfo(
            number = 15,
            title = "Weekly Dharmacakra",
            shortSummary = "Attend weekly collective meditation and Kiirtana at the local Jagrti.",
            cadence = PointCadence.SCHEDULED,
            primaryDomain = VitalityDomain.SPIRITUAL,
            howGuide = "Join collective Kiirtana, Svadhyaya (study), and group meditation once each ISO week (Monday–Sunday) at your Jagrti or online sangha.",
            whyGuide = "Collective spiritual vibration uplifts individual practice and strengthens universal brotherhood.",
            quoteCategory = QuoteCategory.SADHANA_KIIRTANA
        ),
        SixteenPointInfo(
            number = 16,
            title = "C.S.D.K.",
            shortSummary = "Daily Conduct Rules (C), Seminar/Study (S), Duty/Service (D), and Kiirtana (K).",
            cadence = PointCadence.DAILY_ACTIVE,
            primaryDomain = VitalityDomain.PSYCHIC,
            howGuide = "C: Live Yama-Niyama & Conduct Rules. S: Attend or read spiritual seminars/study. D: Perform your duty and selfless service. K: Sing and dance Kiirtana ('Baba Nam Kevalam') with love.",
            whyGuide = "Balances body, intellect, selfless action, and devotion into a vibrant, harmonious daily rhythm.",
            quoteCategory = QuoteCategory.SERVICE_ENCOURAGEMENT
        )
    )

    fun visiblePoints(includeMalePoints: Boolean): List<SixteenPointInfo> =
        if (includeMalePoints) allPoints else allPoints.filterNot { it.maleOnly }
}
