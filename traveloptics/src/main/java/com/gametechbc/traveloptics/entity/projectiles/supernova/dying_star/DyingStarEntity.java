package com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star;

import com.gametechbc.traveloptics.api.particle.AdvancedSphereParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.attack_indicator.AttackIndicatorRadiusEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.animated_star.AnimatedStarLunaParticleOptions;
import com.gametechbc.traveloptics.particle.charging_trail.ChargingTrailParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsImpactFramePresets;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.ArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.event.EventHooks;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class DyingStarEntity extends Projectile implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final EntityDataAccessor<Float> DATA_DAMAGE = SynchedEntityData.defineId(DyingStarEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(DyingStarEntity.class, EntityDataSerializers.FLOAT);
   private static final EntityDataAccessor<Boolean> DATA_ANTIMAGIC_VULNERABLE = SynchedEntityData.defineId(
      DyingStarEntity.class, EntityDataSerializers.BOOLEAN
   );
   private float blackholeRadius = 20.0F;
   private float blackholeDamage = 10.0F;
   private float ownerVoidDamagePercent = 0.25F;
   private int blackholeDuration = 400;
   private final RawAnimation SUPERNOVA_ANIMATION = RawAnimation.begin().thenPlay("supernova");
   private final AnimationController<?> controller = new AnimationController(this, "supernova_controller", 0, this::animationPredicate);

   public DyingStarEntity(EntityType<DyingStarEntity> entityType, Level level) {
      super(entityType, level);
   }

   public DyingStarEntity(Level level) {
      this(TravelopticsEntities.DYING_STAR.get(), level);
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_DAMAGE, 4.0F);
      builder.define(DATA_RADIUS, 20.0F);
      builder.define(DATA_ANTIMAGIC_VULNERABLE, false);
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("Damage", this.getDamage());
      compound.putFloat("Radius", this.getRadius());
      compound.putBoolean("AntiMagicVulnerable", (Boolean)this.entityData.get(DATA_ANTIMAGIC_VULNERABLE));
      compound.putFloat("BlackholeRadius", this.blackholeRadius);
      compound.putFloat("BlackholeDamage", this.blackholeDamage);
      compound.putFloat("OwnerVoidDamagePercent", this.ownerVoidDamagePercent);
      compound.putInt("BlackholeDuration", this.blackholeDuration);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("Damage")) {
         this.setDamage(compound.getFloat("Damage"));
      }

      if (compound.contains("Radius")) {
         this.setRadius(compound.getFloat("Radius"));
      }

      if (compound.contains("AntiMagicVulnerable")) {
         this.entityData.set(DATA_ANTIMAGIC_VULNERABLE, compound.getBoolean("AntiMagicVulnerable"));
      }

      if (compound.contains("BlackholeRadius")) {
         this.blackholeRadius = compound.getFloat("BlackholeRadius");
      }

      if (compound.contains("BlackholeDamage")) {
         this.blackholeDamage = compound.getFloat("BlackholeDamage");
      }

      if (compound.contains("OwnerVoidDamagePercent")) {
         this.ownerVoidDamagePercent = compound.getFloat("OwnerVoidDamagePercent");
      }

      if (compound.contains("BlackholeDuration")) {
         this.blackholeDuration = compound.getInt("BlackholeDuration");
      }
   }

   public int getBlackholeDuration() {
      return this.blackholeDuration;
   }

   public void setBlackholeDuration(int duration) {
      this.blackholeDuration = duration;
   }

   public float getOwnerVoidDamagePercent() {
      return this.ownerVoidDamagePercent;
   }

   public void setOwnerVoidDamagePercent(float percent) {
      this.ownerVoidDamagePercent = percent;
   }

   public float getBlackholeDamage() {
      return this.blackholeDamage;
   }

   public void setBlackholeDamage(float damage) {
      this.blackholeDamage = damage;
   }

   public void setBlackholeRadius(float radius) {
      this.blackholeRadius = radius;
   }

   public float getBlackholeRadius() {
      return this.blackholeRadius;
   }

   public void setDamage(float damage) {
      this.entityData.set(DATA_DAMAGE, damage);
   }

   public float getDamage() {
      return (Float)this.entityData.get(DATA_DAMAGE);
   }

   public float getRadius() {
      return (Float)this.entityData.get(DATA_RADIUS);
   }

   public void setRadius(float radius) {
      this.entityData.set(DATA_RADIUS, radius);
   }

   public boolean isAntiMagicVulnerable() {
      return (Boolean)this.entityData.get(DATA_ANTIMAGIC_VULNERABLE);
   }

   public void tick() {
      super.tick();
      LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
      if (this.tickCount == 1) {
         this.playSound((SoundEvent)TravelopticsSounds.DYING_STAR_AMBIENT.get(), 3.0F, 1.0F);
         if (!this.level().isClientSide() && owner instanceof NightwardenBossEntity) {
            this.clearSpawnArea();
         }
      }

      if (this.tickCount == 190) {
         this.playSound((SoundEvent)TravelopticsSounds.BOSS_ATTACK_WARNING.get(), 3.0F, 1.0F);
         if (!this.level().isClientSide() && owner instanceof NightwardenBossEntity) {
            this.spawnWarningIndicator();
         }
      }

      if (!this.level().isClientSide) {
         if (this.tickCount % 40 == 0 && this.tickCount < 214) {
            int burstColor = this.tickCount == 200 ? 12092941 : 6619356;
            TravelopticsMessages.sendImplosionBurstToRange(this.level(), this.position().add(0.0, 3.0, 0.0), 64.0, 18.0F, 10, burstColor);
         }

         boolean vulnerable = this.tickCount >= 190 && this.tickCount <= 214;
         this.entityData.set(DATA_ANTIMAGIC_VULNERABLE, vulnerable);
         float progress = (float)this.tickCount / 170.0F;
         progress = Mth.clamp(progress, 0.0F, 1.0F);
         double chargeUpRadius = Mth.lerp((double)progress, 8.0, 12.0);
         if (this.tickCount < 214) {
            this.spawnChargingParticles(chargeUpRadius, vulnerable);
         }

         if (owner instanceof NightwardenBossEntity) {
            DyingStarParticleManager.spawnAOEWarningParticles(this);
         }

         if (this.tickCount == 214) {
            MagicManager.spawnParticles(
               this.level(),
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), this.getRadius()),
               this.getX(),
               this.getY() + 2.0,
               this.getZ(),
               1,
               0.0,
               0.0,
               0.0,
               0.0,
               true
            );
            AdvancedSphereParticleManager.spawnParticles(
               this.level(),
               this.getX(),
               this.getY() + 2.0,
               this.getZ(),
               250,
               (ParticleOptions)TravelopticsParticles.PURPLE_STAR_OUTWARD_PARTICLE.get(),
               ParticleDirection.OUTWARD,
               17.0,
               true
            );
            if (owner instanceof NightwardenBossEntity) {
               this.cleanseNearbyEffects(owner);
            }

            this.dealExplosionDamage(owner);
            this.spawnBlackHole(owner);
         }

         if (this.tickCount >= 210) {
            if (this.getOwner() instanceof ServerPlayer serverPlayer) {
               TravelopticsMessages.sendImpactFrame(
                  serverPlayer,
                  TravelopticsImpactFramePresets.sequenceShorter(TravelopticsImpactFramePresets.ENDER_SHADOWS, TravelopticsImpactFramePresets.ENDER_TONES)
               );
            } else {
               TravelopticsMessages.sendImpactFrameToRange(
                  this,
                  64.0F,
                  TravelopticsImpactFramePresets.sequence(TravelopticsImpactFramePresets.ENDER_SHADOWS, TravelopticsImpactFramePresets.ENDER_TONES)
               );
            }

            MagicManager.spawnParticles(
               this.level(), new AnimatedStarLunaParticleOptions(12.5F, 7), this.getX(), this.getY(), this.getZ(), 1, 0.0, 0.0, 0.0, 0.0, true
            );
         }

         if (this.tickCount >= 215) {
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getBlackholeRadius(), 0.2F, 15, 0, 5, false);
            this.playSound((SoundEvent)TravelopticsSounds.SUPERNOVA_EXPLODE.get(), 3.0F, 1.0F);
            this.discard();
         }
      }
   }

   private void spawnWarningIndicator() {
      double centerX = this.getX();
      double centerZ = this.getZ();
      double groundY = this.findGroundLevelForIndicator(centerX, this.getY(), centerZ);
      AttackIndicatorRadiusEntity indicator = new AttackIndicatorRadiusEntity(
         TravelopticsEntities.ATTACK_INDICATOR_RADIUS.get(), this.level()
      );
      indicator.moveTo(centerX, groundY, centerZ, 0.0F, 0.0F);
      indicator.setRadius(this.getRadius());
      indicator.setDuration(24);
      indicator.setColor(14377744);
      indicator.setFading(true, true);
      this.level().addFreshEntity(indicator);
   }

   private double findGroundLevelForIndicator(double x, double y, double z) {
      for (int i = 0; i < 50; i++) {
         double checkY = y - (double)i;
         if (!this.level().getBlockState(new BlockPos((int)x, (int)checkY, (int)z)).isAir()) {
            return checkY + 1.0;
         }
      }

      return y - 10.0;
   }

   private void cleanseNearbyEffects(LivingEntity owner) {
      float blastRadius = this.getRadius();
      AABB area = new AABB(
         this.position().add((double)(-blastRadius), (double)(-blastRadius), (double)(-blastRadius)),
         this.position().add((double)blastRadius, (double)blastRadius, (double)blastRadius)
      );

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e.distanceToSqr(this) <= (double)(blastRadius * blastRadius))) {
         if (target != owner && (owner == null || !this.isAlly(owner, target)) && !this.isTamed(target)) {
            for (MobEffectInstance effect : new ArrayList<>(target.getActiveEffects())) {
               target.removeEffect(effect.getEffect());
            }
         }
      }
   }

   private void dealExplosionDamage(LivingEntity owner) {
      float blastRadius = this.getRadius();
      AABB area = new AABB(
         this.position().add((double)(-blastRadius), (double)(-blastRadius), (double)(-blastRadius)),
         this.position().add((double)blastRadius, (double)blastRadius, (double)blastRadius)
      );

      for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e.distanceToSqr(this) <= (double)(blastRadius * blastRadius))) {
         if (target != owner && (owner == null || !this.isAlly(owner, target)) && !this.isTamed(target)) {
            target.invulnerableTime = 0;
            DamageSources.applyDamage(target, this.getDamage(), ((AbstractSpell)TravelopticsSpells.SUPERNOVA_SPELL.get()).getDamageSource(this, owner));
         }
      }
   }

   private void spawnBlackHole(LivingEntity owner) {
      SupermassiveBlackHoleEntity supermassiveBlackHole = new SupermassiveBlackHoleEntity(this.level());
      supermassiveBlackHole.moveTo(this.getX(), this.getY(), this.getZ(), this.getYRot(), this.getXRot());
      supermassiveBlackHole.setRadius(this.getBlackholeRadius());
      supermassiveBlackHole.setDamage(this.getBlackholeDamage());
      supermassiveBlackHole.setMaxAge(this.getBlackholeDuration());
      if (owner != null) {
         supermassiveBlackHole.setOwner(owner);
      }

      this.level().addFreshEntity(supermassiveBlackHole);
   }

   public void onAntiMagic(MagicData playerMagicData) {
      if (this.isAntiMagicVulnerable() && !this.level().isClientSide) {
         AdvancedSphereParticleManager.spawnParticles(
            this.level(),
            this.getX(),
            this.getY() + 2.0,
            this.getZ(),
            250,
            (ParticleOptions)TravelopticsParticles.RED_STAR_OUTWARD_PARTICLE.get(),
            ParticleDirection.OUTWARD,
            15.0,
            true
         );
         if (this.getOwner() instanceof NightwardenBossEntity nightwarden) {
            if (nightwarden.isAlive()) {
               this.applyCounterspellPunishment(nightwarden);
            }

            TravelopticsMessages.sendBossBreakToRange(this, 1.0F, 64.0);
            TOScreenShakeEntity.createScreenShake(this.level(), this.position(), 64.0F, 0.03F, 5, 0, 2, false);
         }

         this.playSound(SoundEvents.LAVA_EXTINGUISH, 2.5F, 1.0F);
         this.discard();
      }
   }

   private void applyCounterspellPunishment(NightwardenBossEntity nightwarden) {
      float percent = Mth.clamp(this.getOwnerVoidDamagePercent(), 0.0F, 1.0F);
      float maxHealth = nightwarden.getMaxHealth();
      float damageAmount = maxHealth * percent;
      float currentHealth = nightwarden.getHealth();
      float newHealth = Math.max(1.0F, currentHealth - damageAmount);
      nightwarden.setHealth(newHealth);
      if (this.level() instanceof ServerLevel serverLevel) {
         serverLevel.sendParticles(
            ParticleTypes.SCULK_SOUL,
            nightwarden.getX(),
            nightwarden.getY() + (double)nightwarden.getBbHeight() * 0.5,
            nightwarden.getZ(),
            30,
            0.5,
            0.5,
            0.5,
            0.1
         );
      }

      nightwarden.playSound((SoundEvent)TravelopticsSounds.BOSS_BREAK.get(), 4.0F, 1.2F);
   }

   private void clearSpawnArea() {
      if (this.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
         int radius = Mth.ceil(this.getBbWidth() / 2.0F + 1.0F);
         int height = Mth.ceil(this.getBbHeight());
         BlockPos center = this.blockPosition();

         for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, 0, -radius), center.offset(radius, height, radius))) {
            BlockState state = this.level().getBlockState(pos);
            if (!state.is(Blocks.BEDROCK)
               && !state.is(Blocks.BARRIER)
               && !state.is(Blocks.COMMAND_BLOCK)
               && !state.is(Blocks.STRUCTURE_BLOCK)
               && !state.is(Blocks.JIGSAW)
               && !state.is(Blocks.MOVING_PISTON)) {
               LivingEntity owner = this.getOwner() instanceof LivingEntity living ? living : null;
               if (owner != null
                  && state.canEntityDestroy(this.level(), pos, owner)
                  && EventHooks.onEntityDestroyBlock(owner, pos, state)
                  && this.level().destroyBlock(pos, true, owner)) {
                  this.level().levelEvent(null, 2001, pos, Block.getId(state));
               }
            }
         }
      }
   }

   private void spawnChargingParticles(double radius, boolean vulnerable) {
      float r;
      float g;
      float b;
      if (vulnerable) {
         r = 1.0F;
         g = 0.2F;
         b = 0.2F;
      } else {
         r = 0.62F;
         g = 0.26F;
         b = 0.89F;
      }

      int particleCount = 3;
      ServerLevel serverLevel = (ServerLevel)this.level();
      double targetX = this.getX();
      double targetY = this.getY() + 2.0;
      double targetZ = this.getZ();

      for (int i = 0; i < particleCount; i++) {
         double theta = this.random.nextDouble() * 2.0 * Math.PI;
         double phi = Math.acos(2.0 * this.random.nextDouble() - 1.0);
         double offsetX = radius * Math.sin(phi) * Math.cos(theta);
         double offsetY = radius * Math.sin(phi) * Math.sin(theta);
         double offsetZ = radius * Math.cos(phi);
         double spawnX = this.getX() + offsetX;
         double spawnY = this.getY() + 2.0 + offsetY;
         double spawnZ = this.getZ() + offsetZ;
         serverLevel.sendParticles(new ChargingTrailParticleOptions(r, g, b, 15, false, false, 1.3F), spawnX, spawnY, spawnZ, 0, targetX, targetY, targetZ, 1.0);
      }
   }

   private boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   private boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   private PlayState animationPredicate(AnimationState<?> event) {
      event.getController().setAnimation(this.SUPERNOVA_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
