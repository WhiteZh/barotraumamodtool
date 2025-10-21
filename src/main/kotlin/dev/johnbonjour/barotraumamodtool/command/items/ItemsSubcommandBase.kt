package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.flag
import com.github.ajalt.clikt.parameters.options.help
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.boolean
import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.BadFormatException
import dev.johnbonjour.barotraumamodtool.Utils.importAndAppendNode
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import dev.johnbonjour.barotraumamodtool.command.ToolSubcommandBase
import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node

internal abstract class ItemsSubcommandBase(name: String) : ToolSubcommandBase(name) {
    companion object {
        val getTheIdentifierAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("identifier")
    }

    val isScanOverride: Boolean by option("--scan-override").flag()
        .help("If set, scan for <Item> under `<document>/<Items>/<Override>`, otherwise under `<document>/<Items>`")

    fun Document.retrieveAppropriateRoot(): Node {
        val itemsNode = childNodes?.asIterable()?.find { it.nodeName.lowercase() == "items" }

        val root =
            if (isScanOverride) {
                itemsNode?.childNodes?.asIterable()?.find { it.nodeName.lowercase() == "override" }
            } else {
                itemsNode
            }

        return root ?: throw BadFormatException(if (isScanOverride) "Cannot find <Override> at second layer under <Items>!" else "Cannot find <Items> at top layer!")
    }

    fun Document.importAndAppendAppropriateRoot(originalDocument: Document): Node {
        val originalRoot = originalDocument.retrieveAppropriateRoot()

        val newRoot =
            if (isScanOverride) {
                val newItemsNode = importAndAppendNode(originalRoot.parentNode, false)
                val newRoot = newItemsNode.importAndAppendNode(originalRoot, false)

                newRoot
            } else {
                importAndAppendNode(originalRoot, false)
            }

        return newRoot
    }
}