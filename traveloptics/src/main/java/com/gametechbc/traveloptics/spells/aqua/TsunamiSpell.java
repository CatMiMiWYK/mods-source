package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.particle.AdvancedLineParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ExtendedWaveEntity;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ReturningWaveEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class TsunamiSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "tsunami");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(4)
      .setCooldownSeconds(25.0)
      .build();

   public TsunamiSpell() {
      this.manaCostPerLevel = 55;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 15;
      this.baseManaCost = 80;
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
      return TravelopticsSpellAnimations.TSUNAMI_PREPARE;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.TSUNAMI_FINISH;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.TSUNAMI_CAST.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public boolean stopSoundOnCancel() {
      return true;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      AdvancedLineParticleManager.spawnParticles(
         level, entity, 12, TravelopticsParticleHelper.WATER_BUBBLE, ParticleDirection.UPWARD, 20.0, 6.0, 3.0, 2.5, false
      );
      AdvancedLineParticleManager.spawnParticles(level, entity, 5, ParticleTypes.CLOUD, ParticleDirection.UPWARD, 20.0, 6.0, 3.0, 2.5, false);
      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
      if (!world.isClientSide) {
         boolean hasCollar = TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.COLLAR_OF_THE_TURNING_TIDE.get());
         Vec3 lookDirection = entity.getLookAngle();
         Vec3 horizontalLookDirection = new Vec3(lookDirection.x, 0.0, lookDirection.z).normalize();
         Vec3 perpendicularDirection = new Vec3(-horizontalLookDirection.z, 0.0, horizontalLookDirection.x).normalize();
         Vec3 centerPosition = entity.position().add(horizontalLookDirection.scale(2.0));
         this.spawnWave(world, centerPosition, spellLevel, entity, horizontalLookDirection, hasCollar);
         Vec3 leftPosition = centerPosition.add(perpendicularDirection.scale(-8.0));
         this.spawnWave(world, leftPosition, spellLevel, entity, horizontalLookDirection, hasCollar);
         Vec3 rightPosition = centerPosition.add(perpendicularDirection.scale(8.0));
         this.spawnWave(world, rightPosition, spellLevel, entity, horizontalLookDirection, hasCollar);
      }
   }

   private void spawnWave(Level world, Vec3 position, int spellLevel, LivingEntity caster, Vec3 direction, boolean hasCollar) {
      float damage = this.getDamage(spellLevel, caster);
      if (hasCollar) {
         damage *= 0.67F;
      }

      float yaw = (float)Math.toDegrees(Math.atan2(direction.z, direction.x)) - 90.0F;
      if (hasCollar) {
         ReturningWaveEntity waveEntity = new ReturningWaveEntity(world, caster);
         waveEntity.setPos(position.x, caster.getY(), position.z);
         waveEntity.setLifespan(20);
         waveEntity.setDamageAmount(damage);
         waveEntity.setWetAmplifier(this.getWetAmplifier(spellLevel));
         waveEntity.setWaveScale(5.0F);
         waveEntity.setYRot(yaw);
         world.addFreshEntity(waveEntity);
      } else {
         ExtendedWaveEntity waveEntity = new ExtendedWaveEntity(world, caster);
         waveEntity.setPos(position.x, caster.getY(), position.z);
         waveEntity.setLifespan(20);
         waveEntity.setDamageAmount(damage);
         waveEntity.setWetAmplifier(this.getWetAmplifier(spellLevel));
         waveEntity.setWaveScale(5.0F);
         waveEntity.setYRot(yaw);
         world.addFreshEntity(waveEntity);
      }
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      return 15.0F + this.getSpellPower(spellLevel, entity) * 5.0F;
   }

   private int getWetAmplifier(int spellLevel) {
      return 2 + spellLevel;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         this.getWetAmplifier(spellLevel),
         true,
         Component.translatable("ui.traveloptics.single_hit_aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)})
      );
   }
}
