package com.gametechbc.traveloptics.api.utils;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class GUIColorThemeBuilder {
   public final int bgLight;
   public final int bgBase;
   public final int bgDark;
   public final int borderDark;
   public final int borderBase;
   public final int borderAccent;
   public final int borderHighlight;
   public final int titleColor;
   public final int subtitleColor;
   public final int textColor;
   public final int firstWordColor;
   public final int particleColor;

   private GUIColorThemeBuilder(GUIColorThemeBuilder.ColorSchemeBuilder builder) {
      this.bgLight = builder.bgLight;
      this.bgBase = builder.bgBase;
      this.bgDark = builder.bgDark;
      this.borderDark = builder.borderDark;
      this.borderBase = builder.borderBase;
      this.borderAccent = builder.borderAccent;
      this.borderHighlight = builder.borderHighlight;
      this.titleColor = builder.titleColor;
      this.subtitleColor = builder.subtitleColor;
      this.textColor = builder.textColor;
      this.firstWordColor = builder.firstWordColor;
      this.particleColor = builder.particleColor;
   }

   public static class ColorSchemeBuilder {
      private int bgLight = -182708960;
      private int bgBase = -183235048;
      private int bgDark = -183760880;
      private int borderDark = -9745778;
      private int borderBase = -9745778;
      private int borderAccent = -6587714;
      private int borderHighlight = -2838535;
      private int titleColor = -1649153;
      private int subtitleColor = -4675384;
      private int textColor = -1513240;
      private int firstWordColor = -2838535;
      private int particleColor = 13938681;

      public GUIColorThemeBuilder.ColorSchemeBuilder bgLight(int color) {
         this.bgLight = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder bgBase(int color) {
         this.bgBase = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder bgDark(int color) {
         this.bgDark = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder borderDark(int color) {
         this.borderDark = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder borderBase(int color) {
         this.borderBase = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder borderAccent(int color) {
         this.borderAccent = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder borderHighlight(int color) {
         this.borderHighlight = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder titleColor(int color) {
         this.titleColor = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder subtitleColor(int color) {
         this.subtitleColor = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder textColor(int color) {
         this.textColor = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder firstWordColor(int color) {
         this.firstWordColor = color;
         return this;
      }

      public GUIColorThemeBuilder.ColorSchemeBuilder particleColor(int color) {
         this.particleColor = color;
         return this;
      }

      public GUIColorThemeBuilder build() {
         return new GUIColorThemeBuilder(this);
      }
   }
}
