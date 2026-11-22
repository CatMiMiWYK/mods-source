package com.gametechbc.traveloptics.api.utils;

import java.util.List;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;

public class TOEntityUtils {
   public static <T extends Entity> List<T> getEntitiesInRange(Entity entity, Class<T> entityType, double range) {
      AABB boundingBox = entity.getBoundingBox().inflate(range);
      return entity.level().getEntitiesOfClass(entityType, boundingBox);
   }
}
