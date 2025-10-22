package dev.johnbonjour.barotraumamodtool.command.items.names

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import dev.johnbonjour.barotraumamodtool.Utils.transformToString
import org.w3c.dom.Element

internal class StripCommand : NamesSubcommandBase("strip") {

    fun stripGeneratedNames(elements: Sequence<Element>) {
        elements.forEach { element ->
            val nameAttributeWithName = element.getTheNameAttributeWithName()

            if (nameAttributeWithName != null) {
                val (name, nameAttributeName) = nameAttributeWithName

                if (name.length > 4 && name.startsWith("__") && name.endsWith("__")) {
                    element.removeAttribute(nameAttributeName)
                }
            }
        }
    }

    override fun run() {
        val document = Utils.retrieveDocument()
        val root = document.retrieveAppropriateRoot()

        stripGeneratedNames(
            root.childNodes.asIterable().asSequence().mapNotNull { it as? Element }
        )

        echo(document.transformToString())
    }
}