/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  se.mickelus.mutil.gui.SimpleColor
 *  se.mickelus.tetra.module.Priority
 *  se.mickelus.tetra.module.data.MaterialData
 *  se.mickelus.tetra.module.model.IModuleModel
 */
package se.mickelus.tetrawear.model.data;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.model.IModuleModel;

public class ElytraModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("tetrawear", "elytra");
    protected Priority priority = Priority.BASE;

    ElytraModelData() {
    }

    public ElytraModelData(Priority priority) {
        if (priority != null) {
            this.priority = priority;
        }
    }

    public ResourceLocation getType() {
        return TYPE;
    }

    public Priority getRenderLayer() {
        return this.priority;
    }

    public SimpleColor getOverlayTint() {
        return new SimpleColor(-1);
    }

    public ElytraModelData forMaterial(List<String> availableTextures, MaterialData material) {
        return this;
    }

    public ElytraModelData withSlotSuffix(String suffix) {
        return this;
    }

    public ElytraModelData inheritTint(SimpleColor parentTint) {
        return this;
    }
}

