package com.inolia_zaicek.more_mod_tetra.Effect.IronSpell.FE;

import com.inolia_zaicek.more_mod_tetra.Damage.MMTTickZero;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Util.MMTUtil;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class FantasyTrace {
   private static final String DEVOUR_KEY = "more_tetra_tools:fantasy_devour_nbt";
   private static final ResourceLocation FANTASY_SPELL_POWER = ResourceLocation.fromNamespaceAndPath("fantasy_ending", "fantasy_spell_power");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fantasy_traceEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(0, 0, 59, "more_mod_tetra.effect.fantasy_trace.name", 0.0, 400.0, false, false, false,
         statGetter, LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fantasy_trace.tooltip", statGetter));
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(LivingIncomingDamageEvent event) {
      LivingEntity target = (LivingEntity)event.getEntity();
      if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
         if (handle(livingEntity, livingEntity.getMainHandItem(), target)) {
            return;
         }
         handle(livingEntity, livingEntity.getOffhandItem(), target);
      } else if (event.getSource().getDirectEntity() instanceof LivingEntity livingEntity) {
         if (handle(livingEntity, livingEntity.getMainHandItem(), target)) {
            return;
         }
         handle(livingEntity, livingEntity.getOffhandItem(), target);
      }
   }

   private static boolean handle(LivingEntity livingEntity, ItemStack stack, LivingEntity target) {
      if (!(stack.getItem() instanceof IModularItem item)) {
         return false;
      }
      int effectLevel = item.getEffectLevel(stack, EffectGuiStats.fantasy_traceEffect);
      if (effectLevel <= 0) {
         return false;
      }
      int number = getDevour(stack);
      if (number >= 7) {
         Holder<Attribute> fantasy = BuiltInRegistries.ATTRIBUTE.getHolder(FANTASY_SPELL_POWER).orElse(null);
         float fire = fantasy == null ? 1.0F : (float)livingEntity.getAttributeValue(fantasy);
         float atk = (float)livingEntity.getAttributeValue(Attributes.ATTACK_DAMAGE);
         float finish = fire * atk * effectLevel / 100.0F;
         DamageSource FIRE_MAGIC_DAMAGE = MMTTickZero.source(livingEntity.level(), DamageTypes.MAGIC);

         for (Mob mobs : MMTUtil.mobList(25.0, target)) {
            if (mobs != null) {
               if (mobs instanceof OwnableEntity ownableEntity && ownableEntity.getOwner() instanceof Player) {
                  continue;
               }

               mobs.invulnerableTime = 0;
               if (livingEntity instanceof Player player) {
                  mobs.setLastHurtByPlayer(player);
               }

               mobs.hurt(FIRE_MAGIC_DAMAGE, finish);
               mobs.invulnerableTime = 0;
               if (livingEntity instanceof Player player) {
                  mobs.setLastHurtByPlayer(player);
               }
            }
         }

         setDevour(stack, 0);
      } else {
         setDevour(stack, number + 1);
      }

      return true;
   }

   private static int getDevour(ItemStack stack) {
      return stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(DEVOUR_KEY);
   }

   private static void setDevour(ItemStack stack, int value) {
      CustomData data = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY);
      CompoundTag tag = data.copyTag();
      tag.putInt(DEVOUR_KEY, value);
      stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
   }
}
