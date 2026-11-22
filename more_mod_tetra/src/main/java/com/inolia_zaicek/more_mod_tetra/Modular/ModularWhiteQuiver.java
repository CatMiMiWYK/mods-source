package com.inolia_zaicek.more_mod_tetra.Modular;
import net.minecraft.core.Holder;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.google.common.collect.ArrayListMultimap;
import com.google.common.collect.Multimap;
import com.inolia_zaicek.more_mod_tetra.Register.MoreModTetraItemRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriousHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Objects;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import se.mickelus.tetra.gui.GuiModuleOffsets;
import se.mickelus.tetra.items.modular.ModularItem;
import se.mickelus.tetra.module.ItemModule;
import se.mickelus.tetra.module.ItemUpgradeRegistry;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public class ModularWhiteQuiver extends ModularItem implements ICurioItem {
   public static final String mmt_white_quiver_white = "mmt_white_quiver/white";
   public static final String mmt_white_quiver_red = "mmt_white_quiver/red";
   public static final String mmt_white_quiver_orange = "mmt_white_quiver/orange";
   public static final String mmt_white_quiver_yellow = "mmt_white_quiver/yellow";
   public static final String mmt_white_quiver_green = "mmt_white_quiver/green";
   public static final String mmt_white_quiver_cyan = "mmt_white_quiver/cyan";
   public static final String mmt_white_quiver_blue = "mmt_white_quiver/blue";
   public static final String mmt_white_quiver_purple = "mmt_white_quiver/purple";
   public static final String identifier = "modular_mmt_white_quiver";
   private static final GuiModuleOffsets majorOffsets = new GuiModuleOffsets(new int[]{90, 18, -100, 0, -14, 0, -100, 18, -14, 18, 4, 0, 90, 0, 4, 18, -32, 27});
   private static final GuiModuleOffsets minorOffsets = new GuiModuleOffsets(new int[]{-12, -3, -12, 27});
   public static ModularWhiteQuiver instance;

   public boolean canEquip(SlotContext slotContext, ItemStack stack) {
      return MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_WhiteScabbard.get())
         && MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_WhiteQuiver.get())
         && MMTUtil.noSameCurio(slotContext.entity(), (Item)MoreModTetraItemRegister.MODULAR_WhiteBag.get());
   }

   public ModularWhiteQuiver() {
      super(new Properties().stacksTo(1).fireResistant());
      this.canHone = false;
      this.majorModuleKeys = new String[]{
         "mmt_white_quiver/white",
         "mmt_white_quiver/red",
         "mmt_white_quiver/orange",
         "mmt_white_quiver/yellow",
         "mmt_white_quiver/green",
         "mmt_white_quiver/cyan",
         "mmt_white_quiver/blue",
         "mmt_white_quiver/purple"
      };
      this.minorModuleKeys = new String[0];
      this.requiredModules = new String[]{"mmt_white_quiver/white"};
   }

   public Collection<ItemModule> getAllModules(ItemStack stack) {
      CompoundTag stackTag = MMTItemTagHelper.getTag(stack);
      return stackTag != null
         ? Stream.concat(Arrays.stream(this.getMajorModuleKeys(stack)), Arrays.stream(this.getMinorModuleKeys(stack)))
            .map(stackTag::getString)
            .<ItemModule>map(ItemUpgradeRegistry.instance::getModule)
            .filter(Objects::nonNull)
            .collect(Collectors.toList())
         : Collections.emptyList();
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMajorGuiOffsets(ItemStack itemStack) {
      return majorOffsets;
   }

   @OnlyIn(Dist.CLIENT)
   public GuiModuleOffsets getMinorGuiOffsets(ItemStack itemStack) {
      return minorOffsets;
   }

   public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(SlotContext slotContext, UUID uuid, ItemStack stack) {
      Multimap<Attribute, AttributeModifier> result = ArrayListMultimap.create();
      if (!this.isBroken(stack)) {
         result.putAll(this.getAttributeModifiersCached(stack));
      }

      return MMTCuriousHelper.Curios$toHolders(MMTCuriousHelper.Curios$fixIdentifiers(slotContext, result));
   }
}
