package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.projectiles.overflow.BrinePoolEntity;
import com.gametechbc.traveloptics.entity.projectiles.overflow.FloodPoolEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class OverflowSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "overflow");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.UNCOMMON)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(4)
      .setCooldownSeconds(60.0)
      .build();

   public OverflowSpell() {
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 0;
      this.baseManaCost = 40;
      this.manaCostPerLevel = 30;
      this.castTime = 17;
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

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.AQUA_MISSILES_CAST.get());
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.OVERFLOW_CHARGE;
   }

   public AnimationHolder getCastFinishAnimation() {
      return TravelopticsSpellAnimations.OVERFLOW_CAST;
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      boolean hasRing = TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.SALTED_DEPTHS_RING.get());
      if (hasRing) {
         BrinePoolEntity floodPool = new BrinePoolEntity(level);
         floodPool.setOwner(entity);
         floodPool.setDuration(this.getDuration(spellLevel));
         floodPool.setRadius(this.getRadius(spellLevel));
         floodPool.setCircular();
         floodPool.setMinWetAmplifier(this.getMinWetAmplifier(spellLevel, entity));
         floodPool.setMaxWetAmplifier(this.getMaxWetAmplifier(spellLevel, entity));
         floodPool.setDamage(this.getDamage(spellLevel, entity));
         floodPool.moveTo(entity.position());
         level.addFreshEntity(floodPool);
      } else {
         FloodPoolEntity floodPool = new FloodPoolEntity(level);
         floodPool.setOwner(entity);
         floodPool.setDuration(this.getDuration(spellLevel));
         floodPool.setRadius(this.getRadius(spellLevel));
         floodPool.setCircular();
         floodPool.setMinWetAmplifier(this.getMinWetAmplifier(spellLevel, entity));
         floodPool.setMaxWetAmplifier(this.getMaxWetAmplifier(spellLevel, entity));
         floodPool.moveTo(entity.position());
         level.addFreshEntity(floodPool);
      }

      TOScreenShakeEntity.createScreenShake(level, entity.position(), this.getRadius(spellLevel), 0.02F, 10, 0, 5, true);
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private float getDamage(int spellLevel, LivingEntity entity) {
      float baseSpellPower = this.getSpellPower(spellLevel, entity);
      float lightningPower = (float)entity.getAttributeValue(AttributeRegistry.LIGHTNING_SPELL_POWER);
      float aquaContribution = baseSpellPower * 1.5F;
      float lightningContribution = baseSpellPower * (lightningPower - 1.0F) * 0.75F;
      return 6.0F + aquaContribution + lightningContribution;
   }

   private String getDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseSpellPower = this.getSpellPower(spellLevel, caster);
         float lightningPower = (float)caster.getAttributeValue(AttributeRegistry.LIGHTNING_SPELL_POWER);
         float baseDamage = 6.0F + baseSpellPower * 1.5F;
         float lightningBonus = baseSpellPower * (lightningPower - 1.0F) * 0.75F;
         float finalDamage = baseDamage + lightningBonus;
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return (double)lightningPower > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   public float getRadius(int spellLevel) {
      return 5.0F + (float)spellLevel * 5.0F;
   }

   public int getDuration(int spellLevel) {
      return 200 + spellLevel * 100;
   }

   private int getMinWetAmplifier(int spellLevel, LivingEntity caster) {
      return (int)(1.0F + this.getSpellPower(spellLevel, caster) * 2.25F);
   }

   private int getMaxWetAmplifier(int spellLevel, LivingEntity caster) {
      return (int)(3.0F + this.getSpellPower(spellLevel, caster) * 6.5F);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      boolean hasRing = TOCurioUtils.getWearingCurio(caster, (Item)TravelopticsItems.SALTED_DEPTHS_RING.get());
      return hasRing
         ? TOGeneralUtils.buildAquaSpellInfoRanged(
            this.getMinWetAmplifier(spellLevel, caster),
            this.getMaxWetAmplifier(spellLevel, caster),
            true,
            Component.translatable("ui.traveloptics.damage", new Object[]{this.getDamageText(spellLevel, caster)}),
            Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel), 2)}),
            Component.translatable("ui.traveloptics.duration", new Object[]{Utils.timeFromTicks((float)this.getDuration(spellLevel), 2)})
         )
         : TOGeneralUtils.buildAquaSpellInfoRanged(
            this.getMinWetAmplifier(spellLevel, caster),
            this.getMaxWetAmplifier(spellLevel, caster),
            true,
            Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel), 2)}),
            Component.translatable("ui.traveloptics.duration", new Object[]{Utils.timeFromTicks((float)this.getDuration(spellLevel), 2)})
         );
   }
}
