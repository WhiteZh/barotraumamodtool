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

        val identifiers: List<String> = root.childNodes.asIterable().asSequence()
            .mapNotNull { node -> node as? Element }
            .fold(mutableListOf<String>()) { acc, element ->
                val identifier = element.getTheIdentifierAttribute()

                if (identifier != null) {
                    acc.add(identifier)
                }

                acc
            }
            .apply { sort() }

        echo(identifiers.joinToString("\n"))
    }
}