package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.spelllib.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.ElementalFuelManager;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ExtendedWaveEntity;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.waning_moon.WaningMoonEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.end_portal_visual.EndPortalVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import io.redspace.ironsspellbooks.spells.TargetedTargetAreaCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class RiftOfWaningMoonSpell extends AbstractWeaponSpell {
   private static final float EFFECT_RADIUS = 28.0F;
   private static final int WAVE_COUNT = 10;
   private static final int PORTAL_TICK = 15;
   private static final int LUNA_COLOR = 11513559;
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "rift_of_the_waning_moon");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(60.0)
      .build();

   public RiftOfWaningMoonSpell() {
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.manaCostPerLevel = 0;
      this.castTime = 30;
      this.baseManaCost = 150;
   }

   public boolean requiresLearning() {
      return false;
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
      return Optional.of((SoundEvent)TravelopticsSounds.ZAEVORATH_LONG_ROAR_2.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.TSUNAMI_CAST.get());
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.LAMENT_OF_THE_MOON.get(),
         (Item)TravelopticsItems.LAMENT_OF_THE_MOON_LEVEL_ONE.get(),
         (Item)TravelopticsItems.LAMENT_OF_THE_MOON_LEVEL_TWO.get(),
         (Item)TravelopticsItems.LAMENT_OF_THE_MOON_LEVEL_THREE.get()
      );
      ItemStack weapon = entity.getMainHandItem();
      if (!allowedWeapons.contains(weapon.getItem())) {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.rift_of_the_waning_moon.warning_weapon").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else if (ElementalFuelManager.getLuna(weapon) < 100) {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.rift_of_the_waning_moon.warning_fuel").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         TargetedAreaEntity area = TargetedAreaEntity.createTargetAreaEntity(level, entity.position(), 28.0F, 11513559, entity);
         playerMagicData.setAdditionalCastData(new TargetedTargetAreaCastData(entity, area));
         return true;
      }
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int elapsedTicks = this.getCastTime(spellLevel) - playerMagicData.getCastDurationRemaining();
         if (elapsedTicks == 15) {
            this.spawnPortalEffects(level, entity);
         }
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      ElementalFuelManager.removeLuna(caster.getMainHandItem(), 100);
      this.spawnWaveRing(level, caster, spellLevel);
      this.spawnWaningMoon(level, caster, spellLevel);
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnPortalEffects(Level level, LivingEntity caster) {
      EndPortalVisualEntity portal = new EndPortalVisualEntity(TravelopticsEntities.END_PORTAL_VISUAL.get(), level);
      portal.setPos(caster.getX(), caster.getY() + 18.0, caster.getZ());
      portal.setRadius(26.0F);
      portal.setDuration(100);
      portal.setColor(11513559);
      portal.setOwner(caster);
      level.addFreshEntity(portal);
      TravelopticsMessages.sendWaterDistortionToRange(caster, caster.position(), 20.0F, 0.75F, 10, 20, 15, false);
      TOScreenShakeEntity.createScreenShake(level, caster.position(), 15.0F, 0.025F, 8, 0, 5, false);
      level.playSound(null, caster.getX(), caster.getY() + 18.0, caster.getZ(), SoundEvents.END_PORTAL_SPAWN, caster.getSoundSource(), 2.0F, 1.0F);
   }

   private void spawnWaveRing(Level level, LivingEntity caster, int spellLevel) {
      Vec3 casterPos = caster.position();
      float waveDamage = this.getWaveDamage(spellLevel, caster);
      Vec3 look = caster.getLookAngle();
      double baseAngle = Math.atan2(look.z, look.x);

      for (int i = 0; i < 10; i++) {
         double angle = baseAngle + (Math.PI / 5) * (double)i;
         double spawnX = casterPos.x + Math.cos(angle) * 28.0;
         double spawnZ = casterPos.z + Math.sin(angle) * 28.0;
         double dirX = casterPos.x - spawnX;
         double dirZ = casterPos.z - spawnZ;
         double len = Math.sqrt(dirX * dirX + dirZ * dirZ);
         dirX /= len;
         dirZ /= len;
         float yaw = (float)Math.toDegrees(Math.atan2(dirZ, dirX)) - 90.0F;
         ExtendedWaveEntity wave = new ExtendedWaveEntity(level, caster);
         wave.setPos(spawnX, casterPos.y, spawnZ);
         wave.setLifespan(20);
         wave.setDamageAmount(waveDamage);
         wave.setWetAmplifier(this.getWetAmplifier(spellLevel));
         wave.setWaveScale(5.0F);
         wave.setYRot(yaw);
         level.addFreshEntity(wave);
      }
   }

   private void spawnWaningMoon(Level level, LivingEntity caster, int spellLevel) {
      WaningMoonEntity waningMoon = new WaningMoonEntity(TravelopticsEntities.WANING_MOON.get(), level);
      waningMoon.setPos(caster.getX(), caster.getY() + 18.0, caster.getZ());
      waningMoon.setBoltDamage(this.getBurnDamage(spellLevel, caster));
      waningMoon.setBlastDamage(this.getBlastDamage(spellLevel, caster));
      waningMoon.setBurstRadius(28.0F);
      waningMoon.setBurnDuration(this.getBurnDuration());
      waningMoon.setOwner(caster);
      level.addFreshEntity(waningMoon);
      TOScreenShakeEntity.createScreenShake(level, caster.position(), 15.0F, 0.01F, 10, 25, 25, false);
   }

   private float getWaveDamage(int spellLevel, LivingEntity caster) {
      return 15.0F + this.getSpellPower(spellLevel, caster) * 5.0F;
   }

   private float getBlastDamage(int spellLevel, LivingEntity caster) {
      return 30.0F + this.getSpellPower(spellLevel, caster) * 20.0F;
   }

   private float getBurnDamage(int spellLevel, LivingEntity caster) {
      return 25.0F + this.getSpellPower(spellLevel, caster) * 15.0F;
   }

   private int getWetAmplifier(int spellLevel) {
      return 5 + spellLevel;
   }

   private int getBurnDuration() {
      return 100;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         this.getWetAmplifier(spellLevel),
         true,
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)this.getBlastDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.tsunami_damage", new Object[]{Utils.stringTruncation((double)this.getWaveDamage(spellLevel, caster), 2)}),
         Component.translatable(
            "ui.traveloptics.dot_damage_interval",
            new Object[]{Utils.stringTruncation((double)(this.getBurnDamage(spellLevel, caster) / ((float)this.getBurnDuration() / 20.0F)), 2), 1.0}
         ),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation(28.0, 2)})
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
