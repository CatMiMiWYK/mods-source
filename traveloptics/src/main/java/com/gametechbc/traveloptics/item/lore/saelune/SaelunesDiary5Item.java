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

public class SaelunesDiary5Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "I met him after the village dropped below the horizon, when my legs hurt more than my thoughts. He asked if I'd eaten. If I wanted company or not. You'd think that would be normal."
      ),
      Component.literal(
         "It felt like the question had landed on the wrong person: like he was looking for someone worth asking, and I happened to be standing there. I told him about the village in pieces."
      ),
      Component.literal(
         "He just listened, then said, \"If you want, you can walk with me until you find somewhere you want to stop. You can always leave when you get tired of my face.\" It was such a tiny stupid joke that I almost started crying,"
      ),
      Component.literal(
         "which made no sense, because nothing had changed. I was still the same person and was still unnecessary. Maybe he just hadn't found that out yet. And yet - I don't know. Something small and stupid in my chest decided to pay attention."
      ),
      Component.literal(
         "Not hope, I don't think I have that anymore, or maybe I never did. Nothing means anything, so why would he be different. But it has been a very long time since someone just... talked to me. Just talked - That's all."
      ),
      Component.literal("I'm going to listen to him for a while anyway, because I don't have a reason not to, and for once that feels like enough.")
   );

   public SaelunesDiary5Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Diary V")));
   }
}
