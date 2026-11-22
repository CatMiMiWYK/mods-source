package com.gametechbc.traveloptics.spells.nature;

import com.gametechbc.traveloptics.entity.extended_projectiles.ExtendedSandstormEntity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import java.util.Optional;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class SwirlSpell extends AbstractSpell {
   private static final ResourceLocation SPELL_ID = ResourceLocation.fromNamespaceAndPath("traveloptics", "swirl");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.COMMON)
      .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
      .setMaxLevel(8)
      .setCooldownSeconds(60.0)
      .build();

   public SwirlSpell() {
      this.manaCostPerLevel = 50;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 50;
      this.baseManaCost = 250;
   }

   public ResourceLocation getSpellResource() {
      return SPELL_ID;
   }

   public DefaultConfig getDefaultConfig() {
      return this.defaultConfig;
   }

   public CastType getCastType() {
      return CastType.LONG;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ModSounds.BLACK_HOLE_OPENING.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.empty();
   }

   public void onCast(Level level, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      super.onCast(level, spellLevel, caster, castSource, playerMagicData);
      Vec3 spawnPosition = caster.position();
      int lifespan = 200;
      ExtendedSandstormEntity sandstormEntity = new ExtendedSandstormEntity(
         level, spawnPosition.x, spawnPosition.y, spawnPosition.z, lifespan, 50.0F, caster
      );
      level.addFreshEntity(sandstormEntity);
   }
}
