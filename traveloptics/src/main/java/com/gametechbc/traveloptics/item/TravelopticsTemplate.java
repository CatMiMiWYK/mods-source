package com.gametechbc.traveloptics.item;

import net.minecraft.world.item.Item.TooltipContext;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class TravelopticsTemplate extends Item {
   private static final ChatFormatting TITLE_FORMAT = ChatFormatting.GRAY;
   private static final ChatFormatting DESCRIPTION_FORMAT = ChatFormatting.BLUE;
   private static final String DESCRIPTION_ID = Util.makeDescriptionId("item", ResourceLocation.parse("smithing_template"));
   private static final Component INGREDIENTS_TITLE = Component.translatable(Util.makeDescriptionId("item", ResourceLocation.parse("smithing_template.ingredients")))
      .withStyle(TITLE_FORMAT);
   private static final Component APPLIES_TO_TITLE = Component.translatable(Util.makeDescriptionId("item", ResourceLocation.parse("smithing_template.applies_to")))
      .withStyle(TITLE_FORMAT);
   private static final Component BASE_SLOT_DESCRIPTION = Component.translatable("item.traveloptics.abyssal_upgrade.base_slot.desc");
   private static final Component ADDITIONS_SLOT_DESCRIPTION = Component.translatable("item.traveloptics.abyssal_upgrade.additions_slot.desc");
   private static final List<ResourceLocation> UPGRADE_ICONS = List.of(
      ResourceLocation.parse("item/empty_armor_slot_helmet"),
      ResourceLocation.parse("item/empty_armor_slot_chestplate"),
      ResourceLocation.parse("item/empty_armor_slot_leggings"),
      ResourceLocation.parse("item/empty_armor_slot_boots")
   );
   private static final List<ResourceLocation> MATERIAL_ICONS = List.of(ResourceLocation.parse("item/empty_slot_ingot"));
   private final Component appliesTo;
   private final Component ingredients;
   private final Component upgradeDescription;
   private final Component baseSlotDescription;
   private final Component additionsSlotDescription;
   private final List<ResourceLocation> baseSlotEmptyIcons;
   private final List<ResourceLocation> additionalSlotEmptyIcons;

   public TravelopticsTemplate(
      Component appliesTo,
      Component ingredients,
      Component upgradeDescription,
      Component baseSlotDescription,
      Component additionsSlotDescription,
      List<ResourceLocation> baseSlotEmptyIcons,
      List<ResourceLocation> additionalSlotEmptyIcons
   ) {
      super(new Properties().fireResistant());
      this.appliesTo = appliesTo;
      this.ingredients = ingredients;
      this.upgradeDescription = upgradeDescription;
      this.baseSlotDescription = baseSlotDescription;
      this.additionsSlotDescription = additionsSlotDescription;
      this.baseSlotEmptyIcons = baseSlotEmptyIcons;
      this.additionalSlotEmptyIcons = additionalSlotEmptyIcons;
   }

   public static TravelopticsTemplate createUpgradeTemplate(String upgradeType) {
      return new TravelopticsTemplate(
         Component.translatable("item.traveloptics." + upgradeType + "_upgrade.applies_to.desc").withStyle(DESCRIPTION_FORMAT),
         Component.translatable("item.traveloptics." + upgradeType + "_upgrade.ingredients.desc").withStyle(DESCRIPTION_FORMAT),
         Component.translatable("item.traveloptics." + upgradeType + "_upgrade.desc").withStyle(TITLE_FORMAT),
         BASE_SLOT_DESCRIPTION,
         ADDITIONS_SLOT_DESCRIPTION,
         UPGRADE_ICONS,
         MATERIAL_ICONS
      );
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, level, tooltip, flag);
      tooltip.add(this.upgradeDescription);
      tooltip.add(CommonComponents.EMPTY);
      tooltip.add(APPLIES_TO_TITLE);
      tooltip.add(CommonComponents.space().append(this.appliesTo));
      tooltip.add(INGREDIENTS_TITLE);
      tooltip.add(CommonComponents.space().append(this.ingredients));
   }

   public Component getBaseSlotDescription() {
      return this.baseSlotDescription;
   }

   public Component getAdditionSlotDescription() {
      return this.additionsSlotDescription;
   }

   public List<ResourceLocation> getBaseSlotEmptyIcons() {
      return this.baseSlotEmptyIcons;
   }

   public List<ResourceLocation> getAdditionalSlotEmptyIcons() {
      return this.additionalSlotEmptyIcons;
   }

   public String getDescriptionId() {
      return DESCRIPTION_ID;
   }
}
