/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.effect.MobEffectInstance
 *  net.minecraft.world.effect.MobEffects
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class WitheringArmorEffect {
    private static final ItemEffect witheringArmor = ItemEffect.get((String)"witheringArmor");

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        Entity sourceEntity = event.getSource().getEntity();
        if (sourceEntity instanceof LivingEntity) {
            LivingEntity attacker = (LivingEntity)sourceEntity;
            int effectLevel = ArmorHelper.getArmorEffects(victim).getLevel((Object)witheringArmor);
            double probability = ArmorHelper.getArmorEffects(victim).getEfficiency((Object)witheringArmor);
            if (effectLevel > 0 && victim.getRandom().nextDouble() < probability) {
                attacker.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, effectLevel - 1));
            }
        }
    }
}

