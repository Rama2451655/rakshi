package com.riya.assistant.ai

/**
 * Forgiving wake-name matching for mispronounced / misheard / misspelled names.
 * Speech recognizers return things like "rakshi", "rakhi", "raakshi", "raksi", "rak shi".
 * Instead of listing spellings, we compare a consonant "skeleton" of the word, so any
 * vowel change, silent h, k/g/c swap, doubled letter or split into two words still matches.
 */
object WakeFuzzy {

    private val PREFIXES = setOf("hey", "hay", "hi", "he", "ok", "okay", "hello", "a", "o")

    /** Spellings whose skeleton is too short/generic to match safely by skeleton alone. */
    private val EXTRA_RAKSHI = setOf("rakshi", "rakhi", "raakshi", "rakshee", "raksi", "rakshy", "rakshie", "rakhee", "raakhi", "raksha", "rakshii", "rakshe", "raki", "rackshi", "ruksi", "rukshi", "rakshy", "rakshie")

    fun skeleton(word: String): String {
        var s = word.lowercase().filter { it.isLetter() }
        s = s.replace("gh", "g").replace("kh", "k").replace("ph", "f")
            .replace("ck", "k").replace("q", "k").replace("c", "k").replace("x", "ks")
        s = s.replace("h", "")
        s = s.filter { it !in "aeiouwy" }
        val sb = StringBuilder()
        for (ch in s) {
            val c = if (ch == 'k') 'g' else ch          // k/g are easily swapped
            if (sb.isEmpty() || sb.last() != c) sb.append(c)
        }
        return sb.toString()
    }

    private fun targetSkeletons(assistantName: String): Set<String> {
        val out = linkedSetOf<String>()
        // The default name "Rakshi" has a short skeleton ("rgs") that would also match racks/rocks/rugs,
        // so the default name is matched through the explicit EXTRA_RAKSHI spelling list instead.
        val own = skeleton(assistantName.ifBlank { "rakshi" })
        if (own.length >= 3) out.add(own)
        return out
    }

    fun looksLikeName(candidate: String, assistantName: String): Boolean {
        val c = candidate.lowercase().filter { it.isLetter() }
        if (c.length < 4) return false
        val isDefaultName = skeleton(assistantName.ifBlank { "rakshi" }) == "rgs"
        if (isDefaultName) return c in EXTRA_RAKSHI
        val firstLetter = assistantName.lowercase().firstOrNull { it.isLetter() } ?: 'r'
        if (c.first() != firstLetter) return false
        return skeleton(c) in targetSkeletons(assistantName)
    }

    /**
     * Returns the command text after a fuzzy-matched wake name ("" = name only), or null if the
     * utterance doesn't start with something that sounds like the name.
     */
    fun matchLeadingName(cleanedUtterance: String, assistantName: String): String? {
        val words = cleanedUtterance.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (words.isEmpty()) return null
        var i = 0
        if (words[0].lowercase().filter { it.isLetter() } in PREFIXES && words.size > 1) i = 1
        // 1 word ("rakshi") or 2 words ("rak shi")
        for (n in 1..2) {
            if (i + n > words.size) break
            val joined = words.subList(i, i + n).joinToString("")
            if (looksLikeName(joined, assistantName)) {
                return words.drop(i + n).joinToString(" ").trim(',', '.', '!', '?', ':', ' ')
            }
        }
        return null
    }
}
