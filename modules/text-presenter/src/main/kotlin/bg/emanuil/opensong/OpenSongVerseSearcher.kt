package bg.emanuil.opensong

import io.github.oshai.kotlinlogging.KotlinLogging
import java.io.File

class OpenSongVerseSearcher(documents: File) {

    companion object {
        fun sanitizeTerm(term: String): String {
            val trimmed = term.trim()
            return if(!trimmed.isBlank() && trimmed[0].isDigit()) {
                trimmed.substring(trimmed.indexOf(" ") + 1)
            } else {
                trimmed
            }
        }
    }

    private val logger = KotlinLogging.logger {}

    val maps: List<Map<String, String>>

    init {
        var f = File(documents, "OpenSong Scripture")
        if(!f.exists()) {
            f = File(documents, "Scripture")
        }
        val bibles = f.listFiles().filter { it.isFile && it.name.endsWith(".xml") }
        logger.info { "Found the following bibles ${bibles.map { it.name }}" }
        maps = bibles
            .map { OpenSongXMLParser.parseScriptureXML(it) }
            .map { it.toVerseMap() }
    }

    operator fun invoke(term: String): String? {
        val sanitizedTerm = sanitizeTerm(term)
        logger.debug { "Term: $sanitizedTerm" }
        for(map in maps) {
            map[sanitizedTerm]?.let {
                logger.debug { "Term result: $it" }
                return it
            }
        }
        logger.debug { "Term result: null" }
        return null
    }
}