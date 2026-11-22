package com.gametechbc.traveloptics.entity.projectiles.aqua_trident;

import com.gametechbc.traveloptics.entity.projectiles.maelstrom.MaelstromEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.util.TravelopticsParticleHelper;
import com.github.L_Ender.cataclysm.entity.effect.Bolt_strike_Entity;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.item.ACItemRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import javax.annotation.Nullable;
import net.minecraft.core.particles.ParticleOptions;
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
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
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

public class EternalMaelstromTridentEntity extends AbstractArrow implements GeoEntity {
   private static final EntityDataAccessor<Integer> ORIGINAL_SLOT = SynchedEntityData.defineId(
      EternalMaelstromTridentEntity.class, EntityDataSerializers.INT
   );
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private int originalSlot = -1;
   private boolean dealtDamage;
   private float tridentDamage = 10.0F;
   private float boltstrikeDamage = 10.0F;
   private float aoeDamageMultiplier = 0.3F;
   private ItemStack spearItem = new ItemStack((ItemLike)ACItemRegistry.EXTINCTION_SPEAR.get());
   private static final EntityDataAccessor<Boolean> WIGGLING = SynchedEntityData.defineId(EternalMaelstromTridentEntity.class, EntityDataSerializers.BOOLEAN);
   private int ticksWiggling = 0;
   private final RawAnimation ANIMATION_LOOP = RawAnimation.begin().thenLoop("idle");
   private final AnimationController controller = new AnimationController(this, "note_controller", 0, this::animationPredicate);

   public EternalMaelstromTridentEntity(EntityType entityType, Level level) {
      super(entityType, level);
   }

   public EternalMaelstromTridentEntity(Level level, LivingEntity shooter, ItemStack itemStack) {
      super((EntityType)TravelopticsEntities.ETERNAL_MAELSTROM_TRIDENT_ENTITY.get(), shooter, level, ItemStack.EMPTY, ItemStack.EMPTY);
      this.spearItem = itemStack.copy();
   }

   public EternalMaelstromTridentEntity(Level level, double x, double y, double z) {
      super((EntityType)TravelopticsEntities.ETERNAL_MAELSTROM_TRIDENT_ENTITY.get(), x, y, z, level, ItemStack.EMPTY, ItemStack.EMPTY);
   }

   protected ItemStack getDefaultPickupItem() {
      return new ItemStack((ItemLike)ACItemRegistry.EXTINCTION_SPEAR.get());
   }

   protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) {
      super.defineSynchedData(builder);
      builder.define(WIGGLING, false);
      builder.define(ORIGINAL_SLOT, -1);
   }

   protected ItemStack getPickupItem() {
      return this.spearItem;
   }

   @Nullable
   protected EntityHitResult findHitEntity(Vec3 vec3, Vec3 vec31) {
      return this.dealtDamage ? null : super.findHitEntity(vec3, vec31);
   }

   public float getTridentDamage() {
      return this.tridentDamage;
   }

   public void setTridentDamage(float damage) {
      this.tridentDamage = damage;
   }

   public float getBoltstrikeDamage() {
      return this.boltstrikeDamage;
   }

   public void setBoltstrikeDamage(float boltstrikeDamage) {
      this.boltstrikeDamage = boltstrikeDamage;
   }

   public float getAoeDamageMultiplier() {
      return this.aoeDamageMultiplier;
   }

   public void setAoeDamageMultiplier(float multiplier) {
      this.aoeDamageMultiplier = multiplier;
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
      Entity entity = this.getOwner();
      if ((this.inGround || this.isNoPhysics()) && entity != null) {
         if (!this.isAcceptibleReturnOwner()) {
            if (!this.level().isClientSide && this.pickup == Pickup.ALLOWED) {
               this.spawnAtLocation(this.getPickupItem(), 0.1F);
            }

            this.discard();
         } else if (this.isWiggling()) {
            if (this.ticksWiggling++ > 20) {
               this.setWiggling(false);
               if (!this.dealtDamage) {
                  this.explodeOnGround();
               } else {
                  this.explode();
               }
            }
         } else {
            Vec3 vec3 = entity.getEyePosition().subtract(this.position());
            if (!this.isNoPhysics()) {
               this.setDeltaMovement(Vec3.ZERO);
            }

            this.setNoPhysics(true);
            if (this.level().isClientSide) {
               this.yOld = this.getY();
            }

            double d0 = 0.3;
            this.setDeltaMovement(this.getDeltaMovement().scale(0.95).add(vec3.normalize().scale(d0)));
         }
      }

      if (this.level().isClientSide && !this.inGround) {
         AABB boundingBox = this.getBoundingBox();
         int particleCount = 4 + this.random.nextInt(6);

         for (int i = 0; i < particleCount; i++) {
            double x = boundingBox.minX + this.random.nextDouble() * (boundingBox.maxX - boundingBox.minX);
            double y = boundingBox.minY + this.random.nextDouble() * (boundingBox.maxY - boundingBox.minY);
            double z = boundingBox.minZ + this.random.nextDouble() * (boundingBox.maxZ - boundingBox.minZ);
            Vec3 motion = this.getDeltaMovement().scale(-0.2F);
            if ((double)this.random.nextFloat() < 0.85) {
               this.level().addAlwaysVisibleParticle(TravelopticsParticleHelper.WATER_BUBBLE, true, x, y, z, motion.x, motion.y, motion.z);
            } else {
               this.level().addAlwaysVisibleParticle(ParticleTypes.END_ROD, true, x, y, z, motion.x, motion.y, motion.z);
            }
         }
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

   private void explode() {
      if (this.getOwner() instanceof LivingEntity) {
         LivingEntity var10000 = (LivingEntity)this.getOwner();
      } else {
         Object var2 = null;
      }

      this.playSound((SoundEvent)TravelopticsSounds.MAELSTROM_TRIDENT_RETURN.get(), 2.5F, 1.0F);
   }

   private void explodeOnGround() {
      LivingEntity owner = this.getOwner() instanceof LivingEntity ? (LivingEntity)this.getOwner() : null;
      Bolt_strike_Entity bolt = new Bolt_strike_Entity(
         this.level(), this.getX(), this.getY(), this.getZ(), 0.0F, 10, this.getBoltstrikeDamage(), owner
      );
      bolt.setR(0);
      bolt.setG(66);
      bolt.setB(106);
      this.level().addFreshEntity(bolt);
      MaelstromEntity maelstrom = new MaelstromEntity(this.level());
      maelstrom.moveTo(this.getX(), this.getY(), this.getZ());
      maelstrom.setOwner(owner);
      maelstrom.setRadius(4.0F);
      maelstrom.setDuration(100);
      maelstrom.setPullScale(0.5);
      this.level().addFreshEntity(maelstrom);
      this.playSound((SoundEvent)TravelopticsSounds.MAELSTROM_TRIDENT_RETURN.get(), 2.5F, 1.0F);
      MagicManager.spawnParticles(this.level(), ParticleHelper.FOG, this.getX(), this.getY() + 15.5, this.getZ(), 3, 0.0, 0.0, 0.0, 0.1, true);
   }

   protected void onHitBlock(BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      this.setWiggling(true);
      if (!this.level().isClientSide) {
         MagicManager.spawnParticles(
            this.level(),
            (ParticleOptions)ACParticleRegistry.BIG_SPLASH.get(),
            this.getX(),
            this.getY() + 0.2,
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

   private boolean isAcceptibleReturnOwner() {
      Entity entity = this.getOwner();
      return entity != null && entity.isAlive() ? !(entity instanceof ServerPlayer) || !entity.isSpectator() : false;
   }

   protected void onHitEntity(EntityHitResult hitResult) {
      Entity target = hitResult.getEntity();
      float baseDamage = this.getTridentDamage();

      Entity attacker = this.getOwner();
      DamageSource damageSource = this.damageSources().trident(this, (Entity)(attacker == null ? this : attacker));
      if (this.level() instanceof ServerLevel serverLevel) {
         baseDamage = EnchantmentHelper.modifyDamage(serverLevel, this.spearItem, target, damageSource, baseDamage);
      }
      this.dealtDamage = true;
      if (target.hurt(damageSource, baseDamage)) {
         if (target.getType() == EntityType.ENDERMAN) {
            return;
         }

         if (target instanceof LivingEntity livingTarget) {
            if (attacker instanceof LivingEntity livingAttacker) {
               EnchantmentHelper.doPostAttackEffects((ServerLevel)((Entity)livingAttacker).level(), livingTarget, ((Entity)livingAttacker).damageSources().mobAttack((LivingEntity)livingAttacker));
            }
            if (livingTarget.hasEffect(TravelopticsEffects.TIDAL_TORMENT)) {
               double radius = 5.0;
               float aoeDamage = baseDamage * this.getAoeDamageMultiplier();

               for (LivingEntity affectedEntity : this.level()
                  .getEntitiesOfClass(
                     LivingEntity.class,
                     livingTarget.getBoundingBox().inflate(radius),
                     entity -> entity != livingTarget && entity.hasEffect(TravelopticsEffects.TIDAL_TORMENT)
                  )) {
                  MagicManager.spawnParticles(
                     this.level(),
                     TravelopticsParticleHelper.WATER_BUBBLE,
                     affectedEntity.getX(),
                     affectedEntity.getY() + 2.5,
                     affectedEntity.getZ(),
                     15,
                     0.0,
                     0.0,
                     0.0,
                     0.3,
                     false
                  );
                  affectedEntity.hurt(damageSource, aoeDamage);
               }
            }
         }
      }

      this.setDeltaMovement(Vec3.ZERO);
      this.setNoPhysics(true);
      this.inGround = true;
      this.playSound((SoundEvent)ACSoundRegistry.LIMESTONE_SPEAR_HIT.get(), 1.0F, 1.0F);
   }

   protected SoundEvent getDefaultHitGroundSoundEvent() {
      return (SoundEvent)TravelopticsSounds.MAELSTROM_TRIDENT_IMPACT.get();
   }

   public boolean shouldRender(double x, double y, double z) {
      return true;
   }

   public boolean isWiggling() {
      return (Boolean)this.entityData.get(WIGGLING);
   }

   public void setWiggling(boolean wiggling) {
      this.entityData.set(WIGGLING, wiggling);
   }

   public void addAdditionalSaveData(CompoundTag compound) {
      super.addAdditionalSaveData(compound);
      compound.putFloat("TridentDamage", this.tridentDamage);
      compound.putFloat("BoltstrikeDamage", this.boltstrikeDamage);
      compound.putFloat("AoeDamageMultiplier", this.aoeDamageMultiplier);
      compound.put("Trident", this.spearItem.save(this.registryAccess(), new CompoundTag()));
      compound.putBoolean("DealtDamage", this.dealtDamage);
      compound.putInt("OriginalSlot", this.originalSlot);
   }

   public void readAdditionalSaveData(CompoundTag compound) {
      super.readAdditionalSaveData(compound);
      if (compound.contains("TridentDamage")) {
         this.tridentDamage = compound.getFloat("TridentDamage");
      }

      if (compound.contains("BoltstrikeDamage")) {
         this.boltstrikeDamage = compound.getFloat("BoltstrikeDamage");
      }

      if (compound.contains("AoeDamageMultiplier")) {
         this.aoeDamageMultiplier = compound.getFloat("AoeDamageMultiplier");
      }

      if (compound.contains("Trident", 10)) {
         this.spearItem = ItemStack.parseOptional(this.registryAccess(), compound.getCompound("Trident"));
      }

      this.dealtDamage = compound.getBoolean("DealtDamage");
      if (compound.contains("OriginalSlot")) {
         this.originalSlot = compound.getInt("OriginalSlot");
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
