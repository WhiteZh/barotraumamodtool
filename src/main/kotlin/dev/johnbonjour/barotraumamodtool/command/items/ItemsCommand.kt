package dev.johnbonjour.barotraumamodtool.command.items

import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands
import dev.johnbonjour.barotraumamodtool.command.items.data.DataCommand
import dev.johnbonjour.barotraumamodtool.command.items.names.NamesCommand

internal class ItemsCommand : NoOpCliktCommand("items") {
    init {
        subcommands(
            FilterCommand(),
            IdentifiersCommand(),
            SelectCommand(),
            DataCommand(),
            NamesCommand(),
        )
    }
}