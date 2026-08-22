package com.example.data.model

data class HatimGroup(
    val id: String = "",
    val groupName: String = "",
    val creatorUid: String = "",
    val creatorName: String = "",
    val joinCode: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val members: Map<String, String> = emptyMap(), // uid -> displayName
    val juzAssignments: Map<String, String> = emptyMap(), // "juz_1" -> uid
    val completedJuzList: List<Int> = emptyList() // list of completed juz numbers (1..30)
)
