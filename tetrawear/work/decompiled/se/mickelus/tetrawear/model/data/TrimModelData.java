/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.ArmorMaterial
 *  net.minecraft.world.item.ArmorMaterials
 *  se.mickelus.mutil.gui.SimpleColor
 *  se.mickelus.tetra.module.Priority
 *  se.mickelus.tetra.module.data.MaterialData
 *  se.mickelus.tetra.module.model.IModuleModel
 */
package se.mickelus.tetrawear.model.data;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetrawear.model.data.HumanoidModelLayer;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class TrimModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = new ResourceLocation("tetrawear", "trim_model");
    protected boolean core = false;
    protected ArmorMaterial armorMaterial;
    protected Priority priority = Priority.BASE;
    protected HumanoidModelLayer layer;
    protected HumanoidModelPartType[] parts = new HumanoidModelPartType[0];
    protected String itemTexture;
    protected String modelTexture;

    TrimModelData() {
    }

    public TrimModelData(boolean core, ArmorMaterial armorMaterial, Priority priority, HumanoidModelLayer layer, HumanoidModelPartType[] parts, String itemTexture, String modelTexture) {
        this.core = core;
        this.armorMaterial = armorMaterial;
        this.priority = priority;
        this.layer = layer;
        this.parts = parts;
        this.itemTexture = itemTexture;
        this.modelTexture = modelTexture;
    }

    public HumanoidModelLayer getLayer() {
        return this.layer;
    }

    public HumanoidModelPartType[] getParts() {
        return this.parts;
    }

    public boolean isCore() {
        return this.core;
    }

    public ArmorMaterial getArmorMaterial() {
        return this.armorMaterial;
    }

    public String getItemTexture() {
        return this.itemTexture;
    }

    public String getModelTexture() {
        return this.modelTexture;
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

    public TrimModelData forMaterial(List<String> availableTextures, MaterialData material) {
        ArmorMaterials armorMaterial = (ArmorMaterials)ArmorMaterials.f_265935_.m_216455_(material.key);
        if (armorMaterial == null) {
            armorMaterial = (ArmorMaterials)ArmorMaterials.f_265935_.m_262792_(material.category, (Enum)ArmorMaterials.IRON);
        }
        return new TrimModelData(this.core, (ArmorMaterial)armorMaterial, this.priority, this.layer, this.parts, this.itemTexture, this.modelTexture);
    }

    public TrimModelData withSlotSuffix(String suffix) {
        return this;
    }

    public TrimModelData inheritTint(SimpleColor parentTint) {
        return this;
    }
}

