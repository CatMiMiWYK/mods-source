package com.gametechbc.traveloptics.spells.fire;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.entity.projectiles.asteroid.AsteroidEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class ExtinctionSpell extends AbstractWeaponSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "extinction");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(120.0)
      .build();

   public ExtinctionSpell() {
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.manaCostPerLevel = 0;
      this.castTime = 38;
      this.baseManaCost = 600;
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
      return TravelopticsSpellAnimations.TECTONIC_RIFT_CAST;
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.pass();
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.EXTINCTION_START.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.EXTINCTION_FINISH.get());
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity caster, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.GAUNTLET_OF_EXTINCTION.get(),
         (Item)TravelopticsItems.GAUNTLET_OF_EXTINCTION_LEVEL_ONE.get(),
         (Item)TravelopticsItems.GAUNTLET_OF_EXTINCTION_LEVEL_TWO.get(),
         (Item)TravelopticsItems.GAUNTLET_OF_EXTINCTION_LEVEL_THREE.get()
      );
      if (!allowedWeapons.contains(caster.getMainHandItem().getItem())) {
         if (caster instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.tectonic_rift.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         return Utils.preCastTargetHelper(level, caster, playerMagicData, this, (int)this.getRange(), 0.5F);
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetData) {
         Entity targetEntity = targetData.getTarget((ServerLevel)level);
         TOScreenShakeEntity.createScreenShake(level, caster.position(), this.getShockwaveRadius(), 0.015F, 60, 10, 20, true);
         MagicManager.spawnParticles(
            level,
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.FIRE.get()).getTargetingColor(), this.getShockwaveRadius()),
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
         level.playSound(null, caster, (SoundEvent)TravelopticsSounds.ASTEROID_LOOP.get(), SoundSource.AMBIENT, 4.0F, 1.0F);
         if (targetEntity != null) {
            Vec3 hitPosition = targetEntity.position();
            Vec3 spawnPosition = hitPosition.add(0.0, 120.0, 0.0);
            AsteroidEntity asteroid = new AsteroidEntity(level, caster);
            asteroid.setPos(spawnPosition);
            Vec3 direction = hitPosition.subtract(spawnPosition).normalize();
            asteroid.setDeltaMovement(direction.scale(1.8));
            asteroid.setExplosionRadius(this.getExplosionRadius());
            asteroid.setDamage(this.getImpactDamage(spellLevel, caster));
            asteroid.setCraterInnerRadius(5.0F);
            asteroid.setCraterDepth((float)this.getCraterDepth());
            asteroid.setCraterDamage(this.getEruptionDamage(spellLevel, caster));
            asteroid.setShockwaveRadius(this.getShockwaveRadius());
            asteroid.setShockwaveDamage(this.getShockwaveDamage(spellLevel, caster));
            asteroid.setOwner(caster);
            asteroid.setTargetY(hitPosition.y);
            level.addFreshEntity(asteroid);
         }
      }

      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   public float getRange() {
      return 32.0F;
   }

   private int getCraterDepth() {
      return 3;
   }

   private float getImpactDamage(int spellLevel, LivingEntity caster) {
      return 50.0F + this.getSpellPower(spellLevel, caster) * 15.0F;
   }

   private float getShockwaveDamage(int spellLevel, LivingEntity caster) {
      return 25.0F + this.getSpellPower(spellLevel, caster) * 7.5F;
   }

   private float getEruptionDamage(int spellLevel, LivingEntity caster) {
      return 5.5F + this.getSpellPower(spellLevel, caster) * 2.5F;
   }

   private float getExplosionRadius() {
      return 15.0F;
   }

   private float getShockwaveRadius() {
      return 30.0F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.impact_damage", new Object[]{Utils.stringTruncation((double)this.getImpactDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.impact_radius", new Object[]{Utils.stringTruncation((double)this.getExplosionRadius(), 2)}),
         Component.translatable("ui.traveloptics.shockwave_damage", new Object[]{Utils.stringTruncation((double)this.getShockwaveDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.shockwave_radius", new Object[]{Utils.stringTruncation((double)this.getShockwaveRadius(), 2)}),
         Component.translatable("ui.traveloptics.eruption_damage", new Object[]{Utils.stringTruncation((double)this.getEruptionDamage(spellLevel, caster), 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
