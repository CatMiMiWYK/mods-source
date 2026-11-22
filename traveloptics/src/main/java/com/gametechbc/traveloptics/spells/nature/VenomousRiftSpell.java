package com.gametechbc.traveloptics.spells.nature;

import com.github.L_Ender.cataclysm.init.ModSounds;
import com.github.alexmodguy.alexscaves.client.particle.ACParticleRegistry;
import com.github.alexmodguy.alexscaves.server.block.ACBlockRegistry;
import io.redspace.ironsspellbooks.api.config.DefaultConfig;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.AutoSpellConfig;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import io.redspace.ironsspellbooks.api.spells.CastType;
import io.redspace.ironsspellbooks.api.spells.SpellAnimations;
import io.redspace.ironsspellbooks.api.spells.SpellRarity;
import io.redspace.ironsspellbooks.api.util.AnimationHolder;
import io.redspace.ironsspellbooks.capabilities.magic.MagicManager;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockState;

@AutoSpellConfig
public class VenomousRiftSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "venomous_rift");
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.EPIC)
      .setSchoolResource(SchoolRegistry.NATURE_RESOURCE)
      .setMaxLevel(3)
      .setCooldownSeconds(30.0)
      .build();

   public VenomousRiftSpell() {
      this.manaCostPerLevel = 20;
      this.baseSpellPower = 1;
      this.spellPowerPerLevel = 1;
      this.castTime = 50;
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
      return SpellAnimations.CHARGE_SPIT_ANIMATION;
   }

   public AnimationHolder getCastFinishAnimation() {
      return SpellAnimations.SPIT_FINISH_ANIMATION;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.of((SoundEvent)ModSounds.MONSTROSITYGROWL.get());
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.MONSTROSITYSHOOT.get());
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      super.onCast(level, spellLevel, entity, castSource, playerMagicData);
      int radius = (int)(12.0F + this.getSpellPower(spellLevel, entity) * 2.0F);
      int innerRadius = 6;
      int edgeMargin = 2;
      int depth = 2;
      BlockPos entityPos = entity.blockPosition();
      Random random = new Random();

      for (int angle = 0; angle < 360; angle += 10) {
         double radians = Math.toRadians((double)angle);
         int xOffset = (int)((double)radius * Math.cos(radians));
         int zOffset = (int)((double)radius * Math.sin(radians));

         for (int step = innerRadius; step <= radius - edgeMargin; step++) {
            int x = entityPos.getX() + (int)((double)step * Math.cos(radians)) + random.nextInt(3) - 1;
            int z = entityPos.getZ() + (int)((double)step * Math.sin(radians)) + random.nextInt(3) - 1;
            BlockPos targetPos = new BlockPos(x, entityPos.getY() - 1, z);
            BlockState targetBlockState = level.getBlockState(targetPos);
            if (targetBlockState.isSolid() && targetBlockState.getDestroySpeed(level, targetPos) <= 4.0F) {
               for (int d = 0; d < depth - 1; d++) {
                  level.setBlock(targetPos.below(d), Blocks.AIR.defaultBlockState(), 3);
               }

               BlockState newBlockState = random.nextInt(100) < 20
                  ? ((Block)ACBlockRegistry.ACIDIC_RADROCK.get()).defaultBlockState()
                  : ((LiquidBlock)ACBlockRegistry.ACID.get()).defaultBlockState();
               level.setBlock(targetPos.below(depth - 1), newBlockState, 3);
            }
         }
      }

      for (int i = 0; i < 75; i++) {
         double angle = random.nextDouble() * 2.0 * Math.PI;
         double distance = (double)innerRadius + (double)(radius - innerRadius) * random.nextDouble();
         double x = (double)entityPos.getX() + distance * Math.cos(angle);
         double z = (double)entityPos.getZ() + distance * Math.sin(angle);
         double y = (double)entityPos.getY();
         MagicManager.spawnParticles(level, (ParticleOptions)ACParticleRegistry.RAYGUN_EXPLOSION.get(), x, y, z, 1, 0.0, 0.5, 0.0, 0.05, true);
         MagicManager.spawnParticles(level, (ParticleOptions)ACParticleRegistry.GREEN_VENT_SMOKE.get(), x, y, z, 1, 0.0, 0.5, 0.0, 0.05, true);
      }
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      int radius = (int)(12.0F + this.getSpellPower(spellLevel, caster) * 2.0F);
      int depth = 2;
      return List.of(Component.translatable("ui.traveloptics.radius", new Object[]{radius}), Component.translatable("ui.traveloptics.depth", new Object[]{depth}));
   }
}
