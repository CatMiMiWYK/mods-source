package net.yiran.jeitetra.ingredient;

import java.util.List;
import java.util.Locale;
import java.util.Optional;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.world.item.TooltipFlag;
import net.yiran.jeitetra.effect.ItemEffectLangManager;
import net.yiran.jeitetra.util.I18nWrapper;
import org.jetbrains.annotations.Nullable;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.gui.GuiTextures;

public class ItemEffectIngredient implements BasicIngredient<ItemEffect> {
   public static ItemEffectIngredient INSTANCE = new ItemEffectIngredient();

   public String getDisplayName(ItemEffect itemEffect) {
      return ItemEffectLangManager.instance.getName(itemEffect);
   }

   public String getUniqueId(ItemEffect itemEffect, UidContext uidContext) {
      return itemEffect.getKey();
   }

   public ResourceLocation getResourceLocation(ItemEffect itemEffect) {
      String name = itemEffect.getKey().replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
      String namespace = "tetra";
      int separator = name.indexOf(':');
      if (separator >= 0) {
         namespace = name.substring(0, separator);
         name = name.substring(separator + 1);
      }

      namespace = namespace.replaceAll("[^a-z0-9_.-]", "");
      name = name.replaceAll("[^a-z0-9/._-]", "");
      if (namespace.isEmpty()) {
         namespace = "tetra";
      }

      if (name.isEmpty()) {
         name = "unknown";
      }

      return ResourceLocation.fromNamespaceAndPath(namespace, name);
   }

   public ItemEffect copyIngredient(ItemEffect itemEffect) {
      return itemEffect;
   }

   public String getErrorInfo(@Nullable ItemEffect itemEffect) {
      return itemEffect == null ? "itemEffect is null" : "itemEffect error with " + itemEffect.getKey();
   }

   public void render(GuiGraphics guiGraphics, ItemEffect itemEffect) {
      ResourceManager manager = Minecraft.getInstance().getResourceManager();
      String effect = itemEffect.getKey();
      String sneakEffect = effect.replaceAll("([a-z])([A-Z])", "$1_$2").toLowerCase(Locale.ROOT);
      ResourceLocation resource = this.getResourceLocation(sneakEffect);
      Optional<Resource> a = manager.getResource(resource);
      if (a.isPresent()) {
         guiGraphics.blit(resource, 0, 0, 0, 0, 16, 16, 16, 16);
      } else {
         Font font = Minecraft.getInstance().font;
         int color = effect.hashCode() & 16777215 | -872415232;
         String langKey;
         if (I18nWrapper.exists(langKey = ItemEffectLangManager.instance.getNameKey(itemEffect))) {
            effect = I18nWrapper.get(langKey);
         }

         effect = effect.replaceAll("(§)(.)", "");
         char cha = effect.charAt(0);
         if (Character.isLowerCase(cha)) {
            cha = Character.toUpperCase(cha);
         }

         String z = String.valueOf(cha);
         guiGraphics.pose().pushPose();
         guiGraphics.pose().translate(0.5, 0.5, 0.0);
         guiGraphics.blit(GuiTextures.workbench, 0, 0, 15, 15, 52.0F, 0.0F, 15, 15, 256, 256);
         guiGraphics.pose().translate(-0.1 - (double)(font.getSplitter().stringWidth(z) / 2.0F), -0.1, 0.0);
         guiGraphics.drawString(font, z, 8, 4, color, false);
         guiGraphics.pose().translate(-0.4, -0.4, 0.0);
         guiGraphics.drawString(font, z, 8, 4, -1, false);
         guiGraphics.pose().popPose();
      }
   }

   public ResourceLocation getResourceLocation(String name) {
      String path = name.contains(":")
         ? "textures/effects/" + name.replace(":", "/")
         : "textures/effects/tetra/" + name;
      path = path.replaceAll("[^a-z0-9/._-]", "");
      return ResourceLocation.fromNamespaceAndPath("jeitetra", path + ".png");
   }

   public List<Component> getTooltip(ItemEffect itemEffect, TooltipFlag tooltipFlag) {
      String effect = itemEffect.getKey();
      return List.of(Component.translatable(ItemEffectLangManager.instance.getNameKey(itemEffect)), Component.literal(effect));
   }

   public Class<? extends ItemEffect> getIngredientClass() {
      return ItemEffect.class;
   }
}
