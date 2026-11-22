package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.projectiles.catalytic_beam.CatalyticBeamEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class CatalyticBlastAquaSpell extends AbstractUniqueSpell {
   private static final ResourceLocation SPELL_ID = ResourceLocation.fromNamespaceAndPath("traveloptics", "catalytic_blast_aqua");
   private static final int[] ELEMENT_COLOR = TOGeneralUtils.hexToRGB255(7787510);
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(16.0)
      .build();

   public CatalyticBlastAquaSpell() {
      this.manaCostPerLevel = 80;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 30;
      this.baseManaCost = 100;
   }

   public boolean requiresLearning() {
      return false;
   }

   public ResourceLocation getSpellResource() {
      return SPELL_ID;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.ZAEVORATH_CHARGE_LASER.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int totalCastTime = this.getEffectiveCastTime(spellLevel, entity);
         int elapsed = totalCastTime - playerMagicData.getCastDurationRemaining();
         if (elapsed == 22 || elapsed == 28) {
            TOScreenShakeEntity.createScreenShake(level, entity.position(), 8.0F, 0.012F, 5, 0, 3, false);
            this.spawnLookDirectionRings(level, entity);
         }

         this.spawnInwardChargingTrailSphere(level, entity, 2, 1.0, 8.0, ELEMENT_COLOR);
      }

      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (!level.isClientSide) {
         this.applyCasterEffects(caster);
         this.spawnCatalyticBeamEntity(level, spellLevel, caster);
      }

      CameraShakeManager.addCameraShake(new CameraShakeData(25, caster.position(), 25.0F));
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnCatalyticBeamEntity(Level level, int spellLevel, LivingEntity caster) {
      float damage = this.getDamage(spellLevel, caster);
      double x = caster.getX();
      double y = caster.getY() + (double)caster.getEyeHeight() - 0.2;
      double z = caster.getZ();
      float pitch = -((float)((double)caster.getXRot() * Math.PI / 180.0));
      float yaw = (float)((double)(caster.getYRot() + 90.0F) * Math.PI / 180.0);
      CatalyticBeamEntity beam = new CatalyticBeamEntity(
         TravelopticsEntities.CATALYTIC_BEAM.get(), level, caster, x, y, z, yaw, pitch, 40, 90.0F, damage, 0.0F, 2
      );
      level.addFreshEntity(beam);
   }

   private void spawnInwardChargingTrailSphere(Level level, LivingEntity caster, int particleCount, double innerRadius, double outerRadius, int[] rgb) {
      if (!level.isClientSide) {
         float r = (float)rgb[0] / 255.0F;
         float g = (float)rgb[1] / 255.0F;
         float b = (float)rgb[2] / 255.0F;
         Vec3 center = caster.position().add(0.0, (double)caster.getBbHeight() * 0.5, 0.0);

         for (int i = 0; i < particleCount; i++) {
            double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * caster.getRandom().nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + outerRadius * Math.cos(phi);
            double destX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + innerRadius * Math.cos(phi);
            MagicManager.spawnParticles(
               level, new ChargingTrailParticleOptions(r, g, b, 5, true, false, 1.5F), spawnX, spawnY, spawnZ, 0, destX, destY, destZ, 1.0, false
            );
         }
      }
   }

   private void spawnLookDirectionRings(Level level, LivingEntity caster) {
      if (level instanceof ServerLevel serverLevel) {
         double x = caster.getX();
         double y = caster.getY() + (double)caster.getBbHeight() / 2.0;
         double z = caster.getZ();
         float yaw = (float)Math.toRadians((double)(-caster.getYHeadRot()));
         float yaw2 = (float)Math.toRadians((double)(-caster.getYHeadRot() + 180.0F));
         serverLevel.sendParticles(
            new RingParticleOptions(yaw, 0.0F, 13, ELEMENT_COLOR[0], ELEMENT_COLOR[1], ELEMENT_COLOR[2], 1.0F, 60.0F, false, 1), x, y, z, 0, 0.0, 0.0, 0.0, 1.0
         );
         serverLevel.sendParticles(
            new RingParticleOptions(yaw2, 0.0F, 13, ELEMENT_COLOR[0], ELEMENT_COLOR[1], ELEMENT_COLOR[2], 1.0F, 60.0F, false, 1),
            x,
            y,
            z,
            0,
            0.0,
            0.0,
            0.0,
            1.0
         );
      }
   }

   private void applyCasterEffects(LivingEntity caster) {
      caster.addEffect(new MobEffectInstance(TravelopticsEffects.CASTING, 60, 3, false, false, false));
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 12.5F + this.getSpellPower(spellLevel, caster) * 7.5F;
   }

   private String getCatalyticBlastAquaDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         double manaRegen = caster.getAttributes().hasAttribute(AttributeRegistry.MANA_REGEN)
            ? caster.getAttributeValue(AttributeRegistry.MANA_REGEN)
            : 1.0;
         float finalDamage = (float)((double)this.getDamage(spellLevel, caster) * manaRegen);
         String baseDamageText = Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 2);
         return manaRegen != 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.damage", new Object[]{this.getCatalyticBlastAquaDamageText(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
