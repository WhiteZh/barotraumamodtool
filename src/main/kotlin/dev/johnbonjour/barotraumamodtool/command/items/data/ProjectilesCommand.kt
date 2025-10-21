package dev.johnbonjour.barotraumamodtool.command.items.data

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.w3c.dom.Element

internal class ProjectilesCommand : DataSubcommandBase("projectiles") {
    companion object {
        val getThePenetrationAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("penetration")

        val getTheStructureDamageAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("structuredamage")

        val getTheItemDamageAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("itemdamage")
    }

    @Serializable
    data class ProjectileRecord(
        val identifier: String,
        val afflictions: List<AfflictionRecord>,
        val penetration: Double,
        val structureDamage: Double,
        val itemDamage: Double
    ) {
        companion object {
            private class NoIdentifierAttributeException : Exception()

            fun tryFrom(itemElement: Element, errorMessageWriter: ((String) -> Unit)? = null): ProjectileRecord? {
                val projectileRoot = itemElement.childNodes.asIterable().asSequence()
                    .mapNotNull { it as? Element }
                    .find { it.nodeName.lowercase() == "projectile" }
                val attackRoot = projectileRoot?.run {
                    childNodes.asIterable().asSequence()
                        .mapNotNull { it as? Element }
                        .find { it.nodeName.lowercase() == "attack" }
                }

                return attackRoot?.let { attackRoot ->
                    val afflictions: List<AfflictionRecord> = attackRoot.childNodes.asIterable().asSequence()
                        .mapNotNull { it as? Element }
                        .filter { it.nodeName.lowercase() == "affliction" }
                        .withIndex()
                        .mapNotNull { (index, element) ->
                            val attributePath =
                                "<Projectile: ${itemElement.getTheIdentifierAttribute()}>/<Attack>/<Affliction: [${index}]>"

                            try {
                                val identifier =
                                    element.getTheIdentifierAttribute() ?: throw NoIdentifierAttributeException()
                                val strength = element.getTheStrengthAttribute()?.toDouble() ?: 0.0
                                val chance = element.getTheChanceAttribute()?.toDouble() ?: 1.0

                                AfflictionRecord(identifier, strength, chance)
                            } catch (_: NoIdentifierAttributeException) {
                                errorMessageWriter?.invoke("Affliction with no identifier found: $attributePath")

                                null
                            } catch (_: NumberFormatException) {
                                errorMessageWriter?.invoke("Affliction with non-numeric value for numeric field found: $attributePath")

                                null
                            }
                        }
                        .toList()

                    try {
                        val penetration = attackRoot.getThePenetrationAttribute()?.toDouble() ?: 0.0
                        val structureDamage = attackRoot.getTheStructureDamageAttribute()?.toDouble() ?: 0.0
                        val itemDamage = attackRoot.getTheItemDamageAttribute()?.toDouble() ?: 0.0

                        val projectileIdentifier = itemElement.getTheIdentifierAttribute() ?: throw NoIdentifierAttributeException()

                        ProjectileRecord(projectileIdentifier, afflictions, penetration, structureDamage, itemDamage)
                    } catch (_: NumberFormatException) {
                        errorMessageWriter?.invoke("Projectile with non-numeric value for numeric field found: identifier = ${itemElement.getTheIdentifierAttribute()}")

                        null
                    } catch (_: NoIdentifierAttributeException) {
                        errorMessageWriter?.invoke("Projectile with no identifier found")

                        null
                    }
                }
            }
        }
    }

    override fun run() {
        val document = Utils.retrieveDocument()
        val documentRoot = document.retrieveAppropriateRoot()

        val projectileRecords = documentRoot.childNodes.asIterable().asSequence()
            .mapNotNull { it as? Element }
            .mapNotNull { ProjectileRecord.tryFrom(it, this::echoError) }
            .toList()

        val jsonResult = Json.encodeToString(projectileRecords)

        echo(jsonResult)
    }
}