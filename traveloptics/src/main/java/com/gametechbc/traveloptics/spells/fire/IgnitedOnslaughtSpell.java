package com.gametechbc.traveloptics.spells.fire;

import com.gametechbc.traveloptics.api.particle.CylinderParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.SummonCheckHelper;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedBerserker;
import com.gametechbc.traveloptics.entity.summons.SummonedIgnitedRevenant;
import com.gametechbc.traveloptics.util.SummonTypes;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ICastDataSerializable;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.PlayerRecasts;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.RecastResult;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonedEntitiesCastData;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class IgnitedOnslaughtSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "ignited_onslaught");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(360.0)
      .build();

   public IgnitedOnslaughtSpell() {
      this.manaCostPerLevel = 75;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 60;
      this.baseManaCost = 50;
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
      return Optional.of((SoundEvent)ModSounds.REVENANT_IDLE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.REVENANT_HURT.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (entity instanceof Player player) {
         if (playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
            return true;
         }

         if ((Boolean)SpellsConfig.limitMinibossSummons.get() && SummonCheckHelper.hasActiveSummons(player, 128.0, SummonTypes.getEliteSummons())) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.summon_elite.warning").withStyle(ChatFormatting.RED), true);
            return false;
         }
      }

      return true;
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      CylinderParticleManager.spawnParticles(level, entity, 2, ParticleHelper.FIRE, ParticleDirection.UPWARD, 2.0, 2.0, -1.0);
      CylinderParticleManager.spawnParticles(level, entity, 7, ParticleTypes.SMOKE, ParticleDirection.UPWARD, 2.0, 2.0, -1.0);
      super.onServerCastTick(level, spellLevel, entity, playerMagicData);
   }

   public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
      return 2;
   }

   public void onRecastFinished(ServerPlayer serverPlayer, RecastInstance recastInstance, RecastResult recastResult, ICastDataSerializable castDataSerializable) {
      if (SummonManager.recastFinishedHelper(serverPlayer, recastInstance, recastResult, castDataSerializable)) {
         super.onRecastFinished(serverPlayer, recastInstance, recastResult, castDataSerializable);
      }
   }

   public ICastDataSerializable getEmptyCastData() {
      return new SummonedEntitiesCastData();
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      PlayerRecasts recasts = playerMagicData.getPlayerRecasts();
      if (!recasts.hasRecastForSpell(this.getSpellId())) {
         SummonedEntitiesCastData summonedEntitiesCastData = new SummonedEntitiesCastData();
         int summonTime = 12000;
         double radius = 4.5;
         double leftAngle = Math.PI / 2;
         double rightAngle = -Math.PI / 2;
         double berserkerXOffset = radius * Math.cos(leftAngle);
         double berserkerZOffset = radius * Math.sin(leftAngle);
         SummonedIgnitedBerserker ignitedBerserker = new SummonedIgnitedBerserker(world, entity);
         ignitedBerserker.setPos(entity.getX() + berserkerXOffset, entity.getY(), entity.getZ() + berserkerZOffset);
         ignitedBerserker.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getBerserkerDamage(spellLevel, entity));
         ignitedBerserker.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getBerserkerHealth(spellLevel));
         ignitedBerserker.setHealth(ignitedBerserker.getMaxHealth());
         world.addFreshEntity(ignitedBerserker);
         SummonManager.initSummon(entity, ignitedBerserker, summonTime, summonedEntitiesCastData);
         MagicManager.spawnParticles(
            world,
            ParticleHelper.FIRE,
            entity.getX() + berserkerXOffset,
            entity.getY() + 2.0,
            entity.getZ() + berserkerZOffset,
            20,
            0.0,
            0.0,
            0.0,
            0.03,
            false
         );
         MagicManager.spawnParticles(
            world,
            ParticleTypes.SMOKE,
            entity.getX() + berserkerXOffset,
            entity.getY() + 2.0,
            entity.getZ() + berserkerZOffset,
            45,
            0.0,
            0.0,
            0.0,
            0.03,
            false
         );
         double revenantXOffset = radius * Math.cos(rightAngle);
         double revenantZOffset = radius * Math.sin(rightAngle);
         SummonedIgnitedRevenant ignitedRevenant = new SummonedIgnitedRevenant(world, entity);
         ignitedRevenant.setPos(entity.getX() + revenantXOffset, entity.getY(), entity.getZ() + revenantZOffset);
         ignitedRevenant.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getRevenantDamage(spellLevel, entity));
         ignitedRevenant.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getRevenantHealth(spellLevel));
         ignitedRevenant.setHealth(ignitedRevenant.getMaxHealth());
         world.addFreshEntity(ignitedRevenant);
         SummonManager.initSummon(entity, ignitedRevenant, summonTime, summonedEntitiesCastData);
         MagicManager.spawnParticles(
            world,
            ParticleHelper.FIRE,
            entity.getX() + revenantXOffset,
            entity.getY() + 2.0,
            entity.getZ() + revenantZOffset,
            20,
            0.0,
            0.0,
            0.0,
            0.03,
            false
         );
         MagicManager.spawnParticles(
            world,
            ParticleTypes.SMOKE,
            entity.getX() + revenantXOffset,
            entity.getY() + 2.0,
            entity.getZ() + revenantZOffset,
            45,
            0.0,
            0.0,
            0.0,
            0.03,
            false
         );
         RecastInstance recastInstance = new RecastInstance(
            this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData
         );
         recasts.addRecast(recastInstance, playerMagicData);
         CameraShakeManager.addCameraShake(new CameraShakeData(entity.level(), 30, entity.position(), 25.0F));
      }

      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private float getBerserkerHealth(int spellLevel) {
      return 25.0F + (float)spellLevel * 8.0F;
   }

   private float getBerserkerDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = 2.0F + this.getSpellPower(spellLevel, caster) * 1.2F;
      double summonedDamageMultiplier = 1.0;
      if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
         summonedDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
      }

      return (float)((double)baseDamage * summonedDamageMultiplier);
   }

   private String getBerserkerDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = 2.0F + this.getSpellPower(spellLevel, caster) * 1.2F;
         double summonedDamageMultiplier = caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)
            ? caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * summonedDamageMultiplier);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return summonedDamageMultiplier > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   private float getRevenantHealth(int spellLevel) {
      return 30.0F + (float)spellLevel * 10.0F;
   }

   private float getRevenantDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = 2.0F + this.getSpellPower(spellLevel, caster);
      double summonedDamageMultiplier = 1.0;
      if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
         summonedDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
      }

      return (float)((double)baseDamage * summonedDamageMultiplier);
   }

   private String getRevenantDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = 2.0F + this.getSpellPower(spellLevel, caster);
         double summonedDamageMultiplier = caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)
            ? caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE)
            : 1.0;
         float finalDamage = (float)((double)baseDamage * summonedDamageMultiplier);
         String baseDamageText = Utils.stringTruncation((double)baseDamage, 1);
         String finalDamageText = Utils.stringTruncation((double)finalDamage, 1);
         return summonedDamageMultiplier > 1.0 ? String.format("%s -> %s", baseDamageText, finalDamageText) : baseDamageText;
      } else {
         return this.getSpellPower(spellLevel, caster) + "";
      }
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildSummonInfo(
         List.of((EntityType<?>)ModEntities.IGNITED_BERSERKER.get(), (EntityType<?>)ModEntities.IGNITED_REVENANT.get()),
         false,
         2,
         Component.translatable("ui.traveloptics.berserker_hp", new Object[]{this.getBerserkerHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.berserker_damage", new Object[]{this.getBerserkerDamageText(spellLevel, caster)}),
         Component.translatable("ui.traveloptics.revenant_hp", new Object[]{this.getRevenantHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.revenant_damage", new Object[]{this.getRevenantDamageText(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
