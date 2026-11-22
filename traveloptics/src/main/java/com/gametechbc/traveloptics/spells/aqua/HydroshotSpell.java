package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.projectiles.hydroshot.HydroshotProjectile;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

public class HydroshotSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "hydroshot");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.COMMON)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(10)
      .setCooldownSeconds(1.0)
      .build();

   public HydroshotSpell() {
      this.manaCostPerLevel = 2;
      this.baseSpellPower = 12;
      this.spellPowerPerLevel = 1;
      this.castTime = 0;
      this.baseManaCost = 10;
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
      HydroshotProjectile hydroShot = new HydroshotProjectile(world, entity);
      hydroShot.setPos(entity.position().add(0.0, (double)(entity.getEyeHeight() * 0.75F) - hydroShot.getBoundingBox().getYsize() * 0.5, 0.0));
      hydroShot.shoot(entity.getLookAngle());
      hydroShot.setDamage(this.getDamage(spellLevel, entity));
      hydroShot.setSlownessAmplifier(this.getSlowness(spellLevel));
      world.addFreshEntity(hydroShot);
      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      return this.getSpellPower(spellLevel, entity) * 0.5F;
   }

   private int getSlowness(int spellLevel) {
      return spellLevel / 10;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         0,
         true,
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.slowness_amplifier", new Object[]{Utils.stringTruncation((double)this.getSlowness(spellLevel), 2)})
      );
   }
}
