package com.gametechbc.traveloptics.events;

import com.gametechbc.traveloptics.ClientProxy;
import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.config.ClientConfig;
import com.gametechbc.traveloptics.entity.visual.TOFollowingScreenShakeEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.render.ZaevorathBarBreakEffect;
import com.gametechbc.traveloptics.render.ZaevorathGlitchRenderer;
import com.gametechbc.traveloptics.util.AquaticRarityColorHelper;
import com.gametechbc.traveloptics.util.MagnetRarityColorHelper;
import com.gametechbc.traveloptics.util.SaeluneRarityColorHelper;
import com.gametechbc.traveloptics.util.TravelopticsKeybindManager;
import com.github.L_Ender.cataclysm.client.event.EventPosePlayerHand;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent.BossEventProgress;
import net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered;
import net.neoforged.neoforge.client.event.InputEvent.MouseButton.Pre;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeCameraAngles;
import net.neoforged.neoforge.client.event.ViewportEvent.ComputeFogColor;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(
   modid = "traveloptics",
   value = {Dist.CLIENT}
)
public class ForgeClientEvents {
   private static final float[] VIOLET_SKY_COLOR = new float[]{0.25F, 0.0F, 0.45F};
   private static final ResourceLocation NIGHTWARDEN_BOSS_BAR = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/boss_bar/nightwarden_boss_bar.png"
   );
   private static final ResourceLocation ZAEVORATH_NATURE_BOSS_BAR = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/boss_bar/zaevorath_boss_bar_nature.png"
   );
   private static final ResourceLocation ZAEVORATH_FIRE_BOSS_BAR = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/boss_bar/zaevorath_boss_bar_fire.png"
   );
   private static final ResourceLocation ZAEVORATH_AQUA_BOSS_BAR = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/boss_bar/zaevorath_boss_bar_aqua.png"
   );
   private static final ResourceLocation ZAEVORATH_LUNA_BOSS_BAR = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/gui/boss_bar/zaevorath_boss_bar_luna.png"
   );
   private static final float BAR_SCALE = 1.1F;
   private static final int SHIELD_BAR_Y_OFFSET = 0;
   private static final float VANILLA_USE_ITEM_PENALTY = 0.2F;

   @SubscribeEvent
   public static void onSkyRender(ComputeFogColor event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null) {
         MobEffectInstance effect = mc.player.getEffect(TravelopticsEffects.ASTRAL_SENSE_TREASURE);
         if (effect != null) {
            event.setRed(VIOLET_SKY_COLOR[0]);
            event.setGreen(VIOLET_SKY_COLOR[1]);
            event.setBlue(VIOLET_SKY_COLOR[2]);
         }
      }

      if (mc.player != null) {
         MobEffectInstance effect = mc.player.getEffect(TravelopticsEffects.ASTRAL_SENSE);
         if (effect != null) {
            event.setRed(VIOLET_SKY_COLOR[0]);
            event.setGreen(VIOLET_SKY_COLOR[1]);
            event.setBlue(VIOLET_SKY_COLOR[2]);
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.HIGHEST
   )
   public static void renderBossOverlay(BossEventProgress event) {
      if (ClientProxy.bossBarRenderTypes.containsKey(event.getBossEvent().getId())) {
         int renderTypeFor = ClientProxy.bossBarRenderTypes.get(event.getBossEvent().getId());
         int i = event.getGuiGraphics().guiWidth();
         int j = event.getY();
         int barX = i / 2 - 94;
         int shieldBarX = barX + 4;
         if (renderTypeFor == 0) {
            event.setCanceled(true);
            event.getGuiGraphics().blit(NIGHTWARDEN_BOSS_BAR, barX, event.getY() + 1, 26.0F, 30.0F, 188, 27, 241, 115);
            int progressWidth = (int)(event.getBossEvent().getProgress() * 188.0F);
            event.getGuiGraphics().blit(NIGHTWARDEN_BOSS_BAR, barX, event.getY() + 1, 26.0F, 1.0F, progressWidth, 27, 241, 115);
            Component component = Component.literal("The Nightwarden");
            int l = Minecraft.getInstance().font.width(component);
            int i1 = i / 2 - l / 2;
            PoseStack poseStack = event.getGuiGraphics().pose();
            poseStack.pushPose();
            poseStack.translate((float)i1, (float)(j - 9), 0.0F);
            Minecraft.getInstance()
               .font
               .drawInBatch8xOutline(component.getVisualOrderText(), 0.0F, 0.0F, 9978623, 2557773, poseStack.last().pose(), event.getGuiGraphics().bufferSource(), 240);
            poseStack.popPose();
            event.setIncrement(event.getIncrement() + 7);
         }

         if (renderTypeFor == 1) {
            event.setCanceled(true);
            int adaptationBarX = i / 2 - 25;
            int adaptationBarY = event.getY() + 1;
            event.getGuiGraphics().blit(NIGHTWARDEN_BOSS_BAR, adaptationBarX, adaptationBarY, 95.0F, 87.0F, 50, 13, 241, 115);
            int adaptationProgressWidth = (int)(event.getBossEvent().getProgress() * 50.0F);
            event.getGuiGraphics().blit(NIGHTWARDEN_BOSS_BAR, adaptationBarX, adaptationBarY, 95.0F, 64.0F, adaptationProgressWidth, 13, 241, 115);
            event.setIncrement(event.getIncrement() + 5);
         }

         if (renderTypeFor == 2) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_NATURE_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 1 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-94.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 0.0F, 188, 23, 241, 115);
            int progressWidth = (int)(event.getBossEvent().getProgress() * 188.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 30.0F, progressWidth, 23, 241, 115);
            ZaevorathBarBreakEffect.applyGlitchSliceOnBar(event.getGuiGraphics(), barTex, 0, 0, 188, 23, 26, 30, 241, 115);
            ps.popPose();
            ZaevorathGlitchRenderer.renderName(event.getGuiGraphics(), i / 2 + shakeX, j - 9 + shakeY, 7591680, 2772992);
            event.setIncrement(event.getIncrement() + 7);
         }

         if (renderTypeFor == 3) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_NATURE_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 0 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-90.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 65.0F, 181, 4, 241, 115);
            int shieldProgressWidth = (int)(event.getBossEvent().getProgress() * 181.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 85.0F, shieldProgressWidth, 4, 241, 115);
            ps.popPose();
            event.setIncrement(event.getIncrement() + 3);
         }

         if (renderTypeFor == 4) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_FIRE_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 1 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-94.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 0.0F, 188, 23, 241, 115);
            int progressWidth = (int)(event.getBossEvent().getProgress() * 188.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 30.0F, progressWidth, 23, 241, 115);
            ZaevorathBarBreakEffect.applyGlitchSliceOnBar(event.getGuiGraphics(), barTex, 0, 0, 188, 23, 26, 30, 241, 115);
            ps.popPose();
            ZaevorathGlitchRenderer.renderName(event.getGuiGraphics(), i / 2 + shakeX, j - 9 + shakeY, 16746269, 7023104);
            event.setIncrement(event.getIncrement() + 7);
         }

         if (renderTypeFor == 5) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_FIRE_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 0 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-90.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 65.0F, 181, 4, 241, 115);
            int shieldProgressWidth = (int)(event.getBossEvent().getProgress() * 181.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 85.0F, shieldProgressWidth, 4, 241, 115);
            ps.popPose();
            event.setIncrement(event.getIncrement() + 3);
         }

         if (renderTypeFor == 6) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_AQUA_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 1 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-94.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 0.0F, 188, 23, 241, 115);
            int progressWidth = (int)(event.getBossEvent().getProgress() * 188.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 26.0F, 30.0F, progressWidth, 23, 241, 115);
            ZaevorathBarBreakEffect.applyGlitchSliceOnBar(event.getGuiGraphics(), barTex, 0, 0, 188, 23, 26, 30, 241, 115);
            ps.popPose();
            ZaevorathGlitchRenderer.renderName(event.getGuiGraphics(), i / 2 + shakeX, j - 9 + shakeY, 7787510, 1722970);
            event.setIncrement(event.getIncrement() + 7);
         }

         if (renderTypeFor == 7) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            boolean showLuna = ZaevorathBarBreakEffect.isInTransition() && ZaevorathBarBreakEffect.showLunaThisFrame();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            ResourceLocation barTex = showLuna ? ZAEVORATH_LUNA_BOSS_BAR : ZAEVORATH_AQUA_BOSS_BAR;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 0 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-90.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 65.0F, 181, 4, 241, 115);
            int shieldProgressWidth = (int)(event.getBossEvent().getProgress() * 181.0F);
            event.getGuiGraphics().blit(barTex, 0, 0, 30.0F, 85.0F, shieldProgressWidth, 4, 241, 115);
            ps.popPose();
            event.setIncrement(event.getIncrement() + 3);
         }

         if (renderTypeFor == 8) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 1 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-94.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(ZAEVORATH_LUNA_BOSS_BAR, 0, 0, 26.0F, 0.0F, 188, 23, 241, 115);
            int progressWidth = (int)(event.getBossEvent().getProgress() * 188.0F);
            event.getGuiGraphics().blit(ZAEVORATH_LUNA_BOSS_BAR, 0, 0, 26.0F, 30.0F, progressWidth, 23, 241, 115);
            ps.popPose();
            ZaevorathGlitchRenderer.renderName(event.getGuiGraphics(), i / 2 + shakeX, j - 9 + shakeY, 12172772, 3816538);
            event.setIncrement(event.getIncrement() + 7);
         }

         if (renderTypeFor == 9) {
            event.setCanceled(true);
            boolean shaking = ZaevorathBarBreakEffect.isShaking();
            int shakeX = shaking ? ZaevorathBarBreakEffect.getShakeX() : 0;
            int shakeY = shaking ? ZaevorathBarBreakEffect.getShakeY() : 0;
            PoseStack ps = event.getGuiGraphics().pose();
            ps.pushPose();
            ps.translate((double)i / 2.0 + (double)shakeX, (double)(event.getY() + 0 + shakeY), 0.0);
            ps.scale(1.1F, 1.1F, 1.0F);
            ps.translate(-90.0F, 0.0F, 0.0F);
            event.getGuiGraphics().blit(ZAEVORATH_LUNA_BOSS_BAR, 0, 0, 30.0F, 65.0F, 181, 4, 241, 115);
            int shieldProgressWidth = (int)(event.getBossEvent().getProgress() * 181.0F);
            event.getGuiGraphics().blit(ZAEVORATH_LUNA_BOSS_BAR, 0, 0, 30.0F, 85.0F, shieldProgressWidth, 4, 241, 115);
            ps.popPose();
            event.setIncrement(event.getIncrement() + 3);
         }
      }
   }

   @SubscribeEvent
   @OnlyIn(Dist.CLIENT)
   public static void onCameraSetup(ComputeCameraAngles event) {
      Player player = Minecraft.getInstance().player;
      if (player != null && !Minecraft.getInstance().isPaused() && (Boolean)ClientConfig.activateScreenShake.get()) {
         float delta = Minecraft.getInstance().getTimer().getGameTimeDeltaTicks();
         float ticksExistedDelta = (float)player.tickCount + delta;
         float shakeAmplitude = 0.0F;

         for (TOScreenShakeEntity screenShake : player.level().getEntitiesOfClass(TOScreenShakeEntity.class, player.getBoundingBox().inflate(50.0, 50.0, 50.0))) {
            if (screenShake.distanceTo(player) <= screenShake.getRadius()) {
               shakeAmplitude += screenShake.getShakeAmount(player, delta);
            }
         }

         for (TOFollowingScreenShakeEntity screenShakex : player.level()
            .getEntitiesOfClass(TOFollowingScreenShakeEntity.class, player.getBoundingBox().inflate(50.0, 50.0, 50.0))) {
            if (screenShakex.distanceTo(player) <= screenShakex.getRadius()) {
               shakeAmplitude += screenShakex.getShakeAmount(player, delta);
            }
         }

         if (shakeAmplitude > 1.0F) {
            shakeAmplitude = 1.0F;
         }

         if (shakeAmplitude > 0.0F) {
            event.setPitch((float)((double)event.getPitch() + (double)shakeAmplitude * Math.cos((double)(ticksExistedDelta * 3.0F + 2.0F)) * 25.0));
            event.setYaw((float)((double)event.getYaw() + (double)shakeAmplitude * Math.cos((double)(ticksExistedDelta * 5.0F + 1.0F)) * 25.0));
            event.setRoll((float)((double)event.getRoll() + (double)shakeAmplitude * Math.cos((double)(ticksExistedDelta * 4.0F)) * 25.0));
         }
      }
   }

   @SubscribeEvent
   public static void onClientTick(ClientTickEvent.Post event) {
      if (true) {
         TravelopticsKeybindManager.updateKeyStates();
         ZaevorathGlitchRenderer.tick();
         ZaevorathBarBreakEffect.tick();
      }
   }

   @SubscribeEvent
   public static void onItemTooltip(ItemTooltipEvent event) {
      ItemStack stack = event.getItemStack();
      if (stack.getRarity() == TravelopticsItems.RARITY_MAGNETIC && !event.getToolTip().isEmpty()) {
         Component originalName = (Component)event.getToolTip().get(0);
         MutableComponent gradientName = MagnetRarityColorHelper.createWaveGradient(originalName.getString());
         event.getToolTip().set(0, gradientName);
      }

      if (stack.getRarity() == TravelopticsItems.RARITY_AQUATIC && !event.getToolTip().isEmpty()) {
         Component originalName = (Component)event.getToolTip().get(0);
         MutableComponent seaWaveName = AquaticRarityColorHelper.createSeaWaveGradient(originalName.getString());
         event.getToolTip().set(0, seaWaveName);
      }

      if (stack.getRarity() == TravelopticsItems.RARITY_SAELUNE && !event.getToolTip().isEmpty()) {
         Component originalName = (Component)event.getToolTip().get(0);
         MutableComponent saeluneGradient = SaeluneRarityColorHelper.createSaeluneGradient(originalName.getString());
         event.getToolTip().set(0, saeluneGradient);
      }
   }

   @SubscribeEvent
   public static void onPoseHand(EventPosePlayerHand event) {
      LivingEntity player = (LivingEntity)event.getEntityIn();
      ItemStack mainHand = player.getItemInHand(InteractionHand.MAIN_HAND);
      ItemStack offHand = player.getItemInHand(InteractionHand.OFF_HAND);
      boolean isObliterator = (
            mainHand.is((Item)TravelopticsItems.THE_OBLITERATOR.get())
               || mainHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_ONE.get())
               || mainHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_TWO.get())
               || mainHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_THREE.get())
         )
         && (
            offHand.is((Item)TravelopticsItems.THE_OBLITERATOR.get())
               || offHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_ONE.get())
               || offHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_TWO.get())
               || offHand.is((Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_THREE.get())
         );
      if (isObliterator && player.isUsingItem()) {
         if (player.getMainArm() == HumanoidArm.LEFT) {
            event.getModel().rightArm.xRot = event.getModel().rightArm.xRot * 0.5F - (float) Math.PI;
            event.getModel().rightArm.yRot = 0.0F;
         } else {
            event.getModel().leftArm.xRot = event.getModel().leftArm.xRot * 0.5F - (float) Math.PI;
            event.getModel().leftArm.yRot = 0.0F;
         }
      }
   }

   @SubscribeEvent
   public static void onMovementInput(MovementInputUpdateEvent event) {
      Player player = event.getEntity();
      Input input = event.getInput();
      if (player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)) {
         input.up = false;
         input.down = false;
         input.left = false;
         input.right = false;
         input.jumping = false;
         input.shiftKeyDown = false;
         input.forwardImpulse = 0.0F;
         input.leftImpulse = 0.0F;
      } else {
         applyChanneledMovement(player, input);
      }
   }

   @SubscribeEvent
   public static void onMouseInput(Pre event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null
         && mc.screen == null
         && mc.player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)
         && mc.options.keyAttack.matchesMouse(event.getButton())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onInteractionKeyMapping(InteractionKeyMappingTriggered event) {
      Minecraft mc = Minecraft.getInstance();
      if (mc.player != null && mc.screen == null && mc.player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR) && event.isAttack()) {
         event.setCanceled(true);
         event.setSwingHand(false);
      }
   }

   private static void applyChanneledMovement(Player player, Input input) {
      if (player.isUsingItem() && !player.isPassenger()) {
         ItemStack stack = player.getUseItem();
         if (stack.getItem() instanceof IChanneledMovementItem channeled) {
            float target = Mth.clamp(channeled.getChanneledMoveSpeed(stack, player), 0.0F, 1.0F);
            float compensation = target / 0.2F;
            input.leftImpulse *= compensation;
            input.forwardImpulse *= compensation;
         }
      }
   }
}
