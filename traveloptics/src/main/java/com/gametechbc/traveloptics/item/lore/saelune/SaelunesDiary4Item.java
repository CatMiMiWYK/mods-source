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

public class SaelunesDiary4Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "They didn't push me out in a single night. That would have been cleaner. The village just shifted a little at a time until no place fit me - children told to play elsewhere, doors closing just before I reached it, celebrations with always one bowl short."
      ),
      Component.literal(
         "If everyone agrees you shouldn't be there, there's no reason to argue. I kept surviving through all of it, not because I chose to nor I had a reason, but because stopping required a decision I never quite made. I'm still not sure I've made it."
      ),
      Component.literal(
         "I just keep going because the alternative takes more effort than I have. I left the morning I sat at the table and realized no one had looked at me directly in longer than I could remember. I packed what I had and walked."
      ),
      Component.literal(
         "Part of me waited the whole way to the edge of the village for someone to call my name. Nobody did. That was fine. I don't think I would have known what to do if they had. It didn't feel like escape."
      ),
      Component.literal("It just felt like the village running out of space for me....")
   );

   public SaelunesDiary4Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Diary IV")));
   }
}
