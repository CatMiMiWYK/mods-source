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
        if (!event.getSource().m_269533_(DamageTypeTags.f_268490_) && event.getAmount() > 0.0f) {
            LivingEntity entity = event.getEntity();
            double damageReductionAmount = Math.ceil(event.getAmount() - CombatRules.m_19272_((float)event.getAmount(), (float)entity.m_21230_(), (float)((float)entity.m_21051_(Attributes.f_22285_).m_22135_())));
            int honeAmount = (int)Math.max(1.0, damageReductionAmount / 2.0);
            ArmorHoning.tickProgressionForRandomEquipment(entity, honeAmount);
        }
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        int amount = (Integer)ConfigHandler.server.honeWearKillEntityAmount.get();
        if (amount > 0) {
            CastOptional.cast((Object)event.getSource().m_7639_(), LivingEntity.class).ifPresent(entity -> ArmorHoning.tickProgressionForRandomEquipment(entity, amount));
        }
    }

    @SubscribeEvent
    public static void onBreakBlock(BlockEvent.BreakEvent event) {
        double probability = (Double)ConfigHandler.server.honeWearBreakBlockChance.get();
        if (event.getPlayer() != null && probability > 0.0 && (double)event.getPlayer().m_217043_().m_188501_() > probability) {
            ArmorHoning.tickProgressionForRandomEquipment((LivingEntity)event.getPlayer(), (Integer)ConfigHandler.server.honeWearBreakBlockAmount.get());
        }
    }

    private static void tickProgressionForRandomEquipment(LivingEntity entity, int amount) {
        EquipmentSlot slot = EquipmentSlot.m_20744_((EquipmentSlot.Type)EquipmentSlot.Type.ARMOR, (int)entity.m_217043_().m_188503_(4));
        Optional.of(entity).map(e -> e.m_6844_(slot)).filter(itemStack -> !itemStack.m_41619_()).filter(itemStack -> itemStack.m_41720_() instanceof IModularItem).ifPresent(itemStack -> {
            IModularItem item = (IModularItem)itemStack.m_41720_();
            item.tickProgression(entity, itemStack, amount);
        });
    }
}

