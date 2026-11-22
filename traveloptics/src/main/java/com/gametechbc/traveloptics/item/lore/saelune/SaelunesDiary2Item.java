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

public class SaelunesDiary2Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "Where I grew up, there were no careful words for people like me. Just old stories about the moon choosing some lives and wrecking others, depending on who was talking and what had gone wrong that season. Magic wasn't something you learned there."
      ),
      Component.literal(
         "It was blamed. If something hurt and nobody could see why, you pointed at whoever already made you uncomfortable and felt a little lighter afterward. I guess I was easy to point at."
      ),
      Component.literal(
         "I learned to keep my mouth shut, to watch when eyes slid away, to hear the quiet that falls when a room decides you shouldn't be part of the conversation."
      ),
      Component.literal(
         "Some part of me always felt like I was visiting - like I hadn't grown from that place so much as been left there temporarily, on loan from somewhere no one could name. I used to think that feeling meant I was waiting for something."
      ),
      Component.literal("I don't think that anymore. I think it just meant I was extra. Left somewhere because there was no better place to put me.")
   );

   public SaelunesDiary2Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Diary II")));
   }
}
