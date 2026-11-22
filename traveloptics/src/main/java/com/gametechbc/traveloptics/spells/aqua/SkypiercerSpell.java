package com.gametechbc.traveloptics.spells.aqua;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.api.utils.TOGeneralUtils;
import com.gametechbc.traveloptics.entity.projectiles.maelstrom_trident_phantom.MaelstromTridentPhantomEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsSchools;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import io.redspace.ironsspellbooks.entity.spells.target_area.TargetedAreaEntity;
import io.redspace.ironsspellbooks.spells.TargetAreaCastData;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@AutoSpellConfig
public class SkypiercerSpell extends AbstractWeaponSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "skypiercer");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(TravelopticsSchools.AQUA_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(60.0)
      .build();

   public SkypiercerSpell() {
      this.manaCostPerLevel = 40;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 12;
      this.baseManaCost = 140;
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
      return Optional.of((SoundEvent)TravelopticsSounds.AQUA_CAST_2.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of(SoundEvents.LIGHTNING_BOLT_THUNDER);
   }

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.SKYPIERCER_CAST;
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.pass();
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      Item mainHandItem = entity.getMainHandItem().getItem();
      if (mainHandItem != TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT_LEVEL_ONE.get()
         && mainHandItem != TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT_LEVEL_TWO.get()
         && mainHandItem != TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT.get()
         && mainHandItem != TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT_LEVEL_THREE.get()) {
         if (entity instanceof Player player) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.skypiercer.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      } else {
         float radius = this.getRadius(spellLevel);
         HitResult hitResult = Utils.raycastForEntity(level, entity, 32.0F, true, 0.2F);
         TargetedAreaEntity area = TargetedAreaEntity.createTargetAreaEntity(level, hitResult.getLocation(), radius, Utils.packRGB(this.getTargetingColor()));
         playerMagicData.setAdditionalCastData(
            new TargetAreaCastData(hitResult instanceof EntityHitResult entityHit ? entityHit.getEntity().position() : hitResult.getLocation(), area)
         );
         return true;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (playerMagicData.getAdditionalCastData() instanceof TargetAreaCastData castData) {
         Vec3 targetArea = castData.getCenter();
         MaelstromTridentPhantomEntity phantom = new MaelstromTridentPhantomEntity(level, entity, entity.getYRot() + 90.0F);
         phantom.setPos(targetArea.x, targetArea.y, targetArea.z);
         phantom.setRadius(this.getRadius(spellLevel));
         phantom.setFirstImpactDamage(this.getImpactDamage(spellLevel, entity));
         phantom.setPulseDamage(this.getPulseDamage(spellLevel, entity));
         phantom.setMaxAgeTicks(this.getDuration(spellLevel));
         Item mainHandItem = entity.getMainHandItem().getItem();
         if (mainHandItem == TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT_LEVEL_TWO.get()
            || mainHandItem == TravelopticsItems.ETERNAL_MAELSTROM_TRIDENT_LEVEL_THREE.get()) {
            phantom.setApplyReplenish(true);
         }

         level.addFreshEntity(phantom);
         LightningBolt lightningBolt = (LightningBolt)EntityType.LIGHTNING_BOLT.create(level);

         assert lightningBolt != null;

         lightningBolt.setVisualOnly(true);
         lightningBolt.setDamage(0.0F);
         lightningBolt.setPos(targetArea.x, targetArea.y, targetArea.z);
         level.addFreshEntity(lightningBolt);
         MagicManager.spawnParticles(
            level, ParticleTypes.SPLASH, targetArea.x, targetArea.y, targetArea.z, 50, 1.0, 0.5, 1.0, 0.2, false
         );
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.radius", new Object[]{Utils.stringTruncation((double)this.getRadius(spellLevel), 1)}),
         Component.translatable("ui.traveloptics.damage", new Object[]{Utils.stringTruncation((double)this.getImpactDamage(spellLevel, caster), 2)}),
         Component.translatable("ui.traveloptics.duration", new Object[]{Utils.timeFromTicks((float)this.getDuration(spellLevel), 1)}),
         Component.translatable("ui.traveloptics.tidal_torment_amp", new Object[]{Utils.stringTruncation(1.0, 2)}),
         Component.translatable("ui.traveloptics.slowness_percent", new Object[]{Utils.stringTruncation(20.0, 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }

   private float getRadius(int spellLevel) {
      return 10.0F + (float)spellLevel * 2.0F;
   }

   private float getImpactDamage(int spellLevel, LivingEntity caster) {
      return 12.5F + this.getSpellPower(spellLevel, caster) * 12.5F;
   }

   private float getPulseDamage(int spellLevel, LivingEntity caster) {
      return this.getImpactDamage(spellLevel, caster) * 0.5F;
   }

   private int getDuration(int spellLevel) {
      return 200 + spellLevel * 40;
   }

   public Vector3f getTargetingColor() {
      return TOGeneralUtils.hexToVector3f("#57acdd");
   }
}
