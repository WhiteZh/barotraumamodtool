package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.convert
import com.github.ajalt.clikt.parameters.arguments.help
import com.github.ajalt.clikt.parameters.types.file
import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import dev.johnbonjour.barotraumamodtool.Utils.importAndAppendNode
import dev.johnbonjour.barotraumamodtool.Utils.transformToString
import kotlinx.serialization.json.Json
import org.w3c.dom.Document
import org.w3c.dom.Element

internal class SelectCommand : ItemsSubcommandBase("select") {
    val selectedIdentifiers: Set<String> by argument("list-location").file()
        .convert { file -> Json.decodeFromString<Set<String>>(file.readText()) }
        .help("The path to a json file of a single list containing the selected identifiers")

    override fun help(context: Context): String =
        "Select items whose identifiers appear in <list-location>."

    override fun run() {
        val document = Utils.retrieveDocument()
        val root = document.retrieveAppropriateRoot()

        val selectedItems = root.childNodes.asIterable().asSequence()
            .mapNotNull { it as? Element }
            .filter { it.nodeName.lowercase() == "item" }
            .filter { it.getTheIdentifierAttribute() in selectedIdentifiers }
            .toList()

        val newDocument: Document = let {
            val newDocument: Document = Utils.documentBuilder.newDocument()
            val newRoot = newDocument.importAndAppendAppropriateRoot(document)

            selectedItems.forEach { newRoot.importAndAppendNode(it, true) }

            newDocument
        }

        println(newDocument.transformToString())
    }
}
