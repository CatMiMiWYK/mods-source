package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

@AutoSpellConfig
public class JetSteamSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "jet_steam");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(10.0)
      .build();

   public JetSteamSpell() {
      this.baseManaCost = 50;
      this.manaCostPerLevel = 0;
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

   public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
      return 5;
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (!entity.isSwimming() && !entity.isFallFlying()) {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.jet_steam.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         return true;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (!playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
         playerMagicData.getPlayerRecasts()
            .addRecast(new RecastInstance(this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), 400, castSource, null), playerMagicData);
      }

      if (entity.isFallFlying()) {
         entity.addEffect(
            new MobEffectInstance(TravelopticsEffects.JET_STEAM, this.getBoostDuration(spellLevel, entity), 0, false, false, false)
         );
      }

      if (entity.isSwimming()) {
         entity.addEffect(
            new MobEffectInstance(TravelopticsEffects.JET_STEAM, this.getBoostDuration(spellLevel, entity) * 2, 0, false, false, false)
         );
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private int getBoostDuration(int spellLevel, LivingEntity caster) {
      return (int)(20.0F + this.getSpellPower(spellLevel, caster) * 20.0F);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.boost_duration"),
         Component.translatable("ui.traveloptics.elytra_boost_duration", new Object[]{Utils.timeFromTicks((float)this.getBoostDuration(spellLevel, caster), 2)}),
         Component.translatable(
            "ui.traveloptics.swimming_boost_duration", new Object[]{Utils.timeFromTicks((float)(this.getBoostDuration(spellLevel, caster) * 2), 2)}
         ),
         Component.translatable("ui.traveloptics.recast", new Object[]{Utils.stringTruncation(5.0, 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public AnimationHolder getCastFinishAnimation() {
      return SpellAnimations.SELF_CAST_ANIMATION;
   }
}
