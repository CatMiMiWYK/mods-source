package com.gametechbc.traveloptics.spells.eldritch;

import com.gametechbc.traveloptics.api.particle.ParticleDirection;
import com.gametechbc.traveloptics.api.particle.SphereParticleManager;
import com.gametechbc.traveloptics.data_manager.SoulApexManager;
import com.gametechbc.traveloptics.entity.misc.soul_apex.SoulApexEntity;
import com.gametechbc.traveloptics.entity.visual.TOScreenShakeEntity;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.spells.TravelopticsSpellAnimations;
import com.github.L_Ender.cataclysm.init.ModParticle;
import com.github.L_Ender.cataclysm.init.ModSounds;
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
import io.redspace.ironsspellbooks.particle.BlastwaveParticleOptions;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

@AutoSpellConfig
public class ApexHarvestSpell extends AbstractSpell {
   private final ResourceLocation spellId = ResourceLocation.fromNamespaceAndPath("traveloptics", "apex_harvest");
   private static final Vector3f SOUL_COLOR = new Vector3f(0.1254902F, 0.70980394F, 0.58431375F);
   private static final int MAX_APEX_COLLECTION = 5;
   private final DefaultConfig defaultConfig = new DefaultConfig()
      .setMinRarity(SpellRarity.LEGENDARY)
      .setSchoolResource(SchoolRegistry.ELDRITCH_RESOURCE)
      .setMaxLevel(1)
      .setCooldownSeconds(10.0)
      .build();

   public ApexHarvestSpell() {
      this.manaCostPerLevel = 0;
      this.baseSpellPower = 0;
      this.spellPowerPerLevel = 0;
      this.castTime = 0;
      this.baseManaCost = 50;
   }

