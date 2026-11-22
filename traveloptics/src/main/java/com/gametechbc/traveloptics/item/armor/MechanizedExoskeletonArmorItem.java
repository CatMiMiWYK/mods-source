package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import com.gametechbc.traveloptics.api.particle.ElytraParticleManager;
import com.gametechbc.traveloptics.api.particle.JetpackParticleManager;
import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.PlasmaFuelManager;
import com.gametechbc.traveloptics.entity.armor.mechanized_exoskeleton_armor.MechanizedExoskeletonModel;
import com.gametechbc.traveloptics.entity.armor.mechanized_exoskeleton_armor.MechanizedExoskeletonRenderer;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedWitherHomingMissileEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import com.gametechbc.traveloptics.network.ArmorKeyPacket;
import com.gametechbc.traveloptics.util.TravelopticsKeybindManager;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.Animation.LoopType;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.util.GeckoLibUtil;

public class MechanizedExoskeletonArmorItem extends UnbreakableImbueableArmor implements IKeybindArmor {
   private int onKeyTickCounter = 0;
   private int lastFuelLevel = Integer.MAX_VALUE;
   private boolean isUsingMissiles = false;
   private boolean isUsingLasers = false;
   private int lastLaserUseTick = 0;
   private int lastMissileUseTick = 0;
   private static final int ABILITY_TIMEOUT_TICKS = 20;
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

