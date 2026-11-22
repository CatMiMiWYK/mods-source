package com.gametechbc.traveloptics.init;

import com.mojang.blaze3d.platform.InputConstants.Type;
import net.minecraft.client.KeyMapping;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT},
   bus = EventBusSubscriber.Bus.MOD
)
public class TravelopticsKeybinds {
   public static final KeyMapping KEY_Z = new KeyMapping("key.traveloptics.ability1", Type.KEYSYM, 90, "key.categories.traveloptics");
   public static final KeyMapping KEY_X = new KeyMapping("key.traveloptics.ability2", Type.KEYSYM, 88, "key.categories.traveloptics");
   public static final KeyMapping KEY_C = new KeyMapping("key.traveloptics.ability3", Type.KEYSYM, 67, "key.categories.traveloptics");
   public static final KeyMapping KEY_B = new KeyMapping("key.traveloptics.ability4", Type.KEYSYM, 66, "key.categories.traveloptics");
   public static final KeyMapping KEY_ARROW_LEFT = new KeyMapping("key.traveloptics.lore_item_previous", Type.KEYSYM, 263, "key.categories.traveloptics");
   public static final KeyMapping KEY_ARROW_RIGHT = new KeyMapping("key.traveloptics.lore_item_next", Type.KEYSYM, 262, "key.categories.traveloptics");

   @SubscribeEvent
   public static void registerKeyBindings(RegisterKeyMappingsEvent event) {
      event.register(KEY_Z);
      event.register(KEY_X);
      event.register(KEY_C);
      event.register(KEY_B);
      event.register(KEY_ARROW_LEFT);
      event.register(KEY_ARROW_RIGHT);
   }
}
