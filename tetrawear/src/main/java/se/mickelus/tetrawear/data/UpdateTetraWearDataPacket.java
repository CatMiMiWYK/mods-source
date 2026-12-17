package se.mickelus.tetrawear.data;

import com.google.gson.JsonElement;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.data.AbstractUpdateDataPacket;

@ParametersAreNonnullByDefault
public class UpdateTetraWearDataPacket extends AbstractUpdateDataPacket {
    public static final CustomPacketPayload.Type<UpdateTetraWearDataPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("tetrawear", "update_data"));

    public UpdateTetraWearDataPacket() {
    }

    public UpdateTetraWearDataPacket(String directory, Map<ResourceLocation, JsonElement> data) {
        super(directory, data);
    }

    @Override
    public Type<UpdateTetraWearDataPacket> type() {
        return TYPE;
    }

    @Override
    public void handle(Player player) {
        TetraWearData.instance.onDataRecieved(this.directory, this.data);
    }
}