   public MechanizedExoskeletonArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.MECHANIZED_EXOSKELETON, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks) {
      return true;
   }

   public boolean canElytraFly(ItemStack stack, LivingEntity entity) {
      return ElytraItem.isFlyEnabled(stack);
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, level, entity, slot, selected);
      if (entity instanceof Player player) {
         ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
         if (stack != chestplate) {
            return;
         }

         int currentFuel = PlasmaFuelManager.getPlasmaFuel(chestplate);
         if (this.isWearingFullSet(player)) {
            if (this.isUsingLasers && player.tickCount - this.lastLaserUseTick > 20) {
               this.isUsingLasers = false;
            }

            if (this.isUsingMissiles && player.tickCount - this.lastMissileUseTick > 20) {
               this.isUsingMissiles = false;
            }

            if (level.isClientSide && TravelopticsKeybindManager.getClientSidePlayer() == player) {
               if (TravelopticsKeybindManager.isKeyDown(2)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 2));
                  this.onKeyPacket(player, stack, 2);
               } else if (TravelopticsKeybindManager.wasKeyJustReleased(2)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 2, true));
                  this.onKeyReleased(player, stack, 2);
               }

               if (TravelopticsKeybindManager.isKeyDown(1)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 1));
                  this.onKeyPacket(player, stack, 1);
               } else if (TravelopticsKeybindManager.wasKeyJustReleased(1)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 1, true));
                  this.onKeyReleased(player, stack, 1);
               }

               if (TravelopticsKeybindManager.isKeyDown(4)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4));
                  this.onKeyPacket(player, stack, 4);
               } else if (TravelopticsKeybindManager.wasKeyJustReleased(4)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4, true));
                  this.onKeyReleased(player, stack, 4);
               }
            }

            if (currentFuel < 300) {
               boolean canRegenFuel = player.onGround()
                  || player.getY() - (double)player.level().getHeightmapPos(Types.MOTION_BLOCKING_NO_LEAVES, player.blockPosition()).getY() <= 1.8;
               if (this.isWearingFullSet(player) && canRegenFuel && !this.isUsingMissiles && !this.isUsingLasers && player.tickCount % 2 == 0) {
                  PlasmaFuelManager.addPlasmaFuel(chestplate, player, 1);
               }
            }

            if (player.isFallFlying()) {
               if (!level.isClientSide && player.tickCount % 2 == 0) {
                  TOGeneralUtils.applyFlightSpeedLimit(player, 3.8, true, true);
               }

               if (currentFuel >= 4) {
                  ElytraParticleManager.spawnParticles(player, ParticleTypes.FLAME, 2, true);
               } else {
                  ElytraParticleManager.spawnParticles(player, ParticleTypes.CAMPFIRE_COSY_SMOKE, 1, true);
               }
            }

            if (!level.isClientSide) {
               if (currentFuel <= 3 && this.lastFuelLevel > 3) {
                  player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.JETPACK_WARNING.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               }

               if (currentFuel < 3 && !player.onGround()) {
                  this.consumeItemForFuel(player, chestplate);
               }
            }

            this.lastFuelLevel = currentFuel;
         }
      }
   }

   private void consumeItemForFuel(Player player, ItemStack chestplate) {
      Inventory inventory = player.getInventory();
      if (TOCurioUtils.getWearingCurio(player, (Item)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get())) {
         for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack stack = inventory.getItem(i);
            if (stack.getItem() == TravelopticsItems.PLASMA_POWER_CELL.get()) {
               stack.shrink(1);
               PlasmaFuelManager.setPlasmaFuel(chestplate, 300);
               JetpackParticleManager.spawnParticles(player, ParticleHelper.ELECTRICITY, 15, true);
               player.displayClientMessage(
                  Component.translatable("item.traveloptics.mechanized_exoskeleton.message.power_cell_fuel")
                     .withStyle(style -> style.withColor(15219515))
                     .withStyle(ChatFormatting.BOLD),
                  true
               );
               player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.JETPACK_THRUST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               return;
            }
         }
      } else {
         for (int ix = 0; ix < inventory.getContainerSize(); ix++) {
            ItemStack stack = inventory.getItem(ix);
            if (stack.getItem() == ((Block)ACBlockRegistry.TESLA_BULB.get()).asItem()) {
               stack.shrink(1);
               int currentFuel = PlasmaFuelManager.getPlasmaFuel(chestplate);
               int maxFuel = 300;
               int newFuel = Math.min(currentFuel + maxFuel / 2, maxFuel);
               PlasmaFuelManager.setPlasmaFuel(chestplate, newFuel);
               JetpackParticleManager.spawnParticles(player, ParticleHelper.ELECTRICITY, 15, true);
               player.displayClientMessage(
                  Component.translatable("item.traveloptics.mechanized_exoskeleton.message.tesla_bulb_fuel")
                     .withStyle(style -> style.withColor(15219515))
                     .withStyle(ChatFormatting.BOLD),
                  true
               );
               player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.JETPACK_THRUST.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
               return;
            }
         }
      }
   }

   @Override
   public void onKeyPacket(Player player, ItemStack itemStack, int key) {
      this.onKeyTickCounter++;
      ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
      if (!chestplate.isEmpty() && chestplate.getItem() == this) {
         int currentFuel = PlasmaFuelManager.getPlasmaFuel(chestplate);
         if (key == 2 && this.isWearingFullSet(player)) {
            boolean hasFuelForBoost = currentFuel >= 2;
            boolean hasFuelForJetpack = currentFuel >= 2;
            if (player.isFallFlying()) {
               if (hasFuelForBoost) {
                  int newFuel = currentFuel - 2;
                  PlasmaFuelManager.setPlasmaFuel(chestplate, newFuel);
                  Vec3 boost = player.getLookAngle().scale(0.2);
                  player.setDeltaMovement(player.getDeltaMovement().add(boost));
                  ElytraParticleManager.spawnParticles(player, ParticleHelper.EMBERS, 6, false);
                  TravelopticsMod.PROXY
                     .playTickableSound(
                        player,
                        (SoundEvent)TravelopticsSounds.JETPACK_THRUSTER_LOOP.get(),
                        entity -> entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof MechanizedExoskeletonArmorItem
                     );
               } else {
                  player.displayClientMessage(Component.translatable("item.traveloptics.mechanized_exoskeleton.message.no_fuel").withStyle(ChatFormatting.RED), true);
               }
            } else if (hasFuelForJetpack) {
               int newFuel = currentFuel - 2;
               PlasmaFuelManager.setPlasmaFuel(chestplate, newFuel);
               Vec3 velocity = player.getDeltaMovement();
               double newUpwardVelocity = Math.min(velocity.y + 0.1, 1.5);
               player.setDeltaMovement(velocity.x, Math.max(newUpwardVelocity, 0.1), velocity.z);
               player.fallDistance = 0.0F;
               JetpackParticleManager.spawnParticles(player, ParticleHelper.EMBERS, 6, false);
               TravelopticsMod.PROXY
                  .playTickableSound(
                     player,
                     (SoundEvent)TravelopticsSounds.JETPACK_THRUSTER_LOOP.get(),
                     entity -> entity.getItemBySlot(EquipmentSlot.CHEST).getItem() instanceof MechanizedExoskeletonArmorItem
                  );
            } else {
               player.displayClientMessage(Component.translatable("item.traveloptics.mechanized_exoskeleton.message.no_fuel").withStyle(ChatFormatting.RED), true);
            }
         }

         if (key == 1 && this.isWearingFullSet(player)) {
            this.isUsingLasers = true;
            this.lastLaserUseTick = player.tickCount;
            if (this.onKeyTickCounter % 5 == 0) {
               int fuelRequired = 8;
               if (!player.onGround() && TOCurioUtils.getWearingCurio(player, (Item)TravelopticsItems.ELYTRA_JETPACK_COMPONENT.get())) {
                  fuelRequired = 4;
               }

               if (currentFuel < fuelRequired) {
                  player.displayClientMessage(Component.translatable("item.traveloptics.mechanized_exoskeleton.message.no_fuel2").withStyle(ChatFormatting.RED), true);
                  this.isUsingLasers = false;
                  return;
               }

               int newFuel = currentFuel - fuelRequired;
               PlasmaFuelManager.setPlasmaFuel(chestplate, newFuel);
               this.fireLasers(player, 8.0F);
            }
         } else {
            this.isUsingLasers = false;
         }

         if (key == 4 && this.isWearingFullSet(player)) {
            this.isUsingMissiles = true;
            this.lastMissileUseTick = player.tickCount;
            if (this.onKeyTickCounter % 20 == 0) {
               if (currentFuel < 30) {
                  player.displayClientMessage(Component.translatable("item.traveloptics.mechanized_exoskeleton.message.no_fuel2").withStyle(ChatFormatting.RED), true);
                  this.isUsingMissiles = false;
                  return;
               }

               int newFuel = currentFuel - 30;
               PlasmaFuelManager.setPlasmaFuel(chestplate, newFuel);
               this.fireMissiles(player, 10.0F);
            }
         } else {
            this.isUsingMissiles = false;
         }
      }
   }

   @Override
   public void onKeyReleased(Player player, ItemStack itemStack, int type) {
      if (type == 2) {
         TravelopticsMod.PROXY.stopTickableSound(player, (SoundEvent)TravelopticsSounds.JETPACK_THRUSTER_LOOP.get());
      }
   }

   private void fireLasers(Player player, float laserDamage) {
      double offsetSide = 0.57;
      double offsetFrontBack = 0.55;
      double laserYOffset = -0.4;
      float yawRad = player.getYRot() * (float) (Math.PI / 180.0);
      Vec3 lookVec = player.getLookAngle().normalize();
      double offsetXLeft = -offsetSide * (double)Mth.cos(yawRad);
      double offsetZLeft = -offsetSide * (double)Mth.sin(yawRad);
      double offsetXRight = offsetSide * (double)Mth.cos(yawRad);
      double offsetZRight = offsetSide * (double)Mth.sin(yawRad);
      double offsetXFrontBack = lookVec.x * offsetFrontBack;
      double offsetZFrontBack = lookVec.z * offsetFrontBack;
      Vec3 laserPosLeft = new Vec3(
         player.getX() + offsetXLeft + offsetXFrontBack, player.getEyeY() + laserYOffset, player.getZ() + offsetZLeft + offsetZFrontBack
      );
      Vec3 laserPosRight = new Vec3(
         player.getX() + offsetXRight + offsetXFrontBack, player.getEyeY() + laserYOffset, player.getZ() + offsetZRight + offsetZFrontBack
      );
      Vec3 lookVecNormalized = player.getViewVector(1.0F).normalize();
      Vec3 powerVec = lookVecNormalized.scale(1.3);
      float yRot = (float)(Mth.atan2(lookVecNormalized.z, lookVecNormalized.x) * (180.0 / Math.PI)) + 90.0F;
      float xRot = (float)(
         -(
            Mth.atan2(
                  lookVecNormalized.y,
                  Math.sqrt(lookVecNormalized.x * lookVecNormalized.x + lookVecNormalized.z * lookVecNormalized.z)
               )
               * (180.0 / Math.PI)
         )
      );
      Laser_Beam_Entity leftLaser = new Laser_Beam_Entity(
         (EntityType)ModEntities.LASER_BEAM.get(),
         player,
         laserPosLeft.x,
         laserPosLeft.y,
         laserPosLeft.z,
         powerVec,
         laserDamage,
         player.level()
      );
      leftLaser.setYRot(yRot);
      leftLaser.setXRot(xRot);
      player.level().addFreshEntity(leftLaser);
      Laser_Beam_Entity rightLaser = new Laser_Beam_Entity(
         (EntityType)ModEntities.LASER_BEAM.get(),
         player,
         laserPosRight.x,
         laserPosRight.y,
         laserPosRight.z,
         powerVec,
         laserDamage,
         player.level()
      );
      rightLaser.setYRot(yRot);
      rightLaser.setXRot(xRot);
      player.level().addFreshEntity(rightLaser);
      ScreenShake_Entity.ScreenShake(player.level(), player.position(), 8.0F, 0.012F, 2, 3);
      player.level().playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.LASER_SHOOT.get(), SoundSource.PLAYERS, 0.7F, 1.0F);
   }

   private void fireMissiles(Player player, float missilesDamage) {
      double offsetDistance = 0.7;
      double missileYOffset = -1.5;
      double offsetXLeft = -offsetDistance * (double)Mth.cos(player.getYRot() * (float) (Math.PI / 180.0));
      double offsetZLeft = -offsetDistance * (double)Mth.sin(player.getYRot() * (float) (Math.PI / 180.0));
      double offsetXRight = offsetDistance * (double)Mth.cos(player.getYRot() * (float) (Math.PI / 180.0));
      double offsetZRight = offsetDistance * (double)Mth.sin(player.getYRot() * (float) (Math.PI / 180.0));
      LivingEntity target = this.findMissileTarget(player);
      if (target != null) {
         Vec3 velocity = target.position().subtract(player.position()).normalize().scale(0.5);
         ExtendedWitherHomingMissileEntity leftMissile = new ExtendedWitherHomingMissileEntity(player, velocity, player.level(), 0.0F, target);
         leftMissile.setExtendedHomingMissilesDamage(missilesDamage);
         leftMissile.setShouldDealMagicDamage(true);
         leftMissile.moveTo(player.getX() + offsetXLeft, player.getEyeY() + missileYOffset, player.getZ() + offsetZLeft);
         ExtendedWitherHomingMissileEntity rightMissile = new ExtendedWitherHomingMissileEntity(player, velocity, player.level(), 0.0F, target);
         rightMissile.setExtendedHomingMissilesDamage(missilesDamage);
         rightMissile.setShouldDealMagicDamage(true);
         rightMissile.moveTo(player.getX() + offsetXRight, player.getEyeY() + missileYOffset, player.getZ() + offsetZRight);
         player.level().addFreshEntity(leftMissile);
         player.level().addFreshEntity(rightMissile);
      }

      ScreenShake_Entity.ScreenShake(player.level(), player.position(), 8.0F, 0.016F, 8, 10);
      player.level().playSound(null, player.blockPosition(), (SoundEvent)ModSounds.ROCKET_LAUNCH.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   private LivingEntity findMissileTarget(Player player) {
      double range = 20.0;
      Vec3 start = player.getEyePosition();
      Vec3 end = start.add(player.getLookAngle().scale(range));
      LivingEntity closestTarget = null;
      double closestDistance = range * range;

      for (LivingEntity entity : player.level().getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().expandTowards(end).inflate(1.0))) {
         if (entity != player && entity.isAlive() && !entity.isAlliedTo(player)) {
            AABB entityBox = entity.getBoundingBox().inflate(0.2);
            Optional<Vec3> hit = entityBox.clip(start, end);
            if (hit.isPresent()) {
               double distance = start.distanceToSqr(hit.get());
               if (distance < closestDistance) {
                  closestDistance = distance;
                  closestTarget = entity;
               }
            }
         }
      }

      if (closestTarget == null) {
         double searchRadius = 20.0;
         List<LivingEntity> nearbyEntities = player.level()
            .getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(searchRadius), e -> e != player && e.isAlive() && !e.isAlliedTo(player));
         Collections.shuffle(nearbyEntities);
         if (!nearbyEntities.isEmpty()) {
            closestTarget = nearbyEntities.get(0);
         }
      }

      return closestTarget;
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      int fuel = PlasmaFuelManager.getPlasmaFuel(stack);
      int fuelPercentage = (int)((double)fuel / 300.0 * 100.0);
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip.jetpack_keybind", new Object[]{TravelopticsKeybinds.KEY_X.getTranslatedKeyMessage()})
         );
         tooltip.add(Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip.boost_keybind", new Object[]{TravelopticsKeybinds.KEY_X.getTranslatedKeyMessage()}));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip.laser_keybind", new Object[]{TravelopticsKeybinds.KEY_Z.getTranslatedKeyMessage()}));
         tooltip.add(
            Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip.missile_keybind", new Object[]{TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage()})
         );
      } else {
         tooltip.add(Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip1"));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip2"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
         if (this.type == Type.CHESTPLATE) {
            tooltip.add(Component.literal(""));
            tooltip.add(
               Component.translatable("item.traveloptics.mechanized_exoskeleton.tooltip.fuel", new Object[]{fuelPercentage + "%"})
                  .withStyle(ChatFormatting.YELLOW)
            );
         }
      }

      tooltip.add(Component.literal(""));
   }

   private boolean isWearingFullSet(Player player) {
      return TOArmorUtils.isWearingFullSet(player, MechanizedExoskeletonArmorItem.class);
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new MechanizedExoskeletonRenderer(new MechanizedExoskeletonModel());
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   private PlayState jetpack(AnimationState<MechanizedExoskeletonArmorItem> animationState) {
      Player player = Minecraft.getInstance().player;
      boolean isUsingJetpack = player != null && TravelopticsKeybindManager.isKeyDown(2);
      boolean isUsingLaser = player != null && TravelopticsKeybindManager.isKeyDown(1);
      if (player != null && isUsingLaser) {
         animationState.getController().setAnimation(RawAnimation.begin().then("laser_launch", LoopType.LOOP));
      } else if (player != null && isUsingJetpack) {
         animationState.getController().setAnimation(RawAnimation.begin().then("jetpack_thrust", LoopType.LOOP));
      } else if (player == null || !player.getAbilities().flying && !player.isFallFlying()) {
         if (player != null && !player.getAbilities().flying && (!player.isFallFlying() || !player.onGround())) {
            animationState.getController().setAnimation(RawAnimation.begin().then("idle", LoopType.LOOP));
         }
      } else {
         animationState.getController().setAnimation(RawAnimation.begin().then("fall_flying", LoopType.LOOP));
      }

      return PlayState.CONTINUE;
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(new AnimationController[]{new AnimationController(this, "jetpack_armor", 5, this::jetpack)});
   }
}
