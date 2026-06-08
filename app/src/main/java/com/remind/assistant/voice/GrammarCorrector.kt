package com.remind.assistant.voice

object GrammarCorrector {
    
    private val corrections = mapOf(
        "its" to "it's",
        "your" to "you're",
        "they're" to "they are",
        "wats" to "what's",
        "wat's" to "what's",
        "cant" to "can't",
        "dont" to "don't",
        "doesnt" to "doesn't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "willnt" to "won't",
        "whats" to "what's",
        "im" to "I'm",
        "i " to "I ",
        "i'" to "I'"
    )
    
    private val codingTerms = setOf(
        "fun", "val", "var", "class", "interface", "object", "import", "package",
        "return", "if", "else", "when", "for", "while", "suspend", "override"
    )
    
    fun correct(text: String): String {
        var corrected = text
        
        corrections.forEach { (wrong, right) ->
            corrected = corrected.replace(Regex("\\b$wrong\\b", RegexOption.IGNORE_CASE), right)
        }
        
        if (corrected.isNotEmpty()) {
            val words = corrected.split(" ")
            corrected = words.first().replaceFirstChar { it.uppercase() } + " " + words.drop(1).joinToString(" ")
        }
        
        if (!corrected.endsWith(".") && !corrected.endsWith("!") && !corrected.endsWith("?")) {
            corrected = "$corrected."
        }
        
        return corrected
    }
    
    fun getCodingHelp(query: String): String {
        val q = query.lowercase()
        return when {
            "loop" in q -> "Use `for` or `while` loops in Kotlin. Example: `for (i in 1..10) { /* code */ }`"
            "list" in q -> "Use `listOf<T>()` or `mutableListOf<T>()` for lists. Example: `val items = mutableListOf<String>()`"
            "null" in q -> "Use null safety with `?.` (safe call) or `?:` (Elvis operator)."
            "class" in q -> "Define classes with `class Name { /* properties/methods */ }`"
            "function" in q -> "Use `fun name(params): ReturnType { }` to define functions"
            "error" in q || "exception" in q -> "Use try/catch: `try { } catch (e: Exception) { }`"
            else -> "Try rephrasing. Available help: loops, lists, null safety, classes, functions, errors"
        }
    }
}