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

public class SaelunesDiary1Item extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "I don't know what this is worth written down. Probably nothing. I'm still awake, and I don't know what else to do with all of this, so I'm writing it down. This is just ink, it won't change anything."
      ),
      Component.literal(
         "By the time I understood what people thought of me, the story of who I was had already been decided and I accepted it, because I didn't have proof they were wrong."
      ),
      Component.literal(
         "Same girl, same village, but the meaning shifted whenever someone needed a reason, and I was easy to reach for. I stopped trying to correct it. You can't argue with something people have already decided is true."
      ),
      Component.literal(
         "You just live inside it until it runs out of room for you. I figured most of it out on my own, I healed faster than the other kids. I could guess when rain was coming, when the river would rise, when something was about to go wrong. Being right never helped, it only made the 'looks' worse."
      ),
      Component.literal(
         "My good days and bad days followed the moon in ways I couldn't explain - some nights too sharp and awake, others hollow. I noticed, I didn't do anything with it. It probably didn't matter anyways."
      )
   );

   public SaelunesDiary1Item(Properties properties) {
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
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Diary I")));
   }
}
