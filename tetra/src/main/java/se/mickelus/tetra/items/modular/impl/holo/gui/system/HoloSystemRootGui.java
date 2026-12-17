package se.mickelus.tetra.items.modular.impl.holo.gui.system;

import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import se.mickelus.mutil.gui.GuiAttachment;
import se.mickelus.mutil.gui.GuiString;
import se.mickelus.tetra.items.modular.impl.holo.gui.HoloRootBaseGui;

import javax.annotation.ParametersAreNonnullByDefault;

@ParametersAreNonnullByDefault
public class HoloSystemRootGui extends HoloRootBaseGui {

    public HoloSystemRootGui(int x, int y) {
        super(x, y);
        GuiString test = new GuiString(0, 0, ChatFormatting.GRAY + I18n.get("tetra.holo.content.unimplemented"));
        test.setAttachment(GuiAttachment.middleCenter);
        addChild(test);
    }
}
