package dev.johnbonjour.barotraumamodtool.command.items.names

import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands

class NamesCommand : NoOpCliktCommand("names") {
    init {
        subcommands(
            AddCommand(),
            StripCommand(),
        )
    }
}