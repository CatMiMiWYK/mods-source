package com.gametechbc.traveloptics.spells.ender;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.entity.projectiles.dragon_spirit_spell_entity.DragonSpiritSpellEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ShearOfTheStarsSpell extends AbstractWeaponSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "shear_of_the_stars");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(60.0)
      .build();

   public ShearOfTheStarsSpell() {
      this.manaCostPerLevel = 0;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 60;
      this.baseManaCost = 200;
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
      return TravelopticsSpellAnimations.SHEAR_OF_STARS_CHARGE;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.SHEAR_OF_STARS_CAST;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.DRAGON_SPIRIT_SPAWN.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.NIGHTWARDEN_BIG_SLAM_CLONES.get());
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.STELLOTHORN.get(),
         (Item)TravelopticsItems.STELLOTHORN_LEVEL_ONE.get(),
         (Item)TravelopticsItems.STELLOTHORN_LEVEL_TWO.get(),
         (Item)TravelopticsItems.STELLOTHORN_LEVEL_THREE.get()
      );
      if (allowedWeapons.contains(entity.getMainHandItem().getItem())) {
         return true;
      } else {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.shear_of_the_stars.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      }
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         double totalCastTime = (double)this.getCastTime(spellLevel);
         double remainingTime = (double)playerMagicData.getCastDurationRemaining();
         double progress = 1.0 - remainingTime / totalCastTime;
         dragonSpiritChannelingParticles(entity, progress);
      }

      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      Vec3 origin = entity.getEyePosition();
      DragonSpiritSpellEntity spirit = new DragonSpiritSpellEntity(world, entity);
      spirit.setDamage(this.getDamage(spellLevel, entity));
      spirit.setStellarTrailDamage(this.getStellarTrailDamage(spellLevel, entity));
      double yOffset = 3.2;
      spirit.setPos(origin.add(entity.getForward()).subtract(0.0, (double)(spirit.getBbHeight() / 2.0F) - yOffset, 0.0));
      spirit.shoot(entity.getLookAngle());
      world.addFreshEntity(spirit);
      ScreenShake_Entity.ScreenShake(world, entity.position(), 12.0F, 0.06F, 20, 30);
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      return (10.0F + this.getSpellPower(spellLevel, entity) * 10.0F) * 0.3333F;
   }

   private float getStellarTrailDamage(int spellLevel, LivingEntity entity) {
      return (10.0F + this.getSpellPower(spellLevel, entity) * 10.0F) * 0.25F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.dragon_spirit_iframe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable(
            "ui.traveloptics.stellar_trail_damage", new Object[]{Utils.stringTruncation((double)this.getStellarTrailDamage(spellLevel, caster), 2)}
         ),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public static void dragonSpiritChannelingParticles(LivingEntity caster, double progress) {
      int particleCount = 20;
      double maxHeight = 3.8;
      double radius = 2.5 + progress * 1.8;
      double yOffsetAdjustment = 0.2;
      ParticleOptions particle = progress < 0.5
         ? TravelopticsParticleHelper.SHORT_LIGHT_PURPLE_GLOWING_ENCHANT
         : TravelopticsParticleHelper.SHORT_LIGHT_GOLD_GLOWING_ENCHANT;

      for (int i = 0; i < particleCount; i++) {
         double t = (double)i / (double)particleCount;
         double angle = t * Math.PI * 6.0 + progress * Math.PI * 8.0;
         double spiralIntensity = 0.3 + 0.7 * Math.sin(progress * Math.PI * 3.0);
         double r = radius * (0.8 + 0.2 * Math.sin(t * Math.PI * 4.0)) * spiralIntensity;
         double x = r * Math.cos(angle);
         double z = r * Math.sin(angle);
         double riseY = yOffsetAdjustment
            + 0.5
            + maxHeight * progress
            + 0.3 * Math.sin(t * Math.PI * 2.0 + progress * Math.PI * 4.0)
            + caster.getRandom().nextDouble() * 0.4;
         double speed = 0.015 + 0.01 * caster.getRandom().nextDouble();
         MagicManager.spawnParticles(
            caster.level(), particle, caster.getX() + x, caster.getY() + riseY, caster.getZ() + z, 1, 0.0, speed, 0.0, 0.15, false
         );
      }
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
