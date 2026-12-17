/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.BlockPos
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.Mob
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.block.Block
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.effects;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.abilities.dodge.DodgeAttributes;
import se.mickelus.tetrawear.block.DecayingWebBlock;
import se.mickelus.tetrawear.util.ArmorHelper;

public class SkitterEffect {
    public static final ItemEffect itemEffect = ItemEffect.get((String)"skitter");

    public static void onDodge(Player entity) {
        EffectData effects = ArmorHelper.getArmorEffects((LivingEntity)entity);
        int effectLevel = effects.getLevel((Object)itemEffect);
        if (effectLevel > 0) {
            SkitterEffect.triggerEffect(entity, effectLevel, entity.m_21133_((Attribute)DodgeAttributes.dodgeStrength.get()));
        }
    }

    private static void triggerEffect(Player player, int effectLevel, double dodgeStrength) {
        int durationTicks = (int)(dodgeStrength * 2.0 * 20.0);
        for (int i = 0; i < effectLevel; ++i) {
            SkitterEffect.webNearbyEntity(player, durationTicks);
        }
    }

    private static void webNearbyEntity(Player player, int durationTicks) {
        List nearbyAttackers;
        if (!player.m_9236_().m_5776_() && !(nearbyAttackers = player.m_9236_().m_6443_(Mob.class, player.m_20191_().m_82400_(16.0), other -> player.equals((Object)other.m_5448_()) && !SkitterEffect.isEntityWebbed((LivingEntity)other))).isEmpty()) {
            BlockPos onPos = ((Mob)nearbyAttackers.get(player.m_217043_().m_188503_(nearbyAttackers.size()))).m_20097_();
            DecayingWebBlock.place((ServerLevel)player.m_9236_(), onPos, durationTicks);
        }
    }

    private static boolean isEntityWebbed(LivingEntity entity) {
        return entity.m_9236_().m_8055_(entity.m_20097_()).m_60713_((Block)DecayingWebBlock.instance.get());
    }
}

