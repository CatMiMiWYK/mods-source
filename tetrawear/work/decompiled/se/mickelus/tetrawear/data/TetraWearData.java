/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.Gson
 *  com.google.gson.GsonBuilder
 *  com.google.gson.JsonElement
 *  com.mojang.math.Transformation
 *  javax.annotation.ParametersAreNonnullByDefault
 *  net.minecraft.advancements.critereon.EntityPredicate
 *  net.minecraft.advancements.critereon.ItemPredicate
 *  net.minecraft.core.BlockPos
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.nbt.CompoundTag
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.server.level.ServerPlayer
 *  net.minecraft.sounds.SoundEvent
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.item.ArmorMaterial
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.ItemDisplayContext
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.enchantment.Enchantment
 *  net.minecraft.world.level.block.Block
 *  net.minecraft.world.level.block.state.BlockState
 *  net.minecraft.world.phys.AABB
 *  net.minecraftforge.event.AddReloadListenerEvent
 *  net.minecraftforge.event.TagsUpdatedEvent
 *  net.minecraftforge.event.entity.player.PlayerEvent$PlayerLoggedInEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  org.apache.logging.log4j.LogManager
 *  org.apache.logging.log4j.Logger
 *  org.joml.Quaternionf
 *  org.joml.Vector3f
 *  se.mickelus.mutil.data.DataDistributor
 *  se.mickelus.mutil.data.DataStore
 *  se.mickelus.mutil.data.deserializer.BlockDeserializer
 *  se.mickelus.mutil.data.deserializer.BlockPosDeserializer
 *  se.mickelus.mutil.data.deserializer.ItemDeserializer
 *  se.mickelus.mutil.data.deserializer.ResourceLocationDeserializer
 *  se.mickelus.mutil.gui.SimpleColor
 *  se.mickelus.mutil.network.AbstractPacket
 *  se.mickelus.tetra.aspect.ItemAspect
 *  se.mickelus.tetra.aspect.ItemAspect$Deserializer
 *  se.mickelus.tetra.blocks.PropertyMatcher
 *  se.mickelus.tetra.craftingeffect.condition.CraftingEffectCondition
 *  se.mickelus.tetra.craftingeffect.condition.CraftingEffectCondition$Deserializer
 *  se.mickelus.tetra.craftingeffect.outcome.CraftingEffectOutcome
 *  se.mickelus.tetra.craftingeffect.outcome.CraftingEffectOutcome$Deserializer
 *  se.mickelus.tetra.data.deserializer.AABBDeserializer
 *  se.mickelus.tetra.data.deserializer.ArmorMaterialDeserializer
 *  se.mickelus.tetra.data.deserializer.AttributesDeserializer
 *  se.mickelus.tetra.data.deserializer.BlockStateDeserializer
 *  se.mickelus.tetra.data.deserializer.CompoundTagDeserializer
 *  se.mickelus.tetra.data.deserializer.EnchantmentDeserializer
 *  se.mickelus.tetra.data.deserializer.EntityPredicateDeserializer
 *  se.mickelus.tetra.data.deserializer.EntityTypeDeserializer
 *  se.mickelus.tetra.data.deserializer.GlyphDeserializer
 *  se.mickelus.tetra.data.deserializer.ItemDisplayContextDeserializer
 *  se.mickelus.tetra.data.deserializer.ItemPredicateDeserializer
 *  se.mickelus.tetra.data.deserializer.ItemStackDeserializer
 *  se.mickelus.tetra.data.deserializer.ItemTagKeyDeserializer
 *  se.mickelus.tetra.data.deserializer.MobEffectDeserializer
 *  se.mickelus.tetra.data.deserializer.ParticleOptionsDeserializer
 *  se.mickelus.tetra.data.deserializer.PropertyMatcherDeserializer
 *  se.mickelus.tetra.data.deserializer.QuaternionDeserializer
 *  se.mickelus.tetra.data.deserializer.ReplacementDeserializer
 *  se.mickelus.tetra.data.deserializer.SimpleColorDeserializer
 *  se.mickelus.tetra.data.deserializer.SoundEventDeserializer
 *  se.mickelus.tetra.data.deserializer.TransformationDeserializer
 *  se.mickelus.tetra.data.deserializer.VectorDeserializer
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.effect.ItemEffect$Deserializer
 *  se.mickelus.tetra.effect.data.ItemEffectTrigger
 *  se.mickelus.tetra.effect.data.ItemEffectTrigger$Deserializer
 *  se.mickelus.tetra.effect.data.condition.ItemEffectCondition
 *  se.mickelus.tetra.effect.data.condition.ItemEffectCondition$Deserializer
 *  se.mickelus.tetra.effect.data.outcome.ItemEffectOutcome
 *  se.mickelus.tetra.effect.data.outcome.ItemEffectOutcome$Deserializer
 *  se.mickelus.tetra.effect.data.provider.entity.EntityProvider
 *  se.mickelus.tetra.effect.data.provider.entity.EntityProvider$Deserializer
 *  se.mickelus.tetra.effect.data.provider.number.NumberProvider
 *  se.mickelus.tetra.effect.data.provider.number.NumberProvider$Deserializer
 *  se.mickelus.tetra.effect.data.provider.vector.VectorProvider
 *  se.mickelus.tetra.effect.data.provider.vector.VectorProvider$Deserializer
 *  se.mickelus.tetra.effect.modifier.ModifierType
 *  se.mickelus.tetra.effect.modifier.ModifierType$Deserializer
 *  se.mickelus.tetra.items.modular.impl.shield.ShieldModuleModel
 *  se.mickelus.tetra.items.modular.impl.shield.ShieldModuleModelDeserializer
 *  se.mickelus.tetra.module.Priority
 *  se.mickelus.tetra.module.Priority$Deserializer
 *  se.mickelus.tetra.module.ReplacementDefinition
 *  se.mickelus.tetra.module.data.AspectData
 *  se.mickelus.tetra.module.data.AspectData$Deserializer
 *  se.mickelus.tetra.module.data.EffectData
 *  se.mickelus.tetra.module.data.EffectData$Deserializer
 *  se.mickelus.tetra.module.data.GlyphData
 *  se.mickelus.tetra.module.data.ImprovementData
 *  se.mickelus.tetra.module.data.ImprovementData$Deserializer
 *  se.mickelus.tetra.module.data.MaterialColors
 *  se.mickelus.tetra.module.data.MaterialColors$Deserializer
 *  se.mickelus.tetra.module.data.MaterialData
 *  se.mickelus.tetra.module.data.MaterialData$Deserializer
 *  se.mickelus.tetra.module.data.ToolData
 *  se.mickelus.tetra.module.data.ToolData$Deserializer
 *  se.mickelus.tetra.module.data.VariantData
 *  se.mickelus.tetra.module.data.VariantData$Deserializer
 *  se.mickelus.tetra.module.model.FilteredGridTextureModelData
 *  se.mickelus.tetra.module.model.FilteredGridTextureModelDeserializer
 *  se.mickelus.tetra.module.model.GridTextureModelData
 *  se.mickelus.tetra.module.model.GridTextureModelDeserializer
 *  se.mickelus.tetra.module.model.IModuleModel
 *  se.mickelus.tetra.module.model.ModuleModelRegistry$Deserializer
 *  se.mickelus.tetra.module.schematic.OutcomeDefinition
 *  se.mickelus.tetra.module.schematic.OutcomeDefinition$Deserializer
 *  se.mickelus.tetra.module.schematic.OutcomeMaterial
 *  se.mickelus.tetra.module.schematic.OutcomeMaterial$Deserializer
 *  se.mickelus.tetra.module.schematic.requirement.CraftingRequirement
 *  se.mickelus.tetra.module.schematic.requirement.CraftingRequirementDeserializer
 *  se.mickelus.tetra.module.schematic.requirement.IntegerPredicate
 *  se.mickelus.tetra.module.schematic.requirement.IntegerPredicate$Deserializer
 *  se.mickelus.tetra.module.schematic.requirement.ModuleRequirement
 *  se.mickelus.tetra.module.schematic.requirement.ModuleRequirement$Deserializer
 */
