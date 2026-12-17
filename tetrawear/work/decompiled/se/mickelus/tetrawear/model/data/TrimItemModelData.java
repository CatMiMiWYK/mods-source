/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.core.RegistryAccess
 *  net.minecraft.resources.ResourceLocation
 *  net.minecraft.world.item.ArmorMaterial
 *  net.minecraft.world.item.ArmorMaterials
 *  net.minecraft.world.item.ItemStack
 *  net.minecraft.world.item.armortrim.TrimMaterial
 *  se.mickelus.mutil.gui.SimpleColor
 *  se.mickelus.tetra.module.Priority
 *  se.mickelus.tetra.module.data.MaterialData
 *  se.mickelus.tetra.module.model.GridTextureModelData
 *  se.mickelus.tetra.module.model.IModuleModel
 */
package se.mickelus.tetrawear.model.data;

import java.util.List;
import java.util.Optional;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.armortrim.TrimMaterial;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.model.GridTextureModelData;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetrawear.trim.TrimHelper;

public class TrimItemModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = new ResourceLocation("tetrawear", "trim_item");
    protected ArmorMaterial armorMaterial;
    protected Priority renderLayer = Priority.BASE;
    protected ResourceLocation texture;

    TrimItemModelData() {
    }

    public TrimItemModelData(ArmorMaterial armorMaterial, Priority renderLayer, ResourceLocation texture) {
        this.armorMaterial = armorMaterial;
        this.renderLayer = renderLayer;
        this.texture = texture;
    }

    public GridTextureModelData resolveModel(ItemStack itemStack, RegistryAccess registry) {
        String trimMaterialAffix = Optional.ofNullable(TrimHelper.getTrim(registry, itemStack)).map(trim -> ((TrimMaterial)trim.m_266210_().get()).f_265854_()).orElse("iron");
        return new GridTextureModelData(GridTextureModelData.TYPE, new ResourceLocation(this.texture.m_135827_(), this.texture.m_135815_() + trimMaterialAffix), null, null, null, null, null, this.renderLayer, null, null);
    }

    public ResourceLocation getType() {
        return TYPE;
    }

    public Priority getRenderLayer() {
        return this.renderLayer;
    }

    public SimpleColor getOverlayTint() {
        return new SimpleColor(-1);
    }

    public TrimItemModelData forMaterial(List<String> availableTextures, MaterialData material) {
        ArmorMaterials armorMaterial = (ArmorMaterials)ArmorMaterials.f_265935_.m_216455_(material.key);
        if (armorMaterial == null) {
            armorMaterial = (ArmorMaterials)ArmorMaterials.f_265935_.m_262792_(material.category, (Enum)ArmorMaterials.IRON);
        }
        return new TrimItemModelData((ArmorMaterial)armorMaterial, this.renderLayer, this.texture);
    }

    public TrimItemModelData withSlotSuffix(String suffix) {
        return this;
    }

    public TrimItemModelData inheritTint(SimpleColor parentTint) {
        return this;
    }
}

