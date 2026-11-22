package com.gametechbc.traveloptics.item.lore.world;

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

public class DevynsLastEntryItem extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.empty()
         .append(Component.literal("Terminal Password:\n"))
         .append(Component.literal("BMSL07091496").withStyle(ChatFormatting.RED))
         .append(
            Component.literal(
               "\n\nThat was supposed to stay locked behind different sign-offs, but who cares at this point. If you're reading this where there's still time, maybe you can stop if before it starts. And if you're reading this the day I wrote it..."
            )
         ),
      Component.literal(
         ".... I'm sorry\n\nDon't have time to explain what's happening outside. You'll see it for yourself, or maybe you already have, or maybe you still didn't.\n\nWe spent a long time convinced that the girl was the cause. Her lunar attunement"
      ),
      Component.literal(
         "was unlike anything recorded here.\nWe were wrong about it entirely --\n\nI backtracked the old records last night. Every wipeout we have documented, however incomplete.\n\nI noticed a pattern— It isn't a person, it isn't any \"curse\".\n"
      ),
      Component.literal(
         "It's a boundary. I have interpreted that there are set rules to this world, \"hard limits\" on what living things are allowed to explore. And when someone crosses them -- this comes.\n\nEverytime a civilization pushes too far, like we did with BMSL-01... the world reacts."
      ),
      Component.literal(
         "Like a immune system trying to fight back.\nIt maybe recognizes the deviation as an infection/virus, and it tries to purge everything to sterilize it.\n\nTho it doesn't clean everytime. Some stuff like fragments, old ruins etc survives in the dirt."
      ),
      Component.literal(
         "That's how I found the older records to begin with.\nEach era seems to get a little further, digs up the scraps, builds towards the same ceiling and gets purged before they can figure out what the hell even happened. "
      ),
      Component.literal(
         "We weren't the first to do the thing tho— the idea of BMSL-01 basically. We force all three elements into her, thinking we were the masters of magic or something. But we were only pulling the trigger on ourselves."
      ),
      Component.literal(
         "Someone will do this again i'm pretty sure.\nRepeat whatever we did, and they won't know either\nIt'll come for them too, as it came for us.\n\nLead Researcher\n- Devyn"
      )
   );

   public DevynsLastEntryItem(Properties properties) {
      super(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/lectern/saelune_diary/saelunes_diary.png"), properties);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      tooltipComponents.add(Component.literal("by Devyn").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
   }

   public void setupItem(ItemStack stack) {
      ListTag listtag = new ListTag();
      PAGES.stream().map(component -> StringTag.valueOf(Serializer.toJson(component, RegistryAccess.EMPTY))).forEach(listtag::add);
      TOItemData.update(stack, tag -> tag.put("pages", listtag));
      TOItemData.update(stack, tag -> tag.put("author", StringTag.valueOf("Devyn")));
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("[unnamed]")));
   }
}