   public boolean requiresLearning() {
      return false;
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

   public AnimationHolder getCastStartAnimation() {
      return TravelopticsSpellAnimations.SERPENTIDE_CAST;
   }

   public Optional<SoundEvent> getCastStartSound() {
      return Optional.empty();
   }

   public Optional<SoundEvent> getCastFinishSound() {
      return Optional.of((SoundEvent)ModSounds.MALEDICTUS_BATTLE_CRY.get());
   }

   public boolean checkPreCastConditions(Level level, int spellLevel, LivingEntity entity, MagicData playerMagicData) {
      List<Item> allowedWeapons = List.of(
         (Item)TravelopticsItems.CURSED_WRAITHBLADE.get(),
         (Item)TravelopticsItems.CURSED_WRAITHBLADE_LEVEL_ONE.get(),
         (Item)TravelopticsItems.CURSED_WRAITHBLADE_LEVEL_TWO.get(),
         (Item)TravelopticsItems.CURSED_WRAITHBLADE_LEVEL_THREE.get()
      );
      if (allowedWeapons.contains(entity.getMainHandItem().getItem())) {
         return true;
      } else {
         if (entity instanceof Player player && !level.isClientSide()) {
            player.displayClientMessage(Component.translatable("spell.traveloptics.apex_harvest.warning").withStyle(ChatFormatting.RED), true);
         }

         return false;
      }
   }

   public void onCast(Level level, int spellLevel, LivingEntity entity, CastSource castSource, MagicData playerMagicData) {
      if (entity instanceof Player player) {
         ItemStack mainHandItem = player.getMainHandItem();
         AABB searchArea = new AABB(player.position(), player.position()).inflate(this.getCollectionRadius());
         List<SoulApexEntity> soulApexEntities = level.getEntitiesOfClass(SoulApexEntity.class, searchArea, apexx -> apexx.isOwner(player));
         List<SoulApexEntity> closestApexes = soulApexEntities.stream().sorted(Comparator.comparingDouble(apexx -> apexx.distanceToSqr(player))).limit(5L).toList();
         this.spawnRageExplosion(level, player);
         this.spawnAmbientRadiusEffect(level, player);
         TOScreenShakeEntity.createScreenShake(level, player.position(), (float)this.getCollectionRadius(), 0.015F, 8, 3, 5, true);
         if (!closestApexes.isEmpty()) {
            SoulApexManager.addSoulApex(mainHandItem, player, closestApexes.size());

            for (SoulApexEntity apex : closestApexes) {
               this.spawnApexCollectionEffect(level, apex);
               apex.discard();
            }
         }

         super.onCast(level, spellLevel, entity, castSource, playerMagicData);
      }
   }

   private void spawnRageExplosion(Level level, Player player) {
      Vec3 playerPos = player.position().add(0.0, (double)player.getBbHeight() * 0.5, 0.0);
      SphereParticleManager.spawnParticles(level, player, 32, (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(), ParticleDirection.OUTWARD, 4.0);
      SphereParticleManager.spawnParticles(level, player, 16, (ParticleOptions)ModParticle.SMALL_CURSED_FLAME.get(), ParticleDirection.OUTWARD, 4.0);
      MagicManager.spawnParticles(
         level,
         new BlastwaveParticleOptions(SOUL_COLOR, (float)this.getCollectionRadius()),
         playerPos.x,
         playerPos.y,
         playerPos.z,
         1,
         0.0,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   private void spawnApexCollectionEffect(Level level, SoulApexEntity apex) {
      AABB bounds = apex.getBoundingBox();
      Vec3 center = bounds.getCenter();
      double width = bounds.getXsize() * 0.5;
      double height = bounds.getYsize();

      for (int i = 0; i < 16; i++) {
         double angle = (double)i / 16.0 * Math.PI * 2.0;
         double radius = width + 0.3;
         Vec3 particlePos = center.add(Math.cos(angle) * radius, level.random.nextDouble() * height, Math.sin(angle) * radius);
         Vec3 velocity = new Vec3((level.random.nextDouble() - 0.5) * 0.1, 0.1 + level.random.nextDouble() * 0.15, (level.random.nextDouble() - 0.5) * 0.1);
         MagicManager.spawnParticles(
            level,
            ParticleTypes.SCULK_SOUL,
            particlePos.x,
            particlePos.y,
            particlePos.z,
            1,
            velocity.x,
            velocity.y,
            velocity.z,
            0.0,
            true
         );
      }

      for (int i = 0; i < 8; i++) {
         Vec3 randomPos = center.add(
            (level.random.nextDouble() - 0.5) * width * 1.5, level.random.nextDouble() * height, (level.random.nextDouble() - 0.5) * width * 1.5
         );
         MagicManager.spawnParticles(
            level,
            ParticleTypes.SOUL,
            randomPos.x,
            randomPos.y,
            randomPos.z,
            1,
            (level.random.nextDouble() - 0.5) * 0.08,
            level.random.nextDouble() * 0.12,
            (level.random.nextDouble() - 0.5) * 0.08,
            0.0,
            true
         );
      }
   }

   private void spawnAmbientRadiusEffect(Level level, Player player) {
      Vec3 playerPos = player.position();

      for (int i = 0; i < 32; i++) {
         double angle = level.random.nextDouble() * Math.PI * 2.0;
         double radius = 3.0 + level.random.nextDouble() * 4.0;
         double height = level.random.nextDouble() * 2.5;
         Vec3 particlePos = playerPos.add(Math.cos(angle) * radius, height, Math.sin(angle) * radius);
         Vec3 velocity = new Vec3((level.random.nextDouble() - 0.5) * 0.05, level.random.nextDouble() * 0.08, (level.random.nextDouble() - 0.5) * 0.05);
         if (level.random.nextBoolean()) {
            MagicManager.spawnParticles(
               level,
               ParticleTypes.SMOKE,
               particlePos.x,
               particlePos.y,
               particlePos.z,
               1,
               velocity.x,
               velocity.y,
               velocity.z,
               0.0,
               true
            );
         } else {
            MagicManager.spawnParticles(
               level,
               ParticleTypes.SCULK_SOUL,
               particlePos.x,
               particlePos.y,
               particlePos.z,
               1,
               velocity.x,
               velocity.y,
               velocity.z,
               0.0,
               true
            );
         }
      }

      for (int ix = 0; ix < 8; ix++) {
         double angle = (double)ix / 8.0 * Math.PI * 2.0;
         double radius = 2.5;
         Vec3 ringPos = playerPos.add(Math.cos(angle) * radius, 0.2, Math.sin(angle) * radius);
         MagicManager.spawnParticles(
            level, (ParticleOptions)ModParticle.PHANTOM_WING_FLAME.get(), ringPos.x, ringPos.y, ringPos.z, 1, 0.0, 0.05, 0.0, 0.0, true
         );
      }
   }

   private double getCollectionRadius() {
      return 20.0;
   }

   public List<MutableComponent> getUniqueInfo(int spellLevel, LivingEntity caster) {
      return List.of(
         Component.translatable("ui.traveloptics.collection_radius", new Object[]{Utils.stringTruncation(this.getCollectionRadius(), 2)}),
         Component.literal("§9T.O Magic 'n Extras")
      );
   }
}
