package com.gametechbc.traveloptics.entity.item.trident_of_the_eternal_maelstrom;

import com.gametechbc.traveloptics.api.render.TORenderEmissiveLayer;
import com.gametechbc.traveloptics.item.bossweapon.trident_of_the_eternal_maelstrom.TridentOfTheEternalMaelstromItem;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class EternalMaelstromTridentItemRenderer extends GeoItemRenderer<TridentOfTheEternalMaelstromItem> {
   private static final ResourceLocation LAYER = ResourceLocation.fromNamespaceAndPath("traveloptics", "textures/models/item/trident_of_the_eternal_maelstrom_item_layer.png");
   private static final float SCALE_RECIPROCAL = 0.0625F;
   protected boolean renderArms = false;
   protected MultiBufferSource currentBuffer;
   protected RenderType renderType;
   public ItemDisplayContext transformType;
   protected TridentOfTheEternalMaelstromItem animatable;
   private final Set<String> hiddenBones = new HashSet<>();
   private final Set<String> suppressedBones = new HashSet<>();

   public EternalMaelstromTridentItemRenderer() {
      super(new EternalMaelstromTridentItemModel());
      this.addRenderLayer(new TORenderEmissiveLayer(this, RenderType.eyes(LAYER), 1.0F, 0.8F, 0.8F, 0.8F));
   }
}
