package io.github.createdelight.tetrainsight;

import com.mojang.logging.LogUtils;
import io.github.createdelight.tetrainsight.client.TetraInsightClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(value = TetraInsight.MOD_ID, dist = Dist.CLIENT)
public final class TetraInsight {
   public static final String MOD_ID = "tetra_insight";
   public static final Logger LOGGER = LogUtils.getLogger();

   public TetraInsight(IEventBus modEventBus, ModContainer modContainer) {
      TetraInsightClient.init(modEventBus);
   }
}
