/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  net.minecraft.world.entity.ai.attributes.Attribute
 *  net.minecraft.world.entity.ai.attributes.AttributeInstance
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier
 *  net.minecraft.world.entity.ai.attributes.AttributeModifier$Operation
 *  net.minecraft.world.entity.ai.attributes.RangedAttribute
 *  net.minecraft.world.item.ItemStack
 *  net.minecraftforge.event.TickEvent$Phase
 *  net.minecraftforge.event.TickEvent$PlayerTickEvent
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  net.minecraftforge.registries.RegistryObject
 */
package se.mickelus.tetrawear.attributes;

import java.util.UUID;
import java.util.stream.StreamSupport;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.registries.RegistryObject;
import se.mickelus.tetrawear.TetraWearRegistries;

public class AgilityAttribute {
    private static final UUID agilityNakedModId = UUID.fromString("b76313c4-ebd2-4330-a6be-0b49cd5fb9af");
    public static RegistryObject<Attribute> attribute;

    public static void init() {
        attribute = TetraWearRegistries.attributes.register("agility", () -> new RangedAttribute("tetrawear.attribute.agility.name", 10.0, 0.0, 2048.0).setSyncable(true));
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (TickEvent.Phase.START == event.phase && event.player.level().getGameTime() % 20L == 0L) {
            long emptyCount = StreamSupport.stream(event.player.getArmorSlots().spliterator(), false).filter(ItemStack::isEmpty).count();
            AttributeInstance agilityInstance = event.player.getAttributes().getInstance((Attribute)attribute.get());
            if (agilityInstance != null) {
                if (emptyCount > 0L) {
                    AttributeModifier modifier = agilityInstance.getModifier(agilityNakedModId);
                    if (modifier != null) {
                        if (modifier.getAmount() == (double)(emptyCount * 5L)) {
                            return;
                        }
                        agilityInstance.removeModifier(agilityNakedModId);
                    }
                    agilityInstance.addTransientModifier(new AttributeModifier(agilityNakedModId, "tetrawear_agility_bonus", (double)(emptyCount * 5L), AttributeModifier.Operation.ADDITION));
                } else {
                    agilityInstance.removeModifier(agilityNakedModId);
                }
            }
        }
    }
}

