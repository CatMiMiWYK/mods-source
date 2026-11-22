package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.inolia_zaicek.more_mod_tetra.MoreModTetra;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.IModularItem;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class ToEvernightsStars {
   public static ResourceLocation ToEvernightsStarsNbt = MoreModTetra.getResource("to_evernights_stars");
   private static final ResourceLocation HP = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "to_evernights_stars_health");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.toEvernightsStarsEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.to_evernights_stars.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.to_evernights_stars.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity mob = event.getAttacked();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offHandItem = player.getOffhandItem();
         float effectLevel = 0.0F;
         if (mainHandItem.getItem() instanceof IModularItem item && item.getEffectLevel(mainHandItem, EffectGuiStats.toEvernightsStarsEffect) > 0) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.toEvernightsStarsEffect);
            if (mainEffectLevel > 0.0F) {
               effectLevel += mainEffectLevel;
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItem);
               float healthNbt = (float)MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(HP));
               if (effectLevel > 0.0F) {
                  float hp = player.getHealth();
                  float finish = 0.0F + effectLevel / 100.0F;
                  if (healthNbt == 0.0F) {
                     persistentData.putInt(String.valueOf(HP), (int)hp);
                  } else if (healthNbt != hp && !(healthNbt <= hp)) {
                     player.heal((healthNbt - hp) * effectLevel / 100.0F);
                     event.addNormalMulti(finish);
                  } else {
                     event.addNormalMulti(finish / 2.0F);
                  }

                  persistentData.putInt(String.valueOf(HP), (int)hp);
                  return;
               }
            }

            return;
         }

         if (offHandItem.getItem() instanceof IModularItem item && item.getEffectLevel(offHandItem, EffectGuiStats.toEvernightsStarsEffect) > 0) {
            float offEffectLevel = (float)item.getEffectLevel(offHandItem, EffectGuiStats.toEvernightsStarsEffect);
            if (offEffectLevel > 0.0F) {
               effectLevel += offEffectLevel;
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(offHandItem);
               float healthNbt = (float)MMTItemTagHelper.getOrCreateTag(offHandItem).getInt(String.valueOf(HP));
               if (effectLevel > 0.0F) {
                  float hp = player.getHealth();
                  float finish = 0.0F + effectLevel / 100.0F;
                  if (healthNbt == 0.0F) {
                     persistentData.putInt(String.valueOf(HP), (int)hp);
                  } else if (healthNbt != hp && !(healthNbt <= hp)) {
                     player.heal((healthNbt - hp) * effectLevel / 100.0F);
                     event.addNormalMulti(finish);
                  } else {
                     event.addNormalMulti(finish / 2.0F);
                  }

                  persistentData.putInt(String.valueOf(HP), (int)hp);
               }
            }
         }
      }
   }
}
