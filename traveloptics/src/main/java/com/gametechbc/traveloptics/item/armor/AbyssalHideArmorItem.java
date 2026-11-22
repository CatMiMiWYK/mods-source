package com.gametechbc.traveloptics.item.armor;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.api.item.armor.IKeybindArmor;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.SwitchManager;
import com.gametechbc.traveloptics.entity.armor.abyssal_hide_armor.AbyssalHideArmorModel;
import com.gametechbc.traveloptics.entity.armor.abyssal_hide_armor.AbyssalHideArmorRenderer;
import com.gametechbc.traveloptics.init.TravelopticsKeybinds;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.TravelopticsArmorMaterials;
import com.gametechbc.traveloptics.item.UnbreakableImbueableArmor;
import com.gametechbc.traveloptics.network.ArmorKeyPacket;
import com.gametechbc.traveloptics.util.TravelopticsKeybindManager;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Orb_Entity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import java.lang.reflect.Field;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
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

public class AbyssalHideArmorItem extends UnbreakableImbueableArmor implements IKeybindArmor {
   private static final double TRACKING_RANGE = 15.0;
   private static final String ABILITY_ORBITAL_VOID = "orbital_void";
   public static final String COOLDOWN_ORBITAL_VOID = "orbital_void";
   private static final String COOLDOWN_ORBITAL_VOID_TOGGLE = "orbital_void_toggle";
   public static final int COOLDOWN_ORBITAL_VOID_TICKS = 400;
   private static final int COOLDOWN_ORBITAL_VOID_TOGGLE_TICKS = 20;

   public AbyssalHideArmorItem(Type slot, Properties settings) {
      super(TravelopticsArmorMaterials.ABYSSAL_HIDE, slot, settings);
   }

   @Override
   protected Set<Type> getImbuableArmorTypes() {
      return Set.of(Type.CHESTPLATE);
   }

   @Override
   protected Map<Type, Integer> getMaxSpellSlots() {
      return Map.of(Type.CHESTPLATE, 1);
   }

