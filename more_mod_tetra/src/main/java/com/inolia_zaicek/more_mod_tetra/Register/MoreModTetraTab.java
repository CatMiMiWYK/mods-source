package com.inolia_zaicek.more_mod_tetra.Register;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

public class MoreModTetraTab {
   public static final DeferredRegister<CreativeModeTab> creative_mode_tab = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "more_mod_tetra");
   public static final String MoreModTetraTab = "item_group.more_mod_tetra.tab";
   public static final Supplier<CreativeModeTab> materials = creative_mode_tab.register(
      "item",
      () -> CreativeModeTab.builder()
            .withTabsBefore(new ResourceKey[]{CreativeModeTabs.COMBAT})
            .title(Component.translatable("item_group.more_mod_tetra.tab"))
            .icon(((Item)MoreModTetraItemRegister.CopperLantern.get())::getDefaultInstance)
            .displayItems((itemDisplayParameters, output) -> {
               for (DeferredHolder<Item, ? extends Item> curios : MoreModTetraItemRegister.CommonItem) {
                  if (curios.isBound()) {
                     output.accept((ItemLike)curios.get());
                  }
               }
            })
            .build()
   );

   public static void register(IEventBus bus) {
      creative_mode_tab.register(bus);
   }
}
