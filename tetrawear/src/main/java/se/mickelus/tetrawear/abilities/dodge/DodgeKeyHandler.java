package se.mickelus.tetrawear.abilities.dodge;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.common.NeoForge;
import se.mickelus.tetrawear.ConfigHandler;
import se.mickelus.tetrawear.TetraWearMod;

public class DodgeKeyHandler {
    public static final String bindingGroup = "tetrawear.dodge.binding.group";
    private static final KeyMapping leftKey = new KeyMapping("tetrawear.dodge.binding.left", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 65, bindingGroup);
    private static final KeyMapping upKey = new KeyMapping("tetrawear.dodge.binding.up", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 87, bindingGroup);
    private static final KeyMapping downKey = new KeyMapping("tetrawear.dodge.binding.down", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 83, bindingGroup);
    private static final KeyMapping rightKey = new KeyMapping("tetrawear.dodge.binding.right", KeyConflictContext.IN_GAME, InputConstants.Type.KEYSYM, 68, bindingGroup);
    private final Minecraft mc;
    private final KeyMapping key;
    private final DodgeDirection direction;
    private boolean wasKeyDown = false;
    private long lastPressed = -1L;

    public DodgeKeyHandler(Minecraft mc, KeyMapping key, DodgeDirection direction) {
        this.mc = mc;
        this.key = key;
        this.direction = direction;
    }

    public static void init() {
        Minecraft mc = Minecraft.getInstance();
        NeoForge.EVENT_BUS.register(new DodgeKeyHandler(mc, leftKey, DodgeDirection.left));
        NeoForge.EVENT_BUS.register(new DodgeKeyHandler(mc, upKey, DodgeDirection.front));
        NeoForge.EVENT_BUS.register(new DodgeKeyHandler(mc, downKey, DodgeDirection.back));
        NeoForge.EVENT_BUS.register(new DodgeKeyHandler(mc, rightKey, DodgeDirection.right));
    }

    public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
        event.register(leftKey);
        event.register(upKey);
        event.register(downKey);
        event.register(rightKey);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public void onKeyInput(InputEvent.Key event) {
        if (this.mc.isWindowActive()) {
            if (this.key.isDown() && this.mc.player != null && this.mc.player.onGround() && !this.wasKeyDown) {
                int tapDelay = ConfigHandler.client.dodgeTapDelay.get();
                if (tapDelay == 0 || System.currentTimeMillis() - this.lastPressed < (long) tapDelay) {
                    this.invoke();
                    this.lastPressed = -1L;
                } else {
                    this.lastPressed = System.currentTimeMillis();
                }
            }
            this.wasKeyDown = this.key.isDown();
        }
    }

    private void invoke() {
        if (this.mc.player != null && Dodge.checkEnergy(this.mc.player) && Dodge.isEnabled(this.mc.player)) {
            Dodge.dodgePlayer(this.mc.player, this.direction);
            TetraWearMod.packetHandler.sendToServer(new DodgePacket(this.direction));
        }
    }
}
