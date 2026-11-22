package com.gametechbc.traveloptics.spells.ice;

import com.gametechbc.traveloptics.api.particle.CylinderParticleManager;
import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.summons.SummonedDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedEliteDraugr;
import com.gametechbc.traveloptics.entity.summons.SummonedRoyalDraugr;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.init.ModParticle;
import com.github.L_Ender.cataclysm.init.ModSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ICastDataSerializable;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.CameraShakeData;
import io.redspace.ironsspellbooks.api.util.CameraShakeManager;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.PlayerRecasts;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.RecastResult;
import io.redspace.ironsspellbooks.capabilities.magic.SummonManager;
import io.redspace.ironsspellbooks.capabilities.magic.SummonedEntitiesCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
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
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class CursedRevenantsSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "cursed_revenants");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.COMMON)
      .setSchoolResource(SchoolRegistry.ICE_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(150.0)
      .build();

   public CursedRevenantsSpell() {
      this.manaCostPerLevel = 30;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 45;
      this.baseManaCost = 40;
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
      return Optional.of((SoundEvent)ModSounds.DRAUGR_IDLE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.DRAUGR_HURT.get());
   }

   public void onServerCastTick(Level level, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      CylinderParticleManager.spawnParticles(level, entity, 3, (ParticleOptions)ModParticle.CURSED_FLAME.get(), ParticleDirection.UPWARD, 2.0, 2.0, -1.0);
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
         int draugrCount = this.getDraugrCount(spellLevel);
         double radius = 3.5;
         double angleIncrement = (Math.PI * 2) / (double)draugrCount;

         for (int i = 0; i < draugrCount; i++) {
            double angle = (double)i * angleIncrement;
            double xOffset = radius * Math.cos(angle);
            double zOffset = radius * Math.sin(angle);
            int randomDraugrType = (int)(Math.random() * 3.0);
            switch (randomDraugrType) {
               case 0:
                  SummonedDraugr draugr = new SummonedDraugr(world, entity);
                  draugr.setPos(entity.getX() + xOffset, entity.getY(), entity.getZ() + zOffset);
                  draugr.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)this.getDraugrDamage(spellLevel, entity));
                  draugr.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)this.getDraugrHealth(spellLevel));
                  draugr.setHealth(draugr.getMaxHealth());
                  draugr.finalizeSpawn((ServerLevel)world, world.getCurrentDifficultyAt(draugr.getOnPos()), MobSpawnType.MOB_SUMMONED, null);
                  world.addFreshEntity(draugr);
                  SummonManager.initSummon(entity, draugr, summonTime, summonedEntitiesCastData);
                  MagicManager.spawnParticles(
                     world,
                     (ParticleOptions)ModParticle.CURSED_FLAME.get(),
                     entity.getX() + xOffset,
                     entity.getY(),
                     entity.getZ() + zOffset,
                     20,
                     0.0,
                     0.0,
                     0.0,
                     0.03,
                     false
                  );
                  break;
               case 1:
                  SummonedEliteDraugr eliteDraugr = new SummonedEliteDraugr(world, entity);
                  eliteDraugr.setPos(entity.getX() + xOffset, entity.getY(), entity.getZ() + zOffset);
                  eliteDraugr.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)(this.getDraugrDamage(spellLevel, entity) + 1.0F));
                  eliteDraugr.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)(this.getDraugrHealth(spellLevel) + 4.0F));
                  eliteDraugr.setHealth(eliteDraugr.getMaxHealth());
                  eliteDraugr.finalizeSpawn((ServerLevel)world, world.getCurrentDifficultyAt(eliteDraugr.getOnPos()), MobSpawnType.MOB_SUMMONED, null);
                  world.addFreshEntity(eliteDraugr);
                  SummonManager.initSummon(entity, eliteDraugr, summonTime, summonedEntitiesCastData);
                  MagicManager.spawnParticles(
                     world,
                     (ParticleOptions)ModParticle.CURSED_FLAME.get(),
                     entity.getX() + xOffset,
                     entity.getY(),
                     entity.getZ() + zOffset,
                     20,
                     0.0,
                     0.0,
                     0.0,
                     0.03,
                     false
                  );
                  break;
               case 2:
                  SummonedRoyalDraugr royalDraugr = new SummonedRoyalDraugr(world, entity);
                  royalDraugr.setPos(entity.getX() + xOffset, entity.getY(), entity.getZ() + zOffset);
                  royalDraugr.getAttributes().getInstance(Attributes.ATTACK_DAMAGE).setBaseValue((double)(this.getDraugrDamage(spellLevel, entity) + 1.0F));
                  royalDraugr.getAttributes().getInstance(Attributes.MAX_HEALTH).setBaseValue((double)(this.getDraugrHealth(spellLevel) + 2.0F));
                  royalDraugr.setHealth(royalDraugr.getMaxHealth());
                  royalDraugr.finalizeSpawn((ServerLevel)world, world.getCurrentDifficultyAt(royalDraugr.getOnPos()), MobSpawnType.MOB_SUMMONED, null);
                  world.addFreshEntity(royalDraugr);
                  SummonManager.initSummon(entity, royalDraugr, summonTime, summonedEntitiesCastData);
                  MagicManager.spawnParticles(
                     world,
                     (ParticleOptions)ModParticle.CURSED_FLAME.get(),
                     entity.getX() + xOffset,
                     entity.getY(),
                     entity.getZ() + zOffset,
                     20,
                     0.0,
                     0.0,
                     0.0,
                     0.03,
                     false
                  );
                  break;
               default:
                  throw new IllegalStateException("Unexpected value: " + randomDraugrType);
            }
         }

         RecastInstance recastInstance = new RecastInstance(
            this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), summonTime, castSource, summonedEntitiesCastData
         );
         recasts.addRecast(recastInstance, playerMagicData);
         CameraShakeManager.addCameraShake(new CameraShakeData(entity.level(), 30, entity.position(), 25.0F));
      }

      super.onCast(world, spellLevel, entity, castSource, playerMagicData);
   }

   private int getDraugrCount(int spellLevel) {
      return spellLevel;
   }

   private float getDraugrHealth(int spellLevel) {
      return 3.0F + (float)spellLevel * 5.0F;
   }

   private float getDraugrDamage(int spellLevel, LivingEntity caster) {
      return this.getSpellPower(spellLevel, caster) * 0.8F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildSummonInfo(
         List.of((EntityType<?>)ModEntities.DRAUGR.get(), (EntityType<?>)ModEntities.ROYAL_DRAUGR.get(), (EntityType<?>)ModEntities.ELITE_DRAUGR.get()),
         true,
         this.getDraugrCount(spellLevel),
         Component.translatable("ui.traveloptics.hp", new Object[]{this.getDraugrHealth(spellLevel)}),
         Component.translatable("ui.traveloptics.damage", new Object[]{this.getDraugrDamage(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
