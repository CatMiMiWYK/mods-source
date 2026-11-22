package com.gametechbc.traveloptics.item.lore.saelune;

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

public class SaelunesDiary6Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "I grew up on stories where kindness like that has an expiry - the dress turns back to rags, the carriage back to a pumpkin, and by midnight you're in the same cold place you started from. I sat by the fire and waited for that version to happen."
      ),
      Component.literal(
         "Morning came. He was still there, packing up, asking if my legs feel better and whether I could walk yet. Like it was nothing. Like it was just a thing you ask someone."
      ),
      Component.literal(
         "He knows about me... I told him. I keep waiting for the part where it starts to matter to him the way it mattered to them. The village's version of me didn't follow me out here, but I did. So if it goes wrong again, it's me that brought it."
      ),
      Component.literal(
         "I don't know what to do with that. Maybe nothing. I kept walking with him anyway, because I don't have a better reason, and for once that was enough. I wrote it down so I'd have it. That's all this is."
      )
   );

   public SaelunesDiary6Item(Properties properties) {
      super(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/lectern/saelune_diary/saelunes_diary.png"), properties);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      tooltipComponents.add(Component.literal("by Saelune").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
   }

   public void setupItem(ItemStack stack) {
      ListTag listtag = new ListTag();
      PAGES.stream().map(component -> StringTag.valueOf(Serializer.toJson(component, RegistryAccess.EMPTY))).forEach(listtag::add);
      TOItemData.update(stack, tag -> tag.put("pages", listtag));
      TOItemData.update(stack, tag -> tag.put("author", StringTag.valueOf("Saelune")));
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Diary VI")));
   }
}
