/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.DamageTypeTags
 *  net.minecraft.world.damagesource.CombatRules
 *  net.minecraft.world.entity.EquipmentSlot
 *  net.minecraft.world.entity.EquipmentSlot$Type
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.ai.attributes.Attributes
 *  net.minecraftforge.event.entity.living.LivingDeathEvent
 *  net.minecraftforge.event.entity.living.LivingHurtEvent
 *  net.minecraftforge.event.level.BlockEvent$BreakEvent
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.mutil.util.CastOptional
 *  se.mickelus.tetra.items.modular.IModularItem
 */
package se.mickelus.tetrawear.effects;

import java.util.Optional;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.util.CastOptional;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetrawear.ConfigHandler;

public class ArmorHoning {
    @SubscribeEvent(priority=EventPriority.LOWEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!event.getSource().is(DamageTypeTags.BYPASSES_ARMOR) && event.getAmount() > 0.0f) {
            LivingEntity entity = event.getEntity();
            double damageReductionAmount = Math.ceil(event.getAmount() - CombatRules.getDamageAfterAbsorb((float)event.getAmount(), (float)entity.getArmorValue(), (float)((float)entity.getAttribute(Attributes.ARMOR_TOUGHNESS).getValue())));
            int honeAmount = (int)Math.max(1.0, damageReductionAmount / 2.0);
            ArmorHoning.tickProgressionForRandomEquipment(entity, honeAmount);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        int amount = (Integer)ConfigHandler.server.honeWearKillEntityAmount.get();
        if (amount > 0) {
            CastOptional.cast((Object)event.getSource().getEntity(), LivingEntity.class).ifPresent(entity -> ArmorHoning.tickProgressionForRandomEquipment(entity, amount));
        }
    }

    @SubscribeEvent
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        double probability = (Double)ConfigHandler.server.honeWearBreakBlockChance.get();
        if (event.getPlayer() != null && probability > 0.0 && (double)event.getPlayer().getRandom().nextFloat() > probability) {
            ArmorHoning.tickProgressionForRandomEquipment((LivingEntity)event.getPlayer(), (Integer)ConfigHandler.server.honeWearBreakBlockAmount.get());
        }
    }

    private static void tickProgressionForRandomEquipment(LivingEntity entity, int amount) {
        EquipmentSlot slot = EquipmentSlot.byTypeAndIndex((EquipmentSlot.Type)EquipmentSlot.Type.ARMOR, (int)entity.getRandom().nextInt(4));
        Optional.of(entity).map(e -> e.getItemBySlot(slot)).filter(itemStack -> !itemStack.isEmpty()).filter(itemStack -> itemStack.getItem() instanceof IModularItem).ifPresent(itemStack -> {
            IModularItem item = (IModularItem)itemStack.getItem();
            item.tickProgression(entity, itemStack, amount);
        });
    }
}

