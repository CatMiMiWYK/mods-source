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

public class PredeterminedItem extends ReadableLoreItem {
   public static List<Component> PAGES = List.of(
      Component.literal(
         "... --- / - .... . / .- .-. -.-. / -.-. --- -- . ... / .- .-. --- ..- -. -.. / - --- / .. - ... / . -. -.. .. -. --. .-.-.- / .--. .-. . -.. .. -.-. - .- -... .-.. . .-.-.- / .. - / .-- .- ... / ... . - / -.. --- .-- -. / - .... .- - / .-- .- -.-- / .-.. --- -. --. / -... . ..-. --- .-. ."
      ),
      Component.literal(
         "/ -.-- --- ..- / .- .-. .-. .. ...- . -.. / - --- / .--. .-.. .- -.-- / -.-- --- ..- .-. / .--. .- .-. - / -....- / .- -. -.. / .-- .... . -. / - .... . / .-- --- .-. .-.. -.. / .. ... / .-- .. .--. . -.. / -.-. .-.. . .- -. / - --- / -... . --. .. -. / .- --. .- .. -. --..-- / .. - ... /"
      ),
      Component.literal(
         "..-. .. .-. ... - / .--. .- --. . / .. ... / - .... . / --- -. . / -.-- --- ..- / .-- --- ..- .-.. -.. / -.-. .- .-.. .-.. / - .... . / . -. -.. .-.-.-"
      )
   );

   public PredeterminedItem(Properties properties) {
      super(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/entity/lectern/saelune_diary/saelunes_diary.png"), properties);
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
      super.appendHoverText(stack, context, tooltipComponents, tooltipFlag);
      tooltipComponents.add(Component.literal("by The Author").withStyle(new ChatFormatting[]{ChatFormatting.GRAY, ChatFormatting.ITALIC}));
   }

   public void setupItem(ItemStack stack) {
      ListTag listtag = new ListTag();
      PAGES.stream().map(component -> StringTag.valueOf(Serializer.toJson(component, RegistryAccess.EMPTY))).forEach(listtag::add);
      TOItemData.update(stack, tag -> tag.put("pages", listtag));
      TOItemData.update(stack, tag -> tag.put("author", StringTag.valueOf("The Author")));
      TOItemData.update(stack, tag -> tag.put("title", StringTag.valueOf("Predetermined")));
   }
}
