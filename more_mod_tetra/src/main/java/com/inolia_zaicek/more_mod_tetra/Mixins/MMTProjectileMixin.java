package com.inolia_zaicek.more_mod_tetra.Mixins;

import com.inolia_zaicek.more_mod_tetra.Util.MMTEntityUtil;
import com.inolia_zaicek.more_mod_tetra.Util.MMTTargetMode;
import java.util.function.Predicate;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Projectile.class})
public abstract class MMTProjectileMixin extends Entity implements MMTTargetMode {
   @Unique
   private double mmt$initialSpeed = 0.0;
   @Unique
   private boolean mmt$speedRecorded = false;
   @Unique
   private Predicate<Entity> mmt$targetMode = null;

   public MMTProjectileMixin(EntityType<?> type, Level level) {
      super(type, level);
   }

   @Override
   public void mmt$setMode(Predicate<Entity> targetMode) {
      this.mmt$targetMode = targetMode;
   }

   @Nullable
   @Override
   public Predicate<Entity> mmt$getMode() {
      return this.mmt$targetMode;
   }

   @Inject(
      method = {"tick"},
      at = {@At("HEAD")}
   )
   private void mmt$recordInitialSpeed(CallbackInfo ci) {
      if (!this.mmt$speedRecorded) {
         this.mmt$initialSpeed = this.getDeltaMovement().length();
         this.mmt$speedRecorded = true;
      }
   }

   @Inject(
      method = {"onHit"},
      at = {@At("TAIL")}
   )
   private void mmt$onHit(HitResult pResult, CallbackInfo ci) {
      if (pResult.getType() != Type.MISS) {
         this.mmt$setMode(null);
      }
   }

   @Inject(
      method = {"tick"},
      at = {@At("TAIL")}
   )
   private void mmt$moveTowardsTarget(CallbackInfo ci) {
      if (this.mmt$targetMode != null && !this.onGround()) {
         MMTEntityUtil.moveTowardsTargetWithSpeed(this, this.mmt$initialSpeed);
      }
   }
}
