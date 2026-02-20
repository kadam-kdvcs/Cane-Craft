package org.kdvcs.canecraft.util.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.client.gui.GuiGraphics;

public class GuiTextUtil {

    public static void drawCenteredStringNoShadow(GuiGraphics guiGraphics, Font font, Object text, int centerX, int y, int color) {
        FormattedCharSequence formatted;

        if (text instanceof String str) {
            formatted = Component.literal(str).getVisualOrderText();
        } else if (text instanceof Component comp) {
            formatted = comp.getVisualOrderText();
        } else if (text instanceof FormattedCharSequence seq) {
            formatted = seq;
        } else {
            throw new IllegalArgumentException("Unsupported text type: " + text.getClass());
        }

        int x = centerX - font.width(formatted) / 2;

        font.drawInBatch(
                formatted,
                x,
                y,
                color,
                false,
                guiGraphics.pose().last().pose(),
                Minecraft.getInstance().renderBuffers().bufferSource(),
                Font.DisplayMode.NORMAL,
                0,
                15728880
        );
    }
}
