package com.gametechbc.traveloptics.entity.item.galenic_polarizer;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.bossweapon.galenic_polarizer.GalenicPolarizerItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class GalenicPolarizerRenderer extends GeoItemRenderer<GalenicPolarizerItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath(
      "traveloptics", "textures/models/item/galenic_polarizer/galenic_polarizer_layer.png"
   );
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected GalenicPolarizerItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public GalenicPolarizerRenderer() {
      super(new GalenicPolarizerModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER), 1.0F, 1.0F, 1.0F, 1.0F));
   }
}
