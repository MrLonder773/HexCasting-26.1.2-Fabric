package at.petrak.hexcasting.neoforge

import at.petrak.hexcasting.api.HexAPI
import at.petrak.hexcasting.api.HexAPI.modLoc
import at.petrak.hexcasting.api.advancements.HexAdvancementTriggers
import at.petrak.hexcasting.api.mod.HexStatistics
import at.petrak.hexcasting.common.blocks.behavior.HexComposting
import at.petrak.hexcasting.common.blocks.behavior.HexStrippables
import at.petrak.hexcasting.common.casting.PatternRegistryManifest
import at.petrak.hexcasting.common.command.PatternResLocArgument
import at.petrak.hexcasting.neoforge.attachment.NeoForgeHexAttachments
import at.petrak.hexcasting.common.casting.actions.spells.OpFlight
import at.petrak.hexcasting.common.casting.actions.spells.great.OpAltiora
import at.petrak.hexcasting.common.entities.HexEntities
import at.petrak.hexcasting.common.items.ItemJewelerHammer
import at.petrak.hexcasting.common.lib.HexAttributes
import at.petrak.hexcasting.common.lib.HexBlockEntities
import at.petrak.hexcasting.common.lib.HexBlocks
import at.petrak.hexcasting.common.lib.HexBlockSetTypes
import at.petrak.hexcasting.common.lib.HexCreativeTabs
import at.petrak.hexcasting.common.lib.HexItemHolderHandlers
import at.petrak.hexcasting.common.lib.HexItems
import at.petrak.hexcasting.common.lib.HexLootFunctions
import at.petrak.hexcasting.common.lib.HexMobEffects
import at.petrak.hexcasting.common.lib.HexParticles
import at.petrak.hexcasting.common.lib.HexPotions
import at.petrak.hexcasting.common.lib.HexRegistries
import at.petrak.hexcasting.common.lib.HexSounds
import at.petrak.hexcasting.common.lib.hex.HexActions
import at.petrak.hexcasting.common.lib.hex.HexArithmetics
import at.petrak.hexcasting.common.lib.hex.HexContinuationTypes
import at.petrak.hexcasting.common.lib.hex.HexEvalSounds
import at.petrak.hexcasting.common.lib.hex.HexIotaTypes
import at.petrak.hexcasting.common.lib.hex.HexSpecialHandlers
import at.petrak.hexcasting.common.misc.AkashicTreeGrower
import at.petrak.hexcasting.common.misc.BrainsweepingEvents
import at.petrak.hexcasting.common.misc.PlayerPositionRecorder
import at.petrak.hexcasting.common.misc.RegisterMisc
import at.petrak.hexcasting.common.recipe.HexRecipeStuffRegistry
import at.petrak.hexcasting.interop.HexInterop
import at.petrak.hexcasting.neoforge.network.NeoForgePacketHandler
import at.petrak.hexcasting.neoforge.registry.NeoForgeHexRegistries
import at.petrak.hexcasting.xplat.IXplatAbstractions
import net.minecraft.commands.synchronization.ArgumentTypeInfos
import net.minecraft.commands.synchronization.SingletonArgumentInfo
import net.minecraft.core.Registry
import net.minecraft.core.registries.Registries
import net.minecraft.resources.Identifier
import net.minecraft.resources.ResourceKey
import net.minecraft.world.InteractionResult
import net.minecraft.world.entity.EntityType
import net.minecraft.world.entity.player.Player
import net.minecraft.world.level.block.state.properties.BlockSetType
import net.neoforged.bus.api.IEventBus
import net.neoforged.fml.ModContainer
import net.neoforged.fml.common.Mod
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent
import net.neoforged.neoforge.common.NeoForge
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent
import net.neoforged.neoforge.event.RegisterCommandsEvent
import net.neoforged.neoforge.event.server.ServerStartedEvent
import net.neoforged.neoforge.event.tick.LevelTickEvent
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent
import net.neoforged.neoforge.event.server.ServerStartingEvent
import net.neoforged.neoforge.registries.NeoForgeRegistries
import net.neoforged.neoforge.registries.RegisterEvent
import java.util.function.BiConsumer

