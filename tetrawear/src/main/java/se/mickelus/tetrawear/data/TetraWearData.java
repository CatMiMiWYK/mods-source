package se.mickelus.tetrawear.data;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import java.util.Arrays;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import se.mickelus.mutil.data.DataDistributor;
import se.mickelus.mutil.data.DataStore;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.data.deserializer.EntityTypePredicateDeserializer;
import se.mickelus.tetrawear.systems.stealth.StealthEffectData;

@ParametersAreNonnullByDefault
public class TetraWearData implements DataDistributor {
    // reuses the tetra gson setup so that tetra data types deserialize identically, with the extra entity type predicate
    // adapter required by stealth effect data
    public static final Gson gson = DataManager.gson.newBuilder()
            .registerTypeAdapter(net.minecraft.advancements.critereon.EntityTypePredicate.class, new EntityTypePredicateDeserializer())
            .create();
    public static TetraWearData instance;
    public final DataStore<StealthEffectData[]> stealthEffectData;
    private final Logger logger = LogManager.getLogger();
    private final DataStore<?>[] dataStores;

    public TetraWearData() {
        instance = this;
        this.stealthEffectData = new DataStore<>(gson, "tetrawear", "stealth_effects", StealthEffectData[].class, this);
        this.dataStores = new DataStore[]{this.stealthEffectData};
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void addReloadListener(AddReloadListenerEvent event) {
        this.logger.debug("Setting up datastore reload listeners");
        Arrays.stream(this.dataStores).forEach(event::addListener);
    }

    @SubscribeEvent
    public void tagsUpdated(TagsUpdatedEvent event) {
        this.logger.debug("Reloaded tags");
    }

    @SubscribeEvent
    public void playerConnected(PlayerEvent.PlayerLoggedInEvent event) {
        this.logger.info("Sending data to client: {}", event.getEntity().getName().getString());
        for (DataStore dataStore : this.dataStores) {
            dataStore.sendToPlayer((ServerPlayer) event.getEntity());
        }
    }

    public void onDataRecieved(String directory, Map<ResourceLocation, String> data) {
        Arrays.stream(this.dataStores)
                .filter(dataStore -> dataStore.getDirectory().equals(directory))
                .forEach(dataStore -> dataStore.loadFromPacket(data));
    }

    @Override
    public void sendToAll(String directory, Map<ResourceLocation, JsonElement> data) {
        TetraWearMod.packetHandler.sendToAllPlayers(new UpdateTetraWearDataPacket(directory, data));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, String directory, Map<ResourceLocation, JsonElement> data) {
        TetraWearMod.packetHandler.sendTo(new UpdateTetraWearDataPacket(directory, data), player);
    }
}
