package com.gametechbc.traveloptics.api.system_hack;

import java.util.UUID;
import net.minecraft.resources.ResourceLocation;

public interface ISystemHackProgressEntity {
   int getCompletedHackLevels(UUID var1);

   void setCompletedHackLevels(UUID var1, int var2);

   default ResourceLocation getHackRewardTable(SystemHackLevel level) {
      return level.rewardTable();
   }
}
