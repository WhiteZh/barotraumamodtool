package dev.johnbonjour.barotraumamodtool

import org.w3c.dom.Document
import org.w3c.dom.Element
import org.w3c.dom.Node
import org.w3c.dom.NodeList
import java.io.StringWriter
import javax.xml.parsers.DocumentBuilder
import javax.xml.parsers.DocumentBuilderFactory
import javax.xml.transform.Transformer
import javax.xml.transform.TransformerFactory
import javax.xml.transform.dom.DOMSource
import javax.xml.transform.stream.StreamResult

object Utils {
    val documentBuilder: DocumentBuilder = DocumentBuilderFactory
        .newInstance()
        .newDocumentBuilder()

    val transformer: Transformer = TransformerFactory
        .newInstance()
        .newTransformer()

    class BadFormatException(override val message: String = "Unexpected xml format!") : Exception(message)

    class WtfException : Exception("wtf")

    sealed interface XMLResource {
        val resource: String

        data class Texture(override val resource: String) : XMLResource

        data class File(override val resource: String) : XMLResource
    }

    fun retrieveDocument(): Document = documentBuilder.parse(System.`in`)

    fun Document.transformToString(): String = StringWriter()
        .also { writer -> transformer.transform(DOMSource(this), StreamResult(writer)) }
        .toString()

    fun Document.retrieveAllResourcesWithElements(): Map<XMLResource, List<Element>> =
        retrieveThisAndAllChildNodes()
            .asSequence()
            .mapNotNull { it as? Element }
            .fold(mutableMapOf<XMLResource, MutableList<Element>>()) { map, element ->
                val texture: String? = element.getTheTextureAttribute()
                val file: String? = element.getTheFileAttribute()

                if (texture != null) {
                    val textureResource = XMLResource.Texture(texture)
                    map.getOrPut(textureResource) { mutableListOf() }.add(element)
                }
                if (file != null) {
                    val fileResource = XMLResource.File(file)
                    map.getOrPut(fileResource) { mutableListOf() }.add(element)
                }

                map
            }

    fun Document.retrieveAllResources(): Set<String> = retrieveThisAndAllChildNodes()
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

    fun NodeList.toList(): List<Node> =
        (0 until length)
            .map { i -> item(i) }

    fun NodeList.iterator(): Iterator<Node> = object : Iterator<Node> {
        private var i = 0

        override fun next(): Node = item(i++)

        override fun hasNext(): Boolean = i < length
    }

    fun NodeList.toIterable(): Iterable<Node> = Iterable { this.iterator() }

    fun Node.retrieveThisAndAllChildNodes(buffer: MutableList<Node>) {
        buffer.add(this)

        childNodes.iterator()
            .forEach { node -> node.retrieveThisAndAllChildNodes(buffer) }
    }

    fun Node.retrieveThisAndAllChildNodes(): List<Node> {
        val buffer = mutableListOf<Node>()
        retrieveThisAndAllChildNodes(buffer)
        return buffer
    }

    fun Node.importAndAppendNode(node: Node, deep: Boolean): Node {
        val node: Node = (ownerDocument ?: (this as? Document ?: throw WtfException())).importNode(node, deep)
        appendChild(node)

        return node
    }

    fun Element.getAttributeOrNull(name: String): String? = getAttribute(name).ifEmpty { null }

    fun Element.getTheTextureAttribute(): String? = getAttributeOrNull("texture") ?: getAttributeOrNull("Texture")

    fun Element.getTheFileAttribute(): String? = getAttributeOrNull("file") ?: getAttributeOrNull("File")
}