package com.gametechbc.traveloptics.item.lore.wrong_direction_allegory;

import net.minecraft.core.RegistryAccess;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.util.TOItemData;

import io.redspace.ironsspellbooks.item.ReadableLoreItem;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Component.Serializer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public class WrongDirection1Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "There was once an island covered in forest, and in that forest lived foxes, and above the forest lived one dragon.\nThe foxes lived simply. They hunted, slept beneath the roots, and raised their young under the quite skies. The dragon kept to the high rocks."
      ),
      Component.literal(
         "He did not trouble them and they did not trouble him, and it had been that way for as long as any of them could remember.\nTwo of them were not like the rest.\nOne was a fox, white as snow under the moonlight. The other was the dragon himself. For some reason, they were the only"
      ),
      Component.literal(
         "two on the island who could understand what humans said.\nHumans came sometimes. They walked the shore and talked while they worked, and to every other fox it was only noise. But the white fox understood them. She knew what they were saying, tho never knew how, and she"
      ),
      Component.literal(
         "would come back and tell the others what she had heard. She meant it kindly.\nShe thought it was useful, a warning or two about where the humans were headed and when they would leave etc.\nThe others only listened. They had stood in the same place, heard the same"
      ),
      Component.literal(
         "sounds, and gotten nothing out of them, and every time she came back knowing something they could not - the gap between her and them grew a little wider.\n\nAfter a while they stopped asking her what she had heard."
      )
   );

   public WrongDirection1Item(Properties properties) {
      super(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/lectern/saelune_diary/saelunes_diary.png"), properties);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      tooltipComponents.add(Component.literal("An Allegory").withStyle(ChatFormatting.GRAY));
      tooltipComponents.add(Component.literal("by GameTechBC").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
   }

   public void setupItem(ItemStack stack) {
      ListTag listtag = new ListTag();
      PAGES.stream().map(component -> StringTag.valueOf(Serializer.toJson(component, RegistryAccess.EMPTY))).forEach(listtag::add);
      TOItemData.update(stack, tag -> tag.put("pages", listtag));
      TOItemData.update(stack, tag -> tag.put("author", StringTag.valueOf("GameTechBC")));
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("The Wrong Direction I")));
   }
}
