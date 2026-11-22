package com.gametechbc.traveloptics.spells.ice;

import com.gametechbc.traveloptics.api.particle.CylinderParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.api.utils.SummonCheckHelper;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.entity.summons.SummonedGumWorm;
import com.gametechbc.traveloptics.util.SummonTypes;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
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
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class StickySteedSummonSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "sticky_steed_summon");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.ICE_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(1200.0)
      .build();

   public StickySteedSummonSpell() {
      this.manaCostPerLevel = 200;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 100;
      this.baseManaCost = 500;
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
      return Optional.of((SoundEvent)ACSoundRegistry.GUM_WORM_IDLE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ACSoundRegistry.GUM_WORM_HURT.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (entity instanceof Player player) {
         if (playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
            return true;
         }

         if ((Boolean)SpellsConfig.limitKaijuSummons.get() && SummonCheckHelper.hasActiveSummons(player, 128.0, SummonTypes.getBehemothSummons())) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.summon_behemoth.warning").withStyle(ChatFormatting.RED), true);
            return false;
         }
      }

      return true;
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      CylinderParticleManager.spawnParticles(level, entity, 3, (ParticleOptions)ACParticleRegistry.COLORED_DUST.get(), ParticleDirection.UPWARD, 2.0, 2.0, -1.0);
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
      if (!recasts.hasRecastForSpell(this)) {
         SummonedEntitiesCastData summonedEntitiesCastData = new SummonedEntitiesCastData();
         int summonTime = 12000;
         double offset = 5.0;
         double angle = Math.toRadians((double)(-entity.getYRot()));
         double xOffset = offset * Math.cos(angle);
         double zOffset = offset * Math.sin(angle);
         SummonedGumWorm gumWorm = new SummonedGumWorm(world, entity);
         gumWorm.setPos(entity.getX() + xOffset, entity.getY(), entity.getZ() + zOffset);
         gumWorm.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getGumWormDamage(spellLevel, entity));
         gumWorm.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getGumWormHealth(spellLevel));
         gumWorm.setHealth(gumWorm.getMaxHealth());
         gumWorm.finalizeSpawn((ServerLevel)world, world.getCurrentDifficultyAt(gumWorm.getOnPos()), MobSpawnType.MOB_SUMMONED, null);
         world.addFreshEntity(gumWorm);
         SummonManager.initSummon(entity, gumWorm, summonTime, summonedEntitiesCastData);
         RecastInstance recastInstance = new RecastInstance(
            this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData
         );
         recasts.addRecast(recastInstance, playerMagicData);
         MagicManager.spawnParticles(
            world,
            (ParticleOptions)ACParticleRegistry.CONVERSION_CRUCIBLE_EXPLOSION.get(),
            entity.getX() + xOffset,
            entity.getY() + 2.5,
            entity.getZ() + zOffset,
            18,
            0.4,
            0.8,
            0.4,
            0.03,
            false
         );
         CameraShakeManager.addCameraShake(new CameraShakeData(50, entity.position(), 25.0F));
      }

      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private float getGumWormHealth(int spellLevel) {
      return 30.0F + (float)spellLevel * 30.0F;
   }

   private float getGumWormDamage(int spellLevel, LivingEntity caster) {
      float baseDamage = 12.0F + this.getSpellPower(spellLevel, caster) * 2.0F;
      double summonedDamageMultiplier = 1.0;
      if (caster.getAttributes().hasAttribute(AttributeRegistry.SUMMON_DAMAGE)) {
         summonedDamageMultiplier = caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);
      }

      return (float)((double)baseDamage * summonedDamageMultiplier);
   }

   private String getGumWormDamageText(int spellLevel, LivingEntity caster) {
      if (caster != null) {
         float baseDamage = 12.0F + this.getSpellPower(spellLevel, caster) * 2.0F;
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
         List.of((EntityType<?>)ACEntityRegistry.GUM_WORM.get()),
         false,
         Component.translatable("ui.traveloptics.hp", new Object[]{this.getGumWormHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.damage", new Object[]{this.getGumWormDamageText(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
