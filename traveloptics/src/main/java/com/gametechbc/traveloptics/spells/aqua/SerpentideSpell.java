package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedStormSerpentEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.client.particle.Options.RoarParticleOptions;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.SpellDamageSource;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class SerpentideSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "serpentide");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(4)
      .setCooldownSeconds(35.0)
      .build();

   public SerpentideSpell() {
      this.manaCostPerLevel = 50;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 20;
      this.baseManaCost = 45;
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
      return TravelopticsSpellAnimations.SERPENTIDE_CAST;
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.pass();
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public void onServerCastTick(Level world, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int castTimeRemaining = playerMagicData.getCastDurationRemaining();
         if ((castTimeRemaining + 1) % 3 == 0) {
            this.spawnCastingRoarParticles(world, entity);
         }

         if ((castTimeRemaining + 1) % 5 == 0) {
            TOScreenShakeEntity.createScreenShake(world, entity.position(), 8.0F, 0.005F, 6, 0, 0, true);
         }

         this.spawnCastingBubbles(world, entity);
      }
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      float firstSerpentDistance = -2.0F;
      float forwardSpacing = 3.0F;
      float sideDistance = 6.0F;
      float crossAngle = 30.0F;
      int emergenceDelay = 5;
      int serpentCount = this.getSerpentCount(spellLevel);
      float damage = this.getDamage(spellLevel, entity);
      Vec3 lookDirection = entity.getLookAngle();
      Vec3 horizontalLook = new Vec3(lookDirection.x, 0.0, lookDirection.z).normalize();
      Vec3 rightDirection = new Vec3(-horizontalLook.z, 0.0, horizontalLook.x).normalize();
      Vec3 leftDirection = rightDirection.scale(-1.0);
      float casterYaw = entity.getYHeadRot() * (float) Math.PI / 180.0F;
      float correctedYaw = casterYaw + (float) (Math.PI / 2);

      for (int i = 0; i < serpentCount; i++) {
         boolean isRight = i % 2 == 0;
         float forwardDistance = firstSerpentDistance + (float)(i / 2) * forwardSpacing;
         Vec3 serpentPos;
         float serpentYaw;
         if (isRight) {
            serpentPos = entity.position().add(horizontalLook.scale((double)forwardDistance)).add(rightDirection.scale((double)sideDistance));
            serpentYaw = correctedYaw - (float)Math.toRadians((double)crossAngle);
         } else {
            serpentPos = entity.position().add(horizontalLook.scale((double)forwardDistance)).add(leftDirection.scale((double)sideDistance));
            serpentYaw = correctedYaw + (float)Math.toRadians((double)crossAngle);
         }

         Vec3 groundPos = this.findGroundLevel(world, serpentPos);
         int warmupDelay = i * emergenceDelay;
         this.spawnSerpentCastCompletionEffects(world, groundPos);
         ExtendedStormSerpentEntity serpent = new ExtendedStormSerpentEntity(
            world, groundPos.x, groundPos.y, groundPos.z, serpentYaw, warmupDelay, entity, damage, null, isRight
         );
         serpent.setWetAmplifier(this.getWetAmplifier(spellLevel));
         world.addFreshEntity(serpent);
      }

      this.spawnCasterCastCompletionEffects(world, entity);
      TOScreenShakeEntity.createScreenShake(world, entity.position(), 8.0F, 0.02F, 15, 0, 10, true);
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private Vec3 findGroundLevel(Level world, Vec3 position) {
      double casterHeadY = position.y + 1.0;
      int standOnYPos = Mth.floor(position.y) - 2;
      BlockPos pos = new BlockPos((int)position.x, (int)casterHeadY, (int)position.z);
      boolean foundGround = false;
      double heightOffset = 0.0;

      do {
         BlockPos belowPos = pos.below();
         BlockState blockState = world.getBlockState(belowPos);
         if (blockState.isFaceSturdy(world, belowPos, Direction.UP)) {
            if (!world.isEmptyBlock(pos)) {
               BlockState currentBlockState = world.getBlockState(pos);
               VoxelShape voxelShape = currentBlockState.getCollisionShape(world, pos);
               if (!voxelShape.isEmpty()) {
                  heightOffset = voxelShape.max(Axis.Y);
               }
            }

            foundGround = true;
            break;
         }

         pos = pos.below();
      } while (pos.getY() >= Mth.floor((float)standOnYPos) - 1);

      return foundGround ? new Vec3(position.x, (double)pos.getY() + heightOffset, position.z) : position;
   }

   private void spawnCastingRoarParticles(Level world, LivingEntity entity) {
      double headX = entity.getX();
      double headY = entity.getY() + (double)entity.getBbHeight() * 0.8;
      double headZ = entity.getZ();
      MagicManager.spawnParticles(world, new RoarParticleOptions(15, 87, 172, 221, 0.6F, 0.7F, 0.1F, 2.0F), headX, headY, headZ, 1, 0.0, 0.0, 0.0, 0.0, true);
   }

   private void spawnCastingBubbles(Level world, LivingEntity entity) {
      double casterX = entity.getX();
      double casterY = entity.getY();
      double casterZ = entity.getZ();
      MagicManager.spawnParticles(
         world, (ParticleOptions)TravelopticsParticles.WATER_BUBBLE_PARTICLE.get(), casterX, casterY + 0.5, casterZ, 4, 1.0, 0.5, 1.0, 0.03, false
      );
      MagicManager.spawnParticles(world, ParticleTypes.SPLASH, casterX, casterY + 0.1, casterZ, 2, 0.8, 0.1, 0.8, 0.02, false);
   }

   private void spawnCasterCastCompletionEffects(Level world, LivingEntity entity) {
      double casterX = entity.getX();
      double casterY = entity.getY();
      double casterZ = entity.getZ();
      MagicManager.spawnParticles(world, ParticleTypes.SPLASH, casterX, casterY + 0.2, casterZ, 50, 2.0, 0.5, 2.0, 0.5, false);
   }

   private void spawnSerpentCastCompletionEffects(Level world, Vec3 serpent) {
      double serpentX = serpent.x();
      double serpentY = serpent.y();
      double serpentZ = serpent.z();
      MagicManager.spawnParticles(world, TravelopticsParticleHelper.SCYLLA_FOG, serpentX, serpentY + 0.1, serpentZ, 8, 2.5, 0.0, 2.5, 0.01, false);
   }

   private int getSerpentCount(int spellLevel) {
      return 2 + spellLevel * 2;
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      return this.getSpellPower(spellLevel, entity) * 3.75F;
   }

   private int getWetAmplifier(int spellLevel) {
      return spellLevel / 2;
   }

   public SpellDamageSource getDamageSource(Entity projectile, Entity attacker) {
      return super.getDamageSource(projectile, attacker).setIFrames(0);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         this.getWetAmplifier(spellLevel),
         true,
         Component.translatable("ui.traveloptics.multi_hit_aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.serpent_count", new Object[]{this.getSerpentCount(spellLevel)})
      );
   }
}
