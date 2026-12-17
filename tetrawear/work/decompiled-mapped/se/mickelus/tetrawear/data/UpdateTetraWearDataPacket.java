/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.gson.JsonElement
 *  javax.annotation.ParametersAreNonnullByDefault
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.entity.player.Player
 *  se.mickelus.mutil.data.AbstractUpdateDataPacket
 */
package se.mickelus.tetrawear.data;

import com.google.gson.JsonElement;
import java.util.Map;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import se.mickelus.mutil.data.AbstractUpdateDataPacket;
import se.mickelus.tetrawear.data.TetraWearData;

@ParametersAreNonnullByDefault
public class UpdateTetraWearDataPacket
extends AbstractUpdateDataPacket {
    public UpdateTetraWearDataPacket() {
    }

    public UpdateTetraWearDataPacket(String directory, Map<ResourceLocation, JsonElement> data) {
        super(directory, data);
    }

    public void handle(Player player) {
        TetraWearData.instance.onDataRecieved(this.directory, this.data);
    }
}

