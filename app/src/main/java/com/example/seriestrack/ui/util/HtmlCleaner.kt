package com.example.seriestrack.ui.util

/**
 * Transforme la description HTML renvoyée par l'API en texte brut lisible.
 *
 * Les sauts de ligne `<br>` et les fins de paragraphe sont conservés,
 * toutes les autres balises sont supprimées et les entités HTML décodées.
 * Code en Kotlin pur (sans classe Android) : il est testé unitairement.
 */
object HtmlCleaner {

    private val lineBreak = Regex("(?i)<br\\s*/?>")
    private val paragraphEnd = Regex("(?i)</p\\s*>")
    private val anyTag = Regex("<[^>]*>")
    private val numericEntity = Regex("&#(x?)([0-9a-fA-F]+);")
    private val horizontalSpaces = Regex("[ \\t\\u00A0]+")
    private val spacesAroundNewline = Regex(" *\\n *")
    private val blankLines = Regex("\\n{3,}")

    private val namedEntities = mapOf(
        "&nbsp;" to " ",
        "&quot;" to "\"",
        "&apos;" to "'",
        "&lt;" to "<",
        "&gt;" to ">",
        "&hellip;" to "…",
        "&ndash;" to "–",
        "&mdash;" to "—",
        "&rsquo;" to "’",
        "&lsquo;" to "‘",
        "&rdquo;" to "”",
        "&ldquo;" to "“",
    )

    fun clean(html: String?): String {
        if (html.isNullOrBlank()) return ""
        var text = html.replace("\r\n", "\n").replace('\r', '\n')
        text = lineBreak.replace(text, "\n")
        text = paragraphEnd.replace(text, "\n\n")
        text = anyTag.replace(text, "")
        text = decodeEntities(text)
        text = horizontalSpaces.replace(text, " ")
        text = spacesAroundNewline.replace(text, "\n")
        text = blankLines.replace(text, "\n\n")
        return text.trim()
    }

    private fun decodeEntities(input: String): String {
        var text = numericEntity.replace(input) { match ->
            val isHex = match.groupValues[1].isNotEmpty()
            val code = match.groupValues[2].toIntOrNull(if (isHex) 16 else 10)
            if (code != null && Character.isValidCodePoint(code)) {
                String(Character.toChars(code))
            } else {
                match.value
            }
        }
        namedEntities.forEach { (entity, value) -> text = text.replace(entity, value) }
        // &amp; en dernier pour ne pas décoder deux fois "&amp;lt;"
        return text.replace("&amp;", "&")
    }
}
