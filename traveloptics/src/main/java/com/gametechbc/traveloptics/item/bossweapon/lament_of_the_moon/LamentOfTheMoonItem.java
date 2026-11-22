package com.gametechbc.traveloptics.item.bossweapon.lament_of_the_moon;

import net.minecraft.world.item.Item.TooltipContext;

import com.gametechbc.traveloptics.TravelopticsMod;
import com.gametechbc.traveloptics.api.item.IChanneledMovementItem;
import com.gametechbc.traveloptics.data_manager.CooldownsManager;
import com.gametechbc.traveloptics.data_manager.ElementalFuelManager;
import com.gametechbc.traveloptics.data_manager.WeaponFormManager;
import com.gametechbc.traveloptics.entity.item.lament_of_the_moon.LamentOfTheMoonRenderer;
import com.gametechbc.traveloptics.init.TravelopticsAttributes;
import com.gametechbc.traveloptics.init.TravelopticsItems;
import com.gametechbc.traveloptics.init.TravelopticsParticles;
import com.gametechbc.traveloptics.init.TravelopticsSounds;
import com.gametechbc.traveloptics.item.UnbreakableGeoMagicSword;
import com.gametechbc.traveloptics.particle.charging_trail_depth.ChargingTrailDepthParticleOptions;
import com.gametechbc.traveloptics.util.TravelopticsDamageTypes;
import com.github.L_Ender.cataclysm.client.particle.Options.CustomPoofParticleOptions;
import com.github.alexmodguy.alexscaves.server.misc.ACSoundRegistry;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
import io.redspace.ironsspellbooks.api.registry.SpellDataRegistryHolder;
import io.redspace.ironsspellbooks.damage.ISSDamageTypes;
import io.redspace.ironsspellbooks.item.UniqueItem;
import io.redspace.ironsspellbooks.item.weapons.AttributeContainer;
import io.redspace.ironsspellbooks.item.weapons.IronsWeaponTier;
import io.redspace.ironsspellbooks.util.ItemPropertiesHelper;
import io.redspace.ironsspellbooks.util.ParticleHelper;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LamentOfTheMoonItem extends UnbreakableGeoMagicSword implements UniqueItem, IChanneledMovementItem {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   public static final int FORM_NATURE = 0;
   public static final int FORM_FIRE = 1;
   public static final int FORM_AQUA = 2;
   private static final int TOTAL_FORMS = 3;
   private static final int CHARGE_ANIM_TICK = 2;
   private static final int FIRE_START_TICK = 10;
   private static final int DAMAGE_INTERVAL_TICKS = 3;
   private static final int ANIM_INTERVAL_TICKS = 5;
   private static final String FUEL_GAIN_COOLDOWN = "FuelGainCooldown";
   private static final int FUEL_GAIN_COOLDOWN_TICKS = 5;
   private static final int FUEL_CONSUME_INTERVAL_TICKS = 2;
   private static final RawAnimation HEAVY_ATTACK_CHARGE_ANIMATION = RawAnimation.begin().thenPlay("heavy_attack_charge");
   private static final RawAnimation HEAVY_ATTACK_ANIMATION = RawAnimation.begin().thenPlay("heavy_attack");
   private static final RawAnimation HEAVY_ATTACK_STOP_ANIMATION = RawAnimation.begin().thenPlay("heavy_attack_stop");

   public LamentOfTheMoonItem(SpellDataRegistryHolder[] imbuedSpells) {
      super(new LamentOfTheMoonItem.LamentOfTheMoonTier(), ItemPropertiesHelper.hidden(1).rarity(TravelopticsItems.RARITY_SAELUNE), imbuedSpells);
      SingletonGeoAnimatable.registerSyncedAnimatable(this);
   }

   @Override
   public float getChanneledMoveSpeed(ItemStack stack, LivingEntity user) {
      return 0.65F;
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BOW;
   }

   public int getUseDuration(ItemStack stack) {
      return 72000;
   }

   public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
      if (!level.isClientSide && slotId < 9) {
         CooldownsManager.tickCooldown(stack);
      }
   }

   public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
      if (hand == InteractionHand.MAIN_HAND && !player.isCrouching()) {
         player.startUsingItem(hand);
         return InteractionResultHolder.consume(player.getItemInHand(hand));
      } else {
         ItemStack stack = player.getItemInHand(hand);
         if (player.isCrouching()) {
            WeaponFormManager.cycleForm(stack, 3);
            int newForm = WeaponFormManager.getManifestation(stack);

            Component name = switch (newForm) {
               case 1 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation1").withStyle(s -> s.withColor(16746269));
               case 2 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation2").withStyle(s -> s.withColor(7787510));
               default -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation0").withStyle(s -> s.withColor(7591680));
            };
            Component message = Component.translatable("item.traveloptics.weapons.manifestation_label").withStyle(s -> s.withColor(16770650)).append(name);
            player.displayClientMessage(message, true);
            if (!world.isClientSide()) {
               world.playSound(
                  null,
                  player.getX(),
                  player.getY(),
                  player.getZ(),
                  (SoundEvent)TravelopticsSounds.MANIFESTATION_CHANGE.get(),
                  SoundSource.PLAYERS,
                  1.0F,
                  1.0F
               );
            }

            player.getCooldowns().addCooldown(this, 10);
            return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
         } else {
            return InteractionResultHolder.pass(stack);
         }
      }
   }

   public void onUseTick(Level level, LivingEntity living, ItemStack stack, int count) {
      int ticksUsed = this.getUseDuration(stack) - count;
      if (ticksUsed == 2 && level instanceof ServerLevel serverLevel) {
         this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "lament_controller", "heavy_attack_charge_anim");
      }

      if (ticksUsed == 5 && !level.isClientSide) {
         this.playAbilityStartSound(level, living, stack);
      }

      if (ticksUsed >= 10) {
         if (level.isClientSide) {
            TravelopticsMod.PROXY
               .playTickableSound(
                  living,
                  (SoundEvent)TravelopticsSounds.LAMENT_OF_THE_MOON_LOOP.get(),
                  entity -> entity.isUsingItem() && entity.getItemInHand(entity.getUsedItemHand()).getItem() instanceof LamentOfTheMoonItem
               );
         }

         if (ticksUsed % 5 == 0 && level instanceof ServerLevel serverLevel) {
            this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "lament_controller", "heavy_attack_anim");
         }

         if (level instanceof ServerLevel serverLevel) {
            this.spawnFlameThrowerParticles(serverLevel, living, stack);
         }

         if (ticksUsed % 3 == 0) {
            this.performFlameThrower(level, living, stack);
         }

         if (ticksUsed % 2 == 0) {
            int form = WeaponFormManager.getManifestation(stack);
            switch (form) {
               case 0:
                  boolean hadFuelx = ElementalFuelManager.getAqua(stack) > 0;
                  if (hadFuelx) {
                     ElementalFuelManager.removeAqua(stack, 1);
                  }

                  if (hadFuelx && ElementalFuelManager.getAqua(stack) == 0) {
                     this.onElementalFuelDepleted(living, stack, form);
                  }
                  break;
               case 1:
                  boolean hadFuelxx = ElementalFuelManager.getNature(stack) > 0;
                  if (hadFuelxx) {
                     ElementalFuelManager.removeNature(stack, 1);
                  }

                  if (hadFuelxx && ElementalFuelManager.getNature(stack) == 0) {
                     this.onElementalFuelDepleted(living, stack, form);
                  }
                  break;
               case 2:
                  boolean hadFuel = ElementalFuelManager.getFire(stack) > 0;
                  if (hadFuel) {
                     ElementalFuelManager.removeFire(stack, 1);
                  }

                  if (hadFuel && ElementalFuelManager.getFire(stack) == 0) {
                     this.onElementalFuelDepleted(living, stack, form);
                  }
            }
         }

         if (living instanceof Player player && player.getMainHandItem() == stack) {
            this.displayFuelMessage(player, stack);
         }
      }
   }

   protected void playAbilityStartSound(Level level, LivingEntity living, ItemStack stack) {
      int form = WeaponFormManager.getManifestation(stack);

      SoundEvent startSound = switch (form) {
         case 1 -> (SoundEvent)TravelopticsSounds.LAMENT_OF_THE_MOON_FIRE_START.get();
         case 2 -> (SoundEvent)ACSoundRegistry.SEA_STAFF_CAST.get();
         default -> (SoundEvent)TravelopticsSounds.LAMENT_OF_THE_MOON_ACID_START.get();
      };
      level.playSound(null, living.getX(), living.getY(), living.getZ(), startSound, SoundSource.PLAYERS, 1.0F, 1.0F);
   }

   protected void onElementalFuelDepleted(LivingEntity living, ItemStack stack, int form) {
   }

   public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int remainingUseTicks) {
      if (level.isClientSide) {
         TravelopticsMod.PROXY.stopTickableSound(living, (SoundEvent)TravelopticsSounds.LAMENT_OF_THE_MOON_LOOP.get());
      }

      if (level instanceof ServerLevel serverLevel) {
         this.triggerAnim(living, GeoItem.getOrAssignId(stack, serverLevel), "lament_controller", "heavy_attack_stop_anim");
      }
   }

   protected void performFlameThrower(Level level, LivingEntity living, ItemStack stack) {
      for (LivingEntity target : this.getFlameThrowerTargets(level, living, stack)) {
         float damage = this.getFlameThrowerDamage(living, stack);
         Vec3 srcVec = living.getEyePosition();
         Vec3 lookVec = living.getViewVector(1.0F);
         Vec3 toTarget = target.position().add(0.0, (double)target.getBbHeight() * 0.5, 0.0).subtract(srcVec);
         double dist = toTarget.dot(lookVec);
         if (dist > 11.0) {
            damage *= 0.75F;
         }

         target.hurt(TravelopticsDamageTypes.causeLamentOfTheMoonDamage(target, living), damage);
         target.invulnerableTime = 0;
      }
   }

   protected float getFlameThrowerDamage(LivingEntity living, ItemStack stack) {
      float attackDmg = (float)living.getAttributeValue(Attributes.ATTACK_DAMAGE);
      int form = WeaponFormManager.getManifestation(stack);

      boolean empowered = switch (form) {
         case 0 -> ElementalFuelManager.getAqua(stack) > 0;
         case 1 -> ElementalFuelManager.getNature(stack) > 0;
         case 2 -> ElementalFuelManager.getFire(stack) > 0;
         default -> false;
      };
      return attackDmg * (empowered ? 0.25F : this.getUnempoweredFlameThrowerMultiplier());
   }

   protected float getUnempoweredFlameThrowerMultiplier() {
      return 0.03F;
   }

   protected List<LivingEntity> getFlameThrowerTargets(Level level, LivingEntity living, ItemStack stack) {
      double totalRange = 15.0;
      Vec3 srcVec = living.getEyePosition();
      Vec3 lookVec = living.getViewVector(1.0F);
      double[] segEnd = new double[]{3.0, 7.0, 11.0, totalRange};
      float[] segWidth = new float[]{1.0F, 2.0F, 3.0F, 3.5F};
      List<Entity> possibleList = level.getEntities(
         living,
         living.getBoundingBox()
            .expandTowards(lookVec.x() * totalRange, lookVec.y() * totalRange, lookVec.z() * totalRange)
            .inflate((double)segWidth[3], (double)segWidth[3], (double)segWidth[3])
      );
      List<LivingEntity> result = new ArrayList<>();

      for (Entity entity : possibleList) {
         if (entity instanceof LivingEntity) {
            LivingEntity livingTarget = (LivingEntity)entity;
            Vec3 toEntity = entity.position().add(0.0, (double)entity.getBbHeight() * 0.5, 0.0).subtract(srcVec);
            double dist = toEntity.dot(lookVec);
            if (!(dist < 0.0) && !(dist > totalRange)) {
               int seg = dist < segEnd[0] ? 0 : (dist < segEnd[1] ? 1 : (dist < segEnd[2] ? 2 : 3));
               float halfWidth = segWidth[seg];
               Vec3 segStart = srcVec.add(lookVec.scale(seg == 0 ? 0.0 : segEnd[seg - 1]));
               Vec3 segDest = srcVec.add(lookVec.scale(segEnd[seg]));
               AABB collisionBB = entity.getBoundingBox().inflate(0.3F, 0.3F, 0.3F);
               Optional<Vec3> interceptPos = collisionBB.clip(segStart, segDest);
               boolean inRay = collisionBB.contains(srcVec) || interceptPos.isPresent();
               Vec3 lateral = toEntity.subtract(lookVec.scale(dist));
               boolean inWidth = lateral.length() <= (double)halfWidth;
               if (inRay || inWidth) {
                  result.add(livingTarget);
               }
            }
         }
      }

      return result;
   }

   public void onSpellDamageDealt(Player player, ItemStack stack, DamageSource source, float damageDealt) {
      if (!CooldownsManager.isCooldownActive(stack, "FuelGainCooldown")) {
         int elementalFuelGain = Math.round(damageDealt * this.getElementalFuelMultiplier());
         int lunaFuelGain = Math.round(damageDealt * 0.5F);
         boolean gained = false;
         boolean showDisplay = false;
         if (source.is(ISSDamageTypes.FIRE_MAGIC)) {
            if (elementalFuelGain > 0) {
               ElementalFuelManager.addFire(stack, elementalFuelGain);
               gained = true;
               showDisplay = true;
            }
         } else if (source.is(ISSDamageTypes.NATURE_MAGIC)) {
            if (elementalFuelGain > 0) {
               ElementalFuelManager.addNature(stack, elementalFuelGain);
               gained = true;
               showDisplay = true;
            }
         } else if (source.is(TravelopticsDamageTypes.AQUA_MAGIC)) {
            if (elementalFuelGain > 0) {
               ElementalFuelManager.addAqua(stack, elementalFuelGain);
               gained = true;
               showDisplay = true;
            }
         } else if (source.is(TravelopticsDamageTypes.LAMENT_OF_THE_MOON) && lunaFuelGain > 0) {
            ElementalFuelManager.addLuna(stack, lunaFuelGain);
            gained = true;
         }

         if (gained) {
            CooldownsManager.setCooldown(stack, "FuelGainCooldown", 5, 5);
            if (showDisplay && player.getMainHandItem() == stack) {
               this.displayFuelMessage(player, stack);
            }
         }
      }
   }

   protected float getElementalFuelMultiplier() {
      return 0.5F;
   }

   protected void spawnFlameThrowerParticles(ServerLevel level, LivingEntity living, ItemStack stack) {
      Vec3 look = living.getLookAngle().normalize();
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Vec3 right = look.cross(up).normalize().scale(0.22);
      Vec3 spawnPos = living.getEyePosition().add(look.scale(0.8)).add(right);
      double x = spawnPos.x;
      double y = spawnPos.y;
      double z = spawnPos.z;
      double particleSpeedScale = 0.95;
      int form = WeaponFormManager.getManifestation(stack);

      boolean empowered = switch (form) {
         case 0 -> ElementalFuelManager.getAqua(stack) > 0;
         case 1 -> ElementalFuelManager.getNature(stack) > 0;
         case 2 -> ElementalFuelManager.getFire(stack) > 0;
         default -> false;
      };
      if (form == 1) {
         for (int i = 0; i < 10; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 1.1;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(3.0).add(randomVec).normalize().scale(particleSpeedScale + Math.random() * 0.35);
            level.sendParticles(ParticleHelper.EMBERS, x + ox, y + oy, z + oz, 0, vel.x, vel.y, vel.z, 1.0);
         }

         for (int i = 0; i < 2; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 0.85;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(2.5).add(randomVec).normalize().scale(particleSpeedScale - 0.2 + Math.random() * 0.2);
            level.sendParticles(ParticleHelper.FIERY_SMOKE, x + ox, y + oy, z + oz, 0, vel.x, vel.y, vel.z, 1.0);
         }
      } else if (form == 0) {
         for (int i = 0; i < 10; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 1.1;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(3.0).add(randomVec).normalize().scale(particleSpeedScale + Math.random() * 0.35);
            level.sendParticles(
               (SimpleParticleType)TravelopticsParticles.ACID_BUBBLE_ENERGY_PARTICLE.get(),
               x + ox,
               y + oy,
               z + oz,
               0,
               vel.x,
               vel.y,
               vel.z,
               1.0
            );
         }

         for (int i = 0; i < 2; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 0.85;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(2.5).add(randomVec).normalize().scale(particleSpeedScale - 0.2 + Math.random() * 0.2);
            level.sendParticles(
               (SimpleParticleType)TravelopticsParticles.ACIDIC_SMOKE_PARTICLE.get(), x + ox, y + oy, z + oz, 0, vel.x, vel.y, vel.z, 1.0
            );
         }
      } else if (form == 2) {
         for (int i = 0; i < 10; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 1.1;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(3.0).add(randomVec).normalize().scale(particleSpeedScale + Math.random() * 0.35);
            level.sendParticles(
               (SimpleParticleType)TravelopticsParticles.WATER_BUBBLE_ENERGY_PARTICLE.get(),
               x + ox,
               y + oy,
               z + oz,
               0,
               vel.x,
               vel.y,
               vel.z,
               1.0
            );
         }

         for (int i = 0; i < 2; i++) {
            double ox = (Math.random() - 0.5) * 0.04;
            double oy = (Math.random() - 0.5) * 0.04;
            double oz = (Math.random() - 0.5) * 0.04;
            double angularness = 0.85;
            Vec3 randomVec = new Vec3(
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness,
               Math.random() * 2.0 * angularness - angularness
            );
            Vec3 vel = look.scale(2.5).add(randomVec).normalize().scale(particleSpeedScale - 0.2 + Math.random() * 0.2);
            level.sendParticles(new CustomPoofParticleOptions(118, 211, 246, 0.08F), x + ox, y + oy, z + oz, 0, vel.x, vel.y, vel.z, 1.0);
         }
      }

      if (empowered && Math.random() < 0.5) {
         this.spawnConeTrails(level, living, spawnPos, look, form);
      }
   }

   protected void spawnConeTrails(ServerLevel level, LivingEntity living, Vec3 spawnPos, Vec3 look, int form) {
      Vec3 up = new Vec3(0.0, 1.0, 0.0);
      Vec3 right = look.cross(up).normalize();
      Vec3 upPerp = look.cross(right).normalize();
      double angle = Math.random() * Math.PI * 2.0;
      double offsetDist = 0.3 + Math.random() * 0.3;
      Vec3 radialOffset = right.scale(Math.cos(angle) * offsetDist).add(upPerp.scale(Math.sin(angle) * offsetDist));
      Vec3 trailStart = spawnPos.add(radialOffset).add(look.scale(0.2));
      double angularness = 0.65;
      Vec3 randomVec = new Vec3(
         Math.random() * 2.0 * angularness - angularness, Math.random() * 2.0 * angularness - angularness, Math.random() * 2.0 * angularness - angularness
      );
      double endDist = 9.0 + Math.random() * 6.0;
      Vec3 endDir = look.scale(3.0).add(randomVec).normalize();
      Vec3 endPos = trailStart.add(endDir.scale(endDist)).add(radialOffset.scale(0.4));
      float r;
      float g;
      float b;
      float thickness;
      int lifetime;
      if (form == 1) {
         if (Math.random() < 0.5) {
            r = 0.23F;
            g = 0.56F;
            b = 1.0F;
         } else {
            r = 0.75F;
            g = 0.88F;
            b = 1.0F;
         }

         thickness = 0.7F;
         lifetime = 7;
      } else if (form == 0) {
         if (Math.random() < 0.5) {
            r = 0.2F;
            g = 0.8F;
            b = 0.75F;
         } else {
            r = 0.35F;
            g = 0.9F;
            b = 0.85F;
         }

         thickness = 0.7F;
         lifetime = 7;
      } else {
         if (Math.random() < 0.5) {
            r = 1.0F;
            g = 0.6F;
            b = 0.1F;
         } else {
            r = 1.0F;
            g = 0.8F;
            b = 0.3F;
         }

         thickness = 0.7F;
         lifetime = 7;
      }

      level.sendParticles(
         new ChargingTrailDepthParticleOptions(r, g, b, lifetime, true, false, thickness),
         trailStart.x,
         trailStart.y,
         trailStart.z,
         0,
         endPos.x,
         endPos.y,
         endPos.z,
         1.0
      );
   }

   public Component getName(ItemStack stack) {
      Component suffix = switch (WeaponFormManager.getManifestation(stack)) {
         case 1 -> Component.translatable("item.traveloptics.lament_of_the_moon.name_suffix1");
         case 2 -> Component.translatable("item.traveloptics.lament_of_the_moon.name_suffix2");
         default -> Component.translatable("item.traveloptics.lament_of_the_moon.name_suffix0");
      };
      return Component.translatable("item.traveloptics.lament_of_the_moon").append(Component.literal(" ")).append(suffix);
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged;
   }

   public boolean canDisableShield(ItemStack stack, ItemStack shield, LivingEntity entity, LivingEntity attacker) {
      return true;
   }

   protected void displayFuelMessage(Player player, ItemStack stack) {
      Component label = Component.literal("Elemental Fuel: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalFuelManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalFuelManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalFuelManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalFuelManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      player.displayClientMessage(label.copy().append(nature).append(fire).append(aqua).append(luna), true);
   }

   public void appendHoverText(ItemStack stack, TooltipContext world, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.lunar_harvest1"));
      tooltip.add(Component.literal(""));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow").withStyle(ChatFormatting.GREEN));
      tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.silverflow1"));
      tooltip.add(Component.literal(""));
      tooltip.add(
         Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.stance")
            .withStyle(ChatFormatting.GREEN)
            .append(Component.translatable("item.traveloptics.lament_of_the_moon.tooltip.stance1"))
      );
      if (Screen.hasShiftDown()) {
         tooltip.add(Component.literal(""));
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution_benefits.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_one.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_two.inactive.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.lament_of_the_moon.evo_three.inactive.tooltip"));
      } else {
         tooltip.add(Component.translatable("item.traveloptics.weapons.evolution.stars_zero.tooltip"));
         tooltip.add(Component.translatable("item.traveloptics.shift_hold.advanced_tooltips"));
      }

      tooltip.add(Component.literal(""));
      int form = WeaponFormManager.getManifestation(stack);

      Component name = switch (form) {
         case 1 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation1").withStyle(s -> s.withColor(16746269));
         case 2 -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation2").withStyle(s -> s.withColor(7787510));
         default -> Component.translatable("item.traveloptics.lament_of_the_moon.manifestation0").withStyle(s -> s.withColor(7591680));
      };
      Component manifestationLabel = Component.translatable("item.traveloptics.weapons.manifestation_label").withStyle(s -> s.withColor(16770650));
      tooltip.add(manifestationLabel.copy().append(name));
      Component fuelLabel = Component.literal("Elemental Fuel: ").withStyle(style -> style.withColor(16770650));
      Component nature = Component.literal("\ud83c\udf3f " + ElementalFuelManager.getNature(stack) + "  ").withStyle(style -> style.withColor(7591680));
      Component fire = Component.literal("\ud83d\udd25 " + ElementalFuelManager.getFire(stack) + "  ").withStyle(style -> style.withColor(16746269));
      Component aqua = Component.literal("\ud83d\udca7 " + ElementalFuelManager.getAqua(stack) + "  ").withStyle(style -> style.withColor(7787510));
      Component luna = Component.literal("\ud83c\udf19 " + ElementalFuelManager.getLuna(stack)).withStyle(style -> style.withColor(12172772));
      tooltip.add(fuelLabel.copy().append(nature).append(fire).append(aqua).append(luna));
      tooltip.add(Component.literal(""));
      super.appendHoverText(stack, world, tooltip, flag);
   }

   @Override
   public void registerControllers(ControllerRegistrar controllers) {
      controllers.add(
         new AnimationController[]{
            new AnimationController(this, "lament_controller", 0, state -> PlayState.STOP)
               .triggerableAnim("heavy_attack_charge_anim", HEAVY_ATTACK_CHARGE_ANIMATION)
               .triggerableAnim("heavy_attack_anim", HEAVY_ATTACK_ANIMATION)
               .triggerableAnim("heavy_attack_stop_anim", HEAVY_ATTACK_STOP_ANIMATION)
         }
      );
   }

   @Override
   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @OnlyIn(Dist.CLIENT)
   @Override
   protected BlockEntityWithoutLevelRenderer getRenderer() {
      return new LamentOfTheMoonRenderer();
   }

   private static class LamentOfTheMoonTier implements Tier, IronsWeaponTier {
      public net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getIncorrectBlocksForDrops() {
         return net.minecraft.tags.BlockTags.INCORRECT_FOR_NETHERITE_TOOL;
      }
      public int getUses() {
         return 1000;
      }

      public float getSpeed() {
         return -2.6F;
      }

      public float getAttackDamageBonus() {
         return 16.0F;
      }

      public int getLevel() {
         return 1;
      }

      public int getEnchantmentValue() {
         return 20;
      }

      public Ingredient getRepairIngredient() {
         return Ingredient.of(new ItemStack[]{new ItemStack((ItemLike)TravelopticsItems.AQUA_ECHO.get())});
      }

      public AttributeContainer[] getAdditionalAttributes() {
         return new AttributeContainer[]{
            new AttributeContainer(AttributeRegistry.FIRE_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE),
            new AttributeContainer(AttributeRegistry.NATURE_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE),
            new AttributeContainer(TravelopticsAttributes.AQUA_SPELL_POWER, 0.1, Operation.ADD_MULTIPLIED_BASE)
         };
      }
   }
}
