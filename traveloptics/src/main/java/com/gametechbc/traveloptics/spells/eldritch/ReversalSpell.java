package com.gametechbc.traveloptics.spells.eldritch;

import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.init.ModParticle;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ReversalSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "reversal");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(SchoolRegistry.ELDRITCH_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(6.0)
      .build();

   public ReversalSpell() {
      this.manaCostPerLevel = 50;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 0;
      this.baseManaCost = 50;
   }

   public CastType getCastType() {
      return CastType.INSTANT;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.empty();
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.REVERSAL.get());
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.REVERSAL;
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (!TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.NIGHTSTALKERS_BAND.get())
         && !entity.getMainHandItem().is(TravelopticsTags.CAN_CAST_REVERSAL)) {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.reversal.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         return true;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      int amplifier = this.calculateAmplifier(spellLevel, entity);
      entity.addEffect(new MobEffectInstance(TravelopticsEffects.REVERSAL, 8, amplifier, true, false, false));
      entity.addEffect(new MobEffectInstance(TravelopticsEffects.REVERSAL_INVULNERABILITY, 8, 0, false, false, false));
      MagicManager.spawnParticles(
         level,
         (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(),
         entity.getX(),
         entity.getY() + (double)(entity.getBbHeight() * 0.5F),
         entity.getZ(),
         30,
         (double)(entity.getBbWidth() * 0.5F),
         (double)(entity.getBbHeight() * 0.5F),
         (double)(entity.getBbWidth() * 0.5F),
         0.03,
         false
      );
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private int calculateAmplifier(int spellLevel, LivingEntity caster) {
      return Math.round(this.getSpellPower(spellLevel, caster) * 1.75F);
   }

   private float amplifierToMultiplier(int amplifier) {
      return 1.0F + (float)amplifier * 0.1F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      int amplifier = this.calculateAmplifier(spellLevel, caster);
      float damageMultiplier = this.amplifierToMultiplier(amplifier);
      return List.of(
         Component.translatable("ui.traveloptics.reversal_damage_multiplier", new Object[]{String.format("%.1f", damageMultiplier)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
