package dev.johnbonjour.barotraumamodtool.command.items.data

import dev.johnbonjour.barotraumamodtool.Utils
import dev.johnbonjour.barotraumamodtool.Utils.asIterable
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.w3c.dom.Element

internal class ProjectilesCommand : DataSubcommandBase("projectiles") {
    companion object {
        val getTheStrengthAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("strength")

        val getThePenetrationAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("penetration")

        val getTheStructureDamageAttribute: Element.() -> String? =
            Utils.createGetSpecificAttributeExtFunc("structuredamage")

        val getTheItemDamageAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("itemdamage")

        val getTheForceAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("force")

        val getTheTypeAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("type")

        val getTheRangeAttribute: Element.() -> String? = Utils.createGetSpecificAttributeExtFunc("range")

        val getTheSeverLimbsProbability: Element.() -> String? =
            Utils.createGetSpecificAttributeExtFunc("severlimbsprobability")

        val getTheBallastFloraDamage: Element.() -> String? =
            Utils.createGetSpecificAttributeExtFunc("ballastfloradamage")
    }

    class NoIdentifierAttributeException : Exception()

    @Serializable
    data class AfflictionRecord(val identifier: String, val strength: Double, val probability: Double) {
        companion object {
            fun tryFrom(
                element: Element,
                itemIdentifier: String? = null,
                errorMessageWriter: ((String) -> Unit)? = null
            ): AfflictionRecord? =
                if (element.nodeName.lowercase() == "affliction") {
                    try {
                        val identifier =
                            element.getTheIdentifierAttribute() ?: throw NoIdentifierAttributeException()
                        val strength = element.getTheStrengthAttribute()?.toDouble() ?: 0.0
                        val chance = element.getTheProbabilityAttribute()?.toDouble() ?: 1.0

                        AfflictionRecord(identifier, strength, chance)
                    } catch (_: NoIdentifierAttributeException) {
                        errorMessageWriter?.invoke("Affliction with no identifier found in Item ${itemIdentifier ?: "<no item identifier provided>"}")

                        null
                    } catch (_: NumberFormatException) {
                        errorMessageWriter?.invoke("Affliction with non-numeric value for numeric field found in Item ${itemIdentifier ?: "<no item identifier provided>"}")

                        null
                    }
                } else null
        }
    }

    @Serializable
    data class ExplosionRecord(
        val type: String,
        val force: Double,
        val itemDamage: Double,
        val range: Double,
        val severLimbsProbability: Double,
        val structureDamage: Double,
        val ballastFloraDamage: Double?,
        val penetration: Double,
    ) {
        companion object {
            fun tryFrom(
                element: Element,
                itemIdentifier: String? = null,
                type: String = "Explosion",
                errorMessageWriter: ((String) -> Unit)? = null
            ): ExplosionRecord? =
                if (element.nodeName.lowercase() == "explosion") {
                    try {
                        val force = element.getTheForceAttribute()?.toDouble() ?: 0.0
                        val itemDamage = element.getTheItemDamageAttribute()?.toDouble() ?: 0.0
                        val range = element.getTheRangeAttribute()?.toDouble() ?: 0.0
                        val severLimbsProbability =
                            element.getTheSeverLimbsProbability()?.toDouble() ?: 0.0
                        val structureDamage =
                            element.getTheStructureDamageAttribute()?.toDouble() ?: 0.0
                        val ballastFloraDamage = element.getTheBallastFloraDamage()?.toDouble()
                        val penetration = element.getThePenetrationAttribute()?.toDouble() ?: 0.0

                        ExplosionRecord(
                            type = type,
                            force = force,
                            itemDamage = itemDamage,
                            range = range,
                            severLimbsProbability = severLimbsProbability,
                            structureDamage = structureDamage,
                            ballastFloraDamage = ballastFloraDamage,
                            penetration = penetration,
                        )
                    } catch (_: NumberFormatException) {
                        errorMessageWriter?.invoke("Item ${itemIdentifier ?: "<no item identifier provided>"} contains explosion that has non-numerical value for numerical field")

                        null
                    }
                } else null
        }
    }

    @Serializable
    data class ProjectileRecord(
        val identifier: String,
        val afflictions: List<AfflictionRecord>,
        val penetration: Double,
        val structureDamage: Double,
        val itemDamage: Double,
        val explosions: List<ExplosionRecord>,
    ) {
        companion object {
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
                        .mapNotNull {
                            AfflictionRecord.tryFrom(
                                it,
                                itemElement.getTheIdentifierAttribute(),
                                errorMessageWriter
                            )
                        }
                        .toList()

                    val explosions: List<ExplosionRecord> = let {
                        val explosions = mutableListOf<ExplosionRecord>()

                        explosions.addAll(
                            projectileRoot.childNodes.asIterable().asSequence()
                                .mapNotNull { it as? Element }
                                .filter { it.nodeName.lowercase() == "explosion" }
                                .mapNotNull {
                                    ExplosionRecord.tryFrom(
                                        it,
                                        itemIdentifier = itemElement.getTheIdentifierAttribute(),
                                        errorMessageWriter = errorMessageWriter
                                    )
                                }
                                .toList()
                        )

                        explosions.addAll(
                            projectileRoot.childNodes.asIterable().asSequence()
                                .mapNotNull { it as? Element }
                                .filter { it.nodeName.lowercase() == "statuseffect" }
                                .flatMap { statusEffectElement ->
                                    statusEffectElement.childNodes.asIterable().asSequence()
                                        .mapNotNull { it as? Element }
                                        .mapNotNull {
                                            ExplosionRecord.tryFrom(
                                                it,
                                                itemIdentifier = itemElement.getTheIdentifierAttribute(),
                                                type = statusEffectElement.getTheTypeAttribute() ?: "",
                                                errorMessageWriter = errorMessageWriter
                                            )
                                        }
                                }
                        )

                        explosions
                    }

                    try {
                        val penetration = attackRoot.getThePenetrationAttribute()?.toDouble() ?: 0.0
                        val structureDamage = attackRoot.getTheStructureDamageAttribute()?.toDouble() ?: 0.0
                        val itemDamage = attackRoot.getTheItemDamageAttribute()?.toDouble() ?: 0.0

                        val projectileIdentifier =
                            itemElement.getTheIdentifierAttribute() ?: throw NoIdentifierAttributeException()

                        ProjectileRecord(
                            identifier = projectileIdentifier,
                            afflictions = afflictions,
                            penetration = penetration,
                            structureDamage = structureDamage,
                            itemDamage = itemDamage,
                            explosions = explosions
                        )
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