   public void inventoryTick(ItemStack stack, Level world, Entity entity, int slot, boolean selected) {
      super.inventoryTick(stack, world, entity, slot, selected);
      if (entity instanceof Player player) {
         if (this.isWearingFullSet(player)) {
            ItemStack chestplate = player.getItemBySlot(Type.CHESTPLATE.getSlot());
            if (stack == chestplate) {
               CooldownsManager.tickCooldown(chestplate);
               if (world.isClientSide && TravelopticsKeybindManager.getClientSidePlayer() == player && TravelopticsKeybindManager.isKeyDown(4)) {
                  TravelopticsMessages.sendToServer(new ArmorKeyPacket(EquipmentSlot.CHEST.ordinal(), player.getId(), 4));
                  this.onKeyPacket(player, stack, 4);
               }

               if (!world.isClientSide) {
                  if (CooldownsManager.getCooldown(chestplate, "orbital_void") > 0) {
                     return;
                  }

                  if (SwitchManager.isEnabled(chestplate, "orbital_void") && (double)player.getHealth() <= (double)player.getMaxHealth() * 0.75) {
                     this.shootAbyssOrbs(world, player);
                     world.playSound(null, player.blockPosition(), (SoundEvent)TravelopticsSounds.ORBITAL_VOID_PULSE.get(), SoundSource.PLAYERS, 1.0F, 1.0F);
                     CooldownsManager.setCooldown(chestplate, "orbital_void", 400, 400);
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
            int toggleCooldown = CooldownsManager.getCooldown(chestplate, "orbital_void_toggle");
            if (toggleCooldown > 0) {
               return;
            }

            boolean wasEnabled = SwitchManager.isEnabled(chestplate, "orbital_void");
            SwitchManager.toggleSwitch(chestplate, "orbital_void");
            boolean isNowEnabled = !wasEnabled;
            player.level()
               .playSound(
                  null,
                  player.blockPosition(),
                  (SoundEvent)ModSounds.LEVIATHAN_IDLE.get(),
                  SoundSource.PLAYERS,
                  1.0F,
                  0.8F + player.level().getRandom().nextFloat() * 0.4F
               );
            if (isNowEnabled) {
               player.displayClientMessage(Component.translatable("item.traveloptics.abyssal_hide_armor.message.orbital_void_enabled").withStyle(ChatFormatting.GREEN), true);
            } else {
               player.displayClientMessage(Component.translatable("item.traveloptics.abyssal_hide_armor.message.orbital_void_disabled").withStyle(ChatFormatting.RED), true);
            }

            CooldownsManager.setCooldown(chestplate, "orbital_void_toggle", 20, 20);
         }
      }
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, world, tooltip, flag);
      if (Screen.hasShiftDown()) {
         tooltip.add(
            Component.translatable("item.traveloptics.abyssal_hide_armor.tooltip.orbital_void_keybind", new Object[]{TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage()})
         );
      } else {
         tooltip.add(Component.translatable("item.traveloptics.abyssal_hide_armor.tooltip").withStyle(ChatFormatting.GREEN));
         tooltip.add(Component.translatable("item.traveloptics.abyssal_hide_armor.tooltip1"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      if (this.type == Type.CHESTPLATE) {
         tooltip.add(Component.literal(""));
         boolean isEnabled = SwitchManager.isEnabled(stack, "orbital_void");
         String statusKey = isEnabled ? "enabled" : "disabled";
         tooltip.add(
            Component.literal("[")
               .append(TravelopticsKeybinds.KEY_B.getTranslatedKeyMessage())
               .withStyle(ChatFormatting.YELLOW)
               .append(Component.translatable("item.traveloptics.abyssal_hide_armor.ability.orbital_void.status." + statusKey))
         );
      }

      tooltip.add(Component.literal(""));
   }

   private float calculateAbyssOrbDamage(LivingEntity entity) {
      float enderSpellPower = (float)entity.getAttributeValue(AttributeRegistry.ENDER_SPELL_POWER);
      float eldritchSpellPower = (float)entity.getAttributeValue(AttributeRegistry.ELDRITCH_SPELL_POWER);
      return (enderSpellPower + eldritchSpellPower) * 3.0F;
   }

   private void shootAbyssOrbs(Level level, LivingEntity entity) {
      int orbCount = 6;
      float getDamage = this.calculateAbyssOrbDamage(entity);
      double angleBetween = (Math.PI * 2) / (double)orbCount;

      for (int i = 0; i < orbCount; i++) {
         double angle = angleBetween * (double)i;
         double offsetX = Math.sin(angle) * 6.0;
         double offsetZ = Math.cos(angle) * 6.0;
         double motionScale = 3.0;
         Vec3 motion = new Vec3(offsetX, 0.0, offsetZ).normalize().scale(motionScale);
         EntityType<?> entityType = (EntityType<?>)EntityType.byString("cataclysm:abyss_orb").orElse(null);
         if (entityType != null) {
            Projectile projectile = (Projectile)entityType.create(level);
            if (projectile != null) {
               projectile.moveTo(entity.getX(), entity.getY() + 1.5, entity.getZ(), 0.0F, 0.0F);
               projectile.setDeltaMovement(motion.x(), motion.y(), motion.z());
               LivingEntity target = this.findNearestTarget(level, entity);
               if (target != null && projectile instanceof Abyss_Orb_Entity) {
                  Abyss_Orb_Entity abyssOrb = (Abyss_Orb_Entity)projectile;
                  abyssOrb.setTracking(true);
                  abyssOrb.setOwner(entity);
                  abyssOrb.setDamage(getDamage);

                  try {
                     Field finalTargetField = Abyss_Orb_Entity.class.getDeclaredField("finalTarget");
                     finalTargetField.setAccessible(true);
                     finalTargetField.set(abyssOrb, target);
                  } catch (IllegalAccessException | NoSuchFieldException var22) {
                     var22.printStackTrace();
                  }
               }

               level.addFreshEntity(projectile);
            }
         }
      }
   }

   private LivingEntity findNearestTarget(Level level, LivingEntity caster) {
      AABB boundingBox = new AABB(
         caster.getX() - 15.0,
         caster.getY() - 15.0,
         caster.getZ() - 15.0,
         caster.getX() + 15.0,
         caster.getY() + 15.0,
         caster.getZ() + 15.0
      );
      List<LivingEntity> possibleTargets = level.getEntitiesOfClass(LivingEntity.class, boundingBox, entity -> {
         if (entity == caster) {
            return false;
         } else if (caster.isAlliedTo(entity)) {
            return false;
         } else {
            if (entity instanceof TamableAnimal tamable && tamable.isTame() && tamable.getOwner() == caster) {
               return false;
            }

            return true;
         }
      });
      return possibleTargets.isEmpty() ? null : possibleTargets.stream().min(Comparator.comparingDouble(caster::distanceToSqr)).orElse(null);
   }

   private boolean isWearingFullSet(Player player) {
      return player.getItemBySlot(Type.HELMET.getSlot()).getItem() instanceof AbyssalHideArmorItem
         && player.getItemBySlot(Type.CHESTPLATE.getSlot()).getItem() instanceof AbyssalHideArmorItem
         && player.getItemBySlot(Type.LEGGINGS.getSlot()).getItem() instanceof AbyssalHideArmorItem
         && player.getItemBySlot(Type.BOOTS.getSlot()).getItem() instanceof AbyssalHideArmorItem;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   public GeoArmorRenderer<?> supplyRenderer() {
      return new AbyssalHideArmorRenderer(new AbyssalHideArmorModel());
   }
}
