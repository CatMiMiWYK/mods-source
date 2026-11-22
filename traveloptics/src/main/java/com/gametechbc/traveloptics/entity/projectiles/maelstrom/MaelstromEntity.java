package com.gametechbc.traveloptics.entity.projectiles.maelstrom;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.entity.mobs.AntiMagicSusceptible;
import io.redspace.ironsspellbooks.entity.spells.AoeEntity;
import java.util.Optional;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.projectile.Projectile;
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

public class MaelstromEntity extends AoeEntity implements GeoEntity, AntiMagicSusceptible {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private final RawAnimation SPIN_ANIMATION = RawAnimation.begin().thenPlay("spin_once");
   private int age;
   private double pullScale = 0.5;
   private final AnimationController controller = new AnimationController(this, "maelstrom_controller", 0, this::animationPredicate);

   public MaelstromEntity(EntityType<MaelstromEntity> entityType, Level level) {
      super(entityType, level);
      this.age = 0;
      this.reapplicationDelay = 30;
      this.setCircular();
   }

   public MaelstromEntity(Level level) {
      this(TravelopticsEntities.MAELSTROM_ENTITY.get(), level);
   }

   public double getPullScale() {
      return this.pullScale;
   }

   public void setPullScale(double pullScale) {
      this.pullScale = pullScale;
   }

   public void tick() {
      super.tick();
      this.age++;
      if (this.level().isClientSide && this.age == 22 && !this.isSilent()) {
         this.level()
            .playLocalSound(
               this.getX(),
               this.getY(),
               this.getZ(),
               (SoundEvent)ModSounds.EMP_ACTIVATED.get(),
               this.getSoundSource(),
               2.5F,
               this.random.nextFloat() * 0.2F + 0.85F,
               false
            );
      }

      if (!this.level().isClientSide && this.age >= 100) {
         this.discard();
      } else if (this.age >= 5 && this.age < 95) {
         if (!this.level().isClientSide && this.age % 2 == 0) {
            Vec3 center = this.position();
            float radius = this.getRadius();
            LivingEntity owner = this.getOwner() instanceof LivingEntity ? (LivingEntity)this.getOwner() : null;

            for (LivingEntity entity : this.level()
               .getEntitiesOfClass(
                  LivingEntity.class,
                  new AABB(
                     center.x - (double)radius,
                     center.y - (double)radius,
                     center.z - (double)radius,
                     center.x + (double)radius,
                     center.y + (double)radius,
                     center.z + (double)radius
                  ),
                  entityx -> entityx != owner && owner != null ? !this.isAlly(owner, entityx) && !this.isTamed(entityx) : false
               )) {
               Vec3 entityPos = entity.position();
               Vec3 directionToCenter = center.subtract(entityPos);
               double distance = directionToCenter.length();
               if (distance > 0.5) {
                  Vec3 pullForce = directionToCenter.normalize().scale(this.getPullScale() * (distance / (double)radius));
                  entity.setDeltaMovement(entity.getDeltaMovement().scale(0.8).add(pullForce));
                  entity.hurtMarked = true;
               }
            }
         }
      }
   }

   private boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   private boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public void onAntiMagic(MagicData playerMagicData) {
   }

   public void applyEffect(LivingEntity target) {
      target.addEffect(new MobEffectInstance(TravelopticsEffects.TIDAL_TORMENT, 50, 1, false, false, false));
   }

   public float getParticleCount() {
      return 0.1F * this.getRadius();
   }

   protected float particleYOffset() {
      return 0.25F;
   }

   protected float getParticleSpeedModifier() {
      return 1.4F;
   }

   public Optional<ParticleOptions> getParticle() {
      return Optional.empty();
   }

   protected boolean canHitTargetForGroundContext(LivingEntity target) {
      return true;
   }

   protected void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putDouble("PullScale", this.pullScale);
      compound.putInt("Age", this.age);
   }

   protected void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("PullScale")) {
         this.pullScale = compound.getDouble("PullScale");
      }

      if (compound.contains("Age")) {
         this.age = compound.getInt("Age");
      }
   }

   private PlayState animationPredicate(AnimationState event) {
      event.getController().setAnimation(this.SPIN_ANIMATION);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllerRegistrar) {
      controllerRegistrar.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
