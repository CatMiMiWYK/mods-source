package com.gametechbc.traveloptics.init;

import com.gametechbc.traveloptics.api.dialogue.DialogueCharacterDefinition;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class TravelopticsDialogueCharacters {
   public static final String STORYTELLER = "traveloptics:storyteller";
   public static final String THE_NIGHTWARDEN = "traveloptics:nightwarden";
   public static final String FADING_MAGE = "traveloptics:fading_mage";
   public static final String ZAEVORATH = "traveloptics:zaevorath";
   public static final String AQUA_GRANDMASTER = "traveloptics:aqua_grandmaster";
   private static final Map<String, DialogueCharacterDefinition> CHARACTERS = new HashMap<>();

   public static void register(DialogueCharacterDefinition def) {
      CHARACTERS.put(def.getId(), def);
   }

   public static DialogueCharacterDefinition get(String id) {
      return CHARACTERS.get(id);
   }

   public static boolean has(String id) {
      return CHARACTERS.containsKey(id);
   }

   public static void registerAll() {
      register(
         DialogueCharacterDefinition.builder("traveloptics:nightwarden")
            .icon(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/characters/nightwarden_character_icon.png"))
            .name(Component.literal("The Nightwarden"))
            .nameColor(-3562762)
            .customFrame(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/frames/ender_frame.png"), 32, 32)
            .bubbleColors(-266338240, -267386848, -7833635, -10157860)
            .build()
      );
      register(
         DialogueCharacterDefinition.builder("traveloptics:fading_mage")
            .icon(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/characters/fading_mage_character_icon.png"))
            .name(Component.literal("Fading Mage"))
            .nameColor(-16729928)
            .customFrame(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/frames/sculk_frame.png"), 32, 32)
            .bubbleColors(-267901911, -268236278, -16743038, -16748685)
            .build()
      );
      register(
         DialogueCharacterDefinition.builder("traveloptics:zaevorath")
            .icon(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/characters/zaevorath_character_icon.png"))
            .name(Component.literal("Zaevorath"))
            .nameColor(-922927)
            .customFrame(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/frames/lunar_frame.png"), 32, 32)
            .bubbleColors(-265279424, -266726107, -922927, -8816472)
            .build()
      );
      register(
         DialogueCharacterDefinition.builder("traveloptics:storyteller")
            .icon(ResourceLocation.fromNamespaceAndPath("irons_spellbooks", "textures/gui/spell_icons/none.png"))
            .name(Component.literal("Storyteller"))
            .build()
      );
      register(
         DialogueCharacterDefinition.builder("traveloptics:aqua_grandmaster")
            .icon(ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/gui/characters/aqua_grandmaster_icon.png"))
            .name(Component.literal("Aqua Grandmaster"))
            .build()
      );
   }
}
