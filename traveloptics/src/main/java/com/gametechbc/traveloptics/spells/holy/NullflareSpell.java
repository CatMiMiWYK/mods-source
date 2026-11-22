package com.gametechbc.traveloptics.spells.holy;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.network.particles.ShockwaveParticlesPacket;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.registries.ParticleRegistry;
import com.gametechbc.traveloptics.network.compat.PacketDistributor;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class NullflareSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "nullflare");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.COMMON)
      .setSchoolResource(SchoolRegistry.HOLY_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(40.0)
      .build();

   public NullflareSpell() {
      this.manaCostPerLevel = 30;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 16;
      this.baseManaCost = 40;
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

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.NULLFLARE_START;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.NULLFLARE_FINISH;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.NULLFLARE_TWO.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public int getRecastCount(int spellLevel, LivingEntity caster) {
      return 5;
   }

   public boolean stopSoundOnCancel() {
      return true;
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      float radius = this.getRange(spellLevel);
      int duration = (int)this.getEffectDuration();
      if (!playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
         playerMagicData.getPlayerRecasts()
            .addRecast(new RecastInstance(this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, caster), 200, castSource, null), playerMagicData);
      }

      boolean isCrouching = caster.isCrouching();
      if (isCrouching) {
         MagicManager.spawnParticles(
            level,
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.FIRE.get()).getTargetingColor(), radius),
            caster.getX(),
            caster.getY() + 0.165F,
            caster.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            caster,
            new ShockwaveParticlesPacket(
               new Vec3(caster.getX(), caster.getY() + 0.165F, caster.getZ()), radius, (ParticleType)ParticleRegistry.EMBER_PARTICLE.get()
            )
         );
         PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            caster,
            new ShockwaveParticlesPacket(
               new Vec3(caster.getX(), caster.getY() + 0.165F, caster.getZ()), radius, (ParticleType)ParticleRegistry.FIRE_PARTICLE.get()
            )
         );
      } else {
         MagicManager.spawnParticles(
            level,
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ICE.get()).getTargetingColor(), radius),
            caster.getX(),
            caster.getY() + 0.165F,
            caster.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            caster,
            new ShockwaveParticlesPacket(
               new Vec3(caster.getX(), caster.getY() + 0.165F, caster.getZ()), radius, (ParticleType)ParticleRegistry.SNOWFLAKE_PARTICLE.get()
            )
         );
         PacketDistributor.sendToPlayersTrackingEntityAndSelf(
            caster,
            new ShockwaveParticlesPacket(
               new Vec3(caster.getX(), caster.getY() + 0.165F, caster.getZ()), radius, (ParticleType)ParticleRegistry.SNOW_DUST.get()
            )
         );
      }

      level.getEntities(caster, caster.getBoundingBox().inflate((double)radius, 4.0, (double)radius), target -> !DamageSources.isFriendlyFireBetween(target, caster))
         .forEach(
            target -> {
               if (target instanceof LivingEntity livingEntity && livingEntity.distanceToSqr(caster) < (double)(radius * radius)) {
                  float baseDamage = this.getDamage(spellLevel, caster);
                  if (isCrouching) {
                     MobEffectInstance iceEffect = livingEntity.getEffect(TravelopticsEffects.NULLFLARE_ICE);
                     if (iceEffect != null) {
                        CameraShakeManager.addCameraShake(new CameraShakeData(caster.level(), 20, caster.position(), 6.0F));
                        MagicManager.spawnParticles(
                           level,
                           (ParticleOptions)ACParticleRegistry.TEPHRA_FLAME.get(),
                           livingEntity.getX(),
                           livingEntity.getY() + 1.0,
                           livingEntity.getZ(),
                           20,
                           0.0,
                           0.0,
                           0.0,
                           0.3,
                           false
                        );
                        livingEntity.removeEffect(TravelopticsEffects.NULLFLARE_ICE);
                        int amplifier = iceEffect.getAmplifier();
                        double fireSpellPower = caster.getAttributeValue(AttributeRegistry.FIRE_SPELL_POWER);
                        double scaledDamage = (double)baseDamage * fireSpellPower * (1.0 + 0.75 * (double)amplifier);
                        DamageSources.applyDamage(livingEntity, (float)scaledDamage, this.getDamageSource(caster));
                     }

                     MobEffectInstance fireEffect = livingEntity.getEffect(TravelopticsEffects.NULLFLARE_FIRE);
                     if (fireEffect != null) {
                        livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.NULLFLARE_FIRE, duration, fireEffect.getAmplifier() + 1));
                     } else {
                        livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.NULLFLARE_FIRE, duration, 0));
                     }
                  } else {
                     MobEffectInstance fireEffect = livingEntity.getEffect(TravelopticsEffects.NULLFLARE_FIRE);
                     if (fireEffect != null) {
                        CameraShakeManager.addCameraShake(new CameraShakeData(20, caster.position(), 6.0F));
                        MagicManager.spawnParticles(
                           level,
                           (ParticleOptions)ACParticleRegistry.TEPHRA_FLAME.get(),
                           livingEntity.getX(),
                           livingEntity.getY() + 1.0,
                           livingEntity.getZ(),
                           20,
                           0.0,
                           0.0,
                           0.0,
                           0.3,
                           false
                        );
                        livingEntity.removeEffect(TravelopticsEffects.NULLFLARE_FIRE);
                        int amplifier = fireEffect.getAmplifier();
                        double iceSpellPower = caster.getAttributeValue(AttributeRegistry.ICE_SPELL_POWER);
                        double scaledDamage = (double)baseDamage * iceSpellPower * (1.0 + 0.75 * (double)amplifier);
                        DamageSources.applyDamage(livingEntity, (float)scaledDamage, this.getDamageSource(caster));
                     }

                     MobEffectInstance iceEffectx = livingEntity.getEffect(TravelopticsEffects.NULLFLARE_ICE);
                     if (iceEffectx != null) {
                        livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.NULLFLARE_ICE, duration, iceEffectx.getAmplifier() + 1));
                     } else {
                        livingEntity.addEffect(new MobEffectInstance(TravelopticsEffects.NULLFLARE_ICE, duration, 0));
                     }
                  }
               }
            }
         );
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      float spellPower = this.getSpellPower(spellLevel, caster);
      return 10.0F + spellPower * 5.0F;
   }

   private String getFireDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = this.getDamage(spellLevel, caster);
         double fireSpellPower = caster.getAttributes().hasAttribute(AttributeRegistry.FIRE_SPELL_POWER)
            ? caster.getAttributeValue(AttributeRegistry.FIRE_SPELL_POWER)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * fireSpellPower);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return fireSpellPower > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 1);
      }
   }

   private String getIceDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = this.getDamage(spellLevel, caster);
         double iceSpellPower = caster.getAttributes().hasAttribute(AttributeRegistry.ICE_SPELL_POWER)
            ? caster.getAttributeValue(AttributeRegistry.ICE_SPELL_POWER)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * iceSpellPower);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return iceSpellPower > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 1);
      }
   }

   private float getRange(int spellLevel) {
      return 2.0F + (float)spellLevel * 2.0F;
   }

   private float getEffectDuration() {
      return 200.0F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      double baseDamage = (double)this.getDamage(spellLevel, caster);
      float range = this.getRange(spellLevel);
      return List.of(
         Component.translatable("ui.traveloptics.nullflare_blast", new Object[]{this.getFireDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.nullflare_blast_fire_damage", new Object[]{this.getFireDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.nullflare_blast_ice_damage", new Object[]{this.getIceDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)range, 2)}),
         Component.translatable("ui.traveloptics.nullflare_blast.stacks"),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
