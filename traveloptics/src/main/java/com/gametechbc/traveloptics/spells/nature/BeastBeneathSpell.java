package com.gametechbc.traveloptics.spells.nature;

import com.gametechbc.spelllib.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.effects.BeastBeneathEffect;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class BeastBeneathSpell extends AbstractUniqueSpell {
   private static final Vector3f NATURE_COLOR = TOGeneralUtils.hexToVector3f(7591680);
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "beast_beneath");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(90.0)
      .build();

   public BeastBeneathSpell() {
      this.manaCostPerLevel = 10;
      this.baseSpellPower = 10;
      this.spellPowerPerLevel = 5;
      this.castTime = 40;
      this.baseManaCost = 70;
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
      return Optional.of((SoundEvent)TravelopticsSounds.ZAEVORATH_VERY_SHORT_GROWL.get());
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int elapsed = this.castTime - playerMagicData.getCastDurationRemaining();
         if (elapsed == 2) {
            TOScreenShakeEntity.createScreenShake(level, entity.position(), 8.0F, 0.01F, 10, 20, 20, false);
         }

         if (elapsed % 5 == 0) {
            MagicManager.spawnParticles(
               level,
               new BlastwaveParticleOptions(NATURE_COLOR, 12.0F),
               entity.getX(),
               entity.getY() + 0.165F,
               entity.getZ(),
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               true
            );
         }

         this.spawnChargingTrailSphere(level, entity, 2, 2.0, 8.0);
      }

      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   private void spawnChargingTrailSphere(Level level, LivingEntity caster, int particleCount, double innerRadius, double outerRadius) {
      if (!level.isClientSide) {
         Vec3 center = caster.position().add(0.0, (double)caster.getBbHeight() * 0.5, 0.0);

         for (int i = 0; i < particleCount; i++) {
            double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
            double phi = Math.acos(2.0 * caster.getRandom().nextDouble() - 1.0);
            double sinPhi = Math.sin(phi);
            double spawnX = center.x + innerRadius * sinPhi * Math.cos(theta);
            double spawnY = center.y + innerRadius * sinPhi * Math.sin(theta);
            double spawnZ = center.z + innerRadius * Math.cos(phi);
            double destX = center.x + outerRadius * sinPhi * Math.cos(theta);
            double destY = center.y + outerRadius * sinPhi * Math.sin(theta);
            double destZ = center.z + outerRadius * Math.cos(phi);
            MagicManager.spawnParticles(
               level,
               new ChargingTrailParticleOptions(NATURE_COLOR.x, NATURE_COLOR.y, NATURE_COLOR.z, 6, true, false, 1.8F),
               spawnX,
               spawnY,
               spawnZ,
               0,
               destX,
               destY,
               destZ,
               1.0,
               false
            );
         }
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      entity.addEffect(
         new MobEffectInstance(
            TravelopticsEffects.BEAST_BENEATH, this.getDurationTicks(), this.getAmplifierForLevel(spellLevel, entity), false, false, true
         )
      );
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private int getAmplifierForLevel(int spellLevel, LivingEntity caster) {
      return 10 + (int)((float)(spellLevel - 1) * this.getEntityPowerMultiplier(caster) * 3.0F);
   }

   public int getDurationTicks() {
      return 1200;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable(
            "ui.traveloptics.aoe_damage",
            new Object[]{Utils.stringTruncation((double)BeastBeneathEffect.getDamageFromAmplifier(this.getAmplifierForLevel(spellLevel, caster), caster), 2)}
         ),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation(28.0, 2)}),
         Component.translatable("ui.traveloptics.effect_length", new Object[]{Utils.timeFromTicks((float)this.getDurationTicks(), 1)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
