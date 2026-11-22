package com.gametechbc.traveloptics.spells.ender;

import com.gametechbc.traveloptics.api.spells.AbstractWeaponSpell;
import com.gametechbc.traveloptics.entity.projectiles.supernova.dying_star.DyingStarEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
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
import io.redspace.ironsspellbooks.registries.SoundRegistry;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

@AutoSpellConfig
public class SupernovaSpell extends AbstractWeaponSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "supernova");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.ENDER_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(180.0)
      .build();

   public SupernovaSpell() {
      this.manaCostPerLevel = 0;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 0;
      this.castTime = 100;
      this.baseManaCost = 600;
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
      return TravelopticsSpellAnimations.SUPERNOVA_CHARGE;
   }

   public AnimationHolder getCastFinishAnimation() {
      return SpellAnimations.FINISH_ANIMATION;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)SoundRegistry.BLACK_HOLE_CHARGE.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)SoundRegistry.BLACK_HOLE_CAST.get());
   }

   public boolean stopSoundOnCancel() {
      return true;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of((Item)TravelopticsItems.WAND_OF_FINAL_LIGHT.get());
      if (allowedWeapons.contains(entity.getMainHandItem().getItem())) {
         return true;
      } else {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.supernova.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      float dyingStarRadius = this.getDyingStarRadius(spellLevel, entity);
      float dyingStarDamage = this.getDyingStarDamage(spellLevel, entity);
      float supermassiveBlackholeRadius = this.getSupermassiveBlackholeRadius(spellLevel, entity);
      float supermassiveBlackholeDamage = this.getSupermassiveBlackholeDamage(spellLevel, entity);
      HitResult raycast = Utils.raycastForEntity(level, entity, 32.0F, true);
      Vec3 center = raycast.getLocation();
      if (raycast instanceof BlockHitResult blockHitResult) {
         Direction face = blockHitResult.getDirection();
         if (face == Direction.UP) {
            center = center.add(0.0, 10.0, 0.0);
         } else if (face == Direction.DOWN) {
            center = center.subtract(0.0, 6.0, 0.0);
         }
      }

      level.playSound(null, center.x, center.y, center.z, (SoundEvent)SoundRegistry.BLACK_HOLE_CAST.get(), SoundSource.AMBIENT, 4.0F, 1.0F);
      DyingStarEntity dyingStar = new DyingStarEntity(level);
      dyingStar.setOwner(entity);
      dyingStar.setRadius(dyingStarRadius);
      dyingStar.setDamage(dyingStarDamage);
      dyingStar.setBlackholeDuration(640);
      dyingStar.setBlackholeRadius(supermassiveBlackholeRadius);
      dyingStar.setBlackholeDamage(supermassiveBlackholeDamage);
      dyingStar.setPos(center.x, center.y, center.z);
      level.addFreshEntity(dyingStar);
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   private float getDyingStarDamage(int spellLevel, LivingEntity entity) {
      return 60.0F + this.getSpellPower(spellLevel, entity) * 20.0F;
   }

   private float getDyingStarRadius(int spellLevel, LivingEntity entity) {
      return 20.0F + this.getSpellPower(spellLevel, entity) * 2.0F;
   }

   private float getSupermassiveBlackholeDamage(int spellLevel, LivingEntity entity) {
      return this.getSpellPower(spellLevel, entity) * 2.25F;
   }

   private float getSupermassiveBlackholeRadius(int spellLevel, LivingEntity entity) {
      return 28.0F + this.getSpellPower(spellLevel, entity) * 4.0F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable(
            "ui.traveloptics.dying_star_aoe_damage", new Object[]{Utils.stringTruncation((double)this.getDyingStarDamage(spellLevel, caster), 1)}
         ),
         Component.translatable("ui.traveloptics.dying_star_radius", new Object[]{Utils.stringTruncation((double)this.getDyingStarRadius(spellLevel, caster), 1)}),
         Component.translatable(
            "ui.traveloptics.supermassive_blackhole_aoe_damage",
            new Object[]{Utils.stringTruncation((double)this.getSupermassiveBlackholeDamage(spellLevel, caster), 1)}
         ),
         Component.translatable(
            "ui.traveloptics.supermassive_blackhole_radius",
            new Object[]{Utils.stringTruncation((double)this.getSupermassiveBlackholeRadius(spellLevel, caster), 1)}
         ),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
