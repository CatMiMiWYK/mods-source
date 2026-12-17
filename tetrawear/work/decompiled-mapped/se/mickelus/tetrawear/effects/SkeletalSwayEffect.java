/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.particles.ParticleOptions
 *  net.minecraft.core.particles.ParticleTypes
 *  net.minecraft.server.level.ServerLevel
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.monster.AbstractSkeleton
 *  net.minecraft.world.level.Level
 *  net.minecraft.world.phys.AABB
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.entity.living.LivingAttackEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 */
package se.mickelus.tetrawear.effects;

import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class SkeletalSwayEffect {
    private static final ItemEffect skeletalSway = ItemEffect.get((String)"skeletalSway");
    private static final ItemEffect shadowSway = ItemEffect.get((String)"shadowSway");

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity victim = event.getEntity();
        int effectLevel = ArmorHelper.getArmorEffects(victim).getLevel((Object)skeletalSway);
        Level level = victim.level();
        if (level instanceof ServerLevel) {
            ServerLevel level2 = (ServerLevel)level;
            level = event.getSource().getEntity();
            if (level instanceof LivingEntity) {
                List<AbstractSkeleton> nearbySkeletons;
                LivingEntity attacker = (LivingEntity)level;
                if (effectLevel > 0 && !(nearbySkeletons = SkeletalSwayEffect.findApplicableSkeletons((Level)level2, victim.position(), attacker, 16.0)).isEmpty()) {
                    List<AbstractSkeleton> friendlySkeletons;
                    if (victim.getRandom().nextDouble() < (double)((float)effectLevel / 100.0f)) {
                        AbstractSkeleton skeleton2 = nearbySkeletons.get(victim.getRandom().nextInt(nearbySkeletons.size()));
                        SkeletalSwayEffect.swaySkeleton(level2, skeleton2, attacker);
                    }
                    float bonusRolls = ArmorHelper.getArmorEffects(victim).getLevel((Object)shadowSway);
                    int i = 0;
                    while ((float)i < bonusRolls && !(friendlySkeletons = nearbySkeletons.stream().filter(skeleton -> !victim.equals((Object)skeleton.getTarget()) && !attacker.equals((Object)skeleton.getTarget())).toList()).isEmpty()) {
                        if (victim.getRandom().nextDouble() < (double)((float)effectLevel / 100.0f)) {
                            AbstractSkeleton skeleton3 = friendlySkeletons.get(victim.getRandom().nextInt(friendlySkeletons.size()));
                            SkeletalSwayEffect.swaySkeleton(level2, skeleton3, attacker);
                        }
                        ++i;
                    }
                }
            }
        }
    }

    private static List<AbstractSkeleton> findApplicableSkeletons(Level level, Vec3 origin, LivingEntity attacker, double radius) {
        AABB searchBox = new AABB(origin.x() - radius, origin.y() - radius, origin.z() - radius, origin.x() + radius, origin.y() + radius, origin.z() + radius);
        return level.getEntitiesOfClass(AbstractSkeleton.class, searchBox, skeleton -> skeleton.isAlive() && !attacker.equals(skeleton) && !attacker.equals((Object)skeleton.getTarget()));
    }

    private static void swaySkeleton(ServerLevel level, AbstractSkeleton skeleton, LivingEntity attacker) {
        skeleton.setTarget(attacker);
        level.sendParticles((ParticleOptions)ParticleTypes.HAPPY_VILLAGER, skeleton.getX() + 0.5, skeleton.getY() + 1.0, skeleton.getZ() + 0.5, 20, 0.5, 1.0, 0.5, 0.05);
    }
}

