package com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.zaevorath_boss.ZaevorathBossEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

public class ZaevorathReturnHomeHandler {
   public static final int HORIZONTAL_RADIUS = 6;
   public static final int VERTICAL_TOLERANCE = 2;

   public void tick(ZaevorathBossEntity boss, BlockPos homePos) {
      if (!homePos.equals(BlockPos.ZERO)) {
         Vec3 bossPos = boss.position();
         double homeCenterX = (double)homePos.getX() + 0.5;
         double homeCenterY = (double)homePos.getY();
         double homeCenterZ = (double)homePos.getZ() + 0.5;
         double dx = bossPos.x - homeCenterX;
         double dz = bossPos.z - homeCenterZ;
         double horizontalDistSq = dx * dx + dz * dz;
         double dy = bossPos.y - homeCenterY;
         boolean tooFarHorizontal = horizontalDistSq > 36.0;
         boolean tooFarVertical = dy > 2.0 || dy < -2.0;
         if (tooFarHorizontal || tooFarVertical) {
            this.teleportHome(boss, homePos);
         }
      }
   }

   private void teleportHome(ZaevorathBossEntity boss, BlockPos homePos) {
      boss.moveTo((double)homePos.getX(), (double)homePos.getY(), (double)homePos.getZ() + 0.5, boss.getYRot(), boss.getXRot());
      boss.setDeltaMovement(Vec3.ZERO);
   }
}
