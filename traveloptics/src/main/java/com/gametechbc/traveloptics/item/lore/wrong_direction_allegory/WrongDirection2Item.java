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

public class WrongDirection2Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "They started saying she was dangerous instead. A fox was never meant to understand such things, and if it kept happening it would bring something down on all of them - they said it to each other enough that it stopped being and opinion and became a make-believe fact."
      ),
      Component.literal(
         "So she spent more of her time on the high rocks. The dragon hunted for the both of them, big enough to take what she never could alone, and he always brought back more than he needed so they could share together up there. And for a while it was enough for both of them."
      ),
      Component.literal(
         "Then one day the dragon left to hunt and was gone longer than usual. And the foxes came for her while he was away.\nThere were too many of them to run from, and nowhere to run to. She did not understand it at first. She had spent her whole life trying to "
      ),
      Component.literal(
         "be useful to them, and she kept saying so, right up until there was no longer any point in saying anything at all.\nThey buried her deep in the forest, in a place most of them never went, and smoother the ground over her so that even they could not find it again."
      ),
      Component.literal(
         "That was the part they were most careful about. Because the dragon was going to come back and would look for her, and since he understood the speech of every animal on that island: he could hear what any creature meant and know at once if it's lying or not."
      ),
      Component.literal("A fox can not hide a lie from him the way it could from another fox. So the lie had to be ones the foxes half believed themselves.")
   );

   public WrongDirection2Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("The Wrong Direction II")));
   }
}
