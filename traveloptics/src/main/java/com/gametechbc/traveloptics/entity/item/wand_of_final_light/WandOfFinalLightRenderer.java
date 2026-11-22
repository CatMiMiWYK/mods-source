package com.gametechbc.traveloptics.entity.item.wand_of_final_light;

import com.gametechbc.traveloptics.item.staff.WandOfFinalLightItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class WandOfFinalLightRenderer extends GeoItemRenderer<WandOfFinalLightItem> {
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected WandOfFinalLightItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public WandOfFinalLightRenderer() {
      super(new WandOfFinalLightModel());
      this.addRenderLayer(new WandOfFinalLightLayer(this));
   }
}