package se.mickelus.tetrawear.data;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.mojang.math.Transformation;
import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.advancements.critereon.EntityPredicate;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.TagsUpdatedEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import se.mickelus.mutil.data.DataDistributor;
import se.mickelus.mutil.data.DataStore;
import se.mickelus.mutil.data.deserializer.BlockDeserializer;
import se.mickelus.mutil.data.deserializer.BlockPosDeserializer;
import se.mickelus.mutil.data.deserializer.ItemDeserializer;
import se.mickelus.mutil.data.deserializer.ResourceLocationDeserializer;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetra.aspect.ItemAspect;
import se.mickelus.tetra.blocks.PropertyMatcher;
import se.mickelus.tetra.craftingeffect.condition.CraftingEffectCondition;
import se.mickelus.tetra.craftingeffect.outcome.CraftingEffectOutcome;
import se.mickelus.tetra.data.deserializer.AABBDeserializer;
import se.mickelus.tetra.data.deserializer.ArmorMaterialDeserializer;
import se.mickelus.tetra.data.deserializer.AttributesDeserializer;
import se.mickelus.tetra.data.deserializer.BlockStateDeserializer;
import se.mickelus.tetra.data.deserializer.CompoundTagDeserializer;
import se.mickelus.tetra.data.deserializer.EnchantmentDeserializer;
import se.mickelus.tetra.data.deserializer.EntityPredicateDeserializer;
import se.mickelus.tetra.data.deserializer.EntityTypeDeserializer;
import se.mickelus.tetra.data.deserializer.GlyphDeserializer;
import se.mickelus.tetra.data.deserializer.ItemDisplayContextDeserializer;
import se.mickelus.tetra.data.deserializer.ItemPredicateDeserializer;
import se.mickelus.tetra.data.deserializer.ItemStackDeserializer;
import se.mickelus.tetra.data.deserializer.ItemTagKeyDeserializer;
import se.mickelus.tetra.data.deserializer.MobEffectDeserializer;
import se.mickelus.tetra.data.deserializer.ParticleOptionsDeserializer;
import se.mickelus.tetra.data.deserializer.PropertyMatcherDeserializer;
import se.mickelus.tetra.data.deserializer.QuaternionDeserializer;
import se.mickelus.tetra.data.deserializer.ReplacementDeserializer;
import se.mickelus.tetra.data.deserializer.SimpleColorDeserializer;
import se.mickelus.tetra.data.deserializer.SoundEventDeserializer;
import se.mickelus.tetra.data.deserializer.TransformationDeserializer;
import se.mickelus.tetra.data.deserializer.VectorDeserializer;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.effect.data.ItemEffectTrigger;
import se.mickelus.tetra.effect.data.condition.ItemEffectCondition;
import se.mickelus.tetra.effect.data.outcome.ItemEffectOutcome;
import se.mickelus.tetra.effect.data.provider.entity.EntityProvider;
import se.mickelus.tetra.effect.data.provider.number.NumberProvider;
import se.mickelus.tetra.effect.data.provider.vector.VectorProvider;
import se.mickelus.tetra.effect.modifier.ModifierType;
import se.mickelus.tetra.items.modular.impl.shield.ShieldModuleModel;
import se.mickelus.tetra.items.modular.impl.shield.ShieldModuleModelDeserializer;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.ReplacementDefinition;
import se.mickelus.tetra.module.data.AspectData;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetra.module.data.GlyphData;
import se.mickelus.tetra.module.data.ImprovementData;
import se.mickelus.tetra.module.data.MaterialColors;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.data.ToolData;
import se.mickelus.tetra.module.data.VariantData;
import se.mickelus.tetra.module.model.FilteredGridTextureModelData;
import se.mickelus.tetra.module.model.FilteredGridTextureModelDeserializer;
import se.mickelus.tetra.module.model.GridTextureModelData;
import se.mickelus.tetra.module.model.GridTextureModelDeserializer;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetra.module.model.ModuleModelRegistry;
import se.mickelus.tetra.module.schematic.OutcomeDefinition;
import se.mickelus.tetra.module.schematic.OutcomeMaterial;
import se.mickelus.tetra.module.schematic.requirement.CraftingRequirement;
import se.mickelus.tetra.module.schematic.requirement.CraftingRequirementDeserializer;
import se.mickelus.tetra.module.schematic.requirement.IntegerPredicate;
import se.mickelus.tetra.module.schematic.requirement.ModuleRequirement;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.data.UpdateTetraWearDataPacket;
import se.mickelus.tetrawear.systems.stealth.StealthEffectData;

