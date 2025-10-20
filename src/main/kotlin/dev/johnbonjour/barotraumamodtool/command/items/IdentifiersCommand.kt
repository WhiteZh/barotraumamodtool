package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.Context
import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import org.w3c.dom.Element

internal class IdentifiersCommand : ItemsSubcommandBase("identifiers") {

    override fun help(context: Context): String =
        "Print, one per line, the identifiers of each item within the document."

    override fun run() {
        val document = Utils.retrieveDocument()
        val root = document.retrieveAppropriateRoot()

        val output = root.childNodes.asIterable().asSequence()
            .mapNotNull { node -> node as? Element }
            .mapNotNull { it.getTheIdentifierAttribute() }
            .sorted()
            .joinToString("\n")

        echo(output)
    }
}