package dev.johnbonjour.barotraumamodtool

import com.github.ajalt.clikt.core.main
import dev.johnbonjour.barotraumamodtool.command.ToolCommand

fun main(args: Array<String>) {
    val toolCommand = ToolCommand()

    toolCommand.main(args)
}