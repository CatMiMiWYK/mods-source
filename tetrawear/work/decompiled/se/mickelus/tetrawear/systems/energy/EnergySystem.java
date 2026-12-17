/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nullable
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.event.TickEvent$ClientTickEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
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
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.LogicalSide;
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
        return entity.m_9236_().f_46443_ ? -entity.m_19879_() : entity.m_19879_();
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (TickEvent.Phase.START == event.phase && event.side == LogicalSide.SERVER && event.player.m_9236_() != null && event.player.m_9236_().m_46467_() % (long)tickRate == 0L) {
            Optional.ofNullable(cache.get(EnergySystem.getIdentifier((Entity)event.player))).ifPresent(PlayerEnergy::serverTick);
            EnergyDefensiveEffect.updateModifiers(event.player);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (TickEvent.Phase.START == event.phase) {
            Minecraft mc = Minecraft.m_91087_();
            if (mc.f_91073_ != null && clientEnergy != null) {
                if (mc.f_91073_.m_46467_() % (long)tickRate == 0L) {
                    clientEnergy.tick();
                }
                if (mc.f_91073_.m_46467_() % (long)deleteDelay == 0L && clientEnergy.isFull()) {
                    clientEnergy = null;
                }
            } else if (mc.f_91073_ == null) {
                clientEnergy = null;
            }
        }
    }

    @Nullable
    public static PlayerEnergy get(Player player) {
        if (player.m_9236_().f_46443_) {
            return clientEnergy;
        }
        return cache.get(EnergySystem.getIdentifier((Entity)player));
    }

    public static PlayerEnergy getOrCreate(Player player) {
        if (player.m_9236_().f_46443_) {
            if (clientEnergy == null) {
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

