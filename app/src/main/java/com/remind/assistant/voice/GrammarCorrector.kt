package com.remind.assistant.voice

import java.util.regex.Pattern

object GrammarCorrector {
    
    private val commonErrors = mapOf(
        "its" to "it's",
        "your" to "you're",
        "their" to "they're",
        "wats" to "what's",
        "cant" to "can't",
        "dont" to "don't",
        "doesnt" to "doesn't",
        "isnt" to "isn't",
        "arent" to "aren't",
        "willnt" to "won't",
        "i " to "I ",
        "i'" to "I'"
    )
    
    private val punctuationPattern = Pattern.compile("[.!?]+$")
    
    fun correct(text: String): String {
        var corrected = text.lowercase()
        
        commonErrors.forEach { (wrong, right) ->
            corrected = corrected.replace(wrong, right)
        }
        
        corrected = corrected.replaceFirstChar { it.uppercase() }
        
        if (!punctuationPattern.matcher(corrected).find()) {
            corrected = "$corrected."
        }
        
        return corrected
    }
}