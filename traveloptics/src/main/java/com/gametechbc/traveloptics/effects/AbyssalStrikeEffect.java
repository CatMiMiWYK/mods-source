package com.gametechbc.traveloptics.effects;

import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.L_Ender.cataclysm.init.ModParticle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

public class AbyssalStrikeEffect extends MobEffect {
   public static final String COOLDOWN_KEY = "abyssal_strike";
   public static final double CURSED_CRIT_DAMAGE_BONUS = 0.5;
   public static final double FLAT_CRIT_CHANCE_BONUS = 0.3;
   private static final int COOLDOWN_TICKS = 60;
   private static final int CURSE_DURATION_TICKS = 200;
   public static final float MELEE_DAMAGE_BONUS = 0.4F;
   private static final double CURSE_SPREAD_RADIUS = 12.0;

   public AbyssalStrikeEffect() {
      super(MobEffectCategory.BENEFICIAL, 0);
   }

   public static float onMeleeHit(Player player, LivingEntity target, DamageSource source) {
      if (!source.is(DamageTypes.PLAYER_ATTACK)) {
         return 1.0F;
      } else {
         MobEffectInstance strike = player.getEffect(TravelopticsEffects.ABYSSAL_STRIKE);
         if (strike != null && !TOCapabilityHelper.isOnCooldown(player, "abyssal_strike")) {
            target.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_CURSE, 200, strike.getAmplifier()));
            AABB spreadArea = target.getBoundingBox().inflate(12.0);

            for (LivingEntity nearby : target.level()
               .getEntitiesOfClass(LivingEntity.class, spreadArea, entity -> entity != target && entity != player && !isAlly(player, entity))) {
               nearby.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_CURSE, 200, strike.getAmplifier()));
            }

            if (target.level() instanceof ServerLevel serverLevel) {
               serverLevel.sendParticles(
                  (SimpleParticleType)ModParticle.SHOCK_WAVE.get(), target.getX(), target.getY() + 0.15, target.getZ(), 1, 0.0, 0.0, 0.0, 0.0
               );
            }

            target.level()
               .playSound(
                  null, BlockPos.containing(player.position()), (SoundEvent)TravelopticsSounds.ABYSSAL_STRIKE_TRIGGER.get(), SoundSource.PLAYERS, 1.0F, 1.0F
               );
            TOCapabilityHelper.setCooldown(player, "abyssal_strike", 60);
            return 1.4F;
         } else {
            return 1.0F;
         }
      }
   }

   private static boolean isAlly(Player player, LivingEntity entity) {
      if (entity instanceof Player other) {
         return player.isAlliedTo(other);
      } else {
         return !(entity instanceof TamableAnimal tamable) ? false : tamable.isTame() && tamable.getOwner() == player;
      }
   }
}
