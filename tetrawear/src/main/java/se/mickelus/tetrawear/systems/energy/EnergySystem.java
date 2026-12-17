/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.neoforged.neoforge.event.TickEvent$ClientTickEvent
 *  net.neoforged.neoforge.event.TickEvent$Phase
 *  net.neoforged.neoforge.event.TickEvent$PlayerTickEvent
 *  net.neoforged.bus.api.SubscribeEvent
 *  net.minecraftforge.fml.LogicalSide
 */
package se.mickelus.tetrawear.systems.energy;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.energy.PlayerEnergy;
import se.mickelus.tetrawear.systems.energy.effects.EnergyDefensiveEffect;
import se.mickelus.tetrawear.util.ArmorHelper;

public class EnergySystem {
    static int tickRate = 4;
    static int deleteDelay = 1200;
    static double maxAgilityBonus = 0.1;
    static double maxHotMultiplier = 0.7;
    static double maxSearingMultiplier = 0.4;
    static int regenDelay = 15;
    static double regenAgilityBonus = 0.0025;
    static double regenBase = 0.05;
    static double regenColdMultiplier = 0.5;
    static double regenFreezingMultiplier = 0.25;
    static double clearExhaustMin = 1.0;
    static double clearExhaustMax = Double.MAX_VALUE;
    static double clearExhaustFactor = 0.6666;
    static double exhaustRegenFactor = 0.5;
    private static Map<Integer, PlayerEnergy> cache = new HashMap<Integer, PlayerEnergy>();
    private static PlayerEnergy clientEnergy;

    public static void onConfigUpdate(int tickRate, int deleteDelay, double maxAgilityBonus, double maxHotMultiplier, double maxSearingMultiplier, int regenDelay, double regenBase, double regenAgilityBonus, double regenColdMultiplier, double regenFreezingMultiplier, double clearExhaustMin, double clearExhaustMax, double clearExhaustFactor, double exhaustRegenFactor) {
        EnergySystem.tickRate = tickRate;
        EnergySystem.deleteDelay = deleteDelay;
        EnergySystem.maxAgilityBonus = maxAgilityBonus;
        EnergySystem.maxHotMultiplier = maxHotMultiplier;
        EnergySystem.maxSearingMultiplier = maxSearingMultiplier;
        EnergySystem.regenDelay = regenDelay;
        EnergySystem.regenBase = regenBase;
        EnergySystem.regenAgilityBonus = regenAgilityBonus;
        EnergySystem.regenColdMultiplier = regenColdMultiplier;
        EnergySystem.regenFreezingMultiplier = regenFreezingMultiplier;
        EnergySystem.clearExhaustMin = clearExhaustMin;
        EnergySystem.clearExhaustMax = clearExhaustMax < 0.0 ? Double.MAX_VALUE : clearExhaustMax;
        EnergySystem.clearExhaustFactor = clearExhaustFactor;
        EnergySystem.exhaustRegenFactor = exhaustRegenFactor;
    }

    private static int getIdentifier(Entity entity) {
        return entity.level().isClientSide ? -entity.getId() : entity.getId();
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (!player.level().isClientSide() && player.level().getGameTime() % (long)tickRate == 0L) {
            Optional.ofNullable(cache.get(EnergySystem.getIdentifier(player))).ifPresent(PlayerEnergy::serverTick);
            EnergyDefensiveEffect.updateModifiers(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        cache.remove(EnergySystem.getIdentifier(event.getEntity()));
    }

    @SubscribeEvent
    public static void onPlayerClone(PlayerEvent.Clone event) {
        cache.remove(EnergySystem.getIdentifier(event.getOriginal()));
    }

    @OnlyIn(Dist.CLIENT)
    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (clientEnergy != null && clientEnergy.player != mc.player) {
            clientEnergy = null;
        }
        if (mc.level != null && clientEnergy != null) {
            if (mc.level.getGameTime() % (long)tickRate == 0L) {
                clientEnergy.tick();
            }
            if (mc.level.getGameTime() % (long)deleteDelay == 0L && clientEnergy.isFull()) {
                clientEnergy = null;
            }
        } else if (mc.level == null) {
            clientEnergy = null;
        }
    }

    @Nullable
    public static PlayerEnergy get(Player player) {
        if (player.level().isClientSide) {
            return clientEnergy;
        }
        return cache.get(EnergySystem.getIdentifier((Entity)player));
    }

    public static PlayerEnergy getOrCreate(Player player) {
        if (player.level().isClientSide) {
            if (clientEnergy == null || clientEnergy.player != player) {
                clientEnergy = new PlayerEnergy(player);
            }
            return clientEnergy;
        }
        int id = EnergySystem.getIdentifier((Entity)player);
        if (cache.containsKey(id)) {
            return cache.get(id);
        }
        PlayerEnergy energy = new PlayerEnergy(player);
        cache.put(id, energy);
        return energy;
    }

    public static boolean canUseEnergy(Player player) {
        return Optional.ofNullable(EnergySystem.get(player)).map(energy -> energy.current > 0.0 && !energy.exhausted).orElse(true);
    }

    public static boolean isEffectivelyEnabled(Player player) {
        return (Boolean)ConfigHandler.server.energyEnabled.get() != false && ((Boolean)ConfigHandler.server.optInFeatures.get() == false || ArmorHelper.hasModularArmor(player));
    }
}

