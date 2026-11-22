package com.inolia_zaicek.more_mod_tetra.Mixins;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Event.MMTFluidCollisionEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({Entity.class})
public class MMTEntityMixin {
   @ModifyVariable(
      method = {"move"},
      ordinal = 1,
      index = 3,
      name = {"vec32"},
      at = @At(
         value = "INVOKE_ASSIGN",
         target = "Lnet/minecraft/world/entity/Entity;collide(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/Vec3;"
      )
   )
   public Vec3 fluidCollision(Vec3 original) {
      Entity level = (Entity)(Object)this;
      if (level instanceof LivingEntity entity) {
         if (original.y > 0.0) {
            return original;
         } else {
            Level levelx = entity.getCommandSenderWorld();
            int[][] offsets = new int[][]{
               {1, 0, 1}, {1, 0, 0}, {1, -1, 0}, {1, 0, -1}, {0, 0, 1}, {0, 0, 0}, {0, -1, 0}, {0, 0, -1}, {-1, 0, 1}, {-1, 0, 0}, {-1, -1, 0}, {-1, 0, -1}
            };
            double highestValue = original.y;
            FluidState highestFluid = null;

            for (int[] offset : offsets) {
               BlockPos sourcePos = entity.blockPosition();
               BlockPos pos = new BlockPos(sourcePos.getX() + offset[0], sourcePos.getY() + offset[1], sourcePos.getZ() + offset[2]);
               FluidState fluidState = levelx.getFluidState(pos);
               if (!fluidState.isEmpty()) {
                  VoxelShape shape = Shapes.block().move((double)pos.getX(), (double)((float)pos.getY() + fluidState.getOwnHeight()), (double)pos.getZ());
                  if (Shapes.joinIsNotEmpty(shape, Shapes.create(entity.getBoundingBox().inflate(0.5)), BooleanOp.AND)) {
                     double height = shape.max(Axis.Y) - entity.getY() - 1.0;
                     if (highestValue < height) {
                        highestValue = height;
                        highestFluid = fluidState;
                     }
                  }
               }
            }

            if (highestFluid == null) {
               return original;
            } else {
               MMTFluidCollisionEvent event = new MMTFluidCollisionEvent(entity, highestFluid);
               NeoForge.EVENT_BUS.post(event);
               if (event.isCanceled()) {
                  entity.fallDistance = 0.0F;
                  entity.setOnGround(true);
                  return new Vec3(original.x, highestValue, original.z);
               } else {
                  return original;
               }
            }
         }
      } else {
         return original;
      }
   }
}
