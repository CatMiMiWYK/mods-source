package com.inolia_zaicek.more_mod_tetra.Effect.MMT.Curios;
import net.neoforged.neoforge.common.NeoForge;
import net.minecraft.resources.ResourceLocation;

import com.inolia_zaicek.more_mod_tetra.Effect.EffectGuiStats;
import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Util.MMTCuriosHelper;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterInteger;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class CuriosArmorPenetration {
   private static final ResourceLocation uuid = ResourceLocation.fromNamespaceAndPath("more_mod_tetra", "cfb465fc-9bf4-2283-e255-88864219de97");

   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter = new StatGetterEffectLevel(EffectGuiStats.curiosArmorPenetrationEffect, 1.0);
      GuiStatBar statBar = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.curios_armor_penetration.name",
         0.0,
         10.0,
         false,
         false,
         false,
         statGetter,
         LabelGetterBasic.integerLabel,
         new TooltipGetterInteger("more_mod_tetra.effect.curios_armor_penetration.tooltip", statGetter)
      );
      WorkbenchStatsGui.addBar(statBar);
      HoloStatsGui.addBar(statBar);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      if (ModList.get().isLoaded("curios") && event.getAttacked() != null) {
         LivingEntity player = event.getAttacked();
         float effectLevel = (float)MMTCuriosHelper.getInstance().getCuriosEffectLevel(player, EffectGuiStats.curiosArmorPenetrationEffect);
         if (effectLevel > 0.0F) {
            Optional.of(event.getAttacked())
               .<AttributeMap>map(LivingEntity::getAttributes)
               .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
               .map(manager -> manager.getInstance(Attributes.ARMOR))
               .filter(instance -> instance.getModifier(uuid) == null)
               .ifPresent(
                  instance -> instance.addTransientModifier(
                        new AttributeModifier(uuid, (double)(effectLevel * -1.0F), Operation.ADD_VALUE)
                     )
               );
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDamage(LivingDamageEvent.Pre event) {
      Optional.of(event.getEntity())
         .<AttributeMap>map(LivingEntity::getAttributes)
         .filter(manager -> manager.hasAttribute(Attributes.ARMOR))
         .map(manager -> manager.getInstance(Attributes.ARMOR))
         .ifPresent(instance -> instance.removeModifier(uuid));
   }
}
