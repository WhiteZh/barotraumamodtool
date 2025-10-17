package dev.johnbonjour.barotraumamodtool.command.resources

import com.github.ajalt.clikt.core.CliktCommand
import dev.johnbonjour.barotraumamodtool.Utils.getAttributeOrNull
import org.w3c.dom.Element

internal abstract class ResourcesSubcommandBase(name: String) : CliktCommand(name) {
    companion object {
        val validAttributeNameModifiers =
            listOf<(String) -> String>(String::lowercase, String::uppercase, String::capitalize)

        val validTextureAttributeNames = validAttributeNameModifiers
            .map { it("texture") }

        val validFileAttributeNames = validAttributeNameModifiers
            .map { it("file") }

        fun Element.getTheTextureAttribute(): String? = validTextureAttributeNames
            .fold(null) { acc, attribute -> acc ?: getAttributeOrNull(attribute) }

        fun Element.getTheFileAttribute(): String? = validFileAttributeNames
            .fold(null) { acc, attribute -> acc ?: getAttributeOrNull(attribute) }
    }
}