package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.entity.projectiles.coral_bolt.CoralBoltProjectile;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.ICastDataSerializable;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MultiTargetEntityCastData;
import io.redspace.ironsspellbooks.capabilities.magic.PlayerRecasts;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.capabilities.magic.RecastResult;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class CoralBarrageSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "coral_barrage");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.RARE)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(5)
      .setCooldownSeconds(16.0)
      .build();

   public CoralBarrageSpell() {
      this.manaCostPerLevel = 5;
      this.baseSpellPower = 3;
      this.spellPowerPerLevel = 2;
      this.castTime = 0;
      this.baseManaCost = 80;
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
      return Utils.preCastTargetHelper(level, entity, playerMagicData, this, 64, 0.15F);
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetEntityCastData targetEntityCastData) {
         PlayerRecasts recasts = playerMagicData.getPlayerRecasts();
         if (!recasts.hasRecastForSpell(this.getSpellId())) {
            recasts.addRecast(
               new RecastInstance(
                  this.getSpellId(),
                  spellLevel,
                  this.getRecastCount(spellLevel, entity),
                  80,
                  castSource,
                  new MultiTargetEntityCastData(new LivingEntity[]{targetEntityCastData.getTarget((ServerLevel)level)})
               ),
               playerMagicData
            );
         } else {
            RecastInstance instance = recasts.getRecastInstance(this.getSpellId());
            if (instance != null && instance.getCastData() instanceof MultiTargetEntityCastData targetingData) {
               targetingData.addTarget(targetEntityCastData.getTargetUUID());
            }
         }
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public void onRecastFinished(ServerPlayer serverPlayer, RecastInstance recastInstance, RecastResult recastResult, ICastDataSerializable castDataSerializable) {
      super.onRecastFinished(serverPlayer, recastInstance, recastResult, castDataSerializable);
      Level level = serverPlayer.level();
      Vec3 origin = serverPlayer.getEyePosition().add(serverPlayer.getForward().normalize().scale(0.2F));
      level.playSound(
         null, origin.x, origin.y, origin.z, (SoundEvent)TravelopticsSounds.AQUA_MISSILES_CAST.get(), SoundSource.PLAYERS, 2.0F, 1.4F
      );
      if (castDataSerializable instanceof MultiTargetEntityCastData targetingData) {
         targetingData.getTargets().forEach(uuid -> {
            LivingEntity target = (LivingEntity)((ServerLevel)level).getEntity(uuid);
            if (target != null) {
               int variant = level.random.nextInt(4);
               CoralBoltProjectile coralBolt = new CoralBoltProjectile(level, serverPlayer, variant);
               coralBolt.setPos(origin.subtract(0.0, (double)coralBolt.getBbHeight(), 0.0));
               Vec3 vec = target.getBoundingBox().getCenter().subtract(serverPlayer.getEyePosition()).normalize();
               float inaccuracy = (float)Mth.clampedLerp(0.2F, 1.4F, target.position().distanceToSqr(serverPlayer.position()) / 1024.0);
               coralBolt.shoot(vec.scale(0.75), inaccuracy);
               coralBolt.setDamage(this.getDamage(recastInstance.getSpellLevel(), serverPlayer));
               coralBolt.setHomingTarget(target);
               level.addFreshEntity(coralBolt);
            }
         });
      }
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 1.0F + this.getSpellPower(spellLevel, caster);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.irons_spellbooks.damage", new Object[]{Utils.stringTruncation((double)this.getDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.irons_spellbooks.projectile_count", new Object[]{this.getRecastCount(spellLevel, caster)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public ICastDataSerializable getEmptyCastData() {
      return new MultiTargetEntityCastData(new LivingEntity[0]);
   }
}
