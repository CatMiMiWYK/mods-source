/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  com.mojang.blaze3d.platform.InputConstants$Type
 *  net.minecraft.client.KeyMapping
 *  net.minecraft.client.Minecraft
 *  net.minecraft.world.entity.player.Player
 *  net.minecraftforge.client.event.InputEvent$Key
 *  net.minecraftforge.client.event.RegisterKeyMappingsEvent
 *  net.minecraftforge.client.settings.IKeyConflictContext
 *  net.minecraftforge.client.settings.KeyConflictContext
 *  net.minecraftforge.common.MinecraftForge
 *  net.minecraftforge.eventbus.api.EventPriority
 *  net.minecraftforge.eventbus.api.SubscribeEvent
 *  se.mickelus.mutil.network.AbstractPacket
 */
package se.mickelus.tetrawear.abilities.dodge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.IKeyConflictContext;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import se.mickelus.mutil.network.AbstractPacket;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearMod;
import se.mickelus.tetrawear.abilities.dodge.Dodge;
import se.mickelus.tetrawear.abilities.dodge.DodgeDirection;
import se.mickelus.tetrawear.abilities.dodge.DodgePacket;

public class DodgeKeyHandler {
    public static final String bindingGroup = "tetrawear.dodge.binding.group";
    private static KeyMapping leftKey = new KeyMapping("tetrawear.dodge.binding.left", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 65, "tetrawear.dodge.binding.group");
    private static KeyMapping upKey = new KeyMapping("tetrawear.dodge.binding.up", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 87, "tetrawear.dodge.binding.group");
    private static KeyMapping downKey = new KeyMapping("tetrawear.dodge.binding.down", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 83, "tetrawear.dodge.binding.group");
    private static KeyMapping rightKey = new KeyMapping("tetrawear.dodge.binding.right", (IKeyConflictContext)KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 68, "tetrawear.dodge.binding.group");
    private final Minecraft mc;
    private KeyMapping key;
    private DodgeDirection direction;
    private boolean wasKeyDown = false;
    private long lastPressed = -1L;

    public DodgeKeyHandler(Minecraft mc, KeyMapping key, DodgeDirection direction) {
        this.mc = mc;
        this.key = key;
        this.direction = direction;
    }

    public static void init() {
        Minecraft mc = Minecraft.m_91087_();
        MinecraftForge.EVENT_BUS.register((Object)new DodgeKeyHandler(mc, leftKey, DodgeDirection.left));
        MinecraftForge.EVENT_BUS.register((Object)new DodgeKeyHandler(mc, upKey, DodgeDirection.front));
        MinecraftForge.EVENT_BUS.register((Object)new DodgeKeyHandler(mc, downKey, DodgeDirection.back));
        MinecraftForge.EVENT_BUS.register((Object)new DodgeKeyHandler(mc, rightKey, DodgeDirection.right));
    }

    @SubscribeEvent
    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(leftKey);
        event.register(upKey);
        event.register(downKey);
        event.register(rightKey);
    }

    @SubscribeEvent(priority=EventPriority.LOWEST)
    public void onKeyInput(InputEvent.Key event) {
        if (this.mc.m_91302_()) {
            if (this.key.m_90857_() && this.mc.f_91074_.m_20096_() && !this.wasKeyDown) {
                int tapDelay = (Integer)ConfigHandler.client.dodgeTapDelay.get();
                if (tapDelay == 0 || System.currentTimeMillis() - this.lastPressed < (long)tapDelay) {
                    this.invoke();
                    this.lastPressed = -1L;
                } else {
                    this.lastPressed = System.currentTimeMillis();
                }
            }
            this.wasKeyDown = this.key.m_90857_();
        }
    }

    private void invoke() {
        if (Dodge.checkEnergy((Player)this.mc.f_91074_) && Dodge.isEnabled((Player)this.mc.f_91074_)) {
            Dodge.dodgePlayer((Player)this.mc.f_91074_, this.direction);
            TetraWearMod.packetHandler.sendToServer((AbstractPacket)new DodgePacket(this.direction));
        }
    }
}

