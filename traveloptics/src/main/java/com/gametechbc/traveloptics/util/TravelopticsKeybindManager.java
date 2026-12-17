package com.gametechbc.traveloptics.util;

import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class TravelopticsKeybindManager {
   private static final Map<KeyMapping, Boolean> CURRENT_STATES = new HashMap<>();
   private static final Map<KeyMapping, Boolean> PREVIOUS_STATES = new HashMap<>();

   @OnlyIn(Dist.CLIENT)
   public static void updateKeyStates() {
      // GUI（聊天/背包等）打开时不接收技能按键，避免按键状态滞留或被误触发
      Minecraft mc = Minecraft.getInstance();
      boolean acceptInput = mc.screen == null && mc.player != null;
      snapshot(TravelopticsKeybinds.KEY_Z, acceptInput);
      snapshot(TravelopticsKeybinds.KEY_X, acceptInput);
      snapshot(TravelopticsKeybinds.KEY_C, acceptInput);
      snapshot(TravelopticsKeybinds.KEY_B, acceptInput);
   }

   @OnlyIn(Dist.CLIENT)
   private static void snapshot(KeyMapping key, boolean acceptInput) {
      PREVIOUS_STATES.put(key, CURRENT_STATES.getOrDefault(key, false));
      CURRENT_STATES.put(key, acceptInput && key.isDown());
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean wasKeyJustPressed(KeyMapping key) {
      return CURRENT_STATES.getOrDefault(key, false) && !PREVIOUS_STATES.getOrDefault(key, false);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean wasKeyJustReleased(KeyMapping key) {
      return !CURRENT_STATES.getOrDefault(key, false) && PREVIOUS_STATES.getOrDefault(key, false);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean isKeyDown(int keyType) {
      KeyMapping key = getKey(keyType);
      // 使用每 tick 快照而非 KeyMapping.isDown()，保证 GUI 打开时按键不生效
      return key != null && CURRENT_STATES.getOrDefault(key, false);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean wasKeyJustPressed(int keyType) {
      KeyMapping key = getKey(keyType);
      return key != null && wasKeyJustPressed(key);
   }

   @OnlyIn(Dist.CLIENT)
   public static boolean wasKeyJustReleased(int keyType) {
      KeyMapping key = getKey(keyType);
      return key != null && wasKeyJustReleased(key);
   }

   @OnlyIn(Dist.CLIENT)
   public static KeyMapping getKey(int keyType) {
      return switch (keyType) {
         case 1 -> TravelopticsKeybinds.KEY_Z;
         case 2 -> TravelopticsKeybinds.KEY_X;
         case 3 -> TravelopticsKeybinds.KEY_C;
         case 4 -> TravelopticsKeybinds.KEY_B;
         default -> null;
      };
   }

   public static Player getClientSidePlayer() {
      return net.neoforged.fml.loading.FMLLoader.getDist() == net.neoforged.api.distmarker.Dist.CLIENT ? (Player)Minecraft.getInstance().player : null;
   }
}
