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

import com.google.gson.Gson;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import java.util.List;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ArmorMaterials;
import se.mickelus.mutil.gui.SimpleColor;
import se.mickelus.tetra.data.DataManager;
import se.mickelus.tetra.module.Priority;
import se.mickelus.tetra.module.data.MaterialData;
import se.mickelus.tetra.module.model.IModuleModel;
import se.mickelus.tetrawear.model.data.HumanoidModelLayer;
import se.mickelus.tetrawear.model.data.HumanoidModelPartType;

public class TrimModelData
implements IModuleModel {
    public static final ResourceLocation TYPE = ResourceLocation.fromNamespaceAndPath("tetrawear", "trim_model");

    /**
     * Tetra 的 ModuleModelRegistry.register(String, Class) 走纯 Gson 反射，Holder 这类接口字段无法实例化，
     * 因此 trim 模型类改用本 Gson 手动反序列化，并在其中注册 Holder&lt;ArmorMaterial&gt; 的解析适配器。
     */
    static final Gson gson = DataManager.gson.newBuilder()
            .registerTypeHierarchyAdapter(Holder.class, (JsonDeserializer<Holder<ArmorMaterial>>) (json, type, context) -> resolveArmorMaterial(json))
            .create();

    protected boolean core = false;
    protected net.minecraft.core.Holder<ArmorMaterial> armorMaterial;
    protected Priority priority = Priority.BASE;
    protected HumanoidModelLayer layer;
    protected HumanoidModelPartType[] parts = new HumanoidModelPartType[0];
    protected String itemTexture;
    protected String modelTexture;

    TrimModelData() {
    }

    public static TrimModelData deserialize(JsonElement json) {
        return gson.fromJson(json, TrimModelData.class);
    }

    private static Holder<ArmorMaterial> resolveArmorMaterial(JsonElement json) {
        if (json == null || json.isJsonNull()) {
            return null;
        }
        String id = json.getAsString();
        if (id.isEmpty()) {
            return null;
        }
        ResourceLocation location = id.indexOf(':') >= 0
                ? ResourceLocation.parse(id)
                : ResourceLocation.withDefaultNamespace(id);
        return BuiltInRegistries.ARMOR_MATERIAL.getHolder(location)
                .map(holder -> (Holder<ArmorMaterial>) holder)
                .orElse(ArmorMaterials.IRON);
    }

    public TrimModelData(boolean core, net.minecraft.core.Holder<ArmorMaterial> armorMaterial, Priority priority, HumanoidModelLayer layer, HumanoidModelPartType[] parts, String itemTexture, String modelTexture) {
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

    public net.minecraft.core.Holder<ArmorMaterial> getArmorMaterial() {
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
        net.minecraft.core.Holder<ArmorMaterial> armorMaterial = net.minecraft.core.registries.BuiltInRegistries.ARMOR_MATERIAL
                .getHolder(ResourceLocation.parse(material.key)).map(holder -> (net.minecraft.core.Holder<ArmorMaterial>) holder)
                .orElseGet(() -> net.minecraft.core.registries.BuiltInRegistries.ARMOR_MATERIAL
                        .getHolder(ResourceLocation.parse(material.category)).map(holder -> (net.minecraft.core.Holder<ArmorMaterial>) holder)
                        .orElse(ArmorMaterials.IRON));
        return new TrimModelData(this.core, armorMaterial, this.priority, this.layer, this.parts, this.itemTexture, this.modelTexture);
    }

    public TrimModelData withSlotSuffix(String suffix) {
        return this;
    }

    public TrimModelData inheritTint(SimpleColor parentTint) {
        return this;
    }
}

