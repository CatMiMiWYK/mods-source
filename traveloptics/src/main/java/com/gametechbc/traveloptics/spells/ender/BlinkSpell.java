package com.gametechbc.traveloptics.spells.ender;

import com.gametechbc.traveloptics.api.utils.MovementTracker;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BlinkSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "blink");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.UNCOMMON)
      .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(1.5)
      .build();

   public BlinkSpell() {
      this.castTime = 3;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.baseManaCost = 5;
      this.manaCostPerLevel = 2;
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
      return Optional.of(SoundEvents.ENDERMAN_TELEPORT);
   }

   public AnimationHolder getCastFinishAnimation() {
      return SpellAnimations.SLASH_ANIMATION;
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (entity instanceof ServerPlayer player) {
         MovementTracker.updateLastPositions(player);
      }

      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (caster instanceof ServerPlayer player) {
         Vec3 currentPos = player.position();
         Vec3 lastPos = MovementTracker.getLastPosition(player);
         Vec3 direction = new Vec3(currentPos.x - lastPos.x, 0.0, currentPos.z - lastPos.z).normalize();
         if (direction.lengthSqr() < 0.001) {
            Vec3 lookDirection = player.getLookAngle();
            direction = new Vec3(lookDirection.x, 0.0, lookDirection.z).normalize();
         }

         double maxDistance = this.getDistance(spellLevel, caster);
         Vec3 finalDest = this.findSafeTeleportPosition(level, currentPos, direction, maxDistance, player);
         if (finalDest != null) {
            particleCloud(level, player.position());
            player.teleportTo(finalDest.x, finalDest.y, finalDest.z);
            particleCloud(level, finalDest);
            TOCapabilityHelper.grantFallImmunity(player);
         }

         MovementTracker.cleanup(player);
      }

      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   @Nullable
   private Vec3 findSafeTeleportPosition(Level level, Vec3 startPos, Vec3 direction, double maxDistance, ServerPlayer player) {
      double stepSize = 0.1;
      int steps = (int)(maxDistance / stepSize);
      Vec3 lastSafePos = startPos;

      for (int i = 1; i <= steps; i++) {
         Vec3 testPos = startPos.add(direction.scale((double)i * stepSize));
         AABB testBounds = player.getBoundingBox().move(testPos.subtract(startPos));
         if (level.getBlockCollisions(player, testBounds).iterator().hasNext()) {
            break;
         }

         lastSafePos = testPos;
      }

      return lastSafePos.distanceTo(startPos) < 0.5 ? null : lastSafePos;
   }

   public static void particleCloud(Level level, Vec3 pos) {
      double width = 0.5;
      float height = 1.0F;

      for (int i = 0; i < 30; i++) {
         double x = pos.x + Utils.random.nextDouble() * width * 2.0 - width;
         double y = pos.y + (double)height + Utils.random.nextDouble() * (double)height * 1.2 * 2.0 - (double)height * 1.2;
         double z = pos.z + Utils.random.nextDouble() * width * 2.0 - width;
         double dx = Utils.random.nextDouble() * 0.1 * (double)(Utils.random.nextBoolean() ? 1 : -1);
         double dy = Utils.random.nextDouble() * 0.1 * (double)(Utils.random.nextBoolean() ? 1 : -1);
         double dz = Utils.random.nextDouble() * 0.1 * (double)(Utils.random.nextBoolean() ? 1 : -1);
         MagicManager.spawnParticles(level, ParticleTypes.PORTAL, x, y, z, 1, dx, dy, dz, 0.03, false);
      }
   }

   private double getDistance(int spellLevel, LivingEntity caster) {
      return 3.0 + (double)this.getSpellPower(spellLevel, caster) * 0.65;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.blink_distance", new Object[]{Utils.stringTruncation(this.getDistance(spellLevel, caster), 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
