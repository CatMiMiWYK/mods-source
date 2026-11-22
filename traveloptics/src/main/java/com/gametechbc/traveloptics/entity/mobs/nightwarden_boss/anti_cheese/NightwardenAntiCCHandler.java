package com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.anti_cheese;

import com.gametechbc.traveloptics.entity.mobs.nightwarden_boss.NightwardenBossEntity;
import com.gametechbc.traveloptics.entity.projectiles.supernova.supermassive_black_hole.SupermassiveBlackHoleEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import io.redspace.ironsspellbooks.registries.EntityRegistry;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class NightwardenAntiCCHandler {
   private static final Map<EntityType<?>, Vec3> CHECK_ENTITIES = Map.of(
      (EntityType<?>)EntityRegistry.ROOT.get(),
      new Vec3(5.0, 2.5, 2.5),
      (EntityType<?>)EntityRegistry.BLACK_HOLE.get(),
      new Vec3(25.0, 12.5, 12.5),
      (EntityType<?>)TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get(),
      new Vec3(25.0, 12.5, 12.5),
      (EntityType<?>)TravelopticsEntities.AQUA_VORTEX_ENTITY.get(),
      new Vec3(20.0, 10.0, 10.0),
      (EntityType<?>)EntityRegistry.SCULK_TENTACLE.get(),
      new Vec3(15.0, 7.5, 7.5)
   );

   public static void tick(NightwardenBossEntity boss) {
      if (!boss.level().isClientSide && boss.tickCount % 60 == 0) {
         Level level = boss.level();
         BlockPos pos = boss.blockPosition();

         for (Entry<EntityType<?>, Vec3> entry : CHECK_ENTITIES.entrySet()) {
            EntityType<?> type = entry.getKey();
            Vec3 range = entry.getValue();
            AABB box = new AABB(
               (double)pos.getX() - range.x,
               (double)pos.getY() - range.z,
               (double)pos.getZ() - range.x,
               (double)pos.getX() + range.x,
               (double)pos.getY() + range.y,
               (double)pos.getZ() + range.x
            );

            for (Entity e : level.getEntitiesOfClass(Entity.class, box, ex -> ex.getType() == type)) {
               if (type == TravelopticsEntities.SUPERMASSIVE_BLACK_HOLE.get()) {
                  if (e instanceof SupermassiveBlackHoleEntity) {
                     SupermassiveBlackHoleEntity bh = (SupermassiveBlackHoleEntity)e;
                     if (bh.getOwner() != boss) {
                        e.discard();
                     }
                  }
               } else {
                  e.discard();
               }
            }
         }
      }
   }
}
