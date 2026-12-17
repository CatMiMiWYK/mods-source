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
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class SkinModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("tetrawear", "skin");
    protected HumanoidModelPartType[] parts = new HumanoidModelPartType[0];
    protected ResourceLocation texture;
    protected ResourceLocation slimTexture;
    protected SimpleColor tint = new SimpleColor(-1);
    protected SimpleColor overlayTint;
    protected Priority priority = Priority.BASE;
    protected Integer emission;

    SkinModelData() {
    }

    public SkinModelData(HumanoidModelPartType[] parts, ResourceLocation texture, ResourceLocation slimTexture, SimpleColor tint, SimpleColor overlayTint, Priority priority, Integer emission) {
        this.parts = parts;
        this.texture = texture;
        this.slimTexture = slimTexture;
        this.tint = tint;
        this.overlayTint = overlayTint;
        if (priority != null) {
            this.priority = priority;
        }
        this.emission = emission;
    }

    public HumanoidModelPartType[] getParts() {
        return this.parts;
    }

    public ResourceLocation getTexture() {
        return this.texture;
    }

    public ResourceLocation getSlimTexture() {
        return this.slimTexture != null ? this.slimTexture : this.texture;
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

    public SkinModelData forMaterial(List<String> availableTextures, MaterialData material) {
        if (Arrays.stream(material.textureOverrides).anyMatch(override -> this.texture.getPath().equals(override))) {
            return new SkinModelData(this.parts, SkinModelData.appendString(this.texture, material.textures[0]), SkinModelData.appendString(this.slimTexture, material.textures[0]), material.tintOverrides ? new SimpleColor(material.tints.texture) : new SimpleColor(-1), new SimpleColor(material.tints.texture), this.priority, this.emission);
        }
        String selectedTexture = Arrays.stream(material.textures).filter(availableTextures::contains).findFirst().orElseGet(() -> (String)availableTextures.get(0));
        return new SkinModelData(this.parts, SkinModelData.appendString(this.texture, selectedTexture), SkinModelData.appendString(this.slimTexture, selectedTexture), new SimpleColor(material.tints.texture), new SimpleColor(material.tints.texture), this.priority, this.emission);
    }

    protected static ResourceLocation appendString(ResourceLocation resourceLocation, String string) {
        if (resourceLocation == null) {
            return null;
        }
        return ResourceLocation.fromNamespaceAndPath(resourceLocation.getNamespace(), resourceLocation.getPath() + string);
    }

    public SkinModelData withSlotSuffix(String suffix) {
        return new SkinModelData(this.parts, SkinModelData.appendString(this.texture, suffix), SkinModelData.appendString(this.slimTexture, suffix), this.tint, this.overlayTint, this.priority, this.emission);
    }

    public SkinModelData inheritTint(SimpleColor parentTint) {
        if (ItemColors.inherit == this.tint.getRaw()) {
            return new SkinModelData(this.parts, this.texture, this.slimTexture, parentTint, this.overlayTint, this.priority, this.emission);
        }
        return this;
    }
}

