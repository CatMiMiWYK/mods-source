/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MoverType
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.entity.living.LivingFallEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class DampenFallEffect {
    public static final ItemEffect effect = ItemEffect.get((String)"dampenFall");
    private static final float minFallDistance = 3.0f;

    @SubscribeEvent
    public static void onPlayerFall(LivingFallEvent event) {
        int level;
        Player player;
        LivingEntity livingEntity;
        if (event.getDistance() > 3.0f && (livingEntity = event.getEntity()) instanceof Player && (player = (Player)livingEntity).isCrouching() && (level = ArmorHelper.getArmorEffects((LivingEntity)player).getLevel((Object)effect)) > 0) {
            Vec3 lookAngle = player.getLookAngle();
            float reduction = Math.min(event.getDistance(), (float)level);
            float velocityFactor = reduction * ArmorHelper.getArmorEffects((LivingEntity)player).getEfficiency((Object)effect);
            player.push(lookAngle.x * (double)velocityFactor, 0.4, lookAngle.z * (double)velocityFactor);
            player.hurtMarked = true;
            player.move(MoverType.SELF, new Vec3(0.0, 0.1, 0.0));
            event.setDamageMultiplier(0.0f);
        }
    }
}

