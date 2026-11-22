package com.gametechbc.traveloptics.entity.extended_projectiles;

import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.effect.Flame_Strike_Entity;
import com.github.L_Ender.cataclysm.init.ModEffect;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ExtendedFlameStrikeEntity extends Flame_Strike_Entity {
   public ExtendedFlameStrikeEntity(EntityType<ExtendedFlameStrikeEntity> entityType, Level level) {
      super(entityType, level);
   }

   public ExtendedFlameStrikeEntity(
      Level level,
      double x,
      double y,
      double z,
      float rotation,
      int duration,
      int wait,
      int delay,
      float radius,
      float damage,
      float hpDamage,
      boolean soul,
      LivingEntity caster
   ) {
      super(level, x, y, z, rotation, duration, wait, delay, radius, damage, hpDamage, soul, caster);
   }

   protected void damage(LivingEntity target) {
      LivingEntity caster = this.getOwner();
      if (target.isAlive() && !target.isInvulnerable() && target != caster && this.tickCount % 2 == 0) {
         DamageSource spellDamageSource;
         if (caster == null) {
            spellDamageSource = this.damageSources().magic();
         } else {
            if (caster.isAlliedTo(target) || target.isAlliedTo(caster)) {
               return;
            }

            spellDamageSource = ((AbstractSpell)TravelopticsSpells.BURNING_JUDGMENT.get()).getDamageSource(this, caster);
         }

         float totalDamage = this.getDamage() + target.getMaxHealth() * 0.01F * this.getHpDamage();
         boolean flag = DamageSources.applyDamage(target, totalDamage, spellDamageSource);
         if (flag) {
            MobEffectInstance existingEffect = target.getEffect(ModEffect.EFFECTBLAZING_BRAND);
            int amplifier = 1;
            if (existingEffect != null) {
               amplifier += existingEffect.getAmplifier();
               target.removeEffectNoUpdate(ModEffect.EFFECTBLAZING_BRAND);
            } else {
               amplifier--;
            }

            amplifier = Mth.clamp(amplifier, 0, 4);
            MobEffectInstance newEffect = new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND, 200, amplifier, false, false, true);
            target.addEffect(newEffect);
         }
      }
   }
}
