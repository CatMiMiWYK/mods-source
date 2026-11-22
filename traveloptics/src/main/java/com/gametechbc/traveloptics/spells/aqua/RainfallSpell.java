package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.utils.TOCurioUtils;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.mobs.EnragedDeadKingBoss;
import com.gametechbc.traveloptics.entity.projectiles.AcidRainAoe;
import com.gametechbc.traveloptics.entity.projectiles.RainfallAoe;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.TargetEntityCastData;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import io.redspace.ironsspellbooks.spells.TargetedTargetAreaCastData;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

@AutoSpellConfig
public class RainfallSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "rainfall");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(60.0)
      .build();

   public RainfallSpell() {
      this.manaCostPerLevel = 20;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 40;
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
      return Optional.of((SoundEvent)SoundRegistry.THUNDERSTORM_PREPARE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.AQUA_CAST_2.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      if (!Utils.preCastTargetHelper(level, entity, playerMagicData, this, 32, 0.35F, false)) {
         playerMagicData.setAdditionalCastData(new TargetEntityCastData(entity));
         if (entity instanceof ServerPlayer serverPlayer) {
            serverPlayer.connection
               .send(
                  new ClientboundSetActionBarTextPacket(
                     Component.translatable("ui.irons_spellbooks.spell_target_success_self", new Object[]{this.getDisplayName(serverPlayer)})
                        .withStyle(ChatFormatting.GREEN)
                  )
               );
         }
      }

      float radius = this.getRadius(spellLevel);
      LivingEntity target = ((TargetEntityCastData)playerMagicData.getAdditionalCastData()).getTarget((ServerLevel)level);
      TargetedAreaEntity area = TargetedAreaEntity.createTargetAreaEntity(level, target.position(), radius, Utils.packRGB(this.getTargetingColor()), target);
      playerMagicData.setAdditionalCastData(new TargetedTargetAreaCastData(target, area));
      return true;
   }

   public void onCast(Level world, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetedTargetAreaCastData targetData) {
         LivingEntity targetEntity = targetData.getTarget((ServerLevel)world);
         if (targetEntity != null) {
            if (!TOCurioUtils.getWearingCurio(entity, (Item)TravelopticsItems.BOTTLED_RAINCLOUD.get()) && !(entity instanceof EnragedDeadKingBoss)) {
               RainfallAoe rainfallAoe = new RainfallAoe(world);
               rainfallAoe.setOwner(entity);
               rainfallAoe.setRadius(this.getRadius(spellLevel));
               rainfallAoe.setDuration(this.getDuration());
               rainfallAoe.setWetEffectAmplifier(this.getWetAmplifier(spellLevel, entity));
               rainfallAoe.setCircular();
               rainfallAoe.setPos(targetEntity.position());
               world.addFreshEntity(rainfallAoe);
            } else {
               AcidRainAoe acidRainAoe = new AcidRainAoe(world);
               acidRainAoe.setOwner(entity);
               acidRainAoe.setRadius(this.getRadius(spellLevel));
               acidRainAoe.setDuration(this.getDuration() + 40);
               acidRainAoe.setCorrodedEffectAmplifier(this.getWetAmplifier(spellLevel, entity));
               acidRainAoe.setCircular();
               acidRainAoe.setPos(targetEntity.position());
               world.addFreshEntity(acidRainAoe);
            }

            super.onCast(world, spellLevel, entity, castSource, playerMagicData);
         }
      }
   }

   private float getRadius(int spellLevel) {
      return (float)(2 + spellLevel * 2);
   }

   private int getWetAmplifier(int spellLevel, LivingEntity caster) {
      return (int)(0.0F + this.getSpellPower(spellLevel, caster) * 2.0F);
   }

   private int getDuration() {
      return 100;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return TOGeneralUtils.buildAquaSpellInfo(
         this.getWetAmplifier(spellLevel, caster),
         true,
         Component.translatable("ui.traveloptics.rainfall_main"),
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel), 2)}),
         Component.translatable("ui.traveloptics.rainfall_duration", new Object[]{Utils.timeFromTicks((float)this.getDuration(), 2)})
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
