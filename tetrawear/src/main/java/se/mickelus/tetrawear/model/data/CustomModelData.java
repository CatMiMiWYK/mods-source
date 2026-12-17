/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  se.mickelus.mutil.gui.SimpleColor
 *  se.mickelus.tetra.items.modular.ItemColors
 *  se.mickelus.tetra.module.Priority
 *  se.mickelus.tetra.module.data.MaterialData
 *  se.mickelus.tetra.module.model.IModuleModel
 */
package se.mickelus.tetrawear.model.data;

import java.util.Arrays;
import java.util.List;
import net.minecraft.resources.ResourceLocation;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.items.modular.ItemColors;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetrawear.model.data.HumanoidModelLayer;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class CustomModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("tetrawear", "custom");
    static final SimpleColor defaultTint = new SimpleColor(-1);
    protected HumanoidModelLayer layer;
    protected HumanoidModelPartType parent;
    protected ResourceLocation model;
    protected ResourceLocation texture;
    protected SimpleColor tint;
    protected SimpleColor overlayTint;
    protected Priority priority = Priority.BASE;

    CustomModelData() {
    }

    public CustomModelData(HumanoidModelLayer layer, HumanoidModelPartType parent, ResourceLocation model, ResourceLocation texture, SimpleColor tint, SimpleColor overlayTint, Priority priority) {
        this.layer = layer;
        this.parent = parent;
        this.model = model;
        this.texture = texture;
        this.tint = tint;
        this.overlayTint = overlayTint;
        if (priority != null) {
            this.priority = priority;
        }
    }

    public HumanoidModelLayer getLayer() {
        return this.layer;
    }

    public HumanoidModelPartType getParent() {
        return this.parent;
    }

    public ResourceLocation getModel() {
        return this.model;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public SimpleColor getTint() {
        return this.tint != null ? this.tint : defaultTint;
    }

    public ResourceLocation getType() {
        return TYPE;
    }

    public Priority getRenderLayer() {
        return this.priority;
    }

    public SimpleColor getOverlayTint() {
        return this.overlayTint != null ? this.overlayTint : this.tint;
    }

    public CustomModelData forMaterial(List<String> availableTextures, MaterialData material) {
        if (Arrays.stream(material.textureOverrides).anyMatch(override -> this.texture.getPath().equals(override))) {
            return new CustomModelData(this.layer, this.parent, this.model, CustomModelData.appendString(this.texture, material.textures[0]), material.tintOverrides ? new SimpleColor(material.tints.texture) : new SimpleColor(-1), new SimpleColor(material.tints.texture), this.priority);
        }
        ResourceLocation updatedLocation = Arrays.stream(material.textures).filter(availableTextures::contains).findFirst().map(texture -> CustomModelData.appendString(this.texture, texture)).orElseGet(() -> CustomModelData.appendString(this.texture, (String)availableTextures.get(0)));
        return new CustomModelData(this.layer, this.parent, this.model, updatedLocation, new SimpleColor(material.tints.texture), new SimpleColor(material.tints.texture), this.priority);
    }

    protected static ResourceLocation appendString(ResourceLocation resourceLocation, String string) {
        return ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), resourceLocation.getPath() + string);
    }

    public CustomModelData withSlotSuffix(String suffix) {
        return new CustomModelData(this.layer, this.parent, this.model, ResourceLocation.fromNamespaceAndPath(this.texture.getNamespace(), this.texture.getPath() + suffix), this.tint, this.overlayTint, this.priority);
    }

    public CustomModelData inheritTint(SimpleColor parentTint) {
        if (ItemColors.inherit == this.tint.getRaw()) {
            return new CustomModelData(this.layer, this.parent, this.model, this.texture, parentTint, this.overlayTint, this.priority);
        }
        return this;
    }
}

