/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.level.Level
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.block.DecayingWebBlock;
import se.mickelus.tetrawear.util.ArmorHelper;

public class WebbingArmorEffect {
    private static final ItemEffect webbingArmor = ItemEffect.get((String)"webbingArmor");

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        Level level = victim.m_9236_();
        if (level instanceof ServerLevel) {
            ServerLevel serverLevel = (ServerLevel)level;
            level = event.getSource().m_7639_();
            if (level instanceof LivingEntity) {
                LivingEntity attacker = (LivingEntity)level;
                int effectLevel = ArmorHelper.getArmorEffects(victim).getLevel((Object)webbingArmor);
                double probability = ArmorHelper.getArmorEffects(victim).getEfficiency((Object)webbingArmor);
                if (effectLevel > 0 && victim.m_217043_().m_188500_() < probability) {
                    DecayingWebBlock.place(serverLevel, attacker.m_20183_(), effectLevel * 20);
                }
            }
        }
    }
}

