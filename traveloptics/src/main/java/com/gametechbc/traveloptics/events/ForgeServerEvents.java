package com.gametechbc.traveloptics.events;

import net.minecraft.core.Holder;

import com.gametechbc.spelllib.events.SpellCritEvent.Pre;
import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionData;
import com.gametechbc.traveloptics.api.capability.PlayerStoryProgressionProvider;
import com.gametechbc.traveloptics.api.entity.IDamageCappedEntity;
import com.gametechbc.traveloptics.api.utils.ILeftClick;
import com.gametechbc.traveloptics.api.utils.TOArmorUtils;
import com.gametechbc.traveloptics.api.utils.TOCapabilityHelper;
import com.gametechbc.traveloptics.data_manager.StormlineManager;
import com.gametechbc.traveloptics.effects.AbyssalStrikeEffect;
import com.gametechbc.traveloptics.effects.FloodgateEffect;
import com.gametechbc.traveloptics.effects.lingering_strain.LingeringStrainHandler;
import com.gametechbc.traveloptics.elemental_interactions.ChlorosisReaction;
import com.gametechbc.traveloptics.elemental_interactions.CryostormReaction;
import com.gametechbc.traveloptics.elemental_interactions.HydrochargeReaction;
import com.gametechbc.traveloptics.entity.extended_projectiles.extended_wave.ExtendedWaveEntity;
import com.gametechbc.traveloptics.entity.projectiles.overflow.BrinePoolEntity;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsEffects;
import com.gametechbc.traveloptics.init.TravelopticsEntities;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsMessages;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.armor.DeeplingMageArmorItem;
import com.gametechbc.traveloptics.item.armor.RiptideSovereignArmorItem;
import com.gametechbc.traveloptics.item.armor.TectonicCrestArmorItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionLevelThreeItem;
import com.gametechbc.traveloptics.item.bossweapon.gauntletofextinction.GauntletOfExtinctionLevelTwoItem;
import com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon.LamentOfTheMoonItem;
import com.gametechbc.traveloptics.item.curios.NecklaceOfTriluneAccord;
import com.gametechbc.traveloptics.network.MessageSwingArm;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.gametechbc.traveloptics.util.TravelopticsEffectBypass;
import com.gametechbc.traveloptics.util.TravelopticsTags;
import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.alexmodguy.alexscaves.server.entity.ACEntityRegistry;
import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity;
import com.github.alexmodguy.alexscaves.server.entity.item.DinosaurSpiritEntity.DinosaurType;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.events.SpellOnCastEvent;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.registry.SchoolRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import io.redspace.ironsspellbooks.api.spells.SchoolType;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.item.weapons.StaffItem;
import io.redspace.ironsspellbooks.registries.ItemRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Expired;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent.Remove;
import net.neoforged.neoforge.event.entity.living.FinalizeSpawnEvent;
import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteract;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.EntityInteractSpecific;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.bus.api.EventPriority;
import io.redspace.ironsspellbooks.entity.mobs.IMagicSummon;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.bus.api.SubscribeEvent;

import net.neoforged.fml.common.EventBusSubscriber;
import top.theillusivec4.curios.api.CuriosApi;

@EventBusSubscriber(
   modid = "traveloptics"
)
public class ForgeServerEvents {
   private static final Map<UUID, Long> dinosaurSpiritCooldownMap = new HashMap<>();
   private static final int DINOSAUR_SPIRIT_COOLDOWN_TICKS = 50;

   @SubscribeEvent
   public static void handleResistanceAttributesOnSpawn(FinalizeSpawnEvent event) {
      Mob mob = event.getEntity();
      if (mob.getType().is(TravelopticsTags.ELEMENT_FIRE)) {
         setIfNonNull(mob, TravelopticsAttributes.AQUA_MAGIC_RESIST, 0.5);
      }
   }

