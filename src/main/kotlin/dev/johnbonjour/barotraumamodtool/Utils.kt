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
    val validAttributeNameModifiers =
        listOf<(String) -> String>(String::lowercase, String::uppercase, String::capitalize)

    fun createGetSpecificAttributeExtFunc(attribute: String): Element.() -> String? = object : (Element) -> String? {
        val validAttributeNames = validAttributeNameModifiers.map { it(attribute) }

        override fun invoke(element: Element): String? = validAttributeNames
            .fold(null) { acc, attribute -> acc ?: element.getAttributeOrNull(attribute) }
    }

    /**
     * @return `(attributeValue, attributeName)`
     */
    fun createGetSpecificAttributeWithNameExtFunc(attribute: String): Element.() -> Pair<String, String>? = object : (Element) -> Pair<String, String>? {
        val validAttributeNames = validAttributeNameModifiers.map { it(attribute) }

        override fun invoke(element: Element): Pair<String, String>? = validAttributeNames
            .fold(null) { acc, attribute -> acc ?: element.getAttributeOrNull(attribute)?.to(attribute) }
    }

    val documentBuilder: DocumentBuilder = DocumentBuilderFactory
        .newInstance()
        .newDocumentBuilder()

    val transformer: Transformer = TransformerFactory
        .newInstance()
        .newTransformer()

    class BadFormatException(override val message: String = "Unexpected xml format!") : Exception(message)

    class WtfException : AssertionError("wtf")

    fun retrieveDocument(): Document = documentBuilder.parse(System.`in`)

    fun Document.transformToString(): String = StringWriter()
        .also { writer -> transformer.transform(DOMSource(this), StreamResult(writer)) }
        .toString()

    fun NodeList.toList(): List<Node> =
        (0 until length)
            .map { i -> item(i) }

    fun NodeList.iterator(): Iterator<Node> = object : Iterator<Node> {
        private var i = 0

        override fun next(): Node = item(i++)

        override fun hasNext(): Boolean = i < length
    }

    fun NodeList.asIterable(): Iterable<Node> = Iterable { this.iterator() }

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
}