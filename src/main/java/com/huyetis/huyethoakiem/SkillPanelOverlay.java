package com.huyetis.huyethoakiem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;

/** Bang ky nang o ben trai man hinh: phim, ten ky nang va thoi gian hoi chieu. */
public class SkillPanelOverlay implements IGuiOverlay {
    public static final SkillPanelOverlay INSTANCE = new SkillPanelOverlay();

    private static final String[] KEYS = {"X", "Z", "V"};
    private static final String[] NAMES = {
            "skill.huyethoakiem.slash", "skill.huyethoakiem.gate", "skill.huyethoakiem.domain"};

    @Override
    public void render(ForgeGui gui, GuiGraphics g, float partialTick, int screenWidth, int screenHeight) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui
                || !(mc.player.getMainHandItem().getItem() instanceof HuyetHoaKiemItem)) {
            return;
        }
        Font font = mc.font;
        final int x = 6;
        final int width = 156;
        final int rowH = 26;
        int top0 = screenHeight / 2 - (rowH * KEYS.length) / 2;

        for (int i = 0; i < KEYS.length; i++) {
            int top = top0 + i * rowH;
            double remaining = ClientCooldowns.remainingSeconds(i);
            boolean ready = remaining <= 0.0D;

            g.fill(x, top, x + width, top + rowH - 3, 0xB0120818);
            g.fill(x + 2, top + 2, x + 20, top + rowH - 5, 0xFF8A1F48);
            g.drawString(font, KEYS[i], x + 8, top + 8, 0xFFFFFFFF, true);
            g.drawString(font, Component.translatable(NAMES[i]), x + 25, top + 3, 0xFFFFD6EA, true);

            String timeText = ready
                    ? Component.translatable("gui.huyethoakiem.ready").getString()
                    : String.format("%.1fs", remaining);
            g.drawString(font, timeText, x + width - font.width(timeText) - 3, top + 3,
                    ready ? 0xFF66FF99 : 0xFFFF5577, true);

            // Thanh hoi chieu
            int barX0 = x + 25;
            int barX1 = x + width - 4;
            int barY = top + rowH - 9;
            g.fill(barX0, barY, barX1, barY + 3, 0xFF2A1A33);
            double progress = ready ? 1.0D : 1.0D - remaining / ClientCooldowns.maxSeconds(i);
            int filled = barX0 + (int) ((barX1 - barX0) * Math.max(0.0D, Math.min(1.0D, progress)));
            g.fill(barX0, barY, filled, barY + 3, ready ? 0xFF55FF88 : 0xFFE0305A);
        }
    }
}
