package com.inolia_zaicek.more_mod_tetra.ModelProvider;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;

import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.registries.DeferredHolder;

public class ZeroingModItemModelGen extends ItemModelProvider {
   public static final String GENERATED = "item/generated";
   public static final String HANDHELD = "item/handheld";

   public ZeroingModItemModelGen(PackOutput output, ExistingFileHelper existingFileHelper) {
      super(output, "more_mod_tetra", existingFileHelper);
   }

   protected void registerModels() {
      for (DeferredHolder<Item, ? extends Item> itemsDeferredRegister : MoreModTetraItemRegister.CommonItem) {
         if (itemsDeferredRegister.isBound()) {
            this.itemGenerateModel((Item)itemsDeferredRegister.get(), this.resourceItem(this.itemName((Item)itemsDeferredRegister.get())));
         }
      }
   }

   public void itemGenerateModel(Item item, ResourceLocation texture) {
      ((ItemModelBuilder)this.withExistingParent(this.itemName(item), "item/generated")).texture("layer0", texture);
   }

   public void itemHandheldModel(Item item, ResourceLocation texture) {
      ((ItemModelBuilder)this.withExistingParent(this.itemName(item), "item/handheld")).texture("layer0", texture);
   }

   public String itemName(Item item) {
      return BuiltInRegistries.ITEM.getKey(item).getPath();
   }

   public ResourceLocation resourceItem(String path) {
      return ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "item/" + path);
   }
}
