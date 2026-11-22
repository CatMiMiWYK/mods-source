package com.gametechbc.traveloptics.init;

import java.util.function.UnaryOperator;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Rarity;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;

/**
 * Enum extension parameters for custom rarities (1.21+).
 * Values mirror the original 1.20.1 Rarity.create(...) calls.
 */
public class TravelopticsEnumParams {
   public static final EnumProxy<Rarity> LEGENDARY = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:legendary", (UnaryOperator<Style>)(style -> style.withColor(16755200))
   );
   public static final EnumProxy<Rarity> MYTHIC = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:mythic", (UnaryOperator<Style>)(style -> style.withColor(16711680))
   );
   public static final EnumProxy<Rarity> SIGNATURE = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:signature", (UnaryOperator<Style>)(style -> style.withColor(11141120))
   );
   public static final EnumProxy<Rarity> ABYSSAL = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:abyssal", (UnaryOperator<Style>)(style -> style.withColor(10313471))
   );
   public static final EnumProxy<Rarity> ANCIENT = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:ancient", (UnaryOperator<Style>)(style -> style.withColor(16770714))
   );
   public static final EnumProxy<Rarity> CURSED = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:cursed", (UnaryOperator<Style>)(style -> style.withColor(5104836))
   );
   public static final EnumProxy<Rarity> MECHANIZED = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:mechanized", (UnaryOperator<Style>)(style -> style.withColor(11582917))
   );
   public static final EnumProxy<Rarity> NATURAL = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:natural", (UnaryOperator<Style>)(style -> style.withColor(7377453))
   );
   public static final EnumProxy<Rarity> IGNIS = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:ignis", (UnaryOperator<Style>)(style -> style.withColor(16766783))
   );
   public static final EnumProxy<Rarity> AMETHYST = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:amethyst", (UnaryOperator<Style>)(style -> style.withColor(13144304))
   );
   public static final EnumProxy<Rarity> VOID = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:void", (UnaryOperator<Style>)(style -> style.withColor(15238655))
   );
   public static final EnumProxy<Rarity> TOXIC = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:toxic", (UnaryOperator<Style>)(style -> style.withColor(7591680))
   );
   public static final EnumProxy<Rarity> TECTONIC = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:tectonic", (UnaryOperator<Style>)(style -> style.withColor(16738048))
   );
   public static final EnumProxy<Rarity> RETRO = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:retro", (UnaryOperator<Style>)(style -> style.withColor(13348095))
   );
   public static final EnumProxy<Rarity> PRIMORDIAL = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:primordial", (UnaryOperator<Style>)(style -> style.withColor(11709848))
   );
   public static final EnumProxy<Rarity> ELDRITCH = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:eldritch", (UnaryOperator<Style>)(style -> style.withColor(37525))
   );
   public static final EnumProxy<Rarity> MONSTROUS = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:monstrous", (UnaryOperator<Style>)(style -> style.withColor(16293444))
   );
   public static final EnumProxy<Rarity> AQUATIC = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:aquatic", (UnaryOperator<Style>)(style -> style.withColor(5745885))
   );
   public static final EnumProxy<Rarity> FROSTED = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:frosted", (UnaryOperator<Style>)(style -> style.withColor(12642814))
   );
   public static final EnumProxy<Rarity> MAGNETIC = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:magnetic", (UnaryOperator<Style>)(style -> style.withColor(11582917))
   );
   public static final EnumProxy<Rarity> SCYLLA = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:scylla", (UnaryOperator<Style>)(style -> style.withColor(9678591))
   );
   public static final EnumProxy<Rarity> SAELUNE = new EnumProxy<>(
      Rarity.class, -1, "traveloptics:saelune", (UnaryOperator<Style>)(style -> style.withColor(12172772))
   );
}
