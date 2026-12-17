package com.gametechbc.traveloptics.api.utils;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;

import net.minecraft.core.Holder;

import com.gametechbc.spelllib.item.TreasurePouchItem;
import com.gametechbc.traveloptics.entity.visual.flying_block_visual.TOFlyingBlockVisualEntity;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.mixins.common.LivingEntityAccessor;
import io.redspace.ironsspellbooks.api.util.Utils;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.protocol.game.ClientboundPlayerCombatKillPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.LootParams.Builder;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.entity.PartEntity;
import net.neoforged.neoforge.event.EventHooks;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class TOGeneralUtils {
   private static final Random RANDOM = new Random();

   public static List<MutableComponent> getWetEffectTooltip(int amplifier) {
      float lightningShred = (float)(amplifier + 1) * 5.0F;
      float iceShred = (float)(amplifier + 1) * 5.0F;
      return List.of(
         Component.translatable("ui.traveloptics.applies_wet_amp", new Object[]{amplifier}),
         Component.translatable("ui.traveloptics.lightning_shred", new Object[]{Utils.stringTruncation((double)lightningShred, 2)}),
         Component.translatable("ui.traveloptics.ice_shred", new Object[]{Utils.stringTruncation((double)iceShred, 2)})
      );
   }

   public static List<MutableComponent> buildAquaSpellInfo(@Nullable Integer wetAmp, boolean includeFooter, MutableComponent... coreStats) {
      List<MutableComponent> tooltip = new ArrayList<>(List.of(coreStats));
      if (wetAmp != null) {
         tooltip.addAll(getWetEffectTooltip(wetAmp));
      }

      if (includeFooter) {
         tooltip.add(Component.literal("§9T.O Magic 'n Extras"));
      }

      return tooltip;
   }

   public static List<MutableComponent> getRangedWetEffectTooltip(int minAmp, int maxAmp) {
      float minLightningShred = (float)(minAmp + 1) * 5.0F;
      float maxLightningShred = (float)(maxAmp + 1) * 5.0F;
      float minIceShred = (float)(minAmp + 1) * 5.0F;
      float maxIceShred = (float)(maxAmp + 1) * 5.0F;
      return List.of(
         Component.translatable("ui.traveloptics.applies_wet_amp_range", new Object[]{minAmp, maxAmp}),
         Component.translatable(
            "ui.traveloptics.lightning_shred_range",
            new Object[]{Utils.stringTruncation((double)minLightningShred, 2), Utils.stringTruncation((double)maxLightningShred, 2)}
         ),
         Component.translatable(
            "ui.traveloptics.ice_shred_range", new Object[]{Utils.stringTruncation((double)minIceShred, 2), Utils.stringTruncation((double)maxIceShred, 2)}
         )
      );
   }

   public static List<MutableComponent> buildAquaSpellInfoRanged(int minWetAmp, int maxWetAmp, boolean includeFooter, MutableComponent... coreStats) {
      List<MutableComponent> tooltip = new ArrayList<>(List.of(coreStats));
      tooltip.addAll(getRangedWetEffectTooltip(minWetAmp, maxWetAmp));
      if (includeFooter) {
         tooltip.add(Component.literal("§9T.O Magic 'n Extras"));
      }

      return tooltip;
   }

   public static List<MutableComponent> buildSummonInfo(List<EntityType<?>> entityTypes, boolean isChanceBasedSummon, MutableComponent... coreStats) {
      return buildSummonInfo(entityTypes, isChanceBasedSummon, null, coreStats);
   }

   public static List<MutableComponent> buildSummonInfo(
      List<EntityType<?>> entityTypes, boolean isChanceBasedSummon, @Nullable Integer summonCount, MutableComponent... coreStats
   ) {
      List<MutableComponent> tooltip = new ArrayList<>();
      if (!entityTypes.isEmpty()) {
         List<String> entityNames = entityTypes.stream().map(entityType -> Component.translatable(entityType.getDescriptionId()).getString()).toList();
         MutableComponent header;
         if (isChanceBasedSummon) {
            header = Component.translatable("ui.traveloptics.chance_to_summon");
         } else {
            header = Component.translatable("ui.traveloptics.summon_indicator");
         }

         MutableComponent summonLine = header.append(String.join(", ", entityNames));
         if (summonCount != null) {
            summonLine = summonLine.append(Component.literal(" [").append(summonCount.toString()).append("]"));
         }

         tooltip.add(summonLine);
      }

      tooltip.addAll(List.of(coreStats));
      return tooltip;
   }

   public static void applyFlightBoost(Player player, double boostScale, double targetSpeed, boolean normalizeSpeed, boolean hurtMarked) {
      Vec3 motion = player.getDeltaMovement();
      Vec3 boost = player.getLookAngle().scale(boostScale);
      Vec3 newMotion = motion.add(boost);
      if (normalizeSpeed && newMotion.length() > targetSpeed) {
         newMotion = newMotion.normalize().scale(targetSpeed);
      }

      player.setDeltaMovement(newMotion);
      player.hurtMarked = hurtMarked;
   }

   public static void applyFlightSpeedLimit(Player player, double targetSpeed, boolean normalizeSpeed, boolean hurtMarked) {
      Vec3 motion = player.getDeltaMovement();
      if (normalizeSpeed && motion.length() > targetSpeed) {
         motion = motion.normalize().scale(targetSpeed);
      }

      player.setDeltaMovement(motion);
      player.hurtMarked = hurtMarked;
   }

   public static void notifyPlayersInRange(Entity source, Component message, double radius) {
      if (!source.level().isClientSide) {
         source.level()
            .getEntitiesOfClass(ServerPlayer.class, source.getBoundingBox().inflate(radius))
            .forEach(player -> player.connection.send(new ClientboundSetActionBarTextPacket(message)));
      }
   }

   public static boolean isPlayerActuallyBlocking(LivingEntity target, LivingEntity attacker) {
      if (target instanceof Player player && player.isBlocking()) {
         Vec3 playerLookAngle = player.getLookAngle();
         Vec3 attackDirection = attacker.position().subtract(player.position()).normalize();
         double dotProduct = playerLookAngle.dot(attackDirection);
         return dotProduct > -0.3;
      }

      return false;
   }

   public boolean isAlly(LivingEntity owner, LivingEntity target) {
      return owner.getTeam() != null && owner.getTeam().isAlliedTo(target.getTeam());
   }

   public boolean isTamed(LivingEntity target) {
      return target instanceof TamableAnimal tamableAnimal ? tamableAnimal.isTame() : false;
   }

   public static Vector3f hexToVector3f(String hexColor) {
      String cleanHex = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;
      int rgb = Integer.parseInt(cleanHex, 16);
      float red = (float)(rgb >> 16 & 0xFF) / 255.0F;
      float green = (float)(rgb >> 8 & 0xFF) / 255.0F;
      float blue = (float)(rgb & 0xFF) / 255.0F;
      return new Vector3f(red, green, blue);
   }

   public static Vector3f hexToVector3f(int hexColor) {
      float red = (float)(hexColor >> 16 & 0xFF) / 255.0F;
      float green = (float)(hexColor >> 8 & 0xFF) / 255.0F;
      float blue = (float)(hexColor & 0xFF) / 255.0F;
      return new Vector3f(red, green, blue);
   }

   public static int[] hexToRGB255(String hexColor) {
      String cleanHex = hexColor.startsWith("#") ? hexColor.substring(1) : hexColor;
      int rgb = Integer.parseInt(cleanHex, 16);
      int red = rgb >> 16 & 0xFF;
      int green = rgb >> 8 & 0xFF;
      int blue = rgb & 0xFF;
      return new int[]{red, green, blue};
   }

   public static int[] hexToRGB255(int hexColor) {
      int red = hexColor >> 16 & 0xFF;
      int green = hexColor >> 8 & 0xFF;
      int blue = hexColor & 0xFF;
      return new int[]{red, green, blue};
   }

   public static int hexToRed(String hexColor) {
      return hexToRGB255(hexColor)[0];
   }

   public static int hexToGreen(String hexColor) {
      return hexToRGB255(hexColor)[1];
   }

   public static int hexToBlue(String hexColor) {
      return hexToRGB255(hexColor)[2];
   }

   public static int vector3fToRGB(Vector3f color) {
      int r = (int)(Math.max(0.0F, Math.min(1.0F, color.x)) * 255.0F);
      int g = (int)(Math.max(0.0F, Math.min(1.0F, color.y)) * 255.0F);
      int b = (int)(Math.max(0.0F, Math.min(1.0F, color.z)) * 255.0F);
      return r << 16 | g << 8 | b;
   }

   public static int rgbToARGB(int rgbColor, float alphaPercent) {
      int alpha = (int)(Math.max(0.0F, Math.min(1.0F, alphaPercent)) * 255.0F);
      return alpha << 24 | rgbColor & 16777215;
   }

   public static void doMobBreakSuffocatingBlocks(LivingEntity entity) {
      doMobBreakSuffocatingBlocks(entity, Vec3.ZERO);
   }

   public static void doMobBreakSuffocatingBlocks(LivingEntity entity, Vec3 offset) {
      if (entity.level().getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_MOBGRIEFING)) {
         int l = Mth.floor(entity.getBbWidth() / 2.0F + 1.0F);
         int i1 = Mth.ceil(entity.getBbHeight());
         Vec3i o = new Vec3i(Math.round((float)offset.x), Math.round((float)offset.y), Math.round((float)offset.z));

         for (BlockPos blockpos : BlockPos.betweenClosed(
            entity.getBlockX() - l + o.getX(),
            entity.getBlockY() + o.getY(),
            entity.getBlockZ() - l + o.getZ(),
            entity.getBlockX() + l + o.getX(),
            entity.getBlockY() + i1 + o.getY(),
            entity.getBlockZ() + l + o.getZ()
         )) {
            BlockState blockstate = entity.level().getBlockState(blockpos);
            if (!blockstate.is(Blocks.BEDROCK)
               && !blockstate.is(Blocks.BARRIER)
               && !blockstate.is(Blocks.COMMAND_BLOCK)
               && blockstate.canEntityDestroy(entity.level(), blockpos, entity)
               && EventHooks.onEntityDestroyBlock(entity, blockpos, blockstate)
               && entity.level().destroyBlock(blockpos, true, entity)) {
               entity.level().levelEvent(null, 1022, entity.blockPosition(), 0);
            }
         }
      }
   }

   public static void applyHovering(Entity entity, double baseHoverHeight, double motionSpeed, double deadzone, boolean hurtMarked) {
      BlockPos groundPos = entity.blockPosition().below();

      while (entity.level().isEmptyBlock(groundPos) && groundPos.getY() > entity.level().getMinBuildHeight()) {
         groundPos = groundPos.below();
      }

      double groundHeight = (double)(groundPos.getY() + 1);
      double targetHoverHeight = groundHeight + baseHoverHeight;
      double currentY = entity.getY();
      double deltaY = targetHoverHeight - currentY;
      if (Math.abs(deltaY) > deadzone) {
         Vec3 motion = entity.getDeltaMovement();
         entity.setDeltaMovement(motion.x, deltaY * motionSpeed, motion.z);
      }

      entity.hurtMarked = hurtMarked;
      entity.fallDistance = 0.0F;
      entity.setOnGround(false);
   }

   public static float getSpellPowerScaling(@Nullable LivingEntity sourceEntity, Holder<Attribute> attributeStat) {
      return getSpellPowerScaling(sourceEntity, null, attributeStat);
   }

   public static float getSpellPowerScaling(@Nullable LivingEntity sourceEntity, Holder<Attribute> mainStat, Holder<Attribute> subStat) {
      double base = 1.0;
      double sub = 1.0;
      if (sourceEntity != null) {
         if (mainStat != null) {
            base = sourceEntity.getAttributeValue(mainStat);
         }

         if (subStat != null) {
            sub = sourceEntity.getAttributeValue(subStat);
         }
      }

      return (float)(base * sub);
   }

   public static float getCombinedSpellPowerScaling(@Nullable LivingEntity sourceEntity, Holder<Attribute>... stats) {
      if (sourceEntity == null) {
         return 1.0F;
      } else {
         double combined = 1.0;

         for (Holder<Attribute> stat : stats) {
            if (stat != null) {
               combined *= sourceEntity.getAttributeValue(stat);
            }
         }

         return (float)combined;
      }
   }

   public static Quaternionf quatFromRotationXYZ(float x, float y, float z, boolean degrees) {
      if (degrees) {
         x *= (float) (Math.PI / 180.0);
         y *= (float) (Math.PI / 180.0);
         z *= (float) (Math.PI / 180.0);
      }

      return new Quaternionf().rotationXYZ(x, y, z);
   }

   public static void forcePlayerDie(ServerPlayer player, DamageSource source) {
      if (!player.isRemoved()) {
         if (!player.isDeadOrDying()) {
            if (!player.level().isClientSide) {
               player.setHealth(0.0F);
               Entity killer = source.getEntity();
               LivingEntity killCredit = player.getKillCredit();
               int deathScore = ((LivingEntityAccessor)player).getDeathScore();
               if (deathScore >= 0 && killCredit != null) {
                  killCredit.awardKillScore(player, deathScore, source);
               }

               if (player.isSleeping()) {
                  player.stopSleeping();
               }

               ((LivingEntityAccessor)player).setDead(true);
               player.setHealth(0.0F);
               player.getCombatTracker().recheckStatus();
               Component deathMessage = player.getCombatTracker().getDeathMessage();
               player.connection.send(new ClientboundPlayerCombatKillPacket(player.getId(), deathMessage));
               if (player.level().getGameRules().getBoolean(GameRules.RULE_SHOWDEATHMESSAGES)) {
                  player.server.getPlayerList().broadcastSystemMessage(deathMessage, false);
               }

               if (player.level() instanceof ServerLevel serverLevel) {
                  if (killer == null || killer.killedEntity(serverLevel, player)) {
                     player.gameEvent(GameEvent.ENTITY_DIE);
                  }

                  player.level().broadcastEntityEvent(player, (byte)3);
               }

               player.setPose(Pose.DYING);
               if (!player.isSpectator()) {
                  ((LivingEntityAccessor)player).invokeDropAllDeathLoot((ServerLevel)player.level(), source);
               }

               player.setDeltaMovement(
                  (double)(-Mth.cos((player.getHurtDir() + player.getYRot()) * (float) (Math.PI / 180.0)) * 0.1F),
                  0.1,
                  (double)(-Mth.sin((player.getHurtDir() + player.getYRot()) * (float) (Math.PI / 180.0)) * 0.1F)
               );
               player.awardStat(Stats.DEATHS);
               player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
               player.resetStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
               player.clearFire();
               player.setSharedFlagOnFire(false);
               player.setLastDeathLocation(Optional.of(GlobalPos.of(player.level().dimension(), player.blockPosition())));
            }
         }
      }
   }

   public static boolean forceDiscardEntity(Entity entity) {
      if (entity != null && !entity.level().isClientSide) {
         Entity target = entity instanceof PartEntity<?> part ? part.getParent() : entity;
         if (target == null || target instanceof Player) {
            return false;
         } else if (target.isRemoved()) {
            return true;
         } else {
            try {
               target.remove(RemovalReason.DISCARDED);
            } catch (Throwable var3) {
            }

            target.setRemoved(RemovalReason.DISCARDED);
            return target.isRemoved();
         }
      } else {
         return false;
      }
   }

   public static void grantLootInPouch(ServerPlayer player, ResourceLocation table, Component pouchName) {
      if (table != null) {
         ServerLevel level = player.serverLevel();
         LootTable lootTable = level.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, table));
         if (lootTable != LootTable.EMPTY) {
            LootParams params = new Builder(level)
               .withParameter(LootContextParams.ORIGIN, player.position())
               .withParameter(LootContextParams.THIS_ENTITY, player)
               .withLuck(player.getLuck())
               .create(LootContextParamSets.CHEST);
            List<ItemStack> loot = lootTable.getRandomItems(params);
            if (!loot.isEmpty()) {
               ItemStack pouch = TreasurePouchItem.create(pouchName, loot);
               if (!player.getInventory().add(pouch)) {
                  player.drop(pouch, false, false);
               }
            }
         }
      }
   }

   public static void spawnFlyingBlockBurst(
      Level level,
      Vec3 center,
      int count,
      double spawnRadius,
      double horizontalBaseSpeed,
      double verticalBaseSpeed,
      int minLifespan,
      int maxLifespan,
      boolean playSound,
      int particleCount,
      int bounceCount
   ) {
      if (!level.isClientSide) {
         List<BlockState> nearbyBlocks = new ArrayList<>();
         BlockPos centerPos = BlockPos.containing(center);
         int scanRange = Math.max(2, (int)spawnRadius);

         for (int x = -scanRange; x <= scanRange; x++) {
            for (int z = -scanRange; z <= scanRange; z++) {
               BlockPos checkPos = centerPos.offset(x, -1, z);
               BlockState blockState = level.getBlockState(checkPos);
               if (!blockState.isAir() && !blockState.liquid()) {
                  nearbyBlocks.add(blockState);
               }
            }
         }

         if (!nearbyBlocks.isEmpty()) {
            for (int i = 0; i < count; i++) {
               BlockState randomBlock = nearbyBlocks.get(RANDOM.nextInt(nearbyBlocks.size()));
               int lifespan = Mth.nextInt(level.random, minLifespan, maxLifespan);
               TOFlyingBlockVisualEntity flyingBlock = new TOFlyingBlockVisualEntity(
                  (EntityType<?>)TravelopticsEntities.FLYING_BLOCK.get(), level, lifespan, randomBlock, playSound, particleCount, bounceCount
               );
               double angle = RANDOM.nextDouble() * 2.0 * Math.PI;
               double dist = 0.5 + RANDOM.nextDouble() * spawnRadius;
               double spawnX = center.x + Math.cos(angle) * dist;
               double spawnY = center.y + 0.3 + RANDOM.nextDouble() * 0.5;
               double spawnZ = center.z + Math.sin(angle) * dist;
               flyingBlock.setPos(spawnX, spawnY, spawnZ);
               double velX = Math.cos(angle) * (horizontalBaseSpeed + RANDOM.nextDouble() * horizontalBaseSpeed * 0.5) + (RANDOM.nextDouble() - 0.5) * 0.15;
               double velY = verticalBaseSpeed + RANDOM.nextDouble() * verticalBaseSpeed * 0.5;
               double velZ = Math.sin(angle) * (horizontalBaseSpeed + RANDOM.nextDouble() * horizontalBaseSpeed * 0.5) + (RANDOM.nextDouble() - 0.5) * 0.15;
               flyingBlock.setDeltaMovement(velX, velY, velZ);
               level.addFreshEntity(flyingBlock);
            }
         }
      }
   }
}
