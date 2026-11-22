package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Titan;
import net.neoforged.neoforge.common.NeoForge;
import com.inolia_zaicek.more_mod_tetra.Util.MMTItemTagHelper;

import com.inolia_zaicek.more_mod_tetra.MoreModTetra;
import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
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
public class PyricCorpus {
   public static ResourceLocation CoreFlamesNbt = MoreModTetra.getResource("pyric_corpus_coreflames");
   private static final ResourceLocation Number = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "pyric_corpus_coreflames_number");
   private static final ResourceLocation Kill = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "pyric_corpus_coreflames_kill_number");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.pyricCorpusEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.pyric_corpus.name",
         0.0,
         1.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.pyric_corpus.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void entityKilled(LivingDeathEvent event) {
      if (event.getSource().getDirectEntity() instanceof LivingEntity player) {
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         if (mainHandItem.getItem() instanceof IModularItem item) {
            float mainEffectLevel = (float)item.getEffectLevel(mainHandItem, EffectGuiStats.pyricCorpusEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(mainHandItem).getString(String.valueOf(CoreFlamesNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItem);
               int coreFlames = MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(Number));
               int kill = MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(Kill));
               if (coreFlames < 33550336) {
                  if (kill < 11) {
                     persistentData.putInt(String.valueOf(Kill), kill + 1);
                  } else {
                     persistentData.putInt(String.valueOf(Kill), 0);
                     persistentData.putInt(String.valueOf(Number), coreFlames + 1);
                  }
               }
            }
         }

         if (offhandItem.getItem() instanceof IModularItem itemx) {
            float mainEffectLevel = (float)itemx.getEffectLevel(offhandItem, EffectGuiStats.pyricCorpusEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(offhandItem).getString(String.valueOf(CoreFlamesNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(offhandItem);
               int coreFlames = MMTItemTagHelper.getOrCreateTag(offhandItem).getInt(String.valueOf(Number));
               int kill = MMTItemTagHelper.getOrCreateTag(offhandItem).getInt(String.valueOf(Kill));
               if (coreFlames < 33550336) {
                  if (kill < 11) {
                     persistentData.putInt(String.valueOf(Kill), kill + 1);
                  } else {
                     persistentData.putInt(String.valueOf(Kill), 0);
                     persistentData.putInt(String.valueOf(Number), coreFlames + 1);
                  }
               }
            }
         }
      } else if (event.getSource().getEntity() instanceof LivingEntity player) {
         ItemStack mainHandItemx = player.getMainHandItem();
         ItemStack offhandItemx = player.getOffhandItem();
         if (mainHandItemx.getItem() instanceof IModularItem itemxx) {
            float mainEffectLevel = (float)itemxx.getEffectLevel(mainHandItemx, EffectGuiStats.pyricCorpusEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(mainHandItemx).getString(String.valueOf(CoreFlamesNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(mainHandItemx);
               int coreFlames = MMTItemTagHelper.getOrCreateTag(mainHandItemx).getInt(String.valueOf(Number));
               int kill = MMTItemTagHelper.getOrCreateTag(mainHandItemx).getInt(String.valueOf(Kill));
               if (coreFlames < 33550336) {
                  if (kill < 11) {
                     persistentData.putInt(String.valueOf(Kill), kill + 1);
                  } else {
                     persistentData.putInt(String.valueOf(Kill), 0);
                     persistentData.putInt(String.valueOf(Number), coreFlames + 1);
                  }
               }
            }
         }

         if (offhandItemx.getItem() instanceof IModularItem itemxxx) {
            float mainEffectLevel = (float)itemxxx.getEffectLevel(offhandItemx, EffectGuiStats.pyricCorpusEffect);
            if (mainEffectLevel > 0.0F) {
               String persistentNBT = MMTItemTagHelper.getOrCreateTag(offhandItemx).getString(String.valueOf(CoreFlamesNbt));
               CompoundTag persistentData = MMTItemTagHelper.getOrCreateTag(offhandItemx);
               int coreFlames = MMTItemTagHelper.getOrCreateTag(offhandItemx).getInt(String.valueOf(Number));
               int kill = MMTItemTagHelper.getOrCreateTag(offhandItemx).getInt(String.valueOf(Kill));
               if (coreFlames < 33550336) {
                  if (kill < 11) {
                     persistentData.putInt(String.valueOf(Kill), kill + 1);
                  } else {
                     persistentData.putInt(String.valueOf(Kill), 0);
                     persistentData.putInt(String.valueOf(Number), coreFlames + 1);
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void tooltip(ItemTooltipEvent event) {
      ItemStack itemStack = event.getItemStack();
      if (itemStack.getItem() instanceof IModularItem item) {
         float mainEffectLevel = (float)item.getEffectLevel(itemStack, EffectGuiStats.pyricCorpusEffect);
         if (mainEffectLevel > 0.0F) {
            int coreFlames = MMTItemTagHelper.getOrCreateTag(itemStack).getInt(String.valueOf(Number));
            int kill = MMTItemTagHelper.getOrCreateTag(itemStack).getInt(String.valueOf(Kill));
            if (kill > 0) {
               event.getToolTip()
                  .add(Component.translatable("tooltip.more_mod_tetra.kills_tooltip", new Object[]{kill}).withStyle(Style.EMPTY.withColor(7262430)));
            }

            if (coreFlames > 0) {
               event.getToolTip()
                  .add(Component.translatable("tooltip.more_mod_tetra.coreflames_tooltip", new Object[]{coreFlames}).withStyle(Style.EMPTY.withColor(16773120)));
            }
         }
      }
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity player) {
         LivingEntity entity = event.getAttacked();
         ItemStack mainHandItem = player.getMainHandItem();
         ItemStack offhandItem = player.getOffhandItem();
         int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(player, EffectGuiStats.pyricCorpusEffect);
         int coreFlames = Math.min(
            33550336, MMTItemTagHelper.getOrCreateTag(offhandItem).getInt(String.valueOf(Number)) + MMTItemTagHelper.getOrCreateTag(mainHandItem).getInt(String.valueOf(Number))
         );
         if (effectLevel > 0 && coreFlames > 0) {
            float finish = (float)effectLevel / 100.0F * ((float)coreFlames / 3.3550336E7F);
            event.addNormalMulti(finish);
         }
      }
   }
}
