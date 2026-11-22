package com.inolia_zaicek.more_mod_tetra.Effect;
import net.minecraft.core.Holder;

import com.inolia_zaicek.more_mod_tetra.Event.Post.EffectLevelEvent;
import com.inolia_zaicek.more_mod_tetra.Register.MMTEffectsRegister;
import com.inolia_zaicek.more_mod_tetra.Util.MMTDamageSourceHelper;
import com.inolia_zaicek.more_mod_tetra.Util.MMTEffectHelper;
import java.util.Map;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetra.blocks.workbench.gui.WorkbenchStatsGui;
import se.mickelus.tetra.gui.stats.bar.GuiStatBar;
import se.mickelus.tetra.gui.stats.getter.IStatFormat;
import se.mickelus.tetra.gui.stats.getter.IStatGetter;
import se.mickelus.tetra.gui.stats.getter.LabelGetterBasic;
import se.mickelus.tetra.gui.stats.getter.StatFormat;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectEfficiency;
import se.mickelus.tetra.gui.stats.getter.StatGetterEffectLevel;
import se.mickelus.tetra.gui.stats.getter.TooltipGetterMultiValue;
import se.mickelus.tetra.items.modular.impl.holo.gui.craft.HoloStatsGui;

public class Duel {
   @OnlyIn(Dist.CLIENT)
   public static void init() {
      StatGetterEffectLevel statGetter00000023 = new StatGetterEffectLevel(EffectGuiStats.duelEffect, 1.0);
      StatGetterEffectEfficiency statGetter00000024 = new StatGetterEffectEfficiency(EffectGuiStats.duelEffect, 1.0);
      IStatGetter[] statGetters00000033 = new IStatGetter[]{statGetter00000023, statGetter00000024};
      IStatFormat[] statFormats00000033 = new IStatFormat[]{StatFormat.noDecimal, StatFormat.noDecimal};
      GuiStatBar statBar00000033 = new GuiStatBar(
         0,
         0,
         59,
         "more_mod_tetra.effect.duel.name",
         0.0,
         50.0,
         false,
         false,
         false,
         statGetter00000023,
         LabelGetterBasic.integerLabel,
         new TooltipGetterMultiValue("more_mod_tetra.effect.duel.tooltip", statGetters00000033, statFormats00000033)
      );
      WorkbenchStatsGui.addBar(statBar00000033);
      HoloStatsGui.addBar(statBar00000033);
   }

   @SubscribeEvent
   public static void hurt(EffectLevelEvent event) {
      DamageSource damageSource = event.hurtEvent.getSource();
      Entity attacker = event.hurtEvent.getSource().getEntity();
      LivingEntity attacked = event.getAttacked();
      if (attacked != null && attacker != null) {
         if (attacker instanceof LivingEntity livingEntity) {
            int effectLevel = MMTEffectHelper.getInstance().getMainOffHandMaxEffectLevel(livingEntity, EffectGuiStats.duelEffect);
            if (effectLevel > 0 && MMTDamageSourceHelper.isMeleeAttack(event.hurtEvent.getSource())) {
               Map<Holder<MobEffect>, MobEffectInstance> map = attacked.getActiveEffectsMap();
               if (attacked.hasEffect(MMTEffectsRegister.NeutralReverDuel)) {
                  int buffLevel = attacked.getEffect(MMTEffectsRegister.NeutralReverDuel).getAmplifier();
                  map.put(
                     MMTEffectsRegister.NeutralReverDuel,
                     new MobEffectInstance(MMTEffectsRegister.NeutralReverDuel, 200, Math.min(4, buffLevel + 1))
                  );
               } else {
                  map.put(
                     MMTEffectsRegister.NeutralReverDuel, new MobEffectInstance(MMTEffectsRegister.NeutralReverDuel, 200, 0)
                  );
               }

               if (livingEntity.hasEffect(MMTEffectsRegister.BeneficialReverDuel)) {
                  int buffLevel = livingEntity.getEffect(MMTEffectsRegister.BeneficialReverDuel).getAmplifier();
                  livingEntity.addEffect(new MobEffectInstance(MMTEffectsRegister.BeneficialReverDuel, 200, Math.min(4, buffLevel + 1)));
               } else {
                  livingEntity.addEffect(new MobEffectInstance(MMTEffectsRegister.BeneficialReverDuel, 200, 0));
               }

               if (attacked.hasEffect(MMTEffectsRegister.NeutralReverDuel)
                  && livingEntity.hasEffect(MMTEffectsRegister.BeneficialReverDuel)) {
                  int BeLevel = livingEntity.getEffect(MMTEffectsRegister.BeneficialReverDuel).getAmplifier();
                  int NeLevel = attacked.getEffect(MMTEffectsRegister.NeutralReverDuel).getAmplifier();
                  event.addNormalMulti((float)((BeLevel + NeLevel) * effectLevel) / 100.0F);
               }
            }
         }

         if (event.hurtEvent.getSource().getEntity() instanceof LivingEntity) {
            LivingEntity mob = event.hurtEvent.getSource().getEntity().getControllingPassenger();
            float effectEfficiency = MMTEffectHelper.getInstance().getMainOffHandMaxEffectEfficiency(attacked, EffectGuiStats.duelEffect);
            if (effectEfficiency > 0.0F && mob != null) {
               if ((
                     !mob.hasEffect(MMTEffectsRegister.NeutralReverDuel)
                        || !mob.hasEffect(MMTEffectsRegister.BeneficialReverDuel)
                  )
                  && (
                     event.getAttacked().hasEffect(MMTEffectsRegister.NeutralReverDuel)
                        || event.getAttacked().hasEffect(MMTEffectsRegister.BeneficialReverDuel)
                  )) {
                  event.addNormalMulti(0.75F);
               }

               if (mob.hasEffect(MMTEffectsRegister.NeutralReverDuel)
                  && attacked.hasEffect(MMTEffectsRegister.BeneficialReverDuel)) {
                  int BeLevel = mob.getEffect(MMTEffectsRegister.NeutralReverDuel).getAmplifier();
                  int NeLevel = attacked.getEffect(MMTEffectsRegister.BeneficialReverDuel).getAmplifier();
                  event.addIndependentMulti(1.0F - (float)(BeLevel + NeLevel) * effectEfficiency / 100.0F);
               }
            }
         }
      }
   }
}
