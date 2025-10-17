package dev.johnbonjour.barotraumamodtool.command.resources

import com.github.ajalt.clikt.core.CliktCommand
import com.github.ajalt.clikt.core.Context
import dev.johnbonjour.barotraumamodtool.Utils.retrieveAllResources
import dev.johnbonjour.barotraumamodtool.Utils.retrieveDocument


internal class FetchCommand : CliktCommand("fetch") {
    override fun help(context: Context): String = "Fetch all the textures and files mentioned in the xml"

    override fun run() {
        val document = retrieveDocument()
        val resources: Set<String> = document.retrieveAllResources()

        resources
            .toMutableList()
            .apply { sort() }
            .forEach { echo(it) }
    }
}