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

public class WrongDirection4Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "Down in the middle of that slow circle moved a creature older than the island. It was not guarding anything and did not know what it was doing. It only swam, the way it always had - the water and the air both moved with it due to how big of creature it is."
      ),
      Component.literal(
         "The dragon looked down and understood that if he killed it, the current would stop. But the creature had done nothing to him. It had no part in any of this, and it would never understand why it died. Strength was not the problem - the only thing standing between him and the far shore was a life"
      ),
      Component.literal(
         "that had no idea it was in the way.\nSo he pressed into the current instead, trying to cross. The currents simply pulled  him down, and the deeper he sank the heavier it grew - closing in from every side, until his body could no longer hold."
      ),
      Component.literal(
         "Held there in the dark, unable to rise, unable to turn back, and still awake.\n\nShe was never across the ocean to begin with. She was on the island the whole time, where he learned to fly past his own limit: where he flew out over the water and grew smaller and"
      ),
      Component.literal(
         "smaller, going to wrong way for the right reason, until he was gone. Above him the forest went on.\nAnd down in dark, where there's no way back, something is still waiting for a shore that not coming.\nHe only wanted to see teh forest again, to be somewhere he belonged."
      ),
      Component.literal("\n\n\n\nHe did not choose to leave. The ones he trusted chose it for him -")
   );

   public WrongDirection4Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("The Wrong Direction IV")));
   }
}
