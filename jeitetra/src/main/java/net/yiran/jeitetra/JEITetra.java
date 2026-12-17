package net.yiran.jeitetra;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.yiran.jeitetra.effect.ItemEffectLangManager;

@Mod(value = JEITetra.MODID, dist = Dist.CLIENT)
public class JEITetra {
   public static final String MODID = "jeitetra";
   public static boolean TMRVLOAD;

   public JEITetra(IEventBus modEventBus, ModContainer modContainer) {
      modEventBus.addListener(ItemEffectLangManager.instance::onReload);
      modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC, "jeitetra-common.toml");
      TMRVLOAD = ModList.get().isLoaded("toomanyrecipeviewers");
   }
}
