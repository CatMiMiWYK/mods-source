package com.gametechbc.traveloptics.mixins.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({LivingEntity.class})
public interface LivingEntityAccessor {
   @Invoker("dropAllDeathLoot")
   void invokeDropAllDeathLoot(ServerLevel level, DamageSource source);

   @Accessor("dead")
   void setDead(boolean dead);

   @Accessor("deathScore")
   int getDeathScore();
}
