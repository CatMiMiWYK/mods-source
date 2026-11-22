package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.SwitchManager;
import com.gametechbc.traveloptics.entity.armor.tectonic_crest_armor.TectonicCrestArmorModel;
import com.gametechbc.traveloptics.entity.armor.tectonic_crest_armor.TectonicCrestArmorRenderer;
import com.gametechbc.traveloptics.entity.projectiles.GalenaTremorAoe;
import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import com.gametechbc.traveloptics.network.ArmorKeyPacket;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.gametechbc.traveloptics.util.TravelopticsKeybindManager;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ArmorItem.Type;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class TectonicCrestArmorItem extends UnbreakableImbueableArmor implements IKeybindArmor {
   private static final double KNOCKBACK_RADIUS = 7.0;
   private static final float KNOCKBACK_FORCE = 2.0F;
   private static final float BASE_DAMAGE = 6.0F;
   private static final int FIRE_DURATION_SECONDS = 10;
   private static final String ABILITY_TECTONIC_WARD = "tectonic_ward";
   public static final String COOLDOWN_TECTONIC_WARD = "tectonic_ward";
   private static final String COOLDOWN_TECTONIC_TOGGLE = "tectonic_toggle";
   private static final int COOLDOWN_TECTONIC_TOGGLE_TICKS = 20;
   public static final int COOLDOWN_TICKS = 400;
   private static final int FIRE_RESISTANCE_DURATION = 200;

   public TectonicCrestArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.TECTONIC_CREST, slot, settings);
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
         ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
         if (stack == chestplate && chestplate.getItem() == this) {
            if (isWearingFullSet(player)) {
               if (!level.isClientSide) {
                  CooldownsManager.tickCooldown(chestplate);
                  this.grantFireResistance(player);
               }

               if (level.isClientSide && TravelopticsKeybindManager.getClientSidePlayer() == player && TravelopticsKeybindManager.isKeyDown(4)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4));
                  this.onKeyPacket(player, stack, 4);
               }
            }
         }
      }
   }

   public static void onPlayerTakeDamage(Player player, ItemStack chestplate, float damageAmount) {
      if (isWearingFullSet(player)) {
         if (SwitchManager.isEnabled(chestplate, "tectonic_ward")) {
            if (CooldownsManager.getCooldown(chestplate, "tectonic_ward") <= 0) {
               triggerTectonicShockwave(player, damageAmount);
               CooldownsManager.setCooldown(chestplate, "tectonic_ward", 400, 400);
            }
         }
      }
   }

   private static void triggerTectonicShockwave(Player player, float damageAmount) {
      Level level = player.level();
      if (!level.isClientSide) {
         float spellPowerMultiplier = TOGeneralUtils.getSpellPowerScaling(
            player, AttributeRegistry.FIRE_SPELL_POWER, AttributeRegistry.SPELL_POWER
         );
         float finalDamage = (6.0F + damageAmount) * spellPowerMultiplier * 1.5F;
         AABB boundingBox = new AABB(
            player.getX() - 7.0,
            player.getY() - 7.0,
            player.getZ() - 7.0,
            player.getX() + 7.0,
            player.getY() + 7.0,
            player.getZ() + 7.0
         );

         for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, boundingBox, entityx -> {
            if (entityx == player) {
               return false;
            } else if (player.isAlliedTo(entityx)) {
               return false;
            } else {
               if (entityx instanceof TamableAnimal tamable && tamable.isTame()) {
                  return tamable.getOwner() != player;
               }

               return true;
            }
         })) {
            DamageSource shockwaveDamageSource = new DamageSource(
               DamageSources.getHolderFromResource(entity, TravelopticsDamageTypes.TECTONIC_CREST), player, null
            );
            Vec3 knockbackVector = entity.position().subtract(player.position()).normalize().scale(2.0);
            entity.setDeltaMovement(knockbackVector);
            entity.hurt(shockwaveDamageSource, finalDamage);
            entity.igniteForSeconds(10);
         }

         level.playSound(
            null,
            player.getX(),
            player.getY(),
            player.getZ(),
            (SoundEvent)ACSoundRegistry.LUXTRUCTOSAURUS_STOMP.get(),
            SoundSource.PLAYERS,
            1.0F,
            1.0F
         );
         MagicManager.spawnParticles(
            level,
            new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.FIRE.get()).getTargetingColor(), 7.0F),
            player.getX(),
            player.getY() + 0.165F,
            player.getZ(),
            1,
            0.0,
            0.0,
            0.0,
            0.0,
            true
         );
         Vec3 playerPos = player.position();
         spawnGalenaTremorAoe(level, player, playerPos);
         spawnFireParticles(level, playerPos);
         spawnLavaPopParticles(level, playerPos);
      }
   }

   private static void spawnGalenaTremorAoe(Level level, Player player, Vec3 pos) {
      GalenaTremorAoe tremorAoe = new GalenaTremorAoe(level, 7.0F);
      tremorAoe.setOwner(player);
      tremorAoe.moveTo(pos);
      level.addFreshEntity(tremorAoe);
   }

   private static void spawnFireParticles(Level level, Vec3 center) {
      for (int i = 0; i < 35; i++) {
         double angle = level.random.nextDouble() * 2.0 * Math.PI;
         double distance = level.random.nextDouble() * 7.0;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         double y = center.y + 0.5;
         double vy = 0.15 + level.random.nextDouble() * 0.2;
         double vx = (level.random.nextDouble() - 0.5) * 0.08;
         double vz = (level.random.nextDouble() - 0.5) * 0.08;
         MagicManager.spawnParticles(level, ParticleHelper.EMBERS, x, y, z, 1, vx, vy, vz, 0.15, false);
      }
   }

   private static void spawnLavaPopParticles(Level level, Vec3 center) {
      for (int i = 0; i < 25; i++) {
         double angle = level.random.nextDouble() * 2.0 * Math.PI;
         double distance = level.random.nextDouble() * 7.0 * 0.8;
         double x = center.x + Math.cos(angle) * distance;
         double z = center.z + Math.sin(angle) * distance;
         double y = center.y - 0.7;
         double vy = 0.08 + level.random.nextDouble() * 0.12;
         double vx = (level.random.nextDouble() - 0.5) * 0.12;
         double vz = (level.random.nextDouble() - 0.5) * 0.12;
         MagicManager.spawnParticles(level, ParticleTypes.LAVA, x, y, z, 1, vx, vy, vz, 0.12, false);
      }
   }

   @Override
   public void onKeyPacket(Player player, ItemStack itemStack, int key) {
      ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
      if (!chestplate.isEmpty() && chestplate.getItem() == this) {
         if (key == 4) {
            int toggleCooldown = CooldownsManager.getCooldown(chestplate, "tectonic_toggle");
            if (toggleCooldown > 0) {
               return;
            }

            boolean wasEnabled = SwitchManager.isEnabled(chestplate, "tectonic_ward");
            SwitchManager.toggleSwitch(chestplate, "tectonic_ward");
            boolean isNowEnabled = !wasEnabled;
            player.level()
               .playSound(
                  null,
                  player.blockPosition(),
                  (SoundEvent)ACSoundRegistry.LUXTRUCTOSAURUS_JUMP.get(),
                  SoundSource.PLAYERS,
                  1.0F,
                  0.8F + player.level().getRandom().nextFloat() * 0.4F
               );
            if (isNowEnabled) {
               player.displayClientMessage(Component.translatable("item.traveloptics.tectonic_crest.message.tectonic_ward_enabled").withStyle(ChatFormatting.GREEN), true);
            } else {
               player.displayClientMessage(Component.translatable("item.traveloptics.tectonic_crest.message.tectonic_ward_disabled").withStyle(ChatFormatting.RED), true);
            }

            CooldownsManager.setCooldown(chestplate, "tectonic_toggle", 20, 20);
         }
      }
   }

   private void grantFireResistance(Player player) {
      if (!player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
         player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 200, 0, false, false));
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.translatable("item.traveloptics.tectonic_crest_armor.tooltip.tectonic_ward_keybind", new Object[]{TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage()})
         );
      } else {
         tooltip.add(Component.translatable("item.traveloptics.tectonic_crest_armor.tooltip").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.tectonic_crest_armor.tooltip1"));
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.tectonic_crest_armor.tooltip2"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      if (this.type == Type.CHESTPLATE) {
         tooltip.add(Component.literal(""));
         boolean isEnabled = SwitchManager.isEnabled(stack, "tectonic_ward");
         String statusKey = isEnabled ? "enabled" : "disabled";
         tooltip.add(
            Component.literal("[")
               .append(TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage())
               .withStyle(ChatFormatting.YELLOW)
               .append(Component.translatable("item.traveloptics.tectonic_crest.ability.tectonic_ward.status." + statusKey))
         );
      }

      tooltip.add(Component.literal(""));
   }

   public static boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof TectonicCrestArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof TectonicCrestArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof TectonicCrestArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof TectonicCrestArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new TectonicCrestArmorRenderer(new TectonicCrestArmorModel());
   }
}
