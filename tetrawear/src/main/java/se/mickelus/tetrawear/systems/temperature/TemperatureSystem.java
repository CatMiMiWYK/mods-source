package se.mickelus.tetrawear.systems.temperature;

import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import javax.annotation.Nullable;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.bus.api.SubscribeEvent;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.util.ArmorHelper;

public class TemperatureSystem {
    private static final Map<Player, PlayerTemperature> temperatures = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().getGameTime() % 20L == 0L) {
            getOrCreate(player).tick(player);
        }
    }

    private static synchronized PlayerTemperature getOrCreate(Player player) {
        return temperatures.computeIfAbsent(player, ignored -> new PlayerTemperature());
    }

    public static Optional<IPlayerTemperature> getTemperature(Player player) {
        return Optional.of(getOrCreate(player));
    }

    public static Optional<TemperaturePenalty> getTemperaturePenalty(Player player) {
        return getTemperature(player).map(temperature -> getTemperaturePenalty(temperature, player));
    }

    @Nullable
    public static TemperaturePenalty getTemperaturePenalty(IPlayerTemperature temperature, Player player) {
        return TemperaturePenalty.get(getTempZone(temperature.getCurrentTemperature()), getHeatResistance(player), getColdResistance(player));
    }

    public static int getHeatResistance(Player player) {
        if (player.getAttribute(TemperatureAttributes.heatResistance) != null) {
            return (int)player.getAttributeValue(TemperatureAttributes.heatResistance);
        }
        return 0;
    }

    public static int getColdResistance(Player player) {
        if (player.getAttribute(TemperatureAttributes.coldResistance) != null) {
            return (int)player.getAttributeValue(TemperatureAttributes.coldResistance);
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
        return !player.isCreative() && !player.isSpectator() && ConfigHandler.server.temperatureEnabled.get() && (!ConfigHandler.server.optInFeatures.get() || ArmorHelper.hasModularArmor(player));
    }
}