@ParametersAreNonnullByDefault
public class TetraWearData
implements DataDistributor {
    public static final Gson gson = new GsonBuilder().registerTypeAdapter(ToolData.class, (Object)new ToolData.Deserializer()).registerTypeAdapter(AspectData.class, (Object)new AspectData.Deserializer()).registerTypeAdapter(ItemAspect.class, (Object)new ItemAspect.Deserializer()).registerTypeAdapter(EffectData.class, (Object)new EffectData.Deserializer()).registerTypeAdapter(GlyphData.class, (Object)new GlyphDeserializer()).registerTypeAdapter(SimpleColor.class, (Object)new SimpleColorDeserializer()).registerTypeAdapter(IModuleModel.class, (Object)new ModuleModelRegistry.Deserializer()).registerTypeAdapter(GridTextureModelData.class, (Object)new GridTextureModelDeserializer()).registerTypeAdapter(FilteredGridTextureModelData.class, (Object)new FilteredGridTextureModelDeserializer()).registerTypeAdapter(ShieldModuleModel.class, (Object)new ShieldModuleModelDeserializer()).registerTypeAdapter(Priority.class, (Object)new Priority.Deserializer()).registerTypeAdapter(ItemPredicate.class, (Object)new ItemPredicateDeserializer()).registerTypeAdapter(PropertyMatcher.class, (Object)new PropertyMatcherDeserializer()).registerTypeAdapter(MaterialData.class, (Object)new MaterialData.Deserializer()).registerTypeAdapter(OutcomeMaterial.class, (Object)new OutcomeMaterial.Deserializer()).registerTypeAdapter(ReplacementDefinition.class, (Object)new ReplacementDeserializer()).registerTypeAdapter(BlockPos.class, (Object)new BlockPosDeserializer()).registerTypeAdapter(Block.class, (Object)new BlockDeserializer()).registerTypeAdapter(BlockState.class, (Object)new BlockStateDeserializer()).registerTypeAdapter((Type)AttributesDeserializer.typeToken.getRawType(), (Object)new AttributesDeserializer()).registerTypeAdapter((Type)ItemTagKeyDeserializer.typeToken.getRawType(), (Object)new ItemTagKeyDeserializer()).registerTypeAdapter(VariantData.class, (Object)new VariantData.Deserializer()).registerTypeAdapter(ImprovementData.class, (Object)new ImprovementData.Deserializer()).registerTypeAdapter(OutcomeDefinition.class, (Object)new OutcomeDefinition.Deserializer()).registerTypeAdapter(MaterialColors.class, (Object)new MaterialColors.Deserializer()).registerTypeAdapter(ArmorMaterial.class, (Object)new ArmorMaterialDeserializer()).registerTypeAdapter(CraftingEffectCondition.class, (Object)new CraftingEffectCondition.Deserializer()).registerTypeAdapter(CraftingEffectOutcome.class, (Object)new CraftingEffectOutcome.Deserializer()).registerTypeAdapter(CraftingRequirement.class, (Object)new CraftingRequirementDeserializer()).registerTypeAdapter(ModuleRequirement.class, (Object)new ModuleRequirement.Deserializer()).registerTypeAdapter(IntegerPredicate.class, (Object)new IntegerPredicate.Deserializer()).registerTypeAdapter(Item.class, (Object)new ItemDeserializer()).registerTypeAdapter(ItemStack.class, (Object)new ItemStackDeserializer()).registerTypeAdapter(Enchantment.class, (Object)new EnchantmentDeserializer()).registerTypeAdapter(ResourceLocation.class, (Object)new ResourceLocationDeserializer()).registerTypeAdapter(Vector3f.class, (Object)new VectorDeserializer()).registerTypeAdapter(Quaternionf.class, (Object)new QuaternionDeserializer()).registerTypeAdapter(Transformation.class, (Object)new TransformationDeserializer()).registerTypeAdapter(AABB.class, (Object)new AABBDeserializer()).registerTypeAdapter(ItemDisplayContext.class, (Object)new ItemDisplayContextDeserializer()).registerTypeAdapter(ItemEffect.class, (Object)new ItemEffect.Deserializer()).registerTypeAdapter(ItemEffectTrigger.class, (Object)new ItemEffectTrigger.Deserializer()).registerTypeAdapter(ItemEffectCondition.class, (Object)new ItemEffectCondition.Deserializer()).registerTypeAdapter(ItemEffectOutcome.class, (Object)new ItemEffectOutcome.Deserializer()).registerTypeAdapter(NumberProvider.class, (Object)new NumberProvider.Deserializer()).registerTypeAdapter(EntityProvider.class, (Object)new EntityProvider.Deserializer()).registerTypeAdapter(VectorProvider.class, (Object)new VectorProvider.Deserializer()).registerTypeAdapter(ModifierType.class, (Object)new ModifierType.Deserializer()).registerTypeAdapter(EntityPredicate.class, (Object)new EntityPredicateDeserializer()).registerTypeAdapter(ParticleOptions.class, (Object)new ParticleOptionsDeserializer()).registerTypeAdapter(SoundEvent.class, (Object)new SoundEventDeserializer()).registerTypeAdapter(MobEffect.class, (Object)new MobEffectDeserializer()).registerTypeAdapter(EntityType.class, (Object)new EntityTypeDeserializer()).registerTypeAdapter(CompoundTag.class, (Object)new CompoundTagDeserializer()).create();
    public static TetraWearData instance;
    public final DataStore<StealthEffectData[]> stealthEffectData;
    private final Logger logger = LogManager.getLogger();
    private final DataStore[] dataStores;

    public TetraWearData() {
        instance = this;
        this.stealthEffectData = new DataStore(gson, "tetrawear", "stealth_effects", StealthEffectData[].class, (DataDistributor)this);
        this.dataStores = new DataStore[]{this.stealthEffectData};
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void addReloadListener(AddReloadListenerEvent event) {
        this.logger.debug("Setting up datastore reload listeners");
        Arrays.stream(this.dataStores).forEach(arg_0 -> ((AddReloadListenerEvent)event).addListener(arg_0));
    }

    @SubscribeEvent
    public void tagsUpdated(TagsUpdatedEvent event) {
        this.logger.debug("Reloaded tags");
    }

    @SubscribeEvent
    public void playerConnected(PlayerEvent.PlayerLoggedInEvent event) {
        this.logger.info("Sending data to client: {}", (Object)event.getEntity().m_7755_().getString());
        for (DataStore dataStore : this.dataStores) {
            dataStore.sendToPlayer((ServerPlayer)event.getEntity());
        }
    }

    public void onDataRecieved(String directory, Map<ResourceLocation, String> data) {
        Arrays.stream(this.dataStores).filter(dataStore -> dataStore.getDirectory().equals(directory)).forEach(dataStore -> dataStore.loadFromPacket(data));
    }

    public void sendToAll(String directory, Map<ResourceLocation, JsonElement> data) {
        TetraWearMod.packetHandler.sendToAllPlayers((AbstractPacket)new UpdateTetraWearDataPacket(directory, data));
    }

    public void sendToPlayer(ServerPlayer player, String directory, Map<ResourceLocation, JsonElement> data) {
        TetraWearMod.packetHandler.sendTo((AbstractPacket)new UpdateTetraWearDataPacket(directory, data), player);
    }
}

