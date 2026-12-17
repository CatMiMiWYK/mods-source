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

import com.google.common.collect.ImmutableList;
import com.mojang.datafixers.kinds.App;
import com.mojang.datafixers.kinds.Applicative;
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
    public static final Codec<UVPair> uvCodec = Codec.FLOAT.listOf().comapFlatMap(list -> Util.fixedSize((List)list, (int)2).map(l -> new UVPair(((Float)l.get(0)).floatValue(), ((Float)l.get(1)).floatValue())), pair -> ImmutableList.of((Object)Float.valueOf(pair.u()), (Object)Float.valueOf(pair.v())));
    private static final Codec<Part> partCodec = RecordCodecBuilder.create(instance -> instance.group((App)ExtraCodecs.VECTOR3F.optionalFieldOf("origin", (Object)new Vector3f()).forGetter(Part::origin), (App)ExtraCodecs.VECTOR3F.optionalFieldOf("dimensions", (Object)new Vector3f()).forGetter(Part::dimensions), (App)ExtraCodecs.VECTOR3F.optionalFieldOf("rotation", (Object)new Vector3f()).forGetter(Part::rotation), (App)ExtraCodecs.VECTOR3F.optionalFieldOf("offset", (Object)new Vector3f()).forGetter(Part::offset), (App)ExtraCodecs.VECTOR3F.optionalFieldOf("inflate", (Object)new Vector3f()).forGetter(Part::inflate), (App)uvCodec.optionalFieldOf("uv", (Object)new UVPair(0.0f, 0.0f)).forGetter(Part::uv), (App)Codec.BOOL.optionalFieldOf("mirror", (Object)false).forGetter(Part::mirror)).apply((Applicative)instance, Part::new));
    public static final Codec<CustomModelAsset> codec = RecordCodecBuilder.create(instance -> instance.group((App)partCodec.listOf().fieldOf("parts").forGetter(i -> i.parts), (App)Codec.STRING.fieldOf("parent").forGetter(i -> i.parent)).apply((Applicative)instance, CustomModelAsset::new));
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

