package se.mickelus.tetrawear.attributes;

import java.util.stream.StreamSupport;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import se.mickelus.tetrawear.TetraWearRegistries;

public class AgilityAttribute {
    private static final ResourceLocation agilityNakedModId = ResourceLocation.fromNamespaceAndPath("tetrawear", "agility_bonus");
    public static DeferredHolder<Attribute, Attribute> attribute;

    public static void init() {
        attribute = TetraWearRegistries.attributes.register("agility", () -> new RangedAttribute("tetrawear.attribute.agility.name", 10.0, 0.0, 2048.0).setSyncable(true));
    }

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        if (event.getEntity().level().getGameTime() % 20L == 0L) {
            long emptyCount = StreamSupport.stream(event.getEntity().getArmorSlots().spliterator(), false).filter(ItemStack::isEmpty).count();
            AttributeInstance agilityInstance = event.getEntity().getAttributes().getInstance(attribute);
            if (agilityInstance != null) {
                if (emptyCount > 0L) {
                    AttributeModifier modifier = agilityInstance.getModifier(agilityNakedModId);
                    if (modifier != null) {
                        if (modifier.amount() == (double) (emptyCount * 5L)) {
                            return;
                        }
                        agilityInstance.removeModifier(agilityNakedModId);
                    }
                    agilityInstance.addTransientModifier(new AttributeModifier(agilityNakedModId, (double) (emptyCount * 5L), AttributeModifier.Operation.ADD_VALUE));
                } else {
                    agilityInstance.removeModifier(agilityNakedModId);
                }
            }
        }
    }
}
