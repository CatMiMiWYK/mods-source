package com.gametechbc.traveloptics.api.system_hack;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public record SystemHackLevel(
   int index,
   String id,
   String word,
   List<SystemHackLevel.Sequence> sequences,
   List<String> codePool,
   List<String> fillerCodes,
   int gridSize,
   int bufferSize,
   int timeSeconds,
   ResourceLocation rewardTable
) {
   public Component title() {
      return Component.translatable("gui.traveloptics.computer.system_hack.level." + this.id);
   }

   public Component description() {
      return Component.translatable("gui.traveloptics.computer.system_hack.level." + this.id + ".desc");
   }

   public Component sequenceLabel(int sequenceIndex) {
      return Component.translatable("gui.traveloptics.computer.system_hack.fragment", new Object[]{sequenceIndex + 1});
   }

   public int requiredCodeCount() {
      int total = 0;

      for (SystemHackLevel.Sequence sequence : this.sequences) {
         total += sequence.length();
      }

      return total;
   }

   public boolean isFillerCode(String code) {
      return this.fillerCodes.contains(code);
   }

   public String decodedText() {
      StringBuilder builder = new StringBuilder();

      for (SystemHackLevel.Sequence sequence : this.sequences) {
         for (String code : sequence.codes()) {
            builder.append(code);
         }
      }

      return builder.toString();
   }

   public static record Sequence(List<String> codes) {
      public int length() {
         return this.codes.size();
      }

      public String code(int slot) {
         return this.codes.get(slot);
      }
   }
}
