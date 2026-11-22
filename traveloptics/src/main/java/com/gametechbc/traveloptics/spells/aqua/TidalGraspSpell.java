package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class TidalGraspSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "tidal_grasp");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.UNCOMMON)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(6)
      .setCooldownSeconds(20.0)
      .build();

   public TidalGraspSpell() {
      this.baseManaCost = 40;
      this.manaCostPerLevel = 40;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 15;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public ResourceLocation getSpellResource() {
      return this.spellId;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.TIDAL_GRASP_PULL.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.TIDAL_GRASP;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.TIDAL_GRASP_SMACK;
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity caster, MagicData playerMagicData) {
      return Utils.preCastTargetHelper(level, caster, playerMagicData, this, 30, 0.2F);
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity caster, @Nullable MagicData playerMagicData) {
      assert playerMagicData != null;

      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetData) {
         Entity targetEntity = targetData.getTarget((ServerLevel)level);
         if (targetEntity != null && targetEntity instanceof LivingEntity livingTarget) {
            livingTarget.addEffect(new MobEffectInstance(TravelopticsEffects.TIDAL_GRASP_HELPER, 5, 0, false, false, false));
         }
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetData) {
         Entity targetEntity = targetData.getTarget((ServerLevel)level);
         if (targetEntity != null && targetEntity instanceof LivingEntity livingTarget) {
            Vec3 casterPos = caster.position();
            Vec3 targetPos = livingTarget.position();
            Vec3 pullVector = casterPos.subtract(targetPos).normalize();
            Vec3 newTargetPos = casterPos.subtract(pullVector.scale(2.0));
            livingTarget.addEffect(new MobEffectInstance(TravelopticsEffects.TIDAL_GRASP_HELPER, 15, 0));
            livingTarget.teleportTo(newTargetPos.x, newTargetPos.y, newTargetPos.z);
         }

         caster.addEffect(new MobEffectInstance(TravelopticsEffects.TIDAL_GRASP, 13, this.getDamage(spellLevel, caster), false, false, false));
      }

      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         2,
         true,
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 1)}),
         Component.translatable("ui.traveloptics.stun_length", new Object[]{Utils.timeFromTicks(60.0F, 1)}),
         Component.translatable("ui.traveloptics.range", new Object[]{Utils.stringTruncation(30.0, 2)})
      );
   }

   private int getDamage(int spellLevel, LivingEntity caster) {
      return (int)(10.0 + (double)this.getSpellPower(spellLevel, caster) * 3.0);
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
