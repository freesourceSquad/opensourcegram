/*

 This is the source code of OSourceGram for Android.

 Licensed under the GNU GPL v. 3 or later, with the additional terms
 in ADDITIONAL_TERMS.md at the root of the repository.

*/

package com.kernel.osourcegram.settings

import org.telegram.messenger.LocaleController
import java.util.Locale
import kotlin.math.abs
import kotlin.math.min

/**
 * Finds a setting by any words of its name or of its path: from the middle of a word too, in transliteration, typed in
 * the wrong keyboard layout or with a slip.
 */
class SettingsMatcher(query: String) {

    class Match(val score: Int, val ranges: List<IntRange>)

    private val text = normalize(query.trim())
    // a comma inside of a word may be a letter of the wrong layout
    private val words: List<List<String>> = text.split(' ', '-').map { it.trimEnd(',') }.filter { it.isNotEmpty() }.map(::variants)

    val isEmpty: Boolean get() = words.isEmpty()

    fun match(title: String?, path: Array<String>?): Match? {
        if (title == null || words.isEmpty()) return null
        val name = normalize(title)
        val place = path?.joinToString(" ") { normalize(it) } ?: ""
        var score = 0
        val ranges = ArrayList<IntRange>()
        for (variants in words) {
            var best = 0
            var range: IntRange? = null
            for ((i, word) in variants.withIndex()) {
                // the word as it was typed goes first
                val penalty = if (i == 0) 0 else 8
                val prefix = findWordStart(name, word)
                val index = if (prefix >= 0) prefix else name.indexOf(word)
                val value = when {
                    prefix >= 0 -> 100 - penalty
                    index >= 0 && word.length >= 2 -> 70 - penalty
                    findWordStart(place, word) >= 0 -> 45 - penalty
                    else -> 0
                }
                if (value > best) {
                    best = value
                    range = if (index >= 0) index until index + word.length else null
                }
            }
            if (best == 0) {
                range = findWithSlip(name, variants[0]) ?: return null
                best = 25
            }
            score += best
            range?.let(ranges::add)
        }
        if (name.startsWith(text)) score += 60
        if (name == text) score += 60
        // of two alike the shorter one is closer to what was typed
        return Match(score * 10 - min(name.length, 90) / 10, ranges)
    }

    private fun findWordStart(text: String, word: String): Int {
        var index = text.indexOf(word)
        while (index >= 0) {
            if (index == 0 || !text[index - 1].isLetterOrDigit()) return index
            index = text.indexOf(word, index + 1)
        }
        return -1
    }

    private fun findWithSlip(text: String, word: String): IntRange? {
        if (word.length < 4) return null
        val allowed = if (word.length >= 8) 2 else 1
        var start = 0
        while (start < text.length) {
            if (!text[start].isLetterOrDigit()) {
                start++
                continue
            }
            var end = start
            while (end < text.length && text[end].isLetterOrDigit()) end++
            // the beginning of the word is enough: it is found while it is typed
            for (length in word.length - 1..word.length + 1) {
                if (length <= end - start && distance(text, start, length, word) <= allowed) return start until start + length
            }
            start = end
        }
        return null
    }

    private fun distance(text: String, start: Int, length: Int, word: String): Int {
        if (abs(length - word.length) > 2) return Int.MAX_VALUE
        var beforePrevious = IntArray(word.length + 1)
        var previous = IntArray(word.length + 1) { it }
        for (i in 1..length) {
            val current = IntArray(word.length + 1)
            current[0] = i
            for (j in 1..word.length) {
                val same = text[start + i - 1] == word[j - 1]
                current[j] = minOf(previous[j] + 1, current[j - 1] + 1, previous[j - 1] + if (same) 0 else 1)
                if (i > 1 && j > 1 && text[start + i - 1] == word[j - 2] && text[start + i - 2] == word[j - 1]) {
                    current[j] = min(current[j], beforePrevious[j - 2] + 1)
                }
            }
            beforePrevious = previous
            previous = current
        }
        return previous[word.length]
    }

    private companion object {
        const val LATIN = "qwertyuiop[]asdfghjkl;'zxcvbnm,."
        const val RUSSIAN = "йцукенгшщзхъфывапролджэячсмитьбю"
        const val UKRAINIAN = "йцукенгшщзхїфівапролджєячсмитьбю"

        /** One letter for one letter: the places found in it are the places of the title. */
        fun normalize(text: String): String {
            val chars = CharArray(text.length)
            for (i in text.indices) {
                chars[i] = when (val c = text[i].lowercaseChar()) {
                    'ё' -> 'е'
                    '\u00A0' -> ' '
                    else -> c
                }
            }
            return String(chars)
        }

        fun swapLayout(word: String, from: String, to: String): String? {
            val result = StringBuilder(word.length)
            for (c in word) {
                val index = from.indexOf(c)
                if (index < 0) return null
                result.append(to[index])
            }
            return result.toString()
        }

        fun variants(word: String): List<String> = listOfNotNull(
            word,
            LocaleController.getInstance().getTranslitString(word)?.lowercase(Locale.ROOT),
            swapLayout(word, LATIN, RUSSIAN),
            swapLayout(word, LATIN, UKRAINIAN),
            swapLayout(word, RUSSIAN, LATIN),
            swapLayout(word, UKRAINIAN, LATIN),
        ).filter { it.isNotEmpty() }.distinct()
    }
}
