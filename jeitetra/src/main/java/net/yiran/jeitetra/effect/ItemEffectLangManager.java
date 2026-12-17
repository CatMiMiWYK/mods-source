package net.yiran.jeitetra.effect;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.util.Unit;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.yiran.jeitetra.util.I18nWrapper;
import se.mickelus.tetra.effect.ItemEffect;

public class ItemEffectLangManager {
   public static ItemEffectLangManager instance = new ItemEffectLangManager();
   public Map<ItemEffect, String> nameMap = new HashMap<>(100);
   public Map<ItemEffect, String> descMap = new HashMap<>(100);

   public void onReload(RegisterClientReloadListenersEvent event) {
      event.registerReloadListener(
         (stage, resourceManager, preparationsProfiler, reloadProfiler, backgroundExecutor, gameExecutor) -> stage.wait(Unit.INSTANCE).thenRunAsync(() -> {
               reloadProfiler.push("listener");
               this.clearCache();
               reloadProfiler.pop();
            }, gameExecutor)
      );
   }

   public void clearCache() {
      this.nameMap.clear();
      this.descMap.clear();
   }

   public String getName(ItemEffect itemEffect) {
      return I18nWrapper.get(this.getNameKey(itemEffect));
   }

   public String getNameKey(ItemEffect effect) {
      if (this.nameMap.containsKey(effect)) {
         return this.nameMap.get(effect);
      } else {
         String name = ItemEffectLangHelper.getDisplayKey(effect);
         name = this.getEndLang(name);
         this.nameMap.put(effect, name);
         return name;
      }
   }

   public String getDescKey(ItemEffect effect) {
      if (this.descMap.containsKey(effect)) {
         return this.descMap.get(effect);
      } else {
         String name = ItemEffectLangHelper.getDescKey(effect);
         name = this.getEndLang(name);
         this.descMap.put(effect, name);
         return name;
      }
   }

   public String getEndLang(String key) {
      if (!I18nWrapper.exists(key)) {
         return key;
      } else {
         String lang = I18nWrapper.get(key);
         return lang.startsWith("goto:") ? this.getEndLang(lang.substring(5)) : key;
      }
   }
}
