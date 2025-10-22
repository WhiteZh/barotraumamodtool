package dev.johnbonjour.barotraumamodtool.command

import com.github.ajalt.clikt.core.CliktCommand

abstract class ToolSubcommandBase(name: String): CliktCommand(name) {

    fun echoError(message: String) = echo(message, err = true)
}