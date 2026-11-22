package com.inolia_zaicek.more_mod_tetra.Effect;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.inolia_zaicek.more_mod_tetra.MoreModTetra;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

@EventBusSubscriber(
   bus = Bus.GAME,
   modid = "more_mod_tetra"
)
public class FantasyDevour {
   public static ResourceLocation FantasyDevourNbt = MoreModTetra.getResource("fantasy_devour");
   private static final ResourceLocation Kill = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "fantasy_devour_kill_number");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.fantasy_devourEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.fantasy_devour.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.fantasy_devour.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void entityKilled(LivingDeathEvent event) {
      if (event.getSource().getDirectEntity() instanceof LivingEntity livingEntity) {
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.fantasy_devourEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(mainHandItem).getString(String.valueOf(FantasyDevourNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItem);
               int kill = MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(Kill));
               if (kill < 499366777) {
                  persistentData.putInt(String.valueOf(Kill), kill + 1);
               }
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float mainEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.fantasy_devourEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(offhandItem).getString(String.valueOf(FantasyDevourNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(offhandItem);
               int kill = MMTItemTagHelper.getOrCreateTag(offhandItem).getInt(String.valueOf(Kill));
               if (kill < 499366777) {
                  persistentData.putInt(String.valueOf(Kill), kill + 1);
               }
            }
         }
      } else if (event.getSource().getEntity() instanceof LivingEntity livingEntity) {
         ItemStack mainHandItemx = livingEntity.getMainHandItem();
         ItemStack offhandItemx = livingEntity.getOffhandItem();
         if (mainHandItemx.getItem() instanceof IModularItem itemxx) {
            float mainEffectLevel = (float)itemxx.getEffectLevel(mainHandItemx, EffectGuiStats.fantasy_devourEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(mainHandItemx).getString(String.valueOf(FantasyDevourNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItemx);
               int kill = MMTItemTagHelper.getOrCreateTag(mainHandItemx).getInt(String.valueOf(Kill));
               if (kill < 499366777) {
                  persistentData.putInt(String.valueOf(Kill), kill + 1);
               }
            }
         }

         if (offhandItemx.getItem() instanceof IModularItem itemxxx) {
            float mainEffectLevel = (float)itemxxx.getEffectLevel(offhandItemx, EffectGuiStats.fantasy_devourEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(offhandItemx).getString(String.valueOf(FantasyDevourNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(offhandItemx);
               int kill = MMTItemTagHelper.getOrCreateTag(offhandItemx).getInt(String.valueOf(Kill));
               if (kill < 499366777) {
                  persistentData.putInt(String.valueOf(Kill), kill + 1);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void tooltip(ItemTooltipEvent event) {
      ItemStack itemStack = event.getItemStack();
      if (itemStack.getItem() instanceof IModularItem item) {
         float mainEffectLevel = (float)item.getEffectLevel(itemStack, EffectGuiStats.fantasy_devourEffect);
         if (mainEffectLevel > 0.0F) {
            int kill = MMTItemTagHelper.getOrCreateTag(itemStack).getInt(String.valueOf(Kill));
            if (kill > 0) {
               event.getToolTip()
                  .add(Component.translatable("tooltip.more_mod_tetra.fantasy_devour_tooltip", new Object[]{kill}).withStyle(Style.EMPTY.withColor(7391460)));
            }
         }
      }
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity livingEntity) {
         LivingEntity entity = event.getAttacked();
         ItemStack mainHandItem = livingEntity.getMainHandItem();
         ItemStack offhandItem = livingEntity.getOffhandItem();
         int effectLevel = 0;
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.fantasy_devourEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel += (int)mainEffectLevel;
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float offEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.fantasy_devourEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += (int)offEffectLevel;
            }
         }

         int kill = Math.min(499366777, MMTItemTagHelper.getOrCreateTag(offhandItem).getInt(String.valueOf(Kill)) + MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(Kill)));
         if (effectLevel > 0 && kill > 0) {
            event.addIndependentMulti((float)effectLevel / 100.0F * ((float)kill / 4.993668E8F));
         }
      }
   }
}
