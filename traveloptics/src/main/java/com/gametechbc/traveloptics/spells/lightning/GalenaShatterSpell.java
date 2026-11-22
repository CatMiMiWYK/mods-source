package com.gametechbc.traveloptics.spells.lightning;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.data_manager.GalenaChargeManager;
import com.gametechbc.traveloptics.entity.misc.galena_mark.GalenaMarkEntity;
import com.gametechbc.traveloptics.entity.misc.stack_entity.StackEntity;
import com.gametechbc.traveloptics.entity.projectiles.GalenaTremorAoe;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerItem;
import com.gametechbc.traveloptics.particle.reverse_blastwave.ReverseBlastwaveParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.CircleLightningParticleOptions;
import com.github.L_Ender.cataclysm.client.particle.Options.LightningParticleOptions;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public class GalenaShatterSpell extends AbstractWeaponSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "galena_shatter");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.LIGHTNING_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(20.0)
      .build();

   public GalenaShatterSpell() {
      this.manaCostPerLevel = 0;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 16;
      this.baseManaCost = 200;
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
      return Optional.of((SoundEvent)ACSoundRegistry.MAGNETRON_ASSEMBLE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ACSoundRegistry.BOUNDROID_SLAM.get());
   }

   public boolean canBeInterrupted(Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public AnimationHolder getCastStartAnimation() {
      return SpellAnimations.OVERHEAD_MELEE_SWING_ANIMATION;
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.pass();
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.GALENIC_POLARIZER.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_ONE.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_TWO.get(),
         (Item)TravelopticsItems.GALENIC_POLARIZER_LEVEL_THREE.get()
      );
      if (allowedWeapons.contains(entity.getMainHandItem().getItem())) {
         return true;
      } else {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.magnet.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      }
   }

   public void onServerCastTick(Level world, int spellLevel, LivingEntity entity, @Nullable MagicData playerMagicData) {
      if (playerMagicData != null) {
         int castTime = this.castTime - playerMagicData.getCastDurationRemaining();
         Vec3 casterPos = entity.position();
         double radius = this.getRadius(entity.getMainHandItem(), entity);
         if (castTime == 1) {
            world.playSound(null, entity.blockPosition(), (SoundEvent)ModSounds.HARBINGER_PREPARE.get(), entity.getSoundSource(), 1.0F, 0.8F);
         } else if (castTime == 6) {
            this.spawnReverseBlastwaveParticles(world, casterPos, true, radius);
         } else if (castTime == 12) {
            this.spawnReverseBlastwaveParticles(world, casterPos, false, radius);
         }

         if (castTime % 2 == 0) {
            this.spawnChargingLightning(world, casterPos, entity, radius);
         }
      }

      super.onServerCastTick(world, spellLevel, entity, playerMagicData);
   }

   public void onCast(Level world, int spellLevel, LivingEntity caster, CastSource castSource, MagicData playerMagicData) {
      ItemStack mainHand = caster.getMainHandItem();
      double radius = this.getRadius(mainHand, caster);
      Vec3 casterPos = caster.position();
      this.spawnMainBlastwave(world, caster, casterPos, radius);
      this.spawnExpandingLightning(world, caster, casterPos, radius);
      this.spawnRandomMagnetParticles(world, casterPos, radius, caster);
      world.playSound(null, caster.blockPosition(), (SoundEvent)ACSoundRegistry.MAGNETRON_HURT.get(), caster.getSoundSource(), 1.0F, 1.0F);
      boolean anyMarkApplied = false;

      for (LivingEntity target : world.getEntitiesOfClass(
         LivingEntity.class, caster.getBoundingBox().inflate(radius), entity -> entity != caster && entity.distanceToSqr(caster) <= radius * radius
      )) {
         DamageSources.applyDamage(target, 2.0F, this.getDamageSource(caster));
      }

      List<Entity> azureTargets = StackEntity.scanForStackedEntities(world, casterPos.x, casterPos.y, casterPos.z, radius, "azure_charged");
      List<Entity> scarletTargets = StackEntity.scanForStackedEntities(
         world, casterPos.x, casterPos.y, casterPos.z, radius, "scarlet_charged"
      );

      for (Entity entity : azureTargets) {
         if (entity instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)entity;
            boolean markApplied = this.processStackedTarget(livingTarget, "azure_charged", spellLevel, caster, true);
            if (markApplied) {
               anyMarkApplied = true;
            }
         }
      }

      for (Entity entityx : scarletTargets) {
         if (entityx instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)entityx;
            boolean markApplied = this.processStackedTarget(livingTarget, "scarlet_charged", spellLevel, caster, false);
            if (markApplied) {
               anyMarkApplied = true;
            }
         }
      }

      if (anyMarkApplied) {
         world.playSound(null, caster.blockPosition(), (SoundEvent)TravelopticsSounds.ORBITAL_VOID_PULSE.get(), caster.getSoundSource(), 1.0F, 1.4F);
         GalenaTremorAoe tremorAoe = new GalenaTremorAoe(world, (float)radius);
         tremorAoe.setOwner(caster);
         tremorAoe.moveTo(casterPos);
         world.addFreshEntity(tremorAoe);
      }

      if (caster.isCrouching() && mainHand.getItem() == TravelopticsItems.GALENIC_POLARIZER_LEVEL_THREE.get()) {
         int azureCharge = GalenaChargeManager.getAzureCharge(mainHand);
         if (azureCharge >= 10) {
            caster.addEffect(new MobEffectInstance(TravelopticsEffects.AZURE_FRENZY_EFFECT, 300, 9));
            GalenaChargeManager.setAzureCharge(mainHand, azureCharge - 10);
         }

         int scarletCharge = GalenaChargeManager.getScarletCharge(mainHand);
         if (scarletCharge >= 10) {
            GalenaChargeManager.setScarletCharge(mainHand, scarletCharge - 10);
         }
      }

      TOScreenShakeEntity.createScreenShake(caster.level(), caster.position(), 24.0F, 0.03F, 15, 0, 5, false);
      super.onCast(world, spellLevel, caster, castSource, playerMagicData);
   }

   private boolean processStackedTarget(LivingEntity target, String stackName, int spellLevel, LivingEntity caster, boolean isAzure) {
      int stacks = StackEntity.getStackCountFromEntity(target, stackName);
      if (stacks > 0) {
         float markDamage = this.getDamagePerStack(spellLevel, caster) * (float)stacks;
         GalenaMarkEntity.applyMarkToEntity(target, caster, isAzure, markDamage, 1.5F);
         this.spawnDischargeParticles(target, stacks, isAzure);
         StackEntity.clearStacksFromEntity(target, stackName);
         return true;
      } else {
         return false;
      }
   }

   private void spawnChargingLightning(Level world, Vec3 center, LivingEntity caster, double radius) {
      boolean useAzure = caster.getRandom().nextBoolean();
      int color = useAzure ? 24815 : 16711722;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;

      for (int i = 0; i < 2; i++) {
         double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
         double posX = radius * Math.cos(theta);
         double posZ = radius * Math.sin(theta);
         MagicManager.spawnParticles(
            world,
            new CircleLightningParticleOptions(0.1F, r, g, b),
            center.x + posX,
            center.y + 0.1,
            center.z + posZ,
            0,
            center.x,
            center.y + 0.1,
            center.z,
            1.0,
            true
         );
      }
   }

   private void spawnExpandingLightning(Level world, LivingEntity caster, Vec3 center, double radius) {
      ItemStack mainHand = caster.getMainHandItem();
      boolean useAzure = true;
      if (mainHand.getItem() instanceof GalenicPolarizerItem) {
         int azureCharge = GalenaChargeManager.getAzureCharge(mainHand);
         int scarletCharge = GalenaChargeManager.getScarletCharge(mainHand);
         useAzure = azureCharge > scarletCharge;
      }

      int color = useAzure ? 24815 : 16711722;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;

      for (int i = 0; i < 8 + caster.getRandom().nextInt(5); i++) {
         double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
         double distance = radius * (0.8 + caster.getRandom().nextDouble() * 0.2);
         double targetX = distance * Math.cos(theta);
         double targetZ = distance * Math.sin(theta);
         MagicManager.spawnParticles(
            world,
            new CircleLightningParticleOptions(0.1F, r, g, b),
            center.x,
            center.y + 0.1,
            center.z,
            0,
            center.x + targetX,
            center.y + 0.1,
            center.z + targetZ,
            1.0,
            false
         );
      }
   }

   private void spawnDischargeParticles(LivingEntity target, int stackCount, boolean isAzure) {
      Level world = target.level();
      int particleCount = Math.min(10 + stackCount, 30);
      int color = isAzure ? 24815 : 16711722;
      int r = color >> 16 & 0xFF;
      int g = color >> 8 & 0xFF;
      int b = color & 0xFF;

      for (int i = 0; i < particleCount; i++) {
         double offsetX = (target.getRandom().nextDouble() - 0.5) * (double)target.getBbWidth() * 2.0;
         double offsetY = target.getRandom().nextDouble() * (double)target.getBbHeight();
         double offsetZ = (target.getRandom().nextDouble() - 0.5) * (double)target.getBbWidth() * 2.0;
         MagicManager.spawnParticles(
            world,
            new LightningParticleOptions(r, g, b),
            target.getX() + offsetX,
            target.getY() + offsetY,
            target.getZ() + offsetZ,
            1,
            0.0,
            0.5,
            0.0,
            0.5,
            true
         );
      }
   }

   private void spawnReverseBlastwaveParticles(Level world, Vec3 position, boolean isScarlet, double radius) {
      int color = isScarlet ? 16711722 : 24815;
      Vector3f colorVec = TOGeneralUtils.hexToVector3f(color);
      MagicManager.spawnParticles(
         world,
         new ReverseBlastwaveParticleOptions(colorVec, (float)radius),
         position.x,
         position.y + 0.1,
         position.z,
         1,
         0.0,
         0.0,
         0.0,
         0.03,
         true
      );
   }

   private void spawnMainBlastwave(Level world, LivingEntity caster, Vec3 position, double radius) {
      ItemStack mainHand = caster.getMainHandItem();
      boolean useAzure = false;
      if (mainHand.getItem() instanceof GalenicPolarizerItem) {
         int azureCharge = GalenaChargeManager.getAzureCharge(mainHand);
         int scarletCharge = GalenaChargeManager.getScarletCharge(mainHand);
         useAzure = scarletCharge > azureCharge;
      }

      int color = useAzure ? 24815 : 16711722;
      Vector3f colorVec = TOGeneralUtils.hexToVector3f(color);
      MagicManager.spawnParticles(
         world,
         new BlastwaveParticleOptions(colorVec, (float)radius),
         position.x,
         position.y + 0.1,
         position.z,
         1,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   private void spawnRandomMagnetParticles(Level world, Vec3 casterPos, double radius, LivingEntity caster) {
      int particleCount = 6 + caster.getRandom().nextInt(4);

      for (int i = 0; i < particleCount; i++) {
         double theta = caster.getRandom().nextDouble() * 2.0 * Math.PI;
         double distance = caster.getRandom().nextDouble() * radius;
         double posX = casterPos.x + distance * Math.cos(theta);
         double posZ = casterPos.z + distance * Math.sin(theta);
         double posY = casterPos.y;
         MagicManager.spawnParticles(world, (ParticleOptions)ACParticleRegistry.MAGNET_LIGHTNING.get(), posX, posY + 0.1, posZ, 1, 0.0, 0.0, 0.0, 0.0, true);
      }
   }

   private float getDamagePerStack(int spellLevel, LivingEntity caster) {
      return 1.5F + this.getSpellPower(spellLevel, caster) * 1.5F;
   }

   private double getRadius(ItemStack mainHand, LivingEntity caster) {
      double baseRadius = 12.0;
      if (caster.isCrouching() && mainHand.getItem() == TravelopticsItems.GALENIC_POLARIZER_LEVEL_THREE.get()) {
         int scarletCharge = GalenaChargeManager.getScarletCharge(mainHand);
         if (scarletCharge >= 10) {
            return baseRadius * 1.5;
         }
      }

      return baseRadius;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.single_hit_aoe_damage", new Object[]{"2"}),
         Component.translatable(
            "ui.traveloptics.mark_damage_per_stack", new Object[]{Utils.stringTruncation((double)this.getDamagePerStack(spellLevel, caster), 2)}
         ),
         Component.translatable("ui.traveloptics.galena_shatter_evo_three.bonus"),
         Component.translatable("ui.traveloptics.radius", new Object[]{this.getRadius(caster.getMainHandItem(), caster)})
      );
   }
}
