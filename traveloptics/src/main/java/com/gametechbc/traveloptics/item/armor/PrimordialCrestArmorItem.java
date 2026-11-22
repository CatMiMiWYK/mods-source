package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.AbstractImbuableArmorItem;
import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.SwitchManager;
import com.gametechbc.traveloptics.entity.armor.primordial_crest_armor.PrimordialCrestArmorArmorRenderer;
import com.gametechbc.traveloptics.entity.armor.primordial_crest_armor.PrimordialCrestArmorModel;
import com.gametechbc.traveloptics.entity.projectiles.GalenaTremorAoe;
import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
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
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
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

public class PrimordialCrestArmorItem extends AbstractImbuableArmorItem implements IKeybindArmor {
   private static final double KNOCKBACK_RADIUS = 7.0;
   private static final float KNOCKBACK_FORCE = 2.0F;
   private static final float DAMAGE_AMOUNT = 6.0F;
   private static final String ABILITY_SEISMIC_WARD = "seismic_ward";
   public static final String COOLDOWN_SEISMIC_WARD = "seismic_ward";
   private static final String COOLDOWN_SEISMIC_TOGGLE = "seismic_toggle";
   private static final int COOLDOWN_SEISMIC_TOGGLE_TICKS = 20;
   public static final int COOLDOWN_TICKS = 400;

   public PrimordialCrestArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.PRIMORDIAL_CREST, slot, settings);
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
         if (stack == chestplate) {
            if (this.isWearingFullSet(player)) {
               CooldownsManager.tickCooldown(chestplate);
               if (level.isClientSide && TravelopticsKeybindManager.getClientSidePlayer() == player && TravelopticsKeybindManager.isKeyDown(4)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4));
                  this.onKeyPacket(player, stack, 4);
               }

               if (!level.isClientSide) {
                  if (CooldownsManager.getCooldown(chestplate, "seismic_ward") > 0) {
                     return;
                  }

                  if (SwitchManager.isEnabled(chestplate, "seismic_ward") && player.hurtTime > 0) {
                     this.triggerKnockbackAndDamage(player);
                     CooldownsManager.setCooldown(chestplate, "seismic_ward", 400, 400);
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
         if (key == 4) {
            int toggleCooldown = CooldownsManager.getCooldown(chestplate, "seismic_toggle");
            if (toggleCooldown > 0) {
               return;
            }

            boolean wasEnabled = SwitchManager.isEnabled(chestplate, "seismic_ward");
            SwitchManager.toggleSwitch(chestplate, "seismic_ward");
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
               player.displayClientMessage(Component.translatable("item.traveloptics.primordial_crest.message.seismic_ward_enabled").withStyle(ChatFormatting.GREEN), true);
            } else {
               player.displayClientMessage(Component.translatable("item.traveloptics.primordial_crest.message.seismic_ward_disabled").withStyle(ChatFormatting.RED), true);
            }

            CooldownsManager.setCooldown(chestplate, "seismic_toggle", 20, 20);
         }
      }
   }

   private void triggerKnockbackAndDamage(Player player) {
      Level level = player.level();
      AABB boundingBox = new AABB(
         player.getX() - 7.0, player.getY() - 7.0, player.getZ() - 7.0, player.getX() + 7.0, player.getY() + 7.0, player.getZ() + 7.0
      );
      List<LivingEntity> nearbyEntities = level.getEntitiesOfClass(LivingEntity.class, boundingBox, entityx -> {
         if (entityx == player) {
            return false;
         } else if (player.isAlliedTo(entityx)) {
            return false;
         } else {
            if (entityx instanceof TamableAnimal tamable && tamable.isTame() && tamable.getOwner() == player) {
               return false;
            }

            return true;
         }
      });
      float spellPowerMultiplier = TOGeneralUtils.getSpellPowerScaling(
         player, AttributeRegistry.NATURE_SPELL_POWER, AttributeRegistry.SPELL_POWER
      );
      float scaledDamage = 6.0F * spellPowerMultiplier * 1.5F;

      for (LivingEntity entity : nearbyEntities) {
         DamageSource knockbackDamageSource = new DamageSource(
            DamageSources.getHolderFromResource(entity, TravelopticsDamageTypes.PRIMORDIAL_CREST), player, null
         );
         DamageSources.ignoreNextKnockback(entity);
         Vec3 knockbackVector = entity.position().subtract(player.position()).normalize().scale(2.0);
         entity.setDeltaMovement(knockbackVector);
         entity.hurt(knockbackDamageSource, scaledDamage);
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
         new BlastwaveParticleOptions(((SchoolType)SchoolRegistry.HOLY.get()).getTargetingColor(), 7.0F),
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
   }

   private static void spawnGalenaTremorAoe(Level level, Player player, Vec3 pos) {
      GalenaTremorAoe tremorAoe = new GalenaTremorAoe(level, 7.0F);
      tremorAoe.setOwner(player);
      tremorAoe.moveTo(pos);
      level.addFreshEntity(tremorAoe);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.translatable("item.traveloptics.primordial_crest_armor.tooltip.seismic_ward_keybind", new Object[]{TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage()})
         );
      } else {
         tooltip.add(Component.translatable("item.traveloptics.primordial_crest_armor.tooltip").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.primordial_crest_armor.tooltip1"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      if (this.type == Type.CHESTPLATE) {
         tooltip.add(Component.literal(""));
         boolean isEnabled = SwitchManager.isEnabled(stack, "seismic_ward");
         String statusKey = isEnabled ? "enabled" : "disabled";
         tooltip.add(
            Component.literal("[")
               .append(TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage())
               .withStyle(ChatFormatting.YELLOW)
               .append(Component.translatable("item.traveloptics.primordial_crest.ability.seismic_ward.status." + statusKey))
         );
      }

      tooltip.add(Component.literal(""));
   }

   private boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof PrimordialCrestArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof PrimordialCrestArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof PrimordialCrestArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof PrimordialCrestArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new PrimordialCrestArmorArmorRenderer(new PrimordialCrestArmorModel());
   }
}
