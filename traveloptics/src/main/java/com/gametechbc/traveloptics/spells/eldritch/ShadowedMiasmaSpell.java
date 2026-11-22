package com.gametechbc.traveloptics.spells.eldritch;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.L_Ender.cataclysm.init.ModParticle;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class ShadowedMiasmaSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "shadowed_miasma");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(SchoolRegistry.ELDRITCH_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(60.0)
      .build();

   public ShadowedMiasmaSpell() {
      this.baseManaCost = 20;
      this.manaCostPerLevel = 30;
      this.baseSpellPower = 2;
      this.spellPowerPerLevel = 1;
      this.castTime = 25;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ModSounds.BLACK_HOLE_CLOSING.get());
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.MIASMA_START;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.MIASMA_END;
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      float radius = this.getRadius(spellLevel, entity);
      int effectLevel = this.getEffectLevel(spellLevel, entity);
      int duration = this.getDuration(spellLevel, entity);
      level.getEntities(
            entity,
            entity.getBoundingBox().inflate((double)radius, 4.0, (double)radius),
            target -> !DamageSources.isFriendlyFireBetween(target, entity) && Utils.hasLineOfSight(level, entity, target, true)
         )
         .forEach(target -> {
            if (target instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(entity) < (double)(radius * radius)) {
               livingEntity.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_CURSE, duration, effectLevel - 1));
            }
         });
      entity.addEffect(new MobEffectInstance(TravelopticsEffects.ABYSSAL_STRIKE, duration, effectLevel - 1));
      MagicManager.spawnParticles(
         level, (ParticleOptions)ModParticle.SHOCK_WAVE.get(), entity.getX(), entity.getY(), entity.getZ(), 1, 0.0, 0.0, 0.0, 0.0, true
      );
      ScreenShake_Entity.ScreenShake(level, entity.position(), radius, 0.02F, 10, 20);
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public int getEffectLevel(int spellLevel, LivingEntity caster) {
      return (int)this.getSpellPower(spellLevel, caster);
   }

   public int getDuration(int spellLevel, LivingEntity caster) {
      return 190 + spellLevel * 150;
   }

   public float getRadius(int spellLevel, LivingEntity caster) {
      return (float)(9 + spellLevel * 3);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      float critChancePercent = 30.0F;
      float critDamagePercent = 50.0F;
      float meleeBonusPercent = 40.0F;
      return List.of(
         Component.translatable("ui.traveloptics.spell_crit_chance", new Object[]{Utils.stringTruncation((double)critChancePercent, 1)}),
         Component.translatable("ui.traveloptics.spell_crit_damage", new Object[]{Utils.stringTruncation((double)critDamagePercent, 1)}),
         Component.translatable("ui.traveloptics.melee_damage_bonus", new Object[]{Utils.stringTruncation((double)meleeBonusPercent, 1)}),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.effect_length", new Object[]{Utils.timeFromTicks((float)this.getDuration(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.abyssal_strike_level", new Object[]{this.getEffectLevel(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
