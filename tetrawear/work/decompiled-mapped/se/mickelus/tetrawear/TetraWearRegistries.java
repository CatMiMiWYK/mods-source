/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.registries.Registries
 *  net.minecraft.resources.ResourceKey
 *  net.minecraft.world.effect.MobEffect
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.item.Item
 *  net.minecraft.world.item.Item$Properties
 *  net.minecraft.world.level.block.Block
 *  net.minecraftforge.common.crafting.CraftingHelper
 *  net.minecraftforge.common.crafting.conditions.IConditionSerializer
 *  net.minecraftforge.event.entity.EntityAttributeModificationEvent
 *  net.minecraftforge.eventbus.api.IEventBus
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent
 *  net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent
 *  net.minecraftforge.registries.DeferredRegister
 *  net.minecraftforge.registries.ForgeRegistries
 *  net.minecraftforge.registries.IForgeRegistry
 */
package se.mickelus.tetrawear;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.common.crafting.conditions.IConditionSerializer;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;
import se.mickelus.tetrawear.TetraWearFeatureCondition;
import se.mickelus.tetrawear.block.DecayingWebBlock;
import se.mickelus.tetrawear.effects.charge.ChargeDamageMobEffect;
import se.mickelus.tetrawear.effects.charge.ChargeKnockbackMobEffect;
import se.mickelus.tetrawear.effects.evade.EvadeMobEffect;
import se.mickelus.tetrawear.effects.inertia.InertiaMobEffect;
import se.mickelus.tetrawear.effects.retreatingshot.RetreatingShotMobEffect;
import se.mickelus.tetrawear.effects.shadowstep.ShadowstepMobEffect;
import se.mickelus.tetrawear.item.ModularBootsArmor;
import se.mickelus.tetrawear.item.ModularChestArmor;
import se.mickelus.tetrawear.item.ModularHelmetArmor;
import se.mickelus.tetrawear.item.ModularLeggingsArmor;

public class TetraWearRegistries {
    public static final DeferredRegister<Item> items = DeferredRegister.create((IForgeRegistry)ForgeRegistries.ITEMS, (String)"tetrawear");
    public static final DeferredRegister<Block> blocks = DeferredRegister.create((IForgeRegistry)ForgeRegistries.BLOCKS, (String)"tetrawear");
    public static final DeferredRegister<Attribute> attributes = DeferredRegister.create((ResourceKey)Registries.ATTRIBUTE, (String)"tetrawear");
    public static final DeferredRegister<MobEffect> effects = DeferredRegister.create((IForgeRegistry)ForgeRegistries.MOB_EFFECTS, (String)"tetrawear");
    private static Item.Properties itemProperties;

    public static void init(IEventBus bus) {
        bus.register(TetraWearRegistries.class);
        items.register(bus);
        blocks.register(bus);
        attributes.register(bus);
        effects.register(bus);
        ModularHelmetArmor.instance = items.register("modular_helmet", ModularHelmetArmor::new);
        ModularChestArmor.instance = items.register("modular_chest", ModularChestArmor::new);
        ModularLeggingsArmor.instance = items.register("modular_leggings", ModularLeggingsArmor::new);
        ModularBootsArmor.instance = items.register("modular_boots", ModularBootsArmor::new);
        DecayingWebBlock.instance = blocks.register("decaying_web", DecayingWebBlock::new);
        effects.register("shadowstep", ShadowstepMobEffect::new);
        effects.register("charge_damage", ChargeDamageMobEffect::new);
        effects.register("charge_knockback", ChargeKnockbackMobEffect::new);
        effects.register("evade", EvadeMobEffect::new);
        effects.register("inertia", InertiaMobEffect::new);
        effects.register("retreating_shot", RetreatingShotMobEffect::new);
        CraftingHelper.register((IConditionSerializer)TetraWearFeatureCondition.Serializer.instance);
    }

    @SubscribeEvent
    public static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {});
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {});
    }

    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        attributes.getEntries().forEach(attribute -> event.add(EntityType.PLAYER, (Attribute)attribute.get(), ((Attribute)attribute.get()).getDefaultValue()));
    }
}

