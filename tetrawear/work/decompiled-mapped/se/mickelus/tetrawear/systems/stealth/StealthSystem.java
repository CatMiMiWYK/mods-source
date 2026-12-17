/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.tags.BiomeTags
 *  net.minecraft.tags.TagKey
 *  net.minecraft.util.Mth
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.EntityType
 *  net.minecraft.world.entity.LivingEntity
 *  net.minecraft.world.entity.MobType
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.player.Player
 *  net.minecraft.world.level.biome.Biome
 *  net.minecraft.world.phys.Vec3
 *  net.minecraftforge.event.entity.living.LivingEvent$LivingVisibilityEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.tetra.effect.ItemEffect
 *  se.mickelus.tetra.module.data.EffectData
 */
package se.mickelus.tetrawear.systems.stealth;

import java.util.Arrays;
import java.util.function.BiFunction;
import net.minecraft.tags.BiomeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetra.effect.ItemEffect;
import se.mickelus.tetra.module.data.EffectData;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.EnergyConfigMode;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;
import se.mickelus.tetrawear.systems.stealth.StealthAttribute;
import se.mickelus.tetrawear.util.ArmorHelper;

public class StealthSystem {
    private static final GuiseEntry[] guiseEffects = new GuiseEntry[]{StealthSystem.mobGuise("undeadStealth", MobType.UNDEAD), StealthSystem.mobGuise("arthropodStealth", MobType.ARTHROPOD), StealthSystem.biomeGuise("netherStealth", (TagKey<Biome>)BiomeTags.IS_NETHER)};

    public static void onEnergyTick(Player player, PlayerEnergy instance) {
        if (StealthSystem.shouldSneakingDisableEnergyRegeneration(player) && player.isDiscrete()) {
            instance.triggerCooldown();
        }
    }

    @SubscribeEvent
    public static void onLivingVisibility(LivingEvent.LivingVisibilityEvent event) {
        if (event.getLookingEntity() != null && event.getEntity().getType() == EntityType.PLAYER) {
            double baseModifier = StealthSystem.getBaseStealthModifier(event.getLookingEntity(), event.getEntity());
            double guiseModifier = StealthSystem.getGuiseModifier(event.getLookingEntity(), event.getEntity());
            event.modifyVisibility(baseModifier * guiseModifier);
        }
    }

    private static boolean shouldSneakingDisableEnergyRegeneration(Player player) {
        return switch ((EnergyConfigMode)((Object)ConfigHandler.server.energyRegenCrouchCooldown.get())) {
            default -> throw new IncompatibleClassChangeError();
            case EnergyConfigMode.ON -> true;
            case EnergyConfigMode.OFF -> false;
            case EnergyConfigMode.REQUIRES_ATTRIBUTE -> {
                AttributeInstance attribute = player.getAttribute((Attribute)StealthAttribute.attribute.get());
                if (attribute != null && !attribute.getModifiers().isEmpty()) {
                    yield true;
                }
                yield false;
            }
        };
    }

    private static double getBaseStealthModifier(Entity lookingEntity, LivingEntity sneaker) {
        double stealthAmount = sneaker.getAttributeValue((Attribute)StealthAttribute.attribute.get());
        if (stealthAmount > 0.0) {
            if (((Boolean)ConfigHandler.server.facingBasedStealth.get()).booleanValue()) {
                return StealthSystem.getDirectionalStealthModifier(lookingEntity, sneaker, stealthAmount);
            }
            return StealthSystem.getSimpleStealthModifier(lookingEntity, sneaker, stealthAmount);
        }
        return 1.0;
    }

    private static double getSimpleStealthModifier(Entity lookingEntity, LivingEntity sneaker, double stealthAmount) {
        double sneakMultiplier = sneaker.isDiscrete() ? 1.0 : 0.5;
        double lightLevelMultiplier = Mth.clampedMap((double)sneaker.level().getMaxLocalRawBrightness(sneaker.getOnPos().above()), (double)0.0, (double)15.0, (double)1.25, (double)0.75);
        return Math.max(0.0, 1.0 - stealthAmount * sneakMultiplier * lightLevelMultiplier);
    }

    private static double getDirectionalStealthModifier(Entity lookingEntity, LivingEntity sneaker, double stealthAmount) {
        if (sneaker.isDiscrete()) {
            Vec3 lookingPos = lookingEntity.position();
            Vec3 sneakerPos = sneaker.position();
            double posAngle = -Math.atan2(sneakerPos.x - lookingPos.x, sneakerPos.z - lookingPos.z) / Math.PI * 180.0;
            double diffAngle = 180.0 - Math.abs(Math.abs(posAngle - (double)lookingEntity.getYHeadRot()) % 360.0 - 180.0);
            if (diffAngle > 60.0) {
                return 1.25 * Math.max(0.0, 0.8 - stealthAmount * 2.0);
            }
            return 1.25 * (0.8 - stealthAmount);
        }
        return 1.0 - stealthAmount / 2.0;
    }

    private static double getGuiseModifier(Entity lookingEntity, LivingEntity sneaker) {
        EffectData effects = ArmorHelper.getArmorEffects(sneaker);
        return Arrays.stream(guiseEffects).filter(entry -> effects.contains((Object)entry.effect())).filter(entry -> entry.test((LivingEntity)lookingEntity, sneaker)).map(entry -> effects.getLevel((Object)entry.effect())).map(level -> Mth.clamp((double)(1.0 - (double)level.intValue() * 0.01), (double)0.0, (double)1.0)).reduce(1.0, (a, b) -> a * b);
    }

    static GuiseEntry mobGuise(String key, MobType mobType) {
        return new GuiseEntry(ItemEffect.get((String)key), (lookingEntity, sneaker) -> mobType.equals(lookingEntity.getMobType()));
    }

    static GuiseEntry biomeGuise(String key, TagKey<Biome> biomeTag) {
        return new GuiseEntry(ItemEffect.get((String)key), (lookingEntity, sneaker) -> sneaker.level().getBiome(sneaker.getOnPos()).is(biomeTag));
    }

    record GuiseEntry(ItemEffect effect, BiFunction<LivingEntity, LivingEntity, Boolean> condition) {
        public boolean test(LivingEntity lookingEntity, LivingEntity sneaker) {
            return this.condition.apply(lookingEntity, sneaker);
        }
    }
}

