package dev.johnbonjour.barotraumamodtool.command

import com.github.ajalt.clikt.core.Context
import com.github.ajalt.clikt.core.NoOpCliktCommand
import com.github.ajalt.clikt.core.subcommands
import com.github.ajalt.clikt.parameters.options.versionOption
import dev.johnbonjour.barotraumamodtool.BuildConfig
import dev.johnbonjour.barotraumamodtool.command.items.ItemsCommand
import dev.johnbonjour.barotraumamodtool.command.resources.ResourcesCommand

class ToolCommand : NoOpCliktCommand() {
    init {
        versionOption(BuildConfig.APP_VERSION)

        subcommands(ItemsCommand(), ResourcesCommand())
    }

    override fun help(context: Context): String = """
        Input should be in xml format and piped into the program.
        There should be exactly one element each layer until the layer of a group of <Item> is met.
        """.trimIndent()
}