package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.parameters.arguments.argument
import com.github.ajalt.clikt.parameters.arguments.convert
import com.github.ajalt.clikt.parameters.arguments.help
import dev.johnbonjour.barotraumamodtool.Utils.documentBuilder
import dev.johnbonjour.barotraumamodtool.Utils.importAndAppendNode
import dev.johnbonjour.barotraumamodtool.Utils.retrieveDocument
import dev.johnbonjour.barotraumamodtool.Utils.toList
import dev.johnbonjour.barotraumamodtool.Utils.transformToString
import org.w3c.dom.Document

internal class FilterCommand : ItemsSubcommandBase("filter") {
    val property: String by argument().convert { it.trim() }
        .help("The tag name of the child node that a qualified <Item> must have")

    override fun help(context: Context): String = "Filter away all <Item> except those who has <property>"

    override fun run() {
        val document = retrieveDocument()
        val root = document.retrieveAppropriateRoot()

        val qualifiedItems = root.childNodes.toList()
            .filter { node -> node.childNodes.toList().any { node -> node.nodeName == property } }

        val newDocument: Document = let {
            val newDocument = documentBuilder.newDocument()
            val newRoot = newDocument.importAndAppendAppropriateRoot(document)
            qualifiedItems.forEach { node -> newRoot.importAndAppendNode(node, true) }

            newDocument
        }

        echo(newDocument.transformToString())
    }
}