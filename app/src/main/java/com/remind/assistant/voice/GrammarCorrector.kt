package com.remind.assistant.voice

object GrammarCorrector {
    
    private val commonErrors = mapOf(
        "its" to "it's",
        "your" to "you're",
        "their" to "they're",
        "wats" to "what's",
        "wat's" to "what's",
        "cant" to "can't",
        "dont" to "don't",
        "doesnt" to "doesn't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "willnt" to "won't"
    )
    
    fun correct(text: String): String {
        var corrected = text
        commonErrors.forEach { (wrong, right) ->
            corrected = corrected.replace(wrong, right, ignoreCase = true)
        }
        
        if (corrected.isNotEmpty()) {
            corrected = corrected[0].uppercaseChar() + corrected.substring(1)
        }
        
        if (!corrected.endsWith(".") && !corrected.endsWith("!") && !corrected.endsWith("?")) {
            corrected = "$corrected."
        }
        
        return corrected
    }
}