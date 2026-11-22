package com.gametechbc.traveloptics.entity.projectiles.stellothorn_projectile;

import com.gametechbc.traveloptics.api.particle.AdvancedSphereParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.nightwarden_clone.nightwarden_drop_slam_clone.NightwardenDropSlamCloneEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.AbstractArrow.Pickup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class StellothornProjectileEntity extends AbstractArrow implements GeoEntity {
   private static final EntityDataAccessor<Boolean> RETURNING = SynchedEntityData.defineId(StellothornProjectileEntity.class, EntityDataSerializers.BOOLEAN);
   private static final EntityDataAccessor<Boolean> ENABLE_HEAL_ON_RETURN = SynchedEntityData.defineId(
      StellothornProjectileEntity.class, EntityDataSerializers.BOOLEAN
   );
   private static final EntityDataAccessor<Integer> ORIGINAL_SLOT = SynchedEntityData.defineId(
      StellothornProjectileEntity.class, EntityDataSerializers.INT
   );
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private int originalSlot = -1;
   private boolean healed = false;
   private final List<UUID> victims = new ArrayList<>();
   private float tridentDamage = 10.0F;
   private boolean triggeredEruption = false;
   private float cloneDamage = 6.0F;
   private boolean triggerAoEOnReturn = false;
   private boolean aoeTriggered = false;
   private ItemStack spearItem = new ItemStack((ItemLike)TravelopticsItems.STELLOTHORN.get());
   private final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("stellothorn_projectile_idle");
   private final AnimationController controller = new AnimationController(this, "scythe_controller", 0, this::animationPredicate);

   public StellothornProjectileEntity(EntityType entityType, Level level) {
      super(entityType, level);
   }

   public StellothornProjectileEntity(Level level, LivingEntity shooter, ItemStack itemStack) {
      super((EntityType)TravelopticsEntities.STELLOTHORN_PROJECTILE.get(), shooter, level, ItemStack.EMPTY, ItemStack.EMPTY);
      this.spearItem = itemStack.copy();
   }

   public StellothornProjectileEntity(Level level, double x, double y, double z) {
      super((EntityType)TravelopticsEntities.STELLOTHORN_PROJECTILE.get(), x, y, z, level, ItemStack.EMPTY, ItemStack.EMPTY);
   }

   protected ItemStack getDefaultPickupItem() {
      return new ItemStack((ItemLike)TravelopticsItems.STELLOTHORN.get());
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(RETURNING, false);
      builder.define(ENABLE_HEAL_ON_RETURN, false);
      builder.define(ORIGINAL_SLOT, -1);
   }

   protected ItemStack getPickupItem() {
      return this.spearItem;
   }

   public boolean isReturning() {
      return (Boolean)this.entityData.get(RETURNING);
   }

   public void setReturning(boolean returning) {
      this.entityData.set(RETURNING, returning);
   }

   public boolean isHealOnReturnEnabled() {
      return (Boolean)this.entityData.get(ENABLE_HEAL_ON_RETURN);
   }

   public void setHealOnReturnEnabled(boolean enabled) {
      this.entityData.set(ENABLE_HEAL_ON_RETURN, enabled);
   }

   public float getTridentDamage() {
      return this.tridentDamage;
   }

   public void setTridentDamage(float damage) {
      this.tridentDamage = damage;
   }

   public float getCloneDamage() {
      return this.cloneDamage;
   }

   public void setCloneDamage(float cloneDamage) {
      this.cloneDamage = cloneDamage;
   }

   public void setTriggerAoEOnReturn(boolean trigger) {
      this.triggerAoEOnReturn = trigger;
   }

   public boolean isTriggerAoEOnReturn() {
      return this.triggerAoEOnReturn;
   }

   public void setOriginalSlot(int slot) {
      this.originalSlot = slot;
      this.entityData.set(ORIGINAL_SLOT, slot);
   }

   public int getOriginalSlot() {
      return (Integer)this.entityData.get(ORIGINAL_SLOT);
   }

   protected float getWaterInertia() {
      return 0.99F;
   }

   public void tick() {
      super.tick();
      if (!this.isReturning() && this.tickCount >= 15) {
         this.beginReturn();
      }

      Entity entity = this.getOwner();
      if ((this.inGround || this.isNoPhysics()) && entity != null) {
         if (!this.isAcceptibleReturnOwner()) {
            if (!this.level().isClientSide && this.pickup == Pickup.ALLOWED) {
               this.spawnAtLocation(this.getPickupItem(), 0.1F);
            }

            this.discard();
         } else if (!this.isReturning()) {
            this.beginReturn();
         }
      }

      if (this.isReturning()) {
         Entity owner = this.getOwner();
         if (owner != null && this.isAcceptibleReturnOwner()) {
            Vec3 vec3 = owner.getEyePosition().subtract(this.position()).normalize();
            this.setNoPhysics(true);
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3.scale(0.3)));
            if (!this.healed && this.isHealOnReturnEnabled() && !this.victims.isEmpty() && owner instanceof LivingEntity livingOwner) {
               float healAmount = livingOwner.getMaxHealth() * 0.15F;
               livingOwner.heal(healAmount);
               this.healed = true;
            }
         }
      }

      if (!this.level().isClientSide) {
         AABB boundingBox = this.getBoundingBox();

         for (Entity target : this.level().getEntities(this, boundingBox)) {
            if (this.canHitEntity(target) && !this.victims.contains(target.getUUID())) {
               this.damageEntity(target);
            }
         }
      }

      if (this.tickCount % 5 == 0) {
         float pitch = 0.9F + this.random.nextFloat() * 0.2F;
         this.playSound((SoundEvent)TravelopticsSounds.NIGHTWARDEN_SWING.get(), 0.7F, pitch);
      }

      this.spawnParticles();
   }

   private void beginReturn() {
      this.setReturning(true);
      this.setNoPhysics(true);
      this.inGround = false;
      if (!this.aoeTriggered && this.triggerAoEOnReturn && !this.level().isClientSide) {
         this.aoeTriggered = true;
         float aoeRadius = 6.0F;
         float aoeDamage = this.getTridentDamage() * 0.5F;
         AABB area = new AABB(
            this.getX() - (double)aoeRadius,
            this.getY() - (double)aoeRadius,
            this.getZ() - (double)aoeRadius,
            this.getX() + (double)aoeRadius,
            this.getY() + (double)aoeRadius,
            this.getZ() + (double)aoeRadius
         );

         for (LivingEntity target : this.level().getEntitiesOfClass(LivingEntity.class, area, e -> e.isAlive() && e != this.getOwner())) {
            target.hurt(this.damageSources().trident(this, this.getOwner()), aoeDamage);
         }

         if (this.getOwner() != null) {
            this.level()
               .playSound(
                  null,
                  this.getOwner().getX(),
                  this.getOwner().getY(),
                  this.getOwner().getZ(),
                  (SoundEvent)TravelopticsSounds.END_ERUPTION_BLAST.get(),
                  SoundSource.PLAYERS,
                  0.8F,
                  1.0F
               );
         }

         AdvancedSphereParticleManager.spawnParticles(
            this.level(),
            this.getX(),
            this.getY(),
            this.getZ(),
            70,
            TravelopticsParticleHelper.ABYSS_SPIKE_PARTICLE,
            ParticleDirection.OUTWARD,
            8.0,
            true
         );
         MagicManager.spawnParticles(
            this.level(),
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.ENDER.get()).getTargetingColor(), aoeRadius),
            this.getX(),
            this.getY() + 0.165F,
            this.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
      }
   }

   protected boolean tryPickup(Player player) {
      Entity entity = this.getOwner();
      if (entity != null && !entity.equals(player)) {
         return false;
      } else {
         if (this.pickup == Pickup.CREATIVE_ONLY) {
            int originalSlot = this.getOriginalSlot();
            if (originalSlot >= 0 && originalSlot < 9) {
               ItemStack currentItem = player.getInventory().getItem(originalSlot);
               if (ItemStack.isSameItem(currentItem, this.getPickupItem())) {
                  player.take(this, 1);
                  this.discard();
                  return true;
               }
            }
         }

         int originalSlot = this.getOriginalSlot();
         if (originalSlot >= 0 && originalSlot < 9) {
            ItemStack currentItem = player.getInventory().getItem(originalSlot);
            if (currentItem.isEmpty()) {
               player.getInventory().setItem(originalSlot, this.getPickupItem());
               player.take(this, 1);
               this.discard();
               return true;
            } else if (ItemStack.isSameItem(currentItem, this.getPickupItem()) && currentItem.getCount() < currentItem.getMaxStackSize()) {
               currentItem.grow(1);
               player.take(this, 1);
               this.discard();
               return true;
            } else {
               ItemStack tridentItem = this.getPickupItem();
               boolean movedItem = false;

               for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                  if (i != originalSlot) {
                     ItemStack slotItem = player.getInventory().getItem(i);
                     if (slotItem.isEmpty()) {
                        player.getInventory().setItem(i, currentItem.copy());
                        player.getInventory().setItem(originalSlot, tridentItem);
                        player.take(this, 1);
                        this.discard();
                        movedItem = true;
                        break;
                     }

                     if (ItemStack.isSameItem(slotItem, currentItem) && slotItem.getCount() + currentItem.getCount() <= slotItem.getMaxStackSize()) {
                        slotItem.grow(currentItem.getCount());
                        player.getInventory().setItem(originalSlot, tridentItem);
                        player.take(this, 1);
                        this.discard();
                        movedItem = true;
                        break;
                     }
                  }
               }

               if (!movedItem) {
                  player.drop(currentItem, false);
                  player.getInventory().setItem(originalSlot, tridentItem);
                  player.take(this, 1);
                  this.discard();
               }

               return true;
            }
         } else {
            return super.tryPickup(player);
         }
      }
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (!this.level().isClientSide) {
      }
   }

   private boolean isAcceptibleReturnOwner() {
      Entity entity = this.getOwner();
      return entity != null && entity.isAlive() ? !(entity instanceof ServerPlayer) || !entity.isSpectator() : false;
   }

   protected boolean canHitEntity(Entity entity) {
      return entity != this.getOwner() && super.canHitEntity(entity);
   }

   private void damageEntity(Entity target) {
      if (!this.victims.contains(target.getUUID())) {
         float baseDamage = this.getTridentDamage();

         Entity attacker = this.getOwner();
         DamageSource damageSource = this.damageSources().trident(this, (Entity)(attacker == null ? this : attacker));
         if (this.level() instanceof ServerLevel serverLevel) {
            baseDamage = EnchantmentHelper.modifyDamage(serverLevel, this.spearItem, target, damageSource, baseDamage);
         }
         if (target.hurt(damageSource, baseDamage)) {
            if (target.getType() == EntityType.ENDERMAN) {
               return;
            }

            if (target instanceof LivingEntity livingTarget) {
               if (attacker instanceof LivingEntity livingAttacker) {
                  EnchantmentHelper.doPostAttackEffects((ServerLevel)((Entity)livingAttacker).level(), livingTarget, ((Entity)livingAttacker).damageSources().mobAttack((LivingEntity)livingAttacker));
               }
            }

            if (!this.triggeredEruption && attacker instanceof LivingEntity livingAttacker) {
               this.triggeredEruption = true;
               NightwardenDropSlamCloneEntity clone = new NightwardenDropSlamCloneEntity(this.level(), livingAttacker);
               clone.moveTo(target.getX(), target.getY() + 6.5, target.getZ(), target.getYRot(), 0.0F);
               clone.setRadius(3.5F);
               clone.setDamage(this.getCloneDamage());
               clone.setHpBasedDamagePercent(0.0F);
               clone.setDownwardSpeed(-0.5F);
               clone.setShouldApplyEffect(true);
               this.level().addFreshEntity(clone);
            }

            this.victims.add(target.getUUID());
         }

         this.playSound((SoundEvent)ACSoundRegistry.LIMESTONE_SPEAR_HIT.get(), 1.0F, 1.0F);
      }
   }

   protected void onHitEntity(EntityHitResult hitResult) {
   }

   public boolean isNoGravity() {
      return true;
   }

   public void spawnParticles() {
      if (this.level().isClientSide) {
         float width = (float)this.getBoundingBox().getXsize();
         float step = 0.25F;
         float radians = (float) (Math.PI / 180.0) * this.getYRot();
         float speed = 0.1F;
         int totalParticles = (int)(width / step);
         float rareChance = 0.2F;

         for (int i = 0; i < totalParticles; i++) {
            double x = this.getX();
            double y = this.getY();
            double z = this.getZ();
            double offset = (double)step * ((double)i - (double)totalParticles / 2.0);
            double rotX = offset * Math.cos((double)radians);
            double rotZ = -offset * Math.sin((double)radians);
            double dx = Math.random() * (double)speed * 2.0 - (double)speed;
            double dy = Math.random() * (double)speed * 2.0 - (double)speed;
            double dz = Math.random() * (double)speed * 2.0 - (double)speed;
            if (this.random.nextFloat() < rareChance) {
               this.level().addParticle(ParticleTypes.END_ROD, x + rotX + dx, y + dy, z + rotZ + dz, dx, dy, dz);
            } else {
               this.level().addParticle(TravelopticsParticleHelper.LIGHT_PURPLE_GLOWING_ENCHANT, x + rotX + dx, y + dy, z + rotZ + dz, dx, dy, dz);
            }
         }
      }
   }

   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return SoundEvents.EMPTY;
   }

   public boolean shouldRender(double x, double y, double z) {
      return true;
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("TridentDamage", this.tridentDamage);
      compound.put("Trident", this.spearItem.save(this.registryAccess(), new CompoundTag()));
      compound.putFloat("CloneDamage", this.cloneDamage);
      compound.putBoolean("HealOnReturn", this.isHealOnReturnEnabled());
      compound.putBoolean("HealedOnce", this.healed);
      compound.putInt("OriginalSlot", this.originalSlot);
      CompoundTag victimsTag = new CompoundTag();

      for (int i = 0; i < this.victims.size(); i++) {
         victimsTag.putUUID("victim_" + i, this.victims.get(i));
      }

      victimsTag.putInt("victimCount", this.victims.size());
      compound.put("Victims", victimsTag);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TridentDamage")) {
         this.tridentDamage = compound.getFloat("TridentDamage");
      }

      if (compound.contains("Trident", 10)) {
         this.spearItem = ItemStack.parseOptional(this.registryAccess(), compound.getCompound("Trident"));
      }

      if (compound.contains("CloneDamage")) {
         this.cloneDamage = compound.getFloat("CloneDamage");
      }

      if (compound.contains("HealOnReturn")) {
         this.setHealOnReturnEnabled(compound.getBoolean("HealOnReturn"));
      }

      if (compound.contains("HealedOnce")) {
         this.healed = compound.getBoolean("HealedOnce");
      }

      if (compound.contains("OriginalSlot")) {
         this.originalSlot = compound.getInt("OriginalSlot");
      }

      if (compound.contains("Victims")) {
         CompoundTag victimsTag = compound.getCompound("Victims");
         int victimCount = victimsTag.getInt("victimCount");
         this.victims.clear();

         for (int i = 0; i < victimCount; i++) {
            if (victimsTag.hasUUID("victim_" + i)) {
               this.victims.add(victimsTag.getUUID("victim_" + i));
            }
         }
      }
   }

   private PlayState animationPredicate(AnimationState<?> event) {
      AnimationController<?> controller = event.getController();
      controller.setAnimation(this.ANIMATION_LOOP);
      return PlayState.CONTINUE;
   }

   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{this.controller});
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }
}
