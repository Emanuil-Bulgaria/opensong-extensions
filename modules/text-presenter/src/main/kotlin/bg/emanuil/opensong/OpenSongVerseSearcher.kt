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
        var bibles = mutableListOf<File>()
        val result1 = collectBiblesFromFolder(documents, "OpenSong Scripture")
        if(result1.isFailure) {
            logger.warn { result1.exceptionOrNull()?.message ?: "Unknown error" }
        } else {
            bibles.addAll(result1.getOrThrow())
        }

        val result2 = collectBiblesFromFolder(documents, "Scripture")
        if(result2.isFailure) {
            logger.warn { result2.exceptionOrNull()?.message ?: "Unknown error" }
        } else {
            bibles.addAll(result2.getOrThrow())
        }

        if(result1.isFailure && result2.isFailure) {
            logger.error { "No bibles found" }
        }
        logger.info { "Found the following bibles ${bibles.map { it.name }}" }
        maps = bibles
            .map {
                try {
                    OpenSongXMLParser.parseScriptureXML(it)
                } catch (ex: Exception) {
                    logger.error { "Error parsing $it: $ex" }
                    return@map null
                }
            }
            .filterNotNull()
            .map { it.toVerseMap() }
    }

    fun collectBiblesFromFolder(documents: File, folderName: String): Result<List<File>> {
        val f = File(documents, folderName)
        if(!f.exists()) {
            return Result.failure(Exception("Folder $folderName not found"))
        }

        return f.listFiles()
            .filter { it.isFile && it.name.endsWith(".xml") }
            .let { Result.success(it) }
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