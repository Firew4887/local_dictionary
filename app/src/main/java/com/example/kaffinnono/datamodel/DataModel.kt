package com.example.kaffinnono.datamodel

data class DictionaryEntry(
    val word: String,
    val phonetic: String?,
    val meanings: List<Meaning>,
    val origin: String? = null
)

data class Meaning(
    val partOfSpeech: String,
    val definitions: List<Definition>,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)

data class Definition(
    val definition: String,
    val example: String? = null,
    val synonyms: List<String> = emptyList(),
    val antonyms: List<String> = emptyList()
)