package dev.johnbonjour.barotraumamodtool.command.resources

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.convert
import com.github.ajalt.clikt.parameters.arguments.help
import com.github.ajalt.clikt.parameters.types.file
import dev.johnbonjour.barotraumamodtool.Utils.retrieveDocument
import dev.johnbonjour.barotraumamodtool.Utils.retrieveThisAndAllChildNodes
import dev.johnbonjour.barotraumamodtool.Utils.transformToString
import kotlinx.serialization.json.Json
import org.w3c.dom.Element
import kotlin.sequences.forEach


internal class ReplaceCommand : CliktCommand("replace") {
    val keyValueJson: Map<String, String> by argument("map-location").file()
        .convert { file -> Json.decodeFromString<Map<String, String>>(file.readText()) }
        .help("The path to a json file of a single map with keys being the original resource paths and their corresponding values being the new resource paths")

    override fun help(context: Context): String = "Replace some resource paths with new ones"

    override fun run() {
        val document = retrieveDocument()
        document.retrieveThisAndAllChildNodes()
            .asSequence()
            .mapNotNull { it as? Element }
            .forEach { element ->
                val texture: String = element.getAttribute("texture")
                val file: String = element.getAttribute("file")

                if (texture in keyValueJson) {
                    element.setAttribute("texture", keyValueJson[texture])
                }
                if (file in keyValueJson) {
                    element.setAttribute("file", keyValueJson[file])
                }
            }

        echo(document.transformToString())
    }
}