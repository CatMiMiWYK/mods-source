package com.gametechbc.traveloptics.entity.item.infernal_devastator;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.bossweapon.infernal_devastator.InfernalDevastatorItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class InfernalDevastatorRenderer extends GeoItemRenderer<InfernalDevastatorItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/infernal_devastator_layer.png");
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected InfernalDevastatorItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public InfernalDevastatorRenderer() {
      super(new InfernalDevastatorModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER), 1.0F, 1.0F, 1.0F, 1.0F));
   }
}
