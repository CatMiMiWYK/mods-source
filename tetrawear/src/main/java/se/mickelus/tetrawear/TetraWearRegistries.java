package se.mickelus.tetrawear;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.conditions.ICondition;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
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
    public static final DeferredRegister<Item> items = DeferredRegister.create(BuiltInRegistries.ITEM, "tetrawear");
    public static final DeferredRegister<Block> blocks = DeferredRegister.create(BuiltInRegistries.BLOCK, "tetrawear");
    public static final DeferredRegister<Attribute> attributes = DeferredRegister.create(Registries.ATTRIBUTE, "tetrawear");
    public static final DeferredRegister<MobEffect> effects = DeferredRegister.create(Registries.MOB_EFFECT, "tetrawear");
    public static final DeferredRegister<MapCodec<? extends ICondition>> conditions = DeferredRegister.create(NeoForgeRegistries.Keys.CONDITION_CODECS, "tetrawear");

    public static void init(IEventBus bus) {
        items.register(bus);
        blocks.register(bus);
        attributes.register(bus);
        effects.register(bus);
        conditions.register(bus);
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
        conditions.register("feature", () -> TetraWearFeatureCondition.CODEC);
    }

    public static void onEntityAttributeModification(EntityAttributeModificationEvent event) {
        attributes.getEntries().forEach(attribute -> event.add(EntityType.PLAYER, attribute, attribute.value().getDefaultValue()));
    }
}
