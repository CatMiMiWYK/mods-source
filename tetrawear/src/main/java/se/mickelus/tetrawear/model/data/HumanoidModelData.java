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

public class HumanoidModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("tetrawear", "humanoid");
    protected HumanoidModelLayer layer;
    protected HumanoidModelPartType[] parts = new HumanoidModelPartType[0];
    protected ResourceLocation texture;
    protected SimpleColor tint = new SimpleColor(-1);
    protected SimpleColor overlayTint;
    protected Priority priority = Priority.BASE;
    protected Integer emission;

    HumanoidModelData() {
    }

    public HumanoidModelData(HumanoidModelLayer layer, HumanoidModelPartType[] parts, ResourceLocation texture, SimpleColor tint, SimpleColor overlayTint, Priority priority, Integer emission) {
        this.layer = layer;
        this.parts = parts;
        this.texture = texture;
        this.tint = tint;
        this.overlayTint = overlayTint;
        if (priority != null) {
            this.priority = priority;
        }
        this.emission = emission;
    }

    public HumanoidModelLayer getLayer() {
        return this.layer;
    }

    public HumanoidModelPartType[] getParts() {
        return this.parts;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public SimpleColor getTint() {
        return this.tint;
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

    public Integer getEmission() {
        return this.emission;
    }

    public HumanoidModelData forMaterial(List<String> availableTextures, MaterialData material) {
        if (Arrays.stream(material.textureOverrides).anyMatch(override -> this.texture.getPath().equals(override))) {
            return new HumanoidModelData(this.layer, this.parts, HumanoidModelData.appendString(this.texture, material.textures[0]), material.tintOverrides ? new SimpleColor(material.tints.texture) : new SimpleColor(-1), new SimpleColor(material.tints.texture), this.priority, this.emission);
        }
        ResourceLocation updatedLocation = Arrays.stream(material.textures).filter(availableTextures::contains).findFirst().map(texture -> HumanoidModelData.appendString(this.texture, texture)).orElseGet(() -> HumanoidModelData.appendString(this.texture, (String)availableTextures.get(0)));
        return new HumanoidModelData(this.layer, this.parts, updatedLocation, new SimpleColor(material.tints.texture), new SimpleColor(material.tints.texture), this.priority, this.emission);
    }

    protected static ResourceLocation appendString(ResourceLocation resourceLocation, String string) {
        return ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), resourceLocation.getPath() + string);
    }

    public HumanoidModelData withSlotSuffix(String suffix) {
        return new HumanoidModelData(this.layer, this.parts, ResourceLocation.fromNamespaceAndPath(this.texture.getNamespace(), this.texture.getPath() + suffix), this.tint, this.overlayTint, this.priority, this.emission);
    }

    public HumanoidModelData inheritTint(SimpleColor parentTint) {
        if (ItemColors.inherit == this.tint.getRaw()) {
            return new HumanoidModelData(this.layer, this.parts, this.texture, parentTint, this.overlayTint, this.priority, this.emission);
        }
        return this;
    }
}

