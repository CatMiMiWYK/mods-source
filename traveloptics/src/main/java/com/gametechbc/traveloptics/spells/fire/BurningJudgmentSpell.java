package com.gametechbc.traveloptics.spells.fire;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedFlameStrikeEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import top.theillusivec4.curios.api.CuriosApi;

public class BurningJudgmentSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "burning_judgment");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.COMMON)
      .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
      .setMaxLevel(6)
      .setCooldownSeconds(18.0)
      .build();

   public BurningJudgmentSpell() {
      this.manaCostPerLevel = 40;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 50;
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
      return TravelopticsSpellAnimations.JUDGMENT_START;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.JUDGMENT_FINISH;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ModSounds.FLAME_BURST.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.SWORD_STOMP.get());
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      SphereParticleManager.spawnParticles(level, entity, 1, ParticleTypes.FLAME, ParticleDirection.INWARD, 3.0);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      int flameStrikes = (int)this.getFlameStrikeCount(spellLevel);
      int duration = (int)this.getDuration(spellLevel);
      int damage = (int)this.getDamage(spellLevel, caster);
      return List.of(
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)damage, 2)}),
         Component.translatable("ui.traveloptics.flame_strikes", new Object[]{flameStrikes}),
         Component.translatable("ui.traveloptics.flame_strike_length", new Object[]{Utils.timeFromTicks((float)duration, 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      int flameStrikes = (int)this.getFlameStrikeCount(spellLevel);
      int duration = (int)this.getDuration(spellLevel);
      double casterX = caster.getX();
      double casterZ = caster.getZ();
      double casterHeadY = caster.getY() + 1.0;
      int standOnYPos = Mth.floor(caster.getY()) - 2;
      float yawRadians = (float)Math.toRadians((double)(90.0F + caster.getYRot()));
      boolean isSoulStrike = (double)caster.getHealth() <= (double)caster.getMaxHealth() * 0.5
         || CuriosApi.getCuriosInventory(caster)
            .map(curios -> !curios.findCurios(item -> item != null && item.is((Item)TravelopticsItems.AZURE_IGNITION_BRACELET.get())).isEmpty())
            .orElse(false);

      for (int i = 0; i < flameStrikes; i++) {
         double d2 = 2.25 * (double)(i + 1);
         int j2 = (int)(1.5F * (float)i);
         double casterXYaw = casterX + (double)Mth.cos(yawRadians) * d2;
         double casterZYaw = casterZ + (double)Mth.sin(yawRadians) * d2;
         this.spawnFlameStrike(
            casterXYaw, casterZYaw, (double)standOnYPos, casterHeadY, yawRadians, duration, j2, j2, level, 1.0F, isSoulStrike, caster, spellLevel
         );
      }

      SphereParticleManager.spawnParticles(level, caster, 50, ParticleTypes.FLAME, ParticleDirection.OUTWARD, 3.0);
      TOScreenShakeEntity.createScreenShake(level, caster.position(), 12.0F, 0.03F, 8, 0, 2, false);
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnFlameStrike(
      double x,
      double z,
      double minY,
      double maxY,
      float rotation,
      int duration,
      int wait,
      int delay,
      Level level,
      float radius,
      boolean isSoul,
      LivingEntity caster,
      int spellLevel
   ) {
      BlockPos pos = new BlockPos((int)x, (int)maxY, (int)z);
      boolean flag = false;
      double d0 = 0.0;
      int damage = (int)this.getDamage(spellLevel, caster);
      if (CuriosApi.getCuriosInventory(caster)
         .map(curios -> !curios.findCurios(item -> item != null && item.is((Item)TravelopticsItems.AZURE_IGNITION_BRACELET.get())).isEmpty())
         .orElse(false)) {
         damage += 2;
      }

      do {
         BlockPos pos1 = pos.below();
         BlockState blockState = level.getBlockState(pos1);
         if (blockState.isFaceSturdy(level, pos1, Direction.UP)) {
            if (!level.isEmptyBlock(pos)) {
               BlockState blockState1 = level.getBlockState(pos);
               VoxelShape voxelShape = blockState1.getCollisionShape(level, pos);
               if (!voxelShape.isEmpty()) {
                  d0 = voxelShape.max(Axis.Y);
               }
            }

            flag = true;
            break;
         }

         pos = pos.below();
      } while (pos.getY() >= Mth.floor(minY) - 1);

      if (flag) {
         double surfaceY = (double)pos.getY() + d0;
         level.addFreshEntity(new ExtendedFlameStrikeEntity(level, x, surfaceY, z, rotation, duration, wait, delay, radius, (float)damage, 0.0F, isSoul, caster));
         this.spawnPathFlyingBlocks(level, x, surfaceY, z, rotation);
      }
   }

   private void spawnPathFlyingBlocks(Level level, double cx, double cy, double cz, float pathYawRadians) {
      if (!level.isClientSide) {
         BlockPos centerPos = BlockPos.containing(cx, cy, cz);
         List<BlockState> validBlocks = new ArrayList<>();

         for (int x = -1; x <= 1; x++) {
            for (int z = -1; z <= 1; z++) {
               BlockState state = level.getBlockState(centerPos.offset(x, -1, z));
               if (!state.isAir() && !state.liquid()) {
                  validBlocks.add(state);
               }
            }
         }

         if (!validBlocks.isEmpty()) {
            RandomSource random = level.random;
            int count = 2 + random.nextInt(2);

            for (int i = 0; i < count; i++) {
               BlockState block = validBlocks.get(random.nextInt(validBlocks.size()));
               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), level, 30 + random.nextInt(40), block, true, 2, 0
               );
               double perpAngle = (double)pathYawRadians + (random.nextBoolean() ? Math.PI / 2 : -Math.PI / 2);
               double finalAngle = perpAngle + (random.nextDouble() - 0.5) * 1.2;
               double dist = 0.2 + random.nextDouble() * 1.2;
               flyingBlock.setPos(cx + Math.cos(finalAngle) * dist, cy + 0.1 + random.nextDouble() * 0.5, cz + Math.sin(finalAngle) * dist);
               double hSpeed = 0.3 + random.nextDouble() * 0.6;
               double vSpeed = 0.4 + random.nextDouble() * 0.7;
               if (random.nextFloat() < 0.2F) {
                  hSpeed += 0.3;
                  vSpeed += 0.5;
               }

               flyingBlock.setDeltaMovement(Math.cos(finalAngle) * hSpeed, vSpeed, Math.sin(finalAngle) * hSpeed);
               level.addFreshEntity(flyingBlock);
            }
         }
      }
   }

   private float getFlameStrikeCount(int spellLevel) {
      return (float)(1 + spellLevel);
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return this.getSpellPower(spellLevel, caster) * 3.0F;
   }

   private float getDuration(int spellLevel) {
      return (float)(spellLevel * 40);
   }
}
