package dev.johnbonjour.barotraumamodtool.command.items.name

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.command.items.ItemsSubcommandBase
import org.w3c.dom.Element

abstract class NameSubcommandBase(name: String) : ItemsSubcommandBase(name) {
    companion object {
        val getTheNameAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("name")

        val getTheNameAttributeWithName: Element.() -> Pair<String, String>? = Utils.createGetSpecificAttributeWithNameExtFunc("name")
    }
}