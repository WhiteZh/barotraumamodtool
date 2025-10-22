package dev.johnbonjour.barotraumamodtool.command.items.names

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import dev.johnbonjour.barotraumamodtool.Utils.transformToString
import org.w3c.dom.Element

internal class AddCommand : NamesSubcommandBase("add") {

    fun autofillNamesFromIdentifiers(elements: Sequence<Element>) {
        elements.forEach { element ->
            val identifier = element.getTheIdentifierAttribute()
            val originalName = element.getTheNameAttribute() ?: ""

            if (identifier != null && originalName.isEmpty()) {
                val name = "__${identifier}__"

                element.setAttribute("name", name)
            }
        }
    }

    override fun run() {
        val document = Utils.retrieveDocument()
        val root = document.retrieveAppropriateRoot()

        autofillNamesFromIdentifiers(
            root.childNodes.asIterable().asSequence().mapNotNull { it as? Element }
        )

        echo(document.transformToString())
    }

}