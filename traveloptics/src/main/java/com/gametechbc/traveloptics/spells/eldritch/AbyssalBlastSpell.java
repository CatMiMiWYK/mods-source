package com.gametechbc.traveloptics.spells.eldritch;

import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedAbyssBlastEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Entity;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class AbyssalBlastSpell extends AbstractUniqueSpell {
   private static final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "abyssal_blast");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(SchoolRegistry.ELDRITCH_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(20.0)
      .build();

   public AbyssalBlastSpell() {
      this.manaCostPerLevel = 125;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 50;
      this.baseManaCost = 80;
   }

   public boolean requiresLearning() {
      return false;
   }

   public ResourceLocation getSpellResource() {
      return spellId;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.REFINED_ABYSSAL_BLAST_CHARGE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.REFINED_ABYSSAL_BLAST_SHOOT.get());
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      if (!level.isClientSide) {
         this.applyCasterEffects(caster);
         this.spawnAbyssBlastEntity(level, spellLevel, caster);
      }

      CameraShakeManager.addCameraShake(new CameraShakeData(25, caster.position(), 25.0F));
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
   }

   private void spawnAbyssBlastEntity(Level level, int spellLevel, LivingEntity caster) {
      float getDamage = this.getDamage(spellLevel, caster);
      double x = caster.getX();
      double y = caster.getY() + (double)caster.getEyeHeight() - 0.2;
      double z = caster.getZ();
      float pitch = -((float)((double)caster.getXRot() * Math.PI / 180.0));
      float yaw = (float)((double)(caster.getYRot() + 90.0F) * Math.PI / 180.0);
      ExtendedAbyssBlastEntity abyssBlast = new ExtendedAbyssBlastEntity(
         TravelopticsEntities.EXTENDED_ABYSS_BLAST.get(),
         level,
         caster,
         x,
         y,
         z,
         yaw,
         pitch,
         80,
         90.0F,
         getDamage,
         0.0F
      );
      level.addFreshEntity(abyssBlast);
   }

   private void applyCasterEffects(LivingEntity caster) {
      caster.addEffect(new MobEffectInstance(TravelopticsEffects.FROZEN_SIGHT, 100, 1, false, false, false));
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 12.5F + this.getSpellPower(spellLevel, caster) * 7.5F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      float getDamage = this.getDamage(spellLevel, caster);
      return List.of(
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)getDamage, 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
