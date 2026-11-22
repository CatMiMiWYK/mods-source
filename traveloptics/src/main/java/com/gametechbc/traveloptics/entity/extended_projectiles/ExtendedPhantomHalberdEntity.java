package com.gametechbc.traveloptics.entity.extended_projectiles;

import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.github.L_Ender.cataclysm.entity.projectile.Phantom_Halberd_Entity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.damage.DamageSources;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ExtendedPhantomHalberdEntity extends Phantom_Halberd_Entity {
   public ExtendedPhantomHalberdEntity(EntityType<ExtendedPhantomHalberdEntity> entityType, Level level) {
      super(entityType, level);
   }

   public ExtendedPhantomHalberdEntity(Level worldIn, double x, double y, double z, float rotation, int warmupDelay, LivingEntity caster, float damage) {
      super(worldIn, x, y, z, rotation, warmupDelay, caster, damage);
   }

   protected void damage(LivingEntity target) {
      LivingEntity caster = this.getCaster();
      if (target.isAlive() && !target.isInvulnerable() && target != caster && this.tickCount % 5 == 0) {
         if (caster == null) {
            target.hurt(this.damageSources().magic(), this.getDamage());
         } else if (!caster.isAlliedTo(target) && !target.isAlliedTo(caster)) {
            DamageSource spellDamageSource = ((AbstractSpell)TravelopticsSpells.HALBERD_HORIZON.get()).getDamageSource(this, caster);
            DamageSources.ignoreNextKnockback(target);
            target.hurt(spellDamageSource, this.getDamage());
         }
      }
   }
}
