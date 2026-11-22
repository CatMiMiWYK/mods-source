package com.gametechbc.traveloptics.spells.blood;

import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;

@AutoSpellConfig
public class EekSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "eek");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.BLOOD_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(20.0)
      .build();

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.range", new Object[]{Utils.stringTruncation((double)getRange(), 1)}),
         Component.translatable("ui.traveloptics.eek.warning"),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public EekSpell() {
      this.manaCostPerLevel = 0;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 0;
      this.baseManaCost = 100;
   }

   public CastType getCastType() {
      return CastType.INSTANT;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.EEK.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      HitResult hitResult = Utils.raycastForEntity(level, entity, getRange(), true, 0.15F);
      ParticleOptions particleType = (ParticleOptions)ACParticleRegistry.WATCHER_APPEARANCE.get();
      MagicManager.spawnParticles(level, particleType, entity.getX(), entity.getY(), entity.getZ(), 1, 0.0, 0.0, 0.0, 0.0, true);
      entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, false));
      ScreenShake_Entity.ScreenShake(level, entity.position(), 3.0F, 0.04F, 10, 20);
      if (hitResult.getType() == Type.ENTITY && ((EntityHitResult)hitResult).getEntity() instanceof LivingEntity targetEntity) {
         MagicManager.spawnParticles(
            level,
            particleType,
            targetEntity.getX(),
            targetEntity.getY() + (double)targetEntity.getEyeHeight(),
            targetEntity.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         targetEntity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 60, 0, false, false, false));
         ScreenShake_Entity.ScreenShake(level, targetEntity.position(), 3.0F, 0.04F, 10, 20);
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public static float getRange() {
      return 20.0F;
   }
}
