package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands

internal class ItemsCommand : NoOpCliktCommand("items") {
    init {
        subcommands(FilterCommand(), IdentifiersCommand(), SelectCommand())
    }
}