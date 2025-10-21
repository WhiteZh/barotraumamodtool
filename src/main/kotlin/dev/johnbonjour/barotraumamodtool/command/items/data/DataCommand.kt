package dev.johnbonjour.barotraumamodtool.command.items.data

import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands

class DataCommand : NoOpCliktCommand("data") {
    init {
        subcommands(ProjectilesCommand())
    }

    override fun help(context: Context): String =
        "Retrieve a specific kind of data. Result is written to stdout in json form."
}