package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.projectiles.aqua_vortex.AquaVortexEntity;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class VortexOfTheDeepSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "vortex_of_the_deep");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(6)
      .setCooldownSeconds(60.0)
      .build();

   public VortexOfTheDeepSpell() {
      this.manaCostPerLevel = 100;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 40;
      this.baseManaCost = 100;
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
      return Optional.of((SoundEvent)SoundRegistry.VOID_TENTACLES_START.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.AQUA_VORTEX_CAST.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      Utils.preCastTargetHelper(level, entity, playerMagicData, this, 32, 0.15F, false);
      return true;
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      Vec3 spawn = null;
      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData castTargetingData) {
         LivingEntity target = castTargetingData.getTarget((ServerLevel)world);
         if (target != null) {
            spawn = target.position();
         }
      }

      if (spawn == null) {
         spawn = Utils.raycastForEntity(world, entity, 32.0F, true, 0.15F).getLocation();
         spawn = Utils.moveToRelativeGroundLevel(world, spawn, 6);
      }

      float radius = this.getRadius(spellLevel);
      AquaVortexEntity aquaVortex = new AquaVortexEntity(world);
      aquaVortex.moveTo(spawn);
      aquaVortex.setOwner(entity);
      aquaVortex.setCircular();
      aquaVortex.setRadius(radius);
      aquaVortex.setDuration(this.getDuration());
      aquaVortex.setDamage(this.getDamage(spellLevel, entity));
      aquaVortex.setBoltStrikeDamage(this.getDamage(spellLevel, entity) * 2.0F);
      world.addFreshEntity(aquaVortex);
      LightningBolt lightningBolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(world);

      assert lightningBolt != null;

      lightningBolt.setVisualOnly(true);
      lightningBolt.setDamage(0.0F);
      lightningBolt.setPos(spawn);
      world.addFreshEntity(lightningBolt);
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      return 2.0F + this.getSpellPower(spellLevel, entity) * 1.5F;
   }

   private float getRadius(int spellLevel) {
      return (float)(8 + spellLevel * 2);
   }

   private int getDuration() {
      return 400;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         1,
         true,
         Component.translatable("ui.traveloptics.aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.boltstrike_damage", new Object[]{Utils.stringTruncation((double)(this.getDamage(spellLevel, caster) * 2.0F), 2)}),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel), 1)}),
         Component.translatable("ui.traveloptics.duration", new Object[]{Utils.timeFromTicks((float)this.getDuration(), 2)})
      );
   }
}
