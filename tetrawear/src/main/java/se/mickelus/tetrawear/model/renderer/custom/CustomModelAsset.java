/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.google.common.collect.ImmutableList
 *  com.mojang.datafixers.kinds.App
 *  com.mojang.datafixers.kinds.Applicative
 *  com.mojang.serialization.Codec
 *  com.mojang.serialization.codecs.RecordCodecBuilder
 *  net.minecraft.Util
 *  net.minecraft.client.model.geom.PartPose
 *  net.minecraft.client.model.geom.builders.CubeDeformation
 *  net.minecraft.client.model.geom.builders.CubeListBuilder
 *  net.minecraft.client.model.geom.builders.PartDefinition
 *  net.minecraft.client.model.geom.builders.UVPair
 *  net.minecraft.util.ExtraCodecs
 *  org.joml.Vector3f
 */
package se.mickelus.tetrawear.model.renderer.custom;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import net.minecraft.Util;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.model.geom.builders.UVPair;
import net.minecraft.util.ExtraCodecs;
import org.joml.Vector3f;

public class CustomModelAsset {
    public static final Codec<UVPair> uvCodec = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize(list, 2)
            .map(l -> new UVPair(l.get(0), l.get(1))), pair -> List.of(pair.u(), pair.v()));
    private static final Codec<Part> partCodec = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.VECTOR3F.optionalFieldOf("origin", new Vector3f()).forGetter(Part::origin),
            ExtraCodecs.VECTOR3F.optionalFieldOf("dimensions", new Vector3f()).forGetter(Part::dimensions),
            ExtraCodecs.VECTOR3F.optionalFieldOf("rotation", new Vector3f()).forGetter(Part::rotation),
            ExtraCodecs.VECTOR3F.optionalFieldOf("offset", new Vector3f()).forGetter(Part::offset),
            ExtraCodecs.VECTOR3F.optionalFieldOf("inflate", new Vector3f()).forGetter(Part::inflate),
            uvCodec.optionalFieldOf("uv", new UVPair(0.0f, 0.0f)).forGetter(Part::uv),
            Codec.BOOL.optionalFieldOf("mirror", false).forGetter(Part::mirror)
    ).apply(instance, Part::new));
    public static final Codec<CustomModelAsset> codec = RecordCodecBuilder.create(instance -> instance.group(
            partCodec.listOf().fieldOf("parts").forGetter((CustomModelAsset asset) -> asset.parts),
            Codec.STRING.fieldOf("parent").forGetter((CustomModelAsset asset) -> asset.parent)
    ).apply(instance, CustomModelAsset::new));
    List<Part> parts;
    String parent;

    public CustomModelAsset(List<Part> parts, String parent) {
        this.parts = parts;
        this.parent = parent;
    }

    public void populatePartDefinition(String key, PartDefinition root) {
        PartDefinition parentPart = root.getChild(this.parent);
        if (parentPart != null) {
            PartDefinition part = parentPart.addOrReplaceChild(key, CubeListBuilder.create(), PartPose.ZERO);
            for (int i = 0; i < this.parts.size(); ++i) {
                Part child = this.parts.get(i);
                part.addOrReplaceChild("" + i, CubeListBuilder.create().mirror(child.mirror).texOffs((int)child.uv.u(), (int)child.uv.v()).addBox(child.origin.x(), child.origin.y(), child.origin.z(), child.dimensions.x(), child.dimensions.y(), child.dimensions.z(), new CubeDeformation(child.inflate().x, child.inflate().y, child.inflate().z)), PartPose.offsetAndRotation((float)child.offset.x(), (float)child.offset.y(), (float)child.offset.z(), (float)((float)Math.toRadians(child.rotation.x())), (float)((float)Math.toRadians(child.rotation.y())), (float)((float)Math.toRadians(child.rotation.z()))));
            }
        }
    }

    public record Part(Vector3f origin, Vector3f dimensions, Vector3f rotation, Vector3f offset, Vector3f inflate, UVPair uv, boolean mirror) {
    }
}

