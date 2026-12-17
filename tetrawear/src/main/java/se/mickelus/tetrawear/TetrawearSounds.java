package se.mickelus.tetrawear;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class TetrawearSounds {
    public static final SoundEvent exhausted = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("tetrawear", "exhausted"));
    public static final SoundEvent dodge = SoundEvent.createVariableRangeEvent(ResourceLocation.fromNamespaceAndPath("tetrawear", "dodge"));
}
