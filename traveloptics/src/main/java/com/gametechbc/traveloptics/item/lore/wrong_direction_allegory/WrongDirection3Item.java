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

public class WrongDirection3Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "When the dragon returned, they told it carefully. Humans had come across the sea while he was gone, and had seen what she could do, so they wanted her for it. It happened fast, there was nothing any of them could have done.\n\n- When the dragon searched their faces"
      ),
      Component.literal(
         "for the lie, he did not find it, because they had made themselves believe it!\n\nThe dragon listened:\nGrief makes it hard to think clearly. When one is afraid, and answer is easier to hold than an empty space, even a bad answer."
      ),
      Component.literal(
         "And these were his own people. He had lived above them his whole life, so it did not occur to him that all of them could be 'lying' at once. Perhaps he believed it, or perhaps decided an ocean would be easier to survive than the truth.\nIf she had been taken across the sea, "
      ),
      Component.literal(
         "then across the sea was where he would go.\nHe got ready the way desperate ones get ready, flying until his wings gave out and then resting and flying again - until he could push past the point where he wanted to stop. He told himself that if he tried hard enough"
      ),
      Component.literal(
         "the distance would not matter.\nFor a long time the flight went well. They he reached the place where the island ended.\nAround the whole of it turned a current in the deep water, and something in that water help the air above it too. It did not look like a wall,"
      ),
      Component.literal("and whatever entered it was pulled down and turned along with it until it could no longer find the way back out.")
   );

   public WrongDirection3Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("The Wrong Direction III")));
   }
}
