package com.inolia_zaicek.more_mod_tetra.Util;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

public class MMTDamageSourceHelper {
   @Nullable
   public static LivingEntity getAttacker(DamageSource source) {
      Entity var2 = source.getEntity();
      return var2 instanceof LivingEntity ? (LivingEntity)var2 : null;
   }

   public static boolean isMeleeAttack(DamageSource source) {
      return source.isDirect() && (source.is(DamageTypes.MOB_ATTACK) || source.is(DamageTypes.PLAYER_ATTACK) || source.is(DamageTypes.MOB_ATTACK_NO_AGGRO));
   }
}
