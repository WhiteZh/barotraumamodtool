package dev.johnbonjour.barotraumamodtool.command.resources

import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands

class ResourcesCommand : NoOpCliktCommand("resources") {
    init {
        subcommands(FetchCommand(), ReplaceCommand())
    }
}