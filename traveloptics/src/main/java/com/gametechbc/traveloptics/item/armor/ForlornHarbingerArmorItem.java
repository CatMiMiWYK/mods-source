package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.DarknessManager;
import com.gametechbc.traveloptics.data_manager.SwitchManager;
import com.gametechbc.traveloptics.entity.armor.forlorn_harbinger.ForlornHarbingerArmorModel;
import com.gametechbc.traveloptics.entity.armor.forlorn_harbinger.ForlornHarbingerArmorRenderer;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import com.gametechbc.traveloptics.network.ArmorKeyPacket;
import com.gametechbc.traveloptics.util.TravelopticsKeybindManager;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.Animation.LoopType;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class ForlornHarbingerArmorItem extends UnbreakableImbueableArmor implements IKeybindArmor {
   public static final String ABILITY_NOCTURNAL_UPLIFT = "nocturnal_uplift";
   public static final String ABILITY_ECLIPSED_SIGHT = "eclipsed_sight";
   private static final String ABILITY_CRIMSON_DESCEND = "crimson_descend";
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public ForlornHarbingerArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.FORLORN_HARBINGER, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player) {
         if (this.isWearingFullSet(player)) {
            ItemStack chestplate = player.getItemBySlot(Type.CHESTPLATE.getSlot());
            if (stack == chestplate) {
               int currentDarkness = DarknessManager.getDarkness(chestplate);
               if (level.isClientSide && TravelopticsKeybindManager.getClientSidePlayer() == player) {
                  if (TravelopticsKeybindManager.isKeyDown(2)) {
                     TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 2));
                     this.onKeyPacket(player, stack, 2);
                  }

                  if (TravelopticsKeybindManager.isKeyDown(1)) {
                     TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 1));
                     this.onKeyPacket(player, stack, 1);
                  }

                  if (TravelopticsKeybindManager.isKeyDown(4)) {
                     TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4));
                     this.onKeyPacket(player, stack, 4);
                  }
               }

               if (!level.isClientSide) {
                  if (currentDarkness < 300) {
                     boolean canRegenDarkness = player.onGround()
                        || player.getY() - (double)player.level().getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition()).getY() <= 1.8;
                     if (this.isWearingFullSet(player) && canRegenDarkness && player.tickCount % 2 == 0) {
                        DarknessManager.addDarkness(chestplate, player, 1);
                     }
                  }

                  CooldownsManager.tickCooldown(chestplate);
                  if (player.isFallFlying() && DarknessManager.getDarkness(chestplate) > 0) {
                     if (player.tickCount % 3 == 0) {
                        DarknessManager.addDarkness(chestplate, player, -1);
                        TOGeneralUtils.applyFlightBoost(player, 0.2, 2.0, true, true);
                     }

                     if (player.tickCount % 30 == 0) {
                        level.playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.FORLORN_FLAP.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
                     }
                  }

                  if (!SwitchManager.isEnabled(chestplate, "eclipsed_sight") || DarknessManager.getDarkness(chestplate) <= 0) {
                     player.removeEffect(MobEffects.NIGHT_VISION);
                  } else if (player.tickCount % 10 == 0) {
                     player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 240, 0, false, false, false));
                  }
               }
            }
         }
      }
   }

   @Override
   public void onKeyPacket(Player player, ItemStack itemStack, int key) {
      ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
      if (!chestplate.isEmpty() && chestplate.getItem() == this) {
         boolean isNight = player.level().isNight();
         int normalCooldown = 200;
         int nightCooldown = 160;
         if (key == 2 && player.onGround()) {
            this.activateNocturnalUplift(player, chestplate, isNight, nightCooldown, normalCooldown);
         }

         if (key == 4) {
            int remainingCooldown = CooldownsManager.getCooldown(chestplate, "eclipsed_sight") / 20;
            if (remainingCooldown > 0) {
               player.displayClientMessage(
                  Component.translatable(
                        "item.traveloptics.message.forlorn_harbinger.ability_cooldown",
                        new Object[]{Component.translatable("item.traveloptics.ability.eclipsed_sight"), remainingCooldown}
                     )
                     .withStyle(ChatFormatting.RED),
                  true
               );
               return;
            }

            player.level().playSound(null, player.blockPosition(), (SoundEvent)ACSoundRegistry.FORSAKEN_BITE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
            SwitchManager.toggleSwitch(chestplate, "eclipsed_sight");
            CooldownsManager.setCooldown(chestplate, "eclipsed_sight", 60, 60);
         }

         if (key == 1 && player.isFallFlying()) {
            int remainingCooldown = CooldownsManager.getCooldown(chestplate, "crimson_descend") / 20;
            if (remainingCooldown > 0) {
               player.displayClientMessage(
                  Component.translatable(
                        "item.traveloptics.message.forlorn_harbinger.ability_cooldown",
                        new Object[]{Component.translatable("item.traveloptics.ability.crimson_descend"), remainingCooldown}
                     )
                     .withStyle(ChatFormatting.RED),
                  true
               );
               return;
            }

            double bloodSpellPower = player.getAttributeValue(AttributeRegistry.BLOOD_SPELL_POWER);
            int amplifier = 10 + (int)(bloodSpellPower * 10.0);
            player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.CRIMSON_DESCEND.get(), SoundSource.PLAYERS, 2.0F, 1.0F);
            player.addEffect(new MobEffectInstance(TravelopticsEffects.CRIMSON_DESCEND, 12000, amplifier, false, false, false));
            CooldownsManager.setCooldown(chestplate, "crimson_descend", isNight ? nightCooldown : normalCooldown, isNight ? nightCooldown : normalCooldown);
         }
      }
   }

   private void activateNocturnalUplift(Player player, ItemStack chestplate, boolean isNight, int nightCooldown, int normalCooldown) {
      int remainingCooldown = CooldownsManager.getCooldown(chestplate, "nocturnal_uplift") / 20;
      if (remainingCooldown > 0) {
         player.displayClientMessage(
            Component.translatable(
                  "item.traveloptics.message.forlorn_harbinger.ability_cooldown",
                  new Object[]{Component.translatable("item.traveloptics.ability.nocturnal_uplift"), remainingCooldown}
               )
               .withStyle(ChatFormatting.RED),
            true
         );
      } else {
         player.level()
            .addParticle(
               new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.BLOOD.get()).getTargetingColor(), 8.0F),
               player.getX(),
               player.getY() + 0.165F,
               player.getZ(),
               0.0,
               0.0,
               0.0
            );
         player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.NOCTURNAL_UPLIFT.get(), SoundSource.PLAYERS, 1.5F, 1.0F);
         double launchPower = 2.0;
         Vec3 launchVector = new Vec3(player.getDeltaMovement().x, launchPower, player.getDeltaMovement().z);
         player.setDeltaMovement(launchVector);
         double knockbackStrength = 1.5;
         double radius = 6.0;
         int darknessRestored = 0;
         int darknessPerHit = isNight ? 20 : 10;

         for (LivingEntity entity : player.level()
            .getEntitiesOfClass(
               LivingEntity.class,
               player.getBoundingBox().inflate(radius),
               entityx -> entityx != player && !entityx.isAlliedTo(player) && (!(entityx instanceof TamableAnimal tamable) || !tamable.isTame())
            )) {
            Vec3 knockbackDirection = entity.position().subtract(player.position()).normalize().scale(knockbackStrength);
            entity.setDeltaMovement(entity.getDeltaMovement().add(knockbackDirection));
            if (DarknessManager.getDarkness(chestplate) < 300) {
               darknessRestored += darknessPerHit;
            }
         }

         if (darknessRestored > 0) {
            DarknessManager.addDarkness(chestplate, player, darknessRestored);
         }

         CooldownsManager.setCooldown(chestplate, "nocturnal_uplift", isNight ? nightCooldown : normalCooldown, isNight ? nightCooldown : normalCooldown);
      }
   }

   public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
      return true;
   }

   public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
      return ElytraItem.isFlyEnabled(stack);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      int darkness = DarknessManager.getDarkness(stack);
      int darknessPercentage = (int)((double)darkness / 300.0 * 100.0);
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.passive"));
         tooltip.add(
            Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.nocturnal_uplift.start")
               .append(TravelopticsKeybinds.KEY_X.getTranslatedKeyMessage())
               .append(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.nocturnal_uplift"))
         );
         tooltip.add(
            Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.eclipsed_sight.start")
               .append(TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage())
               .append(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.eclipsed_sight"))
         );
         tooltip.add(
            Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.crimson_dive.start")
               .append(TravelopticsKeybinds.KEY_Z.getTranslatedKeyMessage())
               .append(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.crimson_dive"))
         );
      } else {
         tooltip.add(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip1"));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.forlorn_harbinger.tooltip2"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         if (this.type == Type.CHESTPLATE) {
            tooltip.add(Component.literal(""));
            tooltip.add(
               Component.translatable("item.traveloptics.forlorn_harbinger.tooltip.darkness", new Object[]{darknessPercentage + "%"})
                  .withStyle(ChatFormatting.YELLOW)
            );
         }
      }

      tooltip.add(Component.literal(""));
   }

   private boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof ForlornHarbingerArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof ForlornHarbingerArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof ForlornHarbingerArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof ForlornHarbingerArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new ForlornHarbingerArmorRenderer(new ForlornHarbingerArmorModel());
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   private PlayState wings(AnimationState<ForlornHarbingerArmorItem> animationState) {
      Entity entity = (Entity)animationState.getData(DataTickets.ENTITY);
      if (entity instanceof Player player) {
         if (player.getAbilities().flying || player.isFallFlying()) {
            animationState.getController().setAnimation(RawAnimation.begin().then("flying", LoopType.LOOP));
         } else if (player.onGround()) {
            animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         }
      } else {
         animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
      }

      return PlayState.CONTINUE;
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "winged_armor", 15, this::wings)});
   }
}
