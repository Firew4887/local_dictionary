package com.example.kaffinnono.viewmodel

import android.content.Context
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.kaffinnono.R
import com.example.kaffinnono.datamodel.DictionaryEntry
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
open class DictionaryViewModel(private val context: Context) : ViewModel() {

    internal val _searchQuery = mutableStateOf("")
    val searchQuery: State<String> = _searchQuery

    val _wordList = mutableStateOf<List<DictionaryEntry>>(emptyList())
    val wordList: State<List<DictionaryEntry>> = _wordList

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _errorMessage = mutableStateOf<String?>(null)
    val errorMessage: State<String?> = _errorMessage

    private var allEntries: List<DictionaryEntry> = emptyList()

    init {
        loadDictionary()
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
        filterWordList(query)
    }

    private fun loadDictionary() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val jsonData = withContext(Dispatchers.IO) {
                    val inputStream = context.resources.openRawResource(R.raw.kaffadictionary)
                    val jsonString = inputStream.bufferedReader().use { it.readText() }
                    val listType = object : com.google.firebase.crashlytics.buildtools.reloc.com.google.common.reflect.TypeToken<List<DictionaryEntry>>() {}.type
                    Gson().fromJson<List<DictionaryEntry>>(jsonString, listType)
                }

                allEntries = jsonData.sortedBy { it.word.lowercase() }
                _wordList.value = allEntries

            } catch (e: Exception) {
                _errorMessage.value = "Error loading dictionary: ${e.localizedMessage}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private fun filterWordList(query: String) {
        if (query.isBlank()) {
            _wordList.value = allEntries
        } else {
            _wordList.value = allEntries.filter {
                it.word.contains(query, ignoreCase = true)
            }
        }
    }

    fun clearSearch() {
        _searchQuery.value = ""
        _wordList.value = allEntries
    }
}
