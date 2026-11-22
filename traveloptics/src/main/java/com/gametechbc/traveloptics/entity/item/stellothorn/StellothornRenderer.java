package com.gametechbc.traveloptics.entity.item.stellothorn;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.bossweapon.stellothorn.StellothornItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class StellothornRenderer extends GeoItemRenderer<StellothornItem> {
   private static final ResourceLocation LAYER_TEXTURE = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/stellothorn_layer.png");
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected StellothornItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public StellothornRenderer() {
      super(new StellothornModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER_TEXTURE), 1.0F, 0.7F, 0.7F, 0.7F));
   }
}
