# tetrawear 1.21.1 port – working notes

## Paths
- project: D:\mod移植\2026-11-13\addons\tetrawear
- sources: src\main\java\se\mickelus\tetrawear
- resources: src\main\resources (assets/data already extracted; data dirs singularised: loot_table, tags/block, tags/item)
- decompiled original (readable, srg mapped): work\decompiled-mapped
- final output dir: D:\mod移植\2026-11-21\traveloptics-port\outputs
- build: `& "D:\mod移植\2026-11-13\addons\tetracompat\gradlew.bat" -p <project> compileJava --offline --console=plain` (JAVA_HOME=C:\Program Files\Java\jdk-21.0.12)

## Reference classpath (javap -cp)
- MC 1.21.1 mojmap classes: C:\Users\ROG\.gradle\caches\neoformruntime\intermediate_results\applyDevTransforms_504059e758e59998c275bf2c1504df2ac99e35a2_output.jar
- NeoForge: D:\mod移植\2026-11-13\reference\work\neoforge-21.1.238-universal.jar
- tetra 1.21.1: D:\mod移植\2026-11-13\addons\tetracompat\libs\tetra-1.21.1-7.0.0.jar
- mutil 1.21.1: D:\mod移植\2026-11-13\addons\tetracompat\libs\mutil-1.21.1-7.0.0.jar
- javap: C:\Program Files\Java\jdk-21.0.12\bin\javap.exe

## API conversions already applied / required
- mods.toml: `[[mixins]] config=` + `[[accessTransformers]] file=`; AT uses official names (Biome#getTemperature(BlockPos)F, ServerPlayerGameMode#isDestroyingBlock, Entity#stuckSpeedMultiplier)
- no refmap in mixins json; compatibilityLevel JAVA_21
- DeferredRegister.create(BuiltInRegistries.ITEM/BLOCK, id), DeferredRegister.create(Registries.ATTRIBUTE/MOB_EFFECT, id)
- condition serializer registry: NeoForgeRegistries.Keys.CONDITION_SERIALIZERS holds MapCodec<? extends ICondition>; ICondition now needs `codec()` MapCodec, no IConditionSerializer
- PacketHandler: `new PacketHandler(id,"main","1")`, registerPacket each, then `modBus.addListener(packetHandler::register)`; each AbstractPacket needs `CustomPacketPayload.Type TYPE` + `type()`
- ItemStack NBT: use se.mickelus.tetra.util.ItemStackTagHelper getTag/getOrCreateTag/mutate/getTagElement/removeTagKey/setTag
- AttributeModifier is a record: `new AttributeModifier(ResourceLocation, double amount, Operation.ADD_VALUE|ADD_MULTIPLIED_BASE|ADD_MULTIPLIED_TOTAL)`; accessors id()/amount()/operation(); AttributeInstance uses ResourceLocation ids
- Attribute holder access: `livingEntity.getAttribute(Holder<Attribute>)`, `getAttributeValue(Holder<Attribute>)`; DeferredHolder implements Holder
- player tick: `net.neoforged.neoforge.event.tick.PlayerTickEvent.Post` with `getEntity()`
- capabilities removed: TemperatureSystem/PlayerTemperature should use a static (Weak)HashMap<Player, PlayerTemperature> ticking on both sides instead of Capability/LazyOptional/AttachCapabilitiesEvent
- GUI overlays: `RegisterGuiLayersEvent.registerBelowAll(ResourceLocation, LayeredDraw.Layer)` instead of RegisterGuiOverlaysEvent/IGuiOverlay; Layer.render(GuiGraphics, DeltaTracker)
- key mappings: KeyMapping(String, KeyConflictContext, InputConstants.Type, int, String) still valid; RegisterKeyMappingsEvent on mod bus
- EntityRenderersEvent.AddLayers: getSkin(PlayerSkin.Model.WIDE/SLIM)
- EntityAttributeModificationEvent.add(EntityType, Holder<Attribute>, double)
- ToolAction → net.neoforged.neoforge.common.ItemAbility (ToolActions → ItemAbilities)
- ResourceLocation: fromNamespaceAndPath(ns,path) / parse(string)
- recipe dir `recipe/`, loot `loot_table/`, tags `tags/item|block|entity_type`

## Still to port (rough order)
1. Fix compile errors iteratively (100-error cap per javac run; re-run gradle each round and re-summarise per file)
2. Client: ClientSetup, GUI overlays (EnergyOverlay, TemperatureOverlay, EnergyBar, TemperatureBar), model/* (14 renderer/model data classes), gui/WearGuiStats
3. Systems: energy/* effects + PlayerEnergy + EnergySystem (Config ordering), stealth, temperature, dodge effects
4. Items: ModularArmor + 4 slot subclasses (ArmorItem needs Holder<ArmorMaterial> in 1.21.1), attribute cache/identifier rework
5. Mixins: ArmorStandRendererMixin, EntityMixin, LivingEntityMixin, PlayerMixin, PowderSnowBlockMixin, ServerPlayerGameModeMixin, MultiPlayerGameModeMixin (verify 1.21.1 descriptors, no refmap)
6. trim/*, dye/*, util/ArmorHelper
7. Build jar, copy to outputs, write outputs\port-notes.md

## Constraints
- never run Remove-Item/Copy-Item/Move-Item; use in-place references / rename to .disabled / build.gradle excludes
- do not start the game or touch the PCL instance
- report milestones once via send_message_to_session (decompile already reported)
