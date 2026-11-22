package com.gametechbc.traveloptics.spells.eldritch;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.network.SpectralBlinkActivationPacket;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class SpectralBlinkSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "spectral_blink");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.ELDRITCH_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(12.0)
      .build();

   public SpectralBlinkSpell() {
      this.baseManaCost = 20;
      this.manaCostPerLevel = 20;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 0;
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

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      int effectLevel = this.getEffectLevel(spellLevel, caster);
      return List.of(Component.translatable("ui.traveloptics.range", new Object[]{effectLevel}), Component.literal("§9T.O Magic 'n Extras"));
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      int duration = 65;
      int effectLevel = this.getEffectLevel(spellLevel, entity);
      entity.addEffect(new MobEffectInstance(TravelopticsEffects.SPECTRAL_BLINK, duration, effectLevel - 1, false, false, true));
      if (entity instanceof ServerPlayer serverPlayer) {
         TravelopticsMessages.sendToPlayer(new SpectralBlinkActivationPacket(), serverPlayer);
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public int getEffectLevel(int spellLevel, LivingEntity caster) {
      return (int)(17.5 + (double)(this.getSpellPower(spellLevel, caster) * 17.5F));
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.SPECTRAL_BLINK;
   }
}
