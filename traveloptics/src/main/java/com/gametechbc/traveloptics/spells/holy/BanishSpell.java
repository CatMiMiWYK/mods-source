package com.gametechbc.traveloptics.spells.holy;

import com.github.L_Ender.cataclysm.init.ModParticle;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class BanishSpell extends AbstractSpell {
   private static final Random RANDOM = new Random();
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "banish");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(SchoolRegistry.HOLY_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(12.0)
      .build();
   private final Set<ResourceLocation> EFFECT_BLACKLIST = this.parseBlacklist("minecraft:blindness");

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of();
   }

   public BanishSpell() {
      this.manaCostPerLevel = 15;
      this.baseSpellPower = 4;
      this.spellPowerPerLevel = 2;
      this.castTime = 40;
      this.baseManaCost = 90;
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
      return Optional.empty();
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.HARBINGER_LASER.get());
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (!level.isClientSide) {
         double radius = 3.0;
         int particleCount = 15;
         double centerY = entity.getY() + (double)entity.getBbHeight() * 0.5;

         for (int i = 0; i < particleCount; i++) {
            double theta = (Math.PI * 2) * RANDOM.nextDouble();
            double phi = Math.acos(2.0 * RANDOM.nextDouble() - 1.0);
            double xOffset = radius * Math.sin(phi) * Math.cos(theta);
            double yOffset = radius * Math.sin(phi) * Math.sin(theta);
            double zOffset = radius * Math.cos(phi);
            Vec3 direction = new Vec3(
                  entity.getX() - (entity.getX() + xOffset), centerY - (centerY + yOffset), entity.getZ() - (entity.getZ() + zOffset)
               )
               .normalize();
            MagicManager.spawnParticles(
               level,
               (ParticleOptions)ModParticle.CURSED_FLAME.get(),
               entity.getX() + xOffset,
               centerY + yOffset,
               entity.getZ() + zOffset,
               0,
               direction.x,
               direction.y,
               direction.z,
               0.1,
               true
            );
         }
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
      if (!level.isClientSide) {
         double radius = 12.0;
         this.removeNegativeEffects(caster);

         for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(radius))) {
            if (target != caster) {
               this.removePositiveEffects(target);
            }
         }
      }
   }

   private Set<ResourceLocation> parseBlacklist(String blacklist) {
      return Arrays.stream(blacklist.split(",")).map(String::trim).map(ResourceLocation::parse).collect(Collectors.toSet());
   }

   private void removeNegativeEffects(LivingEntity entity) {
      List<net.minecraft.core.Holder<MobEffect>> negativeEffects = entity.getActiveEffects()
         .stream()
         .<net.minecraft.core.Holder<MobEffect>>map(MobEffectInstance::getEffect)
         .filter(effect -> effect.value().getCategory() == MobEffectCategory.HARMFUL)
         .filter(effect -> !this.EFFECT_BLACKLIST.contains(BuiltInRegistries.MOB_EFFECT.getKey(effect.value())))
         .toList();
      negativeEffects.forEach(entity::removeEffect);
   }

   private void removePositiveEffects(LivingEntity entity) {
      List<net.minecraft.core.Holder<MobEffect>> positiveEffects = entity.getActiveEffects()
         .stream()
         .<net.minecraft.core.Holder<MobEffect>>map(MobEffectInstance::getEffect)
         .filter(effect -> effect.value().getCategory() == MobEffectCategory.BENEFICIAL)
         .filter(effect -> !this.EFFECT_BLACKLIST.contains(BuiltInRegistries.MOB_EFFECT.getKey(effect.value())))
         .toList();
      positiveEffects.forEach(entity::removeEffect);
   }
}
