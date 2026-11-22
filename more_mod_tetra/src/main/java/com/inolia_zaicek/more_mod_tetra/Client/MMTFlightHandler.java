package com.inolia_zaicek.more_mod_tetra.Client;
import net.neoforged.neoforge.common.NeoForge;

import com.inolia_zaicek.more_mod_tetra.Network.Packet.MMTPlayerFlyPacketS2C;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.entity.player.Abilities;
import net.neoforged.neoforge.client.event.InputEvent.Key;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;

@EventBusSubscriber(
   modid = "more_mod_tetra",
   bus = Bus.GAME
)
public class MMTFlightHandler {
   private static int maxFlightTicks = 0;
   private static double flightSpeed = 0.0;
   private static int remainingFlightTicks = 0;
   private static boolean flightAbilityActive = false;
   private static boolean playerIsFlying = false;
   private static boolean spacebarPressed = false;

   public static void handleFlyPacket(MMTPlayerFlyPacketS2C packet) {
      maxFlightTicks = packet.maxFlyTicks();
      flightSpeed = packet.flySpeed();
      if (maxFlightTicks > 0) {
         flightAbilityActive = true;
         if (remainingFlightTicks == 0) {
            remainingFlightTicks = maxFlightTicks;
         } else if (remainingFlightTicks > maxFlightTicks) {
            remainingFlightTicks = maxFlightTicks;
         }
      } else {
         flightAbilityActive = false;
         remainingFlightTicks = 0;
         Minecraft mc = Minecraft.getInstance();
         if (mc.player != null) {
            Abilities abilities = mc.player.getAbilities();
            if (!mc.player.isCreative() && !mc.player.isSpectator() && abilities.flying) {
               abilities.flying = false;
            }
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
         Minecraft mc = Minecraft.getInstance();
         LocalPlayer player = mc.player;
         if (player == null || mc.isPaused()) {
            return;
         }

         Abilities abilities = player.getAbilities();
         if (player.isCreative() || player.isSpectator()) {
            return;
         }

         boolean isOurFlightActive = flightAbilityActive && remainingFlightTicks > 0;
         if (!isOurFlightActive) {
            if (playerIsFlying) {
               abilities.flying = false;
               playerIsFlying = false;
               abilities.setFlyingSpeed(0.05F);
               if (playerIsFlying) {
                  abilities.flying = false;
                  playerIsFlying = false;
                  abilities.setFlyingSpeed(0.05F);
                  player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, player.getDeltaMovement().y()));
                  player.onUpdateAbilities();
               } else if (abilities.flying) {
                  abilities.setFlyingSpeed(0.05F);
                  player.onUpdateAbilities();
               } else if (abilities.getFlyingSpeed() != 0.05F) {
                  abilities.setFlyingSpeed(0.05F);
                  player.onUpdateAbilities();
               }
            }
         } else {
            if (!player.isFallFlying() && !player.isFallFlying()) {
               boolean var7 = false;
            } else {
               boolean var10000 = true;
            }

            boolean shouldPlayerBeFlyingBasedOnOurAbility = false;
            if (spacebarPressed && !player.onGround()) {
               shouldPlayerBeFlyingBasedOnOurAbility = true;
            }

            if (shouldPlayerBeFlyingBasedOnOurAbility) {
               abilities.mayfly = true;
               abilities.setFlyingSpeed((float)flightSpeed);
               abilities.flying = true;
               playerIsFlying = true;
               if (abilities.flying && spacebarPressed) {
                  player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, flightSpeed));
               } else if (playerIsFlying && !spacebarPressed) {
                  abilities.flying = false;
                  playerIsFlying = false;
                  player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, player.getDeltaMovement().y()));
               }

               remainingFlightTicks--;
            } else if (playerIsFlying) {
               abilities.flying = false;
               playerIsFlying = false;
               player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, player.getDeltaMovement().y()));
            }

            if (player.onGround() && isOurFlightActive) {
               remainingFlightTicks += 5;
               if (remainingFlightTicks > maxFlightTicks) {
                  remainingFlightTicks = maxFlightTicks;
               }
            }
         }

         if (player.onGround() && isOurFlightActive) {
            remainingFlightTicks += 5;
            if (remainingFlightTicks > maxFlightTicks) {
               remainingFlightTicks = maxFlightTicks;
            }
         }

         if (isOurFlightActive || playerIsFlying) {
            player.onUpdateAbilities();
         }
   }

   @SubscribeEvent
   public static void onKeyInput(Key event) {
      Minecraft mc = Minecraft.getInstance();
      LocalPlayer player = mc.player;
      if (player != null && !mc.isPaused()) {
         if (mc.options.keyJump.matches(event.getKey(), event.getScanCode())) {
            boolean canUseOurJetpack = flightAbilityActive && remainingFlightTicks > 0 && !player.isCreative() && !player.isSpectator();
            if (event.getAction() == 1) {
               if (canUseOurJetpack) {
                  spacebarPressed = true;
                  playerIsFlying = true;
                  player.setDeltaMovement(player.getDeltaMovement().with(Axis.Y, player.getDeltaMovement().y() + flightSpeed * 0.8));
               } else {
                  spacebarPressed = false;
                  playerIsFlying = false;
               }
            } else if (event.getAction() == 0) {
               if (canUseOurJetpack) {
                  spacebarPressed = false;
               } else {
                  spacebarPressed = false;
                  playerIsFlying = false;
               }
            }
         }
      }
   }
}
