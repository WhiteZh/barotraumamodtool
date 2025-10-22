package dev.johnbonjour.barotraumamodtool.command.items.name

import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands

class NameCommand : NoOpCliktCommand("name") {
    init {
        subcommands(
            AddCommand(),
            StripCommand(),
        )
    }
}