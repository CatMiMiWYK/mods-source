package com.inolia_zaicek.more_mod_tetra.Event.Post;
import net.neoforged.neoforge.common.NeoForge;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.bus.api.Event;
public class EffectLevelEvent extends Event {
   public enum Result {
      DEFAULT,
      ALLOW,
      DENY
   }

   private Result result = Result.DEFAULT;
   private float fixedDamage = 0.0F;
   private float normalMulti = 0.0F;
   private List<Float> independentMulti = new ArrayList<>();
   private final LivingEntity attacker;
   private final LivingEntity target;
   public final LivingIncomingDamageEvent hurtEvent;

   public EffectLevelEvent(LivingEntity attacker, LivingEntity target, LivingIncomingDamageEvent hurtEvent) {
      this.attacker = attacker;
      this.target = target;
      this.hurtEvent = hurtEvent;
   }

   public Result getResult() {
      return this.result;
   }

   public void setResult(Result result) {
      this.result = result;
   }

   public void setCanceled(boolean canceled) {
      this.result = canceled ? Result.DENY : Result.DEFAULT;
   }

   public boolean isCanceled() {
      return this.result == Result.DENY;
   }

   public float getFixedDamage() {
      return this.fixedDamage;
   }

   public void setFixedDamage(float fixedDamage) {
      this.fixedDamage = fixedDamage;
   }

   public void addFixedDamage(float fixedDamage) {
      this.fixedDamage += fixedDamage;
   }

   public float getNormalMulti() {
      return this.normalMulti;
   }

   public void setNormalMulti(float normalMulti) {
      this.normalMulti = normalMulti;
   }

   public void addNormalMulti(float normalMulti) {
      this.normalMulti += normalMulti;
   }

   public List<Float> getIndependentMulti() {
      return List.copyOf(this.independentMulti);
   }

   public void addIndependentMulti(float independentMulti) {
      this.independentMulti.add(independentMulti);
   }

   public LivingEntity getAttacked() {
      return this.target;
   }

   public LivingEntity getAttacker() {
      return this.attacker;
   }
}
