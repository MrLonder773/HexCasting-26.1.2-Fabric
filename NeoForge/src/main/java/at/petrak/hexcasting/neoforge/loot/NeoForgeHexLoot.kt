package at.petrak.hexcasting.neoforge.loot

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.HexAPI.modLoc
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.common.loot.AddHexToAncientCypherFunc
import at.petrak.hexcasting.common.loot.AddPerWorldPatternToScrollFunc
import at.petrak.hexcasting.common.loot.HexLootHandler.TABLE_INJECT_AMETHYST_CLUSTER
import at.petrak.hexcasting.mixin.accessor.AccessorLootTable
import at.petrak.hexcasting.neoforge.NeoForgeHexInitializer
import net.minecraft.core.registries.Registries
import net.minecraft.resources.ResourceKey
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.storage.loot.LootDataType
import net.minecraft.world.level.storage.loot.LootPool
import net.minecraft.world.level.storage.loot.entries.LootItem
import net.minecraft.world.level.storage.loot.entries.NestedLootTable
import net.minecraft.world.level.storage.loot.functions.LootItemFunction
import net.minecraft.world.level.storage.loot.functions.LootItemFunctions
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator
import net.neoforged.neoforge.event.LootTableLoadEvent

/**
 * NeoForge 端的战利品表注入，对应 Fabric 侧的 FabricHexLootModJankery + FabricMixinReloadableServerResources。
 * Fabric 用 LootTableEvents.MODIFY 加池、用 Mixin 给紫水晶簇表挂碎片缩减函数；
 * NeoForge 统一在 LootTableLoadEvent 里完成。
 */
object NeoForgeHexLoot {
    private val FUNC_AMETHYST_SHARD_REDUCER = modLoc("amethyst_shard_reducer")
    private val RANDOM_SCROLL_TABLE = modLoc("random_scroll")
    private val RANDOM_CYPHER_TABLE = modLoc("random_cypher")

    @JvmStatic
    fun onLootTableLoad(event: LootTableLoadEvent) {
        val id = event.name
        val config = NeoForgeHexInitializer.CONFIG.server

        val pools = ArrayList<LootPool>()
        val amethystClusterTable = Blocks.AMETHYST_CLUSTER.lootTable.map { it.identifier() }.orElse(null)
        val isAmethystCluster = id == amethystClusterTable
        if (isAmethystCluster) {
            pools.add(makeAmethystInjectPool())
        } else if (id == RANDOM_SCROLL_TABLE) {
            // -1 权重 = 必出
            pools.add(makeScrollAddPool(-1))
        } else if (id == RANDOM_CYPHER_TABLE) {
            pools.add(makeCypherAddPool(1.0))
        }

        val countRange = config.scrollRangeForLootTable(id)
        if (countRange != -1) {
            pools.add(makeScrollAddPool(countRange))
        }
        if (config.shouldInjectLore(id)) {
            pools.add(makeLoreAddPool(config.loreChance()))
        }
        if (config.shouldInjectCyphers(id)) {
            pools.add(makeCypherAddPool(config.cypherChance()))
        }

        val accessor = event.table as AccessorLootTable
        if (pools.isNotEmpty()) {
            val newPools = ArrayList(accessor.`hex$getPools`())
            newPools.addAll(pools)
            accessor.`hex$setPools`(newPools)
        }

        if (isAmethystCluster) {
            val modifiers = event.registries.lookup(LootDataType.MODIFIER.registryKey()).orElse(null)
            val shardReducer = modifiers
                ?.get(ResourceKey.create(LootDataType.MODIFIER.registryKey(), FUNC_AMETHYST_SHARD_REDUCER))
                ?.map { it.value() }
                ?.orElse(null)
            if (shardReducer != null) {
                val newFuncs = ArrayList(accessor.`hex$getFunctions`())
                newFuncs.add(shardReducer)
                accessor.`hex$setFunctions`(newFuncs)
                accessor.`hex$setCompositeFunction`(LootItemFunctions.compose(newFuncs))
            } else {
                HexAPI.LOGGER.warn("{} was not found?", FUNC_AMETHYST_SHARD_REDUCER)
            }
        }
    }

    private fun makeAmethystInjectPool(): LootPool =
        LootPool.lootPool()
            .add(NestedLootTable.lootTableReference(
                ResourceKey.create(Registries.LOOT_TABLE, TABLE_INJECT_AMETHYST_CLUSTER)))
            .build()

    private fun makeScrollAddPool(range: Int): LootPool {
        val builder = LootPool.lootPool()
            .setRolls(
                if (range < 0) ConstantValue.exactly(1f)
                else UniformGenerator.between(-range.toFloat(), range.toFloat())
            )
            .add(LootItem.lootTableItem(HexItems.SCROLL_LARGE))
        val func: LootItemFunction.Builder = LootItemFunction.Builder { AddPerWorldPatternToScrollFunc(emptyList()) }
        return builder.`apply`(func).build()
    }

    private fun makeLoreAddPool(chance: Double): LootPool =
        LootPool.lootPool()
            .`when`(LootItemRandomChanceCondition.randomChance(chance.toFloat()))
            .setRolls(ConstantValue.exactly(1f))
            .add(LootItem.lootTableItem(HexItems.LORE_FRAGMENT))
            .build()

    private fun makeCypherAddPool(chance: Double): LootPool {
        val builder = LootPool.lootPool()
            .`when`(LootItemRandomChanceCondition.randomChance(chance.toFloat()))
            .setRolls(ConstantValue.exactly(1f))
            .add(LootItem.lootTableItem(HexItems.ANCIENT_CYPHER))
        val func: LootItemFunction.Builder = LootItemFunction.Builder { AddHexToAncientCypherFunc(emptyList()) }
        return builder.`apply`(func).build()
    }
}
