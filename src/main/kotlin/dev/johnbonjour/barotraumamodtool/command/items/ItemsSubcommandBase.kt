package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.parameters.options.default
import com.github.ajalt.clikt.parameters.options.help
import com.github.ajalt.clikt.parameters.options.option
import com.github.ajalt.clikt.parameters.types.int
import dev.johnbonjour.barotraumamodtool.Utils.BadFormatException
import dev.johnbonjour.barotraumamodtool.Utils.importAndAppendNode
import org.w3c.dom.Document
import org.w3c.dom.Node

abstract class ItemsSubcommandBase : CliktCommand {
    constructor() : super()
    constructor(name: String) : super(name)

    val depth: Int by option().int().default(1)
        .help("Layers of parents until <Item>; should be >= 1; defaults to 1")

    fun generateNotEnoughDepthException(): BadFormatException =
        BadFormatException("The document does not meet the specified depth requirement!")

    fun retrieveAppropriateRoot(document: Document): Node {
        var root: Node = document
        repeat(depth) {
            root = root.firstChild ?: throw generateNotEnoughDepthException()
        }

        return root
    }

    fun appendAppropriateRoot(newDocument: Document, originalDocument: Document): Node {
        var firstChild: Node = originalDocument
        var newRoot: Node = newDocument
        repeat(depth) {
            firstChild = firstChild.firstChild ?: throw generateNotEnoughDepthException()
            newRoot = newRoot.importAndAppendNode(firstChild, false)
        }

        return newRoot
    }
}