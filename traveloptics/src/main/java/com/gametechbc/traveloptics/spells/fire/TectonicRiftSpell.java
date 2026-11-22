package com.gametechbc.traveloptics.spells.fire;

import com.gametechbc.traveloptics.entity.projectiles.TectonicRiftEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import com.github.alexmodguy.alexscaves.server.block.PrimalMagmaBlock;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.api.util.Utils;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

@AutoSpellConfig
public class TectonicRiftSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "tectonic_rift");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.FIRE_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(30.0)
      .build();

   public TectonicRiftSpell() {
      this.manaCostPerLevel = 20;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 38;
      this.baseManaCost = 60;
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
      return TravelopticsSpellAnimations.TECTONIC_RIFT_CAST;
   }

   public AnimationHolder getCastFinishAnimation() {
      return AnimationHolder.pass();
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ModSounds.MONSTROSITYGROWL.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.MONSTROSITYSHOOT.get());
   }

   public boolean canBeInterrupted(@Nullable Player player) {
      return false;
   }

   public int getEffectiveCastTime(int spellLevel, @Nullable LivingEntity entity) {
      return this.getCastTime(spellLevel);
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of((Item)TravelopticsItems.GAUNTLET_OF_EXTINCTION.get());
      if (allowedWeapons.contains(entity.getMainHandItem().getItem())) {
         return true;
      } else {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.tectonic_rift.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      int radius = this.getRadius(spellLevel);
      int innerRadius = 5;
      int edgeMargin = 2;
      int depth = 3;
      float damage = this.getDamage(spellLevel, entity);
      TectonicRiftEntity tectonicRiftEntity = new TectonicRiftEntity(level);
      tectonicRiftEntity.setOwner(entity);
      tectonicRiftEntity.setDamage(damage);
      tectonicRiftEntity.setDuration(200);
      tectonicRiftEntity.setRadius((float)radius);
      tectonicRiftEntity.setCircular();
      tectonicRiftEntity.moveTo(entity.position().add(0.0, -2.0, 0.0));
      level.addFreshEntity(tectonicRiftEntity);
      BlockPos entityPos = entity.blockPosition();
      Random random = new Random();

      for (int angle = 0; angle < 360; angle += 10) {
         double radians = Math.toRadians((double)angle);
         int xOffset = (int)((double)radius * Math.cos(radians));
         int zOffset = (int)((double)radius * Math.sin(radians));

         for (int step = innerRadius; step <= radius - edgeMargin; step++) {
            for (int thickness = -1; thickness <= 0; thickness++) {
               int x = entityPos.getX() + (int)((double)step * Math.cos(radians)) + random.nextInt(3) - 1 + thickness;
               int z = entityPos.getZ() + (int)((double)step * Math.sin(radians)) + random.nextInt(3) - 1 + thickness;
               BlockPos targetPos = new BlockPos(x, entityPos.getY() - 1, z);
               BlockState targetBlockState = level.getBlockState(targetPos);
               if (targetBlockState.isSolid()
                  && !targetBlockState.is((Block)ACBlockRegistry.PRIMAL_MAGMA.get())
                  && (targetBlockState.getDestroySpeed(level, targetPos) <= 4.0F || targetBlockState.is(TravelopticsTags.TECTONIC_RIFT_DESTROYABLE))) {
                  for (int d = 0; d < depth - 1; d++) {
                     level.setBlock(targetPos.below(d), Blocks.AIR.defaultBlockState(), 3);
                  }

                  boolean isActive = random.nextInt(100) < 60;
                  BlockState primalMagmaBlockState = (BlockState)((BlockState)((Block)ACBlockRegistry.PRIMAL_MAGMA.get())
                        .defaultBlockState()
                        .setValue(PrimalMagmaBlock.ACTIVE, isActive))
                     .setValue(PrimalMagmaBlock.PERMANENT, true);
                  level.setBlock(targetPos.below(depth - 1), primalMagmaBlockState, 3);
               }
            }
         }
      }

      for (int i = 0; i < 75; i++) {
         double angle = random.nextDouble() * 2.0 * Math.PI;
         double distance = (double)innerRadius + (double)(radius - innerRadius) * random.nextDouble();
         double x = (double)entityPos.getX() + distance * Math.cos(angle);
         double z = (double)entityPos.getZ() + distance * Math.sin(angle);
         double y = (double)entityPos.getY();
         MagicManager.spawnParticles(level, (ParticleOptions)ACParticleRegistry.TEPHRA_FLAME.get(), x, y, z, 1, 0.0, 0.5, 0.0, 0.05, true);
         MagicManager.spawnParticles(level, (ParticleOptions)ACParticleRegistry.TEPHRA.get(), x, y, z, 1, 0.0, 0.5, 0.0, 0.05, true);
      }

      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
   }

   public int getRadius(int spellLevel) {
      return 10 + spellLevel * 2;
   }

   public int getDepth() {
      return 3;
   }

   private float getDamage(int spellLevel, LivingEntity caster) {
      return 5.0F + this.getSpellPower(spellLevel, caster) * 3.0F;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      int radius = this.getRadius(spellLevel);
      int depth = this.getDepth();
      float damage = this.getDamage(spellLevel, caster);
      return List.of(
         Component.translatable("ui.traveloptics.radius", new Object[]{radius}),
         Component.translatable("ui.traveloptics.depth", new Object[]{depth}),
         Component.translatable("ui.traveloptics.aoe_damage", new Object[]{Utils.stringTruncation((double)damage, 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
