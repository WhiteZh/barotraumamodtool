package dev.johnbonjour.barotraumamodtool.command.items.data

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.command.items.ItemsSubcommandBase
import kotlinx.serialization.Serializable
import org.w3c.dom.Element

internal abstract class DataSubcommandBase(name: String) : ItemsSubcommandBase(name) {

    companion object {

        val getTheStrengthAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("strength")

        val getTheProbabilityAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("probability")
    }
}