package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.projectiles.flood_slash.FloodSlashProjectile;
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
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class FloodSlashSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "flood_slash");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(12.0)
      .build();

   public FloodSlashSpell() {
      this.manaCostPerLevel = 5;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 0;
      this.baseManaCost = 20;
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

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      FloodSlashProjectile floodSlash = new FloodSlashProjectile(world, entity);
      floodSlash.setPos(entity.getEyePosition());
      floodSlash.shoot(entity.getLookAngle());
      floodSlash.setDamage(this.getDamage(spellLevel, entity));
      floodSlash.setManaGain(this.getDamage(spellLevel, entity) * this.getManaGain(spellLevel));
      world.addFreshEntity(floodSlash);
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         1,
         true,
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.mana_conversion", new Object[]{this.getManaGainPercentage(spellLevel)})
      );
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 10.0F + this.getSpellPower(spellLevel, caster) * 1.2F;
   }

   private float getManaGain(int spellLevel) {
      return 0.5F + (float)spellLevel * 0.1F;
   }

   private String getManaGainPercentage(int spellLevel) {
      return String.format("%.1f%%", this.getManaGain(spellLevel) * 100.0F);
   }

   public AnimationHolder getCastStartAnimation() {
      return SpellAnimations.SLASH_ANIMATION;
   }
}
