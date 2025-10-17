package dev.johnbonjour.barotraumamodtool.command.resources

import com.github.ajalt.clikt.core.Context
import dev.johnbonjour.barotraumamodtool.Utils.retrieveDocument
import dev.johnbonjour.barotraumamodtool.Utils.retrieveThisAndAllChildNodes
import org.w3c.dom.Element


internal class FetchCommand : ResourcesSubcommandBase("fetch") {
    override fun help(context: Context): String = "Fetch all the textures and files mentioned in the xml"

    override fun run() {
        val document = retrieveDocument()
        val resources: Set<String> = document
            .retrieveThisAndAllChildNodes()
            .asSequence()
            .mapNotNull { it as? Element }
            .fold(mutableSetOf()) { set, element ->
                val texture: String? = element.getTheTextureAttribute()
                val file: String? = element.getTheFileAttribute()

                if (texture != null) {
                    set.add(texture)
                }
                if (file != null) {
                    set.add(file)
                }

                set
            }

        resources
            .toMutableList()
            .apply { sort() }
            .forEach { echo(it) }
    }
}