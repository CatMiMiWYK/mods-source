package com.gametechbc.traveloptics.spells.fire;

import com.gametechbc.traveloptics.api.spells.AbstractUniqueSpell;
import com.gametechbc.traveloptics.config.SpellsConfig;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.capabilities.magic.RecastInstance;
import io.redspace.ironsspellbooks.damage.DamageSources;
import io.redspace.ironsspellbooks.entity.spells.eldritch_blast.EldritchBlastVisualEntity;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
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
import net.minecraft.world.level.Level;
import net.minecraft.world.level.Level.ExplosionInteraction;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.Nullable;

@AutoSpellConfig
public class AnnihilationSpell extends AbstractUniqueSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "annihilation");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(90.0)
      .build();

   public AnnihilationSpell() {
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.manaCostPerLevel = 100;
      this.castTime = 88;
      this.baseManaCost = 400;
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

   public AnimationHolder getCastStartAnimation() {
      return SpellAnimations.CHARGE_ANIMATION;
   }

   public AnimationHolder getCastFinishAnimation() {
      return SpellAnimations.FINISH_ANIMATION;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)TravelopticsSounds.ANNIHILATION_CHARGE.get());
   }

   public int getRecastCount(int spellLevel, @Nullable LivingEntity entity) {
      if ((Boolean)SpellsConfig.titanlordScepterGrantRecast.get() && entity != null) {
         List<Item> validItems = List.of(
            (Item)TravelopticsItems.TITANLORD_SCEPTER.get(),
            (Item)TravelopticsItems.TITANLORD_SCEPTER_RETRO.get(),
            (Item)TravelopticsItems.TITANLORD_SCEPTER_TECTONIC.get()
         );
         if (validItems.contains(entity.getMainHandItem().getItem()) || validItems.contains(entity.getOffhandItem().getItem())) {
            return 2;
         }
      }

      return 0;
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (!playerMagicData.getPlayerRecasts().hasRecastForSpell(this.getSpellId())) {
         playerMagicData.getPlayerRecasts()
            .addRecast(new RecastInstance(this.getSpellId(), spellLevel, this.getRecastCount(spellLevel, entity), 400, castSource, null), playerMagicData);
      }

      float bbInflation = 0.5F;
      HitResult hitResult = Utils.raycastForEntity(level, entity, this.getRange(spellLevel), true, bbInflation);
      if (hitResult.getType() == Type.ENTITY) {
         Entity target = ((EntityHitResult)hitResult).getEntity();
         if (target instanceof LivingEntity livingTarget) {
            float damage = this.getDamage(spellLevel, entity);
            DamageSources.applyDamage(target, damage, this.getDamageSource(entity));
            MagicManager.spawnParticles(
               level,
               ParticleHelper.UNSTABLE_ENDER,
               hitResult.getLocation().x,
               hitResult.getLocation().y,
               hitResult.getLocation().z,
               50,
               0.0,
               0.0,
               0.0,
               0.3,
               false
            );
            MagicManager.spawnParticles(
               level,
               (ParticleOptions)ACParticleRegistry.MUSHROOM_CLOUD.get(),
               target.getX(),
               target.getY(),
               target.getZ(),
               0,
               8.0,
               0.0,
               0.0,
               0.3,
               true
            );
            net.minecraft.core.Holder<MobEffect> irradiatedEffect = (net.minecraft.core.Holder<MobEffect>)BuiltInRegistries.MOB_EFFECT
               .getHolder(ResourceLocation.parse("alexscavesup:irradiated"))
               .orElse(null);
            if (irradiatedEffect != null) {
               livingTarget.addEffect(new MobEffectInstance(irradiatedEffect, this.getEffectDuration(spellLevel), 0));
            }

            level.addFreshEntity(new EldritchBlastVisualEntity(level, entity.getEyePosition().subtract(0.0, 0.75, 0.0), hitResult.getLocation(), entity));
            this.applyAoEDamageAndExplosion(level, spellLevel, entity, livingTarget, damage, irradiatedEffect);
            if (entity instanceof Player player) {
               player.displayClientMessage(Component.literal("Annihilation triggered: Target " + target.getName().getString()), true);
            }
         }
      } else if (entity instanceof Player player) {
         player.displayClientMessage(Component.translatable("spell.traveloptics.annihilation.miss_warning").withStyle(ChatFormatting.RED), true);
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private void applyAoEDamageAndExplosion(
      Level level, int spellLevel, LivingEntity caster, LivingEntity target, float damage, @Nullable net.minecraft.core.Holder<MobEffect> irradiatedEffect
   ) {
      float radius = this.getAoERadius(spellLevel);

      for (LivingEntity nearbyEntity : level.getEntitiesOfClass(LivingEntity.class, target.getBoundingBox().inflate((double)radius))) {
         if (nearbyEntity != target && !DamageSources.isFriendlyFireBetween(nearbyEntity, caster)) {
            if (irradiatedEffect != null) {
               nearbyEntity.addEffect(new MobEffectInstance(irradiatedEffect, this.getEffectDuration(spellLevel), 0));
            }

            DamageSources.applyDamage(nearbyEntity, damage, this.getDamageSource(caster));
         }
      }

      boolean shouldExplode = (Boolean)SpellsConfig.annihilationCauseExplode.get();
      boolean isCrouching = caster.isCrouching();
      if (shouldExplode && isCrouching) {
         float explosionPower = this.getExplosionPower(spellLevel);
         boolean causesFire = (Boolean)SpellsConfig.annihilationCauseFire.get();
         level.explode(caster, target.getX(), target.getY(), target.getZ(), explosionPower, causesFire, ExplosionInteraction.BLOCK);
      }
   }

   private float getExplosionPower(int spellLevel) {
      return 2.5F + (float)spellLevel * 3.0F;
   }

   public float getRange(int level) {
      return (float)(25 + level * 5);
   }

   private int getEffectDuration(int spellLevel) {
      return spellLevel * 100;
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 30.0F + this.getSpellPower(spellLevel, caster) * 30.0F;
   }

   private float getAoERadius(int spellLevel) {
      return (float)(6 + spellLevel * 2);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      float damage = this.getDamage(spellLevel, caster);
      float duration = (float)this.getEffectDuration(spellLevel);
      return List.of(
         Component.translatable("ui.traveloptics.aoe_damage", new Object[]{Utils.stringTruncation((double)damage, 2)}),
         Component.translatable("ui.traveloptics.aoe_radius", new Object[]{this.getAoERadius(spellLevel)}),
         Component.translatable("ui.traveloptics.irradiated", new Object[]{Utils.timeFromTicks(duration, 2)}),
         Component.translatable("ui.traveloptics.range", new Object[]{this.getRange(spellLevel)}),
         Component.translatable("ui.traveloptics.annihilation_note"),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   public boolean stopSoundOnCancel() {
      return true;
   }
}