@Mod(HexAPI.MOD_ID)
class NeoForgeHexInitializer(modBus: IEventBus, modContainer: ModContainer) {
    init {
        CONFIG = NeoForgeHexConfig.setup()

        // 自定义注册表必须先建立，后续 Common 的类初始化才能拿到它们。
        NeoForgeHexRegistries.attach(modBus)
        NeoForgePacketHandler.init(modBus)

        modBus.addListener(RegisterEvent::class.java, ::onRegister)
        modBus.addListener(FMLCommonSetupEvent::class.java) { commonSetup() }
        modBus.addListener(EntityAttributeModificationEvent::class.java, ::onAttributeModification)
        modBus.addListener(BuildCreativeModeTabContentsEvent::class.java, ::onBuildCreativeTab)

        if (net.neoforged.fml.loading.FMLEnvironment.getDist().isClient) {
            at.petrak.hexcasting.neoforge.client.NeoForgeClientSetup.register(modBus)
        }

        registerGameEvents()
    }

    private fun onRegister(event: RegisterEvent) {
        when (event.registryKey) {
            Registries.SOUND_EVENT -> HexSounds.registerSounds(bind(event, Registries.SOUND_EVENT))
            Registries.BLOCK -> {
                HexBlocks.registerBlocks(bind(event, Registries.BLOCK))
            }
            Registries.ITEM -> {
                HexBlocks.registerBlockItems(bind(event, Registries.ITEM))
                HexItems.registerItems(bind(event, Registries.ITEM))
            }
            Registries.BLOCK_ENTITY_TYPE -> {
                HexBlockEntities.registerTiles(bind(event, Registries.BLOCK_ENTITY_TYPE))
            }
            Registries.CREATIVE_MODE_TAB ->
                HexCreativeTabs.registerCreativeTabs(bind(event, Registries.CREATIVE_MODE_TAB))
            Registries.ENTITY_TYPE -> HexEntities.registerEntities(bind(event, Registries.ENTITY_TYPE))

            Registries.MOB_EFFECT -> HexMobEffects.register(bind(event, Registries.MOB_EFFECT))
            Registries.POTION -> HexPotions.register(bind(event, Registries.POTION))
            Registries.PARTICLE_TYPE -> HexParticles.registerParticles(bind(event, Registries.PARTICLE_TYPE))
            // 26.1 的进度触发器是普通注册表条目。这里不注册的话，引用 hexcasting:overcast /
            // spend_media / fail_great_spell 的进度文件会在数据包加载时解析失败并被丢弃，
            // 表现为「吃过媒质立方后指南书仍有条目锁着」。
            Registries.TRIGGER_TYPE -> HexAdvancementTriggers.registerTriggers()
            Registries.RECIPE_SERIALIZER ->
                HexRecipeStuffRegistry.registerSerializers(bind(event, Registries.RECIPE_SERIALIZER))
            Registries.RECIPE_TYPE -> HexRecipeStuffRegistry.registerTypes(bind(event, Registries.RECIPE_TYPE))
            Registries.COMMAND_ARGUMENT_TYPE ->
                event.register(Registries.COMMAND_ARGUMENT_TYPE, modLoc("pattern_res_loc")) { PATTERN_ARG_INFO }
            NeoForgeRegistries.Keys.ATTACHMENT_TYPES -> {
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("flight")) {
                    NeoForgeHexAttachments.FLIGHT
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("sentinel")) {
                    NeoForgeHexAttachments.SENTINEL
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("altiora")) {
                    NeoForgeHexAttachments.ALTIORA
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("pigment")) {
                    NeoForgeHexAttachments.PIGMENT
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("staffcast_image")) {
                    NeoForgeHexAttachments.STAFFCAST_IMAGE
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("patterns")) {
                    NeoForgeHexAttachments.PATTERNS
                }
                event.register(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, modLoc("brainswept")) {
                    NeoForgeHexAttachments.BRAINSWEPT
                }
            }
            Registries.LOOT_FUNCTION_TYPE ->
                HexLootFunctions.registerSerializers(bind(event, Registries.LOOT_FUNCTION_TYPE))

            Registries.CUSTOM_STAT -> HexStatistics.register()
            HexRegistries.ACTION -> {
                HexActions.register(bind(event, HexRegistries.ACTION))
            }
            HexRegistries.IOTA_TYPE -> {
                HexIotaTypes.registerTypes(bind(event, HexRegistries.IOTA_TYPE))
            }
            HexRegistries.SPECIAL_HANDLER ->
                HexSpecialHandlers.register(bind(event, HexRegistries.SPECIAL_HANDLER))
            HexRegistries.ARITHMETIC -> HexArithmetics.register(bind(event, HexRegistries.ARITHMETIC))

            HexRegistries.CONTINUATION_TYPE ->
                HexContinuationTypes.registerContinuations(bind(event, HexRegistries.CONTINUATION_TYPE))
            HexRegistries.EVAL_SOUND -> HexEvalSounds.register(bind(event, HexRegistries.EVAL_SOUND))
        }
    }

    private fun commonSetup() {
        // 自定义命令参数类型必须登记到 ArgumentTypeInfos，否则玩家进服同步命令树时会抛
        // 「Unrecognized argument type」，表现为「无效的玩家数据」。
        ArgumentTypeInfos.registerByClass(PatternResLocArgument::class.java, PATTERN_ARG_INFO)

        HexBlockSetTypes.registerBlocks { BlockSetType.register(it) }
        HexComposting.setup()
        HexStrippables.init()
        HexItemHolderHandlers.init()
        AkashicTreeGrower.init()
    }

    private fun onAttributeModification(event: EntityAttributeModificationEvent) {
        for (holder in listOf(
            HexAttributes.holder(HexAttributes.GRID_ZOOM),
            HexAttributes.holder(HexAttributes.SCRY_SIGHT),
            HexAttributes.holder(HexAttributes.FEEBLE_MIND),
            HexAttributes.holder(HexAttributes.MEDIA_CONSUMPTION_MODIFIER),
            HexAttributes.holder(HexAttributes.AMBIT_RADIUS),
            HexAttributes.holder(HexAttributes.SENTINEL_RADIUS),
        )) {
            event.add(EntityType.PLAYER, holder)
        }
    }

    private fun onBuildCreativeTab(event: BuildCreativeModeTabContentsEvent) {
        val tab = event.tab
        HexBlocks.registerBlockCreativeTab({ block -> event.accept(block) }, tab)
        HexItems.registerItemCreativeTab(event, tab)
    }

    private fun registerGameEvents() {
        val bus = NeoForge.EVENT_BUS

        bus.addListener(RegisterCommandsEvent::class.java) { event ->
            at.petrak.hexcasting.common.lib.HexCommands.register(event.dispatcher)
        }

        bus.addListener(ServerStartedEvent::class.java) { event ->
            if (!patternRegistryIsProcessed) {
                PatternRegistryManifest.processRegistry(event.server.overworld())
                patternRegistryIsProcessed = true
            }
        }

        bus.addListener(LevelTickEvent.Post::class.java) { event ->
            val level = event.level as? net.minecraft.server.level.ServerLevel ?: return@addListener
            PlayerPositionRecorder.updateAllPlayers(level)
            OpFlight.tickAllPlayers(level)
            OpAltiora.checkAllPlayers(level)
        }

        bus.addListener(PlayerInteractEvent.EntityInteract::class.java) { event ->
            val result = BrainsweepingEvents.interactWithBrainswept(
                event.entity, event.level, event.hand, event.target, null
            )
            if (result != InteractionResult.PASS) {
                event.isCanceled = true
                event.cancellationResult = result
            }
        }

        bus.addListener(PlayerInteractEvent.LeftClickBlock::class.java) { event ->
            if (ItemJewelerHammer.shouldFailToBreak(event.entity, event.level.getBlockState(event.pos), event.pos)) {
                event.isCanceled = true
            }
        }

        bus.addListener(net.neoforged.neoforge.event.LootTableLoadEvent::class.java) { event ->
            at.petrak.hexcasting.neoforge.loot.NeoForgeHexLoot.onLootTableLoad(event)
        }
    }

    private fun <T : Any> bind(event: RegisterEvent, key: ResourceKey<out Registry<T>>): BiConsumer<T, Identifier> =
        BiConsumer { value, id -> event.register(key, id) { value } }

    companion object {
        /** 与 Fabric 侧 `SingletonArgumentInfo.contextFree` 保持一致，注册与类映射共用同一实例。 */
        private val PATTERN_ARG_INFO: SingletonArgumentInfo<PatternResLocArgument> =
            SingletonArgumentInfo.contextFree { PatternResLocArgument.id() }

        lateinit var CONFIG: NeoForgeHexConfig
            private set

        /** 与 Fabric 侧同名旗标：图案清单只需处理一次。 */
        @JvmStatic
        var patternRegistryIsProcessed: Boolean = false
    }
}
