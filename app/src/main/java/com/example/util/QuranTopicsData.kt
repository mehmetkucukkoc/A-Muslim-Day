package com.example.util

data class QuranTopic(
    val id: String,
    val titleTr: String,
    val titleEn: String,
    val verses: List<TopicVerseRef>
)

data class TopicVerseRef(
    val surahNumber: Int,
    val verseNumber: Int
)

object QuranTopicsData {
    val topics = listOf(
        QuranTopic(
            id = "sabir",
            titleTr = "Sabır",
            titleEn = "Patience",
            verses = listOf(
                TopicVerseRef(2, 153),
                TopicVerseRef(2, 155),
                TopicVerseRef(2, 156),
                TopicVerseRef(3, 200),
                TopicVerseRef(8, 46)
            )
        ),
        QuranTopic(
            id = "sukur",
            titleTr = "Şükür",
            titleEn = "Gratitude",
            verses = listOf(
                TopicVerseRef(2, 152),
                TopicVerseRef(14, 7),
                TopicVerseRef(31, 12),
                TopicVerseRef(39, 66)
            )
        ),
        QuranTopic(
            id = "namaz",
            titleTr = "Namaz",
            titleEn = "Prayer",
            verses = listOf(
                TopicVerseRef(2, 43),
                TopicVerseRef(2, 238),
                TopicVerseRef(4, 103),
                TopicVerseRef(20, 14),
                TopicVerseRef(29, 45)
            )
        ),
        QuranTopic(
            id = "anne_baba",
            titleTr = "Anne-Baba Hakkı",
            titleEn = "Parents' Rights",
            verses = listOf(
                TopicVerseRef(17, 23),
                TopicVerseRef(17, 24),
                TopicVerseRef(31, 14),
                TopicVerseRef(46, 15)
            )
        ),
        QuranTopic(
            id = "cennet",
            titleTr = "Cennet",
            titleEn = "Heaven",
            verses = listOf(
                TopicVerseRef(2, 25),
                TopicVerseRef(3, 133),
                TopicVerseRef(18, 107),
                TopicVerseRef(39, 73),
                TopicVerseRef(47, 15)
            )
        ),
        QuranTopic(
            id = "merhamet",
            titleTr = "Merhamet",
            titleEn = "Mercy",
            verses = listOf(
                TopicVerseRef(7, 156),
                TopicVerseRef(17, 24),
                TopicVerseRef(21, 107),
                TopicVerseRef(39, 53)
            )
        )
    )
}
