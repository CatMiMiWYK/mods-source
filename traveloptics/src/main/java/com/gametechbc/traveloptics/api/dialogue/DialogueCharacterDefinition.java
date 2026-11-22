package com.gametechbc.traveloptics.api.dialogue;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class DialogueCharacterDefinition {
   private final String id;
   private final ResourceLocation iconTexture;
   private final Component displayName;
   private final int nameColor;
   private final ResourceLocation customFrameTexture;
   private final int customFrameSheetW;
   private final int customFrameSheetH;
   private final DialogueCharacterDefinition.BubbleColors bubbleColors;

   private DialogueCharacterDefinition(DialogueCharacterDefinition.Builder builder) {
      this.id = builder.id;
      this.iconTexture = builder.iconTexture;
      this.displayName = builder.displayName;
      this.nameColor = builder.nameColor;
      this.customFrameTexture = builder.customFrameTexture;
      this.customFrameSheetW = builder.customFrameSheetW;
      this.customFrameSheetH = builder.customFrameSheetH;
      this.bubbleColors = builder.bubbleColors;
   }

   public String getId() {
      return this.id;
   }

   public ResourceLocation getIconTexture() {
      return this.iconTexture;
   }

   public Component getDisplayName() {
      return this.displayName;
   }

   public int getNameColor() {
      return this.nameColor;
   }

   public boolean hasCustomFrame() {
      return this.customFrameTexture != null;
   }

   public ResourceLocation getCustomFrameTexture() {
      return this.customFrameTexture;
   }

   public int getCustomFrameSheetW() {
      return this.customFrameSheetW;
   }

   public int getCustomFrameSheetH() {
      return this.customFrameSheetH;
   }

   public boolean hasCustomBubbleColors() {
      return this.bubbleColors != null;
   }

   public DialogueCharacterDefinition.BubbleColors getBubbleColors() {
      return this.bubbleColors;
   }

   public static DialogueCharacterDefinition.Builder builder(String id) {
      return new DialogueCharacterDefinition.Builder(id);
   }

   public static class BubbleColors {
      public final int bgTop;
      public final int bgBottom;
      public final int borderLight;
      public final int borderDark;

      public BubbleColors(int bgTop, int bgBottom, int borderLight, int borderDark) {
         this.bgTop = bgTop;
         this.bgBottom = bgBottom;
         this.borderLight = borderLight;
         this.borderDark = borderDark;
      }
   }

   public static class Builder {
      private final String id;
      private ResourceLocation iconTexture;
      private Component displayName = Component.empty();
      private int nameColor = -1;
      private ResourceLocation customFrameTexture = null;
      private int customFrameSheetW = 32;
      private int customFrameSheetH = 32;
      private DialogueCharacterDefinition.BubbleColors bubbleColors = null;

      public Builder(String id) {
         this.id = id;
      }

      public DialogueCharacterDefinition.Builder icon(ResourceLocation texture) {
         this.iconTexture = texture;
         return this;
      }

      public DialogueCharacterDefinition.Builder name(Component name) {
         this.displayName = name;
         return this;
      }

      public DialogueCharacterDefinition.Builder nameColor(int color) {
         this.nameColor = color;
         return this;
      }

      public DialogueCharacterDefinition.Builder customFrame(ResourceLocation texture, int sheetW, int sheetH) {
         this.customFrameTexture = texture;
         this.customFrameSheetW = sheetW;
         this.customFrameSheetH = sheetH;
         return this;
      }

      public DialogueCharacterDefinition.Builder bubbleColors(int bgTop, int bgBottom, int borderLight, int borderDark) {
         this.bubbleColors = new DialogueCharacterDefinition.BubbleColors(bgTop, bgBottom, borderLight, borderDark);
         return this;
      }

      public DialogueCharacterDefinition build() {
         return new DialogueCharacterDefinition(this);
      }
   }
}
