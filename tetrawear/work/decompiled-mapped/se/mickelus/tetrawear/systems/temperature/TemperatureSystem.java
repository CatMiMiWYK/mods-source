/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  javax.annotation.Nonnull
 *  javax.annotation.Nullable
 *  net.minecraft.core.Direction
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.Entity
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.common.capabilities.Capability
 *  net.minecraftforge.common.capabilities.ICapabilityProvider
 *  net.minecraftforge.common.util.LazyOptional
 *  net.minecraftforge.event.AttachCapabilitiesEvent
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 */
package se.mickelus.tetrawear.systems.temperature;

import java.util.Optional;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.systems.temperature.IPlayerTemperature;
import se.mickelus.tetrawear.systems.temperature.PlayerTemperature;
import se.mickelus.tetrawear.systems.temperature.TemperatureAttributes;
import se.mickelus.tetrawear.systems.temperature.TemperaturePenalty;
import se.mickelus.tetrawear.util.ArmorHelper;

public class TemperatureSystem {
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (TickEvent.Phase.START == event.phase && event.player.level().getGameTime() % 20L == 0L) {
            event.player.getCapability(PlayerTemperature.capability).ifPresent(temp -> temp.tick(event.player));
        }
    }

    @SubscribeEvent
    public static void onAttachCapabilities(AttachCapabilitiesEvent<Entity> event) {
        if (!(event.getObject() instanceof Player)) {
            return;
        }
        PlayerTemperature temperature = new PlayerTemperature();
        final LazyOptional optionalStorage = LazyOptional.of(() -> temperature);
        ICapabilityProvider provider = new ICapabilityProvider(){

            @Nonnull
            public <T> LazyOptional<T> getCapability(@Nonnull Capability<T> cap, @Nullable Direction side) {
                if (cap == PlayerTemperature.capability) {
                    return optionalStorage.cast();
                }
                return LazyOptional.empty();
            }
        };
        event.addCapability(new ResourceLocation("tetrawear", "temperature"), provider);
        event.addListener(() -> ((LazyOptional)optionalStorage).invalidate());
    }

    public static Optional<IPlayerTemperature> getTemperature(Player player) {
        return player.getCapability(PlayerTemperature.capability).map(t -> t);
    }

    public static Optional<TemperaturePenalty> getTemperaturePenalty(Player player) {
        return player.getCapability(PlayerTemperature.capability).map(t -> t).map(t -> TemperatureSystem.getTemperaturePenalty(t, player));
    }

    @Nullable
    public static TemperaturePenalty getTemperaturePenalty(IPlayerTemperature temperature, Player player) {
        return TemperaturePenalty.get(TemperatureSystem.getTempZone(temperature.getCurrentTemperature()), TemperatureSystem.getHeatResistance(player), TemperatureSystem.getColdResistance(player));
    }

    public static int getHeatResistance(Player player) {
        if (player.getAttribute((Attribute)TemperatureAttributes.heatResistance.get()) != null) {
            return (int)player.getAttributeValue((Attribute)TemperatureAttributes.heatResistance.get());
        }
        return 0;
    }

    public static int getColdResistance(Player player) {
        if (player.getAttribute((Attribute)TemperatureAttributes.coldResistance.get()) != null) {
            return (int)player.getAttributeValue((Attribute)TemperatureAttributes.coldResistance.get());
        }
        return 0;
    }

    public static int getTempZone(float temperature) {
        if (temperature < 0.0f) {
            return (int)(temperature / 8.0f) - 3;
        }
        if (temperature < 16.0f) {
            return (int)(temperature / 8.0f) - 2;
        }
        return (int)(temperature / 8.0f) - 1;
    }

    public static boolean isActive(Player player) {
        return !player.isCreative() && !player.isSpectator() && (Boolean)ConfigHandler.server.temperatureEnabled.get() != false && ((Boolean)ConfigHandler.server.optInFeatures.get() == false || ArmorHelper.hasModularArmor(player));
    }
}

