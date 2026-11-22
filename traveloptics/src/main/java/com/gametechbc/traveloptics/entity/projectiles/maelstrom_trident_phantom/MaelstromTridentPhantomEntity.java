package com.gametechbc.traveloptics.entity.projectiles.maelstrom_trident_phantom;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.init.TravelopticsSpells;
import com.gametechbc.traveloptics.particle.colorful_bubble.ColorfulBubbleParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.NotSpinTrailParticleOptions;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.UUID;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MaelstromTridentPhantomEntity extends Entity implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private UUID summonerUUID;
   private LivingEntity cachedSummoner;
   private static final EntityDataAccessor<Float> DATA_RADIUS = SynchedEntityData.defineId(
      MaelstromTridentPhantomEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_FIRST_IMPACT_DAMAGE = SynchedEntityData.defineId(
      MaelstromTridentPhantomEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Float> DATA_PULSE_DAMAGE = SynchedEntityData.defineId(
      MaelstromTridentPhantomEntity.class, EntityDataSerializers.FLOAT
   );
   private static final EntityDataAccessor<Integer> DATA_MAX_AGE_TICKS = SynchedEntityData.defineId(
      MaelstromTridentPhantomEntity.class, EntityDataSerializers.INT
   );
   private static final EntityDataAccessor<Boolean> DATA_IS_DROPPING = SynchedEntityData.defineId(
      MaelstromTridentPhantomEntity.class, EntityDataSerializers.BOOLEAN
   );
   private boolean hasDealtImpactDamage = false;
   private int pulseTicker = 0;
   private static final int DROP_DURATION = 14;
   private static final int PULSE_INTERVAL = 40;
   private float customGravity = -1.5F;
   private boolean shouldSpawnDelayedBlastwave = false;
   private int delayedBlastwaveTimer = 0;
   private boolean applyReplenish = false;
   private final RawAnimation TRIDENT_DROP_ANIMATION = RawAnimation.begin().thenPlay("trident_drop");
   private final RawAnimation IDLE_ANIMATION = RawAnimation.begin().thenLoop("idle");
   private final AnimationController<?> controller = new AnimationController(this, "maelstrom_phantom_controller", 0, this::animationPredicate);

   public MaelstromTridentPhantomEntity(EntityType<?> pEntityType, Level pLevel) {
      super(pEntityType, pLevel);
      this.setNoGravity(true);
   }

   public MaelstromTridentPhantomEntity(Level level, LivingEntity owner, float yRot) {
      this((EntityType<?>)TravelopticsEntities.MAELSTROM_TRIDENT_PHANTOM.get(), level);
      this.setSummoner(owner);
      this.setYRot(yRot);
      this.setNoGravity(true);
   }

   public void setSummoner(@Nullable LivingEntity owner) {
      if (owner != null) {
         this.summonerUUID = owner.getUUID();
         this.cachedSummoner = owner;
      }
   }

   public LivingEntity getSummoner() {
      if (this.cachedSummoner != null && this.cachedSummoner.isAlive()) {
         return this.cachedSummoner;
      } else if (this.summonerUUID != null
         && this.level() instanceof ServerLevel
         && ((ServerLevel)this.level()).getEntity(this.summonerUUID) instanceof LivingEntity livingEntity) {
         this.cachedSummoner = livingEntity;
         return this.cachedSummoner;
      } else {
         return null;
      }
   }

   protected boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   protected boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public void setRadius(float radius) {
      this.entityData.set(DATA_RADIUS, radius);
   }

   public float getRadius() {
      return (Float)this.entityData.get(DATA_RADIUS);
   }

   public void setFirstImpactDamage(float damage) {
      this.entityData.set(DATA_FIRST_IMPACT_DAMAGE, damage);
   }

   public float getFirstImpactDamage() {
      return (Float)this.entityData.get(DATA_FIRST_IMPACT_DAMAGE);
   }

   public void setPulseDamage(float damage) {
      this.entityData.set(DATA_PULSE_DAMAGE, damage);
   }

   public float getPulseDamage() {
      return (Float)this.entityData.get(DATA_PULSE_DAMAGE);
   }

   public void setMaxAgeTicks(int ticks) {
      this.entityData.set(DATA_MAX_AGE_TICKS, ticks);
   }

   public int getMaxAgeTicks() {
      return (Integer)this.entityData.get(DATA_MAX_AGE_TICKS);
   }

   public void setIsDropping(boolean dropping) {
      this.entityData.set(DATA_IS_DROPPING, dropping);
   }

   public boolean isDropping() {
      return (Boolean)this.entityData.get(DATA_IS_DROPPING);
   }

   public void setCustomGravity(float gravity) {
      this.customGravity = gravity;
   }

   public float getCustomGravity() {
      return this.customGravity;
   }

   private void scheduleDelayedBlastwave() {
      this.shouldSpawnDelayedBlastwave = true;
      this.delayedBlastwaveTimer = 3;
   }

   public void setApplyReplenish(boolean applyReplenish) {
      this.applyReplenish = applyReplenish;
   }

   public boolean shouldApplyReplenish() {
      return this.applyReplenish;
   }

   public void tick() {
      super.tick();
      if (this.tickCount >= this.getMaxAgeTicks()) {
         this.discard();
      } else {
         if (!this.onGround()) {
            Vec3 currentMotion = this.getDeltaMovement();
            Vec3 newMotion = new Vec3(currentMotion.x, (double)this.customGravity, currentMotion.z);
            this.setDeltaMovement(newMotion);
            this.move(MoverType.SELF, this.getDeltaMovement());
         }

         if (this.isDropping() && this.tickCount >= 14) {
            this.setIsDropping(false);
            if (!this.hasDealtImpactDamage) {
               this.dealImpactDamage();
               this.hasDealtImpactDamage = true;
            }
         }

         if (!this.isDropping()) {
            this.pulseTicker++;
            if (this.pulseTicker >= 40) {
               this.dealPulseDamage();
               this.pulseTicker = 0;
            }

            this.spawnPassiveParticles();
         }

         if (this.shouldSpawnDelayedBlastwave) {
            this.delayedBlastwaveTimer--;
            if (this.delayedBlastwaveTimer <= 0) {
               if (!this.level().isClientSide) {
                  MagicManager.spawnParticles(
                     this.level(),
                     new BlastwaveParticleOptions(TOGeneralUtils.hexToVector3f("#57acdd"), this.getRadius()),
                     this.getX(),
                     this.getY() + 0.15F,
                     this.getZ(),
                     1,
                     0.0,
                     0.0,
                     0.0,
                     0.0,
                     true
                  );
               }

               this.shouldSpawnDelayedBlastwave = false;
            }
         }
      }
   }

   private void dealImpactDamage() {
      if (!this.level().isClientSide) {
         float damage = this.getFirstImpactDamage();
         float radius = this.getRadius();
         this.damageEntitiesInRadius(damage, radius, false);
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(TOGeneralUtils.hexToVector3f("#57acdd"), radius),
            this.getX(),
            this.getY() + 0.15F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         this.scheduleDelayedBlastwave();
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getRadius() * 2.0F, 0.02F, 10, 0, 5, false);
         this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 3.0F, 0.8F);
         this.playSound((SoundEvent)ModSounds.HEAVY_SMASH.get(), 2.0F, 1.0F);
      }

      if (this.level().isClientSide) {
         this.spawnImpactParticles();
      }
   }

   private void dealPulseDamage() {
      if (!this.level().isClientSide) {
         float damage = this.getPulseDamage();
         float radius = this.getRadius();
         this.damageEntitiesInRadius(damage, radius, true);
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(TOGeneralUtils.hexToVector3f("#57acdd"), this.getRadius()),
            this.getX(),
            this.getY() + 0.15F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         TOScreenShakeEntity.createScreenShake(this.level(), this.position(), this.getRadius() * 2.0F, 0.008F, 5, 0, 2, false);
         this.playSound((SoundEvent)TravelopticsSounds.AQUA_CAST_2.get(), 1.5F, 0.8F);
         this.playSound(SoundEvents.TRIDENT_THUNDER.value(), 2.0F, 1.0F);
      }

      if (this.level().isClientSide) {
         this.spawnImpactBubblesAndFoam(this.getRadius());
      }
   }

   private void damageEntitiesInRadius(float damage, float radius, boolean applyTidalTorment) {
      LivingEntity owner = this.getSummoner();
      AABB region = new AABB(
         this.getX() - (double)radius,
         this.getY() - 1.0,
         this.getZ() - (double)radius,
         this.getX() + (double)radius,
         this.getY() + 2.0,
         this.getZ() + (double)radius
      );

      for (LivingEntity target : this.level()
         .getEntitiesOfClass(LivingEntity.class, region)
         .stream()
         .filter(entity -> entity.isAlive() && entity != owner)
         .filter(entity -> owner == null || !this.isAlly(owner, entity) && !this.isTamed(entity))
         .toList()) {
         DamageSources.applyDamage(target, damage, ((AbstractSpell)TravelopticsSpells.SKYPIERCER_SPELL.get()).getDamageSource(this, owner));
         if (applyTidalTorment) {
            target.addEffect(new MobEffectInstance(TravelopticsEffects.TIDAL_TORMENT, 60, 1, false, true));
         }

         if (this.shouldApplyReplenish() && owner != null) {
            int currentAmplifier = owner.hasEffect(TravelopticsEffects.REPLENISH_EFFECT)
               ? owner.getEffect(TravelopticsEffects.REPLENISH_EFFECT).getAmplifier() + 1
               : 0;
            int cappedAmplifier = Math.min(currentAmplifier, 7);
            owner.addEffect(new MobEffectInstance(TravelopticsEffects.REPLENISH_EFFECT, 50, cappedAmplifier, false, false, false));
         }
      }
   }

   private void spawnPassiveParticles() {
      if (this.level().isClientSide) {
         float radius = this.getRadius();
         if (this.tickCount % 4 == 0) {
            int sparkAmount = 1 + this.random.nextInt(2);

            for (int i = 0; i < sparkAmount; i++) {
               float velocity = 1.2F + this.random.nextFloat() * 0.6F;
               float yaw = (float)((double)(this.random.nextFloat() * 2.0F) * Math.PI);
               float motionY = 0.3F + this.random.nextFloat() * 0.5F;
               float motionX = velocity * Mth.cos(yaw);
               float motionZ = velocity * Mth.sin(yaw);
               double collidePosX = this.getX();
               double collidePosY = this.getY();
               double collidePosZ = this.getZ();
               this.level()
                  .addParticle(
                     new LightningParticleOptions(TOGeneralUtils.hexToRed("#57acdd"), TOGeneralUtils.hexToGreen("#57acdd"), TOGeneralUtils.hexToBlue("#57acdd")),
                     collidePosX,
                     collidePosY + 0.1,
                     collidePosZ,
                     (double)motionX,
                     (double)motionY,
                     (double)motionZ
                  );
            }
         }

         int bubbleCount = Math.max(1, Math.round(radius * 0.22F));

         for (int i = 0; i < bubbleCount; i++) {
            double angle = this.random.nextDouble() * 2.0 * Math.PI;
            double distance = this.random.nextDouble() * (double)radius;
            double particleX = this.getX() + Math.cos(angle) * distance;
            double particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
            double particleZ = this.getZ() + Math.sin(angle) * distance;
            double motionX = (this.random.nextDouble() - 0.5) * 0.05;
            double motionY = 0.15 + this.random.nextDouble() * 0.1;
            double motionZ = (this.random.nextDouble() - 0.5) * 0.05;
            this.level()
               .addParticle(
                  new ColorfulBubbleParticleOptions(TOGeneralUtils.hexToVector3f("#57acdd"), 1.0F, 10 + (int)(Math.random() * 5.0), true),
                  particleX,
                  particleY,
                  particleZ,
                  motionX,
                  motionY,
                  motionZ
               );
         }

         if (this.tickCount % 2 == 0) {
            int foamCount = Math.max(1, Math.round(radius * 0.2F));

            for (int i = 0; i < foamCount; i++) {
               double angle = this.random.nextDouble() * 2.0 * Math.PI;
               double distance = this.random.nextDouble() * (double)radius;
               double particleX = this.getX() + Math.cos(angle) * distance;
               double particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.2;
               double particleZ = this.getZ() + Math.sin(angle) * distance;
               int rand = this.random.nextInt(20) - 10;
               int r = Math.max(0, Math.min(255, TOGeneralUtils.hexToRed("#57acdd") + rand));
               int g = Math.max(0, Math.min(255, TOGeneralUtils.hexToGreen("#57acdd") + rand));
               int b = Math.max(0, Math.min(255, TOGeneralUtils.hexToBlue("#57acdd") + rand));
               double motionX = (this.random.nextDouble() - 0.5) * 0.1;
               double motionY = -0.01 - this.random.nextDouble() * 0.02;
               double motionZ = (this.random.nextDouble() - 0.5) * 0.1;
               this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.1F), particleX, particleY, particleZ, motionX, motionY, motionZ);
            }
         }
      }
   }

   private void spawnImpactParticles() {
      float radius = this.getRadius();

      for (int i = 0; i < 12; i++) {
         float angle = (float)((double)i * (Math.PI / 6));
         float velocity = 2.0F + this.random.nextFloat() * 1.5F;
         double d0 = this.getX();
         double d1 = this.getY() + 0.1;
         double d2 = this.getZ();
         double extraX = d0 + (double)(velocity * Mth.cos(angle));
         double extraY = d1 + 1.5 + (double)(this.random.nextFloat() * 1.5F);
         double extraZ = d2 + (double)(velocity * Mth.sin(angle));
         float red = (float)TOGeneralUtils.hexToRed("#57acdd") / 255.0F;
         float green = (float)TOGeneralUtils.hexToGreen("#57acdd") / 255.0F;
         float blue = (float)TOGeneralUtils.hexToBlue("#57acdd") / 255.0F;
         this.level()
            .addParticle(
               new NotSpinTrailParticleOptions(red, green, blue, 0.05F, 0.75F, 0.5F, 0.0, 80 + this.random.nextInt(40)), d0, d1, d2, extraX, extraY, extraZ
            );
      }

      this.spawnImpactBubblesAndFoam(radius);
   }

   private void spawnImpactBubblesAndFoam(float radius) {
      int bubbleCount = Math.round(radius * 2.0F);

      for (int i = 0; i < bubbleCount; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double distance = this.random.nextDouble() * (double)radius;
         double particleX = this.getX() + Math.cos(angle) * distance;
         double particleY = this.getY() + 0.1 + this.random.nextDouble() * 0.3;
         double particleZ = this.getZ() + Math.sin(angle) * distance;
         double motionX = (this.random.nextDouble() - 0.5) * 0.3;
         double motionY = 0.2 + this.random.nextDouble() * 0.3;
         double motionZ = (this.random.nextDouble() - 0.5) * 0.3;
         this.level()
            .addParticle(
               new ColorfulBubbleParticleOptions(TOGeneralUtils.hexToVector3f("#57acdd"), 1.0F, 10 + (int)(Math.random() * 5.0), true),
               particleX,
               particleY,
               particleZ,
               motionX,
               motionY,
               motionZ
            );
      }

      int foamCount = Math.round(radius);

      for (int i = 0; i < foamCount; i++) {
         double angle = this.random.nextDouble() * 2.0 * Math.PI;
         double distance = this.random.nextDouble() * (double)radius;
         double particleX = this.getX() + Math.cos(angle) * distance;
         double particleY = this.getY() + 0.2 + this.random.nextDouble() * 0.4;
         double particleZ = this.getZ() + Math.sin(angle) * distance;
         int rand = this.random.nextInt(30) - 15;
         int r = Math.max(0, Math.min(255, TOGeneralUtils.hexToRed("#57acdd") + rand));
         int g = Math.max(0, Math.min(255, TOGeneralUtils.hexToGreen("#57acdd") + rand));
         int b = Math.max(0, Math.min(255, TOGeneralUtils.hexToBlue("#57acdd") + rand));
         double motionX = (this.random.nextDouble() - 0.5) * 0.4;
         double motionY = 0.1 + this.random.nextDouble() * 0.2;
         double motionZ = (this.random.nextDouble() - 0.5) * 0.4;
         this.level().addParticle(new CustomPoofParticleOptions(r, g, b, 0.2F), particleX, particleY, particleZ, motionX, motionY, motionZ);
      }
   }

   public void onAntiMagic(MagicData playerMagicData) {
      this.discard();
   }

   public boolean isPushable() {
      return false;
   }

   public boolean canBeCollidedWith() {
      return true;
   }

   public boolean isPickable() {
      return true;
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      builder.define(DATA_RADIUS, 12.0F);
      builder.define(DATA_FIRST_IMPACT_DAMAGE, 5.0F);
      builder.define(DATA_PULSE_DAMAGE, 3.0F);
      builder.define(DATA_MAX_AGE_TICKS, 200);
      builder.define(DATA_IS_DROPPING, true);
   }

   public void addAdditionalSaveData(CompoundTag tag) {
      if (this.summonerUUID != null) {
         tag.putUUID("Summoner", this.summonerUUID);
      }

      tag.putFloat("Radius", this.getRadius());
      tag.putFloat("FirstImpactDamage", this.getFirstImpactDamage());
      tag.putFloat("PulseDamage", this.getPulseDamage());
      tag.putInt("MaxAgeTicks", this.getMaxAgeTicks());
      tag.putBoolean("IsDropping", this.isDropping());
      tag.putBoolean("HasDealtImpactDamage", this.hasDealtImpactDamage);
      tag.putInt("PulseTicker", this.pulseTicker);
      tag.putFloat("CustomGravity", this.customGravity);
      tag.putBoolean("ApplyReplenish", this.applyReplenish);
   }

   public void readAdditionalSaveData(CompoundTag tag) {
      if (tag.hasUUID("Summoner")) {
         this.summonerUUID = tag.getUUID("Summoner");
      }

      if (tag.contains("Radius")) {
         this.setRadius(tag.getFloat("Radius"));
      }

      if (tag.contains("FirstImpactDamage")) {
         this.setFirstImpactDamage(tag.getFloat("FirstImpactDamage"));
      }

      if (tag.contains("PulseDamage")) {
         this.setPulseDamage(tag.getFloat("PulseDamage"));
      }

      if (tag.contains("MaxAgeTicks")) {
         this.setMaxAgeTicks(tag.getInt("MaxAgeTicks"));
      }

      if (tag.contains("IsDropping")) {
         this.setIsDropping(tag.getBoolean("IsDropping"));
      }

      if (tag.contains("HasDealtImpactDamage")) {
         this.hasDealtImpactDamage = tag.getBoolean("HasDealtImpactDamage");
      }

      if (tag.contains("PulseTicker")) {
         this.pulseTicker = tag.getInt("PulseTicker");
      }

      if (tag.contains("CustomGravity")) {
         this.customGravity = tag.getFloat("CustomGravity");
      }

      if (tag.contains("ApplyReplenish")) {
         this.applyReplenish = tag.getBoolean("ApplyReplenish");
      }
   }

   private PlayState animationPredicate(AnimationState<?> event) {
      if (this.isDropping()) {
         event.getController().setAnimation(this.TRIDENT_DROP_ANIMATION);
      } else {
         event.getController().setAnimation(this.IDLE_ANIMATION);
      }

      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
