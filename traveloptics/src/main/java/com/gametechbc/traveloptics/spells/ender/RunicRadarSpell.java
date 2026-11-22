package com.gametechbc.traveloptics.spells.ender;

import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.L_Ender.cataclysm.entity.projectile.Void_Rune_Entity;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

@AutoSpellConfig
public class RunicRadarSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "rune_swirl");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(25.0)
      .build();

   public RunicRadarSpell() {
      this.manaCostPerLevel = 55;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 8;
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
      return Optional.empty();
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)SoundRegistry.ELDRITCH_BLAST.get());
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.SHOOT_WINDUP;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.SHOOT;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.falloff_distance", new Object[]{Utils.stringTruncation((double)getRange(spellLevel, caster), 1)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public void onCast(Level world, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      int standingOnY = Mth.floor(caster.getY()) - 1;
      double headY = caster.getY() + 1.0;
      int numRings = 8;
      double baseRadius = 3.0;
      int baseEntitiesPerRing = 8;
      int baseWarmup = 0;
      float yawOffset = (float)Math.toRadians((double)caster.getYRot());

      for (int ring = 0; ring < numRings; ring++) {
         double radius = baseRadius + (double)ring * 1.5;
         int entitiesInRing = baseEntitiesPerRing + ring * 4;

         for (int i = 0; i < entitiesInRing; i++) {
            double angle = (Math.PI * 2) * (double)i / (double)entitiesInRing + (double)yawOffset;
            double x = caster.getX() + (double)Mth.cos((float)angle) * radius;
            double z = caster.getZ() + (double)Mth.sin((float)angle) * radius;
            int warmup = baseWarmup + i * 2;
            this.spawnVoidRune(x, headY, z, standingOnY, (float)angle, warmup, world, caster);
         }
      }

      super.onCast(world, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnVoidRune(double x, double y, double z, int lowestYCheck, float yRot, int warmupDelayTicks, Level world, LivingEntity caster) {
      BlockPos blockPos = BlockPos.containing(x, y, z);
      boolean positionFound = false;
      double yOffset = 0.0;

      do {
         BlockPos below = blockPos.below();
         BlockState blockState = world.getBlockState(below);
         if (blockState.isFaceSturdy(world, below, Direction.UP)) {
            if (!world.isEmptyBlock(blockPos)) {
               VoxelShape shape = world.getBlockState(blockPos).getCollisionShape(world, blockPos);
               if (!shape.isEmpty()) {
                  yOffset = shape.max(Axis.Y);
               }
            }

            positionFound = true;
            break;
         }

         blockPos = blockPos.below();
      } while (blockPos.getY() >= lowestYCheck);

      if (positionFound) {
         world.addFreshEntity(new Void_Rune_Entity(world, x, (double)blockPos.getY() + yOffset, z, yRot, warmupDelayTicks, 10.0F, caster));
      }
   }

   public static float getRange(int level, LivingEntity caster) {
      return 20.0F;
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 13.0F + this.getSpellPower(spellLevel, caster) * 3.0F;
   }
}