   private static void setIfNonNull(LivingEntity mob, Holder<Attribute> attribute, double value) {
      AttributeInstance instance = mob.getAttributes().getInstance(attribute);
      if (instance != null) {
         instance.setBaseValue(value);
      }
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
         TOCapabilityHelper.consumeFallImmunity(player);
         PlayerStoryProgressionProvider.of(player).ifPresent(data -> data.syncToPlayer(player));
         TravelopticsEffectBypass.runWithBypass(() -> {
            player.removeEffect(TravelopticsEffects.ZAEVORATH_DEVOUR);
            player.removeEffect(TravelopticsEffects.FROZEN_SIGHT);
            player.removeEffect(TravelopticsEffects.OVERLOADED_EFFECT);
            player.removeEffect(TravelopticsEffects.CASTING);
            player.removeEffect(TravelopticsEffects.AERIAL_COLLAPSE_HELPER);
            player.removeEffect(TravelopticsEffects.THIRD_PERSON_SWITCH);
         });
      }
   }

   @SubscribeEvent
   public static void onPlayerRespawn(PlayerRespawnEvent event) {
      if (event.getEntity() instanceof ServerPlayer player && !player.level().isClientSide()) {
         PlayerStoryProgressionProvider.of(player).ifPresent(data -> data.syncToPlayer(player));
      }
   }

   @SubscribeEvent
   public static void onLivingFall(LivingFallEvent event) {
      LivingEntity entity = event.getEntity();
      if (entity.hasEffect(TravelopticsEffects.CRIMSON_DESCEND)) {
         event.setCanceled(true);
      }

      if (entity instanceof ServerPlayer player && TOCapabilityHelper.consumeFallImmunity(player)) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onCriticalHit(CriticalHitEvent event) {
      ItemStack weapon = event.getEntity().getMainHandItem();
      if (!weapon.isEmpty() && event.getTarget() instanceof LivingEntity livingEntity) {
         Set<Item> validWeapons = Set.of(
            (Item)TravelopticsItems.THE_OBLITERATOR.get(),
            (Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_ONE.get(),
            (Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_TWO.get(),
            (Item)TravelopticsItems.THE_OBLITERATOR_LEVEL_THREE.get()
         );
         if (validWeapons.contains(weapon.getItem())) {
            if (livingEntity.hasEffect(ModEffect.EFFECTABYSSAL_CURSE)) {
               event.setCriticalHit(true);
            }

            event.setDamageMultiplier(2.0F);
         }
      }
   }

   @SubscribeEvent
   public static void offFieldDinosaurSpirit(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof Player player) {
         ItemStack var15 = player.getMainHandItem();
         ItemStack offHand = player.getOffhandItem();
         if (!(var15.getItem() instanceof GauntletOfExtinctionItem) && !(offHand.getItem() instanceof GauntletOfExtinctionItem)) {
            boolean hasLevel2Weapon = player.getInventory()
               .items
               .subList(0, 9)
               .stream()
               .anyMatch(stack -> stack.getItem() instanceof GauntletOfExtinctionLevelTwoItem);
            boolean hasLevel3Weapon = player.getInventory()
               .items
               .subList(0, 9)
               .stream()
               .anyMatch(stack -> stack.getItem() instanceof GauntletOfExtinctionLevelThreeItem);
            if (hasLevel2Weapon || hasLevel3Weapon) {
               long currentTick = player.level().getGameTime();
               UUID playerUUID = player.getUUID();
               if (!dinosaurSpiritCooldownMap.containsKey(playerUUID) || currentTick - dinosaurSpiritCooldownMap.get(playerUUID) >= 50L) {
                  dinosaurSpiritCooldownMap.put(playerUUID, currentTick);
                  LivingEntity hurtEntity = event.getEntity();
                  DinosaurSpiritEntity dinosaurSpirit = (DinosaurSpiritEntity)((EntityType)ACEntityRegistry.DINOSAUR_SPIRIT.get()).create(player.level());
                  if (dinosaurSpirit != null) {
                     Vec3 midpoint = player.position().add(hurtEntity.position()).scale(0.5);
                     dinosaurSpirit.setPos(midpoint.x, player.getY() + 1.0, midpoint.z);
                     dinosaurSpirit.setDinosaurType(DinosaurType.TREMORSAURUS);
                     dinosaurSpirit.setPlayerUUID(player.getUUID());
                     dinosaurSpirit.setAttackingEntityId(hurtEntity.getId());
                     dinosaurSpirit.lookAt(Anchor.EYES, hurtEntity.getEyePosition());
                     dinosaurSpirit.setDelaySpawn(5);
                     player.level().addFreshEntity(dinosaurSpirit);
                     int amplifier = 3;
                     if (hasLevel3Weapon) {
                        double attackDamage = player.getAttributeValue(Attributes.ATTACK_DAMAGE);
                        amplifier = (int)(attackDamage * 0.5);
                     }

                     player.addEffect(new MobEffectInstance(TravelopticsEffects.SPIRIT_DAMAGE_HELPER, 12, amplifier, false, false, false));
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void applyClimbOnCurio(EntityTickEvent.Post event) {
      if (!(event.getEntity() instanceof LivingEntity livingEntity)) {
         return;
      }
      boolean hasClimbingCurio = CuriosApi.getCuriosInventory(livingEntity)
         .map(curios -> !curios.findCurios(item -> item != null && item.is((Item)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get())).isEmpty())
         .orElse(false);
      if (hasClimbingCurio && livingEntity.hasEffect(MobEffectRegistry.SPIDER_ASPECT)) {
         doWallClimb(livingEntity);
      }
   }

   private static void doWallClimb(LivingEntity entity) {
      Vec3 motion = entity.getDeltaMovement();
      if (entity.horizontalCollision && !entity.onGround()) {
         entity.setDeltaMovement(motion.x, 0.2, motion.z);
         entity.fallDistance = 0.0F;
      }
   }

   @SubscribeEvent
   public static void onLivingAttack(LivingIncomingDamageEvent event) {
      if (event.getSource().getEntity() instanceof LivingEntity attacker
         && attacker.hasEffect(MobEffectRegistry.SPIDER_ASPECT)
         && CuriosApi.getCuriosInventory(attacker)
            .map(curios -> !curios.findCurios(item -> item != null && item.is((Item)TravelopticsItems.SIGIL_OF_THE_SPIDER_SORCERER.get())).isEmpty())
            .orElse(false)) {
         Entity targetEntity = event.getEntity();
         if (targetEntity instanceof LivingEntity target && (double)attacker.getRandom().nextFloat() < 0.5) {
            target.addEffect(new MobEffectInstance(MobEffects.POISON, 60, 0));
         }
      }
   }

   @SubscribeEvent
   public static void onEffectRemoval(Remove event) {
      MobEffectInstance effectInstance = event.getEffectInstance();
      if (effectInstance != null) {
         Holder<MobEffect> effect = effectInstance.getEffect();
         if (!TravelopticsEffectBypass.isBypassActive()
            && (
               effect == TravelopticsEffects.FROZEN_SIGHT.get()
                  || effect == TravelopticsEffects.OVERLOADED_EFFECT.get()
                  || effect == TravelopticsEffects.CASTING.get()
                  || effect == TravelopticsEffects.AERIAL_COLLAPSE_HELPER.get()
                  || effect == TravelopticsEffects.THIRD_PERSON_SWITCH.get()
                  || effect == TravelopticsEffects.ZAEVORATH_DEVOUR.get()
            )) {
            event.setCanceled(true);
         }
      }
   }

   @SubscribeEvent
   public static void onEffectExpire(Expired event) {
      MobEffectInstance effectInstance = event.getEffectInstance();
      if (effectInstance != null && effectInstance.getEffect() == TravelopticsEffects.ZAEVORATH_DEVOUR.get()) {
         LivingEntity entity = event.getEntity();
         entity.setOnGround(entity.onGround());
      }
   }

   @SubscribeEvent
   public static void onLivingHurt(LivingIncomingDamageEvent event) {
      LivingEntity entity = event.getEntity();
      Level level = entity.level();
      Entity attacker = event.getSource().getEntity();
      if (entity.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)) {
         event.setCanceled(true);
      }

      if (entity.hasEffect(TravelopticsEffects.FLOODGATE_EFFECT)) {
         float originalDamage = event.getAmount();
         float modifiedDamage = FloodgateEffect.applyDamageCap(entity, originalDamage);
         event.setAmount(modifiedDamage);
         if (originalDamage > modifiedDamage && !level.isClientSide) {
            int waveCount = 6;
            double radius = 2.0;
            int lifespan = 10;
            int amplifier = entity.getEffect(TravelopticsEffects.FLOODGATE_EFFECT).getAmplifier();
            Vec3 entityPos = entity.position();

            for (int i = 0; i < waveCount; i++) {
               double angle = (Math.PI * 2) * (double)i / (double)waveCount;
               double dx = Math.cos(angle) * radius;
               double dz = Math.sin(angle) * radius;
               Vec3 wavePos = entityPos.add(dx, 0.0, dz);
               ExtendedWaveEntity waveEntity = new ExtendedWaveEntity(level, entity);
               waveEntity.setPos(wavePos.x, wavePos.y, wavePos.z);
               waveEntity.setLifespan(lifespan);
               waveEntity.setDamageAmount((float)amplifier);
               float rotation = (float)Math.toDegrees(angle) - 90.0F;
               waveEntity.setYRot(rotation);
               level.addFreshEntity(waveEntity);
            }
         }
      }

      if (entity instanceof Player player
         && TOArmorUtils.isWearingFullSet(player, DeeplingMageArmorItem.class)
         && event.getSource().getEntity() != null
         && event.getSource().getEntity().getType() == ACEntityRegistry.HULLBREAKER.get()) {
         event.setAmount(event.getAmount() * 0.7F);
      }

      if (entity.hasEffect(TravelopticsEffects.WET) && attacker instanceof LivingEntity caster) {
         if (event.getSource().is(ISSDamageTypes.LIGHTNING_MAGIC) && HydrochargeReaction.hasHydrochargeEnabled(caster)) {
            HydrochargeReaction.triggerWetChainLightning(level, caster, entity);
         }

         if (event.getSource().is(ISSDamageTypes.ICE_MAGIC) && CryostormReaction.hasCryostormEnabled(caster)) {
            CryostormReaction.triggerWetBlizzard(level, caster, entity);
         }

         if (event.getSource().is(ISSDamageTypes.NATURE_MAGIC) && ChlorosisReaction.hasChlorosisEnabled(caster)) {
            ChlorosisReaction.triggerChlorosis(level, caster, entity);
         }
      }

      if (attacker instanceof Player player) {
         if (RiptideSovereignArmorItem.isWearingFullSet(player)) {
            ItemStack chestplate = player.getItemBySlot(EquipmentSlot.CHEST);
            if (event.getSource().is(TravelopticsDamageTypes.AQUA_MAGIC)) {
               float multiplier = StormlineManager.getAquaDamageMultiplier(chestplate);
               event.setAmount(event.getAmount() * multiplier);
               RiptideSovereignArmorItem.onPlayerDealAquaDamage(player, chestplate);
            }

            if (event.getSource().is(ISSDamageTypes.LIGHTNING_MAGIC)) {
               float multiplier = StormlineManager.getLightningDamageMultiplier(chestplate);
               event.setAmount(event.getAmount() * multiplier);
               RiptideSovereignArmorItem.onPlayerDealLightningDamage(player, chestplate);
            }
         }

         for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack invStack = player.getInventory().getItem(i);
            if (invStack.getItem() instanceof LamentOfTheMoonItem weapon) {
               weapon.onSpellDamageDealt(player, invStack, event.getSource(), event.getAmount());
               break;
            }
         }
      }

      if (entity instanceof Player player) {
         ItemStack chestplatex = player.getItemBySlot(EquipmentSlot.CHEST);
         float damageAmount = event.getAmount();
         if (RiptideSovereignArmorItem.isWearingFullSet(player)) {
            RiptideSovereignArmorItem.onPlayerTakeDamage(player, chestplatex, attacker);
         }

         if (TectonicCrestArmorItem.isWearingFullSet(player)) {
            TectonicCrestArmorItem.onPlayerTakeDamage(player, chestplatex, damageAmount);
         }
      }

      if (attacker instanceof LivingEntity caster) {
         NecklaceOfTriluneAccord.onSpellDamageDealt(caster, event.getSource());
      }

      if (event.getSource().getEntity() instanceof Player player) {
         float abyssalMultiplier = AbyssalStrikeEffect.onMeleeHit(player, event.getEntity(), event.getSource());
         if (abyssalMultiplier != 1.0F) {
            event.setAmount(event.getAmount() * abyssalMultiplier);
         }
      }
   }

   @SubscribeEvent(
      priority = EventPriority.LOWEST
   )
   public static void onlyForDamageCap(LivingIncomingDamageEvent event) {
      if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
         if (event.getEntity() instanceof IDamageCappedEntity capped) {
            float cap = capped.getDamageCap(event.getSource());
            if (cap > 0.0F && event.getAmount() > cap) {
               event.setAmount(cap);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLivingDeath(LivingDeathEvent event) {
      LivingEntity killed = event.getEntity();
      if (!killed.level().isClientSide && killed.getType() == TravelopticsEntities.NIGHTWARDEN_BOSS.get()) {
         ResourceLocation key = EntityType.getKey(killed.getType());
         AABB searchBox = killed.getBoundingBox().inflate(64.0);

         for (ServerPlayer player : killed.level().getEntitiesOfClass(ServerPlayer.class, searchBox)) {
            PlayerStoryProgressionProvider.of(player).ifPresent(data -> {
               if (!data.hasKilledEntity(key)) {
                  Component message = Component.translatable("entity.traveloptics.dialogue.fading_mage.nightwarden_defeated");
                  TravelopticsMessages.sendDialogue(player, "traveloptics:storyteller", message, 200);
                  data.markEntityKilled(key);
                  data.syncToPlayer(player);
               }
            });
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerTick(PlayerTickEvent.Post event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         PlayerStoryProgressionProvider.of(player).ifPresent(PlayerStoryProgressionData::tickCooldowns);
         LingeringStrainHandler.tickPendingStrain(player);
      }
   }

   @SubscribeEvent
   public static void onSpellCrit(Pre event) {
      LivingEntity caster = event.getCaster();
      LivingEntity target = event.getTarget();
      if (caster != null && caster.hasEffect(TravelopticsEffects.ABYSSAL_STRIKE)) {
         event.addCritChance(0.3);
         if (target != null && target.hasEffect(ModEffect.EFFECTABYSSAL_CURSE)) {
            event.addCritDamage(0.5);
         }
      }
   }

   @SubscribeEvent
   public static void onSpellPreCast(SpellPreCastEvent event) {
      Player player = event.getEntity();
      if (player == null) {
         return;
      }
      AbstractSpell counterspell = SpellRegistry.COUNTERSPELL_SPELL.get();
      String counterspellId = counterspell == null ? null : counterspell.getSpellId();
      String spellId = event.getSpellId();
      if (player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)
         && spellId != null
         && !spellId.equals(counterspellId)) {
         event.setCanceled(true);
         if (!player.level().isClientSide()) {
            player.displayClientMessage(Component.translatable("entity.traveloptics.message.zaevorath.devour.spell_disabled").withStyle(ChatFormatting.RED), true);
         }
      }
   }

   @SubscribeEvent
   public static void onSpellCast(SpellOnCastEvent event) {
      Player player = event.getEntity();
      SchoolType schoolType = event.getSchoolType();
      SchoolType lightning = SchoolRegistry.LIGHTNING.get();
      if (player == null || schoolType == null || lightning == null || !schoolType.equals(lightning)) {
         return;
      }
      AABB searchBox = player.getBoundingBox().inflate(0.5);

      for (BrinePoolEntity pool : player.level()
         .getEntitiesOfClass(BrinePoolEntity.class, searchBox, poolx -> poolx.getOwnerUUID() != null && poolx.getOwnerUUID().equals(player.getUUID()))) {
         if (!pool.isElectrified() && pool.getStage() >= 1) {
            pool.setElectrified(true);
         }
      }
   }

   @SubscribeEvent
   public static void onBlockPlace(EntityPlaceEvent event) {
      if (event.getEntity() instanceof Player player && !player.getAbilities().instabuild) {
         Level level = (Level)event.getLevel();
         BlockPos pos = event.getPos();
         if (isProtectedByZaevorath(level, pos)) {
            event.setCanceled(true);
            if (!level.isClientSide) {
               player.displayClientMessage(Component.translatable("entity.traveloptics.message.zaevorath.no_block_placing").withStyle(ChatFormatting.RED), true);
               if (player instanceof ServerPlayer serverPlayer) {
                  serverPlayer.containerMenu.sendAllDataToRemote();
               }
            }

            return;
         }

         if (isProtectedByNightwarden(level, pos)) {
            event.setCanceled(true);
            if (!level.isClientSide) {
               player.displayClientMessage(Component.translatable("entity.traveloptics.message.nightwarden.no_block_placing").withStyle(ChatFormatting.RED), true);
               if (player instanceof ServerPlayer serverPlayer) {
                  serverPlayer.containerMenu.sendAllDataToRemote();
               }
            }
         }

         return;
      }
   }

   @SubscribeEvent
   public static void onBlockBreak(BreakEvent event) {
      Player player = event.getPlayer();
      if (player != null && !player.getAbilities().instabuild) {
         Level level = (Level)event.getLevel();
         BlockPos pos = event.getPos();
         if (isProtectedByZaevorath(level, pos)) {
            event.setCanceled(true);
            if (!level.isClientSide) {
               player.displayClientMessage(Component.translatable("entity.traveloptics.message.zaevorath.no_block_breaking").withStyle(ChatFormatting.RED), true);
            }
         } else {
            if (isProtectedByNightwarden(level, pos)) {
               event.setCanceled(true);
               if (!level.isClientSide) {
                  player.displayClientMessage(Component.translatable("entity.traveloptics.message.nightwarden.no_block_breaking").withStyle(ChatFormatting.RED), true);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onRightClickFirework(RightClickItem event) {
      Player player = event.getEntity();
      ItemStack itemStack = event.getItemStack();
      if (itemStack.is(Items.FIREWORK_ROCKET) && player.isFallFlying()) {
         ItemStack chestplate = player.getInventory().getArmor(2);
         if (!chestplate.isEmpty() && chestplate.getItem() == TravelopticsItems.MECHANIZED_EXOSKELETON_ARMOR_CHESTPLATE.get()) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("item.traveloptics.mechanized_exoskeleton.jetpack.firework_warning").withStyle(ChatFormatting.RED), true);
            player.level()
               .playSound(
                  null,
                  player.getX(),
                  player.getY(),
                  player.getZ(),
                  (SoundEvent)TravelopticsSounds.JETPACK_WARNING.get(),
                  SoundSource.PLAYERS,
                  0.6F,
                  0.7F
               );
         }
      }

      if (itemStack.is(Items.FIREWORK_ROCKET) && player.isFallFlying()) {
         ItemStack chestplate = player.getInventory().getArmor(2);
         if (!chestplate.isEmpty() && chestplate.getItem() == TravelopticsItems.FORLORN_HARBINGER_ARMOR_ROBE.get()) {
            event.setCanceled(true);
            player.displayClientMessage(Component.translatable("item.traveloptics.wings.firework_warning").withStyle(ChatFormatting.RED), true);
            player.level()
               .playSound(
                  null, player.getX(), player.getY(), player.getZ(), (SoundEvent)ACSoundRegistry.VESPER_IDLE.get(), SoundSource.PLAYERS, 0.6F, 0.8F
               );
         }
      }
   }

   @SubscribeEvent
   public static void onPlayerInteract(LeftClickEmpty event) {
      boolean flag = false;
      ItemStack leftItem = event.getEntity().getOffhandItem();
      ItemStack rightItem = event.getEntity().getMainHandItem();
      if (!event.getEntity().hasEffect(ModEffect.EFFECTSTUN)) {
         if (leftItem.getItem() instanceof ILeftClick) {
            ((ILeftClick)leftItem.getItem()).onLeftClick(leftItem, event.getEntity());
            flag = true;
         }

         if (rightItem.getItem() instanceof ILeftClick) {
            ((ILeftClick)rightItem.getItem()).onLeftClick(rightItem, event.getEntity());
            flag = true;
         }

         if (event.getLevel().isClientSide && flag) {
            TravelopticsMessages.sendMSGToServer(MessageSwingArm.INSTANCE);
         }
      }
   }

   @SubscribeEvent
   public static void onZaevorathRightClickBlock(RightClickBlock event) {
      handleZaevorathInteraction(event);
   }

   @SubscribeEvent
   public static void onZaevorathRightClickItem(RightClickItem event) {
      handleZaevorathInteraction(event);
   }

   @SubscribeEvent
   public static void onZaevorathLeftClickBlock(LeftClickBlock event) {
      handleZaevorathInteraction(event);
   }

   @SubscribeEvent
   public static void onZaevorathEntityInteract(EntityInteract event) {
      handleZaevorathInteraction(event);
   }

   @SubscribeEvent
   public static void onZaevorathEntityInteractSpecific(EntityInteractSpecific event) {
      handleZaevorathInteraction(event);
   }

   private static void handleZaevorathInteraction(PlayerInteractEvent event) {
      Player player = event.getEntity();
      if (player.hasEffect(TravelopticsEffects.ZAEVORATH_DEVOUR)) {
         ItemStack itemStack = event.getItemStack();
         boolean isAllowed = itemStack.is((Item)ItemRegistry.SCROLL.get()) || itemStack.getItem() instanceof StaffItem;
         if (!isAllowed) {
            if (event instanceof net.neoforged.bus.api.ICancellableEvent cancellable) {
               cancellable.setCanceled(true);
            }

            if (!player.level().isClientSide() && event.getHand() == InteractionHand.MAIN_HAND) {
               player.displayClientMessage(Component.translatable("entity.traveloptics.message.zaevorath.devour.no_item_use").withStyle(ChatFormatting.RED), true);
            }
         }
      }
   }

   private static boolean isProtectedByZaevorath(Level level, BlockPos pos) {
      AABB searchBox = new AABB(pos).inflate(28.0);
      return !level.getEntitiesOfClass(
            LivingEntity.class,
            searchBox,
            entity -> entity.getType() == TravelopticsEntities.ZAEVORATH_BOSS.get() || entity.getType() == TravelopticsEntities.SNOW_FOX.get()
         )
         .isEmpty();
   }

   private static boolean isProtectedByNightwarden(Level level, BlockPos pos) {
      AABB searchBox = new AABB(pos).inflate(10.0);
      return !level.getEntitiesOfClass(
            LivingEntity.class,
            searchBox,
            entity -> entity.getType() == TravelopticsEntities.NIGHTWARDEN_BOSS.get() || entity.getType() == TravelopticsEntities.NIGHTWARDEN_DEFEATED.get()
         )
         .isEmpty();
   }

   @SubscribeEvent
   public static void onEntityLeaveLevel(EntityLeaveLevelEvent event) {
      Entity entity = event.getEntity();
      if (entity instanceof IMagicSummon summon
            && entity.getClass().getName().startsWith("com.gametechbc.traveloptics.")) {
         summon.onRemovedHelper(entity);
      }
   }
}
